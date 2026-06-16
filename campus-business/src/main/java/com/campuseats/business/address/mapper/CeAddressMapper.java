package com.campuseats.business.address.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.address.domain.CeAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户地址 Mapper接口
 */
@Mapper
public interface CeAddressMapper extends BaseMapper<CeAddress> {

    /**
     * 清除用户所有默认地址标志
     */
    @Update("UPDATE ce_address SET is_default = false WHERE user_id = #{userId} AND is_default = true")
    int clearDefaultByUserId(@Param("userId") Long userId);
}
