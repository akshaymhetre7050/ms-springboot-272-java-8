# Skill 17 — Migrator Agent Report Generator

## Role
Consolidate all pre-migration analysis outputs into a single, comprehensive
**Migrator Agent Report** — a decision-enabling document for engineering leadership,
the migration team, and stakeholders. The report is structured to answer the question:
"What are we migrating, what will it cost, how should we do it, and what risks exist?"

---

## Output → `.migration/pre-analysis/MIGRATOR-AGENT-REPORT.md`

---

## Report Template

```markdown
# Migrator Agent Report
## {migration.name}

**Migration ID:**    {migration.id}
**Generated:**       {timestamp}
**Repository:**      {repo_path}
**Migration corridor:** {source_runtime} {source_version} → {target_runtime} {target_version}
**Frameworks:**      {framework_list}
**Analysis by:**     Version Debt Remediation Agent (Claude {model})

---

## Executive Summary

{2–4 sentences covering: what was analysed, migration scope, overall complexity
assessment, biggest risks, and the recommended go/no-go stance.}

**Overall readiness score: [RED | AMBER | GREEN]**

| Dimension            | Status   | Key Finding                                  |
|----------------------|----------|----------------------------------------------|
| Codebase health      | AMBER    | 2 P0 blockers; 23 critical uncovered files   |
| Migration complexity | MEDIUM   | 45.1% of LOC affected; majority agentic-eligible |
| Cost feasibility     | AMBER    | $251 estimated; within 3× of $100 alert threshold |
| Test safety net      | RED      | 61% coverage; critical files uncovered       |
| Architecture readiness | AMBER  | Must resolve circular dep + God Class first  |

**Recommendation:** AMBER — Proceed after completing 4 prerequisite actions.
Estimated prerequisite effort: 6 developer days.

---

## 1. Codebase Profile

### 1.1 Repository Overview
| Metric                  | Value           |
|-------------------------|-----------------|
| Total files in scope    | 4,847           |
| Total LOC               | 1,024,300       |
| Source LOC              | 847,200         |
| Test LOC                | 142,600         |
| Config LOC              | 18,300          |
| Generated LOC           | 16,200          |
| Modules                 | 12              |
| External integrations   | 4               |
| Language                | Java 8          |
| Build tool              | Maven 3.8.8     |
| Primary framework       | Spring Boot 2.7 |

### 1.2 Migration LOC Breakdown
| Category                    | LOC      | % of Source |
|-----------------------------|----------|-------------|
| **Requires migration**      | **382,100** | **45.1%** |
| Safe (no change needed)     | 465,100  | 54.9%       |
| Dead code suspects          | 38,400   | 4.5%        |

**Migration LOC by Change Type:**
| Change Type              | LOC    | Agentic-eligible |
|--------------------------|--------|-----------------|
| Import updates           | 42,100 | 99%             |
| API renames              | 38,700 | 97%             |
| Deprecated replacements  | 61,400 | 84%             |
| Annotation changes       | 14,200 | 91%             |
| Config key changes       | 8,900  | 72%             |
| Test framework updates   | 48,300 | 91%             |
| Architectural changes    | 22,800 | 0% (manual)     |
| Build config             | 6,700  | 95%             |

### 1.3 Module Migration Density
{insert LOC heatmap from LOC Analyzer}

---

## 2. Architecture & Design Pattern Analysis

### 2.1 Structural Architecture
**Detected:** Layered Monolith (confidence: 91%)

{paragraph describing the architecture, its strengths, and how it affects migration}

### 2.2 Design Patterns Detected
{list from Architecture Analyzer — Creational / Structural / Behavioral}

### 2.3 Anti-Patterns Identified
| Anti-Pattern          | Count | Severity  | Impact on Migration                   |
|-----------------------|-------|-----------|---------------------------------------|
| God Class             | 1     | HIGH      | OrderService — split before Phase 4   |
| Circular Dependency   | 1     | CRITICAL  | Blocks module compilation on Java 9+  |
| Anemic Domain Model   | 43    | MEDIUM    | Enrichment opportunity post-migration |
| Long Method           | 23    | MEDIUM    | Extract before transformation         |
| @Autowired injection  | 67    | LOW       | Automatable during migration          |

### 2.4 Coupling Metrics
| Metric                        | Value  | Assessment         |
|-------------------------------|--------|--------------------|
| Avg afferent coupling (Ca)    | 4.2    | Acceptable         |
| Avg efferent coupling (Ce)    | 7.8    | Slightly high      |
| Instability index             | 0.65   | More unstable than ideal |
| Top coupled class             | AppConfig (Ce=34) | Refactor candidate |

---

## 3. Migration Phase Plan

**Total phases:** 8  **Total duration:** ~26 developer days  **Sprints recommended:** 6

### 3.1 Prerequisite Actions (before Phase 1 — 3 dev days)
| Action                                      | Effort  | Risk if skipped           |
|---------------------------------------------|---------|---------------------------|
| Break UserService ↔ AuthService cycle       | 1 day   | COMPILE FAILURE Phase 1   |
| Split OrderService (2,847 LOC)              | 2 days  | Blast radius in Phase 3   |

### 3.2 Phase Summary
{insert full phase plan table from Phase Planner}

### 3.3 Phase Dependency Map
```
[PREREQ] ──→ [Phase 1: Foundation] ──→ [Phase 2: Data Layer] ──→ [Phase 3: Domain]
                                                                         │
                                                                         ▼
                                              [Phase 4: App Layer] → [Phase 5: API]
                                                         │
                                                         ▼
                                              [Phase 6: Integrations]
                                                         │
                                              [Phase 7: Security] ← MANUAL ONLY
                                                         │
                                              [Phase 8: Tests + Config]
```

### 3.4 Go/No-Go Criteria for Each Phase
{insert per-phase criteria from Phase Planner}

---

## 4. Token & Cost Estimate

{insert full token/cost table from Token Cost Estimator}

**Budget status:** OVER ALERT THRESHOLD ($251 vs $100 alert)

**Top 3 cost reduction strategies:**
1. `analysis.depth: quick` — save ~20% (~$50)
2. Disable `multi_pass` for P2 — save ~12% (~$30)
3. `explanation_style: diff-only` — save ~15% (~$38)
Combined: reduce to ~$133

---

## 5. Test Coverage Analysis

### 5.1 Coverage Summary
| Metric                      | Value    | Assessment          |
|-----------------------------|----------|---------------------|
| Files with coverage         | 412 / 539 | 76.4%              |
| Estimated line coverage     | 61.2%    | BELOW RECOMMENDED   |
| Critical uncovered files    | 23       | HIGH RISK           |
| Test-to-source LOC ratio    | 0.17     | Under-tested        |

### 5.2 Coverage by Module
{insert module coverage table from Test Coverage Analyzer}

### 5.3 Critical Files — Must Cover Before Migration
{top 10 from critical_uncovered_files, ranked by risk_score}

### 5.4 Pre-Migration Test Plan
| Priority | Files | Estimated effort | Phase dependency   |
|----------|-------|------------------|--------------------|
| Critical | 23    | 8 days           | Before Phase 2, 3  |
| High     | 41    | 6 days           | Before Phase 4, 5  |
| Medium   | 48    | 4 days           | Before Phase 6     |

**Minimum viable coverage plan (critical only): 8 developer days**

### 5.5 Test Framework Migration
{JUnit 4→5 summary: 387 files, 91% agentic-eligible, ~2 days Phase 8}

---

## 6. Code Documentation Summary

{insert module summary table from Code Documenter}

**Key integration points:**
{Stripe, PayPal, RabbitMQ summary with migration impact}

**Inferred architectural decisions:**
{ADR list from Code Documenter}

Full documentation: `.migration/pre-analysis/code-documentation.md`

---

## 7. Restructuring Recommendations

{insert full restructuring table from Restructuring Advisor}

**Critical path restructuring (must complete before migration):**
1. RST-001: Break circular dependency — 1 day
2. RST-002: Split OrderService — 2 days
3. RST-004: Redesign Spring Security config — 3 days

**Automatable during migration:**
4. RST-003: @Autowired → constructor injection (67 files, agentic, confidence 0.94)
5. RST-005: Date/Calendar → java.time.* (38 files, agentic)
6. RST-006: Raw types → generics (23 files, agentic)

**Post-migration modernisation (separate roadmap):**
{P3 recommendations: Records, pattern matching, feature-first packaging}

---

## 8. Risk Register

| Risk                              | Likelihood | Impact   | Mitigation                              |
|-----------------------------------|------------|----------|-----------------------------------------|
| PayPal SDK has no Java 21 release | HIGH       | CRITICAL | Replace with direct REST API v2 calls   |
| Security redesign takes longer    | MEDIUM     | HIGH     | Allocate Phase 7 as its own sprint      |
| Circular dep breaks Phase 1 build | HIGH       | CRITICAL | Complete RST-001 before Phase 1         |
| God Class split causes regressions| MEDIUM     | HIGH     | Write OrderService tests before split   |
| Coverage too low for safe migration| HIGH      | HIGH     | Complete critical test plan (8 dev days)|
| Hibernate Criteria API removal    | HIGH       | MEDIUM   | 24 P3 files — all go to Assisted review |
| Baseline already broken           | LOW        | HIGH     | Verify baseline build before starting   |

---

## 9. Recommended Next Steps

### Immediate (this week)
- [ ] Verify baseline build passes on current Java 8
- [ ] Write tests for 23 critical uncovered files (8 dev days)
- [ ] Break UserService ↔ AuthService circular dependency (RST-001)
- [ ] Investigate PayPal SDK Java 21 compatibility; plan replacement if needed

### Before Phase 1 Kickoff
- [ ] Split OrderService God Class (RST-002) — 2 dev days
- [ ] Redesign Spring Security config (RST-004) — 3 dev days
- [ ] Confirm Docker sandbox image (`eclipse-temurin:21-jdk`) available in CI
- [ ] Set `SLACK_MIGRATION_WEBHOOK` and `SLACK_ALERTS_WEBHOOK` environment variables
- [ ] Review and confirm phase plan, cost estimate, and scope with team

### Phase 1 Kickoff Checklist
- [ ] Prerequisite actions complete and verified
- [ ] `.migration.yml` `dry_run: false` confirmed
- [ ] Git branch naming convention agreed (`migration/java-21/{module}`)
- [ ] Reviewers assigned for assisted-mode changes
- [ ] Team briefed on approve/reject/edit review workflow

---

## Appendix

### A. File Inventory by Complexity Tier
{P0/P1/P2/P3/P4 file lists with file paths}

### B. Dead Code Suspects
{List from LOC Analyzer — for human review and potential deletion}

### C. Full Dependency Map
{Module-level DAG from Architecture Analyzer}

### D. Config Field Reference
{Key .migration.yml fields relevant to this run}
```

---

## Report Generation Process

1. Verify all 7 input JSON files exist in `.migration/pre-analysis/`.
2. Read each file and extract the relevant sections.
3. Compute the readiness score:
   - GREEN: no P0 blockers; coverage > 75%; cost < alert threshold
   - AMBER: P0 blockers exist OR coverage 50–75% OR cost over alert threshold
   - RED:   multiple P0 blockers AND coverage < 50% AND baseline build failing
4. Write the full report using the template above, interpolating all data.
5. Print a one-page console summary (the gate review output from Skill 00).
6. If `report.formats` includes `pdf`: invoke pdf generation skill.
