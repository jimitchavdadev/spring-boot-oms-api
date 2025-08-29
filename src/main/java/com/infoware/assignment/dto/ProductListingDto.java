package com.infoware.assignment.dto;

import com.infoware.assignment.model.Product;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductListingDto {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private String supplierName;

    public static ProductListingDto fromEntity(Product product) {
        ProductListingDto dto = new ProductListingDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setSupplierName(product.getSupplier().getUsername());
        return dto;
    }
}