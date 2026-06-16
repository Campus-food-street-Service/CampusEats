package com.campuseats.business.rider.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.CreateRiderRequest;
import com.campuseats.business.common.dto.LocationUpdateRequest;
import com.campuseats.business.common.dto.RiderResponse;
import com.campuseats.business.common.dto.UpdateRiderRequest;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.rider.domain.CeRider;
import com.campuseats.business.rider.mapper.CeRiderMapper;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 骑手管理 Service
 * <p>Migrated from JPA RiderService to MyBatis-Plus style.</p>
 */
@Service("ceRiderService")
public class CeRiderService extends ServiceImpl<CeRiderMapper, CeRider> {

    @Autowired
    private CeUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<RiderResponse> listRiders(String status) {
        LambdaQueryWrapper<CeRider> wrapper = new LambdaQueryWrapper<CeRider>()
                .eq(CeRider::getDelFlag, "0");
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CeRider::getStatus, status);
        }
        List<CeRider> riders = list(wrapper);
        return riders.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RiderResponse getRider(Long id) {
        CeRider rider = findRiderById(id);
        return toResponse(rider);
    }

    @Transactional
    public RiderResponse createRider(CreateRiderRequest request, String createBy) {
        Long existingCount = userMapper.selectCount(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, request.getPhone()));
        if (existingCount > 0) {
            throw new BusinessException("该手机号已注册");
        }

        CeUser user = new CeUser();
        user.setUserName(request.getUserName());
        user.setNickName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole("rider");
        user.setStatus("0");
        user.setCreateBy(createBy);
        userMapper.insert(user);

        CeRider rider = new CeRider();
        rider.setUserId(user.getId());
        rider.setRealName(request.getRealName());
        rider.setPhone(request.getPhone());
        rider.setStatus("2");
        rider.setDelFlag("0");
        rider.setCreateBy(createBy);
        rider.setRemark(request.getRemark());
        save(rider);

        return toResponse(rider);
    }

    @Transactional
    public RiderResponse updateRider(Long id, UpdateRiderRequest request) {
        CeRider rider = findRiderById(id);

        CeUser user = userMapper.selectById(rider.getUserId());
        if (user == null) {
            throw new BusinessException("关联用户不存在");
        }

        if (request.getRealName() != null) {
            rider.setRealName(request.getRealName());
            user.setNickName(request.getRealName());
        }
        if (request.getPhone() != null) {
            if (!request.getPhone().equals(rider.getPhone())) {
                Long existingCount = userMapper.selectCount(
                        new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, request.getPhone()));
                if (existingCount > 0) {
                    throw new BusinessException("该手机号已被使用");
                }
            }
            rider.setPhone(request.getPhone());
            user.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getNickName() != null) {
            user.setNickName(request.getNickName());
        }
        if (request.getStatus() != null) {
            rider.setStatus(request.getStatus());
        }
        if (request.getRemark() != null) {
            rider.setRemark(request.getRemark());
        }

        userMapper.updateById(user);
        updateById(rider);
        return toResponse(rider);
    }

    @Transactional
    public void deleteRider(Long id) {
        CeRider rider = findRiderById(id);
        rider.setDelFlag("2");
        updateById(rider);

        CeUser user = userMapper.selectById(rider.getUserId());
        if (user != null) {
            user.setStatus("1");
            userMapper.updateById(user);
        }
    }

    @Transactional(readOnly = true)
    public RiderResponse getProfile(Long userId) {
        CeRider rider = getOne(new LambdaQueryWrapper<CeRider>()
                .eq(CeRider::getUserId, userId)
                .eq(CeRider::getDelFlag, "0"));
        if (rider == null) {
            throw new BusinessException("骑手不存在");
        }
        return toResponse(rider);
    }

    @Transactional
    public RiderResponse updateLocation(Long userId, LocationUpdateRequest request) {
        CeRider rider = getOne(new LambdaQueryWrapper<CeRider>()
                .eq(CeRider::getUserId, userId)
                .eq(CeRider::getDelFlag, "0"));
        if (rider == null) {
            throw new BusinessException("骑手不存在");
        }

        rider.setLatitude(request.getLatitude());
        rider.setLongitude(request.getLongitude());
        updateById(rider);
        return toResponse(rider);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTasks(Long userId) {
        CeRider rider = getOne(new LambdaQueryWrapper<CeRider>()
                .eq(CeRider::getUserId, userId)
                .eq(CeRider::getDelFlag, "0"));
        if (rider == null) {
            throw new BusinessException("骑手不存在");
        }
        return Collections.emptyList();
    }

    private CeRider findRiderById(Long id) {
        CeRider rider = getById(id);
        if (rider == null || !"0".equals(rider.getDelFlag())) {
            throw new BusinessException("骑手不存在");
        }
        return rider;
    }

    private RiderResponse toResponse(CeRider rider) {
        CeUser user = userMapper.selectById(rider.getUserId());

        return RiderResponse.builder()
                .id(rider.getId())
                .userId(rider.getUserId())
                .userName(user != null ? user.getUserName() : null)
                .nickName(user != null ? user.getNickName() : null)
                .realName(rider.getRealName())
                .phone(rider.getPhone())
                .email(user != null ? user.getEmail() : null)
                .status(rider.getStatus())
                .role(user != null ? user.getRole() : null)
                .latitude(rider.getLatitude())
                .longitude(rider.getLongitude())
                .remark(rider.getRemark())
                .createTime(rider.getCreateTime())
                .updateTime(rider.getUpdateTime())
                .build();
    }
}
