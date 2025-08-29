package com.infoware.assignment.controller;

import com.infoware.assignment.dto.CreateProductRequest;
import com.infoware.assignment.dto.JwtAuthenticationResponse;
import com.infoware.assignment.dto.OrderItemRequestDto;
import com.infoware.assignment.dto.PlaceOrderRequestDto;
import com.infoware.assignment.dto.SignInRequest;
import com.infoware.assignment.model.Inventory;
import com.infoware.assignment.model.Product;
import com.infoware.assignment.model.User;
import com.infoware.assignment.model.enums.UserRole;
import com.infoware.assignment.repository.InventoryRepository;
import com.infoware.assignment.repository.OrderRepository;
import com.infoware.assignment.repository.ProductRepository;
import com.infoware.assignment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderPlacementIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private TransactionTemplate transactionTemplate; // For programmatic transaction management

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void cleanup() {
        // Clean the database before each test
        transactionTemplate.execute(status -> {
            orderRepository.deleteAll();
            inventoryRepository.deleteAll();
            productRepository.deleteAll();
            userRepository.deleteAll();
            return null;
        });
    }

    @Test
    void placeOrder_Successfully() {
        // --- 1. SETUP ---
        // We run the setup in its own transaction that is guaranteed to commit.
        Product createdProduct = transactionTemplate.execute(status -> {
            User supplier = new User(null, "integ_supplier", passwordEncoder.encode("pw"), "is@test.com", UserRole.SUPPLIER);
            supplier = userRepository.save(supplier);

            User buyer = new User(null, "integ_buyer", passwordEncoder.encode("pw"), "ib@test.com", UserRole.BUYER);
            userRepository.save(buyer);

            Product product = new Product();
            product.setName("Integration Test Laptop");
            product.setDescription("A powerful laptop");
            product.setPrice(new BigDecimal("1500.00"));
            product.setSupplier(supplier);
            Product savedProduct = productRepository.save(product);

            Inventory inventory = new Inventory();
            inventory.setProduct(savedProduct);
            inventory.setQuantity(20);
            inventoryRepository.save(inventory);

            return savedProduct;
        });

        // --- 2. LOGIN BUYER ---
        // The user is now committed to the DB and visible to the API call.
        SignInRequest loginRequest = new SignInRequest();
        loginRequest.setUsername("integ_buyer");
        loginRequest.setPassword("pw");
        ResponseEntity<JwtAuthenticationResponse> loginResponse = restTemplate.postForEntity("/auth/signin", loginRequest, JwtAuthenticationResponse.class);
        String token = Objects.requireNonNull(loginResponse.getBody()).getToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        // --- 3. ACT ---
        OrderItemRequestDto itemDto = new OrderItemRequestDto();
        itemDto.setProductId(createdProduct.getId());
        itemDto.setQuantity(2);
        PlaceOrderRequestDto orderRequest = new PlaceOrderRequestDto();
        orderRequest.setItems(List.of(itemDto));
        HttpEntity<PlaceOrderRequestDto> requestEntity = new HttpEntity<>(orderRequest, headers);

        ResponseEntity<String> orderResponse = restTemplate.postForEntity("/orders", requestEntity, String.class);

        // --- 4. ASSERT ---
        assertEquals(HttpStatus.CREATED, orderResponse.getStatusCode());
        assertNotNull(orderResponse.getBody());
    }
}
