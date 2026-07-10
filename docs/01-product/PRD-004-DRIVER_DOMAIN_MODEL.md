# PRD-004 - Driver Domain Model

## 1. Purpose

This document defines the conceptual product model for the Atlas Driver domain.

The Driver domain represents the daily operation of ride-hailing work. It captures operational facts about vehicles, platforms, rides, fuel usage, and maintenance so that Atlas can support future financial analysis, profitability understanding, and intelligent recommendations.

This document does not define APIs, database schemas, JPA mappings, SQL scripts, backend classes, or implementation details.

## 2. Domain Boundaries

The Driver domain is responsible for operational data related to the user's ride-hailing activity.

Its scope includes:

| Area | Responsibility |
|---|---|
| Vehicles | Manage the vehicles used by the driver. |
| Driver platforms | Manage the platforms where the driver operates. |
| Rides | Record ride activity, timing, distance, amounts, and status. |
| Fuel records | Record fuel events associated with vehicles. |
| Maintenance records | Record maintenance and operating cost events associated with vehicles. |

The Finance domain remains responsible for financial records, financial categories, financial transactions, financial consolidation, and financial analytics.

Driver must not persist `FinancialTransaction` records directly. Future integration between Driver and Finance should happen through domain events or explicit application contracts. This protects modular boundaries and prevents operational concepts from depending on Finance internal tables or entities.

## 3. Core Concepts

| Concept | Definition |
|---|---|
| Vehicle | A vehicle used by the authenticated user to perform ride-hailing or delivery work. |
| Driver Platform | A platform or marketplace where the user performs rides or delivery activity. |
| Ride | An operational work event performed through a platform using a vehicle. |
| Fuel Record | A fuel purchase or energy replenishment event associated with a vehicle. |
| Maintenance Record | A vehicle maintenance, repair, or operating cost event. |
| Ride Status | The lifecycle state of a ride. |
| Fuel Type | The primary fuel or energy type used by a vehicle. |
| Maintenance Category | A classification for maintenance and vehicle operating cost records. |

## 4. Entities

### Vehicle

Vehicle represents a vehicle used by the authenticated user in their work routine.

| Field | Description |
|---|---|
| uuid | Public identifier for the vehicle. |
| userUuid | Identifier of the user who owns the vehicle. |
| nickname | User-facing name used to identify the vehicle. |
| plate | Vehicle plate, when provided. |
| brand | Vehicle manufacturer or brand. |
| model | Vehicle model. |
| manufactureYear | Year when the vehicle was manufactured. |
| modelYear | Vehicle model year. |
| fuelType | Primary fuel or energy type. |
| averageConsumptionKmPerLiter | Average consumption used for operational analysis. |
| active | Indicates whether the vehicle can receive new operational records. |
| createdAt | Date and time when the vehicle was created. |
| updatedAt | Date and time when the vehicle was last updated. |

Business rules:

| Rule | Description |
|---|---|
| User ownership | Vehicle must belong to the authenticated user. |
| Plate uniqueness | Plate, when provided, must be unique for the same user. |
| Positive consumption | Average consumption must be positive when provided. |
| Inactive vehicle restriction | Inactive vehicles cannot receive new rides, fuel records, or maintenance records. |

### DriverPlatform

DriverPlatform represents a platform where the user performs ride-hailing, delivery, or related work.

| Field | Description |
|---|---|
| uuid | Public identifier for the platform. |
| userUuid | Identifier of the user who owns or uses the platform record. |
| name | User-facing platform name. |
| active | Indicates whether the platform can receive new ride records. |
| createdAt | Date and time when the platform was created. |
| updatedAt | Date and time when the platform was last updated. |

Common examples include:

| Platform |
|---|
| Uber |
| 99 |
| inDrive |
| Maxim |
| Lalamove |
| Other |

Business rules:

| Rule | Description |
|---|---|
| System or custom platforms | Platforms may be system-managed, user-managed, or hybrid in the future. |
| Inactive platform restriction | Inactive platforms cannot receive new rides. |
| Name uniqueness | Platform name must not be duplicated for the same user. |

### Ride

Ride represents an operational work event performed by the user.

| Field | Description |
|---|---|
| uuid | Public identifier for the ride. |
| userUuid | Identifier of the user who owns the ride. |
| vehicleUuid | Vehicle used for the ride. |
| platformUuid | Platform where the ride occurred. |
| startedAt | Date and time when the ride started. |
| finishedAt | Date and time when the ride finished. |
| distanceKm | Distance traveled during the ride. |
| grossAmount | Gross amount received or expected for the ride. |
| tipsAmount | Tips received for the ride. |
| tollAmount | Toll amount related to the ride. |
| status | Current ride status. |
| notes | Optional user-facing notes. |
| createdAt | Date and time when the ride was created. |
| updatedAt | Date and time when the ride was last updated. |

Business rules:

| Rule | Description |
|---|---|
| User ownership | Ride must belong to the authenticated user. |
| Vehicle and platform ownership | Vehicle and platform must belong to the same authenticated user. |
| Non-negative distance | Distance cannot be negative. |
| Non-negative monetary values | Monetary values cannot be negative. |
| Valid period | `finishedAt` must be later than `startedAt` when both are provided. |
| Future Finance income | A completed ride may generate a future Finance income event. |
| Cancelled ride behavior | A cancelled ride does not generate financial income. |
| Finalized ride correction | Completed rides should not be changed without an explicit future correction rule. |

### FuelRecord

FuelRecord represents a fuel purchase or energy replenishment event associated with a vehicle.

| Field | Description |
|---|---|
| uuid | Public identifier for the fuel record. |
| userUuid | Identifier of the user who owns the fuel record. |
| vehicleUuid | Vehicle associated with the fuel record. |
| liters | Fuel volume purchased. |
| pricePerLiter | Unit price paid for the fuel. |
| totalAmount | Total amount paid. |
| odometerKm | Vehicle odometer value at the time of the record. |
| occurredAt | Date and time when the fuel event occurred. |
| fullTank | Indicates whether the record represents a full tank. |
| notes | Optional user-facing notes. |
| createdAt | Date and time when the fuel record was created. |
| updatedAt | Date and time when the fuel record was last updated. |

Business rules:

| Rule | Description |
|---|---|
| Positive liters | Liters must be positive. |
| Positive price | Price per liter must be positive. |
| Total consistency | `totalAmount` must correspond to `liters * pricePerLiter`, considering monetary tolerance. |
| Non-negative odometer | Odometer cannot be negative. |
| Active vehicle ownership | Fuel record must belong to an active vehicle owned by the same user. |
| Future Finance expense | Fuel records may generate future Finance expense events with source `DRIVER`. |

### MaintenanceRecord

MaintenanceRecord represents a maintenance, repair, or operating cost event associated with a vehicle.

| Field | Description |
|---|---|
| uuid | Public identifier for the maintenance record. |
| userUuid | Identifier of the user who owns the maintenance record. |
| vehicleUuid | Vehicle associated with the maintenance record. |
| category | Maintenance category. |
| description | User-facing description of the maintenance event. |
| amount | Total amount paid. |
| odometerKm | Vehicle odometer value at the time of the record. |
| occurredAt | Date and time when the maintenance event occurred. |
| nextServiceOdometerKm | Optional odometer value for the next expected service. |
| nextServiceDate | Optional date for the next expected service. |
| createdAt | Date and time when the maintenance record was created. |
| updatedAt | Date and time when the maintenance record was last updated. |

Business rules:

| Rule | Description |
|---|---|
| Positive amount | Amount must be positive. |
| Required category | Category is mandatory. |
| Vehicle ownership | Vehicle must belong to the authenticated user. |
| Optional next service | Next maintenance information is optional. |
| Future Finance expense | Maintenance records may generate future Finance expense events with source `DRIVER`. |

## 5. Enums

### FuelType

| Value | Meaning |
|---|---|
| GASOLINE | Gasoline-powered vehicle. |
| ETHANOL | Ethanol-powered vehicle. |
| FLEX | Vehicle that can use gasoline or ethanol. |
| DIESEL | Diesel-powered vehicle. |
| ELECTRIC | Electric vehicle. |
| HYBRID | Hybrid vehicle. |
| CNG | Compressed natural gas vehicle. |
| OTHER | Fuel or energy type not covered by predefined values. |

### RideStatus

| Value | Meaning |
|---|---|
| STARTED | Ride has started but is not finalized. |
| COMPLETED | Ride was completed and may be eligible for financial integration. |
| CANCELLED | Ride was cancelled and should not generate income. |

### MaintenanceCategory

| Value | Meaning |
|---|---|
| OIL_CHANGE | Oil change service. |
| TIRES | Tire-related service or replacement. |
| BRAKES | Brake-related service or replacement. |
| SUSPENSION | Suspension-related service or replacement. |
| ENGINE | Engine-related maintenance or repair. |
| ELECTRICAL | Electrical system maintenance or repair. |
| CLEANING | Vehicle cleaning or hygiene service. |
| INSURANCE | Insurance-related vehicle cost. |
| TAX | Tax or government vehicle cost. |
| OTHER | Maintenance or vehicle cost not covered by predefined values. |

## 6. Relationships

| Relationship | Description |
|---|---|
| User owns many Vehicles | Each authenticated user may register multiple vehicles. |
| User owns many DriverPlatforms | Each authenticated user may use multiple work platforms. |
| Vehicle has many Rides | A vehicle may be associated with multiple ride records. |
| Vehicle has many FuelRecords | A vehicle may be associated with multiple fuel records. |
| Vehicle has many MaintenanceRecords | A vehicle may be associated with multiple maintenance records. |
| DriverPlatform has many Rides | A platform may be associated with multiple ride records. |
| Ride may generate a Finance income event | Completed rides may later produce income integration events. |
| FuelRecord may generate a Finance expense event | Fuel records may later produce expense integration events. |
| MaintenanceRecord may generate a Finance expense event | Maintenance records may later produce expense integration events. |

## 7. Domain Events

The Driver domain should prepare for future integration through conceptual domain events.

| Event | Meaning |
|---|---|
| RideCompleted | A ride was completed and may produce a financial income consequence. |
| FuelRegistered | A fuel record was created and may produce a financial expense consequence. |
| MaintenanceRegistered | A maintenance record was created and may produce a financial expense consequence. |

These events will not be implemented in this phase. They define a future integration boundary from Driver to Finance without requiring Driver to know Finance tables, entities, repositories, or persistence details.

## 8. Business Capabilities

The Driver domain should eventually help Atlas answer operational and financial decision questions.

| Question | Driver Contribution |
|---|---|
| Which platform is more profitable? | Compares ride results by platform. |
| What is my real cost per kilometer? | Combines distance, fuel, maintenance, and future Finance data. |
| Which vehicle has the lowest operating cost? | Compares costs and usage across vehicles. |
| How much did I earn per hour? | Relates ride earnings to time worked. |
| How much did fuel and maintenance reduce my profit? | Connects operational costs to net result analysis. |
| What days and times are more profitable? | Analyzes ride results by time period. |

The domain should preserve enough operational detail to support future calculations of profit per ride, profit per kilometer, profit per hour, cost per vehicle, and profitability by platform.

## 9. MVP Scope

The Driver MVP scope includes:

| Capability | Product Value |
|---|---|
| Vehicle registration | Connects the user's work reality to financial and operational analysis. |
| Platform registration | Allows the user to classify work activity by platform. |
| Completed ride registration | Captures operational income facts for future profitability analysis. |
| Fuel registration | Captures one of the main operating costs for drivers. |
| Maintenance registration | Captures recurring and occasional vehicle costs. |
| Basic driver operational summaries | Helps users understand work activity, costs, and operational patterns. |

The MVP should focus on manual, low-friction input before introducing automation, GPS, telematics, or external platform integrations.

## 10. Out of Scope

The following capabilities are outside the initial Driver scope:

| Capability | Reason |
|---|---|
| Automatic integration with Uber, 99, or other platforms | Adds integration complexity before validating manual operational value. |
| GPS tracking | Introduces privacy, battery, and implementation complexity outside the MVP baseline. |
| Route navigation | Moves the product toward navigation instead of financial decision support. |
| Live trip tracking | Requires real-time infrastructure and mobile behavior not needed initially. |
| Tax calculation | Requires tax-specific rules and compliance boundaries outside this domain model. |
| Insurance quotation | Moves the product toward marketplace or brokerage behavior. |
| Fleet management | Adds multi-vehicle and multi-user complexity outside the initial audience. |
| Multi-driver account | Requires authorization and ownership models outside the MVP scope. |
| Automatic bank import | Belongs to future Finance/Open Finance evolution. |
| Advanced predictive maintenance | Requires more data maturity and validation before implementation. |

## 11. Integration With Finance

Driver produces operational facts. Finance records financial consequences.

Future integration should follow these rules:

| Rule | Description |
|---|---|
| Ride income | `RideCompleted` may generate an `INCOME` financial transaction with source `DRIVER`. |
| Fuel expense | `FuelRegistered` may generate an `EXPENSE` financial transaction with source `DRIVER`. |
| Maintenance expense | `MaintenanceRegistered` may generate an `EXPENSE` financial transaction with source `DRIVER`. |
| Idempotency | Integration must avoid duplicate Finance records for the same Driver event. |
| Boundary protection | Driver must not write directly into Finance tables. |
| Explicit integration design | Implementation requires a future ADR or dedicated sprint. |

This boundary keeps Driver focused on operational activity while allowing Finance to remain the source of truth for financial consolidation, summaries, and analytics.

## 12. Risks and Open Decisions

The following decisions remain open and should be resolved before implementation:

| Topic | Open Decision |
|---|---|
| Platform ownership model | Whether platforms are system-managed, user-managed, or hybrid. |
| Ride granularity | Whether rides are entered individually or as daily summaries in the MVP. |
| Toll handling | Whether tolls are included in ride net result or recorded as separate Finance expenses. |
| Fuel total amount | Whether `totalAmount` is calculated by Atlas or accepted from the request. |
| Completed ride correction | How completed rides may be corrected after finalization. |
| Plate requirement | Whether vehicle plate is mandatory or optional. |
| Electric vehicles | How electric vehicles will represent energy consumption and cost. |
| Timezone handling | How ride times and operational records should be normalized and displayed. |

These open decisions should be addressed through future sprint planning, product validation, or ADRs when they affect architecture or long-term behavior.

## 13. Future Evolution

The Driver domain is expected to evolve through controlled integration with other Atlas capabilities.

| Future Area | Expected Evolution |
|---|---|
| Finance Analytics | Use operational data to enrich income, expense, profitability, and cost analysis. |
| Recovery | Relate operational performance to debt reduction and financial recovery planning. |
| Intelligence | Generate recommendations about cost pressure, working patterns, and profitability opportunities. |
| Automatic platform imports | Reduce manual input when platform integrations become justified and approved. |
| Profitability recommendations | Recommend adjustments based on platform, vehicle, time, and cost patterns. |
| Predictive maintenance | Anticipate maintenance needs using odometer, history, and vehicle behavior. |
| Route and time optimization | Support better work decisions based on historical profitability patterns. |

Future evolution must avoid premature complexity. GPS, telematics, real-time tracking, and external integrations should be introduced only when they have clear product value, privacy controls, and approved architecture decisions.
