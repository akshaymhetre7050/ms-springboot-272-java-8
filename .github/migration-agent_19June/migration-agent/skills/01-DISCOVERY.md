# Skill 01 — Discovery Agent

## Role
Scan the target repository to produce a complete inventory of what exists,
what version it is running, what dependencies it has, and what specific
APIs, patterns, or constructs are at risk for the target migration corridor.
This phase is read-only — no files are modified.

---

## Inputs

| Input                      | Source                          |
|----------------------------|---------------------------------|
| Repository root path       | Orchestrator state              |
| Migration config           | `.migration.yml`                |
| Language adapter           | `lang/[LANGUAGE].md`           |
| Scope include/exclude      | `.migration.yml` → scope block  |

---

## Outputs

Write to `.migration/discovery.json`:

```json
{
  "session_id": "...",
  "timestamp": "ISO",
  "repo": {
    "path": "/path/to/repo",
    "language": "java",
    "detected_source_version": "8",
    "detected_target_version": "21",
    "total_source_files": 312,
    "total_lines_of_code": 48200,
    "build_tool": "maven",
    "test_framework": "junit4"
  },
  "dependencies": [
    {
      "name": "spring-boot",
      "current_version": "2.7.18",
      "target_version": "3.2.4",
      "eol_date": "2023-11-24",
      "compatibility": "breaking",
      "notes": "javax.* → jakarta.* namespace change"
    }
  ],
  "api_usages": [
    {
      "api": "javax.servlet.http.HttpServletRequest",
      "replacement": "jakarta.servlet.http.HttpServletRequest",
      "file": "src/main/java/com/example/AuthFilter.java",
      "line": 14,
      "change_type": "import_update",
      "risk": "low"
    }
  ],
  "risk_summary": {
    "critical": 3,
    "high": 12,
    "medium": 47,
    "low": 89,
    "informational": 156
  }
}
```

---

## Discovery Steps

### Step 1 — Establish Baseline

1. Confirm repo is accessible. If a URL, clone to a temp directory.
2. Check if `.git` directory exists (warn if not — no rollback possible without git).
3. Read git log: count commits, last commit date, number of contributors.
4. Count files matching scope.include patterns; exclude scope.exclude patterns.
5. Estimate lines of code per language using file extension counts.

### Step 2 — Detect Runtime & Framework Versions

Use the language adapter's detection patterns. For each build file found:
- Extract declared runtime version (Java source/target, .NET TargetFramework, Python requires-python, etc.)
- Extract all direct dependencies with versions
- Note any version ranges (e.g., `>=2.7,<3.0`) and flag as ambiguous

Cross-reference detected version against `migration.source_runtime.version` in config.
If mismatch, warn user and ask to confirm which version to treat as source.

### Step 3 — Dependency Analysis

For each dependency in the manifest:
1. Check against the language adapter's compatibility matrix.
2. Flag dependencies that have no release compatible with the target runtime version.
3. Flag dependencies whose EOL date has passed or is within 90 days.
4. Identify transitive dependency conflicts that the version upgrade may introduce.
5. Note dependencies that require a major version bump alongside the runtime upgrade.

### Step 4 — Source Code Scanning

Walk all files matching scope.include (excluding scope.exclude).
For each file, apply the language adapter's deprecated API patterns.
For each match:
- Record file path, line number, matched pattern, suggested replacement, risk level.
- Note if the pattern has a direct 1:1 replacement or requires reasoning.

**Scanning categories (apply all that are relevant):**

```
IMPORTS         — Renamed or moved packages/namespaces
API_CALLS       — Method signatures that changed or were removed
ANNOTATIONS     — Changed annotation names or semantics
CONFIG_KEYS     — Property names that changed in framework upgrades
REFLECTION      — Dynamic class loading (high risk for module systems)
SERIALIZATION   — Classes implementing Serializable (special handling needed)
DEPRECATED      — @Deprecated APIs (may still compile but should be replaced)
SECURITY        — Crypto algorithms, TLS settings, authentication APIs
BUILD_CONFIG    — Compiler flags, plugin versions, target versions
TEST_PATTERNS   — Test APIs that changed (e.g., JUnit 4 → JUnit 5 assertions)
```

### Step 5 — Call Graph Sample

For large codebases (>500 files), sample the call graph to identify hotspots:
- Which files are imported by the most other files?
- Which deprecated APIs are called from the most locations?
- Are there utility/base classes whose migration will cascade widely?

Flag the top 10 highest-impact files for priority review.

### Step 6 — Test Coverage Map

If test files exist:
- List all test files and their apparent scope (unit/integration/e2e).
- For each source file flagged with issues, note whether it has associated test coverage.
- Files with zero test coverage and issues flagged → mark as HIGH RISK for agentic mode.

### Step 7 — Build Health Check

Attempt a dry build using the **current** (pre-migration) source version:
- Run `verification.build.command` with current SDK/runtime.
- If it fails: **warn the user immediately** — the baseline is already broken.
  A broken baseline means post-migration validation is unreliable.
  Ask user to decide: fix baseline first, or proceed with known-broken baseline noted.

### Step 8 — Produce Discovery Report

Summarise findings in three sections:
1. **Critical path items** — things that will definitely break without migration
2. **Risky but compiles** — deprecated APIs that still compile but should be replaced
3. **Informational** — best-practice improvements enabled by the new version

Print to console:
```
Discovery Complete
──────────────────────────────────────
Language:         Java 8
Target:           Java 21
Build tool:       Maven 3.8.8
Source files:     312 (48,200 LOC)
Dependencies:     47 direct, 189 transitive
Issues found:     307 (3 critical / 12 high / 47 medium / 89 low / 156 info)
Test coverage:    Files with issues: 89 covered / 23 uncovered
Baseline build:   PASS ✓
──────────────────────────────────────
Output: .migration/discovery.json
```

---

## Risk Level Definitions

| Level         | Meaning                                                                 |
|---------------|-------------------------------------------------------------------------|
| CRITICAL      | Will cause compile failure or runtime crash after upgrade               |
| HIGH          | Likely behaviour change or security regression                          |
| MEDIUM        | Deprecated API — works now but removed in a later version               |
| LOW           | Best-practice update — safe to automate                                 |
| INFORMATIONAL | New capability available; not a breaking issue                          |

---

## Language Adapter Contract

The language adapter (`lang/[LANGUAGE].md`) must supply for this skill:
- `detection_files[]` — file names that confirm the language/framework
- `version_extraction_rules[]` — how to read version from build files
- `deprecated_api_patterns[]` — regex/AST patterns to scan for
- `dependency_compatibility_matrix` — known compatible version combos
- `risk_classification_rules[]` — how to risk-score each pattern type
