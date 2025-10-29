package com.janapc.products_api.service;

import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.dto.ProductCreateDTO;
import com.janapc.products_api.dto.ProductResponseDTO;
import com.janapc.products_api.dto.ProductUpdateDTO;
import com.janapc.products_api.exception.NotFoundException;
import com.janapc.products_api.mapper.ProductMapper;
import com.janapc.products_api.model.Category;
import com.janapc.products_api.model.Product;
import com.janapc.products_api.repository.CategoryRepository;
import com.janapc.products_api.repository.ProductRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final ProductMapper mapper;

  public ProductResponseDTO registerProduct(ProductCreateDTO dto) {
    Category category = categoryRepository.findById(dto.category())
        .orElseThrow(() -> new NotFoundException("Category", dto.category().toString()));
    Product product = mapper.toEntity(dto, category);
    Product savedProduct = productRepository.save(product);
    return mapper.toResponse(savedProduct);
  }

  public PagedResponseDTO<ProductResponseDTO> getProducts(Pageable pageable) {
    Page<Product> products = productRepository.findAll(pageable);
    List<ProductResponseDTO> productResponseDTO = products.getContent().stream()
        .map(mapper::toResponse).toList();
    return new PagedResponseDTO<>(productResponseDTO, products.getNumber(), products.getSize(),
        products.getTotalElements(), products.getTotalPages(), products.isLast());
  }

  public PagedResponseDTO<ProductResponseDTO> searchProducts(String name, UUID category,
      Pageable pageable) {
    String nameFilter = (name == null || name.isBlank()) ? null : name;
    Page<Product> products = productRepository.searchBy(nameFilter, category, pageable);
    List<ProductResponseDTO> productResponseDTO = products.getContent().stream()
        .map(mapper::toResponse).toList();
    return new PagedResponseDTO<>(productResponseDTO, products.getNumber(), products.getSize(),
        products.getTotalElements(), products.getTotalPages(), products.isLast());
  }

  public ProductResponseDTO getProductById(UUID id) {
    Product product = productRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Product", id.toString()));
    return mapper.toResponse(product);
  }

  public ProductResponseDTO updateProduct(UUID id, ProductUpdateDTO product) {
    Product currentProduct = productRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Product", id.toString()));
    if (product.category() != null) {
      Category category = categoryRepository.findById(product.category())
          .orElseThrow(() -> new NotFoundException("Category", product.category().toString()));
      currentProduct.setCategory(category);
    }
    if (product.name() != null && !product.name().isBlank()) {
      currentProduct.setName(product.name());
    }
    if (product.description() != null && !product.description().isBlank()) {
      currentProduct.setDescription(product.description());
    }
    if (product.price() != null) {
      currentProduct.setPrice(product.price());
    }
    if (product.quantity() != null) {
      currentProduct.setQuantity(product.quantity());
    }
    Product savedProduct = productRepository.save(currentProduct);
    return mapper.toResponse(savedProduct);
  }

  public void removeProduct(UUID id) {
    productRepository.deleteById(id);
  }
}