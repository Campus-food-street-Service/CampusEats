package com.campuseats.business.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateRiderRequest {

    /** 登录账号 */
    @NotBlank(message = "登录账号不能为空")
    private String userName;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;

    /** 骑手真实姓名 */
    @NotBlank(message = "骑手姓名不能为空")
    private String realName;

    /** 手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 邮箱 */
    private String email;

    /** 备注 */
    private String remark;
}
