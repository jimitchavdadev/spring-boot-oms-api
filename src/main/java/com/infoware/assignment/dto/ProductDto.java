package com.infoware.assignment.dto;

import com.infoware.assignment.model.Product;
import lombok.Data;

@Data
public class ProductDto {
    private Integer id;
    private String name;
    private String description;

    public static ProductDto fromEntity(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        return dto;
    }
}