package com.campuseats.business.delivery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.delivery.domain.CeDeliveryTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CeDeliveryTaskMapper extends BaseMapper<CeDeliveryTask> {

    /**
     * 查询所有待分配的任务
     */
    @Select("SELECT * FROM ce_delivery_task WHERE status = 'PENDING' ORDER BY create_time ASC")
    List<CeDeliveryTask> selectPendingTasks();

    /**
     * 更新任务状态和分配骑手
     */
    @Update("UPDATE ce_delivery_task SET status = #{status}, rider_id = #{riderId}, assigned_time = #{assignedTime}, update_time = NOW() WHERE id = #{taskId}")
    int updateTaskAssignment(@Param("taskId") Long taskId,
                             @Param("status") String status,
                             @Param("riderId") Long riderId,
                             @Param("assignedTime") java.time.LocalDateTime assignedTime);
}
