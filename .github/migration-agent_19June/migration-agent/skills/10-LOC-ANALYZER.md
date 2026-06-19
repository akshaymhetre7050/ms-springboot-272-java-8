# Skill 10 — LOC Analyzer

## Role
Produce a precise, categorised count of every line of code in scope: how many lines
need migration, how many are safe to leave, how many are dead code, and how many are
test code. Break results down by module, file type, change category, and risk level.

---

## Outputs → `.migration/pre-analysis/loc-analysis.json`

```json
{
  "summary": {
    "total_loc":           1024300,
    "source_loc":           847200,
    "test_loc":             142600,
    "config_loc":            18300,
    "generated_loc":         16200,
    "blank_and_comment_loc":  92400,

    "loc_requiring_migration": 382100,
    "loc_safe_no_change":      465100,
    "loc_dead_code_suspect":    38400,

    "migration_percentage": 45.1
  },
  "by_module": {
    "core-api": {
      "total_loc": 187400,
      "migration_loc": 94200,
      "test_loc": 34100,
      "coverage_ratio": 0.62,
      "dead_code_suspect": 4200
    }
  },
  "by_change_category": {
    "import_update":           42100,
    "api_rename":              38700,
    "deprecated_replacement":  61400,
    "annotation_change":       14200,
    "config_key_change":        8900,
    "architectural_change":    22800,
    "test_framework_update":   48300,
    "build_config":             6700
  },
  "by_risk": {
    "critical":  12400,
    "high":      48700,
    "medium":   186300,
    "low":      134700
  },
  "dead_code_suspects": [
    {
      "file": "src/main/java/com/example/LegacyBatchJob.java",
      "loc": 342,
      "reason": "No callers found in call graph; no test coverage; last modified 2019"
    }
  ]
}
```

---

## Analysis Steps

### Step 1 — Raw Line Count

Walk all files in scope. For each file count:

| Line Type               | Rule                                                        |
|-------------------------|-------------------------------------------------------------|
| Blank lines             | Empty or whitespace-only                                    |
| Comment lines           | Starts with `//`, `#`, `*`, `<!--` (language-specific)    |
| Import/using lines      | Import declarations (`import`, `using`, `require`, etc.)   |
| Annotation-only lines   | Lines that are only an annotation                           |
| Code lines              | Everything else                                             |

Separate counts for: source, test, config (`*.yml`, `*.xml`, `*.properties`), and
generated files (detected by `@generated`, `DO NOT EDIT` comment, or path patterns).

### Step 2 — Migration LOC Classification

For each code line flagged in the discovery scan (`discovery.json → api_usages`),
classify it into a change category:

```
IMPORT_UPDATE            — Line is an import that needs renaming
API_RENAME               — Method/class call that maps 1:1 to a new name
DEPRECATED_REPLACEMENT   — Uses deprecated API with a recommended replacement
ANNOTATION_CHANGE        — Annotation that changes name or semantics
CONFIG_KEY_CHANGE        — Config property/key that was renamed or moved
BUILD_CONFIG             — pom.xml / build.gradle version or plugin line
TEST_FRAMEWORK_UPDATE    — JUnit/TestNG/pytest assertion or annotation
ARCHITECTURAL_CHANGE     — No direct replacement; requires design work
SAFE_NO_CHANGE           — In-scope but not affected by this migration
```

### Step 3 — Dead Code Detection

Flag files and methods as **dead code suspects** if ALL of the following are true:
- Zero call graph inbound references from any other in-scope file
- Zero test coverage
- Last modified date > 2 years before the migration run date
- Not an entry point (not `main()`, not a public API endpoint, not a scheduled job)

**Never remove dead code automatically.** Flag for human review only.

### Step 4 — Module-Level Breakdown

For each Maven module / .NET project / Python package / PHP namespace:
- Total LOC, migration LOC, test LOC
- Migration percentage (migration LOC / source LOC)
- Coverage ratio (test LOC / source LOC — approximate)
- Identify modules with highest migration density (prioritise in phase plan)

### Step 5 — LOC Migration Heatmap (text representation)

Produce a text heatmap for the report sorted by migration density:

```
Module Migration Density (% of source LOC requiring change)
──────────────────────────────────────────────────────────────
payments-service  ████████████████████░░░░  82% (94,200 LOC)
auth-service      █████████████████░░░░░░░  68% (41,800 LOC)
core-api          ████████████░░░░░░░░░░░░  48% (187,400 LOC)
user-service      █████████░░░░░░░░░░░░░░░  36% (78,300 LOC)
reporting         ████░░░░░░░░░░░░░░░░░░░░  18% (22,100 LOC)
notifications     ██░░░░░░░░░░░░░░░░░░░░░░   9% (11,400 LOC)
──────────────────────────────────────────────────────────────
Total: 382,100 / 847,200 LOC (45.1%)
```

### Step 6 — LOC Complexity vs Volume Matrix

Produce a 2×2 classification for planning purposes:

```
                    LOW migration %     HIGH migration %
                 ┌──────────────────┬──────────────────┐
HIGH LOC volume  │  BATCH SAFE      │  BATCH CAREFUL   │
                 │  (reporting,     │  (core-api,      │
                 │   notifications) │   payments)      │
                 ├──────────────────┼──────────────────┤
LOW LOC volume   │  QUICK WIN       │  TACKLE EARLY    │
                 │  (utilities,     │  (auth, config)  │
                 │   DTOs)          │                  │
                 └──────────────────┴──────────────────┘
```

BATCH CAREFUL modules → run in dedicated phases with extra validation gates.
TACKLE EARLY modules → migrate first to unblock dependencies.
QUICK WIN modules → batch process in bulk.
BATCH SAFE modules → lowest priority; run last.
