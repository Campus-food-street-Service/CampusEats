package com.campuseats.business.common.dto;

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
public class CategorySortRequest {

    @NotEmpty(message = "排序列表不能为空")
    private List<SortItem> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SortItem {
        @NotNull(message = "分类ID不能为空")
        private Long id;
        @NotNull(message = "排序值不能为空")
        private Integer sortOrder;
    }
}
