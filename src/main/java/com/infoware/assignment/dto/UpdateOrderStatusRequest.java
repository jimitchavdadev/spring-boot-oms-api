package com.infoware.assignment.dto;

import com.infoware.assignment.model.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    @NotNull
    private OrderStatus newStatus;
}
