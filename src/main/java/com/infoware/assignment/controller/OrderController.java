package com.infoware.assignment.controller;

import com.infoware.assignment.config.AppUserDetails;
import com.infoware.assignment.dto.OrderResponseDto;
import com.infoware.assignment.dto.PlaceOrderRequestDto;
import com.infoware.assignment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<OrderResponseDto> placeOrder(@Valid @RequestBody PlaceOrderRequestDto request,
                                                       @AuthenticationPrincipal AppUserDetails currentUser) {
        var order = orderService.placeOrder(request, currentUser.getId());
        return new ResponseEntity<>(OrderResponseDto.fromEntity(order), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponseDto>> getMyOrders(@AuthenticationPrincipal AppUserDetails currentUser) {
        List<com.infoware.assignment.model.Order> orders;

        boolean isSupplier = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPPLIER"));

        if (isSupplier) {
            orders = orderService.getOrdersForSupplier(currentUser.getId());
        } else {
            orders = orderService.getOrdersForBuyer(currentUser.getId());
        }

        var orderDtos = orders.stream()
                .map(OrderResponseDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orderDtos);
    }
}