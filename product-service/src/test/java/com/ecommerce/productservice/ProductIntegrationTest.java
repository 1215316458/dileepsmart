package com.ecommerce.productservice;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.enums.Category;
import com.ecommerce.productservice.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    // ========== FULL CRUD FLOW ==========

    @Test
    void fullCrudFlow() throws Exception {
        // CREATE
        String createJson = """
                {
                    "name": "Laptop",
                    "description": "Gaming laptop",
                    "price": 75999.00,
                    "stock": 25,
                    "category": "ELECTRONICS"
                }
                """;

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.name").value("Laptop"))
                .andReturn().getResponse().getContentAsString();

        Long productId = objectMapper.readTree(response).get("data").get("id").asLong();

        // READ
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Laptop"))
                .andExpect(jsonPath("$.data.createdAt").exists());

        // UPDATE
        String updateJson = """
                {
                    "name": "Laptop Pro",
                    "price": 69999.00
                }
                """;

        mockMvc.perform(put("/api/products/" + productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Laptop Pro"))
                .andExpect(jsonPath("$.data.price").value(69999.00));

        // DELETE (soft)
        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isOk());

        // Verify soft deleted — GET should return 404
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isNotFound());

        // Verify still in DB but marked deleted
        Product deleted = productRepository.findById(productId).orElseThrow();
        assertThat(deleted.isDeleted()).isTrue();
    }

    // ========== CREATE INTEGRATION ==========

    @Test
    void createProduct_shouldPersistToDatabase() throws Exception {
        String json = """
                {
                    "name": "Phone",
                    "description": "Smartphone",
                    "price": 49999.00,
                    "stock": 50,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertThat(productRepository.count()).isEqualTo(1);
        Product saved = productRepository.findAll().get(0);
        assertThat(saved.getName()).isEqualTo("Phone");
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void createProduct_duplicateName_shouldReturn409() throws Exception {
        productRepository.save(new Product("Laptop", "Existing", new BigDecimal("50000"), 10, Category.ELECTRONICS));

        String json = """
                {
                    "name": "Laptop",
                    "price": 75999.00,
                    "stock": 25,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DATA_001"));
    }

    // ========== SEARCH INTEGRATION ==========

    @Test
    void searchProducts_byCategory_shouldFilterCorrectly() throws Exception {
        productRepository.save(new Product("Laptop", "Gaming", new BigDecimal("75999"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Phone", "Smart", new BigDecimal("49999"), 50, Category.ELECTRONICS));
        productRepository.save(new Product("Shirt", "Cotton", new BigDecimal("999"), 200, Category.CLOTHING));

        mockMvc.perform(get("/api/products/search")
                        .param("category", "ELECTRONICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.content[*].category", everyItem(is("ELECTRONICS"))));
    }

    @Test
    void searchProducts_byKeyword_shouldFilterCorrectly() throws Exception {
        productRepository.save(new Product("Gaming Laptop", "Fast", new BigDecimal("75999"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Gaming Mouse", "RGB", new BigDecimal("2999"), 100, Category.ELECTRONICS));
        productRepository.save(new Product("Java Book", "Learn", new BigDecimal("599"), 50, Category.BOOKS));

        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "gaming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)));
    }

    @Test
    void searchProducts_byPriceRange_shouldFilterCorrectly() throws Exception {
        productRepository.save(new Product("Cheap Item", "Budget", new BigDecimal("100"), 500, Category.CLOTHING));
        productRepository.save(new Product("Mid Item", "Standard", new BigDecimal("5000"), 100, Category.ELECTRONICS));
        productRepository.save(new Product("Expensive Item", "Premium", new BigDecimal("99999"), 10, Category.ELECTRONICS));

        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "1000")
                        .param("maxPrice", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].name").value("Mid Item"));
    }

    @Test
    void searchProducts_combinedFilters_shouldFilterCorrectly() throws Exception {
        productRepository.save(new Product("Laptop", "Gaming", new BigDecimal("75999"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Phone", "Smart", new BigDecimal("49999"), 50, Category.ELECTRONICS));
        productRepository.save(new Product("Shirt", "Cotton", new BigDecimal("999"), 200, Category.CLOTHING));

        mockMvc.perform(get("/api/products/search")
                        .param("category", "ELECTRONICS")
                        .param("maxPrice", "60000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].name").value("Phone"));
    }

    @Test
    void searchProducts_shouldExcludeDeletedProducts() throws Exception {
        Product laptop = productRepository.save(new Product("Laptop", "Gaming", new BigDecimal("75999"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Phone", "Smart", new BigDecimal("49999"), 50, Category.ELECTRONICS));

        laptop.setDeleted(true);
        productRepository.save(laptop);

        mockMvc.perform(get("/api/products/search")
                        .param("category", "ELECTRONICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].name").value("Phone"));
    }

    // ========== PAGINATION INTEGRATION ==========

    @Test
    void getAllProducts_withPagination_shouldReturnCorrectPage() throws Exception {
        for (int i = 1; i <= 15; i++) {
            productRepository.save(new Product("Product " + i, "Desc", new BigDecimal("100"), 10, Category.ELECTRONICS));
        }

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(5)))
                .andExpect(jsonPath("$.data.totalElements").value(15))
                .andExpect(jsonPath("$.data.totalPages").value(3))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(false));

        mockMvc.perform(get("/api/products")
                        .param("page", "2")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(5)))
                .andExpect(jsonPath("$.data.first").value(false))
                .andExpect(jsonPath("$.data.last").value(true));
    }

    @Test
    void getAllProducts_withSorting_shouldReturnSorted() throws Exception {
        productRepository.save(new Product("Zebra", "Z", new BigDecimal("100"), 10, Category.CLOTHING));
        productRepository.save(new Product("Apple", "A", new BigDecimal("200"), 20, Category.ELECTRONICS));
        productRepository.save(new Product("Mango", "M", new BigDecimal("150"), 15, Category.BOOKS));

        mockMvc.perform(get("/api/products")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Apple"))
                .andExpect(jsonPath("$.data.content[1].name").value("Mango"))
                .andExpect(jsonPath("$.data.content[2].name").value("Zebra"));
    }

    // ========== LOW STOCK INTEGRATION ==========

    @Test
    void getLowStock_shouldReturnProductsBelowThreshold() throws Exception {
        productRepository.save(new Product("Laptop", "Gaming", new BigDecimal("75999"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Book", "Java", new BigDecimal("599"), 3, Category.BOOKS));
        productRepository.save(new Product("Pen", "Blue", new BigDecimal("10"), 2, Category.HOME));

        mockMvc.perform(get("/api/products/low-stock")
                        .param("threshold", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    // ========== VALIDATION INTEGRATION ==========

    @Test
    void createProduct_withInvalidData_shouldReturn400WithFieldErrors() throws Exception {
        String json = """
                {
                    "name": "",
                    "price": -5,
                    "stock": -1
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_001"))
                .andExpect(jsonPath("$.fieldErrors").isMap())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists())
                .andExpect(jsonPath("$.fieldErrors.stock").exists())
                .andExpect(jsonPath("$.fieldErrors.category").exists());

        assertThat(productRepository.count()).isEqualTo(0);
    }

    // ========== ACTUATOR INTEGRATION ==========

    @Test
    void healthEndpoint_shouldReturnUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void inventoryEndpoint_shouldReturnInventoryInfo() throws Exception {
        productRepository.save(new Product("Laptop", "Gaming", new BigDecimal("75999"), 25, Category.ELECTRONICS));
        productRepository.save(new Product("Book", "Java", new BigDecimal("599"), 3, Category.BOOKS));

        mockMvc.perform(get("/actuator/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(2))
                .andExpect(jsonPath("$.lowStockProducts").value(1));
    }

    @Test
    void infoEndpoint_shouldReturnAppInfo() throws Exception {
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk());
    }
}
