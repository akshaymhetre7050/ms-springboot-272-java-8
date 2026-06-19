# Skill 02 — Impact Assessment Agent

## Role
Take the discovery output and produce a detailed impact model: per-file complexity
scores, module-level blast radius, effort estimates, a dependency-ordered migration
sequence, and a prioritised list of the 20% of changes that will unblock the other 80%.

---

## Inputs

| Input                       | Source                          |
|-----------------------------|---------------------------------|
| Discovery output            | `.migration/discovery.json`     |
| Migration config            | `.migration.yml`                |
| Language adapter            | `lang/[LANGUAGE].md`           |

---

## Outputs

Write to `.migration/impact.json`:

```json
{
  "session_id": "...",
  "complexity_scores": {
    "src/main/java/com/example/AuthFilter.java": {
      "score": 3.2,
      "tier": "P1",
      "issues": 7,
      "test_coverage": true,
      "dependencies_on_this_file": 12,
      "change_types": ["import_update", "api_rename"],
      "has_direct_replacement": true,
      "estimated_effort_minutes": 8
    }
  },
  "module_summary": {
    "auth-service": {
      "files": 23,
      "total_score": 47.3,
      "tier": "P1",
      "migration_order": 1,
      "blocks": ["api-gateway", "user-service"]
    }
  },
  "critical_path": [
    "src/main/java/com/example/base/BaseEntity.java",
    "src/main/java/com/example/config/AppConfig.java"
  ],
  "effort_estimate": {
    "total_minutes": 840,
    "agentic_minutes": 120,
    "assisted_minutes": 480,
    "manual_minutes": 240,
    "confidence": "medium"
  }
}
```

---

## Assessment Steps

### Step 1 — File Complexity Scoring

For each file in the discovery output, compute a complexity score using:

```
score = (issue_count × issue_weight)
      + (dependency_count × 0.5)
      + (no_test_coverage × 3.0)
      + (reflection_usage × 2.0)
      + (security_sensitive × 5.0)
      + (architectural_change_needed × 8.0)
```

Issue weights by type:
```
import_update           0.5   (mechanical, 1:1 replacement)
api_rename              0.8   (mechanical, 1:1 with slight syntax change)
deprecated_replacement  1.0   (requires choosing the right replacement)
annotation_change       1.2   (may have semantic differences)
config_key_change       1.5   (risk of silent misconfiguration)
security_api_change     4.0   (always requires human review)
architectural_change    6.0   (no direct equivalent — needs redesign)
```

### Step 2 — Complexity Tier Classification

| Tier | Score Range | Meaning                                       | Default Route |
|------|-------------|-----------------------------------------------|---------------|
| P0   | 0.0 – 1.5   | Trivial — single mechanical change            | Agentic       |
| P1   | 1.5 – 4.0   | Simple — a few mechanical changes             | Agentic       |
| P2   | 4.0 – 10.0  | Moderate — mix of mechanical + judgment calls | Assisted      |
| P3   | 10.0 – 25.0 | Complex — significant reasoning required      | Assisted      |
| P4   | 25.0+       | Architectural — requires design decisions     | Manual        |

Tier is overridden to Manual regardless of score if:
- File path matches `safety.blocked_paths`
- File matches `safety.require_human_approval_for`
- `change_types` contains any entry in `routing.agentic.blocked_change_types`

### Step 3 — Module Blast Radius

Group files by module (Maven module, .NET project, Python package, etc.).
For each module:
1. Sum complexity scores of all files in the module.
2. Identify which other modules import from this module (forward dependencies).
3. Rank modules by: (own complexity) + (sum of dependent module complexity × 0.3).
4. Order modules for migration: migrate highest-dependency-count modules first
   (fixing a base utility class unblocks everything that imports it).

### Step 4 — Critical Path Identification

The critical path is the ordered list of files/modules whose migration unblocks the most
downstream changes. Identify it as follows:
1. Build a directed acyclic graph (DAG) of file-level imports.
2. Find files with the highest in-degree (most things import them).
3. Among those, prefer files with P0/P1 complexity (easy to fix, high impact).
4. These are your "quick wins" — migrate these first to unblock parallel work.

Report the top 10 critical path items to the user with a clear explanation of why each
one is on the list.

### Step 5 — Effort Estimation

Estimate migration time per file based on:
- Complexity tier × base time:
  - P0: 3–5 min | P1: 8–15 min | P2: 20–45 min | P3: 60–120 min | P4: 240+ min
- Adjust upward if: no test coverage (+50%), reflection usage (+30%), cross-module change (+20%)
- Adjust downward if: high pattern library match rate (−30%)

Produce totals split by agentic / assisted / manual.
Express confidence in the estimate: low / medium / high based on discovery completeness.

### Step 6 — Migration Sequence Plan

Produce a recommended sequence:

```
Wave 1 (Critical Path)    — Files that unblock everything else
Wave 2 (P0/P1 Agentic)    — All auto-migratable files
Wave 3 (P2 Assisted)      — Human-reviewed files
Wave 4 (P3 Assisted)      — Complex files requiring careful review
Wave 5 (P4 Manual)        — Architectural changes, planned separately
```

Within each wave, order by module dependency graph (dependencies first).

### Step 7 — Summary Report

Print to console:
```
Impact Assessment Complete
──────────────────────────────────────────────
Complexity distribution:
  P0 (trivial):        89 files  → Agentic
  P1 (simple):         67 files  → Agentic
  P2 (moderate):       94 files  → Assisted
  P3 (complex):        47 files  → Assisted
  P4 (architectural):  15 files  → Manual

Critical path (top 5 files to migrate first):
  1. src/.../BaseEntity.java        (23 files depend on this)
  2. src/.../AppConfig.java         (19 files depend on this)
  3. src/.../SecurityConfig.java    (14 files, MANUAL required)
  4. src/.../DatabaseConfig.java    (11 files depend on this)
  5. src/.../HttpClientFactory.java  (9 files depend on this)

Estimated effort:
  Agentic:   ~2 hours  (automated)
  Assisted:  ~14 hours (human review)
  Manual:    ~8 hours  (architectural work)
  Total:     ~24 hours

Migration waves: 5
──────────────────────────────────────────────
Output: .migration/impact.json
```
