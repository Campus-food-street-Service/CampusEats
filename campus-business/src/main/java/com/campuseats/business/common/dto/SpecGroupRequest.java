package com.campuseats.business.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecGroupRequest {

    @NotBlank(message = "规格组名称不能为空")
    @Size(max = 50, message = "规格组名称不能超过50个字符")
    private String name;

    @NotEmpty(message = "规格值不能为空")
    private List<@NotBlank(message = "规格值不能为空") @Size(max = 100) String> values;
}
