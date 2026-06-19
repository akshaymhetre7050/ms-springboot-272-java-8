# Skill 03 — Routing Agent

## Role
Evaluate every change identified in the impact assessment and assign it to one of three
queues: AGENTIC (auto-apply), ASSISTED (human review), or MANUAL (hands-off).
Apply all routing rules from `.migration.yml` and produce work queues that the
Transformer and Reviewer agents consume.

---

## Inputs

| Input                       | Source                          |
|-----------------------------|---------------------------------|
| Impact assessment           | `.migration/impact.json`        |
| Discovery data              | `.migration/discovery.json`     |
| Migration config            | `.migration.yml`                |

---

## Outputs

Write to `.migration/work-queues.json`:

```json
{
  "session_id": "...",
  "queues": {
    "agentic": [
      {
        "file": "src/main/java/com/example/AuthFilter.java",
        "changes": [
          {
            "type": "import_update",
            "from": "javax.servlet.http.HttpServletRequest",
            "to": "jakarta.servlet.http.HttpServletRequest",
            "line": 14,
            "confidence": 0.99
          }
        ],
        "batch_group": "javax-jakarta-imports",
        "wave": 2
      }
    ],
    "assisted": [
      {
        "file": "src/main/java/com/example/config/SecurityConfig.java",
        "changes": [...],
        "reason": "Matches safety.require_human_approval_for pattern **/*Security*.java",
        "wave": 3
      }
    ],
    "manual": [
      {
        "file": "src/main/java/com/example/LegacyXmlConfig.java",
        "reason": "Requires architectural_restructure — XML bean config has no direct annotation equivalent without understanding application intent",
        "suggested_approach": "Convert to @Configuration + @Bean methods; consult AppConfig.java for patterns",
        "wave": 5
      }
    ]
  },
  "batch_groups": {
    "javax-jakarta-imports": {
      "count": 47,
      "description": "All javax.* → jakarta.* import updates",
      "auto_approvable": true
    }
  },
  "summary": {
    "agentic_files": 156,
    "agentic_changes": 312,
    "assisted_files": 141,
    "assisted_changes": 287,
    "manual_files": 15,
    "manual_changes": "N/A"
  }
}
```

---

## Routing Decision Logic

Apply rules in this exact order. First matching rule wins.

### Rule 1 — Safety Hard Blocks (always MANUAL)
```
IF file path matches ANY entry in safety.blocked_paths  → MANUAL
IF file path matches ANY entry in safety.require_human_approval_for.files_matching → MANUAL
IF change.type is ANY entry in routing.agentic.blocked_change_types → MANUAL
IF change involves a dependency version AND safety.require_human_approval_for.dependency_changes = true → ASSISTED
```

### Rule 2 — Complexity Tier (P4 always MANUAL)
```
IF impact_tier == P4  → MANUAL
```

### Rule 3 — Agentic Eligibility
```
IF routing.agentic.enabled = false  → skip to Rule 4

IF ALL of the following are true:
  - confidence_score >= routing.agentic.confidence_threshold
  - change.type IS in routing.agentic.allowed_change_types
  - (routing.agentic.require_test_coverage = false OR file has test coverage)
  - (test coverage >= routing.agentic.test_coverage_minimum OR require_test_coverage = false)
  - impact_tier IN [P0, P1]
THEN → AGENTIC
```

### Rule 4 — Assisted (default for everything that didn't match above)
```
IF routing.assisted.enabled = true → ASSISTED
ELSE → MANUAL (last resort)
```

### Rule 5 — Default Mode Override
```
IF routing.default_mode = "agentic" AND file did not fail any safety rule
  AND routing.agentic.enabled = true
  → Promote P2 files with confidence >= threshold + 0.05 to AGENTIC
    (stricter threshold for below-P2 files auto-promoted by default mode)
```

---

## Batch Grouping

After routing, group AGENTIC changes into batches for efficient processing.
Batch criteria: same change_type AND same from→to pattern.

Good batch examples:
- All `javax.persistence.*` → `jakarta.persistence.*` imports (47 files)
- All `@Test(expected=...)` → `assertThrows(...)` conversions (23 files)
- All `new Date()` → `LocalDateTime.now()` replacements (18 files)

A batch is marked `auto_approvable: true` if:
- All changes in the batch are the same type and pattern
- Confidence score for every change >= `routing.agentic.confidence_threshold + 0.03`
- Batch has <= `routing.assisted.max_review_batch_size` items

Present batch groups to user at the Phase 3 pause point so they can:
- Accept the batch wholesale
- Sample-review 3–5 items before accepting the rest
- Reject the batch and move to file-by-file review

---

## Routing Summary (present at Phase 3 pause point)

```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Work Queue Summary — Confirm before transformation
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

AGENTIC (auto-apply):          156 files / 312 changes
  In 8 batch groups:
  ├─ javax→jakarta imports      47 files  [auto_approvable ✓]
  ├─ JUnit 4→5 assertions       23 files  [auto_approvable ✓]
  ├─ Date→LocalDateTime          18 files  [auto_approvable ✓]
  └─ (5 more groups...)

ASSISTED (your review):        141 files / 287 changes
  Wave 3 (P2):   94 files
  Wave 4 (P3):   47 files

MANUAL (design required):       15 files
  ├─ LegacyXmlConfig.java        (architectural restructure)
  ├─ SecurityConfig.java         (safety rule: *Security*)
  └─ (13 more files)

Estimated total time with your review:  ~16 hours
Estimated agentic time (background):     ~2 hours

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Type PROCEED to begin transformation, or ask questions.
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```
