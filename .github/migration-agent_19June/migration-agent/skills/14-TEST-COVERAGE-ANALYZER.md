# Skill 14 — Test Coverage Analyzer

## Role
Map existing unit and integration test coverage across the codebase. Identify files
with zero coverage that are scheduled for migration. Prioritise which files need tests
written BEFORE migration runs (to provide a safety net). Recommend a coverage
improvement strategy. Estimate the effort to reach a safe coverage baseline.

---

## Outputs → `.migration/pre-analysis/test-coverage-analysis.json`

```json
{
  "overall_coverage": {
    "files_with_coverage":    412,
    "files_without_coverage": 127,
    "coverage_percentage":    76.4,
    "line_coverage_estimate": 61.2,
    "branch_coverage_estimate": 48.7
  },
  "coverage_by_module": {
    "core-api":         { "coverage_pct": 82, "files": 47, "uncovered_files": 6 },
    "payments-service": { "coverage_pct": 54, "files": 89, "uncovered_files": 31 },
    "auth-service":     { "coverage_pct": 71, "files": 38, "uncovered_files": 8 }
  },
  "critical_uncovered_files": [
    {
      "file": "src/main/java/com/example/payments/PaymentProcessor.java",
      "loc": 847,
      "migration_complexity": "P3",
      "migration_changes": 14,
      "risk": "critical",
      "reason": "P3 complexity + 14 migration changes + zero coverage = highest regression risk",
      "recommended_test_priority": 1,
      "suggested_test_types": ["unit", "integration"],
      "estimated_test_effort_hours": 6
    }
  ],
  "coverage_improvement_plan": {
    "target_coverage_pct": 80,
    "current_coverage_pct": 61.2,
    "files_to_cover": 38,
    "estimated_effort_days": 8,
    "priority_order": [
      "Critical (P3/P4 migration, zero coverage)",
      "High (P2 migration, <40% coverage)",
      "Medium (P1/P0 migration, no coverage)"
    ]
  },
  "test_framework_migration": {
    "current_framework": "junit4",
    "target_framework": "junit5",
    "test_files": 387,
    "migration_complexity": "low",
    "agentic_eligible_pct": 91,
    "notes": "@Test, @Before, @After, @Rule annotations all have direct JUnit 5 equivalents"
  }
}
```

---

## Analysis Steps

### Step 1 — Test File Inventory

Walk all files matching test file patterns from the language adapter.
Classify each test file:

| Test Type      | Detection                                              |
|----------------|--------------------------------------------------------|
| Unit test      | No DB, no HTTP, no Spring context; mocked dependencies |
| Integration    | @SpringBootTest, @DataJpaTest, @WebMvcTest, TestContainers |
| E2E / Contract | RestAssured, Pact, Karate, Cypress, Playwright        |
| Performance    | JMH, k6, Gatling                                       |

Count total test files, total test LOC, test-to-source LOC ratio.
A ratio below 0.3 indicates under-tested codebase overall.

### Step 2 — Coverage Mapping (without running a coverage tool)

Since we can't run JaCoCo/pytest-cov at analysis time, estimate coverage structurally:

**Method A — Naming Convention Match**
```
For each source file: src/main/java/com/example/foo/OrderService.java
Look for:            src/test/java/com/example/foo/OrderServiceTest.java
                     src/test/java/com/example/foo/OrderServiceTests.java
                     src/test/java/com/example/foo/TestOrderService.java
If found: file has coverage (estimated coverage: 60-80% — conservative)
If not:   file has zero coverage
```

**Method B — Import Scanning**
```
Scan all test files for import statements.
If test file imports com.example.foo.OrderService → maps as covering OrderService.
Build a test-to-source coverage map from all imports.
```

**Method C — Annotation Scanning**
```
For Spring:  @MockBean / @Autowired in test class → covered component
For Python:  from module import ClassName in test file → covered
For .NET:    [Fact] / [Test] classes that reference a type → covered
```

Use all three methods. A file is covered if ANY method detects coverage.
A file is ZERO-COVERAGE only if ALL methods find no test.

### Step 3 — Critical Uncovered File Identification

A file is CRITICAL UNCOVERED if ALL of:
- Zero test coverage detected
- Migration complexity is P2, P3, or P4
- Migration changes count >= 3
- File is NOT in `scope.exclude` list

For each critical uncovered file, compute a risk score:
```
risk_score = migration_changes × complexity_weight × (1 / (coverage + 0.01))

complexity_weight: P0=0.5, P1=1.0, P2=2.0, P3=4.0, P4=6.0
```

Sort by risk_score descending. Top 20 are MUST-TEST-BEFORE-MIGRATION.

### Step 4 — Coverage Improvement Recommendations

For each critical uncovered file, recommend:

```
File: PaymentProcessor.java (risk_score: 92.4, P3, 0% coverage)
─────────────────────────────────────────────────────────────────
Current state: No test file found
Migration risk: 14 changes, 3 of which are P3 (Hibernate Criteria + javax→jakarta)

Recommended tests to write BEFORE migration:
  1. Unit test — processPayment() happy path with mocked PaymentGateway
  2. Unit test — processPayment() with declined card → exception handling
  3. Unit test — calculateFee() with various currency types
  4. Integration test — full payment flow with @DataJpaTest

Estimated effort: 6 hours
Coverage target:  ≥ 75% line coverage on this file
─────────────────────────────────────────────────────────────────
```

### Step 5 — Coverage by Migration Phase

Map coverage gaps to the phase plan (from Skill 12):

```
Phase Coverage Risk Profile
──────────────────────────────────────────────────────────────
Phase 1 (Foundation)   — 82% covered — SAFE to migrate
Phase 2 (Data Layer)   — 54% covered — MEDIUM RISK: 31 uncovered files
Phase 3 (Domain Svcs)  — 68% covered — MEDIUM RISK: 19 uncovered files
Phase 7 (Security)     — 71% covered — HIGH RISK: always manual anyway
──────────────────────────────────────────────────────────────

Recommendation: Write tests for Phase 2 critical files BEFORE Phase 2 begins.
Estimated effort: 3 developer days.
```

### Step 6 — Test Framework Migration Assessment

Analyse the existing test framework version and estimate JUnit 4→5 / pytest / NUnit migration:

```
Test Framework Summary
──────────────────────────────────────────────────────────────
Current:    JUnit 4.13.2 (387 test files, 48,300 test LOC)
Target:     JUnit 5.10

Pattern coverage:
  @Test annotations:         312 files — direct replacement
  @Before / @After:          187 files — @BeforeEach / @AfterEach
  @BeforeClass / @AfterClass: 43 files — @BeforeAll / @AfterAll
  @RunWith(Spring):           98 files — @ExtendWith(SpringExtension)
  @RunWith(Mockito):          67 files — @ExtendWith(MockitoExtension)
  @Test(expected=...):        54 files — assertThrows(...)
  @Rule:                      23 files — requires case-by-case review
  Hamcrest assertThat:       134 files — still works; migration optional

Agentic-eligible: 91% (352 / 387 files)
Estimated Phase 8 effort: 1.5 days (agentic) + 0.5 days (review)
```
