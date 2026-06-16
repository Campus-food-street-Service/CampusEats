package com.campuseats.business.common.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaveSpecRequest {

    @NotNull(message = "规格组不能为null")
    @NotEmpty(message = "规格组不能为空")
    @Valid
    private List<SpecGroupRequest> specGroups;
}
