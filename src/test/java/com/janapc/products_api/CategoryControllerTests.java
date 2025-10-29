package com.janapc.products_api;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.janapc.products_api.controller.CategoryController;
import com.janapc.products_api.dto.CategoryCreateDTO;
import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.dto.CategoryUpdateDTO;
import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.exception.NotFoundException;
import com.janapc.products_api.service.CategoryService;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


@WebMvcTest(CategoryController.class)
public class CategoryControllerTests {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CategoryService categoryService;

  public CategoryResponseDTO createCategoryResponseMock(UUID id, String name) {
    UUID categoryId = id != null ? id : UUID.randomUUID();
    String categoryName = name != null ? name : "Electronics";
    return new CategoryResponseDTO(categoryId, categoryName, new Date(), new Date());
  }

  @Test
  public void shouldCreateCategory_whenValidDto_thenReturnCreatedAndBody() throws Exception {
    CategoryResponseDTO categoryResponseMock = createCategoryResponseMock(null, null);
    Mockito.when(categoryService.createCategory(Mockito.any(CategoryCreateDTO.class)))
        .thenReturn(categoryResponseMock);
    String requestJson = objectMapper.writeValueAsString(Map.of("name", "Electronics"));
    mockMvc.perform(
            post("/categories").contentType(MediaType.APPLICATION_JSON).content(requestJson))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(categoryResponseMock.id().toString()))
        .andExpect(jsonPath("$.name").value(categoryResponseMock.name()));
    Mockito.verify(categoryService, Mockito.times(1))
        .createCategory(Mockito.any(CategoryCreateDTO.class));
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldCreateCategory_whenInvalidDto_thenReturnBadRequest() throws Exception {
    String requestJson = objectMapper.writeValueAsString(Map.of("name", ""));
    mockMvc.perform(
            post("/categories").contentType(MediaType.APPLICATION_JSON).content(requestJson))
        .andExpect(status().isBadRequest());
    Mockito.verifyNoInteractions(categoryService);
  }

  @Test
  public void shouldGetCategories_whenNoParams_thenReturnPagedDefault() throws Exception {
    Pageable pageable = PageRequest.of(0, 10);
    Page<CategoryResponseDTO> mockCategories = new PageImpl<>(
        List.of(createCategoryResponseMock(null, null)), pageable, 1);
    PagedResponseDTO<CategoryResponseDTO> pagedResponseMock = new PagedResponseDTO<>(
        mockCategories.getContent(), mockCategories.getNumber(), mockCategories.getSize(),
        mockCategories.getTotalElements(), mockCategories.getTotalPages(), mockCategories.isLast());
    Mockito.when(categoryService.getCategories(pageable)).thenReturn(pagedResponseMock);
    mockMvc.perform(get("/categories").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content.length()").value(1)).andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(10)).andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.totalPages").value(1)).andExpect(jsonPath("$.last").value(true));
    Mockito.verify(categoryService, Mockito.times(1)).getCategories(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldGetCategories_whenParamsProvided_thenPassPageableToService() throws Exception {
    Pageable pageable = PageRequest.of(2, 5);
    Page<CategoryResponseDTO> mockCategories = new PageImpl<>(
        List.of(createCategoryResponseMock(null, null)), pageable, 1);
    PagedResponseDTO<CategoryResponseDTO> pagedResponseMock = new PagedResponseDTO<>(
        mockCategories.getContent(), mockCategories.getNumber(), mockCategories.getSize(),
        mockCategories.getTotalElements(), mockCategories.getTotalPages(), mockCategories.isLast());
    Mockito.when(categoryService.getCategories(pageable)).thenReturn(pagedResponseMock);
    mockMvc.perform(get("/categories?size=5&page=2").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content.length()").value(1)).andExpect(jsonPath("$.page").value(2))
        .andExpect(jsonPath("$.size").value(5)).andExpect(jsonPath("$.totalElements").value(11))
        .andExpect(jsonPath("$.totalPages").value(3)).andExpect(jsonPath("$.last").value(true));
    Mockito.verify(categoryService, Mockito.times(1)).getCategories(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldGetCategoryById_whenExists_thenReturnOkWithDto() throws Exception {
    UUID id = UUID.randomUUID();
    CategoryResponseDTO categoryResponseMock = createCategoryResponseMock(id, null);
    Mockito.when(categoryService.getCategoryById(Mockito.any(UUID.class)))
        .thenReturn(categoryResponseMock);
    mockMvc.perform(get("/categories/" + id).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(categoryResponseMock.id().toString()))
        .andExpect(jsonPath("$.name").value(categoryResponseMock.name()));
    Mockito.verify(categoryService, Mockito.times(1)).getCategoryById(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldGetCategoryById_whenNotFound_thenReturnNotFound() throws Exception {
    UUID id = UUID.randomUUID();
    Mockito.when(categoryService.getCategoryById(Mockito.any(UUID.class)))
        .thenThrow(new NotFoundException("Category", id.toString()));
    mockMvc.perform(get("/categories/" + id).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    Mockito.verify(categoryService, Mockito.times(1)).getCategoryById(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldGetCategoryByName_whenExists_thenReturnOkWithDto() throws Exception {
    UUID id = UUID.randomUUID();
    CategoryResponseDTO categoryResponseMock = createCategoryResponseMock(id, null);
    Mockito.when(categoryService.getCategoryByName(Mockito.any(String.class)))
        .thenReturn(categoryResponseMock);
    mockMvc.perform(
            get("/categories/search?name=Electronics").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(categoryResponseMock.id().toString()))
        .andExpect(jsonPath("$.name").value(categoryResponseMock.name()));
    Mockito.verify(categoryService, Mockito.times(1)).getCategoryByName(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldGetCategoryByName_whenNotFound_thenReturnNotFound() throws Exception {
    Mockito.when(categoryService.getCategoryByName(Mockito.any(String.class)))
        .thenThrow(new NotFoundException("Category", "test"));
    mockMvc.perform(get("/categories/search?name=test").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    Mockito.verify(categoryService, Mockito.times(1)).getCategoryByName(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldDeleteById_whenExists_thenReturnNoContentAndCallService() throws Exception {
    UUID id = UUID.randomUUID();
    mockMvc.perform(delete("/categories/" + id).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNoContent());
    Mockito.verify(categoryService, Mockito.times(1)).deleteCategoryById(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldDeleteById_whenNotFound_thenReturnNotFound() throws Exception {
    UUID id = UUID.randomUUID();
    Mockito.doThrow(new NotFoundException("Category", id.toString())).when(categoryService)
        .deleteCategoryById(id);
    mockMvc.perform(delete("/categories/" + id).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    Mockito.verify(categoryService, Mockito.times(1)).deleteCategoryById(Mockito.any());
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldUpdateCategory_whenValidDto_thenReturnOkWithUpdatedDto() throws Exception {
    UUID id = UUID.randomUUID();
    CategoryResponseDTO categoryResponseMock = createCategoryResponseMock(null, "Electronics 1");
    Mockito.when(categoryService.updateCategory(Mockito.any(UUID.class),
        Mockito.any(CategoryUpdateDTO.class))).thenReturn(categoryResponseMock);
    String requestJson = objectMapper.writeValueAsString(Map.of("name", "Electronics 1"));
    mockMvc.perform(
            patch("/categories/" + id).contentType(MediaType.APPLICATION_JSON).content(requestJson))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(categoryResponseMock.id().toString()))
        .andExpect(jsonPath("$.name").value(categoryResponseMock.name()));
    Mockito.verify(categoryService, Mockito.times(1))
        .updateCategory(Mockito.any(UUID.class), Mockito.any(CategoryUpdateDTO.class));
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldUpdateCategory_whenNotFound_thenReturnNotFound() throws Exception {
    UUID id = UUID.randomUUID();
    String requestJson = objectMapper.writeValueAsString(Map.of("name", "Electronics 1"));
    Mockito.doThrow(new NotFoundException("Category", id.toString())).when(categoryService)
        .updateCategory(Mockito.any(UUID.class), Mockito.any(CategoryUpdateDTO.class));
    mockMvc.perform(
            patch("/categories/" + id).contentType(MediaType.APPLICATION_JSON).content(requestJson))
        .andExpect(status().isNotFound());
    Mockito.verify(categoryService, Mockito.times(1))
        .updateCategory(Mockito.any(UUID.class), Mockito.any(CategoryUpdateDTO.class));
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldReturnAppropriateStatus_whenServiceThrowsUnexpectedError_thenInternalServerError()
      throws Exception {
    UUID id = UUID.randomUUID();
    Mockito.doThrow(new RuntimeException("Unexpected failure")).when(categoryService)
        .deleteCategoryById(Mockito.any(UUID.class));
    mockMvc.perform(delete("/categories/" + id).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isInternalServerError());
    Mockito.verify(categoryService, Mockito.times(1)).deleteCategoryById(Mockito.any(UUID.class));
    Mockito.verifyNoMoreInteractions(categoryService);
  }

  @Test
  public void shouldReturnBadRequest_whenValidationFails() throws Exception {
    String invalidBody = """
        {
          "name": ""
        }
        """;
    mockMvc.perform(
            post("/categories").contentType(MediaType.APPLICATION_JSON).content(invalidBody))
        .andExpect(status().isBadRequest());
  }

}