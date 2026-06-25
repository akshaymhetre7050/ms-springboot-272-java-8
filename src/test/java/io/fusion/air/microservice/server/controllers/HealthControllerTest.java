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
package io.fusion.air.microservice.server.controllers;

import io.fusion.air.microservice.domain.models.core.StandardResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit Tests for HealthController
 * Tests controller methods directly
 * 
 * @author arafkarsh
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HealthController Tests")
class HealthControllerTest {

    private HealthController healthController;

    @BeforeEach
    void setUp() {
        healthController = new HealthController();
    }

    // ===================================================================================
    // Liveness Probe Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Liveness Probe Tests")
    class LivenessProbeTests {

        @Test
        @DisplayName("Should return 200 for liveness probe")
        void shouldReturnOkForLivenessProbe() throws Exception {
            // When
            ResponseEntity<StandardResponse> response = healthController.getHealth(null);
            
            // Then
            assertThat(response.getStatusCode().value()).isEqualTo(200);
            assertThat(response.getBody()).isNotNull();
        }
    }

    // ===================================================================================
    // Readiness Probe Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Readiness Probe Tests")
    class ReadinessProbeTests {

        @Test
        @DisplayName("Should return 200 for readiness probe")
        void shouldReturnOkForReadinessProbe() throws Exception {
            // When
            ResponseEntity<StandardResponse> response = healthController.isReady(null);
            
            // Then
            assertThat(response.getStatusCode().value()).isEqualTo(200);
            assertThat(response.getBody()).isNotNull();
        }
    }
}
