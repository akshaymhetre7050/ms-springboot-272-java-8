# Codebase Documentation - Java 8 to Java 21 Migration Baseline
Generated: 2026-06-19T15:33:56.7822789+05:30
Source version: Java 1.8

## 1. Codebase Overview
- Project artifact: ms-cache-service
- Build: Maven
- Primary framework: Spring Boot 2.7.2
- Source files: 230
- Source LOC: 26,436
- Test files: 1

## 2. Module Documentation (Level 1)

## Module: adapters
Purpose: HTTP controllers, AOP hooks, filters, security boundary and repository adapters.
Migration complexity: HIGH for security and servlet imports.
Key dependencies:
- Inbound: server and bootstrap entry points
- Outbound: domain services and entities
Known issues:
- WebSecurityConfigurerAdapter usage in WebSecurityConfiguration
- Multiple javax.servlet and javax.validation imports

## Module: domain
Purpose: business models and JPA entities for order and reservation flows.
Migration complexity: HIGH due to javax.persistence and validation namespace usage.
Key dependencies:
- Inbound: adapters and server handlers
- Outbound: persistence/JPA and validation APIs
Known issues:
- Broad javax.persistence import usage across entities

## Module: server
Purpose: runtime configuration, lightweight controllers, and request filters.
Migration complexity: MEDIUM with servlet namespace and setup classes.

## Module: security
Purpose: cryptography and token support utilities.
Migration complexity: MEDIUM; some javax.crypto imports remain JDK-provided and do not require jakarta migration.

## 3. Key Class Documentation (Level 2)

### Class: WebSecurityConfiguration
File: src/main/java/io/fusion/air/microservice/adapters/security/WebSecurityConfiguration.java
Type: Spring Security configuration
Migration changes: 6 hotspot findings
Responsibility: Defines authentication/authorization filter chain.
Migration notes:
- Extends removed WebSecurityConfigurerAdapter
- Must migrate to SecurityFilterChain bean approach for Spring Security 6+

### Class: ProductEntity
File: src/main/java/io/fusion/air/microservice/domain/entities/order/ProductEntity.java
Type: JPA entity
Migration changes: 5 hotspot findings
Responsibility: Represents product persistence model with validation constraints.
Migration notes:
- javax.persistence and javax.validation imports must move to jakarta.*

### Class: ProductSpecification
File: src/main/java/io/fusion/air/microservice/adapters/repository/ProductSpecification.java
Type: Specification/repository criteria helper
Migration changes: 4 hotspot findings
Responsibility: Builds query predicates for products.
Migration notes:
- Criteria imports need jakarta namespace migration and compatibility verification with target Hibernate stack

## 4. Integration Points
- Kafka topic creators and stream setup under adapters/events/core
- REST API controllers under adapters/controllers and server/controllers
- Security filters and JWT helpers for authorization paths

## 5. Inferred Architectural Decisions
- ADR-001: Layered package architecture (adapters/domain/server/security)
- ADR-002: Annotation-driven Spring Boot service wiring
- ADR-003: JPA entity model with specification-style repository querying

## 6. Known Issues and Tech Debt
- Security config relies on deprecated/removed extension base class
- Very low test safety net (single detected test file)
- High concentration of namespace migration required in domain/adapters

## 7. Glossary
- Adapter: package layer bridging HTTP/filter events to domain logic
- Entity: JPA persistence model in order/reservation domains
- Specification: query composition helper for repository lookups
