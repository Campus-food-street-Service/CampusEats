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
public class ShopResponse {

    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
    private String phone;
    private String address;
    private String logo;
    private Long campusId;
    private String status;
    private String businessStatus;
    private String reason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
