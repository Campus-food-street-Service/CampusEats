package com.campuseats.business.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.student.domain.CeStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CeStudentMapper extends BaseMapper<CeStudent> {

    CeStudent selectByOpenId(@Param("openId") String openId);

    CeStudent selectByPhone(@Param("phone") String phone);
}
