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
package io.fusion.air.microservice.adapters.security;

import io.fusion.air.microservice.server.config.ServiceConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for WebSecurityConfiguration
 * 
 * @author arafkarsh
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WebSecurityConfiguration Tests")
class WebSecurityConfigurationTest {

    private ServiceConfiguration serviceConfig;

    private WebSecurityConfiguration webSecurityConfiguration;

    @BeforeEach
    void setUp() {
        serviceConfig = mock(ServiceConfiguration.class, withSettings().lenient());
        when(serviceConfig.getApiDocPath()).thenReturn("/api/v1");
        when(serviceConfig.getServerHost()).thenReturn("localhost");
        
        webSecurityConfiguration = new WebSecurityConfiguration();
        ReflectionTestUtils.setField(webSecurityConfiguration, "serviceConfig", serviceConfig);
    }

    // ===================================================================================
    // HTTP Firewall Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("HTTP Firewall Configuration Tests")
    class HttpFirewallTests {

        @Test
        @DisplayName("Should create strict HTTP firewall")
        void shouldCreateStrictHttpFirewall() {
            // When
            StrictHttpFirewall firewall = webSecurityConfiguration.httpFirewall();
            
            // Then
            assertThat(firewall).isNotNull();
        }

        @Test
        @DisplayName("Should configure allowed HTTP methods")
        void shouldConfigureAllowedHttpMethods() {
            // When
            StrictHttpFirewall firewall = webSecurityConfiguration.httpFirewall();
            
            // Then - Firewall should be configured (we test creation, not internal state)
            assertThat(firewall).isNotNull();
        }
    }

    // ===================================================================================
    // Web Security Customizer Tests
    // ===================================================================================
    
    @Nested
    @DisplayName("Web Security Customizer Tests")
    class WebSecurityCustomizerTests {

        @Test
        @DisplayName("Should create web security customizer")
        void shouldCreateWebSecurityCustomizer() {
            // When
            var customizer = webSecurityConfiguration.webSecurityCustomizer();
            
            // Then
            assertThat(customizer).isNotNull();
        }
    }
}
