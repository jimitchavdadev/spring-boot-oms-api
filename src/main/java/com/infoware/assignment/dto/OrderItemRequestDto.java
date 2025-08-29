package com.infoware.assignment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderItemRequestDto {
    @NotNull
    private Integer productId;

    @NotNull
    @Min(1)
    private Integer quantity;
}