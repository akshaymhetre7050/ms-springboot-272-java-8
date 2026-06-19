# Skill 00 — Pre-Migration Analyzer (Entry Gate)

## Role
Orchestrate all pre-migration analysis modules before a single line of code is changed.
For codebases above the configured LOC threshold (default 50,000 lines), this phase is
**mandatory**. For smaller codebases it is optional but recommended.

The output of this phase is the **Migrator Agent Report** — a comprehensive document
giving full visibility into what the migration entails, how it will be phased, what it
will cost, and what risks exist. No transformation runs until this report is reviewed
and approved by the user.

---

## Activation

Activated automatically by the Orchestrator when:
- `pre_migration_analysis.enabled: true` in `.migration.yml`, OR
- Total LOC detected > `pre_migration_analysis.auto_trigger_above_loc` (default: 50,000)

Can also be triggered standalone:
> "Run pre-migration analysis on this repo"
> "Analyse [repo] before migrating — give me full visibility"

---

## Pre-Analysis Pipeline (8 modules, run in order)

```
[00] PRE-MIGRATION-ANALYZER orchestrates:
      │
      ├─ [10] LOC-ANALYZER             → LOC inventory by file/module/type
      ├─ [11] ARCHITECTURE-ANALYZER    → Structural + design pattern detection
      ├─ [12] PHASE-PLANNER            → Bundle plan for large codebases
      ├─ [13] TOKEN-COST-ESTIMATOR     → Token budget + cost forecast
      ├─ [14] TEST-COVERAGE-ANALYZER   → Coverage map + pre-migration test gaps
      ├─ [15] CODE-DOCUMENTER          → High-level documentation of existing code
      ├─ [16] RESTRUCTURING-ADVISOR    → Pattern-based refactor recommendations
      └─ [17] MIGRATOR-REPORT-GENERATOR → Consolidated report (all above)
```

All modules write their output to `.migration/pre-analysis/`:

```
.migration/pre-analysis/
├── loc-analysis.json
├── architecture-analysis.json
├── phase-plan.json
├── token-cost-estimate.json
├── test-coverage-analysis.json
├── code-documentation.md
├── restructuring-recommendations.json
└── MIGRATOR-AGENT-REPORT.md          ← Final consolidated report
```

---

## Inputs

| Input                    | Source                        |
|--------------------------|-------------------------------|
| Repository root          | Orchestrator state            |
| Migration config         | `.migration.yml`              |
| Language adapter         | `lang/[LANGUAGE].md`         |
| Discovery output         | `.migration/discovery.json`  |

Note: Pre-Migration Analysis runs **after** Discovery (Skill 01) and **before** Impact
Assessment (Skill 02). Discovery supplies the file inventory and API map so the analysis
modules have complete data to work with.

---

## Execution Protocol

### Step 1 — Scope Confirmation
Report the scope that will be analysed and confirm with user before running:

```
Pre-Migration Analysis — Scope Confirmation
─────────────────────────────────────────────
Repository:     /path/to/repo
Language:       Java 8 → Java 21
Files in scope: 4,847
Estimated LOC:  1,024,300
Modules:        12

Analysis modules to run:
  ✓ LOC Analysis
  ✓ Architecture & Design Pattern Analysis
  ✓ Phase Planning (large codebase detected)
  ✓ Token & Cost Estimation
  ✓ Test Coverage Analysis
  ✓ Code Documentation Generation
  ✓ Restructuring Recommendations
  ✓ Migrator Agent Report

Estimated analysis time: 20–35 minutes

Type PROCEED to begin, or disable any module first.
─────────────────────────────────────────────
```

### Step 2 — Run Modules Sequentially
Execute each module in pipeline order. After each module completes, print a one-line
status update. Do not pause for user input between modules unless a module fails.

### Step 3 — Gate Review
After all modules complete, present the Migrator Agent Report summary.
**Do not proceed to Impact Assessment or Transformation** until the user explicitly
confirms the phase plan and acknowledges the cost estimate.

Gate confirmation prompt:
```
Pre-Migration Analysis Complete
────────────────────────────────────────────────────────
Report saved: .migration/pre-analysis/MIGRATOR-AGENT-REPORT.md

Key findings:
  LOC to migrate:      847,200 / 1,024,300 (82.7%)
  Architecture:        Layered monolith (12 modules)
  Phases recommended:  8 phases over ~6 sprints
  Estimated cost:      $180–$240 USD (full run)
  Test coverage:       61% — 23 critical files uncovered
  Restructuring items: 14 high-priority recommendations

BEFORE PROCEEDING:
  ⚠  23 critical files have zero test coverage — recommend writing
     tests for these files before migration runs.
  ⚠  3 God Classes identified — recommend splitting before Phase 4.
  ⚠  Phase 1 is prerequisite for all other phases (foundation classes).

Type CONTINUE to proceed to Impact Assessment and Transformation,
or EXIT to review the report first and return later.
────────────────────────────────────────────────────────
```

---

## Configuration Block (in `.migration.yml`)

```yaml
pre_migration_analysis:
  enabled: true
  auto_trigger_above_loc: 50000

  modules:
    loc_analysis: true
    architecture_analysis: true
    phase_planning: true
    token_cost_estimation: true
    test_coverage_analysis: true
    code_documentation: true
    restructuring_recommendations: true

  phase_planning:
    max_loc_per_phase: 100000
    max_files_per_phase: 500
    respect_module_boundaries: true

  token_cost_estimation:
    model: claude-sonnet-4-6
    budget_alert_usd: 100.00
    budget_hard_limit_usd: 0       # 0 = no hard limit; set a value to block if exceeded

  test_coverage:
    fail_if_critical_uncovered: false   # true = block migration until critical files covered
    critical_file_patterns:
      - "**/*Service.java"
      - "**/*Repository.java"
      - "**/*Controller.java"

  report:
    output_path: ".migration/pre-analysis/"
    formats: [markdown]
    open_after_generation: false
```
