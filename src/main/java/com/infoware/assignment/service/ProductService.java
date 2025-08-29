package com.infoware.assignment.service;

import com.infoware.assignment.dto.CreateProductRequest;
import com.infoware.assignment.dto.UpdateStockRequest;
import com.infoware.assignment.model.Inventory;
import com.infoware.assignment.model.Product;
import com.infoware.assignment.model.User;
import com.infoware.assignment.repository.InventoryRepository;
import com.infoware.assignment.repository.ProductRepository;
import com.infoware.assignment.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public Product createProduct(CreateProductRequest request, Integer supplierId) {
        log.info("Attempting to create product '{}' for supplier ID: {}", request.getName(), supplierId);
        User supplier = userRepository.findById(supplierId)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found"));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSupplier(supplier);
        Product savedProduct = productRepository.save(product);

        Inventory inventory = new Inventory();
        inventory.setProduct(savedProduct);
        inventory.setQuantity(request.getInitialQuantity());
        inventoryRepository.save(inventory);

        log.info("Successfully created Product ID: {} with initial stock: {}", savedProduct.getId(),
                request.getInitialQuantity());
        return savedProduct;
    }

    @Transactional
    public Inventory updateStock(Integer productId, UpdateStockRequest request, Integer supplierId) {
        log.info("Attempting to update stock for product ID: {} to quantity: {} by supplier ID: {}", productId,
                request.getQuantity(), supplierId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));

        if (!product.getSupplier().getId().equals(supplierId)) {
            throw new AccessDeniedException("You do not have permission to update stock for this product.");
        }

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found for product ID: " + productId));

        inventory.setQuantity(request.getQuantity());
        Inventory updatedInventory = inventoryRepository.save(inventory);
        log.info("Successfully updated stock for product ID: {}", productId);
        return updatedInventory;
    }

    public Page<Product> listAllProducts(Pageable pageable) {
        log.info("Fetching all products with pagination: page={}, size={}", pageable.getPageNumber(),
                pageable.getPageSize());
        return productRepository.findAll(pageable);
    }
}
