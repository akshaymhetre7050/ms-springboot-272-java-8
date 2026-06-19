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
