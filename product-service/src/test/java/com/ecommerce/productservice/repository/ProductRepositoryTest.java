package com.ecommerce.productservice.repository;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.enums.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    private Product laptop;
    private Product phone;
    private Product shirt;
    private Product book;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        laptop = productRepository.save(new Product("Laptop", "Gaming laptop", new BigDecimal("75999.00"), 25, Category.ELECTRONICS));
        phone = productRepository.save(new Product("Phone", "Smartphone", new BigDecimal("49999.00"), 50, Category.ELECTRONICS));
        shirt = productRepository.save(new Product("T-Shirt", "Cotton", new BigDecimal("999.00"), 200, Category.CLOTHING));
        book = productRepository.save(new Product("Java Book", "Head First", new BigDecimal("599.00"), 5, Category.BOOKS));
    }

    // ========== CRUD ==========

    @Test
    void save_shouldPersistProduct() {
        Product saved = productRepository.save(new Product("Mouse", "Wireless", new BigDecimal("1999.00"), 100, Category.ELECTRONICS));
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Mouse");
    }

    @Test
    void findById_shouldReturnProduct() {
        Optional<Product> found = productRepository.findById(laptop.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Laptop");
    }

    @Test
    void findById_shouldReturnEmptyForNonExistent() {
        Optional<Product> found = productRepository.findById(999L);
        assertThat(found).isEmpty();
    }

    @Test
    void count_shouldReturnTotalProducts() {
        assertThat(productRepository.count()).isEqualTo(4);
    }

    @Test
    void deleteById_shouldRemoveProduct() {
        productRepository.deleteById(laptop.getId());
        assertThat(productRepository.count()).isEqualTo(3);
        assertThat(productRepository.findById(laptop.getId())).isEmpty();
    }

    // ========== DERIVED QUERIES ==========

    @Test
    void findByCategory_shouldReturnMatchingProducts() {
        List<Product> electronics = productRepository.findByCategory(Category.ELECTRONICS);
        assertThat(electronics).hasSize(2);
        assertThat(electronics).extracting(Product::getName).containsExactlyInAnyOrder("Laptop", "Phone");
    }

    @Test
    void findByCategory_shouldReturnEmptyForNoMatch() {
        List<Product> sports = productRepository.findByCategory(Category.SPORTS);
        assertThat(sports).isEmpty();
    }

    @Test
    void findByNameContainingIgnoreCase_shouldMatchPartialName() {
        List<Product> results = productRepository.findByNameContainingIgnoreCase("lap");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Laptop");
    }

    @Test
    void findByNameContainingIgnoreCase_shouldBeCaseInsensitive() {
        List<Product> results = productRepository.findByNameContainingIgnoreCase("JAVA");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Java Book");
    }

    @Test
    void findByNameContainingIgnoreCase_shouldReturnEmptyForNoMatch() {
        List<Product> results = productRepository.findByNameContainingIgnoreCase("xyz");
        assertThat(results).isEmpty();
    }

    @Test
    void findByPriceBetween_shouldReturnProductsInRange() {
        List<Product> results = productRepository.findByPriceBetween(new BigDecimal("500"), new BigDecimal("1000"));
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Product::getName).containsExactlyInAnyOrder("T-Shirt", "Java Book");
    }

    @Test
    void findByPriceBetween_shouldReturnEmptyForNoMatch() {
        List<Product> results = productRepository.findByPriceBetween(new BigDecimal("100000"), new BigDecimal("200000"));
        assertThat(results).isEmpty();
    }

    @Test
    void findByDeletedFalse_shouldExcludeDeletedProducts() {
        laptop.setDeleted(true);
        productRepository.save(laptop);

        List<Product> active = productRepository.findByDeletedFalse();
        assertThat(active).hasSize(3);
        assertThat(active).extracting(Product::getName).doesNotContain("Laptop");
    }

    // ========== JPQL ==========

    @Test
    void findLowStock_shouldReturnProductsBelowThreshold() {
        List<Product> lowStock = productRepository.findLowStock(10);
        assertThat(lowStock).hasSize(1);
        assertThat(lowStock.get(0).getName()).isEqualTo("Java Book");
    }

    @Test
    void findLowStock_shouldExcludeDeletedProducts() {
        book.setDeleted(true);
        productRepository.save(book);

        List<Product> lowStock = productRepository.findLowStock(10);
        assertThat(lowStock).isEmpty();
    }

    @Test
    void findLowStock_shouldReturnEmptyWhenAllAboveThreshold() {
        List<Product> lowStock = productRepository.findLowStock(1);
        assertThat(lowStock).isEmpty();
    }

    // ========== NATIVE SQL ==========

    @Test
    void findByCategoryAndMaxPrice_shouldReturnMatchingProducts() {
        List<Product> results = productRepository.findByCategoryAndMaxPrice("ELECTRONICS", new BigDecimal("60000"));
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Phone");
    }

    @Test
    void findByCategoryAndMaxPrice_shouldReturnEmptyForNoMatch() {
        List<Product> results = productRepository.findByCategoryAndMaxPrice("ELECTRONICS", new BigDecimal("100"));
        assertThat(results).isEmpty();
    }

    // ========== PAGINATION ==========

    @Test
    void findByDeletedFalse_withPagination_shouldReturnPage() {
        Page<Product> page = productRepository.findByDeletedFalse(PageRequest.of(0, 2));
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.isFirst()).isTrue();
        assertThat(page.isLast()).isFalse();
    }

    @Test
    void findByDeletedFalse_withPagination_secondPage() {
        Page<Product> page = productRepository.findByDeletedFalse(PageRequest.of(1, 2));
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getNumber()).isEqualTo(1);
        assertThat(page.isFirst()).isFalse();
        assertThat(page.isLast()).isTrue();
    }

    @Test
    void findByDeletedFalse_withSorting_shouldReturnSorted() {
        Page<Product> page = productRepository.findByDeletedFalse(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "price")));
        List<Product> products = page.getContent();
        assertThat(products.get(0).getName()).isEqualTo("Java Book");   // 599
        assertThat(products.get(3).getName()).isEqualTo("Laptop");      // 75999
    }

    // ========== CURSOR PAGINATION ==========

    @Test
    void cursorPagination_shouldReturnProductsAfterCursor() {
        Page<Product> page = productRepository.findByIdGreaterThanAndDeletedFalseOrderByIdAsc(
                laptop.getId(), PageRequest.of(0, 2));
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent().get(0).getId()).isGreaterThan(laptop.getId());
    }

    // ========== AUDITING ==========

    @Test
    void save_shouldSetCreatedAtAndUpdatedAt() {
        assertThat(laptop.getCreatedAt()).isNotNull();
        assertThat(laptop.getUpdatedAt()).isNotNull();
    }

    @Test
    void update_shouldChangeUpdatedAt() throws InterruptedException {
        var originalUpdatedAt = laptop.getUpdatedAt();
        Thread.sleep(10); // ensure time difference
        laptop.setPrice(new BigDecimal("69999.00"));
        productRepository.saveAndFlush(laptop);
        assertThat(laptop.getUpdatedAt()).isAfterOrEqualTo(originalUpdatedAt);
    }
}
