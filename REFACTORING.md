# Refactoring Summary (`v1-initial` → `v2-refactored`)

## Overview

+The application was built in two stages:
1. **`v1-initial` (Initial Prototype):** A working Spring Boot monolith with business rules concentrated in `CommissionService`.
2. **`v2-refactored` (Clean 4-Package + 8 GoF Patterns):** Decomposed into `CommissionFacade` plus domain-pure GoF patterns, externalized `application.yml` configuration, and Spring Observer listeners.

Inspect the full structural diff with:
```bash
git diff v1-initial..v2-refactored
```

---

## Before vs. After Comparison

| Concern | `v1-initial` (Before) | `v2-refactored` (After) | Maintainability Benefit |
| :--- | :--- | :--- | :--- |
| **Orchestration** | 237-line `CommissionService` mixing validation, pricing, guide text, transitions, and logging | Thin `CommissionFacade` delegating to domain patterns and `CommissionRepository` | Single-responsibility classes; domain logic testable without Spring context |
| **Garment Creation & Rates** | `if/else` ladders with hardcoded prices, hours, yardage, and seam allowance inside `CommissionService` | `GarmentFactory` + `Garment` subclasses configured from `atelier.garments.*` in `application.yml` | New garment rates or types require no procedural code edits |
| **Embellishments** | `for` loop with `if/else` string comparisons accumulating prices, hours, and guide steps | `GarmentDecorator` hierarchy (`SilkLiningDecorator`, `LaceTrimDecorator`, `HandEmbroideryDecorator`, `HiddenPocketsDecorator`) | Open/Closed composition of cost, labor hours, and sewing instructions |
| **Pricing Tiers** | Hardcoded `1.00`, `1.25`, `0.85` `if/else` branches | `PricingStrategy` implementations wired from `atelier.pricing.*` | New discount or rush tiers plug in cleanly via `Map<PricingTier, PricingStrategy>` |
| **Sewing Guide** | Inline string concatenation inside `CommissionService.getSewingGuide` | `SewingGuideTemplate` locking the 6-phase algorithm + 4 garment subclasses | Consistent 6-phase structure; garment-specific stitches isolated per subclass |
| **Stage Lifecycle** | String `switch (currentStage)` inside `CommissionService.transitionStage` | `CommissionState` state machine (`DraftedState` .. `CancelledState`) inside `GarmentCommission` | Illegal transitions fail fast at the domain boundary; state rules cannot drift |
| **Aggregate Assembly** | Mutable `GarmentCommission` POJO populated via 14 setter calls | Immutable-core `GarmentCommission.Builder` enforcing invariants on `.build()` | Eliminates half-populated commissions and validates measurements/fields centrally |
| **Notifications** | Direct `log.info(...)` calls coupled inside `transitionStage` | `CommissionStageChangedEvent` published to `StudioWorkbenchListener` & `ClientFittingAlertListener` | Adding SMS/email/analytics observers requires zero changes to `CommissionFacade` |

---

## Request-to-Response Flow (`v2-refactored`)

1. **`POST /api/commissions`:**
   - `CommissionController` forwards `CreateCommissionRequest` to `CommissionFacade.createCommission(...)`.
   - `GarmentFactory` creates the base `Garment` (`Dress`, `Skirt`, `Jacket`, or `Gown`) and wraps it in `GarmentDecorator` layers for each requested embellishment.
   - The matching `PricingStrategy` computes `finalTotal` from `decoratedGarment.getTotalPrice()`.
   - `GarmentFactory.createGuideTemplate(...)` returns the `SewingGuideTemplate` subclass, which executes `generateGuide(...)` across all 6 phases (incorporating `decoratedGarment.getEmbellishmentSteps()`).
   - `GarmentCommission.Builder` validates all inputs, sets the initial `DraftedState`, and builds the `GarmentCommission`.
   - `CommissionRepository.save(...)` persists it in memory, and `CommissionController` returns `201 Created`.
2. **`PATCH /api/commissions/{id}/stage`:**
   - `CommissionFacade` loads the commission, calls `commission.transitionTo(targetStage)` (delegating polymorphically to `CommissionState`), saves the updated commission, and publishes `CommissionStageChangedEvent`.
   - `StudioWorkbenchListener` and `ClientFittingAlertListener` react asynchronously/decoupled via `@EventListener`.
   - Illegal transitions throw `IllegalStageTransitionException`, mapped to `409 ILLEGAL_STAGE_TRANSITION` by `ApiExceptionHandler`.
3. **`GET /api/commissions/{id}`, `GET /api/commissions/{id}/guide`, `GET /api/commissions`:**
   - Read through `CommissionFacade` → `CommissionRepository` (and return `404 COMMISSION_NOT_FOUND` on missing IDs).
