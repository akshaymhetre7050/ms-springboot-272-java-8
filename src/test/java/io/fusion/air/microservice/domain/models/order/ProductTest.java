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
package io.fusion.air.microservice.domain.models.order;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit Tests for Product Model/DTO
 * 
 * @author arafkarsh
 */
@DisplayName("Product Model Tests")
class ProductTest {

    private Validator validator;
    private Product product;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        product = new Product("pid-123", "Test Product", "Test Details", new BigDecimal("99.99"));
    }

    // ===================================================================================
    // Constructor Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create product with all parameters")
        void shouldCreateProductWithAllParameters() {
            // Given
            String id = "product-id";
            String name = "Test Product";
            String details = "Product details";
            BigDecimal price = new BigDecimal("99.99");
            
            // When
            Product product = new Product(id, name, details, price);
            
            // Then
            assertThat(product.getProductName()).isEqualTo(name);
            assertThat(product.getProductDetails()).isEqualTo(details);
            assertThat(product.getProductPrice()).isEqualTo(price);
        }

        @Test
        @DisplayName("Should create empty product")
        void shouldCreateEmptyProduct() {
            // When
            Product emptyProduct = new Product();
            
            // Then
            assertThat(emptyProduct.getProductName()).isNull();
            assertThat(emptyProduct.getProductDetails()).isNull();
            assertThat(emptyProduct.getProductPrice()).isNull();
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
            assertThat(product.getProductName()).isEqualTo("Test Product");
        }

        @Test
        @DisplayName("Should return product details")
        void shouldReturnProductDetails() {
            assertThat(product.getProductDetails()).isEqualTo("Test Details");
        }

        @Test
        @DisplayName("Should return product price")
        void shouldReturnProductPrice() {
            assertThat(product.getProductPrice()).isEqualTo(new BigDecimal("99.99"));
        }
    }

    // ===================================================================================
    // Validation Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should validate product with valid data")
        void shouldValidateProductWithValidData() {
            // Given
            Product validProduct = new Product("id", "Valid Name", "Valid Details Here", new BigDecimal("50.00"));
            // Need to set the zip code for validation
            
            // When
            Set<ConstraintViolation<Product>> violations = validator.validate(validProduct);
            
            // Then - Only check name and price validations
            boolean hasNameViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productName"));
            boolean hasPriceViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productPrice"));
            
            assertThat(hasNameViolation).isFalse();
            assertThat(hasPriceViolation).isFalse();
        }

        @Test
        @DisplayName("Should fail validation for blank product name")
        void shouldFailValidationForBlankProductName() {
            // Given
            Product invalidProduct = new Product("id", "", "Details", new BigDecimal("50.00"));
            
            // When
            Set<ConstraintViolation<Product>> violations = validator.validate(invalidProduct);
            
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
            Product invalidProduct = new Product("id", "AB", "Details Here", new BigDecimal("50.00"));
            
            // When
            Set<ConstraintViolation<Product>> violations = validator.validate(invalidProduct);
            
            // Then
            boolean hasNameViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productName"));
            assertThat(hasNameViolation).isTrue();
        }

        @Test
        @DisplayName("Should fail validation for null price")
        void shouldFailValidationForNullPrice() {
            // Given
            Product invalidProduct = new Product("id", "Valid Name", "Details", null);
            
            // When
            Set<ConstraintViolation<Product>> violations = validator.validate(invalidProduct);
            
            // Then
            boolean hasPriceViolation = violations.stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("productPrice"));
            assertThat(hasPriceViolation).isTrue();
        }
    }
}
