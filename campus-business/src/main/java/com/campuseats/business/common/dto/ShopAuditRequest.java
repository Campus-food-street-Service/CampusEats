package com.campuseats.business.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopAuditRequest {

    @NotNull(message = "审核状态不能为空")
    @Pattern(regexp = "^[12]$", message = "审核状态只能为1(通过)或2(拒绝)")
    private String status;

    @Size(max = 500, message = "审核原因不能超过500个字符")
    private String reason;
}
