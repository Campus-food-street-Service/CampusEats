package com.ruoyi.web.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.framework.web.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant")
public class MerchantAuthController extends BaseController {

    @Autowired
    private CeUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private CeShopService shopService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
        if (!"merchant".equals(user.getRole())) {
            return error("该账号不是商家账号");
        }
        if ("1".equals(user.getStatus())) {
            return error("该账号已被停用");
        }

        // 通过 phone 找 sys_user，用 sys_user.user_id 查店铺和生成 token
        // 因为 ce_shop.user_id 和 MerchantOrderController 都绑的是 sys_user.user_id
        // 通过手机号找 sys_user，用其 user_id 关联 ce_shop
        Long tokenUserId = user.getId();
        try {
            Long sysUserId = jdbcTemplate.queryForObject(
                    "SELECT user_id FROM sys_user WHERE phonenumber = ? LIMIT 1", Long.class, phone);
            if (sysUserId != null) tokenUserId = sysUserId;
        } catch (Exception ignored) {}

        CeShop shop = shopService.getOne(
                new LambdaQueryWrapper<CeShop>().eq(CeShop::getUserId, tokenUserId).last("LIMIT 1"));

        SysUser loginSysUser = new SysUser();
        loginSysUser.setUserId(tokenUserId);
        loginSysUser.setUserName(user.getPhone());
        loginSysUser.setPassword(user.getPassword());
        loginSysUser.setStatus("0");
        LoginUser loginUser = new LoginUser(tokenUserId, null, loginSysUser, Collections.emptySet());
        String token = tokenService.createToken(loginUser);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("phone", user.getPhone());
        data.put("nickName", user.getNickName());
        data.put("role", user.getRole());
        if (shop != null) {
            data.put("shopId", shop.getId());
            data.put("shopName", shop.getName());
        }
        return success(data);
    }
}
