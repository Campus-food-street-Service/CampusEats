package com.campuseats.business.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.order.domain.CeOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细 Mapper接口
 */
@Mapper
public interface CeOrderItemMapper extends BaseMapper<CeOrderItem> {
}
