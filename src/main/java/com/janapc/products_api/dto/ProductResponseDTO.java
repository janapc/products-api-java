package com.janapc.products_api.dto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;


public record ProductResponseDTO(UUID id, String name, String description, Integer quantity,
                                 BigDecimal price, CategoryResponseDTO category, Date createdAt,
                                 Date updatedAt) {

}