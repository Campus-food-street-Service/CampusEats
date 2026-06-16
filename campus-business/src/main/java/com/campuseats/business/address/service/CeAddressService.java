package com.campuseats.business.address.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.address.domain.CeAddress;
import com.campuseats.business.address.mapper.CeAddressMapper;
import com.campuseats.business.common.dto.AddressRequest;
import com.campuseats.business.common.dto.AddressResponse;
import com.campuseats.business.common.dto.BuildingResponse;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.location.domain.CeBuilding;
import com.campuseats.business.location.domain.CeCampus;
import com.campuseats.business.location.mapper.CeBuildingMapper;
import com.campuseats.business.location.mapper.CeCampusMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户地址 Service
 * <p>Migrated from JPA AddressService to MyBatis-Plus style.</p>
 */
@Service
public class CeAddressService extends ServiceImpl<CeAddressMapper, CeAddress> {

    private static final int MAX_ADDRESS_COUNT = 10;

    @Autowired
    private CeBuildingMapper buildingMapper;

    @Autowired
    private CeCampusMapper campusMapper;

    @Transactional
    public AddressResponse createAddress(Long userId, AddressRequest request) {
        long count = count(new LambdaQueryWrapper<CeAddress>().eq(CeAddress::getUserId, userId));
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BusinessException("地址数量已达上限（最多" + MAX_ADDRESS_COUNT + "个）");
        }

        CeBuilding building = buildingMapper.selectById(request.getBuildingId());
        if (building == null) {
            throw new BusinessException("楼栋不存在");
        }

        CeAddress address = new CeAddress();
        address.setUserId(userId);
        address.setBuildingId(building.getBuildingId());
        address.setDetail(request.getDetail());
        address.setContactName(request.getContactName());
        address.setPhone(request.getPhone());
        address.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : false);

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            baseMapper.clearDefaultByUserId(userId);
        } else if (count == 0) {
            address.setIsDefault(true);
        }

        save(address);
        return toResponse(address);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> listAddresses(Long userId) {
        List<CeAddress> addresses = list(new LambdaQueryWrapper<CeAddress>()
                .eq(CeAddress::getUserId, userId)
                .orderByDesc(CeAddress::getCreatedAt));
        return addresses.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(Long userId, Long addressId) {
        CeAddress address = findAndValidateOwnership(userId, addressId);
        return toResponse(address);
    }

    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        CeAddress address = findAndValidateOwnership(userId, addressId);

        CeBuilding building = buildingMapper.selectById(request.getBuildingId());
        if (building == null) {
            throw new BusinessException("楼栋不存在");
        }

        address.setBuildingId(building.getBuildingId());
        address.setDetail(request.getDetail());
        address.setContactName(request.getContactName());
        address.setPhone(request.getPhone());

        if (Boolean.TRUE.equals(request.getIsDefault()) && !Boolean.TRUE.equals(address.getIsDefault())) {
            baseMapper.clearDefaultByUserId(userId);
            address.setIsDefault(true);
        } else if (request.getIsDefault() != null) {
            address.setIsDefault(request.getIsDefault());
        }

        updateById(address);
        return toResponse(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        CeAddress address = findAndValidateOwnership(userId, addressId);
        removeById(address.getId());

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            List<CeAddress> remaining = list(new LambdaQueryWrapper<CeAddress>()
                    .eq(CeAddress::getUserId, userId)
                    .orderByDesc(CeAddress::getCreatedAt));
            if (!remaining.isEmpty()) {
                CeAddress first = remaining.get(0);
                first.setIsDefault(true);
                updateById(first);
            }
        }
    }

    @Transactional
    public AddressResponse setDefault(Long userId, Long addressId) {
        CeAddress address = findAndValidateOwnership(userId, addressId);
        baseMapper.clearDefaultByUserId(userId);
        address.setIsDefault(true);
        updateById(address);
        return toResponse(address);
    }

    private CeAddress findAndValidateOwnership(Long userId, Long addressId) {
        CeAddress address = getOne(new LambdaQueryWrapper<CeAddress>()
                .eq(CeAddress::getId, addressId)
                .eq(CeAddress::getUserId, userId));
        if (address == null) {
            throw new BusinessException("地址不存在或无权操作");
        }
        return address;
    }

    private AddressResponse toResponse(CeAddress address) {
        CeBuilding building = buildingMapper.selectById(address.getBuildingId());
        CeCampus campus = (building != null) ? campusMapper.selectById(building.getCampusId()) : null;

        return AddressResponse.builder()
                .id(address.getId())
                .buildingId(building != null ? building.getBuildingId() : null)
                .buildingName(building != null ? building.getBuildingName() : null)
                .campusId(campus != null ? campus.getCampusId() : null)
                .campusName(campus != null ? campus.getCampusName() : null)
                .detail(address.getDetail())
                .contactName(address.getContactName())
                .phone(address.getPhone())
                .isDefault(address.getIsDefault())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();
    }
}
