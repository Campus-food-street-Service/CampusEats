package com.campuseats.business.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.payment.domain.CePayment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CePaymentMapper extends BaseMapper<CePayment> {
}
