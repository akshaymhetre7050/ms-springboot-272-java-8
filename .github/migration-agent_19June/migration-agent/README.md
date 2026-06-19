# Version Debt Remediation Agent

Claude-powered, language-agnostic solution for migrating legacy runtimes and frameworks.
Runs on your developer machine via Claude Code. Supports both fully automated (agentic)
and human-reviewed (assisted) migration workflows, with a mandatory pre-migration
analysis phase for large codebases (1M+ LOC supported).

**Supported languages:** Java · .NET · Python · PHP · Perl · JavaScript / TypeScript  
**Supported frameworks:** Spring Boot · Hibernate · JUnit · Entity Framework Core ·
Django · Flask · Laravel · React · Angular · Vue · Next.js and more.

---

## File Map

```
migration-agent/
│
├── README.md                          ← You are here
├── ORCHESTRATOR.md                    ← Master entry point — give this to Claude
├── .migration.yml                     ← Config template — copy to your repo root
├── HOW-TO-GUIDE.md                    ← Full setup and usage guide
│
├── skills/                            ← Pipeline phase skills (loaded by Orchestrator)
│   │
│   ├── PRE-MIGRATION ANALYSIS (run before any code changes)
│   ├── 00-PRE-MIGRATION-ANALYZER.md   Orchestrates all 8 analysis modules below
│   ├── 10-LOC-ANALYZER.md             Lines of code inventory: what needs migrating
│   ├── 11-ARCHITECTURE-ANALYZER.md    Structural + GoF pattern + anti-pattern detection
│   ├── 12-PHASE-PLANNER.md            Dependency-ordered bundle/phase plan for large repos
│   ├── 13-TOKEN-COST-ESTIMATOR.md     Token budget + USD cost forecast per phase
│   ├── 14-TEST-COVERAGE-ANALYZER.md   Coverage map, critical gaps, pre-migration test plan
│   ├── 15-CODE-DOCUMENTER.md          Module/class/integration documentation generator
│   ├── 16-RESTRUCTURING-ADVISOR.md    Pattern-based refactor recommendations (P0→P3)
│   ├── 17-MIGRATOR-REPORT-GENERATOR.md Consolidated MIGRATOR-AGENT-REPORT.md
│   │
│   ├── MIGRATION PIPELINE (transformation phases)
│   ├── 01-DISCOVERY.md                Phase 1: scan repo, detect versions, map APIs
│   ├── 02-IMPACT-ASSESSMENT.md        Phase 2: complexity scores, blast radius, effort
│   ├── 03-ROUTER.md                   Phase 3: agentic vs assisted vs manual routing
│   ├── 04-TRANSFORMER.md              Phase 4: code rewriting engine
│   ├── 05-VALIDATOR.md                Phase 5: build + test verification
│   ├── 06-REVIEWER.md                 Phase 6: human review workflow (diffs + approvals)
│   ├── 07-REPORTER.md                 Phase 7: report, PR description, notifications
│   ├── 08-KNOWLEDGE-BASE.md           RAG layer: pattern library + guide indexing
│   └── 09-ROLLBACK.md                 Safety net: rollback by file/batch/wave/full run
│
├── lang/                              ← Language adapters (one per language)
│   ├── JAVA.md                        Java 8/11/17/21 + Spring Boot + Hibernate + JUnit
│   ├── DOTNET.md                      .NET Framework 4.x → .NET 8, EF Core, System.Web
│   ├── PYTHON.md                      Python 2→3, Django, Flask
│   ├── PHP.md                         PHP 5/7/8, Laravel, Composer
│   ├── PERL.md                        Perl 5.x, CPAN
│   └── FRONTEND.md                    React, Angular, Vue, Next.js, Node.js, Webpack→Vite
│
├── patterns/                          ← Custom transformation patterns (org-specific)
│   └── example-pattern.yml            Schema reference + examples for all languages
│
└── templates/                         ← Output templates
    └── pr-body.md                     Pull request description template
```

---

## Quick Start

```bash
# 1. Install Claude Code
npm install -g @anthropic/claude-code

# 2. Copy skills to Claude's skills directory
cp -r migration-agent/ ~/.claude/skills/migration-agent/

# 3. Copy and configure the migration config
cp ~/.claude/skills/migration-agent/.migration.yml /your/repo/.migration.yml
# Edit: set source_runtime, target_runtime, scope, build commands

# 4. Run pre-migration analysis first (no code changes — full visibility report)
cd /your/repo
claude "Load ~/.claude/skills/migration-agent/ORCHESTRATOR.md and analyse this repo"

# 5. Review MIGRATOR-AGENT-REPORT.md, then run the full migration
claude "Load ~/.claude/skills/migration-agent/ORCHESTRATOR.md and migrate this repo"
```

---

## Pre-Migration Analysis — What You Get

For repos > 50,000 LOC, the system automatically runs 8 analysis modules BEFORE
touching any code, producing a **Migrator Agent Report** covering:

| # | Module                    | Answers                                                  |
|---|---------------------------|----------------------------------------------------------|
| 1 | LOC Analyzer              | Exactly which lines need migrating; dead code detection  |
| 2 | Architecture Analyzer     | What patterns exist; anti-patterns; coupling metrics     |
| 3 | Phase Planner             | How to split 1M LOC into safe, ordered migration bundles |
| 4 | Token Cost Estimator      | How much this will cost in USD; cost reduction options   |
| 5 | Test Coverage Analyzer    | Which critical files have zero coverage; test plan       |
| 6 | Code Documenter           | Module/class docs as baseline before transformation      |
| 7 | Restructuring Advisor     | What to fix before/during/after migration                |
| 8 | Migrator Report Generator | All of the above in one decision-enabling document       |

---

## Pipeline Flow

```
Git repo hook / CLI trigger
        │
        ▼
[ORCHESTRATOR] — reads .migration.yml, detects language, loads lang adapter
        │
        ├─ Phase 1:  DISCOVERY           → .migration/discovery.json
        │
        ├─ Phase −1: PRE-MIGRATION ANALYSIS (if LOC > 50k or enabled)
        │   ├─ 10: LOC Analyzer
        │   ├─ 11: Architecture Analyzer
        │   ├─ 12: Phase Planner
        │   ├─ 13: Token Cost Estimator
        │   ├─ 14: Test Coverage Analyzer
        │   ├─ 15: Code Documenter
        │   ├─ 16: Restructuring Advisor
        │   └─ 17: Migrator Report Generator  → MIGRATOR-AGENT-REPORT.md
        │
        │   ⛔ GATE: User reviews report and confirms CONTINUE
        │
        ├─ Phase 2:  IMPACT ASSESSMENT    → .migration/impact.json
        ├─ Phase 3:  ROUTER               → .migration/work-queues.json
        │            ┌──────────┬──────────────┐
        │         AGENTIC    ASSISTED       MANUAL
        ├─ Phase 4:  TRANSFORMER    auto-apply  stage diffs   TODO comments
        ├─ Phase 5:  VALIDATOR      build+test  build+test    —
        ├─ Phase 6:  REVIEWER       —           diff UI       —
        └─ Phase 7:  REPORTER       PR + report + notifications
```

---

## Confidence Threshold Guide

| Setting | When to use                                         |
|---------|-----------------------------------------------------|
| 0.95    | First run — maximum caution                         |
| 0.92    | Default — recommended after reviewing first batch   |
| 0.90    | Large codebase with good (>80%) test coverage       |
| 0.85    | High trust, well-understood codebase                |
| < 0.85  | Not recommended for production code                 |
