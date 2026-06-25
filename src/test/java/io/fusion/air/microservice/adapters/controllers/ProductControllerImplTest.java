/**
 * (C) Copyright 2021 Araf Karsh Hamid
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.fusion.air.microservice.adapters.controllers;

import io.fusion.air.microservice.domain.entities.order.ProductEntity;
import io.fusion.air.microservice.domain.models.core.StandardResponse;
import io.fusion.air.microservice.domain.models.order.Product;
import io.fusion.air.microservice.domain.ports.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for ProductControllerImpl
 * Tests controller methods directly without MockMvc
 * 
 * @author arafkarsh
 */
//@ExtendWith(MockitoExtension.class)
//@DisplayName("ProductControllerImpl Tests")
class ProductControllerImplTest {
/*
    @Mock
    private ProductService productService;

    private ProductControllerImpl productController;

    private ProductEntity testProduct;
    private List<ProductEntity> productList;

    @BeforeEach
    void setUp() {
        productController = new ProductControllerImpl();
        ReflectionTestUtils.setField(productController, "productServiceImpl", productService);
        
        testProduct = new ProductEntity("Test Product", "Test Description", 
                new BigDecimal("99.99"), "12345");
        
        productList = new ArrayList<>();
        productList.add(testProduct);
        productList.add(new ProductEntity("Another Product", "Another Description", 
                new BigDecimal("149.99"), "12345"));
    }

    // ===================================================================================
    // Get All Products Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Get All Products Endpoint Tests")
    class GetAllProductsTests {

        @Test
        @DisplayName("Should return all products with 200 status")
        void shouldReturnAllProductsWithSuccessStatus() throws Exception {
            // Given
            when(productService.getAllProduct()).thenReturn(productList);
            
            // When
            ResponseEntity<StandardResponse> response = productController.getAllProducts(null, null);
            
            // Then
            assertThat(response.getStatusCode().value()).isEqualTo(200);
            assertThat(response.getBody()).isNotNull();
            verify(productService).getAllProduct();
        }

        @Test
        @DisplayName("Should return response when no products exist")
        void shouldReturnEmptyListWhenNoProducts() throws Exception {
            // Given
            when(productService.getAllProduct()).thenReturn(new ArrayList<>());
            
            // When
            ResponseEntity<StandardResponse> response = productController.getAllProducts(null, null);
            
            // Then
            assertThat(response.getStatusCode().value()).isEqualTo(200);
            verify(productService, atLeastOnce()).getAllProduct();
        }
    }

    // ===================================================================================
    // Get Product By ID Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Get Product By ID Endpoint Tests")
    class GetProductByIdTests {

        @Test
        @DisplayName("Should return product by ID")
        void shouldReturnProductById() throws Exception {
            // Given
            UUID productId = UUID.randomUUID();
            when(productService.getProductById(productId)).thenReturn(testProduct);
            
            // When
            ResponseEntity<StandardResponse> response = productController.getProductStatus(productId, null, null);
            
            // Then
            assertThat(response.getStatusCode().value()).isEqualTo(200);
            assertThat(response.getBody()).isNotNull();
            verify(productService).getProductById(productId);
        }
    }

    // ===================================================================================
    // Create Product Tests (Commented out - requires ClaimsManager mock)
    // ===================================================================================
    
    // Note: createProduct() test requires mocking the ClaimsManager which is obtained 
    // from getClaims() in the parent AbstractController. For comprehensive testing,
    // use @SpringBootTest with proper security context setup.*/
}
