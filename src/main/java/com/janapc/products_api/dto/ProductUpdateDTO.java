package com.janapc.products_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductUpdateDTO(String name, String description, @Min(1) Integer quantity,
                               @DecimalMin("0.00") BigDecimal price, UUID category) {
}