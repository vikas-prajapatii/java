# Parking Lot Low-Level Design (Java)

A modular, thread-safe **Parking Lot System** implemented in Java using clean object-oriented design principles, layered packages, and the Strategy pattern.

---

## Table of Contents

1. [Features](#features)
2. [Package Architecture](#package-architecture)
3. [Class Diagram](#class-diagram)
4. [Class & Package Relationships](#class--package-relationships)
5. [End-to-End Flows (Sequence Diagrams)](#end-to-end-flows-sequence-diagrams)
6. [Design Patterns & SOLID Principles](#design-patterns--solid-principles)
7. [Concurrency & Thread Safety](#concurrency--thread-safety)
8. [Edge Cases & Validation Rules](#edge-cases--validation-rules)
9. [How to Compile and Run](#how-to-compile-and-run)

---

## Features

- Multi-floor parking lot with typed parking spots (`CAR`, `BIKE`, `BUS`)
- Dedicated entry and exit gates (`EntryGate`, `ExitGate`)
- Pluggable spot allocation strategies (`NearestSpotStrategy`)
- Pluggable pricing strategies (`HourlyPricingStrategy`, `FlatPricingStrategy`)
- Spot maintenance state management (`AVAILABLE`, `OCCUPIED`, `MAINTENANCE`)
- Ticket lifecycle tracking (`ACTIVE` → `PAID`) and payment processing (`CASH`, `CARD`, `UPI`)
- Thread-safe entry/exit operations using `ReentrantLock` and synchronized spot state transitions
- Custom domain exceptions (`ParkingFullException`, `InvalidTicketException`)

---

## Package Architecture

```text
lowleveldesgine.parking
├── Main.java                       # Application entry point & end-to-end demo
├── enums/                          # Core domain enumerations
│   ├── VehicleType.java            # CAR, BIKE, BUS
│   ├── SpotStatus.java             # AVAILABLE, OCCUPIED, MAINTENANCE
│   ├── TicketStatus.java           # ACTIVE, PAID
│   ├── PaymentMode.java            # CASH, CARD, UPI
│   └── PaymentStatus.java          # PENDING, COMPLETED, FAILED
├── vehicle/                        # Vehicle hierarchy
│   ├── Vehicle.java                # Abstract base class
│   ├── Car.java                    # Concrete CAR vehicle
│   ├── Bike.java                   # Concrete BIKE vehicle
│   └── Bus.java                    # Concrete BUS vehicle
├── model/                          # Core domain entities
│   ├── ParkingSpot.java            # Spot state, compatibility, and maintenance control
│   ├── ParkingFloor.java           # Floor-level spot collection & availability queries
│   ├── ParkingTicket.java          # Ticket metadata & close lifecycle
│   └── Payment.java                # Payment receipt record
├── strategy/                       # Pluggable allocation & pricing algorithms
│   ├── SpotAllocation.java         # Record pairing (ParkingFloor, ParkingSpot)
│   ├── SpotAllocationStrategy.java # Allocation strategy interface
│   ├── NearestSpotStrategy.java    # Lowest-floor-first spot allocation
│   ├── PricingStrategy.java        # Fee calculation interface
│   ├── HourlyPricingStrategy.java  # Hourly rate with 1-hour min & ceiling rounding
│   └── FlatPricingStrategy.java    # Fixed flat rate per vehicle type
├── service/                        # Core orchestration & payment services
│   ├── ParkingLotService.java      # Thread-safe central coordinator
│   └── PaymentService.java         # Payment record generator
├── gate/                           # Physical gate abstractions
│   ├── EntryGate.java              # Delegates vehicle entry to ParkingLotService
│   └── ExitGate.java               # Delegates exit & payment to ParkingLotService
└── exception/                      # Domain-specific runtime exceptions
    ├── ParkingFullException.java
    └── InvalidTicketException.java
```

### Dependency Direction (Acyclic Layers)

- `enums` & `exception` → zero dependencies on other project packages
- `vehicle` → depends only on `enums`
- `model` → depends on `enums` and `vehicle`
- `strategy` → depends on `enums`, `vehicle`, and `model`
- `service` → depends on `enums`, `exception`, `vehicle`, `model`, and `strategy`
- `gate` → depends on `enums`, `model`, `vehicle`, and `service`
- `Main` → wires everything together

---

## Class Diagram

```mermaid
classDiagram
    direction TB

    class VehicleType {
        <<enumeration>>
        CAR
        BIKE
        BUS
    }

    class SpotStatus {
        <<enumeration>>
        AVAILABLE
        OCCUPIED
        MAINTENANCE
    }

    class TicketStatus {
        <<enumeration>>
        ACTIVE
        PAID
    }

    class PaymentMode {
        <<enumeration>>
        CASH
        CARD
        UPI
    }

    class PaymentStatus {
        <<enumeration>>
        PENDING
        COMPLETED
        FAILED
    }

    class Vehicle {
        <<abstract>>
        -String vehicleNumber
        -VehicleType vehicleType
        +getVehicleNumber() String
        +getVehicleType() VehicleType
    }

    class Car {
        +Car(String vehicleNumber)
    }

    class Bike {
        +Bike(String vehicleNumber)
    }

    class Bus {
        +Bus(String vehicleNumber)
    }

    class ParkingSpot {
        -String spotId
        -VehicleType supportedVehicleType
        -SpotStatus status
        -Vehicle parkedVehicle
        +isAvailable() boolean
        +canFitVehicle(Vehicle) boolean
        +parkVehicle(Vehicle) void
        +removeVehicle() void
        +markUnderMaintenance() void
        +markAvailable() void
    }

    class ParkingFloor {
        -int floorNumber
        -List~ParkingSpot~ parkingSpots
        +addParkingSpot(ParkingSpot) void
        +findAvailableSpot(Vehicle) Optional~ParkingSpot~
        +getAvailableParkingSpots() long
        +getAvailableParkingSpots(VehicleType) long
    }

    class ParkingTicket {
        -String ticketId
        -Vehicle vehicle
        -ParkingSpot parkingSpot
        -int floorNumber
        -LocalDateTime entryTime
        -LocalDateTime exitTime
        -double amount
        -TicketStatus status
        +closeTicket(LocalDateTime, double) void
    }

    class Payment {
        -String paymentId
        -String ticketId
        -double amount
        -PaymentMode paymentMode
        -PaymentStatus status
        -LocalDateTime paymentTime
    }

    class SpotAllocation {
        <<record>>
        +ParkingFloor floor
        +ParkingSpot spot
    }

    class SpotAllocationStrategy {
        <<interface>>
        +allocateSpot(List~ParkingFloor~, Vehicle) Optional~SpotAllocation~
    }

    class NearestSpotStrategy {
        +allocateSpot(List~ParkingFloor~, Vehicle) Optional~SpotAllocation~
    }

    class PricingStrategy {
        <<interface>>
        +calculateFee(ParkingTicket, LocalDateTime) double
    }

    class HourlyPricingStrategy {
        -Map~VehicleType, Double~ hourlyRates
        +calculateFee(ParkingTicket, LocalDateTime) double
    }

    class FlatPricingStrategy {
        -Map~VehicleType, Double~ flatRates
        +calculateFee(ParkingTicket, LocalDateTime) double
    }

    class PaymentService {
        +processPayment(ParkingTicket, double, PaymentMode, LocalDateTime) Payment
    }

    class ParkingLotService {
        -String name
        -List~ParkingFloor~ floors
        -Map~String, ParkingTicket~ activeTickets
        -Map~String, ParkingTicket~ completedTickets
        -Set~String~ parkedVehicleNumbers
        -SpotAllocationStrategy spotAllocationStrategy
        -PricingStrategy pricingStrategy
        -PaymentService paymentService
        -ReentrantLock lock
        +addFloor(ParkingFloor) void
        +parkVehicle(Vehicle) ParkingTicket
        +unparkVehicle(String, PaymentMode) Payment
        +getAvailableSpotsCount() long
        +getAvailableSpotsCount(VehicleType) long
    }

    class EntryGate {
        -String gateId
        -ParkingLotService parkingLotService
        +enter(Vehicle) ParkingTicket
    }

    class ExitGate {
        -String gateId
        -ParkingLotService parkingLotService
        +exit(String, PaymentMode) Payment
    }

    Vehicle <|-- Car
    Vehicle <|-- Bike
    Vehicle <|-- Bus
    Vehicle --> VehicleType

    ParkingFloor "1" *-- "0..*" ParkingSpot : contains
    ParkingSpot --> VehicleType : supports
    ParkingSpot --> SpotStatus
    ParkingSpot o-- "0..1" Vehicle : parks

    ParkingTicket --> Vehicle
    ParkingTicket --> ParkingSpot
    ParkingTicket --> TicketStatus

    Payment --> PaymentMode
    Payment --> PaymentStatus

    SpotAllocationStrategy <|.. NearestSpotStrategy
    SpotAllocationStrategy ..> SpotAllocation : returns

    PricingStrategy <|.. HourlyPricingStrategy
    PricingStrategy <|.. FlatPricingStrategy
    PricingStrategy ..> ParkingTicket : reads

    ParkingLotService "1" *-- "0..*" ParkingFloor : manages
    ParkingLotService "1" *-- "0..*" ParkingTicket : tracks
    ParkingLotService --> SpotAllocationStrategy
    ParkingLotService --> PricingStrategy
    ParkingLotService --> PaymentService
    PaymentService ..> Payment : creates

    EntryGate --> ParkingLotService : delegates
    ExitGate --> ParkingLotService : delegates
```

---

## Class & Package Relationships

| Relationship | Type | Explanation |
|---|---|---|
| `Car`, `Bike`, `Bus` → `Vehicle` | **Inheritance (`extends`)** | Concrete vehicle subclasses pass their fixed `VehicleType` (`CAR`, `BIKE`, `BUS`) to the abstract `Vehicle` superclass. |
| `ParkingFloor` → `ParkingSpot` | **Composition** | A floor owns and manages its list of parking spots and enforces unique `spotId` values per floor. |
| `ParkingSpot` → `Vehicle` | **Aggregation / Association** | A spot temporarily holds a reference to a parked `Vehicle` (`null` when empty). |
| `ParkingLotService` → `ParkingFloor` | **Composition / Management** | The service manages all floors in the parking lot and prevents duplicate floor numbers. |
| `ParkingLotService` → `ParkingTicket` | **Lifecycle Ownership** | Issues `ACTIVE` tickets on entry, stores them in `activeTickets`, and moves them to `completedTickets` once `PAID`. |
| `ParkingTicket` → `Vehicle`, `ParkingSpot` | **Association** | Binds the parked vehicle, assigned spot, floor number, timestamps, and final fee into one receipt record. |
| `ParkingLotService` → `SpotAllocationStrategy` | **Strategy (Composition)** | Delegates spot selection (`NearestSpotStrategy`) so allocation policies can be swapped without modifying `ParkingLotService`. |
| `ParkingLotService` → `PricingStrategy` | **Strategy (Composition)** | Delegates fee computation (`HourlyPricingStrategy` or `FlatPricingStrategy`) without changing exit logic. |
| `EntryGate` / `ExitGate` → `ParkingLotService` | **Delegation / Dependency** | Gates act as thin boundaries forwarding vehicle entry and exit requests to the central service. |
| `PaymentService` → `Payment` | **Creation Dependency** | Generates a `Payment` record with a unique `PAY-...` ID and `COMPLETED` status for each exit transaction. |

---

## End-to-End Flows (Sequence Diagrams)

### 1. Vehicle Entry Flow

```mermaid
sequenceDiagram
    actor Driver
    participant EntryGate
    participant ParkingLotService
    participant SpotAllocationStrategy
    participant ParkingFloor
    participant ParkingSpot

    Driver->>EntryGate: enter(vehicle)
    EntryGate->>ParkingLotService: parkVehicle(vehicle)
    ParkingLotService->>ParkingLotService: check parkedVehicleNumbers
    ParkingLotService->>SpotAllocationStrategy: allocateSpot(floors, vehicle)
    SpotAllocationStrategy->>ParkingFloor: findAvailableSpot(vehicle) (sorted by floorNumber)
    ParkingFloor-->>SpotAllocationStrategy: Optional of ParkingSpot
    SpotAllocationStrategy-->>ParkingLotService: Optional of SpotAllocation
    alt No spot available
        ParkingLotService-->>Driver: throws ParkingFullException
    else Spot found
        ParkingLotService->>ParkingSpot: parkVehicle(vehicle)
        ParkingLotService->>ParkingLotService: create ACTIVE ParkingTicket (TKT-...)
        ParkingLotService-->>EntryGate: ParkingTicket
        EntryGate-->>Driver: ParkingTicket
    end
```

### 2. Vehicle Exit & Payment Flow

```mermaid
sequenceDiagram
    actor Driver
    participant ExitGate
    participant ParkingLotService
    participant PricingStrategy
    participant PaymentService
    participant ParkingSpot
    participant ParkingTicket

    Driver->>ExitGate: exit(ticketId, paymentMode)
    ExitGate->>ParkingLotService: unparkVehicle(ticketId, paymentMode)
    alt Ticket missing or already closed
        ParkingLotService-->>Driver: throws InvalidTicketException
    else Active ticket found
        ParkingLotService->>PricingStrategy: calculateFee(ticket, exitTime)
        PricingStrategy-->>ParkingLotService: fee
        ParkingLotService->>PaymentService: processPayment(ticket, fee, paymentMode, exitTime)
        PaymentService-->>ParkingLotService: Payment (COMPLETED)
        ParkingLotService->>ParkingSpot: removeVehicle()
        ParkingLotService->>ParkingTicket: closeTicket(exitTime, fee)
        ParkingLotService->>ParkingLotService: move ticket to completedTickets & free vehicleNumber
        ParkingLotService-->>ExitGate: Payment
        ExitGate-->>Driver: Payment
    end
```

---

## Design Patterns & SOLID Principles

- **Strategy Pattern**:
  - `SpotAllocationStrategy` decouples *how* a spot is chosen (`NearestSpotStrategy`) from `ParkingLotService`.
  - `PricingStrategy` decouples *how* fees are computed (`HourlyPricingStrategy`, `FlatPricingStrategy`) from exit handling.
- **Facade / Coordinator**:
  - `ParkingLotService` coordinates floors, strategies, ticket registries, and payment processing behind a single cohesive API.
- **Single Responsibility Principle (SRP)**:
  - Models only hold state/invariants, strategies only compute allocation/pricing, gates handle entry/exit boundaries, and services orchestrate workflows.
- **Open/Closed Principle (OCP)**:
  - New vehicle types (extending `Vehicle`), pricing models (implementing `PricingStrategy`), or allocation rules (implementing `SpotAllocationStrategy`) can be added without modifying `ParkingLotService` or gate classes.

---

## Concurrency & Thread Safety

- **`ParkingLotService`** uses a `ReentrantLock` around floor registration, `parkVehicle(...)`, `unparkVehicle(...)`, and availability/count queries. This guarantees that finding a spot, occupying it, and issuing a ticket happen atomically—preventing two concurrent entries from claiming the same spot.
- **`ParkingSpot`** methods (`isAvailable`, `canFitVehicle`, `parkVehicle`, `removeVehicle`, `markUnderMaintenance`, `markAvailable`, `getStatus`, `getParkedVehicle`) are `synchronized` to protect spot state transitions even if accessed directly.

---

## Edge Cases & Validation Rules

### Input & Structural Invariants
- **Blank or null identifiers**: `Vehicle` (`vehicleNumber`), `ParkingSpot` (`spotId`), `ParkingTicket` (`ticketId`), `ParkingLotService` (`name`), `EntryGate`/`ExitGate` (`gateId`) reject `null` or blank strings with `IllegalArgumentException`.
- **Negative floor number**: `ParkingFloor` rejects `floorNumber < 0`.
- **Duplicate spot ID on a floor**: `ParkingFloor.addParkingSpot` throws `IllegalArgumentException` if a spot with the same `spotId` already exists on that floor.
- **Duplicate floor number in lot**: `ParkingLotService.addFloor` throws `IllegalArgumentException` if the same `floorNumber` is added twice.
- **Unmodifiable spot/floor views**: `ParkingFloor.getParkingSpots()` and `ParkingLotService.getFloors()` return unmodifiable lists to prevent external mutation.

### Parking & Allocation Edge Cases
- **Lot full / no compatible spot**: If no `AVAILABLE` spot matches `vehicle.getVehicleType()`, `ParkingLotService.parkVehicle` throws `ParkingFullException`.
- **Double-parking the same vehicle**: `ParkingLotService` tracks `parkedVehicleNumbers` and throws `IllegalStateException` if a vehicle with an active ticket tries to park again before exiting.
- **Spot under maintenance**: Spots marked via `ParkingSpot.markUnderMaintenance()` have `SpotStatus.MAINTENANCE`, so `isAvailable()` returns `false` and they are skipped during allocation.
- **Maintenance state guards**: Calling `markUnderMaintenance()` or `markAvailable()` on an `OCCUPIED` spot throws `IllegalStateException`.
- **Removing from an empty spot**: Calling `ParkingSpot.removeVehicle()` when status is not `OCCUPIED` throws `IllegalStateException`.
- **Out-of-order floor registration**: `NearestSpotStrategy` explicitly sorts floors by `floorNumber` ascending rather than relying on insertion order.

### Exit, Ticket & Pricing Edge Cases
- **Invalid or reused ticket**: Passing a `null`, blank, nonexistent, or already-paid `ticketId` to `unparkVehicle` throws `InvalidTicketException`.
- **Double-closing a ticket**: `ParkingTicket.closeTicket` throws `IllegalStateException` if the ticket status is already `PAID`.
- **Invalid timestamps**: `ParkingTicket.closeTicket` and pricing strategies reject `exitTime` that is `null` or earlier than `entryTime` (`IllegalArgumentException`).
- **Minimum & partial-hour billing (`HourlyPricingStrategy`)**:
  - Default rates: `BIKE = 20.0/hr`, `CAR = 50.0/hr`, `BUS = 100.0/hr`.
  - Any stay under 1 hour (including 0 minutes) is billed for a minimum of **1 hour** (`Math.max(1L, (long) Math.ceil(minutes / 60.0))`).
  - Partial hours round up to the next whole hour (e.g., 2 hours 15 minutes → 3 billable hours).
- **Flat-rate billing (`FlatPricingStrategy`)**:
  - Default rates: `BIKE = 30.0`, `CAR = 80.0`, `BUS = 150.0`, independent of stay duration.
- **Missing vehicle rate configuration**: Custom rate maps missing a `VehicleType` throw `IllegalStateException` when calculating fees for that type.

---

## How to Compile and Run

From the parent `src` directory (the root of the `lowleveldesgine` package):

```powershell
# Compile all files into an out/ directory
javac -d out (Get-ChildItem -Path lowleveldesgine\parking -Recurse -Filter *.java | ForEach-Object { $_.FullName })

# Run the demo
java -cp out lowleveldesgine.parking.Main
```

### Sample Output (`Main.java`)

```text
=== Central City Parking ===
Total available spots: 5 | CAR=2, BIKE=2, BUS=1

--- Tickets Issued ---
ParkingTicket{ticketId='TKT-03185783', vehicle=CAR(UP14AB1234), floor=1, spot=F1-C1, status=ACTIVE}
ParkingTicket{ticketId='TKT-8740BB10', vehicle=CAR(UP18FE5664), floor=2, spot=F2-C1, status=ACTIVE}
ParkingTicket{ticketId='TKT-CDE0C774', vehicle=BIKE(UP14XY5678), floor=1, spot=F1-B1, status=ACTIVE}
ParkingTicket{ticketId='TKT-AE3471BB', vehicle=BUS(DL01BUS001), floor=1, spot=F1-BUS1, status=ACTIVE}

--- After Parking ---
Total available spots: 1 | CAR=0, BIKE=1, BUS=0

Expected full lot error: No available spot for vehicle type: CAR

--- Exit & Payment ---
Payment{paymentId='PAY-2392D583', ticketId='TKT-03185783', amount=150.0, mode=UPI, status=COMPLETED}
Payment{paymentId='PAY-93E0BB8A', ticketId='TKT-CDE0C774', amount=20.0, mode=CARD, status=COMPLETED}

Expected invalid ticket error: Active ticket not found: TKT-03185783

--- Final Availability ---
Total available spots: 3 | CAR=1, BIKE=2, BUS=0
Active tickets remaining: 2
```
