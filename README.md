# breaking-app

A small customer-facing LLM support agent (Spring Boot 4, Java 17+) that exists to break in production on purpose.
It is the "victim" service of the Operations-agent demo: the [breaking-agent](https://github.com/breaking-labs/breaking-agent)
watches it through Dynatrace, finds the change that broke it, and fixes it.

```
POST /api/chat     {"customerId": "c-1001", "message": "Where is my order?"}
GET  /api/release  version, commit, PR, ticket, prompt version and model of the running release
GET  /actuator/health/{liveness,readiness}
GET  /             tiny chat page
```

The model must answer with `{"answer": ..., "confidence": ...}`. Anything else is a contract violation and returns
`502 invalid-model-output`. No real LLM is called: `SimulatedLlmClient` plays the model and follows the system
prompt like a real one would, so prompt and model changes behave realistically without any AI service or cost.

## Failure scenarios

| Scenario | How to trigger | What Dynatrace sees | Right fix |
|---|---|---|---|
| Code regression, delayed | Merge [`demo/context-refresh-regression.patch`](demo/context-refresh-regression.patch) as an agent-written PR | Deployment event, then ~2 min later `500 internal-error` (NPE in `PromptCatalog`) once cached customer contexts expire | Roll back the revision, then hand the fix to a coding agent |
| Prompt regression | Run the `config-change` workflow with `prompt_version=v2` | Configuration event, immediate `502 invalid-model-output` | Revert the prompt (config change), not the code |
| Model change | Run `config-change` with another `model` (e.g. `gpt-4.1`) | Configuration event, then ~10x response time | Revert the model setting |

The delay comes from `CustomerContextCache`: contexts are cached for `CUSTOMER_CONTEXT_TTL` (2 min by default, short
enough for a live demo). The patch changes only the refresh path, so tests and the post-deploy smoke test pass, and
errors start when entries expire. Deploys keep the serving revision's TTL; the `CONTEXT_TTL` repository variable
(e.g. `90s`) overrides it. `demo/introduce-regression.sh` opens the ticket and the PR for you.

## Run locally

```bash
mvn verify                      # tests
mvn spring-boot:run             # http://localhost:8080
scripts/loadgen.sh http://localhost:8080 2 50   # 2 req/s from 50 customers
```

Docker (with the OpenTelemetry Java agent):

```bash
docker build -t breaking-app .
docker run -p 8080:8080 \
  -e OTEL_EXPORTER_OTLP_ENDPOINT=https://<env-id>.live.dynatrace.com/api/v2/otlp \
  -e OTEL_EXPORTER_OTLP_HEADERS="Authorization=Api-Token <token>" \
  breaking-app
```

## Configuration

| Env var | Default | Purpose |
|---|---|---|
| `LLM_MODEL` | `gpt-4o-mini` | Simulated model. Any other value answers ~10x slower (900-1600 ms), reported in telemetry and change events |
| `PROMPT_VERSION` | `v1` | System prompt file in `src/main/resources/prompts/` |
| `CUSTOMER_CONTEXT_TTL` | `2m` | Customer context cache TTL |
| `OTEL_EXPORTER_OTLP_ENDPOINT`, `OTEL_EXPORTER_OTLP_HEADERS` | | Dynatrace OTLP endpoint and `Api-Token` (scopes `openTelemetryTrace.ingest`, `metrics.ingest`, `logs.ingest`). Telemetry is off when unset |

## Observability (Dynatrace)

- **Traces, metrics, logs**: the OpenTelemetry Java agent (`OTEL_JAVA_AGENT_VERSION` in the `Dockerfile`) exports OTLP
  over HTTP with delta temporality, which Dynatrace requires for metrics.
- **Release identity**: CI bakes version, commit, PR and ticket into the image. `docker/entrypoint.sh` turns them into
  resource attributes (`service.version`, `vcs.ref.head.revision`, `vcs.change.id`, `app.prompt.version`,
  `gen_ai.request.model`), so every span names the release that produced it.
- **GenAI spans**: `ChatService` adds `gen_ai.system`, `gen_ai.request.model` and `app.prompt.version`;
  `ApiExceptionHandler` records the exception and `error.type` on the server span.
- **Change events**: `.github/scripts/dynatrace-event.sh` sends `CUSTOM_DEPLOYMENT` (code) and
  `CUSTOM_CONFIGURATION` (prompt/model) events to the `breaking-app` service with commit, PR, ticket, revision and
  previous revision. These events are the shared ID between Dynatrace, GitHub and the ticket that the ops agent uses.

## CI/CD

| Workflow | Trigger | What it does |
|---|---|---|
| `ci` | PR | `mvn verify`, Docker build |
| `deploy` | push to `main` | Test, resolve PR + ticket for the commit, `az acr build`, new Container Apps revision with 100% traffic, smoke test, `CUSTOM_DEPLOYMENT` event, comment on the ticket |
| `config-change` | manual | Check the ticket (a GitHub issue: `#12`, `owner/repo#12` or its URL), new revision with `PROMPT_VERSION` / `LLM_MODEL`, `CUSTOM_CONFIGURATION` event, comment on the ticket |
| `incident-command` | comment on an `incident` issue | `/approve` (waits for a second reviewer in environment `production-rollback`), `/reject <reason>`, `/cause <n\|none>`: checks write access and calls the ops agent (`AGENT_URL`, secret `AGENT_APPROVAL_TOKEN`) |

Ticket convention: `Fixes #123` in the PR body (GitHub Issues stand in for Jira/Linear), or a Jira-style key in the PR
title or branch.

Repository settings (created by [breaking-iac](https://github.com/breaking-labs/breaking-iac), see its outputs):

- Variables: `AZURE_CLIENT_ID`, `AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID`, `AZURE_RESOURCE_GROUP`,
  `CONTAINER_APP_NAME`, `ACR_NAME`, `DT_ENV_URL`
- Secret: `DT_API_TOKEN` (scope `events.ingest`)
- Environment: `demo`
