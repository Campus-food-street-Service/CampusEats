package com.ruoyi.web.controller.student;

import com.campuseats.business.common.dto.StudentLoginRequest;
import com.campuseats.business.common.dto.StudentLoginResponse;
import com.campuseats.business.common.dto.StudentRegisterRequest;
import com.campuseats.business.student.service.StudentAuthService;
import com.campuseats.business.user.domain.CeUser;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.framework.web.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
public class AuthController extends BaseController {

    @Autowired
    private StudentAuthService studentAuthService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/register")
    public AjaxResult register(@Valid @RequestBody StudentRegisterRequest request) {
        CeUser user = studentAuthService.register(request.getPhone(), request.getPassword(), request.getNickName());
        String token = generateToken(user);
        return success(buildResponse(user, token));
    }

    @PostMapping("/login")
    public AjaxResult login(@Valid @RequestBody StudentLoginRequest request) {
        CeUser user = studentAuthService.login(request.getPhone(), request.getPassword());

        // 商家角色需要用 sys_user.userId 生成 token（MerchantOrderController 依赖它）
        Long tokenUserId = user.getId();
        if ("merchant".equals(user.getRole())) {
            try {
                Long sysUserId = jdbcTemplate.queryForObject(
                        "SELECT user_id FROM sys_user WHERE phonenumber = ? LIMIT 1", Long.class, user.getPhone());
                if (sysUserId != null) tokenUserId = sysUserId;
            } catch (Exception ignored) {}
        }

        String token = generateTokenWithUserId(user, tokenUserId);
        return success(buildResponse(user, token));
    }

    private String generateToken(CeUser ceUser) {
        return generateTokenWithUserId(ceUser, ceUser.getId());
    }

    private String generateTokenWithUserId(CeUser ceUser, Long userId) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(userId);
        sysUser.setUserName(ceUser.getPhone());
        sysUser.setPassword(ceUser.getPassword());
        sysUser.setStatus("0");
        LoginUser loginUser = new LoginUser(userId, null, sysUser, Collections.emptySet());
        return tokenService.createToken(loginUser);
    }

    private StudentLoginResponse buildResponse(CeUser user, String token) {
        return StudentLoginResponse.builder()
                .userId(user.getId())
                .userName(user.getUserName())
                .nickName(user.getNickName())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .token(token)
                .build();
    }
}
