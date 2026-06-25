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
package io.fusion.air.microservice.adapters.service;

import io.fusion.air.microservice.adapters.repository.ProductRepository;
import io.fusion.air.microservice.domain.entities.order.ProductEntity;
import io.fusion.air.microservice.domain.exceptions.DataNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for ProductServiceImpl
 * 
 * @author arafkarsh
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductServiceImpl Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductEntity testProduct;
    private List<ProductEntity> productList;
    private UUID testUuid;

    @BeforeEach
    void setUp() {
        testUuid = UUID.randomUUID();
        testProduct = createTestProduct("Test Product", "Test Description", 
                new BigDecimal("99.99"), "12345");
        
        productList = new ArrayList<>();
        productList.add(testProduct);
        productList.add(createTestProduct("Another Product", "Another Description", 
                new BigDecimal("149.99"), "12345"));
        
        // Set leak number for testing
        ReflectionTestUtils.setField(productService, "leakNumber", 1);
    }

    private ProductEntity createTestProduct(String name, String details, BigDecimal price, String zipCode) {
        ProductEntity product = new ProductEntity(name, details, price, zipCode);
        return product;
    }

    // ===================================================================================
    // Get All Products Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Get All Products Tests")
    class GetAllProductsTests {

        @Test
        @DisplayName("Should return all products")
        void shouldReturnAllProducts() {
            // Given
            when(productRepository.findAll()).thenReturn(productList);
            
            // When
            List<ProductEntity> result = productService.getAllProduct();
            
            // Then
            assertThat(result).hasSize(2);
            verify(productRepository).findAll();
        }

        @Test
        @DisplayName("Should return empty list when no products exist")
        void shouldReturnEmptyListWhenNoProducts() {
            // Given
            when(productRepository.findAll()).thenReturn(Collections.emptyList());
            
            // When
            List<ProductEntity> result = productService.getAllProduct();
            
            // Then
            assertThat(result).isEmpty();
            verify(productRepository).findAll();
        }
    }

    // ===================================================================================
    // Fetch Products By Name Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Fetch Products By Name Tests")
    class FetchProductsByNameTests {

        @Test
        @DisplayName("Should find products by name")
        void shouldFindProductsByName() {
            // Given
            String searchName = "Test";
            when(productRepository.findByProductNameContains(searchName)).thenReturn(productList);
            
            // When
            List<ProductEntity> result = productService.fetchProductsByName(searchName);
            
            // Then
            assertThat(result).isNotEmpty();
            verify(productRepository).findByProductNameContains(searchName);
        }

        @Test
        @DisplayName("Should handle null name parameter")
        void shouldHandleNullNameParameter() {
            // Given
            when(productRepository.findByProductNameContains("%")).thenReturn(productList);
            
            // When
            List<ProductEntity> result = productService.fetchProductsByName(null);
            
            // Then
            assertThat(result).isNotEmpty();
            verify(productRepository).findByProductNameContains("%");
        }

        @Test
        @DisplayName("Should trim name parameter")
        void shouldTrimNameParameter() {
            // Given
            String nameWithSpaces = "  Test  ";
            when(productRepository.findByProductNameContains("Test")).thenReturn(productList);
            
            // When
            List<ProductEntity> result = productService.fetchProductsByName(nameWithSpaces);
            
            // Then
            verify(productRepository).findByProductNameContains("Test");
        }
    }

    // ===================================================================================
    // Find Products With Specifications Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Find Products With Specifications Tests")
    class FindProductsWithSpecificationsTests {

        @Test
        @DisplayName("Should find products by name and price")
        void shouldFindProductsByNameAndPrice() {
            // Given
            String productName = "Test";
            BigDecimal price = new BigDecimal("50.00");
            when(productRepository.findAll(any(Specification.class), any(Sort.class)))
                    .thenReturn(productList);
            
            // When
            List<ProductEntity> result = productService.findProducts(productName, price);
            
            // Then
            assertThat(result).isNotEmpty();
            verify(productRepository).findAll(any(Specification.class), any(Sort.class));
        }

        @Test
        @DisplayName("Should find products by name, price and zipcode")
        void shouldFindProductsByNamePriceAndZipcode() {
            // Given
            String productName = "Test";
            BigDecimal price = new BigDecimal("50.00");
            String zipCode = "12345";
            when(productRepository.findAll(any(Specification.class), any(Sort.class)))
                    .thenReturn(productList);
            
            // When
            List<ProductEntity> result = productService.findProducts(productName, price, zipCode);
            
            // Then
            assertThat(result).isNotEmpty();
            verify(productRepository).findAll(any(Specification.class), any(Sort.class));
        }
    }

    // ===================================================================================
    // Memory Leak Test (Demo only)
    // ===================================================================================
    
    @Nested
    @DisplayName("Memory Leak Demo Tests")
    class MemoryLeakDemoTests {

        @Test
        @DisplayName("Should execute leak memory without error")
        void shouldExecuteLeakMemory() {
            // Given
            List<ProductEntity> products = new ArrayList<>();
            products.add(testProduct);
            
            // When/Then - Should not throw
            assertDoesNotThrow(() -> productService.leakMemory(products));
        }
    }
}
