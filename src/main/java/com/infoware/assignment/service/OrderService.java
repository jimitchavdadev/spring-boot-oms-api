package com.infoware.assignment.service;

import com.infoware.assignment.dto.AnalyticsResponse;
import com.infoware.assignment.dto.OrderItemRequestDto;
import com.infoware.assignment.dto.OrderResponseDto;
import com.infoware.assignment.dto.PlaceOrderRequestDto;
import com.infoware.assignment.exception.InsufficientStockException;
import com.infoware.assignment.model.*;
import com.infoware.assignment.model.enums.OrderStatus;
import com.infoware.assignment.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j // <-- Add Lombok annotation for logging
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public Order placeOrder(PlaceOrderRequestDto request, Integer buyerId) {
        log.info("Attempting to place new order for buyer ID: {}", buyerId);
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new EntityNotFoundException("Buyer not found"));
        Order order = new Order();
        order.setBuyer(buyer);
        order.setStatus(OrderStatus.PENDING);
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderItemRequestDto itemDto : request.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + itemDto.getProductId()));
            Inventory inventory = inventoryRepository.findByProductId(itemDto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Inventory not found for product: " + itemDto.getProductId()));
            if (inventory.getQuantity() < itemDto.getQuantity()) {
                throw new InsufficientStockException("Not enough stock for product: " + product.getName()
                        + ". Requested: " + itemDto.getQuantity() + ", Available: " + inventory.getQuantity());
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setOrder(order);
            orderItem.setQuantityOrdered(itemDto.getQuantity());
            orderItem.setPricePerUnit(product.getPrice());
            orderItems.add(orderItem);
            totalPrice = totalPrice.add(product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
        }
        order.setOrderItems(orderItems);
        order.setTotalPrice(totalPrice);
        Order savedOrder = orderRepository.save(order);
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(savedOrder);
        history.setStatus(OrderStatus.PENDING);
        orderStatusHistoryRepository.save(history);
        log.info("Successfully placed new order ID: {} for buyer ID: {}", savedOrder.getId(), buyerId);
        return savedOrder;
    }

    @Transactional
    public Order updateOrderStatus(Integer orderId, OrderStatus newStatus) {
        log.info("Attempting to update status for order ID: {} to {}", orderId, newStatus);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));
        validateStatusTransition(order.getStatus(), newStatus);
        if (newStatus == OrderStatus.APPROVED && order.getStatus() == OrderStatus.PENDING) {
            log.info("Deducting stock for approved order ID: {}", orderId);
            deductStockForOrder(order);
        }
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(updatedOrder);
        history.setStatus(newStatus);
        orderStatusHistoryRepository.save(history);
        log.info("Successfully updated status for order ID: {} to {}", orderId, newStatus);
        String destination = "/topic/orders/" + orderId;
        messagingTemplate.convertAndSend(destination, OrderResponseDto.fromEntity(updatedOrder));
        return updatedOrder;
    }

    // ... all other methods remain the same ...
    public List<Order> getOrdersForSupplier(Integer supplierId) { return orderRepository.findOrdersBySupplierId(supplierId); }
    public List<Order> getOrdersForBuyer(Integer buyerId) { return orderRepository.findByBuyerId(buyerId); }
    private void deductStockForOrder(Order order) { for (OrderItem item : order.getOrderItems()) { Inventory inventory = inventoryRepository.findByProductId(item.getProduct().getId()).orElseThrow(() -> new EntityNotFoundException("Inventory not found for product during stock deduction.")); if (inventory.getQuantity() < item.getQuantityOrdered()) { throw new InsufficientStockException("Stock for " + item.getProduct().getName() + " changed. Not enough stock to approve order."); } inventory.setQuantity(inventory.getQuantity() - item.getQuantityOrdered()); inventoryRepository.save(inventory); } }
    private void validateStatusTransition(OrderStatus current, OrderStatus next) { if (current == OrderStatus.FULFILLED || current == OrderStatus.CANCELLED) { throw new IllegalStateException("Cannot change status of a completed or cancelled order."); } if (current == OrderStatus.PENDING && !(next == OrderStatus.APPROVED || next == OrderStatus.CANCELLED)) { throw new IllegalStateException("A PENDING order can only be moved to APPROVED or CANCELLED."); } if (current == OrderStatus.APPROVED && !(next == OrderStatus.FULFILLED || next == OrderStatus.CANCELLED)) { throw new IllegalStateException("An APPROVED order can only be moved to FULFILLED or CANCELLED."); } }
    public AnalyticsResponse getAnalytics() { log.info("Fetching admin analytics data"); List<Object[]> results = orderRepository.countOrdersByStatus(); Map<OrderStatus, Long> ordersByStatus = new EnumMap<>(OrderStatus.class); for (Object[] result : results) { ordersByStatus.put((OrderStatus) result[0], (Long) result[1]); } return AnalyticsResponse.builder().ordersByStatus(ordersByStatus).build(); }
}
