package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.CreateProductRequest;
import com.ecommerce.productservice.dto.UpdateProductRequest;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.enums.Category;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.repository.ProductRepository;
import com.ecommerce.productservice.specification.ProductSpecification;
import jakarta.annotation.PostConstruct;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Constructor injection — Spring auto-injects ProductRepository
    // No @Autowired needed when there's only one constructor
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product createProduct(CreateProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStock(),
                request.getCategory()
        );
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findByDeletedFalse(pageable);
    }

    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public Product updateProduct(Long id, UpdateProductRequest request) {
        Product product = getProductById(id);

        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getPrice() != null) product.setPrice(request.getPrice());
        if (request.getStock() != null) product.setStock(request.getStock());
        if (request.getCategory() != null) product.setCategory(request.getCategory());

        return productRepository.save(product);
    }

    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setDeleted(true);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Page<Product> searchProducts(Category category, String keyword,
                                        BigDecimal minPrice, BigDecimal maxPrice,
                                        Pageable pageable) {
        Specification<Product> spec = Specification
                .where(ProductSpecification.isNotDeleted())
                .and(ProductSpecification.hasCategory(category))
                .and(ProductSpecification.hasNameContaining(keyword))
                .and(ProductSpecification.hasPriceRange(minPrice, maxPrice));

        return productRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStock(threshold);
    }

    // Seed sample data — only runs in dev profile
    @PostConstruct
    @Profile("dev")
    public void seedData() {
        if (productRepository.count() > 0) return;

        productRepository.save(new Product("Laptop", "Gaming laptop", new BigDecimal("75999.00"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Phone", "Smartphone", new BigDecimal("49999.00"), 50, Category.ELECTRONICS));
        productRepository.save(new Product("T-Shirt", "Cotton t-shirt", new BigDecimal("999.00"), 200, Category.CLOTHING));
        productRepository.save(new Product("Java Book", "Head First Java", new BigDecimal("599.00"), 100, Category.BOOKS));
        productRepository.save(new Product("Football", "FIFA official", new BigDecimal("1499.00"), 30, Category.SPORTS));
    }
}
