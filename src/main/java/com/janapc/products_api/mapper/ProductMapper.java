package com.janapc.products_api.mapper;

import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.dto.ProductCreateDTO;
import com.janapc.products_api.dto.ProductResponseDTO;
import com.janapc.products_api.model.Category;
import com.janapc.products_api.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

  public Product toEntity(ProductCreateDTO dto, Category category) {
    Product product = new Product();
    product.setName(dto.name());
    product.setDescription(dto.description());
    product.setPrice(dto.price());
    product.setQuantity(dto.quantity());
    product.setCategory(category);
    return product;
  }

  public ProductResponseDTO toResponse(Product product) {
    CategoryResponseDTO categoryDTO = new CategoryResponseDTO(product.getCategory().getId(),
        product.getCategory().getName(), product.getCategory().getCreatedAt(),
        product.getCategory().getUpdatedAt());
    return new ProductResponseDTO(product.getId(), product.getName(), product.getDescription(),
        product.getQuantity(), product.getPrice(), categoryDTO, product.getCreatedAt(),
        product.getUpdatedAt());
  }

}