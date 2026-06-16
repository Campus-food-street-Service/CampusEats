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
public class BuildingResponse {

    private Long id;
    private String name;
    private Long campusId;
    private String campusName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
