package com.janapc.products_api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;


public record ProductCreateDTO(@NotNull @NotBlank @Size(max = 100, message = "Name cannot exceed 100") String name,
                               @NotNull @NotBlank @Size(max = 512, message = "Description cannot exceed 512") String description,
                               @NotNull @Min(1) Integer quantity, @NotNull @DecimalMin("0.00") BigDecimal price,
                               @NotNull UUID category) {
}