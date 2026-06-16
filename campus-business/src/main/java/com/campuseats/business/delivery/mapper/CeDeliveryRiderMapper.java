package com.campuseats.business.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.delivery.domain.CeDeliveryRider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CeDeliveryRiderMapper extends BaseMapper<CeDeliveryRider> {

    /**
     * 查找可接单的骑手(在线且未满载)
     */
    @Select("SELECT * FROM ce_delivery_rider WHERE status = 'ONLINE' AND current_load < max_load")
    List<CeDeliveryRider> selectAvailableRiders();

    /**
     * 增加骑手负载
     */
    @Update("UPDATE ce_delivery_rider SET current_load = current_load + 1, update_time = NOW() WHERE id = #{riderId}")
    int incrementLoad(@Param("riderId") Long riderId);

    /**
     * 减少骑手负载
     */
    @Update("UPDATE ce_delivery_rider SET current_load = GREATEST(current_load - 1, 0), update_time = NOW() WHERE id = #{riderId}")
    int decrementLoad(@Param("riderId") Long riderId);
}
