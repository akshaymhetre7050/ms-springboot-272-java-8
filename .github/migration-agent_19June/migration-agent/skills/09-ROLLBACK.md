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
