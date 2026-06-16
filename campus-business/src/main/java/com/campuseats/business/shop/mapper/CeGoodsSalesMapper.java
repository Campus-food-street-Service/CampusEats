package com.campuseats.business.shop.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CeGoodsSalesMapper {

    int addSkuMonthlySales(@Param("orderId") Long orderId);

    int addGoodsMonthlySales(@Param("orderId") Long orderId);
}
