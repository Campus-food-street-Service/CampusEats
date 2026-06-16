package com.campuseats.business.common.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartUpdateRequest {

    @Min(value = 1, message = "数量不能小于1")
    private Integer quantity;

    private Boolean selected;
}
