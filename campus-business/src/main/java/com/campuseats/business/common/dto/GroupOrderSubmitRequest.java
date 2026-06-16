package com.campuseats.business.common.dto;

import lombok.Data;

import java.util.List;

@Data
public class GroupOrderSubmitRequest {
    private List<GroupOrderItemRequest> items;
}
