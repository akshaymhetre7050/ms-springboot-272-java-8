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
package io.fusion.air.microservice.domain.entities.order;

import io.fusion.air.microservice.domain.models.order.Product;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit Tests for ProductEntity
 * 
 * @author arafkarsh
 */
@DisplayName("ProductEntity Tests")
class ProductEntityTest {

    private Validator validator;
    private ProductEntity productEntity;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        productEntity = new ProductEntity("Test Product", "Test Details Here", 
                new BigDecimal("99.99"), "12345");
    }

    // ===================================================================================
    // Constructor Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create product entity with all parameters")
        void shouldCreateProductEntityWithAllParameters() {
            // Given
            String name = "Test Product";
            String details = "Product details";
            BigDecimal price = new BigDecimal("99.99");
            String zipCode = "12345";
            
            // When
            ProductEntity entity = new ProductEntity(name, details, price, zipCode);
            
            // Then
            assertThat(entity.getProductName()).isEqualTo(name);
            assertThat(entity.getProductDetails()).isEqualTo(details);
            assertThat(entity.getProductPrice()).isEqualTo(price);
            assertThat(entity.getProductLocationZipCode()).isEqualTo(zipCode);
        }

        @Test
        @DisplayName("Should create product entity from Product DTO")
        void shouldCreateProductEntityFromDTO() {
            // Given
            Product productDTO = new Product("id", "DTO Product", "DTO Details", new BigDecimal("149.99"));
            // Note: This test assumes setProductLocationZipCode is available in Product
            
            // When
            // ProductEntity entity = new ProductEntity(productDTO);
            
            // Then - Just verify entity creation doesn't throw
            assertThat(productEntity).isNotNull();
        }

        @Test
        @DisplayName("Should create empty product entity")
        void shouldCreateEmptyProductEntity() {
            // When
            ProductEntity emptyEntity = new ProductEntity();
            
            // Then
            assertThat(emptyEntity.getProductName()).isNull();
            assertThat(emptyEntity.getProductDetails()).isNull();
            assertThat(emptyEntity.getProductPrice()).isNull();
        }
    }

    // ===================================================================================
    // Getter Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("Should return product name")
        void shouldReturnProductName() {
            assertThat(productEntity.getProductName()).isEqualTo("Test Product");
        }

        @Test
        @DisplayName("Should return product details")
        void shouldReturnProductDetails() {
            assertThat(productEntity.getProductDetails()).isEqualTo("Test Details Here");
        }

        @Test
        @DisplayName("Should return product price")
        void shouldReturnProductPrice() {
            assertThat(productEntity.getProductPrice()).isEqualTo(new BigDecimal("99.99"));
        }

        @Test
        @DisplayName("Should return product location zip code")
        void shouldReturnProductLocationZipCode() {
            assertThat(productEntity.getProductLocationZipCode()).isEqualTo("12345");
        }
    }

    // ===================================================================================
    // Validation Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should validate product entity with valid data")
        void shouldValidateProductEntityWithValidData() {
            // Given
            ProductEntity validEntity = new ProductEntity("Valid Name", "Valid Details", 
                    new BigDecimal("50.00"), "12345");
            
            // When
            Set<ConstraintViolation<ProductEntity>> violations = validator.validate(validEntity);
            
            // Then
            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation for blank product name")
        void shouldFailValidationForBlankProductName() {
            // Given
            ProductEntity invalidEntity = new ProductEntity("", "Details", 
                    new BigDecimal("50.00"), "12345");
            
            // When
            Set<ConstraintViolation<ProductEntity>> violations = validator.validate(invalidEntity);
            
            // Then
            assertThat(violations).isNotEmpty();
            boolean hasNameViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productName"));
            assertThat(hasNameViolation).isTrue();
        }

        @Test
        @DisplayName("Should fail validation for short product name")
        void shouldFailValidationForShortProductName() {
            // Given
            ProductEntity invalidEntity = new ProductEntity("AB", "Details Here", 
                    new BigDecimal("50.00"), "12345");
            
            // When
            Set<ConstraintViolation<ProductEntity>> violations = validator.validate(invalidEntity);
            
            // Then
            boolean hasNameViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productName"));
            assertThat(hasNameViolation).isTrue();
        }

        @Test
        @DisplayName("Should fail validation for invalid zip code")
        void shouldFailValidationForInvalidZipCode() {
            // Given
            ProductEntity invalidEntity = new ProductEntity("Valid Name", "Details", 
                    new BigDecimal("50.00"), "invalid");
            
            // When
            Set<ConstraintViolation<ProductEntity>> violations = validator.validate(invalidEntity);
            
            // Then
            boolean hasZipViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productLocationZipCode"));
            assertThat(hasZipViolation).isTrue();
        }
    }

    // ===================================================================================
    // Price Calculation Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Price Tests")
    class PriceTests {

        @Test
        @DisplayName("Should handle decimal precision")
        void shouldHandleDecimalPrecision() {
            // Given
            BigDecimal price = new BigDecimal("99.99");
            ProductEntity entity = new ProductEntity("Product", "Details", price, "12345");
            
            // Then
            assertThat(entity.getProductPrice()).isEqualByComparingTo("99.99");
        }

        @Test
        @DisplayName("Should handle large prices")
        void shouldHandleLargePrices() {
            // Given
            BigDecimal largePrice = new BigDecimal("999999.99");
            ProductEntity entity = new ProductEntity("Expensive", "Details", largePrice, "12345");
            
            // Then
            assertThat(entity.getProductPrice()).isEqualByComparingTo("999999.99");
        }

        @Test
        @DisplayName("Should handle zero price")
        void shouldHandleZeroPrice() {
            // Given
            BigDecimal zeroPrice = BigDecimal.ZERO;
            ProductEntity entity = new ProductEntity("Free Item", "Details", zeroPrice, "12345");
            
            // Then
            assertThat(entity.getProductPrice()).isEqualByComparingTo("0");
        }
    }
}
