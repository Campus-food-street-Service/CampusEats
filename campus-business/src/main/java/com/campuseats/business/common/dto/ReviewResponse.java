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
public class ReviewResponse {

    private Long id;
    private Long orderId;
    private Long userId;
    private Long shopId;
    private Integer rating;
    private String content;
    private String images;
    private LocalDateTime createTime;
    private String nickname;
    private String avatar;
}
