# Skill 15 — Code Documenter

## Role
Generate structured, high-level documentation of the existing codebase before migration.
This documentation serves two purposes: (1) as a reference baseline for the migrated
code, and (2) as institutional knowledge capture — understanding the code's intent
before transformation changes its surface.

Documentation is generated at three levels: module, class, and key API.
Source-level comments are NOT generated — this is architecture-level documentation only.

---

## Outputs → `.migration/pre-analysis/code-documentation.md`

---

## Documentation Levels

### Level 1 — Module / Package Documentation

For each module (Maven module, .NET project, Python package, PHP namespace):

```markdown
## Module: payments-service

**Purpose:** Handles all payment processing, fee calculation, and payment gateway
integration. Central point for order-to-payment lifecycle management.

**Owned by:** Payments team  
**Last major change:** 2023-Q3 (added PayPal gateway)  
**Migration complexity:** HIGH (82% LOC affected)

**Exports (public API):**
- `PaymentService` — primary entry point for payment operations
- `PaymentProcessor` — low-level gateway communication
- `FeeCalculator` — fee and tax computation

**Key dependencies:**
- Inbound:  order-service, subscription-service
- Outbound: external.stripe-client, external.paypal-client, persistence.payment-repository

**Known issues / tech debt:**
- PaymentProcessor is a God Class (847 LOC, 94 methods) — flagged for splitting
- Hard-coded Stripe API version (v2018-02-06) — must be updated for Java 21 migration
```

### Level 2 — Class / Component Documentation

For each public class with migration changes, or any class with LOC > 200:

```markdown
### Class: PaymentProcessor

**File:** `src/main/java/com/example/payments/PaymentProcessor.java`  
**Type:** @Service (Spring singleton)  
**LOC:** 847  
**Migration changes:** 14 (3 × P3, 8 × P2, 3 × P1)

**Responsibility:** Orchestrates communication with payment gateways (Stripe, PayPal).
Handles retry logic, idempotency, and partial payment capture.

**Constructor dependencies:**
| Dependency              | Type              | Purpose                        |
|-------------------------|-------------------|--------------------------------|
| PaymentGatewayFactory   | @Autowired        | Selects correct gateway impl   |
| PaymentRepository       | @Autowired        | Persists payment records       |
| FeeCalculator           | @Autowired        | Computes fees before charge    |
| TransactionLogger       | @Autowired        | Audit trail for all operations |

**Key methods:**
| Method                       | Visibility | Purpose                              |
|------------------------------|------------|--------------------------------------|
| processPayment(Order, Card)  | public     | Main entry: validates, charges, saves|
| capturePreAuthorization(...) | public     | Two-step payment capture             |
| refundPayment(String txnId)  | public     | Full or partial refund               |
| buildGatewayRequest(...)     | private    | Maps domain objects to gateway DTO   |

**Migration notes:**
- Uses `javax.persistence.EntityManager` directly (→ `jakarta.*`)
- Uses Hibernate 5 Criteria for payment lookup queries (→ CriteriaBuilder in H6)
- Uses deprecated `org.hibernate.Session.createQuery(String)` (→ typed overload)
```

### Level 3 — Integration Point Documentation

Document all external integrations, message queues, and public APIs:

```markdown
## Integration Points

### External API: Stripe Payment Gateway
- Client class: `StripePaymentGateway`
- Protocol: HTTPS REST (Stripe Java SDK v22.x)
- Auth: API Key (`STRIPE_SECRET_KEY` env var)
- Migration impact: Stripe SDK v22 requires Java 11+; upgrade to v24+ for Java 21 ✓

### External API: PayPal
- Client class: `PayPalPaymentGateway`
- Protocol: HTTPS REST (PayPal Java SDK v1.14)
- ⚠ PayPal SDK v1.14 is EOL — no Java 21 compatible release
- Required action: Migrate to PayPal REST API v2 (direct HTTP) or SDK v2

### Message Queue: Order Events (RabbitMQ)
- Publisher: `OrderEventPublisher` → exchange `order.events`
- Consumer: `PaymentEventConsumer` ← queue `payment.commands`
- Schema: JSON (Jackson 2.14) — no migration impact

### REST API (exposed)
- Base path: `/api/v1/payments`
- 14 endpoints documented in `openapi.yaml`
- No breaking changes in migration scope
```

---

## Generation Process

### Step 1 — Module Inventory
For each module:
1. Read all public class declarations and their annotations.
2. Identify primary responsibility from class names, annotations, and public method signatures.
3. Build inbound/outbound dependency list from import statements.
4. Note any tech debt or known issues from discovery analysis.
5. Summarise in the Level 1 template above.

### Step 2 — Class Documentation (selective)
Generate Level 2 documentation for:
- All public classes with migration complexity P2 or above
- All classes with LOC > 200
- All classes flagged as anti-patterns (God Class, etc.)
- All `@Controller`, `@RestController`, `@Service`, `@Repository` classes
- All abstract base classes and key interfaces

**Do NOT document:**
- Auto-generated code (already excluded from scope)
- Simple DTOs with only getters/setters (document the module they belong to)
- Test classes (separate section in coverage analysis)
- Utility classes with fewer than 5 public methods

### Step 3 — Integration Point Discovery
Scan for:
- Classes with `@FeignClient`, `RestTemplate`, `WebClient`, `HttpClient` usage
- Classes with `@KafkaListener`, `@RabbitListener`, `@SqsListener` (or equivalents)
- Classes with `@Scheduled` (batch / background job entry points)
- Any class that parses a URL or makes an outbound HTTP call
- Any class that implements a public-facing REST endpoint

### Step 4 — Architectural Decision Records (ADRs)
Infer likely architectural decisions from code patterns and document them:

```markdown
## Inferred Architectural Decisions

**ADR-001: Repository Pattern**
The codebase uses Spring Data JPA repositories for all persistence. All database
access is mediated through repository interfaces — no direct SQL or JDBC.
Migration note: Spring Data remains compatible; only javax→jakarta rename needed.

**ADR-002: Service Layer Pattern**
Business logic is centralised in @Service classes. Controllers are thin and delegate
to services. This pattern is preserved post-migration.

**ADR-003: DTO Mapping**
The codebase uses manual DTO mapping (no MapStruct or ModelMapper).
Migration opportunity: consider introducing MapStruct post-migration for type safety.
```

### Step 5 — Documentation Output Format

Write to `.migration/pre-analysis/code-documentation.md`:

```
# Codebase Documentation — [Migration Name]
Generated: [timestamp]
Source version: [language] [version]

## 1. Codebase Overview
## 2. Module Documentation (Level 1)
## 3. Key Class Documentation (Level 2)
## 4. Integration Points
## 5. Inferred Architectural Decisions
## 6. Known Issues and Tech Debt (from discovery)
## 7. Glossary (domain terms extracted from class/method names)
```

Also write a condensed module-summary table for inclusion in the Migrator Report:

| Module              | Purpose (1 line)          | Size     | Migration %  | Key Risk             |
|---------------------|---------------------------|----------|--------------|----------------------|
| payments-service    | Payment gateway orchestr. | 89K LOC  | 82%          | God Class, Stripe SDK|
| auth-service        | Authentication & authz    | 42K LOC  | 68%          | Spring Security rewrite|
| core-api            | Shared entities & DTOs    | 187K LOC | 48%          | Jakarta namespace    |
