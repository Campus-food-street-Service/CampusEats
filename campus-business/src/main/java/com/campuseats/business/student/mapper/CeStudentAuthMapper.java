package com.campuseats.business.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.business.student.domain.CeStudentAuth;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CeStudentAuthMapper extends BaseMapper<CeStudentAuth> {

    CeStudentAuth selectByUserId(@Param("userId") Long userId);
}
