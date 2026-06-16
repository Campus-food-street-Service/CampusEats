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
public class RiderResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String nickName;
    private String realName;
    private String phone;
    private String email;
    private String status;
    private String role;
    private Double latitude;
    private Double longitude;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
