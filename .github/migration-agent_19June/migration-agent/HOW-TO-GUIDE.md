# Version Debt Remediation Agent — How-To Guide

## What This System Does

This system uses Claude on your developer machine to analyse a legacy codebase,
plan a runtime/framework version migration, automatically apply high-confidence changes,
and guide you through complex changes that require human judgment.

It is language-agnostic (Java, .NET, Python, PHP, Perl, JavaScript/TypeScript, and more)
and fully configurable via a single `.migration.yml` file.

---

## System Requirements

| Requirement         | Details                                              |
|---------------------|------------------------------------------------------|
| Claude              | Claude Code (CLI) on your dev machine                |
| Git                 | Git 2.30+ (for branch/rollback operations)           |
| Docker (optional)   | For sandboxed build verification (strongly recommended) |
| Language SDK        | Both source AND target SDK installed locally          |
| Disk space          | ~2× the repo size (for snapshots and reports)        |

### Install Claude Code
```bash
npm install -g @anthropic/claude-code
claude --version   # verify installation
```

---

## Quick Start (5 minutes)

### Step 1 — Place the skill files
Copy the `migration-agent/` directory into your home directory or a shared tools path:
```bash
cp -r migration-agent/ ~/.claude/skills/migration-agent/
```

Or reference it from the repo root (Claude Code will find it):
```bash
cp -r migration-agent/ /path/to/your/repo/.claude/skills/migration-agent/
```

### Step 2 — Create your `.migration.yml`
Copy the starter template and edit for your project:
```bash
cp migration-agent/.migration.yml /path/to/your/repo/.migration.yml
```

Minimum required fields:
```yaml
migration:
  name: "My Java 8 to Java 21 migration"
  source_runtime:
    language: java
    version: "8"
  target_runtime:
    language: java
    version: "21"
```

### Step 3 — Run the migration agent
```bash
cd /path/to/your/repo
claude "Run migration on this repo using ORCHESTRATOR.md at ~/.claude/skills/migration-agent/ORCHESTRATOR.md"
```

Or with explicit paths:
```bash
claude "Load ~/.claude/skills/migration-agent/ORCHESTRATOR.md and migrate the repo at /path/to/repo using the .migration.yml at repo root"
```

Claude will guide you through each phase interactively.

---

## Detailed Setup Guide

### Setting Up the Skills Directory

The migration agent is a collection of Markdown skill files. Claude reads them as
instructions. Organise them as follows:

```
~/.claude/skills/migration-agent/
├── ORCHESTRATOR.md                 ← Master entry point
├── .migration.yml                  ← Default config template
├── HOW-TO-GUIDE.md                 ← This file
├── skills/
│   ├── 01-DISCOVERY.md
│   ├── 02-IMPACT-ASSESSMENT.md
│   ├── 03-ROUTER.md
│   ├── 04-TRANSFORMER.md
│   └── 05-09-VALIDATOR-REVIEWER-REPORTER-KB-ROLLBACK.md
├── lang/
│   ├── JAVA.md
│   ├── DOTNET-PYTHON-PHP-PERL-FRONTEND.md
├── patterns/                       ← Your custom patterns go here
└── templates/                      ← Custom PR/report templates
```

### Configuring `.migration.yml` (Full Walkthrough)

#### Section 1: Migration target
```yaml
migration:
  name: "Descriptive name shown in reports and PRs"
  id: "unique-id-for-job-tracking"       # e.g. java8-java21-phase1
  source_runtime:
    language: java                        # java | dotnet | python | php | perl | node
    version: "8"
  target_runtime:
    language: java
    version: "21"
  frameworks:                             # Optional; add only frameworks you're migrating
    - from: "spring-boot:2.7"
      to:   "spring-boot:3.2"
```

#### Section 2: Scope — what to include and exclude
```yaml
scope:
  include:
    - "src/**/*.java"                     # Glob patterns; all paths relative to repo root
    - "pom.xml"
  exclude:
    - "**/generated/**"                   # Never touch generated code
    - "**/vendor/**"
    - "legacy-module/**"                  # Modules explicitly out of scope
  max_file_size_kb: 500                   # Skip unusually large files (likely generated)
```

#### Section 3: Routing thresholds
```yaml
routing:
  default_mode: assisted                  # Start conservative; move to agentic as trust builds
  agentic:
    enabled: true
    confidence_threshold: 0.92           # Raise this if you want fewer auto-applied changes
    require_test_coverage: true          # Strongly recommended — do not auto-migrate uncovered code
    test_coverage_minimum: 0.70
    allowed_change_types:
      - api_rename
      - import_update
      - annotation_change
      - deprecated_replacement
```

**Tuning the confidence threshold:**
- First run: use `0.95` (only the most certain changes auto-apply)
- After reviewing a few batches and building trust: lower to `0.92`
- For large codebases with good test coverage: `0.90` is reasonable
- Never go below `0.85` for production code

#### Section 4: Verification
```yaml
verification:
  build:
    command: "mvn clean compile -q"       # Replace with your actual build command
    timeout_seconds: 300
  test:
    command: "mvn test"
    run_on: agentic_only                  # Run tests after auto-applied changes
    on_failure: escalate_to_assisted      # Don't block — escalate and continue
  sandbox:
    enabled: true                         # STRONGLY recommended
    type: docker
    image: "eclipse-temurin:21-jdk"      # Use the TARGET runtime image
```

#### Section 5: Safety controls — always configure these
```yaml
safety:
  dry_run: false                          # Set to true for a no-write analysis run
  blocked_paths:
    - "src/main/resources/application*.yml"
    - "src/main/resources/application*.properties"
    - "**/SecurityConfig.java"
    - "Dockerfile*"
    - ".github/**"
  require_human_approval_for:
    - files_matching: "**/*Security*.java"
    - files_matching: "**/*Auth*.java"
    - dependency_changes: true
  rollback:
    enabled: true
    strategy: git_revert                  # Always use git_revert for safety
```

---

## Running Your First Migration

### Step 1: Analysis-only run (recommended first step)

Run with `dry_run: true` to see what the agent would do without changing anything:
```yaml
safety:
  dry_run: true
```

Then:
```bash
claude "Load ORCHESTRATOR.md and analyse the repo at /path/to/repo"
```

Review the discovery report and impact assessment before committing to any changes.

### Step 2: Review the work queue

After Phase 3 (Routing), Claude will present a summary:
```
AGENTIC:  156 files (312 changes across 8 batch groups)
ASSISTED: 141 files (287 changes)
MANUAL:    15 files (architectural work required)
```

You can ask questions at this point:
- "Show me examples from the javax→jakarta import batch"
- "Why is OrderService.java in the assisted queue?"
- "What does the architectural change in LegacyXmlConfig.java require?"

Type `PROCEED` when satisfied.

### Step 3: Review assisted changes

Claude will present each assisted change with a diff and explanation. Your options:
- `A` — Approve this change
- `R` — Reject this change (it stays as-is)
- `E` — Edit this change (type your version)
- `ALL` — Approve all remaining changes in this file
- Batch `APPROVE ALL 47` — Accept an entire batch group

### Step 4: Handle manual items

After the automated and assisted phases complete, Claude will list the Manual items
with specific guidance for each. These are changes that require design decisions —
schedule time with your team to address them.

---

## Advanced Usage

### Multi-language repositories
If your repo has both Java backend and TypeScript frontend:
```yaml
migration:
  name: "Full stack upgrade"
  source_runtime:
    language: java
    version: "8"
  target_runtime:
    language: java
    version: "21"

# Add a second migration block (run sequentially):
additional_migrations:
  - name: "Frontend Node upgrade"
    source_runtime:
      language: node
      version: "16"
    target_runtime:
      language: node
      version: "20"
    scope:
      include:
        - "frontend/**/*.ts"
        - "frontend/**/*.tsx"
        - "frontend/package.json"
```

### Phased migrations (large codebases)
For repos over 1,000 files, run in waves:
```yaml
scope:
  modules:
    include:
      - "core-api"             # Phase 1: migrate the core first
```

After Phase 1 is validated, update scope to add the next module and re-run.

### Adding custom transformation patterns
Create a pattern file in `.migration/patterns/`:
```yaml
# .migration/patterns/internal-javax-replacements.yml
name: internal-legacy-http-client
language: java
changes:
  - type: api_rename
    from: "com.internal.LegacyHttpClient"
    to:   "com.internal.NewHttpClient"
    confidence: 0.97
    notes: "Internal client replaced as part of Java 21 upgrade"
```

Reference it in config:
```yaml
knowledge:
  custom_patterns:
    - path: ".migration/patterns/"
```

### Running on a remote repository
```bash
# The agent will clone the repo to a temp directory
claude "Load ORCHESTRATOR.md and migrate the repo at https://github.com/org/repo.git
        using .migration.yml at /path/to/.migration.yml"
```

Ensure your git credentials are configured (SSH key or token).

### CI/CD integration (scan-only mode)
Use the EOL scan in CI to alert on approaching version debt:
```yaml
schedule:
  eol_scan:
    enabled: true
    notify_days_before_eol: [90, 30, 14]
```

In your CI pipeline:
```bash
claude "Load ORCHESTRATOR.md, run EOL scan only on this repo, report findings"
```

---

## Interpreting the Output

### Discovery Report (`.migration/discovery.json`)
Look at the `risk_summary` first. If `critical > 10`, the migration has significant
compile-blocking issues. If `test_coverage.uncovered > 20%`, consider writing tests
before migrating (uncovered code is the highest-risk for silent regressions).

### Impact Report (`.migration/impact.json`)
The `critical_path` list tells you the 5–10 files to migrate first. Migrating these
unblocks the most downstream changes. If the critical path contains architectural
P4 items, plan those manually before running the automated migration.

### Change Manifest (`.migration/change-manifest.json`)
After the run, this is your audit trail. Every change is recorded with confidence
score, timestamp, and commit SHA. Use this for code review and compliance documentation.

### Migration Report (`.migration/reports/[id]/REPORT.md`)
This is the stakeholder-facing document. Share it with your team/management after
the run. The "Manual Action Required" section tells you what still needs to be done.

---

## Troubleshooting

### "Baseline build fails before migration"
The repo has pre-existing compile errors. Options:
1. Fix them first (recommended — you want a clean baseline).
2. Proceed anyway — set `verification.build.on_failure: warn` temporarily.
   Be aware that post-migration build failures may be pre-existing, not migration-caused.

### "Confidence scores are too low — everything goes to Assisted"
This usually means:
- The codebase uses internal or third-party APIs not in the pattern library.
- Add custom patterns for your internal frameworks (see Advanced Usage above).
- Lower `confidence_threshold` gradually (try 0.90) after reviewing sample outputs.

### "The agent keeps generating incorrect transformations"
1. Check the language adapter is loaded correctly (verify the `language` field in config).
2. Add a custom pattern file with the correct transformation.
3. Use `safety.blocked_paths` to exclude files the agent is struggling with.
4. Set `routing.default_mode: assisted` to put all changes into review mode.

### "Migration branch diverged from main"
If main received new commits during a long migration run:
```bash
git checkout migration/java-21-[module]
git rebase main
```
Then ask Claude to re-run validation only: "Run validation phase for the current migration state".

### "I need to pause and resume the migration"
The state file at `.migration/state.json` tracks phase completion.
To resume: simply re-run the same Claude command. The agent reads state and skips
completed phases automatically.

### "Roll back a specific wave"
```
Tell Claude: "Roll back wave 2 of migration [migration_id]"
```
Claude reads the rollback registry and generates the appropriate `git revert` command.
Always review the revert commit before pushing.

---

## Security Considerations

1. **Never commit `.migration.yml` with secrets.** Use `${ENV_VAR}` references for
   all webhook URLs, tokens, and API keys.

2. **Review all security-related file changes manually.** The safety config excludes
   `*Security*.java` and `*Auth*.java` by default. Do not remove these exclusions
   without a good reason.

3. **Verify crypto algorithm changes.** Framework upgrades sometimes change default
   TLS versions, cipher suites, or hash algorithms. Always review `verification.sandbox`
   output for security-related warnings.

4. **Run in a sandboxed build environment.** The Docker sandbox prevents malicious
   dependencies (introduced in transitive dep updates) from affecting your local machine.

5. **Review dependency version bumps.** All dependency changes go to Assisted mode
   by default (`require_human_approval_for.dependency_changes: true`). Keep this enabled.

---

## Extending the System

### Adding a new language adapter
Create `lang/[LANGUAGE].md` following this structure:
```markdown
# Language Adapter — [Language Name]

## Detection
## Version Extraction Rules
## Supported Migration Corridors
## Breaking Changes
## Build Commands
## Comment Syntax
## Known Pitfalls
```

Reference it in `ORCHESTRATOR.md` → Language Auto-Detection Logic section.

### Adding a new migration corridor (within an existing language)
Add entries to the relevant language adapter's:
- "Supported Migration Corridors" table
- "Breaking Changes" section
- Build command examples if different

### Customising the review workflow
Edit `skills/06-REVIEWER.md` to change:
- The diff presentation format
- The explanation style (verbose / concise / diff-only)
- Batch grouping criteria
- The feedback capture format

---

## Appendix: Config Reference

| Field                                    | Type    | Default      | Description                                |
|------------------------------------------|---------|--------------|--------------------------------------------|
| migration.name                           | string  | required     | Human-readable migration name              |
| migration.source_runtime.language        | string  | required     | java/dotnet/python/php/perl/node           |
| migration.source_runtime.version         | string  | required     | Source version (e.g. "8", "4.7.2")        |
| migration.target_runtime.version         | string  | required     | Target version (e.g. "21", "8.0")         |
| scope.include                            | list    | ["**/*"]     | Glob patterns for files to include         |
| scope.exclude                            | list    | []           | Glob patterns for files to exclude         |
| analysis.depth                           | enum    | full         | quick / full / deep                        |
| routing.default_mode                     | enum    | assisted     | assisted / agentic                         |
| routing.agentic.confidence_threshold     | float   | 0.92         | Min confidence to auto-apply               |
| routing.agentic.require_test_coverage    | bool    | true         | Only auto-apply if test-covered            |
| safety.dry_run                           | bool    | false        | Analyse only; no file writes               |
| safety.rollback.enabled                  | bool    | true         | Enable rollback registry                   |
| verification.sandbox.enabled             | bool    | true         | Use Docker sandbox for builds              |
| agent.multi_pass                         | bool    | true         | Run second pass for cascading changes      |
| agent.add_todo_for_manual                | bool    | true         | Add TODO comments for unresolvable items   |
