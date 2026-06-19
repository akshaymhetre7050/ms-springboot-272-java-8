# Skill 12 — Phase Planner

## Role
For codebases exceeding the configured LOC threshold, build a dependency-ordered,
risk-aware migration plan split into bounded phases. Each phase has a defined scope,
entry criteria, exit criteria (go/no-go gate), estimated duration, and rollback plan.
This is the blueprint that the Orchestrator executes phase by phase.

---

## Outputs → `.migration/pre-analysis/phase-plan.json`

```json
{
  "total_phases": 8,
  "total_files": 4847,
  "total_loc_to_migrate": 382100,
  "estimated_calendar_weeks": 6,
  "phases": [
    {
      "phase_id": 1,
      "name": "Foundation — Base Classes, DTOs, Utilities",
      "description": "Highest inbound dependency modules — migrate first to unblock everything else",
      "modules": ["core-api", "shared-dto", "common-util"],
      "files": 287,
      "loc_to_migrate": 34800,
      "complexity_distribution": { "P0": 142, "P1": 98, "P2": 38, "P3": 9, "P4": 0 },
      "agentic_eligible_pct": 84,
      "estimated_days": 2,
      "entry_criteria": ["Baseline build passes on target JDK"],
      "exit_criteria": ["All files compile on Java 21", "Unit tests pass", "No regressions vs baseline"],
      "prerequisites": [],
      "blocked_by": [],
      "blocks": [2, 3, 4, 5, 6, 7, 8],
      "risk_level": "medium",
      "rollback_strategy": "git_revert phase-1 branch"
    },
    {
      "phase_id": 2,
      "name": "Data Layer — Repositories, Entities, Migrations",
      "modules": ["persistence", "user-repository", "order-repository"],
      "files": 412,
      "loc_to_migrate": 58200,
      "complexity_distribution": { "P0": 89, "P1": 187, "P2": 112, "P3": 24, "P4": 0 },
      "agentic_eligible_pct": 71,
      "estimated_days": 3,
      "entry_criteria": ["Phase 1 exit criteria met"],
      "exit_criteria": ["Hibernate 6 migration complete", "All entity tests pass", "No N+1 regressions"],
      "prerequisites": [1],
      "blocks": [3, 4],
      "risk_level": "high",
      "special_concerns": ["Bidirectional associations", "Hibernate Criteria API removal"]
    }
  ],
  "architectural_prerequisites": [
    {
      "action": "Split OrderService God Class into 3 services",
      "required_before_phase": 4,
      "effort_days": 2,
      "reason": "God class transformation will have too high a blast radius inside a migration"
    },
    {
      "action": "Break UserService ↔ AuthService circular dependency",
      "required_before_phase": 1,
      "effort_days": 1,
      "reason": "Circular dependency causes unpredictable compile order on Java 9+ module path"
    }
  ]
}
```

---

## Phasing Algorithm

### Step 1 — Determine Number of Phases

```
max_loc_per_phase   = config.pre_migration_analysis.phase_planning.max_loc_per_phase (default 100,000)
max_files_per_phase = config.pre_migration_analysis.phase_planning.max_files_per_phase (default 500)

min_phases_by_loc   = ceil(total_migration_loc / max_loc_per_phase)
min_phases_by_files = ceil(total_files_in_scope / max_files_per_phase)
base_phase_count    = max(min_phases_by_loc, min_phases_by_files)

Add phases for:
  +1 if circular dependencies exist (prerequisite phase)
  +1 if P4 architectural changes exist (dedicated architectural phase)
  +1 if security/auth modules are present (isolated security phase)
```

### Step 2 — Phase Type Template

Assign each module to a phase type based on its role:

| Phase Type          | Modules                                     | Run Order |
|---------------------|---------------------------------------------|-----------|
| PREREQUISITE        | Break circular deps; split God Classes      | 0 (manual)|
| FOUNDATION          | Base classes, DTOs, value objects, utils    | 1         |
| DATA_LAYER          | Entities, repositories, migrations          | 2         |
| DOMAIN_SERVICES     | Domain services, business logic             | 3         |
| APPLICATION_LAYER   | Application services, use cases, CQRS       | 4         |
| API_LAYER           | Controllers, REST/GraphQL handlers          | 5         |
| INTEGRATIONS        | External API clients, messaging, adapters   | 6         |
| SECURITY_AUTH       | Security config, auth filters, permissions  | 7 (manual)|
| BATCH_SCHEDULED     | Batch jobs, scheduled tasks, workers        | 7         |
| TEST_MIGRATION      | Test framework upgrades (JUnit 4→5 etc.)    | 8         |
| CONFIG_DEVOPS       | Build files, CI/CD, Dockerfiles, configs    | 9         |

### Step 3 — Dependency-Ordered Assignment

For each module, place it in the earliest phase whose prerequisites are already met:
1. Build import/dependency DAG from discovery data.
2. Topological sort modules by dependency depth (leaves first = fewest inbound deps).
3. Assign to phase buckets respecting max_loc_per_phase and max_files_per_phase limits.
4. Ensure modules with circular deps are flagged for prerequisite phase.

### Step 4 — Phase Entry and Exit Criteria

**Standard entry criteria (all phases):**
- Previous phase exit criteria fully met
- No open P0/P1 issues from previous phase
- Pre-phase baseline build passes on target runtime

**Standard exit criteria (all phases):**
- All files in phase scope compile on target runtime
- All unit tests in scope pass
- No new failures vs baseline
- Change manifest updated and committed
- Phase report section written

**Phase-specific exit criteria:**
- DATA_LAYER: ORM tests pass; no N+1 query regressions
- SECURITY_AUTH: Penetration smoke test passes; existing auth flows verified
- API_LAYER: API contract tests pass; no endpoint changes in response schema

### Step 5 — Risk and Duration Estimates

```
Phase duration (days) = (agentic_files × 0.5 min + assisted_files × 15 min + manual_files × 90 min)
                        / available_developer_hours_per_day (default: 360 min)
                        × risk_multiplier

Risk multipliers:
  P0/P1 dominated phase: × 1.0
  P2/P3 dominated phase: × 1.4
  Contains P4 items:     × 2.0
  Security/auth phase:   × 2.5
```

---

## Phase Plan Output for Report

```
Migration Phase Plan — 8 Phases over ~6 Sprints
══════════════════════════════════════════════════════════════════════════════

⚠ PREREQUISITE ACTIONS (before Phase 1 — manual developer work):
   1. Break circular dependency: UserService ↔ AuthService          ~1 day
   2. Split OrderService God Class → 3 focused services             ~2 days
   ─────────────────────────────────────────────────────────────────
   Prerequisite total: ~3 developer days

──────────────────────────────────────────────────────────────────────────────
Phase 1 │ Foundation (core-api, shared-dto, common-util)
        │ Files: 287  │ Migration LOC: 34,800  │ 84% agentic-eligible
        │ Risk: MEDIUM │ Estimated: 2 days      │ Blocks: all other phases
──────────────────────────────────────────────────────────────────────────────
Phase 2 │ Data Layer (persistence, repositories, entities)
        │ Files: 412  │ Migration LOC: 58,200  │ 71% agentic-eligible
        │ Risk: HIGH   │ Estimated: 3 days      │ Requires: Phase 1
        │ ⚠ Hibernate 6 Criteria API removal — 24 P3 files need review
──────────────────────────────────────────────────────────────────────────────
Phase 3 │ Domain Services (order, payment, user domain)
        │ Files: 621  │ Migration LOC: 78,400  │ 68% agentic-eligible
        │ Risk: HIGH   │ Estimated: 4 days      │ Requires: Phase 1, 2
──────────────────────────────────────────────────────────────────────────────
Phase 4 │ Application Layer (application services, use cases)
        │ Files: 534  │ Migration LOC: 62,100  │ 73% agentic-eligible
        │ Risk: MEDIUM │ Estimated: 3 days      │ Requires: Phase 3
──────────────────────────────────────────────────────────────────────────────
Phase 5 │ API Layer (REST controllers, OpenAPI)
        │ Files: 289  │ Migration LOC: 34,200  │ 79% agentic-eligible
        │ Risk: MEDIUM │ Estimated: 2 days      │ Requires: Phase 4
──────────────────────────────────────────────────────────────────────────────
Phase 6 │ Integrations (external clients, messaging, adapters)
        │ Files: 187  │ Migration LOC: 28,700  │ 61% agentic-eligible
        │ Risk: HIGH   │ Estimated: 3 days      │ Requires: Phase 4
──────────────────────────────────────────────────────────────────────────────
Phase 7 │ Security & Auth (MANUAL — no agentic)
        │ Files: 43   │ Migration LOC: 12,400  │ 0% agentic-eligible
        │ Risk: CRITICAL│ Estimated: 4 days    │ Requires: Phase 5, 6
        │ ⚠ WebSecurityConfigurerAdapter removal — full redesign required
──────────────────────────────────────────────────────────────────────────────
Phase 8 │ Tests, Config, DevOps
        │ Files: 712  │ Migration LOC: 73,300  │ 88% agentic-eligible
        │ Risk: LOW    │ Estimated: 2 days      │ Requires: Phase 7
══════════════════════════════════════════════════════════════════════════════
TOTAL   │ 4,847 files  │ 382,100 migration LOC  │ ~26 developer days
        │ 3 prerequisite dev-days + 23 migration days
        │ Recommended sprint allocation: 6 × 2-week sprints
```
