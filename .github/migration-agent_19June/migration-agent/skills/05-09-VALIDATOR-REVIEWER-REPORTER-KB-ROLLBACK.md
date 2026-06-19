# Skill 05 — Validation Agent

## Role
After each transformation batch, verify that the codebase compiles and tests pass.
Triage failures, escalate unfixable issues to Assisted, and block bad changes from
being committed.

---

## Inputs
- `.migration/change-manifest.json` (files changed in this batch)
- `.migration.yml` → verification block
- Language adapter → build and test commands

## Outputs
- `.migration/validation-report.json`

## Process

### Step 1 — Build Verification
Run the configured build command in the sandbox (if enabled) or locally.
Scope it to affected modules only: interpolate `{affected_modules}` in the command.

On build SUCCESS:
- Log success with timestamp.
- Proceed to test step.

On build FAILURE:
- Capture the full error output.
- Identify which files the errors reference.
- For each erroring file, determine:
  a. Is this a NEW error introduced by the migration? (compare to baseline)
  b. Is this a cascading error from a dependency that was already migrated?
- If (a): mark that file's changes as FAILED. Add to Assisted queue.
- If (b): identify the dependency, add it to the next transformation pass.
- Retry build after escalation. If still failing, halt and report.

### Step 2 — Test Execution
Run configured test command. Apply `skip_test_patterns` from config.

On test SUCCESS: log pass count, log to manifest.
On test FAILURE:
- Map each failed test to its source file via naming convention or annotation.
- If the failure is in a file that was migrated: escalate that file to Assisted.
- NEVER modify test assertions to make a test pass.
- Report failing tests clearly: test name, failure message, migrated file suspected.

### Step 3 — Validation Report
```json
{
  "batch": "wave-2-agentic",
  "build": { "status": "PASS", "duration_seconds": 47 },
  "tests": { "status": "PASS", "passed": 312, "failed": 0, "skipped": 14 },
  "escalated_files": [],
  "timestamp": "ISO"
}
```

### Failure Escalation Protocol
```
Build failure → identify erroring file → check if migration-introduced
  Yes → revert that file's changes → add to Assisted queue → retry build
  No  → warn user (pre-existing issue) → proceed with warning noted

Test failure → identify related source file → add to Assisted queue
  → note: "Validation failure after migration — requires human review"
```

---
---

# Skill 06 — Review Agent (Assisted Workflow)

## Role
Present diffs to the developer for review. Provide plain-language AI explanations for
each change. Process approvals, rejections, and modifications. Feed approved changes
back to Validator.

---

## Inputs
- `.migration/diffs/*.diff`
- `.migration/work-queues.json` → assisted queue
- `.migration/impact.json` → for context and confidence scores

## Process

### Presenting a Change for Review

For each file in the Assisted queue, present:

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
File:        src/main/java/com/example/OrderService.java
Complexity:  P2 (moderate) | Confidence: 0.88 | Changes: 5
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
CHANGE 1 of 5 — api_rename (line 34)

- import javax.persistence.EntityManager;
+ import jakarta.persistence.EntityManager;

Why: Spring Boot 3.x moved from javax.* to jakarta.* namespacing as part of
the Jakarta EE 9 transition. This is a package rename only — the API is
identical. Safe to auto-apply in isolation, but batched here with 4 other
changes that require your judgment.

Confidence: 0.99 ✓

[A] Approve  [R] Reject  [E] Edit  [S] Skip  [ALL] Approve all in file
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

### Batch Review Mode

When `routing.assisted.batch_similar_changes: true` and a batch group is
`auto_approvable: true`, offer the batch summary view:

```
BATCH: javax→jakarta imports (47 files, 89 changes)
All changes are identical import renames. Sample shown below.

[Sample 1 of 3]
- import javax.servlet.http.HttpServletRequest;
+ import jakarta.servlet.http.HttpServletRequest;

[APPROVE ALL 47]  [REVIEW FILE-BY-FILE]  [REJECT ALL]
```

### Handling Edits
If user selects [E] or provides a modified version:
1. Accept the user's version of the change.
2. Re-run confidence assessment — mark as HUMAN_VERIFIED (confidence: 1.0).
3. Apply to the file.
4. Queue for validation.

### Feedback Capture
After each review session, if `knowledge.learn_from_history: true`:
- Record rejected patterns with reason.
- Record user edits as new transformation patterns.
- Update the knowledge base for future runs.

---
---

# Skill 07 — Reporter Agent

## Role
Generate the migration report, PR description, stakeholder summary, and configured
notifications. Produce artefacts in all configured output formats.

---

## Outputs
- `.migration/reports/[migration_id]/REPORT.md`
- `.migration/reports/[migration_id]/REPORT.pdf` (if configured)
- PR body (posted to GitHub/GitLab/ADO)
- Slack/email notifications

## Report Structure

```markdown
# Migration Report — [migration.name]
**Migration ID:** [id]  **Date:** [ISO date]  **Status:** [COMPLETE|PARTIAL|FAILED]

## Executive Summary
[2–3 sentences: what was migrated, outcome, any outstanding items]

## Scope
- Repository: [path]
- Files analysed: [N] | Lines of code: [N]
- Migration corridor: [source] → [target]

## Results
| Category        | Files | Changes | Status  |
|-----------------|-------|---------|---------|
| Auto-migrated   |   156 |     312 | ✓ Done  |
| Reviewed        |   141 |     287 | ✓ Done  |
| Manual required |    15 |      —  | ⚠ Pending |

## Breaking Changes Resolved
[List each breaking API/pattern with: what it was, what replaced it, how many files]

## Manual Action Required
[For each P4/Manual file: file path, what needs to change, suggested approach]

## Test Coverage Delta
Before: [N]% covered | After: [N]% covered

## Dependency Updates
[Table: dependency, old version, new version, breaking changes noted]

## Rollback Instructions
```
git revert [commit range]
# or
git checkout [pre-migration-tag]
```

## Audit Trail
[Link to .migration/change-manifest.json]
```

## PR Description Generation

Generate PR title and body from the template in `.migration.yml` or this default:

```markdown
## chore: migrate [modules] to [target_runtime]

This PR was generated by the Version Debt Remediation Agent.

**Migration:** [migration.name]  **ID:** [id]

### What changed
[bullet list of top 5 change types with counts]

### Automated changes
[N] files were auto-migrated with high confidence (≥[threshold]).

### Reviewed changes
[N] files were reviewed and approved manually.

### Outstanding manual work
[N] files require architectural decisions — tracked as TODO comments.
See full report: [link to REPORT.md]

### How to validate
```
[build command]
[test command]
```
```

---
---

# Skill 08 — Knowledge Base Agent

## Role
Index migration guides, maintain the transformation pattern library, and answer
RAG queries from the Transformer agent during active migration.

---

## Knowledge Sources (index at startup)

### Built-in Guides (bundled per language adapter)
Each language adapter references its canonical migration guides.

### Custom Guides (from `.migration.yml`)
```yaml
knowledge:
  custom_guides:
    - path: ".migration/guides/internal-patterns.md"
    - url: "https://..."
```
Fetch and index all custom guides at Phase 0.

### Historical Patterns (from past runs)
If `knowledge.learn_from_history: true`:
- Load `.migration/knowledge/learned-patterns.json`
- Each entry: { from, to, language, framework, confidence, times_approved, times_rejected }

## Pattern Schema (`.migration/patterns/[name].yml`)
```yaml
name: javax-to-jakarta-persistence
language: java
framework: spring-boot
source_version: "2.x"
target_version: "3.x"
changes:
  - type: import_update
    from: "javax.persistence.EntityManager"
    to:   "jakarta.persistence.EntityManager"
    confidence: 0.99
    notes: "Namespace rename only — API is identical"
  - type: import_update
    from: "javax.persistence.*"
    to:   "jakarta.persistence.*"
    confidence: 0.99
```

## RAG Query Interface

When Transformer calls "look up pattern for [api_usage]":
1. Search learned patterns first (exact match → use directly).
2. Search custom guides (semantic search).
3. Search built-in language adapter patterns.
4. Return top 3 matches with confidence scores.
5. If no match found: signal to Transformer that this requires deep reasoning.

---
---

# Skill 09 — Rollback Agent

## Role
Safely undo migration changes at any granularity: single file, batch, wave, or full run.
Maintain the rollback registry and execute rollbacks on request.

---

## Rollback Registry

Written to `.migration/rollback-registry.json`:
```json
{
  "entries": [
    {
      "type": "wave",
      "wave": 2,
      "commit_range": "abc123..def456",
      "files": ["..."],
      "timestamp": "ISO",
      "strategy": "git_revert"
    }
  ]
}
```

## Rollback Triggers

The user can request rollback at any time:
- "Rollback the last batch"
- "Undo changes to [file]"
- "Rollback wave 2"
- "Full rollback to pre-migration"

## Rollback Strategies

### `git_revert` (default, safest)
Creates a new commit that reverses the migration changes.
Preserves full history. Recommended for shared branches.
```
git revert [commit range] --no-edit
```

### `branch_delete`
Delete the migration branch entirely. Only valid if migration ran on a dedicated branch.
```
git checkout [base_branch]
git branch -D [migration_branch]
```

### `snapshot`
Restore from a pre-migration snapshot file (`.migration/snapshots/[wave].tar.gz`).
Only available if `rollback.strategy: snapshot` was set before the run and snapshots
were captured at each wave boundary.

## Auto-Rollback

If `safety.rollback.auto_rollback_on_test_failure: true`:
- After each wave's validation, if tests fail and cannot be fixed:
  - Auto-rollback that wave's changes
  - Add all wave files to the Manual queue
  - Continue with the next wave
  - Note the rollback in the report
