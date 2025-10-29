package com.janapc.products_api.controller;

import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.dto.ProductCreateDTO;
import com.janapc.products_api.dto.ProductResponseDTO;
import com.janapc.products_api.dto.ProductUpdateDTO;
import com.janapc.products_api.exception.ErrorResponse;
import com.janapc.products_api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

  private final ProductService productService;

  @Operation(summary = "Create a new product", description = "Register a new product in the system")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Product created successfully",
          content = @Content(schema = @Schema(implementation = ProductResponseDTO.class))),
      @ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PostMapping
  public ResponseEntity<ProductResponseDTO> registerProduct(
      @RequestBody @Valid ProductCreateDTO body) {
    ProductResponseDTO product = productService.registerProduct(body);
    return ResponseEntity.status(HttpStatus.CREATED).body(product);
  }

  @Operation(summary = "List all products", description = "Retrieve a paginated list of all products")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "List of products retrieved successfully",
          content = @Content(schema = @Schema(implementation = PagedResponseDTO.class)))
  })
  @GetMapping
  public ResponseEntity<PagedResponseDTO<ProductResponseDTO>> getProducts(
      @RequestParam(value = "size", defaultValue = "10") Integer size,
      @RequestParam(value = "page", defaultValue = "0") Integer page) {
    Pageable pageable = PageRequest.of(page, size);
    PagedResponseDTO<ProductResponseDTO> products = productService.getProducts(pageable);
    return ResponseEntity.ok(products);
  }


  @Operation(summary = "Search products", description = "Search products by name and/or category")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Products found",
          content = @Content(schema = @Schema(implementation = PagedResponseDTO.class))),
      @ApiResponse(responseCode = "400", description = "Invalid query parameters", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/search")
  public ResponseEntity<PagedResponseDTO<ProductResponseDTO>> searchProducts(
      @RequestParam(value = "name", required = false) String name,
      @RequestParam(value = "category", required = false) UUID category,
      @RequestParam(value = "size", defaultValue = "10") Integer size,
      @RequestParam(value = "page", defaultValue = "0") Integer page) {
    Pageable pageable = PageRequest.of(page, size);
    PagedResponseDTO<ProductResponseDTO> products = productService.searchProducts(name, category,
        pageable);
    return ResponseEntity.ok(products);
  }

  @Operation(summary = "Get product by ID", description = "Retrieve a product using its unique identifier")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Product found",
          content = @Content(schema = @Schema(implementation = ProductResponseDTO.class))),
      @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/{id}")
  public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable(value = "id") UUID id) {
    ProductResponseDTO product = productService.getProductById(id);
    return ResponseEntity.ok(product);
  }

  @Operation(summary = "Update product", description = "Partially update product data")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Product updated successfully",
          content = @Content(schema = @Schema(implementation = ProductResponseDTO.class))),
      @ApiResponse(responseCode = "400", description = "Invalid update data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PatchMapping("/{id}")
  public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable(value = "id") UUID id,
      @RequestBody @Valid ProductUpdateDTO body) {
    ProductResponseDTO product = productService.updateProduct(id, body);
    return ResponseEntity.ok(product);
  }

  @Operation(summary = "Delete product", description = "Remove a product by its ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Product removed successfully", content = @Content),
      @ApiResponse(responseCode = "404", description = "Product not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> removeProduct(@PathVariable(value = "id") UUID id) {
    productService.removeProduct(id);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}