# Atelier Studio Monolith (`atelier-studio-monolith`)

Bespoke Dressmaker & Sewing Studio monolithic Spring Boot 3.5.16 (Java 21) application. Clients commission custom garments (`SKIRT`, `DRESS`, `JACKET`, `GOWN`) with body measurements, fabric choice, layered embellishments, and pricing tiers. The studio computes itemized pricing and labor hours, generates a 6-phase sewing and stitch guide tailored to the garment and embellishments, and manages crafting stage transitions with internal observer notifications.

---

## Tech Stack & Architecture

- **Java:** 21
- **Framework:** Spring Boot `3.5.16` (Maven)
- **API Docs:** Springdoc OpenAPI / Swagger UI `2.8.17`
- **Persistence:** Thread-safe `ConcurrentHashMap` behind `CommissionRepository` port
- **Packages (4-Layer Clean Architecture):**
  - `com.atelier.studio.web` — `CommissionController`, request/error DTOs, `ApiExceptionHandler`
  - `com.atelier.studio.application` — `CommissionFacade`
  - `com.atelier.studio.domain` — Pure domain models, 7 domain GoF patterns, repository port, events, exceptions
  - `com.atelier.studio.infrastructure` — `InMemoryCommissionRepository`, `AtelierProperties`/`AtelierConfig`, Spring `@EventListener` observers

---

## Setup & Run Instructions

### Prerequisites
- Java 21+
- Maven 3.9+
- `curl` and `jq` (for running `demo.sh`)

### Build & Run Tests
```bash
mvn clean test
```

### Start the Application
```bash
mvn spring-boot:run
```
- **Base URL:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### Run Live API Demo
In a second terminal while the app is running:
```bash
./demo.sh
```

---

## REST Endpoints

| Method | Path | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/commissions` | Create bespoke garment commission | `201`, `400` |
| `PATCH` | `/api/commissions/{id}/stage` | Advance or cancel crafting stage | `200`, `404`, `409` |
| `GET` | `/api/commissions/{id}` | Retrieve commission receipt & status | `200`, `404` |
| `GET` | `/api/commissions/{id}/guide` | Retrieve 6-phase sewing & stitch guide | `200`, `404` |
| `GET` | `/api/commissions?stage=&garmentType=` | List commissions newest-first | `200`, `400` |

---

## Architecture & UML Diagrams

*(Source PlantUML files are in `docs/uml/*.puml`.)*

### Use Cases (`docs/uml/use-cases.puml`)
```mermaid
flowchart LR
  Client(["Client"])
  Dressmaker(["Dressmaker"])
  Learner(["Learner"])

  UC1["UC-1: Create Custom Garment Commission"]
  UC2["UC-2: Advance or Cancel Crafting Stage"]
  UC3["UC-3: View Commission Receipt & Status"]
  UC4["UC-4: View Step-by-Step Sewing & Stitch Guide"]
  UC5["UC-5: List Studio Commissions"]
  UC6["UC-6: Notify Workbench & Client on Stage Change"]

  Client --> UC1
  Client --> UC3
  Dressmaker --> UC1
  Dressmaker --> UC2
  Dressmaker --> UC3
  Dressmaker --> UC4
  Dressmaker --> UC5
  Learner --> UC4
  UC6 -.->|extend| UC2
```

### Crafting Stage Lifecycle (`docs/uml/state-diagram-lifecycle.puml`)
```mermaid
stateDiagram-v2
  [*] --> DRAFTED
  DRAFTED --> CUTTING
  DRAFTED --> CANCELLED
  CUTTING --> SEWING
  CUTTING --> CANCELLED
  SEWING --> FITTING
  SEWING --> CANCELLED
  FITTING --> COMPLETED
  COMPLETED --> [*]
  CANCELLED --> [*]
```

### Create Commission Flow (`docs/uml/sequence-create-commission.puml`)
```mermaid
sequenceDiagram
  actor Client
  participant Ctrl as CommissionController
  participant Facade as CommissionFacade
  participant Factory as GarmentFactory
  participant Dec as GarmentDecorator
  participant Guide as SewingGuideTemplate
  participant Strat as PricingStrategy
  participant Builder as GarmentCommission.Builder
  participant Repo as CommissionRepository

  Client->>Ctrl: POST /api/commissions
  Ctrl->>Facade: createCommission(req)
  Facade->>Factory: createDecoratedGarment(type, embellishments)
  Factory->>Dec: wrap base Garment with decorators
  Factory-->>Facade: decoratedGarment
  Facade->>Strat: calculateFinalTotal(subtotal)
  Strat-->>Facade: finalTotal
  Facade->>Factory: createGuideTemplate(type)
  Facade->>Guide: generateGuide(id, decoratedGarment, fabric, measurements)
  Guide-->>Facade: sewingGuide
  Facade->>Builder: build validated GarmentCommission
  Facade->>Repo: save(commission)
  Facade-->>Ctrl: savedCommission
  Ctrl-->>Client: 201 Created
```

---

## Additional Documentation

- [PATTERNS.md](PATTERNS.md) — All 8 GoF design patterns, locations, and design justifications
- [REFACTORING.md](REFACTORING.md) — Before/after summary (`v1-initial` vs `v2-refactored`) and request-to-response trace
- [PROMPTS_USED.md](PROMPTS_USED.md) — Staged AI prompts used across all 4 phases
