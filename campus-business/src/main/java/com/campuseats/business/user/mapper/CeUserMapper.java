package com.campuseats.business.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.user.domain.CeUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper接口
 */
@Mapper
public interface CeUserMapper extends BaseMapper<CeUser> {
}
