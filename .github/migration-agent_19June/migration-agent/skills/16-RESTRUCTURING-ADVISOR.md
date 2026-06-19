# Skill 16 — Restructuring Advisor

## Role
Identify areas of the codebase where restructuring will make the migration safer,
reduce long-term debt, or unlock new capabilities of the target runtime. Produce
a prioritised, actionable set of recommendations with effort estimates and sequencing
advice. Distinguish between restructuring that must happen BEFORE migration, alongside
migration, and after migration.

---

## Outputs → `.migration/pre-analysis/restructuring-recommendations.json`

```json
{
  "total_recommendations": 14,
  "by_priority": { "P0_blockers": 2, "P1_before_migration": 4, "P2_during_migration": 5, "P3_post_migration": 3 },
  "total_estimated_effort_days": 22,
  "recommendations": [
    {
      "id": "RST-001",
      "priority": "P0",
      "timing": "before_migration",
      "title": "Break UserService ↔ AuthService circular dependency",
      "category": "architectural",
      "anti_pattern": "circular_dependency",
      "affected_files": ["UserService.java", "AuthService.java"],
      "impact_if_not_fixed": "COMPILE FAILURE on Java 9+ module path; blocks Phase 1",
      "recommendation": "Extract UserIdentity interface to core-api. Both services depend on core-api, not on each other.",
      "implementation_steps": [
        "Create UserIdentity interface in core-api with id(), email(), roles()",
        "Refactor AuthService to accept UserIdentity instead of UserService",
        "Refactor UserService to not import AuthService (push auth checks to caller)"
      ],
      "effort_days": 1,
      "risk_if_delayed": "MIGRATION BLOCKED"
    },
    {
      "id": "RST-002",
      "priority": "P0",
      "timing": "before_migration",
      "title": "Split OrderService God Class",
      "category": "design_pattern",
      "anti_pattern": "god_class",
      "affected_files": ["OrderService.java"],
      "loc": 2847,
      "method_count": 94,
      "impact_if_not_fixed": "God Class transformation has unpredictable blast radius; 23 files import this single class",
      "recommendation": "Split into OrderCommandService (mutations), OrderQueryService (reads), OrderValidationService (rules)",
      "implementation_steps": [
        "Identify method groups by responsibility using method name analysis",
        "Create 3 new service classes, each focused on one responsibility",
        "Move methods in groups — test after each group move",
        "Update all 23 importers to import the correct sub-service",
        "Deprecate original OrderService as a thin facade temporarily",
        "Remove facade in Phase 3"
      ],
      "effort_days": 2,
      "design_pattern_applied": "Single Responsibility Principle + CQRS (partial)"
    },
    {
      "id": "RST-003",
      "priority": "P1",
      "timing": "before_migration",
      "title": "Migrate @Autowired field injection to constructor injection",
      "category": "spring_best_practice",
      "affected_files_count": 67,
      "impact_if_not_fixed": "Field injection still works in Spring Boot 3 but is explicitly discouraged; creates hidden coupling",
      "recommendation": "Convert all @Autowired fields to constructor-injected final fields",
      "agentic_eligible": true,
      "confidence": 0.94,
      "effort_days": 0.5,
      "notes": "This is automatable — add to agentic transformation scope"
    },
    {
      "id": "RST-004",
      "priority": "P1",
      "timing": "before_migration",
      "title": "Redesign Spring Security configuration",
      "category": "breaking_change_architectural",
      "anti_pattern": "WebSecurityConfigurerAdapter_usage",
      "affected_files": ["SecurityConfig.java", "OAuth2Config.java"],
      "impact_if_not_fixed": "COMPILE FAILURE — WebSecurityConfigurerAdapter removed in Spring Boot 3",
      "recommendation": "Replace extends WebSecurityConfigurerAdapter with @Bean SecurityFilterChain and @Bean WebSecurityCustomizer",
      "implementation_steps": [
        "Map existing configure(HttpSecurity) method to SecurityFilterChain @Bean",
        "Map configure(WebSecurity) to WebSecurityCustomizer @Bean",
        "Map configure(AuthenticationManagerBuilder) to AuthenticationManager @Bean",
        "Test all auth flows: login, logout, protected endpoints, CSRF"
      ],
      "effort_days": 3,
      "timing_note": "Can be done in a feature branch before Phase 7"
    }
  ]
}
```

---

## Recommendation Categories and Triggers

### P0 — Blockers (MUST fix before migration starts)

| Trigger                              | Recommendation Pattern                                    |
|--------------------------------------|-----------------------------------------------------------|
| Circular module dependency           | Extract shared interface/model to a lower-level module    |
| WebSecurityConfigurerAdapter present | Redesign to SecurityFilterChain + @Bean pattern           |
| `BinaryFormatter` in .NET            | Replace with System.Text.Json or custom serializer        |
| `System.Web.UI.Page` (WebForms)      | Plan MVC/Razor/Blazor migration as separate workstream    |

### P1 — Before Migration (reduces migration risk significantly)

| Trigger                              | Recommendation Pattern                                    |
|--------------------------------------|-----------------------------------------------------------|
| God Class (LOC > 1000, methods > 50) | Split by Single Responsibility Principle                  |
| Long Method (> 100 LOC)              | Extract to named private methods or helpers               |
| @Autowired field injection (Java)    | Convert to constructor injection                          |
| Critical uncovered files (0% test)   | Write unit tests before migration                         |
| Bidirectional JPA associations       | Review fetch strategy; consider @JsonManagedReference     |

### P2 — During Migration (improve while migrating)

| Trigger                              | Recommendation Pattern                                    |
|--------------------------------------|-----------------------------------------------------------|
| Date/Calendar usage                  | Migrate to java.time.* while doing javax→jakarta pass     |
| Checked exceptions on streams        | Wrap in unchecked exceptions (Java 17 + records improve this)|
| String concatenation in loops        | StringBuilder; or Java 17+ text blocks where appropriate  |
| Raw types (List, Map without <>)     | Add generics; Java 17 stricter on raw type warnings       |
| Manual null checks                   | Introduce Optional<> where appropriate                    |
| XML Spring config (*.xml beans)      | Migrate to @Configuration + @Bean while touching anyway   |

### P3 — Post Migration (modernisation opportunities)

| Trigger                              | Recommendation Pattern                                    |
|--------------------------------------|-----------------------------------------------------------|
| Layer-first package structure        | Consider feature-first packaging for new features        |
| Mutable DTOs                         | Replace with Java 14+ Records for immutable value objects |
| Verbose pattern matching with if/else| Java 17+ sealed classes + pattern matching                |
| Manual builder classes               | Java 16+ records may eliminate some builders              |
| Repeated null checks                 | Java 17 pattern matching `instanceof` with binding        |
| Old-style switch statements          | Java 14+ switch expressions                               |
| Anemic domain model                  | Enrich domain objects — enabled by better Java type system|

---

## Recommendation Formatting for Report

Present recommendations grouped by timing:

```
Restructuring Recommendations
══════════════════════════════════════════════════════════════════════════

BEFORE MIGRATION — Blockers and risk reducers (total: ~6 days effort)
──────────────────────────────────────────────────────────────────────
[P0] RST-001 Break circular dependency: UserService ↔ AuthService     1 day
     → Risk if skipped: COMPILE FAILURE on module path
[P0] RST-002 Split OrderService God Class (2,847 LOC) → 3 services    2 days
     → Risk if skipped: Unpredictable blast radius in Phase 3
[P1] RST-003 Migrate @Autowired → constructor injection (67 files)    0.5 days (agentic)
[P1] RST-004 Redesign Spring Security configuration                    3 days
     → Required: WebSecurityConfigurerAdapter removed in Spring Boot 3

DURING MIGRATION — Improve while migrating (apply in transformation pass)
──────────────────────────────────────────────────────────────────────
[P2] RST-005 Migrate Date/Calendar → java.time.* (38 files)           agentic
[P2] RST-006 Add generics to raw type usages (23 files)               agentic
[P2] RST-007 Migrate XML bean config → @Configuration (4 files)       assisted

POST MIGRATION — Modernisation (schedule as separate workstreams)
──────────────────────────────────────────────────────────────────────
[P3] RST-008 Introduce Java Records for 12 pure value objects          3 days
[P3] RST-009 Apply pattern matching instanceof across codebase         2 days
[P3] RST-010 Consider feature-first packaging refactor                 5 days (large)

══════════════════════════════════════════════════════════════════════════
Total before/during migration effort: ~12.5 days
Post-migration modernisation effort:  ~10 days (separate roadmap item)
```
