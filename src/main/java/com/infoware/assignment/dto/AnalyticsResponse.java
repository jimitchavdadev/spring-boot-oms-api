package com.infoware.assignment.dto;

import com.infoware.assignment.model.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {
    private Map<OrderStatus, Long> ordersByStatus;
}
