package com.campuseats.business.common.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantShopUpdateRequest {

    @Size(max = 100, message = "店铺名称不能超过100个字符")
    private String name;

    @Size(max = 500, message = "店铺描述不能超过500个字符")
    private String description;

    @Size(max = 200, message = "店铺地址不能超过200个字符")
    private String address;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private Long campusId;
}
