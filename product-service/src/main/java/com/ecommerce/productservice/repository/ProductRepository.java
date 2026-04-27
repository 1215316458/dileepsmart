package com.ecommerce.productservice.repository;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.enums.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // Derived queries — Spring generates SQL from method name
    List<Product> findByCategory(Category category);

    List<Product> findByNameContainingIgnoreCase(String keyword);

    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);

    List<Product> findByDeletedFalse();

    // Pagination
    Page<Product> findByDeletedFalse(Pageable pageable);

    // Cursor-based pagination
    Page<Product> findByIdGreaterThanAndDeletedFalseOrderByIdAsc(Long cursor, Pageable pageable);

    // JPQL — queries entities, not tables
    @Query("SELECT p FROM Product p WHERE p.stock < :threshold AND p.deleted = false")
    List<Product> findLowStock(@Param("threshold") int threshold);

    // Native SQL — raw database query
    @Query(value = "SELECT * FROM products WHERE category = :category AND price < :maxPrice AND deleted = false",
           nativeQuery = true)
    List<Product> findByCategoryAndMaxPrice(@Param("category") String category,
                                           @Param("maxPrice") BigDecimal maxPrice);
}
