# AGENTS.md

- Spring Boot 4.1 / Java 17 target (CI and Docker use JDK 21). Build and test: `mvn verify`.
- Jackson 3 (`tools.jackson.*`), not `com.fasterxml.jackson.*`.
- `demo/context-refresh-regression.patch` is an intentional bug for the incident demo. Never apply it to `main` outside
  the demo, and regenerate it if `CustomerContextCache` or its test changes (`git apply --check` must pass).
- Prompts live in `src/main/resources/prompts/`. `v2` intentionally drops the JSON contract.
- Release identity (version, commit, PR, ticket) is passed as Docker build args; keep `docker/entrypoint.sh`, the
  workflows and `.github/scripts/dynatrace-event.sh` consistent when renaming any of them.
