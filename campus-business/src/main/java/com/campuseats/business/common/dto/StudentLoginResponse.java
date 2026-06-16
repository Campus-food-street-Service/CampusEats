package com.campuseats.business.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentLoginResponse {

    private Long userId;
    private String userName;
    private String nickName;
    private String phone;
    private String avatar;
    private String role;
    private String token;
}
