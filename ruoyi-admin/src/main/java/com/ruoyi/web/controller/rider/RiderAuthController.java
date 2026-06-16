package com.ruoyi.web.controller.rider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.framework.web.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rider")
public class RiderAuthController extends BaseController {

    @Autowired
    private CeUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public AjaxResult login(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");
        if (phone == null || password == null) {
            return error("手机号和密码不能为空");
        }

        CeUser user = userMapper.selectOne(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, phone));
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return error("手机号或密码错误");
        }
        if (!"rider".equals(user.getRole())) {
            return error("该账号不是骑手账号");
        }
        if ("1".equals(user.getStatus())) {
            return error("该账号已被停用");
        }

        SysUser sysUser = new SysUser();
        sysUser.setUserId(user.getId());
        sysUser.setUserName(user.getPhone());
        sysUser.setPassword(user.getPassword());
        sysUser.setStatus("0");
        LoginUser loginUser = new LoginUser(user.getId(), null, sysUser, Collections.emptySet());
        String token = tokenService.createToken(loginUser);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("phone", user.getPhone());
        data.put("nickName", user.getNickName());
        data.put("role", user.getRole());
        return success(data);
    }
}
