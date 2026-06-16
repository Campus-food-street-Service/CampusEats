package com.campuseats.business.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantLoginResponse {

    private Long userId;
    private String userName;
    private String nickName;
    private String phone;
    private String avatar;
    private String role;
    private Long shopId;
    private String shopName;
    private String shopStatus;
    private LocalDateTime createTime;
}
