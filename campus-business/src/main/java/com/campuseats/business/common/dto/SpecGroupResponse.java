package com.campuseats.business.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecGroupResponse {

    private Long id;
    private String name;
    private Integer sortOrder;
    private List<SpecValueResponse> values;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SpecValueResponse {
        private Long id;
        private String value;
        private Integer sortOrder;
    }
}
