package com.campuseats.business.location.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.BuildingResponse;
import com.campuseats.business.common.dto.CampusResponse;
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
 * 校区/楼栋公共查询 Service
 * <p>Migrated from JPA PublicCampusService to MyBatis-Plus style.</p>
 */
@Service
public class CeCampusService extends ServiceImpl<CeCampusMapper, CeCampus> {

    @Autowired
    private CeBuildingMapper buildingMapper;

    @Transactional(readOnly = true)
    public List<CampusResponse> listCampuses() {
        return list().stream()
                .map(this::toCampusResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BuildingResponse> listBuildingsByCampus(Long campusId) {
        CeCampus campus = getById(campusId);
        if (campus == null) {
            throw new BusinessException("校区不存在");
        }

        List<CeBuilding> buildings = buildingMapper.selectList(
                new LambdaQueryWrapper<CeBuilding>()
                        .eq(CeBuilding::getCampusId, campusId)
                        .eq(CeBuilding::getStatus, "0")
                        .orderByAsc(CeBuilding::getBuildingName));

        return buildings.stream()
                .map(b -> toBuildingResponse(b, campus))
                .collect(Collectors.toList());
    }

    private CampusResponse toCampusResponse(CeCampus campus) {
        return CampusResponse.builder()
                .id(campus.getCampusId())
                .name(campus.getCampusName())
                .createdAt(campus.getCreateTime() != null ? campus.getCreateTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime() : null)
                .updatedAt(campus.getUpdateTime() != null ? campus.getUpdateTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime() : null)
                .build();
    }

    private BuildingResponse toBuildingResponse(CeBuilding building, CeCampus campus) {
        return BuildingResponse.builder()
                .id(building.getBuildingId())
                .name(building.getBuildingName())
                .campusId(campus.getCampusId())
                .campusName(campus.getCampusName())
                .createdAt(building.getCreateTime() != null ? building.getCreateTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime() : null)
                .updatedAt(building.getUpdateTime() != null ? building.getUpdateTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime() : null)
                .build();
    }
}
