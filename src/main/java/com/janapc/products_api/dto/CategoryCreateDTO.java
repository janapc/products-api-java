package com.janapc.products_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoryCreateDTO(@NotNull @NotBlank String name) {
}