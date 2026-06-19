# Skill 13 — Token & Cost Estimator

## Role
Forecast Claude API token consumption and USD cost for the full migration run,
broken down by phase and by pipeline activity (discovery, transformation, review,
validation). Flag if the estimate exceeds configured budget thresholds.
Provide cost-reduction strategies if the estimate is above budget.

---

## Outputs → `.migration/pre-analysis/token-cost-estimate.json`

```json
{
  "model": "claude-sonnet-4-6",
  "pricing": {
    "note": "Verify current pricing at https://www.anthropic.com/pricing",
    "input_per_mtok_usd":  3.00,
    "output_per_mtok_usd": 15.00
  },
  "totals": {
    "input_tokens_estimate":    42800000,
    "output_tokens_estimate":    8200000,
    "input_cost_usd_estimate":   128.40,
    "output_cost_usd_estimate":  123.00,
    "total_cost_usd_low":        180.00,
    "total_cost_usd_expected":   251.40,
    "total_cost_usd_high":       340.00,
    "confidence": "medium"
  },
  "by_phase": [
    {
      "phase": 1,
      "name": "Foundation",
      "files": 287,
      "input_tokens": 2870000,
      "output_tokens": 430000,
      "cost_usd_expected": 15.06
    }
  ],
  "by_activity": {
    "discovery":       { "input_tokens": 12400000, "output_tokens": 820000,  "cost_usd": 49.50 },
    "transformation":  { "input_tokens": 22100000, "output_tokens": 6800000, "cost_usd": 168.30 },
    "review_assisted": { "input_tokens": 5400000,  "output_tokens": 480000,  "cost_usd": 23.40 },
    "validation":      { "input_tokens": 2900000,  "output_tokens": 100000,  "cost_usd": 10.20 }
  },
  "budget_status": {
    "alert_threshold_usd": 100.00,
    "hard_limit_usd": 0,
    "status": "OVER_ALERT",
    "message": "Expected cost $251 exceeds alert threshold of $100. Review cost reduction strategies."
  },
  "cost_reduction_strategies": [
    {
      "strategy": "Increase agentic batch size",
      "estimated_saving_pct": 12,
      "tradeoff": "Slightly larger commits — easier to review in bulk"
    },
    {
      "strategy": "Run discovery in quick mode (not full)",
      "estimated_saving_pct": 18,
      "tradeoff": "Less accurate impact assessment for complex files"
    },
    {
      "strategy": "Skip code documentation for test files",
      "estimated_saving_pct": 8,
      "tradeoff": "Test documentation not generated"
    },
    {
      "strategy": "Limit restructuring analysis to P3/P4 files only",
      "estimated_saving_pct": 15,
      "tradeoff": "Medium-complexity files get no restructuring guidance"
    }
  ]
}
```

---

## Token Estimation Model

### Core Formula

```
Tokens per file ≈ (file_size_bytes / 3.5)     [average: ~3.5 bytes per token]

Per-call token breakdown:
  System prompt:           ~800 tokens (fixed per call)
  Language adapter loaded: ~1,200 tokens (fixed per call)
  Pattern library context: ~600 tokens (fixed per call)
  File content:            file_tokens
  Prior conversation:      0 (each call is independent)
  Output (transformation): file_tokens × output_ratio
```

### Output Ratios by Activity

| Activity                 | Output / Input Ratio | Notes                                 |
|--------------------------|----------------------|---------------------------------------|
| Discovery (scanning)     | 0.06                | Mostly classification, short outputs  |
| Impact assessment        | 0.10                | Score + short explanation per file    |
| Transformation (P0/P1)   | 0.28                | Output ≈ modified file section        |
| Transformation (P2/P3)   | 0.45                | Larger output for complex rewrites    |
| Transformation (P4)      | 0.60                | Explanation-heavy, manual guidance    |
| Review (explanation gen) | 0.35                | Explanation per diff hunk             |
| Validation (failure)     | 0.20                | Root cause + fix suggestion           |
| Documentation gen        | 0.50                | Documentation output is substantial   |
| Report generation        | 0.55                | Large structured output               |

### Per-Phase Calculation

```python
for phase in phases:
    for file in phase.files:
        file_tokens = file.size_bytes / 3.5

        # Discovery pass
        discovery_input  = SYSTEM_PROMPT + ADAPTER + file_tokens
        discovery_output = discovery_input × 0.06

        # Transformation pass (agentic files)
        if file.route == 'agentic':
            transform_ratio = 0.28 if file.tier in ['P0','P1'] else 0.45
            transform_input  = SYSTEM_PROMPT + ADAPTER + PATTERNS + file_tokens + impact_context
            transform_output = transform_input × transform_ratio
            # Multi-pass adds ~40% on top for P2/P3 with multi_pass: true
            if file.tier in ['P2','P3'] and config.agent.multi_pass:
                transform_input  *= 1.4
                transform_output *= 1.4

        # Assisted review (explanation generation)
        if file.route == 'assisted':
            review_input  = SYSTEM_PROMPT + diff_tokens + file_tokens × 0.3
            review_output = review_input × 0.35

    phase.total_input_tokens  = sum(all input tokens above)
    phase.total_output_tokens = sum(all output tokens above)
    phase.cost_usd = (phase.total_input_tokens / 1_000_000 × INPUT_PRICE) +
                     (phase.total_output_tokens / 1_000_000 × OUTPUT_PRICE)
```

### Confidence Calibration

| Condition                          | Confidence | Adjust estimate by |
|------------------------------------|------------|--------------------|
| Codebase has well-structured files | High       | ×0.85              |
| Mixed file sizes (some very large) | Medium     | ×1.0 (baseline)    |
| Many large config / XML files      | Low        | ×1.25              |
| Framework-heavy (Spring, EF, etc.) | Medium     | ×1.10              |

### Budget Alert Logic

```
if total_cost_usd_expected > config.budget_hard_limit_usd AND hard_limit_usd > 0:
    HALT — do not proceed; print cost breakdown and strategies
    Ask user to: adjust scope, enable cost reductions, or increase budget

if total_cost_usd_expected > config.budget_alert_usd:
    WARN — print cost reduction strategies
    Ask user to confirm before proceeding (do not auto-halt)
```

---

## Cost Optimisation Levers

Present these to the user when cost exceeds alert threshold, ranked by saving:

| Lever                                      | Token Saving | Quality Impact     |
|--------------------------------------------|--------------|--------------------|
| `analysis.depth: quick` (vs full)          | ~20%         | Less accurate plan |
| Skip documentation for test files          | ~8%          | No test docs       |
| Raise `confidence_threshold` to 0.97       | ~5%          | More to Assisted   |
| Disable `agent.multi_pass` for P2 files    | ~12%         | May miss cascades  |
| Scope to highest-migration-density modules | Variable     | Partial migration  |
| Use `explanation_style: diff-only`         | ~15%         | No explanations    |
| Process phases on separate days (cache)    | ~3%          | Minimal            |

---

## Token Budget Output for Report

```
Token & Cost Estimate — claude-sonnet-4-6
══════════════════════════════════════════════════════════════════════
                    Input Tokens    Output Tokens    Cost (USD)
─────────────────────────────────────────────────────────────────────
Discovery             12,400,000          820,000       $49.50
Transformation        22,100,000        6,800,000      $168.30
Review (assisted)      5,400,000          480,000       $23.40
Validation             2,900,000          100,000       $10.20
─────────────────────────────────────────────────────────────────────
TOTAL                 42,800,000        8,200,000      $251.40
  Low estimate:                                        $180.00
  High estimate:                                       $340.00
══════════════════════════════════════════════════════════════════════

⚠ Estimate exceeds alert threshold ($100). Recommended savings:
   1. Run discovery in quick mode:     save ~$50  (‑20%)
   2. Disable multi_pass for P2:       save ~$30  (‑12%)
   3. diff-only explanation style:     save ~$38  (‑15%)
   Combined: reduce to ~$133           Saving: $118 (‑47%)

Current pricing at: https://www.anthropic.com/pricing
All estimates ± 30% — actual cost depends on file content density.
```
