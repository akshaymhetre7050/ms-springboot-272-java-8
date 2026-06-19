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
