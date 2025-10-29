package com.janapc.products_api;

import com.janapc.products_api.dto.CategoryResponseDTO;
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
import com.janapc.products_api.service.ProductService;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTests {

  private final ProductMapper mapper = new ProductMapper();
  @InjectMocks
  private ProductService productService;
  @Mock
  private ProductRepository productRepository;
  @Mock
  private CategoryRepository categoryRepository;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(productService, "mapper", mapper);
  }

  public Product createProductMock(UUID productId, UUID categoryId) {
    UUID mockProductId = productId != null ? productId : UUID.randomUUID();
    UUID mockCategoryId = categoryId != null ? categoryId : UUID.randomUUID();
    Category mockCategory = new Category(mockCategoryId, "test", new Date(), new Date());
    return new Product(mockProductId, "Product 1", "first product", 1, new BigDecimal("10.99"),
        mockCategory, new Date(), new Date());
  }

  @Test
  public void shouldRegisterProduct_whenValidDto_thenReturnResponse() {
    Product mockProduct = createProductMock(null, null);
    ProductCreateDTO dto = new ProductCreateDTO("Product 1", "first product", 1,
        new BigDecimal("10.99"), mockProduct.getCategory().getId());
    Mockito.when(categoryRepository.findById(dto.category()))
        .thenReturn(Optional.of(mockProduct.getCategory()));
    Mockito.when(productRepository.save(Mockito.any(Product.class))).thenReturn(mockProduct);
    ProductResponseDTO result = productService.registerProduct(dto);
    Assertions.assertNotNull(result);
    Assertions.assertInstanceOf(ProductResponseDTO.class, result);
    Assertions.assertNotNull(result.id());
    Assertions.assertEquals(dto.name(), result.name());
    Assertions.assertEquals(dto.description(), result.description());
    Assertions.assertEquals(dto.quantity(), result.quantity());
    Assertions.assertEquals(dto.price(), result.price());
    Assertions.assertEquals(dto.category(), result.category().id());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result.category());
    Assertions.assertNotNull(result.category().id());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());

    Mockito.verify(categoryRepository).findById(dto.category());
    Mockito.verify(productRepository).save(Mockito.any(Product.class));
  }

  @Test
  public void shouldRegisterProduct_whenCategoryNotFound_thenThrowNotFoundException() {
    ProductCreateDTO dto = new ProductCreateDTO("Product 1", "first product", 1,
        new BigDecimal("10.99"), UUID.fromString("677164c9-c9ee-4532-870d-4fb060f51167"));
    Mockito.when(categoryRepository.findById(dto.category())).thenReturn(Optional.empty());
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> productService.registerProduct(dto));
    Assertions.assertEquals("Category with resource " + dto.category() + " not found",
        thrown.getMessage());
    Mockito.verify(categoryRepository, Mockito.times(1)).findById(dto.category());
    Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
  }

  @Test
  public void shouldGetProducts_whenPageableProvided_thenReturnPagedResponse() {
    Pageable pageable = PageRequest.of(0, 1);
    Page<Product> mockProducts = new PageImpl<>(List.of(createProductMock(null, null)), pageable,
        1);
    Mockito.when(productRepository.findAll(pageable)).thenReturn(mockProducts);
    PagedResponseDTO<ProductResponseDTO> result = productService.getProducts(pageable);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(1, result.getContent().size());
    Assertions.assertInstanceOf(ProductResponseDTO.class, result.getContent().get(0));
    Assertions.assertEquals(0, result.getPage());
    Assertions.assertEquals(1, result.getSize());
    Assertions.assertEquals(1, result.getTotalPages());
    Assertions.assertEquals(1, result.getTotalElements());
    Mockito.verify(productRepository, Mockito.times(1)).findAll(pageable);
  }

  @Test
  public void shouldSearchProducts_whenNameBlank_thenCallRepositoryWithNullNameFilter() {
    Pageable pageable = PageRequest.of(0, 1);
    Product mockProduct = createProductMock(null, null);
    UUID mockCategoryId = mockProduct.getCategory().getId();
    Page<Product> mockProducts = new PageImpl<>(List.of(mockProduct), pageable, 1);
    Mockito.when(productRepository.searchBy(null, mockCategoryId, pageable))
        .thenReturn(mockProducts);
    PagedResponseDTO<ProductResponseDTO> result = productService.searchProducts(null,
        mockCategoryId, pageable);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(1, result.getContent().size());
    Assertions.assertInstanceOf(ProductResponseDTO.class, result.getContent().get(0));
    Assertions.assertEquals(0, result.getPage());
    Assertions.assertEquals(1, result.getSize());
    Assertions.assertEquals(1, result.getTotalPages());
    Assertions.assertEquals(1, result.getTotalElements());
    Mockito.verify(productRepository, Mockito.times(1)).searchBy(null, mockCategoryId, pageable);
  }

  @Test
  public void shouldSearchProducts_whenNameProvided_thenPassNameFilter() {
    Pageable pageable = PageRequest.of(0, 1);
    Product mockProduct = createProductMock(null, null);
    UUID mockCategoryId = mockProduct.getCategory().getId();
    Page<Product> mockProducts = new PageImpl<>(List.of(mockProduct), pageable, 1);
    Mockito.when(productRepository.searchBy("test", mockCategoryId, pageable))
        .thenReturn(mockProducts);
    PagedResponseDTO<ProductResponseDTO> result = productService.searchProducts("test",
        mockCategoryId, pageable);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(1, result.getContent().size());
    Assertions.assertInstanceOf(ProductResponseDTO.class, result.getContent().get(0));
    Assertions.assertEquals(0, result.getPage());
    Assertions.assertEquals(1, result.getSize());
    Assertions.assertEquals(1, result.getTotalPages());
    Assertions.assertEquals(1, result.getTotalElements());
    Mockito.verify(productRepository, Mockito.times(1)).searchBy("test", mockCategoryId, pageable);
  }

  @Test
  public void shouldGetProductById_whenExists_thenReturnResponse() {
    Product mockProduct = createProductMock(null, null);
    Mockito.when(productRepository.findById(mockProduct.getId()))
        .thenReturn(Optional.of(mockProduct));
    ProductResponseDTO result = productService.getProductById(mockProduct.getId());
    Assertions.assertNotNull(result);
    Assertions.assertInstanceOf(ProductResponseDTO.class, result);
    Assertions.assertNotNull(result.category());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result.category());
    Assertions.assertEquals(mockProduct.getName(), result.name());
    Assertions.assertEquals(mockProduct.getQuantity(), result.quantity());
    Assertions.assertEquals(mockProduct.getPrice(), result.price());
    Assertions.assertEquals(mockProduct.getDescription(), result.description());
    Assertions.assertNotNull(result.id());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());
    Mockito.verify(productRepository, Mockito.times(1)).findById(mockProduct.getId());
  }

  @Test
  public void shouldGetProductById_whenNotFound_thenThrowNotFoundException() {
    UUID mockId = UUID.randomUUID();
    Mockito.when(productRepository.findById(mockId)).thenReturn(Optional.empty());
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> productService.getProductById(mockId));
    Assertions.assertEquals("Product with resource " + mockId + " not found", thrown.getMessage());
    Mockito.verify(productRepository, Mockito.times(1)).findById(mockId);
  }

  @Test
  public void shouldUpdateProduct_whenAllFieldsProvided_thenUpdateAndReturnResponse() {
    Product mockProduct = createProductMock(null, null);
    ProductUpdateDTO dto = new ProductUpdateDTO("Product", "product", 2, new BigDecimal("11.99"),
        mockProduct.getCategory().getId());
    Mockito.when(categoryRepository.findById(dto.category()))
        .thenReturn(Optional.of(mockProduct.getCategory()));
    Mockito.when(productRepository.findById(mockProduct.getId()))
        .thenReturn(Optional.of(mockProduct));
    Mockito.when(productRepository.save(Mockito.any(Product.class))).thenReturn(mockProduct);
    ProductResponseDTO result = productService.updateProduct(mockProduct.getId(), dto);
    Assertions.assertNotNull(result);
    Assertions.assertNotNull(result.id());
    Assertions.assertInstanceOf(ProductResponseDTO.class, result);
    Assertions.assertEquals(dto.name(), result.name());
    Assertions.assertEquals(dto.description(), result.description());
    Assertions.assertEquals(dto.quantity(), result.quantity());
    Assertions.assertEquals(dto.price(), result.price());
    Assertions.assertEquals(dto.category(), result.category().id());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result.category());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());

    Mockito.verify(categoryRepository).findById(dto.category());
    Mockito.verify(productRepository).findById(mockProduct.getId());
    Mockito.verify(productRepository).save(Mockito.any(Product.class));
  }

  @Test
  public void shouldUpdateProduct_whenPartialUpdate_thenOnlyChangeProvidedFields() {
    Product mockProduct = createProductMock(null, null);
    ProductUpdateDTO dto = new ProductUpdateDTO(null, "product", 2, null, null);
    Mockito.when(productRepository.findById(mockProduct.getId()))
        .thenReturn(Optional.of(mockProduct));
    Mockito.when(productRepository.save(Mockito.any(Product.class))).thenReturn(mockProduct);
    ProductResponseDTO result = productService.updateProduct(mockProduct.getId(), dto);
    Assertions.assertNotNull(result);
    Assertions.assertInstanceOf(ProductResponseDTO.class, result);
    Assertions.assertEquals("Product 1", result.name());
    Assertions.assertEquals(dto.description(), result.description());
    Assertions.assertEquals(dto.quantity(), result.quantity());
    Assertions.assertEquals(new BigDecimal("10.99"), result.price());
    Assertions.assertNotNull(result.category().id());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result.category());
    Mockito.verify(categoryRepository, Mockito.never()).findById(Mockito.any());
    Mockito.verify(productRepository).findById(mockProduct.getId());
    Mockito.verify(productRepository).save(Mockito.any(Product.class));
  }

  @Test
  public void shouldUpdateProduct_whenCategoryNotFound_thenThrowNotFoundException() {
    Product mockProduct = createProductMock(null, null);
    UUID mockCategoryId = mockProduct.getCategory().getId();
    ProductUpdateDTO dto = new ProductUpdateDTO(null, "product", 2, null, mockCategoryId);
    Mockito.when(categoryRepository.findById(mockCategoryId)).thenReturn(Optional.empty());
    Mockito.when(productRepository.findById(mockProduct.getId()))
        .thenReturn(Optional.of(mockProduct));
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> productService.updateProduct(mockProduct.getId(), dto));
    Assertions.assertEquals("Category with resource " + mockCategoryId + " not found",
        thrown.getMessage());
    Mockito.verify(categoryRepository, Mockito.times(1)).findById(Mockito.any());
    Mockito.verify(productRepository, Mockito.times(1)).findById(Mockito.any());
    Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
  }

  @Test
  public void shouldUpdateProduct_whenProductNotFound_thenThrowNotFoundException() {
    Product mockProduct = createProductMock(null, null);
    ProductUpdateDTO dto = new ProductUpdateDTO(null, "product", 2, null, null);
    Mockito.when(productRepository.findById(mockProduct.getId())).thenReturn(Optional.empty());
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> productService.updateProduct(mockProduct.getId(), dto));
    Assertions.assertEquals("Product with resource " + mockProduct.getId() + " not found",
        thrown.getMessage());
    Mockito.verify(categoryRepository, Mockito.never()).findById(Mockito.any());
    Mockito.verify(productRepository, Mockito.times(1)).findById(Mockito.any());
    Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
  }

  @Test
  public void shouldRemoveProduct_whenCalled_thenInvokeRepositoryDeleteById() {
    UUID mockId = UUID.randomUUID();
    productService.removeProduct(mockId);
    Mockito.verify(productRepository, Mockito.times(1)).deleteById(mockId);
  }
}