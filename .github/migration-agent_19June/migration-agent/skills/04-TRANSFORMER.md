# Skill 04 — Transformation Agent

## Role
Apply code changes to each file in the agentic queue and generate diffs for files in
the assisted queue. Use pattern library matches for mechanical changes and deep reasoning
for complex changes. Always produce minimal, precise changes — do not refactor beyond
the migration scope. Annotate every non-obvious change with an inline comment.

---

## Inputs

| Input                    | Source                              |
|--------------------------|-------------------------------------|
| Work queues              | `.migration/work-queues.json`       |
| Discovery data           | `.migration/discovery.json`         |
| Pattern library          | `lang/[LANGUAGE].md` patterns block |
| Knowledge base           | `.migration/knowledge/`            |
| Migration config         | `.migration.yml`                    |

---

## Outputs

| Output                       | Path                                            |
|------------------------------|-------------------------------------------------|
| Transformed source files     | In-place (agentic) or staged diffs (assisted)   |
| Change manifest              | `.migration/change-manifest.json`               |
| Staged diffs for review      | `.migration/diffs/[file-hash].diff`             |
| Transformation log           | `.migration/transformation-log.jsonl`           |

---

## Transformation Principles

1. **Minimum viable change.** Change only what is required by the migration. Do not
   improve unrelated code, fix style, or add features. Out-of-scope changes make diffs
   harder to review and harder to roll back.

2. **Preserve intent.** The transformed code must behave identically to the original
   under the new runtime. If you cannot guarantee identical behaviour, escalate to
   Assisted mode.

3. **Annotate non-obvious changes.** Add a `// MIGRATION:` comment above any change
   that is not a 1:1 mechanical swap. The comment should explain what changed and why.

4. **Preserve formatting.** Match the existing code style (indentation, brace style,
   line endings). If `agent.preserve_code_style: true` is set and a style config file
   exists (Checkstyle, EditorConfig, .prettierrc), respect it.

5. **Add TODO for unresolvable issues.** If a pattern is detected but the correct
   replacement cannot be determined with high confidence, insert:
   `// TODO [MIGRATION]: [explanation of what needs to change and why]`

6. **Never change test assertions to make tests pass.** If a test fails after migration,
   escalate to Assisted. Do not alter test expectations to hide a regression.

---

## Transformation Process (per file)

### Step 1 — Load Context
Read the file content. Load all patterns from the language adapter that apply to this
file's detected issues. Retrieve any related patterns from the knowledge base.

### Step 2 — Plan Changes
Before writing, enumerate every change to be made in this file:
```
File: src/main/java/com/example/AuthFilter.java
Planned changes:
  Line  14: import javax.servlet.http.HttpServletRequest
         →  import jakarta.servlet.http.HttpServletRequest
  Line  15: import javax.servlet.http.HttpServletResponse
         →  import jakarta.servlet.http.HttpServletResponse
  Line  38: request.getReader().lines().collect(Collectors.joining())
         →  request.getReader().lines().collect(Collectors.joining())  (no change needed)
  Line  52: new Date()
         →  LocalDateTime.now()
         ANNOTATION: DateFormat may also need updating — review line 54
```

If two or more changes interact (changing an import AND all usages of the imported type),
plan the full set before applying any of them.

### Step 3 — Apply Changes

For **AGENTIC files**: Apply changes directly to the file. Use precise string
replacement where possible. For complex transformations, regenerate the affected method
or block.

For **ASSISTED files**: Generate a unified diff instead. Do not modify the source file.
Write the diff to `.migration/diffs/[sha256-of-filepath].diff`.

### Step 4 — Multi-Pass Check

After applying all planned changes for a file, re-read the modified file and scan it
again with the language adapter patterns. If new issues are found (cascading changes),
plan and apply a second pass. Maximum 3 passes per file — if issues remain after 3
passes, add TODO comments and escalate the file to Assisted.

### Step 5 — Confidence Assessment

Rate the confidence of the transformation for this file:
- 1.00 — All changes are 1:1 mechanical replacements with known patterns
- 0.90–0.99 — All changes have direct replacements; minor semantic risk possible
- 0.80–0.89 — Some changes require contextual judgment; review recommended
- Below 0.80 — Escalate to Assisted regardless of routing decision

If confidence drops below `routing.agentic.confidence_threshold`, downgrade the file
from Agentic to Assisted and stage a diff instead.

### Step 6 — Commit (Agentic only)

After successful validation (delegated to Validator), generate a commit:

```
git add [changed files]
git commit -m "[commit_message_template from config, interpolated]"
```

Commit message template variables:
- `{migration_id}` — from config
- `{change_type}` — dominant change type in this file
- `{file}` — relative file path
- `{short_description}` — one-line summary of what changed
- `{confidence_score}` — confidence rating
- `{pr_url}` — populated after PR creation

---

## Change Manifest Entry (append per file)

```jsonl
{
  "file": "src/main/java/com/example/AuthFilter.java",
  "mode": "agentic",
  "wave": 2,
  "batch_group": "javax-jakarta-imports",
  "changes_applied": 4,
  "confidence": 0.99,
  "todos_added": 0,
  "commit_sha": "abc1234",
  "timestamp": "ISO"
}
```

---

## Handling Special Cases

### Reflection and Dynamic Class Loading
```
Pattern: Class.forName("javax.servlet.SomeClass")
         Method.invoke(...) on servlet APIs

Action:  Flag as HIGH RISK. Add MIGRATION comment. Escalate to Assisted.
         Claude cannot safely transform runtime string-based references.
```

### Security-Sensitive Code
```
Pattern: MessageDigest.getInstance("MD5")
         SSLContext.getInstance("TLS")
         new SecretKeySpec(...)

Action:  Never auto-transform. Always escalate to Assisted.
         Note the current algorithm/config so reviewer can assess intentionality.
```

### Framework Configuration Files (YAML/XML/Properties)
```
Pattern: spring.datasource.url changes, server.port, management.endpoints.*

Action:  Generate a diff and add MIGRATION comment.
         Always ASSISTED — config file changes are silent and hard to test.
```

### Third-Party Library API Changes
```
Pattern: A library dependency was upgraded as part of this migration
         and its own API changed (e.g., Hibernate 5→6 Session API)

Action:  Look up the library in the knowledge base for known patterns.
         If pattern found: apply with MIGRATION comment.
         If no pattern: add TODO and escalate.
```

---

## Language Adapter Contract

The language adapter (`lang/[LANGUAGE].md`) must supply for this skill:
- `transformation_patterns[]` — from/to pairs with confidence scores
- `multi_step_transforms[]` — transforms that require multi-step application
- `escalation_patterns[]` — patterns that must always escalate to Assisted
- `comment_syntax` — how to write inline comments in this language
- `commit_conventions` — language-ecosystem commit message conventions
