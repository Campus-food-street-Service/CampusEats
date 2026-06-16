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
public class PublicShopResponse {

    private Long id;
    private String name;
    private String description;
    private String phone;
    private String address;
    private String logo;
    private Long campusId;
    private String businessStatus;
    private Double latitude;
    private Double longitude;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Double distance;
}
