# ADR-0003 — Driver to Finance Integration Strategy

## Status

Proposed

## Context

Atlas is evolving into a modular financial decision support platform. The Driver domain already records operational facts related to ride-hailing work, while the Finance domain records financial consequences and provides financial analytics.

Driver records operational facts such as:

| Driver fact | Financial consequence |
|---|---|
| Ride | May generate income when completed. |
| FuelRecord | May generate an expense when registered. |
| MaintenanceRecord | May generate an expense when registered. |

Finance owns financial categories, financial transactions, and financial analytics. Driver owns operational records such as vehicles, platforms, rides, fuel records, and maintenance records.

The integration between Driver and Finance must preserve modular boundaries. Driver must not directly write Finance records, call Finance repositories, depend on Finance infrastructure, or create Finance JPA entities. The integration strategy must avoid duplicate financial transactions, circular dependencies, inconsistent writes, and hidden coupling between domains.

## Decision

Atlas will adopt an incremental integration strategy based on:

| Area | Decision |
|---|---|
| Integration style | Synchronous application events inside the modular monolith. |
| Integration mechanism | Explicit application events and application listeners. |
| Domain dependency direction | Driver publishes operational events; Finance reacts through listeners. |
| Contracts | Event contracts must be explicit and minimal. |
| Idempotency | Mandatory for every Finance transaction generated from Driver events. |
| Direct persistence | Driver must not write directly to Finance tables or repositories. |

This decision keeps Driver responsible for operational facts and Finance responsible for financial records.

## Integration Flow

The conceptual integration flows are:

```text
RideCompleted
-> Driver application event
-> Finance listener
-> FinancialTransaction INCOME
-> source DRIVER
```

```text
FuelRegistered
-> Driver application event
-> Finance listener
-> FinancialTransaction EXPENSE
-> source DRIVER
```

```text
MaintenanceRegistered
-> Driver application event
-> Finance listener
-> FinancialTransaction EXPENSE
-> source DRIVER
```

These flows are conceptual. This ADR does not implement events, listeners, migrations, endpoints, or Finance changes.

## Ownership Boundaries

Driver owns:

| Driver-owned concept |
|---|
| Vehicle |
| DriverPlatform |
| Ride |
| FuelRecord |
| MaintenanceRecord |

Finance owns:

| Finance-owned concept |
|---|
| FinancialCategory |
| FinancialTransaction |
| Financial Analytics |

Driver must not:

- call Finance repositories;
- write Finance tables;
- create JPA entities from Finance;
- depend on Finance infrastructure.

Finance must not:

- modify Driver entities;
- infer Driver state directly from Driver tables;
- depend on Driver repositories.

The integration contract must pass the minimum data required for Finance to create a financial consequence without requiring either domain to break its boundary.

## Domain Ownership Rule

A `FinancialTransaction` is always created and owned by the Finance domain.

No external domain may instantiate, persist, update, or delete a `FinancialTransaction` directly.

External domains may only publish application events describing business facts.

The Finance domain decides whether those facts produce financial consequences.

## Application Events

The following application events are conceptually defined for future implementation:

| Event | Purpose |
|---|---|
| RideCompletedEvent | Represents a completed ride that may generate Finance income. |
| FuelRegisteredEvent | Represents a fuel record that may generate Finance expense. |
| MaintenanceRegisteredEvent | Represents a maintenance record that may generate Finance expense. |

Each event must contain only the minimum data required by Finance.

### RideCompletedEvent

Conceptual fields:

| Field | Purpose |
|---|---|
| eventId | Unique event identifier for idempotency. |
| userUuid | Authenticated user who owns the operational fact. |
| rideUuid | Driver ride identifier. |
| vehicleUuid | Vehicle used in the ride. |
| platformUuid | Platform associated with the ride. |
| grossAmount | Gross ride amount. |
| tipsAmount | Tips received. |
| tollAmount | Toll amount recorded on the ride. |
| occurredAt | Financial occurrence date. |

### FuelRegisteredEvent

Conceptual fields:

| Field | Purpose |
|---|---|
| eventId | Unique event identifier for idempotency. |
| userUuid | Authenticated user who owns the operational fact. |
| fuelRecordUuid | Driver fuel record identifier. |
| vehicleUuid | Vehicle associated with the fuel record. |
| totalAmount | Fuel amount paid. |
| occurredAt | Financial occurrence date. |

### MaintenanceRegisteredEvent

Conceptual fields:

| Field | Purpose |
|---|---|
| eventId | Unique event identifier for idempotency. |
| userUuid | Authenticated user who owns the operational fact. |
| maintenanceRecordUuid | Driver maintenance record identifier. |
| vehicleUuid | Vehicle associated with the maintenance record. |
| maintenanceType | Maintenance classification. |
| amount | Maintenance amount paid. |
| occurredAt | Financial occurrence date. |

## Idempotency Strategy

Every event must have a unique `eventId`.

Finance must record the external origin of generated transactions so that the same Driver event cannot generate duplicate financial transactions. The implementation must use a unique key or an equivalent verification mechanism.

Future `FinancialTransaction` fields to evaluate:

| Field | Purpose |
|---|---|
| sourceReferenceType | Identifies the originating Driver fact type, such as RIDE, FUEL_RECORD, or MAINTENANCE_RECORD. |
| sourceReferenceUuid | Stores the originating Driver fact UUID. |
| sourceEventId | Stores the event identifier used for idempotency. |

This ADR does not create migrations or modify the current Finance schema.

## Category Resolution

Finance must resolve the correct financial category before creating a generated transaction.

The recommended initial strategy is to use technical system categories:

| System category | Category type | Usage |
|---|---|---|
| DRIVER_RIDE_INCOME | INCOME | Income generated from completed rides. |
| DRIVER_FUEL_EXPENSE | EXPENSE | Expense generated from fuel records. |
| DRIVER_MAINTENANCE_EXPENSE | EXPENSE | Expense generated from maintenance records. |

These categories may be automatically created or provisioned per user in a future sprint.

Category resolution must remain owned by Finance. Driver should not know Finance category identifiers or category provisioning rules.

## Transaction Mapping

The initial transaction mapping is:

| Driver fact | Financial type | Financial source | Amount rule |
|---|---|---|---|
| Ride | INCOME | DRIVER | `grossAmount + tipsAmount` |
| FuelRecord | EXPENSE | DRIVER | `totalAmount` |
| MaintenanceRecord | EXPENSE | DRIVER | `amount` |

Ride toll handling:

- `tollAmount` must not be subtracted from ride income automatically in the first integration.
- Toll expense may generate a separate expense in a future sprint if product and architecture decisions require it.

## Transactional Consistency

The initial strategy is synchronous integration inside the same backend application.

The Driver operational fact should publish an application event only after the operational fact has passed validation. The Finance listener should execute using the same transaction or another clearly defined transactional mechanism.

Failure to create the financial consequence must not leave the system silently inconsistent.

### Options Considered

| Option | Description | Trade-off |
|---|---|---|
| Same transaction | Driver fact and Finance transaction succeed or fail together. | Strong consistency, but tighter runtime coupling. |
| Event after commit | Driver fact commits first, then Finance reacts after commit. | Reduces rollback coupling but requires retry/reconciliation strategy. |
| Outbox Pattern | Event is persisted and processed reliably later. | Stronger reliability and replay support, but more infrastructure and complexity. |

For the MVP, Atlas should prefer:

- synchronous application events;
- strong transactional consistency when possible;
- explicit failure handling;
- Outbox Pattern reserved for future evolution.

## Failure Handling

Failure handling must follow these rules:

| Rule | Description |
|---|---|
| Failure visibility | Failures must be logged or recorded through an approved mechanism. |
| No silent ignore | Finance integration errors must not be silently ignored. |
| Idempotent retry | Retrying the same event must not create duplicate transactions. |
| Future compensation | Compensation or reprocessing will be defined in a future sprint. |
| No dead-letter queue now | A dead-letter queue is outside the current MVP integration scope. |

## Alternatives Considered

| Alternative | Evaluation |
|---|---|
| Driver calls Finance directly | Rejected for now because it creates stronger coupling and increases the risk of circular dependencies. |
| Central orchestrator service | Not selected for the MVP because it adds coordination complexity before the integration needs justify it. |
| Spring Application Events | Recommended for the modular monolith because it supports explicit in-process integration with low operational overhead. |
| External messaging | Deferred because Kafka or another broker would add operational complexity before the platform needs distributed integration. |
| Direct write to FinancialTransaction table | Rejected because it violates Finance ownership and bypasses Finance rules. |
| Batch job integration | Deferred because it delays financial visibility and requires reconciliation logic. |

The recommended initial approach is synchronous application events inside the modular monolith.

## Consequences

Positive consequences:

| Consequence | Impact |
|---|---|
| Domain decoupling | Driver and Finance remain independently understandable. |
| Incremental evolution | Integration can start inside the monolith and evolve later. |
| Lower circular dependency risk | Driver publishes facts; Finance owns consequences. |
| Future messaging readiness | Event contracts prepare the system for Outbox or broker-based integration. |
| Finance Analytics reuse | Generated Driver transactions can contribute to existing Finance summaries. |

Negative consequences:

| Consequence | Impact |
|---|---|
| Idempotency complexity | Finance must prevent duplicate generated transactions. |
| Technical categories required | System category provisioning must be designed. |
| Transactional care required | Failures must be handled explicitly to avoid inconsistent state. |
| Future observability needed | Event processing should become traceable as integration grows. |
| Future reprocessing needed | Operational recovery workflows will be required for robust integrations. |

## Security and Ownership

`userUuid` must come from the authenticated context at the moment the Driver operational fact is created or completed.

Events carry a `userUuid` that has already been validated by the Driver application flow. Finance must still preserve user isolation when creating financial transactions.

No client request may provide `userUuid` for internal Driver to Finance integration.

## Rollout Plan

Recommended rollout sequence:

| Step | Scope |
|---|---|
| INTEGRATION-001 | RideCompleted -> Finance Income |
| INTEGRATION-002 | FuelRegistered -> Finance Expense |
| INTEGRATION-003 | MaintenanceRegistered -> Finance Expense |
| INTEGRATION-004 | Idempotency hardening |
| ANALYTICS-002 | Unified Driver profitability analytics |

This sequence allows Atlas to validate income integration first, then operational expenses, then harden idempotency and analytics.

## Future Evolution

Future evolution may include:

| Evolution | Purpose |
|---|---|
| Outbox Pattern | Persist integration events reliably before asynchronous processing. |
| Kafka or equivalent broker | Support distributed integration if Atlas evolves beyond a modular monolith. |
| Retries | Recover transient failures without manual intervention. |
| Dead-letter queue | Isolate failed events after retry exhaustion. |
| Distributed tracing | Trace operational facts across Finance consequences. |
| Event replay | Rebuild Finance consequences from Driver events when needed. |
| Microservices | Split domains only if product, scale, or team topology justify it. |

## Decision Summary

| Item | Decision |
|---|---|
| Integration style | Synchronous application events inside the modular monolith. |
| Event type | Explicit Driver application events consumed by Finance listeners. |
| Consistency model | Strong transactional consistency when possible. |
| Idempotency | Mandatory through event identity and source reference tracking. |
| Category strategy | Finance-owned system categories for Driver income and expenses. |
| Current scope | Strategy only; no code, migrations, endpoints, listeners, or real events. |
| Future evolution | Outbox Pattern, broker-based messaging, retries, dead-letter queue, tracing, replay, and possible microservices. |
