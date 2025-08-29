package com.infoware.assignment.controller;

import com.infoware.assignment.dto.AnalyticsResponse;
import com.infoware.assignment.dto.OrderResponseDto;
import com.infoware.assignment.dto.UpdateOrderStatusRequest;
import com.infoware.assignment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") 
public class AdminController {

    private final OrderService orderService;

    @PatchMapping("/orders/{orderId}/status")
    public ResponseEntity<OrderResponseDto> updateOrderStatus(
            @PathVariable Integer orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        var updatedOrder = orderService.updateOrderStatus(orderId, request.getNewStatus());
        return ResponseEntity.ok(OrderResponseDto.fromEntity(updatedOrder));
    }

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getOrderAnalytics() {
        var analytics = orderService.getAnalytics();
        return ResponseEntity.ok(analytics);
    }
}
