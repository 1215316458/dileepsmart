package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.enums.Category;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private Product laptop;

    @BeforeEach
    void setUp() {
        laptop = new Product("Laptop", "Gaming laptop", new BigDecimal("75999.00"), 25, Category.ELECTRONICS);
    }

    // ========== GET ALL ==========

    @Test
    void getAllProducts_shouldReturn200WithPage() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        when(productService.getAllProducts(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(laptop), pageable, 1));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].name").value("Laptop"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void getAllProducts_withPaginationParams_shouldReturn200() throws Exception {
        when(productService.getAllProducts(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 5), 0));

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void getAllProducts_emptyResult_shouldReturn200WithEmptyContent() throws Exception {
        when(productService.getAllProducts(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)))
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    // ========== GET BY ID ==========

    @Test
    void getProductById_shouldReturn200() throws Exception {
        when(productService.getProductById(1L)).thenReturn(laptop);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Laptop"))
                .andExpect(jsonPath("$.data.price").value(75999.00))
                .andExpect(jsonPath("$.data.category").value("ELECTRONICS"));
    }

    @Test
    void getProductById_notFound_shouldReturn404() throws Exception {
        when(productService.getProductById(999L)).thenThrow(new ProductNotFoundException(999L));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("PRODUCT_001"))
                .andExpect(jsonPath("$.message").value(containsString("999")));
    }

    // ========== CREATE ==========

    @Test
    void createProduct_shouldReturn201() throws Exception {
        when(productService.createProduct(any())).thenReturn(laptop);

        String json = """
                {
                    "name": "Laptop",
                    "description": "Gaming laptop",
                    "price": 75999.00,
                    "stock": 25,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Laptop"));
    }

    @Test
    void createProduct_withBlankName_shouldReturn400() throws Exception {
        String json = """
                {
                    "name": "",
                    "price": 75999.00,
                    "stock": 25,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_001"))
                .andExpect(jsonPath("$.fieldErrors.name").value("Product name is required"));
    }

    @Test
    void createProduct_withNullPrice_shouldReturn400() throws Exception {
        String json = """
                {
                    "name": "Laptop",
                    "stock": 25,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").value("Price is required"));
    }

    @Test
    void createProduct_withNegativePrice_shouldReturn400() throws Exception {
        String json = """
                {
                    "name": "Laptop",
                    "price": -5,
                    "stock": 25,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").value("Price must be greater than 0"));
    }

    @Test
    void createProduct_withNullCategory_shouldReturn400() throws Exception {
        String json = """
                {
                    "name": "Laptop",
                    "price": 75999.00,
                    "stock": 25
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.category").value("Category is required"));
    }

    @Test
    void createProduct_withNegativeStock_shouldReturn400() throws Exception {
        String json = """
                {
                    "name": "Laptop",
                    "price": 75999.00,
                    "stock": -1,
                    "category": "ELECTRONICS"
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.stock").value("Stock cannot be negative"));
    }

    @Test
    void createProduct_withMultipleValidationErrors_shouldReturnAllErrors() throws Exception {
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
                .andExpect(jsonPath("$.fieldErrors", aMapWithSize(greaterThanOrEqualTo(3))));
    }

    @Test
    void createProduct_withNoBody_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ========== UPDATE ==========

    @Test
    void updateProduct_shouldReturn200() throws Exception {
        Product updated = new Product("Laptop Pro", "Gaming laptop", new BigDecimal("69999.00"), 25, Category.ELECTRONICS);
        when(productService.updateProduct(eq(1L), any())).thenReturn(updated);

        String json = """
                {
                    "name": "Laptop Pro",
                    "price": 69999.00
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Laptop Pro"))
                .andExpect(jsonPath("$.data.price").value(69999.00));
    }

    @Test
    void updateProduct_notFound_shouldReturn404() throws Exception {
        when(productService.updateProduct(eq(999L), any())).thenThrow(new ProductNotFoundException(999L));

        String json = """
                {
                    "name": "Updated"
                }
                """;

        mockMvc.perform(put("/api/products/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("PRODUCT_001"));
    }

    @Test
    void updateProduct_withInvalidPrice_shouldReturn400() throws Exception {
        String json = """
                {
                    "price": -100
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").exists());
    }

    // ========== DELETE ==========

    @Test
    void deleteProduct_shouldReturn200() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void deleteProduct_notFound_shouldReturn404() throws Exception {
        doThrow(new ProductNotFoundException(999L)).when(productService).deleteProduct(999L);

        mockMvc.perform(delete("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("PRODUCT_001"));
    }

    // ========== SEARCH ==========

    @Test
    void searchProducts_withCategory_shouldReturn200() throws Exception {
        when(productService.searchProducts(eq(Category.ELECTRONICS), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(laptop)));

        mockMvc.perform(get("/api/products/search")
                        .param("category", "ELECTRONICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].category").value("ELECTRONICS"));
    }

    @Test
    void searchProducts_withKeyword_shouldReturn200() throws Exception {
        when(productService.searchProducts(any(), eq("laptop"), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(laptop)));

        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)));
    }

    @Test
    void searchProducts_withPriceRange_shouldReturn200() throws Exception {
        when(productService.searchProducts(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(laptop)));

        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "50000")
                        .param("maxPrice", "100000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)));
    }

    @Test
    void searchProducts_withNoParams_shouldReturn200() throws Exception {
        when(productService.searchProducts(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(laptop)));

        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void searchProducts_withPagination_shouldReturn200() throws Exception {
        when(productService.searchProducts(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 5), 0));

        mockMvc.perform(get("/api/products/search")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));
    }

    // ========== LOW STOCK ==========

    @Test
    void getLowStock_shouldReturn200() throws Exception {
        Product lowStockBook = new Product("Book", "Java", new BigDecimal("599"), 3, Category.BOOKS);
        when(productService.getLowStockProducts(10)).thenReturn(List.of(lowStockBook));

        mockMvc.perform(get("/api/products/low-stock")
                        .param("threshold", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].stock").value(3));
    }

    @Test
    void getLowStock_withDefaultThreshold_shouldReturn200() throws Exception {
        when(productService.getLowStockProducts(10)).thenReturn(List.of());

        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // ========== RESPONSE STRUCTURE ==========

    @Test
    void successResponse_shouldHaveCorrectStructure() throws Exception {
        when(productService.getProductById(1L)).thenReturn(laptop);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.error").doesNotExist())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void errorResponse_shouldHaveCorrectStructure() throws Exception {
        when(productService.getProductById(999L)).thenThrow(new ProductNotFoundException(999L));

        mockMvc.perform(get("/api/products/999"))
                .andExpect(jsonPath("$.errorCode").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/api/products/999"));
    }
}
