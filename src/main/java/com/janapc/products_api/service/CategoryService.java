package com.janapc.products_api.service;

import com.janapc.products_api.dto.CategoryCreateDTO;
import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.dto.CategoryUpdateDTO;
import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.exception.NotFoundException;
import com.janapc.products_api.mapper.CategoryMapper;
import com.janapc.products_api.model.Category;
import com.janapc.products_api.repository.CategoryRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {
  private static final String notFoundCategoryType = "Category";
  private final CategoryRepository categoryRepository;
  private final CategoryMapper mapper;

  public CategoryResponseDTO createCategory(CategoryCreateDTO dto) {
    Category category = mapper.toEntity(dto);
    Category savedCategory = categoryRepository.save(category);
    return mapper.toResponse(savedCategory);
  }

  public PagedResponseDTO<CategoryResponseDTO> getCategories(Pageable pageable) {
    Page<Category> categories =  categoryRepository.findAll(pageable);
    List<CategoryResponseDTO> categoryResponseDTO = categories.getContent().stream().map(mapper::toResponse).toList();
    return new PagedResponseDTO<>(categoryResponseDTO, categories.getNumber(), categories.getSize(), categories.getTotalElements(), categories.getTotalPages(), categories.isLast());
  }

  public CategoryResponseDTO getCategoryById(UUID id) {
    Category category = categoryRepository.findById(id).orElseThrow(() -> new NotFoundException(notFoundCategoryType, id.toString()));
    return mapper.toResponse(category);
  }

  public CategoryResponseDTO getCategoryByName(String name) {
    Category category = categoryRepository.findByName(name).orElseThrow(() -> new NotFoundException(notFoundCategoryType, name));
    return mapper.toResponse(category);
  }

  public void deleteCategoryById(UUID id) {
    categoryRepository.findById(id).orElseThrow(() -> new NotFoundException(notFoundCategoryType, id.toString()));
    categoryRepository.deleteById(id);
  }

  public CategoryResponseDTO updateCategory(UUID id, CategoryUpdateDTO dto) {
    Category category = categoryRepository.findById(id).orElseThrow(() -> new NotFoundException(notFoundCategoryType, id.toString()));
    if (dto.name() == null || dto.name().isBlank()) {
      return mapper.toResponse(category);
    }
    category.setName(dto.name());
    Category savedCategory = categoryRepository.save(category);
    return mapper.toResponse(savedCategory);
  }
}