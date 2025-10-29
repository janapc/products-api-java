package com.janapc.products_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.janapc.products_api.controller.ProductController;
import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.dto.ProductCreateDTO;
import com.janapc.products_api.dto.ProductResponseDTO;
import com.janapc.products_api.dto.ProductUpdateDTO;
import com.janapc.products_api.exception.NotFoundException;
import com.janapc.products_api.service.ProductService;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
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

@WebMvcTest(ProductController.class)
public class ProductControllerTests {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ProductService productService;

  public ProductResponseDTO createMockProductResponseDTO() {
    CategoryResponseDTO categoryResponseMock = new CategoryResponseDTO(UUID.randomUUID(),
        "Electronics", new Date(), new Date());
    return new ProductResponseDTO(UUID.randomUUID(), "Product 1", "Description 1", 10,
        new BigDecimal("10.99"), categoryResponseMock, new Date(), new Date());
  }

  @Test
  void shouldRegisterProduct_whenValidDto_thenReturns201AndResponse() throws Exception {
    ProductResponseDTO productResponseMock = createMockProductResponseDTO();
    Mockito.when(productService.registerProduct(Mockito.any(ProductCreateDTO.class)))
        .thenReturn(productResponseMock);
    ProductCreateDTO dto = new ProductCreateDTO("Product 1", "Description 1", 10,
        new BigDecimal("10.99"), productResponseMock.category().id());
    String productCreateJson = objectMapper.writeValueAsString(dto);
    mockMvc.perform(
            post("/products").contentType(MediaType.APPLICATION_JSON).content(productCreateJson))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(productResponseMock.id().toString()))
        .andExpect(jsonPath("$.name").value(productResponseMock.name()))
        .andExpect(jsonPath("$.description").value(productResponseMock.description()))
        .andExpect(jsonPath("$.price").value(productResponseMock.price()))
        .andExpect(jsonPath("$.quantity").value(productResponseMock.quantity()))
        .andExpect(jsonPath("$.category.id").exists())
        .andExpect(jsonPath("$.category.name").exists()).andExpect(jsonPath("$.createdAt").exists())
        .andExpect(jsonPath("$.updatedAt").exists());
    Mockito.verify(productService, Mockito.times(1))
        .registerProduct(Mockito.any(ProductCreateDTO.class));
  }

  @Test
  void shouldRegisterProduct_whenInvalidPayload_thenReturns400BadRequest() throws Exception {
    ProductCreateDTO dto = new ProductCreateDTO(null, "Description 1", 10, new BigDecimal("10.99"),
        null);
    String productCreateJson = objectMapper.writeValueAsString(dto);
    mockMvc.perform(
            post("/products").contentType(MediaType.APPLICATION_JSON).content(productCreateJson))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldGetProductById_whenProductExists_thenReturns200AndResponse() throws Exception {
    ProductResponseDTO productResponseMock = createMockProductResponseDTO();
    Mockito.when(productService.getProductById(Mockito.any(UUID.class)))
        .thenReturn(productResponseMock);
    mockMvc.perform(
            get("/products/{id}", productResponseMock.id()).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(productResponseMock.id().toString()))
        .andExpect(jsonPath("$.name").value(productResponseMock.name()))
        .andExpect(jsonPath("$.description").value(productResponseMock.description()))
        .andExpect(jsonPath("$.price").value(productResponseMock.price()))
        .andExpect(jsonPath("$.quantity").value(productResponseMock.quantity()))
        .andExpect(jsonPath("$.category.id").exists())
        .andExpect(jsonPath("$.category.name").exists()).andExpect(jsonPath("$.createdAt").exists())
        .andExpect(jsonPath("$.updatedAt").exists());
    Mockito.verify(productService, Mockito.times(1)).getProductById(Mockito.any(UUID.class));
  }

  @Test
  void shouldGetProductById_whenProductDoesNotExist_thenReturns404NotFound() throws Exception {
    UUID mockId = UUID.randomUUID();
    Mockito.doThrow(new NotFoundException("Product", mockId.toString())).when(productService)
        .getProductById(Mockito.any(UUID.class));
    mockMvc.perform(get("/products/{id}", mockId).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    Mockito.verify(productService, Mockito.times(1)).getProductById(Mockito.any(UUID.class));
  }

  @Test
  void shouldGetProducts_whenProductsExists_thenReturns200AndResponse() throws Exception {
    Pageable pageable = PageRequest.of(0, 1);
    Page<ProductResponseDTO> mockProducts = new PageImpl<>(List.of(createMockProductResponseDTO()),
        pageable, 1);
    PagedResponseDTO<ProductResponseDTO> productsMock = new PagedResponseDTO<>(
        mockProducts.getContent(), mockProducts.getNumber(), mockProducts.getSize(),
        mockProducts.getTotalElements(), mockProducts.getTotalPages(), mockProducts.isLast());
    Mockito.when(productService.getProducts(Mockito.any(Pageable.class))).thenReturn(productsMock);
    mockMvc.perform(get("/products").contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].id").exists()).andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(1)).andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.totalPages").value(1)).andExpect(jsonPath("$.last").value(true));
    Mockito.verify(productService, Mockito.times(1)).getProducts(Mockito.any(Pageable.class));
  }

  @Test
  void shouldSearchProducts_whenProductsExists_thenReturns200AndResponse() throws Exception {
    Pageable pageable = PageRequest.of(0, 1);
    Page<ProductResponseDTO> mockProducts = new PageImpl<>(List.of(createMockProductResponseDTO()),
        pageable, 1);
    PagedResponseDTO<ProductResponseDTO> productsMock = new PagedResponseDTO<>(
        mockProducts.getContent(), mockProducts.getNumber(), mockProducts.getSize(),
        mockProducts.getTotalElements(), mockProducts.getTotalPages(), mockProducts.isLast());
    Mockito.when(productService.searchProducts(Mockito.any(String.class), Mockito.any(UUID.class),
        Mockito.any(Pageable.class))).thenReturn(productsMock);
    mockMvc.perform(
            get("/products/search?name=test&category=c8071343-50c8-4f58-95a8-641b911d8670").contentType(
                MediaType.APPLICATION_JSON)).andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].id").exists()).andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(1)).andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.totalPages").value(1)).andExpect(jsonPath("$.last").value(true));
    Mockito.verify(productService, Mockito.times(1))
        .searchProducts(Mockito.any(String.class), Mockito.any(UUID.class),
            Mockito.any(Pageable.class));
  }


  @Test
  void shouldUpdateProduct_whenProductExists_thenReturns200AndResponse() throws Exception {
    ProductResponseDTO productMock = createMockProductResponseDTO();
    Mockito.when(
            productService.updateProduct(Mockito.any(UUID.class), Mockito.any(ProductUpdateDTO.class)))
        .thenReturn(productMock);
    ProductUpdateDTO dto = new ProductUpdateDTO(productMock.name(), productMock.description(),
        productMock.quantity(), productMock.price(), productMock.category().id());
    String json = objectMapper.writeValueAsString(dto);
    mockMvc.perform(
            patch("/products/{id}", productMock.id()).contentType(MediaType.APPLICATION_JSON)
                .content(json)).andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(productMock.id().toString()))
        .andExpect(jsonPath("$.name").value(productMock.name()))
        .andExpect(jsonPath("$.description").value(productMock.description()))
        .andExpect(jsonPath("$.price").value(productMock.price()))
        .andExpect(jsonPath("$.quantity").value(productMock.quantity()))
        .andExpect(jsonPath("$.category.id").exists())
        .andExpect(jsonPath("$.category.name").exists()).andExpect(jsonPath("$.createdAt").exists())
        .andExpect(jsonPath("$.updatedAt").exists());
    Mockito.verify(productService, Mockito.times(1))
        .updateProduct(Mockito.any(UUID.class), Mockito.any(ProductUpdateDTO.class));
  }

  @Test
  void shouldUpdateProduct_whenProductDoesNotExist_thenReturns404NotFound() throws Exception {
    UUID mockId = UUID.randomUUID();
    Mockito.doThrow(new NotFoundException("Product", mockId.toString())).when(productService)
        .updateProduct(Mockito.any(UUID.class), Mockito.any(ProductUpdateDTO.class));
    ProductUpdateDTO dto = new ProductUpdateDTO("test", null, null, null, UUID.randomUUID());
    String json = objectMapper.writeValueAsString(dto);
    mockMvc.perform(
            patch("/products/{id}", mockId).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isNotFound());
    Mockito.verify(productService, Mockito.times(1))
        .updateProduct(Mockito.any(UUID.class), Mockito.any(ProductUpdateDTO.class));
  }

  @Test
  void shouldRemoveProduct_whenProductExists_thenReturns204NoContent() throws Exception {
    UUID mockId = UUID.randomUUID();
    mockMvc.perform(delete("/products/{id}", mockId).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNoContent());
    Mockito.verify(productService, Mockito.times(1)).removeProduct(Mockito.any(UUID.class));
  }

  @Test
  void shouldRemoveProduct_whenProductDoesNotExist_thenReturns404NotFound() throws Exception {
    UUID mockId = UUID.randomUUID();
    Mockito.doThrow(new NotFoundException("Product", mockId.toString())).when(productService)
        .removeProduct(Mockito.any(UUID.class));
    mockMvc.perform(delete("/products/{id}", mockId).contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    Mockito.verify(productService, Mockito.times(1)).removeProduct(Mockito.any(UUID.class));
  }
}