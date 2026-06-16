package com.campuseats.business.common.dto;

import lombok.Data;

@Data
public class ReviewCreateRequest {

    private Long orderId;
    private Integer rating;
    private String content;
    private String images;
}
