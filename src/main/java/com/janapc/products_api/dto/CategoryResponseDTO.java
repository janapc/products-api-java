package com.janapc.products_api.dto;

import java.util.Date;
import java.util.UUID;

public record CategoryResponseDTO(UUID id, String name, Date createdAt, Date updatedAt) {

}