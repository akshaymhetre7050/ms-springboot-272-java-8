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

## Outputs
| Output                            | Path                                        |
|-----------------------------------|---------------------------------------------|
| Approved diffs applied to source  | In-place (after approval)                   |
| Rejected diffs logged             | `.migration/review-log.jsonl`               |
| Updated change manifest entries   | `.migration/change-manifest.json`           |
| Learned patterns (if enabled)     | `.migration/knowledge/learned-patterns.json`|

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
