package com.infoware.assignment.controller;

import com.infoware.assignment.config.AppUserDetails;
import com.infoware.assignment.dto.CreateProductRequest;
import com.infoware.assignment.dto.ProductDto;
import com.infoware.assignment.dto.ProductListingDto;
import com.infoware.assignment.dto.UpdateStockRequest;
import com.infoware.assignment.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('SUPPLIER')")
    public ResponseEntity<ProductDto> addProduct(@RequestBody CreateProductRequest request, @AuthenticationPrincipal AppUserDetails currentUser) {
        var product = productService.createProduct(request, currentUser.getId());
        return new ResponseEntity<>(ProductDto.fromEntity(product), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('SUPPLIER')")
    public ResponseEntity<String> updateStock(
            @PathVariable("id") Integer productId,
            @RequestBody UpdateStockRequest request,
            @AuthenticationPrincipal AppUserDetails currentUser) {
        productService.updateStock(productId, request, currentUser.getId());
        return ResponseEntity.ok("Stock updated successfully for product ID: " + productId);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<ProductListingDto>> browseProducts(@PageableDefault(size = 10) Pageable pageable) {
        var productPage = productService.listAllProducts(pageable);
        var productDtoPage = productPage.map(ProductListingDto::fromEntity);
        return ResponseEntity.ok(productDtoPage);
    }
}