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

---

## Report Structure

Generate the following document at `.migration/reports/[migration_id]/REPORT.md`.
Use 4-backtick fences inside this template where inner code blocks are needed.

The report contains these sections (in order):

**Header block:**
  - Title: `# Migration Report — [migration.name]`
  - Migration ID, date, status (COMPLETE | PARTIAL | FAILED)

**Executive Summary:**
  - 2–3 sentences: what was migrated, the outcome, any outstanding items

**Scope table:**
  - Repository path, files analysed, LOC, migration corridor (source → target)

**Results table:**

| Category        | Files | Changes | Status    |
|-----------------|-------|---------|-----------|
| Auto-migrated   |   [N] |     [N] | ✓ Done    |
| Reviewed        |   [N] |     [N] | ✓ Done    |
| Manual required |   [N] |      —  | ⚠ Pending |

**Breaking Changes Resolved:**
  - List each breaking API/pattern: what it was, what replaced it, file count

**Manual Action Required:**
  - For each P4/Manual file: path, what needs to change, suggested approach

**Test Coverage Delta:**
  - Before: [N]% covered | After: [N]% covered

**Dependency Updates:**
  - Table: dependency name, old version, new version, breaking changes noted

**Rollback Instructions:**
```bash
git revert [commit range]
# or: git checkout [pre-migration-tag]
```

**Audit Trail:**
  - Link to `.migration/change-manifest.json`

---

## PR Description Generation

Generate PR title and body from the template at `output.pull_request.body_template`
in config, or use this default structure:

**Title:** `chore({module}): migrate to {target_version} [{change_count} changes]`

**Body sections:**

1. Header: migration name, ID, date, generated-by line
2. Summary: 2-sentence description of what changed
3. What changed table: top 5 change types with counts
4. Automated changes: count + confidence threshold used
5. Reviewed changes: count + note that human approved each
6. Outstanding manual work: count + link to REPORT.md
7. How to validate: build command + test command in a code block
8. Rollback: one-line git revert command

---

## Notification Templates

**on_scan_complete:**
`Migration scan complete for {id}. {issue_count} issues found across {file_count} files.`

**on_agentic_batch_applied:**
`{file_count} files auto-migrated in {module} (wave {wave}). Confidence: {avg_confidence}. PR: {pr_url}`

**on_review_required:**
`{file_count} files queued for your review in migration {id}. Open: {pr_url}`

**on_failure:**
`Migration {id} FAILED at {phase}. Error: {error_summary}. Details: {log_url}`

**on_complete:**
`Migration {id} COMPLETE. Auto: {agentic_count} | Reviewed: {assisted_count} | Manual pending: {manual_count}. Report: {report_url}`
