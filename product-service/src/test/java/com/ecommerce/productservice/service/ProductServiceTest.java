package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.CreateProductRequest;
import com.ecommerce.productservice.dto.UpdateProductRequest;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.enums.Category;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product laptop;
    private CreateProductRequest createRequest;
    private UpdateProductRequest updateRequest;

    @BeforeEach
    void setUp() {
        laptop = new Product("Laptop", "Gaming laptop", new BigDecimal("75999.00"), 25, Category.ELECTRONICS);

        createRequest = new CreateProductRequest();
        createRequest.setName("Laptop");
        createRequest.setDescription("Gaming laptop");
        createRequest.setPrice(new BigDecimal("75999.00"));
        createRequest.setStock(25);
        createRequest.setCategory(Category.ELECTRONICS);

        updateRequest = new UpdateProductRequest();
        updateRequest.setPrice(new BigDecimal("69999.00"));
    }

    // ========== CREATE ==========

    @Test
    void createProduct_shouldSaveAndReturnProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(laptop);

        Product result = productService.createProduct(createRequest);

        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("75999.00"));
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProduct_shouldMapAllFieldsFromRequest() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.createProduct(createRequest);

        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getDescription()).isEqualTo("Gaming laptop");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("75999.00"));
        assertThat(result.getStock()).isEqualTo(25);
        assertThat(result.getCategory()).isEqualTo(Category.ELECTRONICS);
    }

    // ========== GET BY ID ==========

    @Test
    void getProductById_shouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));

        Product result = productService.getProductById(1L);

        assertThat(result.getName()).isEqualTo("Laptop");
        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_shouldThrowWhenNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void getProductById_shouldThrowWhenProductIsDeleted() {
        laptop.setDeleted(true);
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));

        assertThatThrownBy(() -> productService.getProductById(1L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    // ========== GET ALL ==========

    @Test
    void getAllProducts_shouldReturnPagedResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(laptop), pageable, 1);
        when(productRepository.findByDeletedFalse(pageable)).thenReturn(page);

        Page<Product> result = productService.getAllProducts(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void getAllProducts_shouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(productRepository.findByDeletedFalse(pageable)).thenReturn(emptyPage);

        Page<Product> result = productService.getAllProducts(pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
    }

    // ========== UPDATE ==========

    @Test
    void updateProduct_shouldUpdateOnlyProvidedFields() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.updateProduct(1L, updateRequest);

        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("69999.00"));
        assertThat(result.getName()).isEqualTo("Laptop"); // unchanged
        assertThat(result.getStock()).isEqualTo(25);       // unchanged
    }

    @Test
    void updateProduct_shouldUpdateAllFieldsWhenProvided() {
        UpdateProductRequest fullUpdate = new UpdateProductRequest();
        fullUpdate.setName("Laptop Pro");
        fullUpdate.setDescription("Pro gaming laptop");
        fullUpdate.setPrice(new BigDecimal("99999.00"));
        fullUpdate.setStock(10);
        fullUpdate.setCategory(Category.ELECTRONICS);

        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.updateProduct(1L, fullUpdate);

        assertThat(result.getName()).isEqualTo("Laptop Pro");
        assertThat(result.getDescription()).isEqualTo("Pro gaming laptop");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("99999.00"));
        assertThat(result.getStock()).isEqualTo(10);
    }

    @Test
    void updateProduct_shouldThrowWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(999L, updateRequest))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void updateProduct_shouldNotUpdateNullFields() {
        UpdateProductRequest emptyUpdate = new UpdateProductRequest(); // all fields null

        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.updateProduct(1L, emptyUpdate);

        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("75999.00"));
        assertThat(result.getStock()).isEqualTo(25);
    }

    // ========== DELETE ==========

    @Test
    void deleteProduct_shouldSoftDelete() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        productService.deleteProduct(1L);

        assertThat(laptop.isDeleted()).isTrue();
        verify(productRepository).save(laptop);
    }

    @Test
    void deleteProduct_shouldThrowWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct(999L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    // ========== SEARCH ==========

    @Test
    @SuppressWarnings("unchecked")
    void searchProducts_shouldDelegateToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(laptop), pageable, 1);
        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<Product> result = productService.searchProducts(
                Category.ELECTRONICS, "laptop", null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(productRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchProducts_shouldWorkWithAllNullFilters() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(laptop), pageable, 1);
        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<Product> result = productService.searchProducts(null, null, null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    // ========== LOW STOCK ==========

    @Test
    void getLowStockProducts_shouldReturnProductsBelowThreshold() {
        Product lowStockProduct = new Product("Book", "Java", new BigDecimal("599"), 3, Category.BOOKS);
        when(productRepository.findLowStock(10)).thenReturn(List.of(lowStockProduct));

        List<Product> result = productService.getLowStockProducts(10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStock()).isLessThan(10);
    }

    @Test
    void getLowStockProducts_shouldReturnEmptyWhenNoneBelow() {
        when(productRepository.findLowStock(1)).thenReturn(List.of());

        List<Product> result = productService.getLowStockProducts(1);

        assertThat(result).isEmpty();
    }

    // ========== VERIFY INTERACTIONS ==========

    @Test
    void createProduct_shouldCallSaveExactlyOnce() {
        when(productRepository.save(any(Product.class))).thenReturn(laptop);

        productService.createProduct(createRequest);

        verify(productRepository, times(1)).save(any(Product.class));
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void deleteProduct_shouldCallFindByIdThenSave() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(productRepository.save(any(Product.class))).thenReturn(laptop);

        productService.deleteProduct(1L);

        verify(productRepository).findById(1L);
        verify(productRepository).save(laptop);
    }
}
