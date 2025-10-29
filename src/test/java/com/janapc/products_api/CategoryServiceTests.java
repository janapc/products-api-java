package com.janapc.products_api;

import com.janapc.products_api.dto.CategoryCreateDTO;
import com.janapc.products_api.dto.CategoryResponseDTO;
import com.janapc.products_api.dto.CategoryUpdateDTO;
import com.janapc.products_api.dto.PagedResponseDTO;
import com.janapc.products_api.exception.NotFoundException;
import com.janapc.products_api.mapper.CategoryMapper;
import com.janapc.products_api.model.Category;
import com.janapc.products_api.repository.CategoryRepository;
import com.janapc.products_api.service.CategoryService;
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
public class CategoryServiceTests {

  private final CategoryMapper mapper = new CategoryMapper();
  @InjectMocks
  private CategoryService categoryService;
  @Mock
  private CategoryRepository categoryRepository;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(categoryService, "mapper", mapper);
  }

  public Category createCategoryMock(UUID id) {
    UUID categoryId = id != null ? id : UUID.randomUUID();
    return new Category(categoryId, "test", new Date(), new Date());
  }

  @Test
  public void shouldCreateCategory_whenValidDto_thenReturnResponse() {
    CategoryCreateDTO dto = new CategoryCreateDTO("test");
    Category mockCategory = createCategoryMock(null);
    Mockito.when(categoryRepository.save(Mockito.any(Category.class))).thenReturn(mockCategory);
    CategoryResponseDTO result = categoryService.createCategory(dto);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(mockCategory.getId(), result.id());
    Assertions.assertEquals(mockCategory.getName(), result.name());
    Assertions.assertEquals(mockCategory.getCreatedAt(), result.createdAt());
    Assertions.assertEquals(mockCategory.getUpdatedAt(), result.updatedAt());
  }

  @Test
  public void shouldCreateCategory_whenMapperReturnsNull_thenThrowException() {
    var spyMapper = Mockito.spy(mapper);
    Mockito.doReturn(null).when(spyMapper).toEntity(Mockito.isNull());
    ReflectionTestUtils.setField(categoryService, "mapper", spyMapper);
    Mockito.when(categoryRepository.save(Mockito.any()))
        .thenThrow(new IllegalStateException("Category is null"));
    Assertions.assertThrows(IllegalStateException.class,
        () -> categoryService.createCategory(null));
    Mockito.verify(categoryRepository).save(Mockito.isNull());
  }

  @Test
  public void shouldGetCategories_whenPageableProvided_thenReturnPagedResponse() {
    Pageable pageable = PageRequest.of(0, 1);
    Category mockCategory = createCategoryMock(null);
    Page<Category> mockCategories = new PageImpl<>(List.of(mockCategory), pageable, 1);
    Mockito.when(categoryRepository.findAll(pageable)).thenReturn(mockCategories);
    PagedResponseDTO<CategoryResponseDTO> result = categoryService.getCategories(pageable);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(1, result.getContent().size());
    Assertions.assertEquals(1, result.getSize());
    Assertions.assertEquals(0, result.getPage());
    Assertions.assertEquals(1, result.getTotalPages());
    Assertions.assertEquals(1, result.getTotalElements());
    Assertions.assertNotNull(result.getContent().get(0));
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result.getContent().get(0));
    Mockito.verify(categoryRepository).findAll(pageable);
  }

  @Test
  public void shouldGetCategoryById_whenExists_thenReturnResponse() {
    Category mockCategory = createCategoryMock(UUID.randomUUID());
    UUID mockId = mockCategory.getId();
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.of(mockCategory));
    CategoryResponseDTO result = categoryService.getCategoryById(mockId);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(mockId, result.id());
    Assertions.assertEquals("test", result.name());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result);
    Mockito.verify(categoryRepository).findById(mockId);
  }

  @Test
  public void shouldGetCategoryById_whenNotFound_thenThrowNotFoundException() {
    UUID mockId = UUID.randomUUID();
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.empty());
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> categoryService.getCategoryById(mockId));
    Assertions.assertEquals("Category with resource " + mockId + " not found", thrown.getMessage());
    Mockito.verify(categoryRepository).findById(mockId);
  }

  @Test
  public void shouldGetCategoryByName_whenExists_thenReturnResponse() {
    String mockName = "test";
    Category mockCategory = createCategoryMock(null);
    Mockito.when(categoryRepository.findByName(mockName)).thenReturn(Optional.of(mockCategory));
    CategoryResponseDTO result = categoryService.getCategoryByName(mockName);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(mockCategory.getId(), result.id());
    Assertions.assertEquals(mockName, result.name());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result);
    Mockito.verify(categoryRepository).findByName(mockName);
  }

  @Test
  public void shouldGetCategoryByName_whenNotFound_thenThrowNotFoundException() {
    String mockName = "test";
    Mockito.when(categoryRepository.findByName(mockName)).thenReturn(Optional.empty());
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> categoryService.getCategoryByName(mockName));
    Assertions.assertEquals("Category with resource " + mockName + " not found",
        thrown.getMessage());
    Mockito.verify(categoryRepository).findByName(mockName);
  }

  @Test
  public void shouldDeleteCategoryById_whenCalled_thenInvokeRepositoryDelete() {
    UUID mockId = UUID.randomUUID();
    Category mockCategory = createCategoryMock(mockId);
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.of(mockCategory));
    categoryService.deleteCategoryById(mockId);
    Mockito.verify(categoryRepository, Mockito.times(1)).deleteById(mockId);
  }

  @Test
  public void shouldDeleteCategoryById_whenNotFound_thenThrowNotFoundException() {
    UUID mockId = UUID.randomUUID();
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.empty());
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> categoryService.deleteCategoryById(mockId));
    Assertions.assertEquals("Category with resource " + mockId + " not found",
        thrown.getMessage());
    Mockito.verify(categoryRepository, Mockito.times(1)).findById(Mockito.any(UUID.class));
    Mockito.verify(categoryRepository, Mockito.never()).deleteById(Mockito.any(UUID.class));
  }

  @Test
  public void shouldUpdateCategory_whenNameProvided_thenUpdateAndReturnResponse() {
    UUID mockId = UUID.randomUUID();
    Category mockCategory = createCategoryMock(mockId);
    Category mockCategory2 = createCategoryMock(mockId);
    mockCategory2.setName("test 1");
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.of(mockCategory));
    Mockito.when(categoryRepository.save(Mockito.any(Category.class))).thenReturn(mockCategory2);
    CategoryUpdateDTO dto = new CategoryUpdateDTO("test 1");
    CategoryResponseDTO result = categoryService.updateCategory(mockId, dto);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(mockId, result.id());
    Assertions.assertEquals(dto.name(), result.name());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result);
    Mockito.verify(categoryRepository, Mockito.times(1)).findById(mockId);
    Mockito.verify(categoryRepository).save(Mockito.any(Category.class));
  }

  @Test
  public void shouldUpdateCategory_whenNameIsNullOrBlank_thenReturningExistingCategory() {
    UUID mockId = UUID.randomUUID();
    Category mockCategory = createCategoryMock(mockId);
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.of(mockCategory));
    CategoryUpdateDTO dto = new CategoryUpdateDTO(null);
    CategoryResponseDTO result = categoryService.updateCategory(mockId, dto);
    Assertions.assertNotNull(result);
    Assertions.assertEquals(mockId, result.id());
    Assertions.assertEquals(mockCategory.getName(), result.name());
    Assertions.assertNotNull(result.createdAt());
    Assertions.assertNotNull(result.updatedAt());
    Assertions.assertInstanceOf(CategoryResponseDTO.class, result);
    Mockito.verify(categoryRepository, Mockito.times(1)).findById(mockId);
  }

  @Test
  public void shouldUpdateCategory_whenNotFound_thenThrowNotFoundException() {
    UUID mockId = UUID.randomUUID();
    Mockito.when(categoryRepository.findById(mockId)).thenReturn(Optional.empty());
    CategoryUpdateDTO dto = new CategoryUpdateDTO("test 1");
    NotFoundException thrown = Assertions.assertThrows(NotFoundException.class,
        () -> categoryService.updateCategory(mockId, dto));
    Assertions.assertEquals("Category with resource " + mockId + " not found", thrown.getMessage());
    Mockito.verify(categoryRepository, Mockito.times(1)).findById(mockId);
    Mockito.verify(categoryRepository, Mockito.never()).save(Mockito.any());
  }
}