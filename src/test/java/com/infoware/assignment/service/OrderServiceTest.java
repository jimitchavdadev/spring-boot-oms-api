package com.infoware.assignment.service;

import com.infoware.assignment.dto.PlaceOrderRequestDto;
import com.infoware.assignment.dto.OrderItemRequestDto;
import com.infoware.assignment.exception.InsufficientStockException;
import com.infoware.assignment.model.*;
import com.infoware.assignment.model.enums.OrderStatus;
import com.infoware.assignment.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private OrderStatusHistoryRepository orderStatusHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private OrderService orderService;

    private User mockBuyer;
    private Product mockProduct;
    private Inventory mockInventory;

    @BeforeEach
    void setUp() {
        mockBuyer = new User();
        mockBuyer.setId(1);
        mockBuyer.setUsername("test_buyer");

        mockProduct = new Product();
        mockProduct.setId(101);
        mockProduct.setName("Test Product");
        mockProduct.setPrice(new BigDecimal("50.00"));

        mockInventory = new Inventory();
        mockInventory.setId(1);
        mockInventory.setProduct(mockProduct);
        mockInventory.setQuantity(100);
    }

    @Test
    void placeOrder_Success() {
        var itemRequest = new OrderItemRequestDto();
        itemRequest.setProductId(101);
        itemRequest.setQuantity(10);
        var orderRequest = new PlaceOrderRequestDto();
        orderRequest.setItems(List.of(itemRequest));
        when(userRepository.findById(1)).thenReturn(Optional.of(mockBuyer));
        when(productRepository.findById(101)).thenReturn(Optional.of(mockProduct));
        when(inventoryRepository.findByProductId(101)).thenReturn(Optional.of(mockInventory));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.placeOrder(orderRequest, 1);

        assertNotNull(result);
        assertEquals(OrderStatus.PENDING, result.getStatus());
        assertEquals(0, new BigDecimal("500.00").compareTo(result.getTotalPrice()));
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderStatusHistoryRepository, times(1)).save(any(OrderStatusHistory.class));
    }

    @Test
    void placeOrder_Fails_When_InsufficientStock() {
        mockInventory.setQuantity(5);
        var itemRequest = new OrderItemRequestDto();
        itemRequest.setProductId(101);
        itemRequest.setQuantity(10);
        var orderRequest = new PlaceOrderRequestDto();
        orderRequest.setItems(List.of(itemRequest));
        when(userRepository.findById(1)).thenReturn(Optional.of(mockBuyer));
        when(productRepository.findById(101)).thenReturn(Optional.of(mockProduct));
        when(inventoryRepository.findByProductId(101)).thenReturn(Optional.of(mockInventory));

        assertThrows(InsufficientStockException.class, () -> orderService.placeOrder(orderRequest, 1));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_Approved_Success_DeductsStock() {
        // Arrange
        Order mockOrder = new Order();
        mockOrder.setId(201);
        mockOrder.setStatus(OrderStatus.PENDING);
        mockOrder.setBuyer(mockBuyer); // <-- FIX: Set the buyer on the mock order

        OrderItem mockItem = new OrderItem();
        mockItem.setProduct(mockProduct);
        mockItem.setQuantityOrdered(5);
        mockOrder.setOrderItems(List.of(mockItem));

        when(orderRepository.findById(201)).thenReturn(Optional.of(mockOrder));
        when(inventoryRepository.findByProductId(101)).thenReturn(Optional.of(mockInventory));
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);

        // Act
        orderService.updateOrderStatus(201, OrderStatus.APPROVED);

        // Assert
        assertEquals(95, mockInventory.getQuantity());
        assertEquals(OrderStatus.APPROVED, mockOrder.getStatus());
        verify(inventoryRepository, times(1)).save(mockInventory);
        verify(orderStatusHistoryRepository, times(1)).save(any(OrderStatusHistory.class));
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/orders/201"), any(Object.class));
    }
}
