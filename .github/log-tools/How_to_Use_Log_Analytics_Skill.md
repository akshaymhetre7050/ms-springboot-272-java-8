# How to Use the Log Analytics Skill

## Purpose
This guide explains how to activate and use the Log Analytics Skill for intelligent, agent-driven log analysis and incident response.

## Prerequisites

- Access to your observability tools (for example ELK or OpenSearch, Grafana, Prometheus, Loki, Datadog, Dynatrace, or Splunk)
- Centralized log ingestion with normalized fields
- Service metadata (service name, environment, ownership)
- Access to incident history and runbooks
- Permission model and guardrails for automation

## Step-by-Step Usage

1. Place or import the skill definition file into your agent skills directory.
2. Connect the agent to your telemetry and incident sources.
3. Map required inputs:
   - Logs
   - Metrics and traces
   - Historical incidents
   - Runbooks
4. Configure policy thresholds:
   - Anomaly confidence threshold
   - RCA confidence threshold
   - Auto-runbook execution approval rules
5. Start with read-only mode to validate outputs.
6. Enable triage recommendations.
7. Optionally enable approved auto-remediation workflows.

## Typical Workflow

1. Monitoring tool sends an alert.
2. Agent invokes the skill.
3. Skill pulls and correlates cross-system logs and telemetry.
4. Skill detects anomalies and clusters related errors.
5. Skill generates a probable root cause with confidence score.
6. Skill routes incident to probable owner team.
7. Skill recommends remediation or executes approved runbook.
8. Skill posts summary to collaboration channels and updates ticketing tools.

## Prompt Examples

- "Use Log Analytics Skill to summarize critical incidents from the last 4 hours."
- "Run anomaly detection on checkout and payment services in production."
- "Cluster top errors and assign probable owner teams."
- "Correlate application and infrastructure logs for this latency alert."
- "Find similar incidents in the last 90 days and suggest likely fixes."

## Output You Should Expect

- Human-readable incident summaries
- Prioritized anomaly and severity classification
- Root cause hypotheses with confidence levels
- Team ownership recommendations
- Runbook suggestions or execution status
- Knowledge base updates for recurring patterns

## Recommended Rollout Plan

1. Week 1: Summarization and anomaly detection only.
2. Week 2: Add clustering, triage, and RCA suggestions.
3. Week 3: Integrate historical similarity and KB generation.
4. Week 4: Enable limited automated runbook execution for low-risk cases.

## Best Practices

- Keep log schemas consistent across services.
- Use correlation IDs across distributed systems.
- Maintain clean ownership metadata for routing.
- Review false positives weekly and retrain thresholds.
- Add post-incident feedback back into the skill knowledge loop.

## Guardrails

- Require human approval for production-impacting actions.
- Log every automated decision for audits.
- Use least-privilege credentials for agent actions.
- Define explicit deny rules for risky remediation commands.

## Troubleshooting

- If summaries are noisy: improve parsing and filter low-value logs.
- If RCA is weak: increase signal by adding traces and dependency maps.
- If routing is incorrect: update service ownership metadata.
- If anomaly alerts are too many: tune baseline windows and thresholds.

## File References

- Skill Definition: Log_Analytics_Skill.md
- This Guide: How_to_Use_Log_Analytics_Skill.md
