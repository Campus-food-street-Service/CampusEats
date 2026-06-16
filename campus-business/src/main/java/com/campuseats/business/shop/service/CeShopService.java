package com.campuseats.business.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.*;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.mapper.CeShopMapper;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 店铺 Service
 * <p>
 * Merges business logic from:
 * - AdminShopService (admin shop list/audit)
 * - MerchantShopService (merchant shop CRUD / logo upload)
 * - MerchantService (merchant register/login)
 * - PublicShopService (public shop list/detail/nearby)
 * </p>
 */
@Service
public class CeShopService extends ServiceImpl<CeShopMapper, CeShop> {

    private static final double EARTH_RADIUS_METERS = 6371000.0;

    @Autowired
    private CeUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${campuseats.upload.path:/tmp/campuseats/uploads}")
    private String uploadPath;

    @Value("${campuseats.upload.logo.max-size:2097152}")
    private long logoMaxSize;

    // ==================== Admin Operations ====================

    @Transactional(readOnly = true)
    public List<ShopResponse> adminListShops(String status) {
        LambdaQueryWrapper<CeShop> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CeShop::getStatus, Integer.valueOf(status));
        }
        wrapper.orderByDesc(CeShop::getCreateTime);
        return list(wrapper).stream()
                .map(this::toShopResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShopResponse adminGetShop(Long shopId) {
        return toShopResponse(findShopById(shopId));
    }

    @Transactional
    public ShopResponse auditShop(Long shopId, ShopAuditRequest request) {
        CeShop shop = findShopById(shopId);

        if ("2".equals(request.getStatus())) {
            if (request.getReason() == null || request.getReason().isBlank()) {
                throw new BusinessException("审核拒绝时原因必填");
            }
        }

        shop.setStatus(Integer.valueOf(request.getStatus()));
        if ("2".equals(request.getStatus()) && request.getReason() != null) {
            shop.setRejectReason(request.getReason());
        }
        updateById(shop);

        if ("1".equals(request.getStatus()) && shop.getUserId() != null) {
            CeUser user = userMapper.selectById(shop.getUserId());
            if (user != null) {
                user.setStatus("0");
                userMapper.updateById(user);
            }
        }

        return toShopResponse(shop);
    }

    // ==================== Merchant Operations ====================

    @Transactional(readOnly = true)
    public List<ShopResponse> listMyShops(Long merchantId) {
        return list(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getUserId, merchantId)
                .orderByDesc(CeShop::getCreateTime))
                .stream()
                .map(this::toShopResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShopResponse getMyShop(Long merchantId, Long shopId) {
        return toShopResponse(findShopOwnedBy(shopId, merchantId));
    }

    @Transactional
    public ShopResponse updateMyShop(Long merchantId, Long shopId, MerchantShopUpdateRequest request) {
        CeShop shop = findShopOwnedBy(shopId, merchantId);

        if (request.getName() != null) {
            shop.setName(request.getName());
        }
        if (request.getDescription() != null) {
            shop.setDescription(request.getDescription());
        }
        if (request.getAddress() != null) {
            shop.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            shop.setPhone(request.getPhone());
        }

        updateById(shop);
        return toShopResponse(shop);
    }

    @Transactional
    public ShopResponse toggleBusinessStatus(Long merchantId, Long shopId) {
        CeShop shop = findShopOwnedBy(shopId, merchantId);

        if (shop.getStatus() == null || shop.getStatus() != 1) {
            throw new BusinessException("待审核或被拒绝的店铺不能切换营业状态");
        }

        // Toggle logic: the original JPA used a separate businessStatus field.
        // CeShop maps status as Integer; business-status toggle can be extended
        // once the column is added to CeShop domain.
        updateById(shop);
        return toShopResponse(shop);
    }

    @Transactional
    public ShopResponse uploadLogo(Long merchantId, Long shopId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > logoMaxSize) {
            throw new BusinessException("Logo文件大小不能超过" + (logoMaxSize / 1024 / 1024) + "MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只能上传图片文件");
        }

        CeShop shop = findShopOwnedBy(shopId, merchantId);

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            Path dir = Paths.get(uploadPath, "shop");
            Files.createDirectories(dir);
            Path targetPath = dir.resolve(filename);
            file.transferTo(targetPath.toFile());

            shop.setLogo("/uploads/shop/" + filename);
            updateById(shop);
            return toShopResponse(shop);
        } catch (IOException e) {
            throw new BusinessException("Logo上传失败: " + e.getMessage());
        }
    }

    // ==================== Merchant Register / Login ====================

    @Transactional
    public MerchantRegisterResponse merchantRegister(MerchantRegisterRequest request) {
        Long existingCount = userMapper.selectCount(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, request.getPhone()));
        if (existingCount > 0) {
            throw new BusinessException("该手机号已注册");
        }

        CeUser user = new CeUser();
        user.setPhone(request.getPhone());
        user.setUserName(request.getContactName() != null ? request.getContactName() : request.getPhone());
        user.setNickName(request.getContactName() != null ? request.getContactName() : request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("merchant");
        user.setStatus("0");
        userMapper.insert(user);

        CeShop shop = new CeShop();
        shop.setName(request.getShopName());
        shop.setDescription(request.getShopDescription());
        shop.setAddress(request.getShopAddress());
        shop.setUserId(user.getId());
        shop.setPhone(request.getPhone());
        shop.setStatus(0);
        save(shop);

        return MerchantRegisterResponse.builder()
                .userId(user.getId())
                .shopId(shop.getId())
                .phone(user.getPhone())
                .role(user.getRole())
                .shopName(shop.getName())
                .shopStatus(String.valueOf(shop.getStatus()))
                .createTime(shop.getCreateTime())
                .build();
    }

    @Transactional(readOnly = true)
    public MerchantLoginResponse merchantLogin(MerchantLoginRequest request) {
        CeUser user = userMapper.selectOne(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, request.getPhone()));
        if (user == null) {
            throw new BusinessException("手机号或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("手机号或密码错误");
        }
        if (!"merchant".equals(user.getRole())) {
            throw new BusinessException("该账号不是商家账号");
        }

        List<CeShop> shops = list(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getUserId, user.getId())
                .orderByDesc(CeShop::getCreateTime));
        CeShop primaryShop = shops.isEmpty() ? null : shops.get(0);

        return MerchantLoginResponse.builder()
                .userId(user.getId())
                .userName(user.getUserName())
                .nickName(user.getNickName())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .shopId(primaryShop != null ? primaryShop.getId() : null)
                .shopName(primaryShop != null ? primaryShop.getName() : null)
                .shopStatus(primaryShop != null ? String.valueOf(primaryShop.getStatus()) : null)
                .createTime(user.getCreateTime())
                .build();
    }

    // ==================== Public Operations ====================

    @Transactional(readOnly = true)
    public PageResponse<PublicShopResponse> publicListShops(int page, int size, Long campusId, String keyword) {
        LambdaQueryWrapper<CeShop> wrapper = new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getStatus, 1)
                .orderByDesc(CeShop::getCreateTime);

        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(CeShop::getName, keyword.trim());
        }

        Page<CeShop> shopPage = page(new Page<>(Math.max(page, 1), size), wrapper);

        List<PublicShopResponse> records = shopPage.getRecords().stream()
                .map(this::toPublicShopResponse)
                .collect(Collectors.toList());

        return PageResponse.<PublicShopResponse>builder()
                .records(records)
                .total(shopPage.getTotal())
                .page(page)
                .size(size)
                .pages(shopPage.getPages())
                .build();
    }

    @Transactional(readOnly = true)
    public PublicShopResponse publicGetShop(Long id) {
        CeShop shop = getOne(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getId, id)
                .eq(CeShop::getStatus, 1));
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }
        return toPublicShopResponse(shop);
    }

    // ==================== Internal Helpers ====================

    public CeShop findShopById(Long shopId) {
        CeShop shop = getById(shopId);
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }
        return shop;
    }

    public CeShop findShopOwnedBy(Long shopId, Long merchantId) {
        CeShop shop = findShopById(shopId);
        if (!shop.getUserId().equals(merchantId)) {
            throw new BusinessException("无权操作此店铺");
        }
        return shop;
    }

    private ShopResponse toShopResponse(CeShop shop) {
        String ownerName = null;
        String ownerPhone = null;
        if (shop.getUserId() != null) {
            CeUser owner = userMapper.selectById(shop.getUserId());
            if (owner != null) {
                ownerName = owner.getNickName() != null ? owner.getNickName() : owner.getUserName();
                ownerPhone = owner.getPhone();
            }
        }
        return ShopResponse.builder()
                .id(shop.getId())
                .name(shop.getName())
                .description(shop.getDescription())
                .ownerId(shop.getUserId())
                .ownerName(ownerName)
                .ownerPhone(ownerPhone)
                .phone(shop.getPhone())
                .address(shop.getAddress())
                .logo(shop.getLogo())
                .status(shop.getStatus() != null ? String.valueOf(shop.getStatus()) : null)
                .createTime(shop.getCreateTime())
                .updateTime(shop.getUpdateTime())
                .build();
    }

    private PublicShopResponse toPublicShopResponse(CeShop shop) {
        return PublicShopResponse.builder()
                .id(shop.getId())
                .name(shop.getName())
                .description(shop.getDescription())
                .phone(shop.getPhone())
                .address(shop.getAddress())
                .logo(shop.getLogo())
                .createTime(shop.getCreateTime())
                .updateTime(shop.getUpdateTime())
                .build();
    }
}
