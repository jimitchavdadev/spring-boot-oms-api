package com.infoware.assignment.dto;

import com.infoware.assignment.model.Order;
import com.infoware.assignment.model.enums.OrderStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class OrderResponseDto {
    private Integer orderId;
    private String buyerUsername;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private Instant createdAt;
    private List<OrderItemDto> items;

    public static OrderResponseDto fromEntity(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setOrderId(order.getId());
        dto.setBuyerUsername(order.getBuyer().getUsername());
        dto.setStatus(order.getStatus());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setItems(order.getOrderItems().stream()
                .map(OrderItemDto::fromEntity)
                .collect(Collectors.toList()));
        return dto;
    }
}