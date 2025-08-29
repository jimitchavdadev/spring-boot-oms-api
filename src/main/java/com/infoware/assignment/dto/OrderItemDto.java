package com.infoware.assignment.dto;

import com.infoware.assignment.model.OrderItem;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItemDto {
    private String productName;
    private Integer quantityOrdered;
    private BigDecimal pricePerUnit;

    public static OrderItemDto fromEntity(OrderItem item) {
        OrderItemDto dto = new OrderItemDto();
        dto.setProductName(item.getProduct().getName());
        dto.setQuantityOrdered(item.getQuantityOrdered());
        dto.setPricePerUnit(item.getPricePerUnit());
        return dto;
    }
}