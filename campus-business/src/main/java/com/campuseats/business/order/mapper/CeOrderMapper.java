package com.campuseats.business.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.order.domain.CeOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 订单 Mapper接口
 */
@Mapper
public interface CeOrderMapper extends BaseMapper<CeOrder> {

    /**
     * 乐观锁更新订单状态（仅当前状态匹配时才更新）
     */
    @Update("UPDATE ce_order SET status = #{toStatus}, update_time = NOW() " +
            "WHERE id = #{orderId} AND status = #{fromStatus}")
    int updateStatusWithOptimisticLock(@Param("orderId") Long orderId,
                                       @Param("fromStatus") String fromStatus,
                                       @Param("toStatus") String toStatus);

    /**
     * 更新支付时间
     */
    @Update("UPDATE ce_order SET pay_time = #{payTime}, update_time = NOW() WHERE id = #{orderId}")
    int updatePayTime(@Param("orderId") Long orderId, @Param("payTime") java.time.LocalDateTime payTime);

    /**
     * 更新取消时间
     */
    @Update("UPDATE ce_order SET cancel_time = #{cancelTime}, update_time = NOW() WHERE id = #{orderId}")
    int updateCancelTime(@Param("orderId") Long orderId, @Param("cancelTime") java.time.LocalDateTime cancelTime);

    /**
     * 更新接单时间
     */
    @Update("UPDATE ce_order SET update_time = NOW() WHERE id = #{orderId}")
    int updateAcceptTime(@Param("orderId") Long orderId, @Param("acceptTime") java.time.LocalDateTime acceptTime);

    /**
     * 更新完成时间
     */
    @Update("UPDATE ce_order SET update_time = NOW() WHERE id = #{orderId}")
    int updateCompleteTime(@Param("orderId") Long orderId, @Param("completeTime") java.time.LocalDateTime completeTime);
}
