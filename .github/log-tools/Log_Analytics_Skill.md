# Log Analytics Skill

## Skill ID
`log-analytics`

## Version
2.0 — Last Updated: 2026-06-22

---

## Purpose
Enables an Agentic AI system to continuously analyze logs, correlate events across distributed systems, detect anomalies, infer probable root causes, triage incidents, and generate a comprehensive HTML operational intelligence report.

Designed for modern observability ecosystems where logs, metrics, traces, incidents, and historical resolutions are available together.

---

## Invocation Syntax

```
/log-analytics [--service <name>] [--timerange <hours>] [--env <environment>] [--mode <mode>]
```

**Arguments (all optional — defaults shown):**

| Argument | Description | Default |
|---|---|---|
| `--service` | Target service(s) to analyze, comma-separated | `all` |
| `--timerange` | Hours of log history to analyze | `6` |
| `--env` | Environment scope | `production` |
| `--mode` | Analysis mode: `summarize`, `detect`, `cluster`, `rca`, `triage`, `full` | `full` |

**Examples:**
```
/log-analytics
/log-analytics --service checkout,payment --timerange 4 --env production
/log-analytics --service auth-service --mode rca --timerange 24
/log-analytics --mode detect --env staging --timerange 2
```

---

## Claude Instructions (Follow These Steps When Skill Is Invoked)

### Step 0 — Parse Invocation
Extract `--service`, `--timerange`, `--env`, and `--mode` from the user prompt. Apply defaults for any missing arguments.

Announce:
> "Log Analytics Skill v2.0 activated. Analyzing **[service/all services]** in **[env]** for the last **[timerange] hours** — mode: **[mode]**."

---

### Step 1 — Ingest & Normalize
Describe (or simulate if no live source is connected):
- Services being analyzed and estimated log volume
- Log schema fields available: `timestamp`, `level`, `service`, `traceId`, `message`, `errorCode`, `latency_ms`, `userId`, `host`
- Enrichment sources: service ownership map, deployment history, incident history

---

### Step 2 — Run Analysis Phases

Run only the phases relevant to `--mode`. For `full`, run all phases.

#### Phase A — Intelligent Log Summarization
- Summarize key events, errors, and trends in natural language
- Highlight services with elevated error rates or latency

#### Phase B — Anomaly Detection
- Identify error rate spikes, latency outliers, rare exceptions, and behavioral deviations
- Assign severity: `CRITICAL`, `HIGH`, `MEDIUM`, `LOW`
- Report confidence score (0–100%)

#### Phase C — Error Pattern Clustering
- Group similar error messages using pattern matching
- Rank clusters by frequency and potential impact
- Map clusters to probable services and components

#### Phase D — Cross-System Log Correlation
- Link correlated events across services using `traceId` and temporal proximity
- Build an event timeline with causal chain

#### Phase E — Root Cause Analysis
- Identify the most probable root cause(s) with confidence score
- List supporting evidence (log lines, correlated metrics, historical matches)
- Reference similar past incidents if found

#### Phase F — Incident Triage
- Assign each incident: severity (P1–P4), probable owner team, business impact
- Recommend runbook or remediation action
- Flag incidents needing human escalation

#### Phase G — Predictive & Compliance Signals
- Flag any degradation trends that may lead to future failures
- Highlight security-relevant events: auth failures, privilege escalations, policy violations

#### Phase H — Knowledge Base Update
- Identify recurring patterns worth documenting
- Draft KB entries for any new patterns resolved this session

---

### Step 3 — Generate HTML Report

After completing all analysis phases, generate a self-contained HTML report file.

**Report file path:**
```
<scratchpad>/log_analytics_report_<YYYYMMDD_HHMMSS>.html
```

**The HTML report must include all of the following sections:**

1. **Header Bar** — Skill name, version, environment, time range, report generation timestamp
2. **Executive Summary Cards** — 4 metric cards: Total Log Events Analyzed, Critical Anomalies, Estimated MTTD improvement, Estimated MTTR reduction
3. **Capabilities Status Dashboard** — All 12 capabilities listed with status badge (Active / Triggered / Monitoring)
4. **Agentic Flow Visualization** — Step-by-step visual timeline of what the agent did during this run
5. **Anomaly Detection Results** — Sortable table: Service | Anomaly Type | Severity | Confidence | First Seen | Status
6. **Error Pattern Clusters** — Ranked cards showing cluster name, error count, affected services, sample message
7. **Root Cause Analysis Report** — RCA findings with confidence bar, evidence list, historical match
8. **Incident Triage Report** — Table: Incident | Severity | Owner Team | Business Impact | Recommended Action | Status
9. **Cross-System Correlation Map** — Text-based or SVG event timeline showing correlated events
10. **Predictive & Compliance Signals** — List of forward-looking warnings and security events
11. **Success Metrics Dashboard** — MTTD, MTTR, Alert Precision, Auto-triage rate, Repeat incident reduction — shown as progress bars
12. **Recommended Stack Integration** — Cards for each recommended tool in the observability stack
13. **Footer** — Report ID, generated by, version

**HTML Design Requirements:**
- Self-contained (no external CDN or network calls — all CSS and JS inline)
- Responsive layout using CSS Grid and Flexbox
- Color scheme: dark navy sidebar + white content cards
- Severity colors: CRITICAL = `#ef4444`, HIGH = `#f97316`, MEDIUM = `#eab308`, LOW = `#22c55e`
- Confidence bars using CSS width percentage
- Monospace font for log samples: `font-family: 'Courier New', monospace`
- Include a print-friendly CSS block
- Include a collapsible section toggle using inline JavaScript

Use the **Write tool** to save the HTML file to the scratchpad path, then use the **Artifact tool** to render and display it to the user.

---

### Step 4 — Text Summary
After the report, output:

```
## Analysis Complete

**Top Findings:**
1. [Most critical finding]
2. [Second finding]
3. [Third finding]

**Immediate Actions Required:**
- [Action 1]
- [Action 2]

**Report saved to:** <scratchpad path>
```

---

## Capability Reference

| # | Use Case | What the Agent Does | Business Benefit |
|---|---|---|---|
| 1 | Intelligent Log Summarization | Continuously analyzes millions of log entries and generates human-readable summaries of key incidents, errors, and trends | Faster understanding of system health |
| 2 | Automated Log Anomaly Detection | Detects unusual patterns, spikes, rare exceptions, or behavioral deviations using ML models | Early issue detection before users are impacted |
| 3 | Error Pattern Clustering | Groups similar errors across services and environments instead of showing thousands of individual log lines | Reduces alert noise and speeds troubleshooting |
| 4 | Root Cause Identification | Correlates logs across applications, infrastructure, databases, and APIs to identify probable failure sources | Reduces MTTR significantly |
| 5 | Incident Triage Assistant | Classifies log events by severity, business impact, and probable ownership team | Faster incident routing and response |
| 6 | Automated Runbook Execution | Detects known log signatures and triggers predefined remediation workflows automatically | Reduced manual operations effort |
| 7 | Cross-System Log Correlation | Connects related events across microservices, Kubernetes, cloud infrastructure, databases, and third-party systems | End-to-end visibility |
| 8 | Duplicate Incident Detection | Compares current log patterns with historical incidents using vector similarity search | Avoids repeated RCA effort |
| 9 | Predictive Failure Detection | Learns degradation patterns from historical logs and predicts outages before they occur | Proactive operations |
| 10 | Natural Language Log Querying | Allows users to ask questions in plain English and automatically generates log queries and analysis | Democratizes log analysis |
| 11 | Knowledge Base Generation | Converts recurring log patterns and resolutions into searchable operational knowledge | Captures organizational learning |
| 12 | Compliance and Security Monitoring | Detects suspicious access patterns, authentication failures, privilege escalations, and policy violations from logs | Improved security posture |

---

## Example Agentic Flow

**Trigger:** Checkout service latency alert

1. Agent receives alert from monitoring platform
2. Agent queries logs from Checkout, Payment, and Database services
3. Agent identifies increased database connection timeout errors
4. Agent correlates with infrastructure logs showing connection pool saturation
5. Agent searches historical incidents and finds a similar outage from 3 months ago
6. Agent generates probable RCA with confidence score
7. Agent recommends remediation steps or triggers an approved runbook
8. Agent posts summarized findings to Teams, Slack, or Jira

---

## Expected Outcomes

- 30–60% reduction in MTTR
- Faster incident triage and ownership assignment
- Reduced alert fatigue through intelligent clustering
- Improved proactive detection via predictive signals
- Lower operational overhead via automated runbooks
- Better RCA accuracy through cross-system correlation

---

## Recommended Observability Stack

| Tool | Role |
|---|---|
| OpenTelemetry | Unified traces, metrics, and log collection |
| ELK / OpenSearch | Log storage, indexing, and search |
| Grafana | Dashboards and alerting |
| Prometheus | Metrics collection and alerting rules |
| Loki | Log aggregation for Kubernetes |
| Datadog / Dynatrace / Splunk | Enterprise APM and log analytics |

---

## Inputs Required

- Real-time application, infrastructure, and security logs
- Metrics and distributed traces for correlation
- Incident tickets and postmortems
- Runbooks and remediation workflows
- Service ownership metadata (team → service mapping)
- Historical incident and resolution data

---

## Governance and Safety Controls

- Human-in-the-loop approval required for all production-impacting remediations
- Policy-based guardrails define which runbooks can auto-execute
- Full audit trail: every query, decision, and action is logged
- Confidence threshold gate: automated actions only trigger above configured threshold
- Role-based access control for log data queries and remediation actions
- Explicit deny list for high-risk commands (e.g., database drops, service restarts in production)

---

## Success Metrics

| Metric | Target |
|---|---|
| Mean Time to Detect (MTTD) | < 2 minutes |
| Mean Time to Resolution (MTTR) | 30–60% reduction vs. baseline |
| Alert precision (true positive rate) | > 90% |
| Incidents auto-triaged correctly | > 80% |
| Runbook automation success rate | > 95% |
| Repeat incident reduction rate | > 40% |

---

## Rollout Plan

| Week | Focus |
|---|---|
| Week 1 | Log summarization and anomaly detection (read-only mode) |
| Week 2 | Error clustering, triage recommendations, and RCA suggestions |
| Week 3 | Historical similarity search and knowledge base generation |
| Week 4 | Limited automated runbook execution for pre-approved, low-risk cases |

---

## Troubleshooting

| Symptom | Resolution |
|---|---|
| Summaries are too noisy | Improve log parsing; filter out low-value health-check logs |
| RCA confidence is low | Add distributed traces and service dependency maps |
| Routing is incorrect | Update service-to-team ownership metadata |
| Too many anomaly alerts | Tune baseline windows and confidence thresholds |
| Runbook fails to execute | Check credential scope and approval policy configuration |

---

## Related Files

- Skill Definition: `Log_Analytics_Skill.md` (this file)
- Usage Guide: `How_to_Use_Log_Analytics_Skill.md`
