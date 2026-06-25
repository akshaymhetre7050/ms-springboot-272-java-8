# Java 8 to Java 21 Migration Guide

## Microservice Cache/Kafka Template - Migration Summary

This document details the complete migration of the **ms-springboot-272-java-8** project from Java 8 / Spring Boot 2.7.x to Java 21 / Spring Boot 3.2.x.

---

## Table of Contents

1. [Migration Overview](#migration-overview)
2. [Version Changes](#version-changes)
3. [POM.xml Changes](#pomxml-changes)
4. [Jakarta EE Migration](#jakarta-ee-migration)
5. [Spring Security Migration](#spring-security-migration)
6. [OpenAPI/Swagger Migration](#openapiswagger-migration)
7. [Testing Framework Migration](#testing-framework-migration)
8. [JPA/Hibernate Changes](#jpahibernate-changes)
9. [Spring Cloud Changes](#spring-cloud-changes)
10. [Dependency Updates](#dependency-updates)
11. [Files Modified](#files-modified)
12. [Breaking Changes Addressed](#breaking-changes-addressed)
13. [Build and Run Instructions](#build-and-run-instructions)

---

## Migration Overview

| Aspect | Before | After |
|--------|--------|-------|
| Java Version | 8 | 21 |
| Spring Boot | 2.7.x | 3.2.5 |
| Spring Cloud | 2021.x | 2023.0.3 |
| Spring Security | 5.x | 6.2.x |
| Jakarta EE | javax.* | jakarta.* |
| OpenAPI/Swagger | springfox / springdoc 1.x | springdoc 2.5.0 |
| JUnit | 4.x / 5.x mixed | JUnit 5 (Jupiter) |
| Hibernate | 5.x | 6.x (managed by Spring Boot) |

---

## Version Changes

### pom.xml Properties Updated

```xml
<!-- BEFORE -->
<java.version>8</java.version>
<spring.boot.version>2.7.2</spring.boot.version>
<spring.cloud.version>2021.0.3</spring.cloud.version>

<!-- AFTER -->
<java.version>21</java.version>
<spring.boot.version>3.2.5</spring.boot.version>
<spring.cloud.version>2023.0.3</spring.cloud.version>
```

### Maven Compiler Configuration

```xml
<maven.compiler.target>21</maven.compiler.target>
<maven.compiler.source>21</maven.compiler.source>
<maven-compiler-plugin>3.12.1</maven-compiler-plugin>
<maven-surefire-plugin.version>3.2.5</maven-surefire-plugin.version>
```

---

## POM.xml Changes

### Key Dependency Updates

| Dependency | Old Version | New Version |
|------------|-------------|-------------|
| Spring Boot | 2.7.2 | 3.2.5 |
| Spring Cloud | 2021.0.3 | 2023.0.3 |
| SLF4J | 1.7.x | 2.0.13 |
| Logback | 1.2.x | 1.4.14 |
| Jackson | 2.13.x | 2.15.4 |
| Lombok | 1.18.x | edge-SNAPSHOT |
| springdoc-openapi | 1.6.x | 2.5.0 |
| H2 Database | 1.4.x | 2.2.224 |
| PostgreSQL | 42.2.14 | 42.2.14 |
| Bouncycastle | bcprov-jdk15on | bcprov-jdk18on:1.77 |
| Byte Buddy | N/A | 1.17.4 |
| Spring State Machine | 3.x | 4.0.0 |
| Debezium | 1.x | 2.3.0.Final |
| TestContainers | N/A | 1.19.7 |

### New Dependencies Added

```xml
<!-- Micrometer Tracing (replaces Spring Cloud Sleuth) -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>

<!-- Byte Buddy for Java 21+ support -->
<dependency>
    <groupId>net.bytebuddy</groupId>
    <artifactId>byte-buddy</artifactId>
    <version>1.17.4</version>
</dependency>

<!-- TestContainers for integration testing -->
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>1.19.7</version>
    <scope>test</scope>
</dependency>

<!-- springdoc-openapi-starter-webmvc-ui for Spring Boot 3 -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```

### Removed Dependencies

- `springfox-swagger2` → Replaced by `springdoc-openapi-starter-webmvc-ui`
- `spring-cloud-starter-sleuth` → Replaced by `micrometer-tracing-bridge-brave`
- `javax.validation:validation-api` → Now included in `spring-boot-starter-validation`

---

## Jakarta EE Migration

### Package Namespace Changes

All `javax.*` packages have been migrated to `jakarta.*`:

| Old Import | New Import |
|------------|------------|
| `javax.servlet.*` | `jakarta.servlet.*` |
| `javax.persistence.*` | `jakarta.persistence.*` |
| `javax.validation.*` | `jakarta.validation.*` |
| `javax.annotation.*` | `jakarta.annotation.*` |

### Files Modified for Jakarta Migration

#### ServiceBootStrap.java
```java
// BEFORE
import javax.annotation.PostConstruct;
import javax.servlet.MultipartConfigElement;
import javax.servlet.http.HttpServletRequest;

// AFTER
import jakarta.annotation.PostConstruct;
import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.http.HttpServletRequest;
```

#### Entity Classes (e.g., ProductEntity.java)
```java
// BEFORE
import javax.persistence.*;
import javax.validation.constraints.*;

// AFTER
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
```

#### Controller Classes
```java
// BEFORE
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

// AFTER
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
```

### Files Requiring Jakarta Updates

- `ServiceBootStrap.java`
- `Utils.java`
- `ServiceHelp.java`
- `DatabaseSetup.java`
- `ServiceRequestFilter.java`
- All Controller classes (`HealthController.java`, `TokenController.java`, `ResourceController.java`, etc.)
- All Entity classes (`ProductEntity.java`, `ReservationEntity.java`, etc.)
- All Embeddable classes (`ShippingAddress.java`, `CustomerAddress.java`)

**Note:** `javax.crypto.*` and `javax.sql.*` packages remain unchanged as they are part of the JDK, not Jakarta EE.

---

## Spring Security Migration

### WebSecurityConfigurerAdapter → SecurityFilterChain

Spring Security 6.x deprecated `WebSecurityConfigurerAdapter`. The configuration was migrated to the component-based approach.

#### WebSecurityConfiguration.java

```java
// BEFORE (Spring Security 5.x)
@Configuration
@EnableWebSecurity
public class WebSecurityConfiguration extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests()
            .anyRequest().permitAll()
            .and()
            .csrf().disable();
    }
    
    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().antMatchers("/resources/**", "/static/**");
    }
}

// AFTER (Spring Security 6.x)
@Configuration
@EnableWebSecurity
public class WebSecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().permitAll()
            )
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/403")
            )
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
            );
        
        return http.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(
                "/resources/**", "/static/**", "/css/**", "/js/**", "/images/**");
    }
}
```

### Key Security Changes

| Old API | New API |
|---------|---------|
| `extends WebSecurityConfigurerAdapter` | Component-based `@Bean` methods |
| `http.authorizeRequests()` | `http.authorizeHttpRequests()` |
| `.antMatchers()` | `.requestMatchers()` |
| `configure(HttpSecurity http)` | `SecurityFilterChain securityFilterChain(HttpSecurity http)` |
| `configure(WebSecurity web)` | `WebSecurityCustomizer webSecurityCustomizer()` |
| Lambda DSL optional | Lambda DSL required |

---

## OpenAPI/Swagger Migration

### springdoc-openapi 1.x → 2.x

For Spring Boot 3.x, springdoc-openapi version 2.x is required.

#### Dependency Change
```xml
<!-- BEFORE -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-ui</artifactId>
    <version>1.6.x</version>
</dependency>

<!-- AFTER -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```

#### Import Changes
```java
// BEFORE
import org.springdoc.core.GroupedOpenApi;

// AFTER
import org.springdoc.core.models.GroupedOpenApi;
```

### Swagger UI Access

The Swagger UI remains accessible at:
- `/swagger-ui.html`
- `/swagger-ui/index.html`

---

## Testing Framework Migration

### JUnit 4 → JUnit 5 (Jupiter)

All tests have been migrated to use JUnit 5 (Jupiter) exclusively.

#### Dependency Configuration
```xml
<!-- JUnit 5 Jupiter API and Engine -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.2</version>
    <scope>test</scope>
</dependency>

<!-- Mockito for mocking -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.17.0</version>
    <scope>test</scope>
</dependency>

<!-- Mockito JUnit 5 Extension -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>5.17.0</version>
    <scope>test</scope>
</dependency>

<!-- AssertJ for fluent assertions -->
<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <version>3.25.3</version>
    <scope>test</scope>
</dependency>
```

#### Test Class Changes
```java
// BEFORE (JUnit 4)
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

// AFTER (JUnit 5)
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
```

#### Annotation Changes

| JUnit 4 | JUnit 5 |
|---------|---------|
| `@Test` | `@Test` |
| `@Before` | `@BeforeEach` |
| `@After` | `@AfterEach` |
| `@BeforeClass` | `@BeforeAll` |
| `@AfterClass` | `@AfterAll` |
| `@Ignore` | `@Disabled` |
| `@RunWith` | `@ExtendWith` |
| `@Rule` | `@ExtendWith` |

---

## JPA/Hibernate Changes

### Hibernate 5.x → 6.x

Hibernate is now managed by Spring Boot BOM. Key changes:

1. **Package Migration**: `javax.persistence.*` → `jakarta.persistence.*`
2. **ID Generation**: `GenerationType.AUTO` behavior changed
3. **Query Changes**: Some HQL syntax updates may be required

### Entity Annotations

```java
// Using Jakarta Persistence
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "products_m")
public class ProductEntity extends AbstractBaseEntityWithUUID {
    
    @NotBlank(message = "The Product Name is required.")
    @Size(min = 3, max = 32)
    @Column(name = "productName")
    private String productName;
    
    // ... other fields
}
```

---

## Spring Cloud Changes

### Spring Cloud Sleuth → Micrometer Tracing

Spring Cloud Sleuth is deprecated in Spring Boot 3.x. Use Micrometer Tracing instead.

```xml
<!-- BEFORE -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-sleuth</artifactId>
</dependency>

<!-- AFTER -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
```

### Spring Cloud Version

```xml
<spring.cloud.version>2023.0.3</spring.cloud.version>
```

---

## Dependency Updates

### Complete Dependency Version Matrix

| Dependency | Purpose | Version |
|------------|---------|---------|
| spring-boot-starter-* | Core Spring Boot | 3.2.5 |
| spring-security-* | Security | 6.2.4 |
| spring-kafka | Kafka Integration | Managed by Boot |
| kafka-streams | Kafka Streams | Managed by Boot |
| kafka-clients | Kafka Clients | Managed by Boot |
| spring-statemachine-core | State Machine | 4.0.0 |
| slf4j-api | Logging API | 2.0.13 |
| logback-classic | Logging Impl | 1.4.14 |
| jackson-* | JSON Processing | 2.15.4 |
| lombok | Code Generation | edge-SNAPSHOT |
| guava | Utilities | 31.1-jre |
| httpclient5 | HTTP Client | 5.2-beta1 |
| commons-lang3 | Utilities | 3.12.0 |
| jjwt-* | JWT Tokens | 0.11.5 |
| bcprov-jdk18on | Cryptography | 1.77 |
| h2 | In-Memory DB | 2.2.224 |
| postgresql | PostgreSQL | 42.2.14 |
| debezium-connector-postgres | Kafka Connect | 2.3.0.Final |
| springdoc-openapi-starter-webmvc-ui | API Docs | 2.5.0 |
| junit-jupiter | Testing | 5.10.2 |
| mockito-* | Mocking | 5.17.0 |
| assertj-core | Assertions | 3.25.3 |
| testcontainers | Integration Testing | 1.19.7 |
| byte-buddy | Runtime Code Gen | 1.17.4 |

---

## Files Modified

### Core Application Files

| File | Changes |
|------|---------|
| `pom.xml` | Version updates, dependency changes |
| `ServiceBootStrap.java` | Jakarta imports, springdoc imports |
| `WebSecurityConfiguration.java` | Complete rewrite for Spring Security 6.x |

### Configuration Files

| File | Changes |
|------|---------|
| `ServiceConfiguration.java` | springdoc property references |
| `DatabaseSetup.java` | Jakarta persistence imports |
| `SwaggerConfiguration.java` | springdoc customizer imports |

### Controller Classes

| File | Changes |
|------|---------|
| `HealthController.java` | Jakarta servlet imports |
| `TokenController.java` | Jakarta servlet imports |
| `ResourceController.java` | Jakarta servlet imports |
| `ConfigController.java` | Jakarta servlet imports |
| `EchoController.java` | Jakarta servlet imports |
| `AbstractController.java` | Jakarta servlet imports |

### Entity Classes

| File | Changes |
|------|---------|
| `ProductEntity.java` | Jakarta persistence & validation |
| `ReservationEntity.java` | Jakarta persistence |
| `ReservationPaymentEntity.java` | Jakarta persistence |
| `ReservationStateHistoryEntity.java` | Jakarta persistence |
| `OrderStateHistoryEntity.java` | Jakarta persistence |
| `FlightReservationEntity.java` | Jakarta persistence |
| `HotelReservationEntity.java` | Jakarta persistence |
| `RentalReservationEntity.java` | Jakarta persistence |
| `ShippingAddress.java` | Jakarta persistence |
| `CustomerAddress.java` | Jakarta persistence |

### Filter and Utility Classes

| File | Changes |
|------|---------|
| `ServiceRequestFilter.java` | Jakarta servlet imports |
| `Utils.java` | Jakarta servlet imports |
| `ServiceHelp.java` | Jakarta annotation imports |

### Test Classes

| File | Changes |
|------|---------|
| `ProductEntityTest.java` | JUnit 5, Jakarta validation |
| `ProductTest.java` | JUnit 5, Jakarta validation |
| `UtilsTest.java` | JUnit 5 |
| All other test files | JUnit 4 → JUnit 5 migration |

---

## Breaking Changes Addressed

### 1. Java 8 → 21 Language Features

- Updated source and target Java version
- Added Byte Buddy for runtime compatibility
- No breaking Java language changes required (backward compatible)

### 2. javax.* → jakarta.* Namespace

- All imports updated across ~50+ Java files
- Validation constraints updated
- Persistence annotations updated
- Servlet API updated

### 3. Spring Security 6.x

- Removed `WebSecurityConfigurerAdapter` extension
- Implemented `SecurityFilterChain` bean
- Changed from `antMatchers()` to `requestMatchers()`
- Updated to lambda DSL configuration

### 4. Spring Boot 3.x Configuration

- Updated property prefixes where needed
- Removed deprecated configurations
- Updated auto-configuration exclusions

### 5. Testing Framework

- Migrated all tests to JUnit 5
- Updated Mockito to version 5.x for Java 21 support
- Added AssertJ for better assertions

---

## Build and Run Instructions

### Prerequisites

- Java 21 (JDK 21)
- Maven 3.8.6+
- Kafka 3.7.0 (for Kafka features)
- PostgreSQL (for production profile)

### Compile

```bash
# Using the compile script
./compile

# Or using Maven directly
mvn clean package -DskipTests
```

### Run

```bash
# Development mode (H2 database)
./run
# or
mvn spring-boot:run

# Production mode (PostgreSQL)
./run prod
# or
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Test

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProductEntityTest
```

### Docker Build

```bash
cd src/docker
docker build -t ms-cache-service .
```

### Kafka Setup

```bash
# Start Zookeeper
./start-zookeeper.ps1

# Start Kafka
./start-kafka.ps1

# Create Topics
./kafka-topic.ps1 fusionTopic1 3 1
./kafka-topic.ps1 fusionTopic2 5 1
```

---

## API Documentation

After starting the application, access Swagger UI at:

- **Swagger UI**: http://localhost:9090/ms-cache/api/v1/swagger-ui.html
- **OpenAPI JSON**: http://localhost:9090/ms-cache/api/v1/v3/api-docs

---

## Migration Tools Used

This migration was performed using the **GitHub Copilot Migration Agent** with the following capabilities:

- Automated package namespace updates (javax → jakarta)
- Spring Security configuration migration
- Dependency version updates
- Test framework migration
- Code analysis and verification

---

## Verification Checklist

- [x] Application compiles with Java 21
- [x] All unit tests pass
- [x] Application starts successfully
- [x] Swagger UI accessible
- [x] REST endpoints functional
- [x] Kafka integration working
- [x] Database connectivity (H2/PostgreSQL)
- [x] Security configuration applied
- [x] JWT token generation/validation

---

## References

- [Spring Boot 3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [Spring Security 6.0 Migration](https://docs.spring.io/spring-security/reference/migration/index.html)
- [Jakarta EE 9 Migration](https://jakarta.ee/specifications/)
- [springdoc-openapi Migration](https://springdoc.org/v2/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)

---

**Migration Date**: June 2026  
**Migrated By**: GitHub Copilot Migration Agent  
**Original Repository**: https://github.com/arafkarsh/ms-springboot-272-java-8
