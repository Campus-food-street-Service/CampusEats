package com.campuseats.business.user.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.UserProfileResponse;
import com.campuseats.business.common.dto.UserProfileUpdateRequest;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 用户个人中心 Service
 * <p>Migrated from JPA UserProfileService to MyBatis-Plus style.</p>
 */
@Service
public class CeUserProfileService extends ServiceImpl<CeUserMapper, CeUser> {

    @Value("${campuseats.upload.path:/tmp/campuseats/uploads}")
    private String uploadPath;

    @Value("${campuseats.upload.avatar.max-size:2097152}")
    private long avatarMaxSize;

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        CeUser user = findUserById(userId);
        return toResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UserProfileUpdateRequest request) {
        CeUser user = findUserById(userId);

        if (request.getNickName() != null) {
            user.setNickName(request.getNickName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getSex() != null) {
            user.setSex(request.getSex());
        }

        updateById(user);
        return toResponse(user);
    }

    @Transactional
    public UserProfileResponse uploadAvatar(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > avatarMaxSize) {
            throw new BusinessException("头像文件大小不能超过" + (avatarMaxSize / 1024 / 1024) + "MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只能上传图片文件");
        }

        CeUser user = findUserById(userId);

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            Path dir = Paths.get(uploadPath, "avatar");
            Files.createDirectories(dir);
            Path targetPath = dir.resolve(filename);
            file.transferTo(targetPath.toFile());

            String avatarUrl = "/uploads/avatar/" + filename;
            user.setAvatar(avatarUrl);
            updateById(user);

            return toResponse(user);
        } catch (IOException e) {
            throw new BusinessException("头像上传失败: " + e.getMessage());
        }
    }

    private CeUser findUserById(Long userId) {
        CeUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    private UserProfileResponse toResponse(CeUser user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .userName(user.getUserName())
                .nickName(user.getNickName())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .sex(user.getSex())
                .status(user.getStatus())
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .build();
    }
}
