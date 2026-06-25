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
package io.fusion.air.microservice.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive Unit Tests for Utils class
 * 
 * @author arafkarsh
 */
@DisplayName("Utils Class Tests")
class UtilsTest {

    // ===================================================================================
    // UUID Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("UUID Generation Tests")
    class UUIDTests {

        @Test
        @DisplayName("Should generate UUID string with correct format")
        void shouldGenerateUUIDString() {
            // When
            String uuidString = Utils.generateUUIDString();
            
            // Then
            assertThat(uuidString).isNotNull();
            assertThat(uuidString).hasSize(36);
            assertThat(uuidString).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
        }

        @Test
        @DisplayName("Should generate unique UUID strings")
        void shouldGenerateUniqueUUIDStrings() {
            // When
            String uuid1 = Utils.generateUUIDString();
            String uuid2 = Utils.generateUUIDString();
            
            // Then
            assertThat(uuid1).isNotEqualTo(uuid2);
        }

        @Test
        @DisplayName("Should convert UUID string to UUID object")
        void shouldConvertStringToUUID() {
            // Given
            String uuidString = "550e8400-e29b-41d4-a716-446655440000";
            
            // When
            UUID uuid = Utils.getUUID(uuidString);
            
            // Then
            assertThat(uuid).isNotNull();
            assertThat(uuid.toString()).isEqualTo(uuidString);
        }

        @Test
        @DisplayName("Should generate Type 1 UUID")
        void shouldGenerateType1UUID() {
            // When
            UUID uuid = Utils.generateType1UUID();
            
            // Then
            assertThat(uuid).isNotNull();
            assertThat(uuid.toString()).hasSize(36);
        }

        @Test
        @DisplayName("Should generate Type 4 UUID (Random)")
        void shouldGenerateType4UUID() {
            // When
            UUID uuid1 = Utils.generateType4UUID();
            UUID uuid2 = Utils.generateType4UUID();
            
            // Then
            assertThat(uuid1).isNotNull();
            assertThat(uuid2).isNotNull();
            assertThat(uuid1).isNotEqualTo(uuid2);
        }

        @Test
        @DisplayName("Should generate Type 3 UUID (Name-based MD5)")
        void shouldGenerateType3UUID() {
            // Given
            String namespace = "550e8400-e29b-41d4-a716-446655440000";
            String name = "test-name";
            
            // When
            UUID uuid1 = Utils.generateType3UUID(namespace, name);
            UUID uuid2 = Utils.generateType3UUID(namespace, name);
            
            // Then
            assertThat(uuid1).isNotNull();
            assertThat(uuid1).isEqualTo(uuid2); // Same inputs should produce same UUID
        }

        @Test
        @DisplayName("Should generate Type 5 UUID (Name-based SHA-1)")
        void shouldGenerateType5UUID() {
            // Given
            String namespace = "550e8400-e29b-41d4-a716-446655440000";
            String name = "test-name";
            
            // When
            UUID uuid1 = Utils.generateType5UUID(namespace, name);
            UUID uuid2 = Utils.generateType5UUID(namespace, name);
            
            // Then
            assertThat(uuid1).isNotNull();
            assertThat(uuid1).isEqualTo(uuid2); // Same inputs should produce same UUID
        }

        @Test
        @DisplayName("Should get UUID from byte array")
        void shouldGetUUIDFromByteArray() {
            // Given
            byte[] bytes = "test-bytes-data".getBytes();
            
            // When
            UUID uuid = Utils.getUUID(bytes);
            
            // Then
            assertThat(uuid).isNotNull();
        }

        @Test
        @DisplayName("Should get 64 most significant bits for version 1")
        void shouldGet64MostSignificantBits() {
            // When
            long bits = Utils.get64MostSignificantBitsForVersion1();
            
            // Then
            assertThat(bits).isNotZero();
        }

        @Test
        @DisplayName("Should get 64 least significant bits for version 1")
        void shouldGet64LeastSignificantBits() {
            // When
            long bits = Utils.get64LeastSignificantBitsForVersion1();
            
            // Then
            assertThat(bits).isNotZero();
        }
    }

    // ===================================================================================
    // JSON Serialization Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("JSON Serialization Tests")
    class JsonSerializationTests {

        @Test
        @DisplayName("Should convert object to JSON string")
        void shouldConvertObjectToJson() {
            // Given
            TestObject testObj = new TestObject("test", 123);
            
            // When
            String json = Utils.toJsonString(testObj);
            
            // Then
            assertThat(json).isNotNull();
            assertThat(json).contains("\"name\":\"test\"");
            assertThat(json).contains("\"value\":123");
        }

        @Test
        @DisplayName("Should return empty string for null object")
        void shouldReturnEmptyStringForNull() {
            // When
            String json = Utils.toJsonString(null);
            
            // Then
            assertThat(json).isEmpty();
        }

        @Test
        @DisplayName("Should convert JSON string to object")
        void shouldConvertJsonToObject() {
            // Given
            String json = "{\"name\":\"test\",\"value\":456}";
            
            // When
            TestObject result = Utils.fromJsonToObject(json, TestObject.class);
            
            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("test");
            assertThat(result.getValue()).isEqualTo(456);
        }

        @Test
        @DisplayName("Should throw exception for invalid JSON")
        void shouldThrowExceptionForInvalidJson() {
            // Given
            String invalidJson = "not a valid json";
            
            // When/Then
            assertThrows(RuntimeException.class, () -> 
                Utils.fromJsonToObject(invalidJson, TestObject.class));
        }

        // Test helper class
        static class TestObject {
            private String name;
            private int value;
            
            public TestObject() {}
            
            public TestObject(String name, int value) {
                this.name = name;
                this.value = value;
            }
            
            public String getName() { return name; }
            public void setName(String name) { this.name = name; }
            public int getValue() { return value; }
            public void setValue(int value) { this.value = value; }
        }
    }

    // ===================================================================================
    // Byte Array Operations Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Byte Array Operations Tests")
    class ByteArrayTests {

        @Test
        @DisplayName("Should join two byte arrays")
        void shouldJoinByteArrays() {
            // Given
            byte[] array1 = {1, 2, 3};
            byte[] array2 = {4, 5, 6};
            
            // When
            byte[] result = Utils.joinBytes(array1, array2);
            
            // Then
            assertThat(result).hasSize(6);
            assertThat(result).containsExactly(1, 2, 3, 4, 5, 6);
        }

        @Test
        @DisplayName("Should join empty arrays")
        void shouldJoinEmptyArrays() {
            // Given
            byte[] array1 = {};
            byte[] array2 = {1, 2, 3};
            
            // When
            byte[] result = Utils.joinBytes(array1, array2);
            
            // Then
            assertThat(result).hasSize(3);
            assertThat(result).containsExactly(1, 2, 3);
        }

        @Test
        @DisplayName("Should convert hex string to byte")
        void shouldConvertHexToByte() {
            // Given/When/Then
            assertThat(Utils.hexToByte("00")).isEqualTo((byte) 0);
            assertThat(Utils.hexToByte("FF")).isEqualTo((byte) -1);
            assertThat(Utils.hexToByte("0A")).isEqualTo((byte) 10);
            assertThat(Utils.hexToByte("10")).isEqualTo((byte) 16);
        }
    }

    // ===================================================================================
    // String Utility Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("String Utility Tests")
    class StringUtilityTests {

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "  ", "   "})
        @DisplayName("Should return true for blank strings")
        void shouldReturnTrueForBlankStrings(String input) {
            // When/Then
            assertThat(Utils.Strings.isBlank(input)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {"a", "hello", " test ", "123"})
        @DisplayName("Should return false for non-blank strings")
        void shouldReturnFalseForNonBlankStrings(String input) {
            // When/Then
            assertThat(Utils.Strings.isBlank(input)).isFalse();
        }

        @Test
        @DisplayName("Should provide stream of blank strings")
        void shouldProvideBlankStringsStream() {
            // When
            Stream<String> blankStrings = Utils.Strings.blankStrings();
            
            // Then
            assertThat(blankStrings.count()).isEqualTo(3);
        }
    }

    // ===================================================================================
    // Number Utility Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Number Utility Tests")
    class NumberUtilityTests {

        @ParameterizedTest
        @ValueSource(ints = {1, 3, 5, 7, 99, -1, -3})
        @DisplayName("Should return true for odd numbers")
        void shouldReturnTrueForOddNumbers(int number) {
            // When/Then
            assertThat(Utils.Numbers.isOdd(number)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 2, 4, 6, 100, -2, -4})
        @DisplayName("Should return false for even numbers")
        void shouldReturnFalseForEvenNumbers(int number) {
            // When/Then
            assertThat(Utils.Numbers.isOdd(number)).isFalse();
        }
    }
}
