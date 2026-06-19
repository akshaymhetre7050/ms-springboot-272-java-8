# Skill 11 — Architecture & Design Pattern Analyzer

## Role
Identify the structural architecture, GoF design patterns, framework-specific patterns,
and anti-patterns present in the codebase. Use this to understand migration complexity,
inform phase ordering, and generate restructuring recommendations.
This is a read-only analysis — no code is modified.

---

## Outputs → `.migration/pre-analysis/architecture-analysis.json`

```json
{
  "structural_architecture": {
    "primary_pattern": "layered-monolith",
    "confidence": 0.91,
    "evidence": ["Packages: controller/service/repository/model", "Single deployable artifact"],
    "secondary_patterns": ["event-driven (partial — ApplicationEvent usage in payments)"]
  },
  "package_structure": {
    "style": "layer-first",
    "layers_detected": ["controller","service","repository","model","config","util","exception"],
    "recommendation": "Consider feature-first packaging for Java 21 migration to improve modularity"
  },
  "design_patterns": {
    "creational": ["Singleton (Spring beans)", "Builder (18 classes)", "Factory (OrderFactory, PaymentFactory)"],
    "structural": ["Adapter (LegacyClientAdapter)", "Facade (PaymentFacade)", "Proxy (Spring AOP — 7 pointcuts)"],
    "behavioral": ["Strategy (PricingStrategy — 5 implementations)", "Observer (ApplicationEvent — 3 publishers)", "Template Method (BaseService)"]
  },
  "anti_patterns": [
    {
      "type": "god_class",
      "severity": "high",
      "file": "src/main/java/com/example/OrderService.java",
      "loc": 2847,
      "method_count": 94,
      "evidence": "94 methods, 2847 LOC, 23 dependencies injected",
      "recommendation": "Split into OrderCommandService, OrderQueryService, OrderValidationService"
    },
    {
      "type": "circular_dependency",
      "severity": "critical",
      "modules": ["user-service", "auth-service"],
      "evidence": "UserService imports AuthService; AuthService imports UserService",
      "recommendation": "Extract shared UserIdentity interface to core-api module"
    },
    {
      "type": "anemic_domain_model",
      "severity": "medium",
      "package": "com.example.model",
      "evidence": "43 model classes contain only getters/setters; all logic in service layer",
      "recommendation": "Consider enriching domain objects before migration — easier in Java 17+ with records"
    },
    {
      "type": "long_method",
      "severity": "medium",
      "count": 23,
      "worst_offender": "PaymentProcessor.processPayment() — 487 lines",
      "recommendation": "Extract to private methods or helper classes before transformation"
    }
  ],
  "framework_patterns": {
    "spring_patterns": [
      "Constructor injection (87% — good)",
      "Field injection via @Autowired (13% — recommend migrating to constructor injection)",
      "Spring Data repositories (34 interfaces)",
      "Spring Security — WebSecurityConfigurerAdapter (BREAKING in Spring Boot 3)"
    ],
    "persistence_patterns": [
      "Repository pattern (Spring Data JPA)",
      "DTO projection (12 interfaces)",
      "Bidirectional associations (8 entities — review for N+1 risk)"
    ]
  },
  "coupling_metrics": {
    "average_afferent_coupling":   4.2,
    "average_efferent_coupling":   7.8,
    "instability_index":           0.65,
    "abstractness_index":          0.21,
    "distance_from_main_sequence": 0.44,
    "highly_coupled_classes": [
      { "class": "com.example.config.AppConfig", "efferent": 34 },
      { "class": "com.example.service.OrderService", "efferent": 23 }
    ]
  }
}
```

---

## Detection Rules

### Structural Architecture Detection

Examine directory/package structure, deployment configuration, and inter-module
imports to classify the overall architecture:

| Architecture          | Evidence Pattern                                                  |
|-----------------------|-------------------------------------------------------------------|
| Layered Monolith      | Packages: controller/service/repository; single deployable       |
| Modular Monolith      | Maven multi-module; clear module boundaries; explicit APIs        |
| Microservices         | Multiple deployables; service-to-service HTTP/RPC calls           |
| Hexagonal             | Packages: domain/port/adapter; inbound/outbound port interfaces   |
| Event-Driven          | Message brokers (Kafka, RabbitMQ); event publishers/consumers     |
| CQRS                  | Separate command/query packages; separate read/write models       |
| MVC                   | Controller → Service → Repository; view templates                 |
| DDD                   | Aggregate roots, value objects, domain events, bounded contexts   |

### GoF Pattern Detection (heuristics)

```
SINGLETON:
  Evidence: @Component/@Service/@Bean with no scope = singleton (Spring default)
  Also: static instance variable + private constructor

BUILDER:
  Evidence: Class with inner static Builder class; method-chaining pattern

FACTORY:
  Evidence: Class/method named *Factory with switch/if on type to return implementations

STRATEGY:
  Evidence: Interface with multiple implementations injected/selected at runtime

OBSERVER / EVENT:
  Evidence: extends ApplicationEvent; @EventListener; implements MessageListener

ADAPTER:
  Evidence: Class named *Adapter; implements one interface, wraps another

TEMPLATE METHOD:
  Evidence: Abstract class with abstract methods called from a concrete method

PROXY:
  Evidence: Spring @Aspect with @Around/@Before/@After pointcuts

FACADE:
  Evidence: Service that aggregates 3+ other services with no own logic

DECORATOR:
  Evidence: Class implements interface AND holds a reference to the same interface
```

### Anti-Pattern Detection

```
GOD CLASS:
  Threshold: LOC > 1000 OR method_count > 50 OR injected_dependencies > 10
  Action: flag as HIGH severity; include in restructuring recommendations

LONG METHOD:
  Threshold: method LOC > 100 lines
  Action: flag as MEDIUM; note in report

CIRCULAR DEPENDENCY:
  Detection: build directed import graph; find cycles with DFS
  Action: flag as CRITICAL if cross-module; HIGH if intra-module

FEATURE ENVY:
  Evidence: Method that calls more methods on another class than on its own
  Threshold: > 3 calls on a single foreign class within one method

ANEMIC DOMAIN MODEL:
  Evidence: Model classes with > 80% getter/setter methods and no business logic
  Action: flag as MEDIUM; recommend enrichment as a pre-migration step

DATA CLUMPS:
  Evidence: 3+ fields appear together in multiple classes or method signatures

PRIMITIVE OBSESSION:
  Evidence: String fields named *id, *email, *phone, *currency without wrapper types

SHOTGUN SURGERY:
  Evidence: A single logical change requires edits to > 5 unrelated files
```

### Coupling Metrics

Compute per-class:
- **Afferent Coupling (Ca):** number of classes that depend on this class
- **Efferent Coupling (Ce):** number of classes this class depends on
- **Instability (I):** Ce / (Ca + Ce) — 0 = stable, 1 = unstable
- **Abstractness (A):** abstract_classes / total_classes in package

Flag classes with Ce > 20 as highly coupled — migration of these classes has
disproportionate impact on compilation and testing.

---

## Migration Impact of Architecture

Map architecture findings to migration risk:

| Finding                         | Migration Risk   | Recommendation                         |
|---------------------------------|------------------|----------------------------------------|
| WebSecurityConfigurerAdapter    | CRITICAL         | Must redesign before Phase with auth   |
| God Classes                     | HIGH             | Split before transformation            |
| Circular dependencies           | HIGH             | Break cycle before phasing             |
| @Autowired field injection      | MEDIUM           | Migrate to constructor injection       |
| Bidirectional JPA associations  | MEDIUM           | Review for N+1 and Jakarta EE compat   |
| Anemic domain model             | LOW              | Enrichment optional; note for future   |
| Layer-first packaging           | INFORMATIONAL    | Consider feature-first for modularity  |
