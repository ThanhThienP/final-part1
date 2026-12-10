# Prompts Used (`atelier-studio-monolith`)

Development followed a 4-phase staged prompting workflow:

## Phase 1 Prompt — Specs & PlantUML Diagrams
> Initialize a standalone Spring Boot 3.5.16 / Java 21 Maven project named `atelier-studio-monolith` (base package `com.atelier.studio`, port `8080`, with `springdoc-openapi-starter-webmvc-ui:2.8.17` and `spring-boot-starter-test`). Create `docs/uml/` containing four valid PlantUML diagrams: `use-cases.puml` (`UC-1..6`), `class-diagram.puml` (4-package clean architecture + 8 GoF patterns), `sequence-create-commission.puml`, and `state-diagram-lifecycle.puml`. Commit Phase 1 before writing Java code.

## Phase 2 Prompt — Initial Working Prototype (`v1-initial`)
> Implement an initial working 4-package Spring Boot service (`web`, `application`, `domain`, `infrastructure`) with all 5 REST endpoints (`POST /api/commissions`, `PATCH /api/commissions/{id}/stage`, `GET /api/commissions/{id}`, `GET /api/commissions/{id}/guide`, `GET /api/commissions`) and `ApiExceptionHandler`, keeping garment rates, pricing multipliers, stage transitions, sewing guide generation, and logging inside `CommissionService`. Verify `mvn test` passes, commit, and tag `v1-initial`.

## Phase 3 Prompt — Refactor to 8 GoF Patterns & Full Tests (`v2-refactored`)
> Refactor `CommissionService` into `CommissionFacade` and 7 pure domain/infrastructure GoF patterns (`GarmentFactory`, `GarmentDecorator` hierarchy, `SewingGuideTemplate` hierarchy, `PricingStrategy` hierarchy, `CommissionState` hierarchy, `GarmentCommission.Builder`, and Spring `@EventListener` Observer listeners `StudioWorkbenchListener` & `ClientFittingAlertListener`). Externalize all rates under `atelier.*` in `application.yml` via `@ConfigurationProperties`. Add unit tests for every pattern and a `MockMvc` acceptance test suite mapping `AC-1` through `AC-6` 1:1. Verify `mvn clean test` passes, commit, and tag `v2-refactored`.

## Phase 4 Prompt — Deliverables & Demo Script
> Generate `README.md` (with Swagger UI instructions and embedded Mermaid diagrams), `PATTERNS.md`, `REFACTORING.md` (comparing `v1-initial` vs `v2-refactored`), `PROMPTS_USED.md`, and an executable `demo.sh` (`curl` + `jq`) exercising `AC-1..6` against `localhost:8080`. Verify `demo.sh` against the running service and commit Phase 4.
