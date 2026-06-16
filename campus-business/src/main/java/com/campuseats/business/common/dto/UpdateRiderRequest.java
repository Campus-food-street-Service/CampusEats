package com.campuseats.business.common.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateRiderRequest {

    /** 骑手真实姓名 */
    private String realName;

    /** 手机号 */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 邮箱 */
    private String email;

    /** 昵称 */
    private String nickName;

    /** 骑手状态: 0=在线, 1=忙碌, 2=离线, 3=休息中 */
    private String status;

    /** 备注 */
    private String remark;
}
