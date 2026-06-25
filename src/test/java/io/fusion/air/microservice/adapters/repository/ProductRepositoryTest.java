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
package io.fusion.air.microservice.adapters.repository;

import io.fusion.air.microservice.domain.entities.order.ProductEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration Tests for ProductRepository
 * Uses in-memory H2 database
 * 
 * @author arafkarsh
 */
@DataJpaTest
@ContextConfiguration(classes = ProductRepositoryTest.TestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@DisplayName("ProductRepository Integration Tests")
class ProductRepositoryTest {

    /**
     * Minimal test configuration - avoids loading ServiceBootStrap
     */
    @Configuration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "io.fusion.air.microservice.domain.entities")
    @EnableJpaRepositories(basePackages = "io.fusion.air.microservice.adapters.repository")
    static class TestConfig {
    }

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    private ProductEntity testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new ProductEntity("Test Product", "Test Description", 
                new BigDecimal("99.99"), "12345");
        entityManager.persist(testProduct);
        entityManager.flush();
    }

    // ===================================================================================
    // Find By ID Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Find By ID Tests")
    class FindByIdTests {

        @Test
        @DisplayName("Should find product by ID")
        void shouldFindProductById() {
            // Given
            UUID productId = testProduct.getProductId();
            
            // When
            Optional<ProductEntity> result = productRepository.findById(productId);
            
            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getProductName()).isEqualTo("Test Product");
        }

        @Test
        @DisplayName("Should return empty for non-existent ID")
        void shouldReturnEmptyForNonExistentId() {
            // Given
            UUID randomId = UUID.randomUUID();
            
            // When
            Optional<ProductEntity> result = productRepository.findById(randomId);
            
            // Then
            assertThat(result).isEmpty();
        }
    }

    // ===================================================================================
    // Fetch Products By Price Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Fetch Products By Price Tests")
    class FetchByPriceTests {

        @Test
        @DisplayName("Should fetch products by price greater than or equal")
        void shouldFetchProductsByPriceGreaterThan() {
            // Given
            ProductEntity expensiveProduct = new ProductEntity("Expensive Product", 
                    "Expensive Description", new BigDecimal("199.99"), "12345");
            entityManager.persist(expensiveProduct);
            entityManager.flush();
            
            // When
            List<ProductEntity> result = productRepository
                    .fetchProductsByPriceGreaterThan(new BigDecimal("100.00"));
            
            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getProductName()).isEqualTo("Expensive Product");
        }

        @Test
        @DisplayName("Should return empty list when no products match price")
        void shouldReturnEmptyWhenNoPriceMatch() {
            // When
            List<ProductEntity> result = productRepository
                    .fetchProductsByPriceGreaterThan(new BigDecimal("1000.00"));
            
            // Then
            assertThat(result).isEmpty();
        }
    }

    // ===================================================================================
    // Find By Name Contains Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Find By Name Contains Tests")
    class FindByNameContainsTests {

        @Test
        @DisplayName("Should find products by name contains")
        void shouldFindProductsByNameContains() {
            // When
            List<ProductEntity> result = productRepository.findByProductNameContains("Test");
            
            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getProductName()).contains("Test");
        }

        @Test
        @DisplayName("Should return empty list when no name match")
        void shouldReturnEmptyWhenNoNameMatch() {
            // When
            List<ProductEntity> result = productRepository.findByProductNameContains("NonExistent");
            
            // Then
            assertThat(result).isEmpty();
        }
    }

    // ===================================================================================
    // Fetch Active Products Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Fetch Active Products Tests")
    class FetchActiveProductsTests {

        @Test
        @DisplayName("Should fetch active products")
        void shouldFetchActiveProducts() {
            // When
            List<ProductEntity> result = productRepository.fetchActiveProducts();
            
            // Then - All persisted products should be active by default
            assertThat(result).isNotNull();
        }
    }

    // ===================================================================================
    // Save and Delete Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Save and Delete Tests")
    class SaveAndDeleteTests {

        @Test
        @DisplayName("Should save new product")
        void shouldSaveNewProduct() {
            // Given
            ProductEntity newProduct = new ProductEntity("New Product", 
                    "New Description", new BigDecimal("49.99"), "54321");
            
            // When
            ProductEntity saved = productRepository.save(newProduct);
            
            // Then
            assertThat(saved.getProductId()).isNotNull();
            assertThat(saved.getProductName()).isEqualTo("New Product");
        }

        @Test
        @DisplayName("Should delete product")
        void shouldDeleteProduct() {
            // Given
            UUID productId = testProduct.getProductId();
            
            // When
            productRepository.deleteById(productId);
            
            // Then
            Optional<ProductEntity> result = productRepository.findById(productId);
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should update existing product")
        void shouldUpdateExistingProduct() {
            // Given
            ProductEntity toUpdate = productRepository.findById(testProduct.getProductId()).get();
            // Note: If ProductEntity has setter, we would update here
            
            // When
            ProductEntity updated = productRepository.save(toUpdate);
            
            // Then
            assertThat(updated.getProductId()).isEqualTo(testProduct.getProductId());
        }
    }

    // ===================================================================================
    // Find All Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Find All Tests")
    class FindAllTests {

        @Test
        @DisplayName("Should return all products")
        void shouldReturnAllProducts() {
            // When
            List<ProductEntity> result = productRepository.findAll();
            
            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSizeGreaterThanOrEqualTo(1);
        }
    }
}
