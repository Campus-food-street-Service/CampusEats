package com.campuseats.business.student.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.student.domain.CeStudent;
import com.campuseats.business.student.mapper.CeStudentMapper;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class StudentAuthService extends ServiceImpl<CeStudentMapper, CeStudent> {

    @Autowired
    private CeUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public CeUser register(String phone, String password, String nickName) {
        Long existingCount = userMapper.selectCount(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, phone));
        if (existingCount > 0) {
            throw new BusinessException("该手机号已注册");
        }

        CeUser user = new CeUser();
        user.setPhone(phone);
        user.setUserName(phone);
        user.setNickName(nickName != null ? nickName : "用户" + phone.substring(7));
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("user");
        user.setStatus("0");
        user.setCreateTime(java.time.LocalDateTime.now());
        userMapper.insert(user);

        CeStudent student = new CeStudent();
        student.setUserId(user.getId());
        student.setPhone(phone);
        student.setStudentName(nickName);
        student.setStatus("0");
        student.setDelFlag("0");
        student.setCreateTime(new Date());
        baseMapper.insert(student);

        return user;
    }

    public CeUser login(String phone, String password) {
        CeUser user = userMapper.selectOne(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, phone));
        if (user == null) {
            throw new BusinessException("手机号或密码错误");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("手机号或密码错误");
        }
        if ("1".equals(user.getStatus())) {
            throw new BusinessException("该账号已被停用");
        }
        return user;
    }
}
