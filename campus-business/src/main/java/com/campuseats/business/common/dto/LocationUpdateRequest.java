package com.campuseats.business.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LocationUpdateRequest {

    /** 纬度 */
    @NotNull(message = "纬度不能为空")
    private Double latitude;

    /** 经度 */
    @NotNull(message = "经度不能为空")
    private Double longitude;
}
