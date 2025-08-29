package com.infoware.assignment.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateProductRequest {
    private String name;
    private String description;
    private int initialQuantity;
    private BigDecimal price;
}