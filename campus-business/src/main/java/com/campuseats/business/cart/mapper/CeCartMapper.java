package com.campuseats.business.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.cart.domain.CeCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 购物车 Mapper接口
 */
@Mapper
public interface CeCartMapper extends BaseMapper<CeCart> {

    /**
     * 批量更新用户购物车选中状态
     */
    @Update("UPDATE ce_cart SET selected = #{selected}, update_time = NOW() WHERE user_id = #{userId}")
    int updateSelectedByUserId(@Param("userId") Long userId, @Param("selected") Boolean selected);
}
