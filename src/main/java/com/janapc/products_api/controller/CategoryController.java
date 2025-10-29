package com.janapc.products_api.controller;

import com.janapc.products_api.dto.CategoryCreateDTO;
import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.dto.CategoryUpdateDTO;
import com.janapc.products_api.exception.ErrorResponse;
import com.janapc.products_api.model.Category;
import com.janapc.products_api.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
@Tag(name = "Category Manager" ,description = "APIs for managing categories")
@RequiredArgsConstructor
public class CategoryController {
  private final CategoryService categoryService;

  @Operation(summary = "Create a new category", description = "Add a new category to the database")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "Category created successfully",
          content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class))),
      @ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PostMapping
  public ResponseEntity<CategoryResponseDTO> createCategory(@RequestBody @Valid CategoryCreateDTO body) {
    CategoryResponseDTO newCategory = categoryService.createCategory(body);
    return ResponseEntity.status(HttpStatus.CREATED).body(newCategory);
  }


  @Operation(summary = "List all categories", description = "Retrieve paginated list of categories")
  @ApiResponse(responseCode = "200", description = "List of categories",
      content = @Content(schema = @Schema(implementation = PagedResponseDTO.class)))
  @GetMapping
  public ResponseEntity<PagedResponseDTO<CategoryResponseDTO>> getCategories(@RequestParam(value = "size", defaultValue = "10") Integer size, @RequestParam(value = "page", defaultValue = "0") Integer page) {
    Pageable pageable = PageRequest.of(page, size);
    return ResponseEntity.ok(categoryService.getCategories(pageable));
  }

  @Operation(summary = "Find category by ID", description = "Retrieve a category using its unique ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Category found",
          content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class))),
      @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/{id}")
  public ResponseEntity<CategoryResponseDTO> getCategoryById(@PathVariable(value = "id") UUID id) {
    return ResponseEntity.ok(categoryService.getCategoryById(id));
  }

  @Operation(summary = "Find category by name", description = "Retrieve a category using its name")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Category found",
          content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class))),
      @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/search")
  public ResponseEntity<CategoryResponseDTO> getCategoryByName(@RequestParam(value = "name") String name) {
    return ResponseEntity.ok(categoryService.getCategoryByName(name));
  }

  @Operation(summary = "Delete category", description = "Delete a category by its ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "Category deleted successfully", content = @Content),
      @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteById(@PathVariable(value = "id") UUID id) {
    categoryService.deleteCategoryById(id);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  @Operation(summary = "Update category", description = "Update category fields by ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Category updated successfully",
          content = @Content(schema = @Schema(implementation = CategoryResponseDTO.class))),
      @ApiResponse(responseCode = "400", description = "Invalid update data", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Category not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PatchMapping("/{id}")
  public ResponseEntity<CategoryResponseDTO> updateCategory(@PathVariable(value = "id") UUID id, @RequestBody @Valid CategoryUpdateDTO body) {
    return ResponseEntity.ok(categoryService.updateCategory(id, body));
  }
}