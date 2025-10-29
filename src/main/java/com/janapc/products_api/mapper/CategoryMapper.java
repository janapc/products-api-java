package com.janapc.products_api.mapper;

import com.janapc.products_api.dto.CategoryCreateDTO;
import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

  public Category toEntity(CategoryCreateDTO dto) {
    return new Category(dto.name());
  }

  public CategoryResponseDTO toResponse(Category category) {
    return new CategoryResponseDTO(category.getId(), category.getName(), category.getCreatedAt(),
        category.getUpdatedAt());
  }

}