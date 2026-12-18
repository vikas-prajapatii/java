# Parking Lot LLD — 50-Minute Interview Playbook

A practical, time-boxed guide to solving and explaining this **Parking Lot Low-Level Design** in a **50-minute interview**.

> **Key Interview Mindset:** You do **not** write or explain all 26 Java files one by one in 50 minutes. Most files in this repo are 4–10 lines each (5 enums, 2 exceptions, 3 vehicle subclasses, 2 thin gates). In an interview, compress them into **5 logical blocks** and spend coding time only on the **high-signal** classes.

---

## Compressing 26 Files into 5 Interview Blocks

| Block | Files in This Repo | Interview Time | How to Present It |
|---|---|---|---|
| **1. Enums & Exceptions** | `VehicleType`, `SpotStatus`, `TicketStatus`, `PaymentMode`, `PaymentStatus`, `ParkingFullException`, `InvalidTicketException` | **~1 min** | State them briefly or annotate them inside models rather than spending separate slides on each file. |
| **2. Vehicle Hierarchy** | `Vehicle`, `Car`, `Bike`, `Bus` | **~2 min** | Write `abstract class Vehicle` and mention `Car`, `Bike`, `Bus` fix their `VehicleType` via `super(...)`. |
| **3. Core Models** | `ParkingSpot`, `ParkingFloor`, `ParkingTicket`, `Payment` | **~8 min** | Focus on invariants (`canFitVehicle`, `parkVehicle`, `removeVehicle`, `findAvailableSpot`, `closeTicket`). |
| **4. Pluggable Strategies** | `SpotAllocationStrategy`, `NearestSpotStrategy`, `SpotAllocation`, `PricingStrategy`, `HourlyPricingStrategy`, `FlatPricingStrategy` | **~8 min** | Write the 2 interfaces + 1 concrete implementation each (`NearestSpotStrategy`, `HourlyPricingStrategy`); mention `FlatPricingStrategy` verbally for extensibility. |
| **5. Service & Gates** | `ParkingLotService`, `PaymentService`, `EntryGate`, `ExitGate` | **~12 min** | Code `ParkingLotService` (`parkVehicle`, `unparkVehicle`, `ReentrantLock`) and describe `EntryGate`/`ExitGate`/`PaymentService` as thin collaborators. |

*(Use `Main.java` as your final 5-minute end-to-end dry run.)*

---

## Exact 50-Minute Interview Script

### 1. 0–5 min — Requirements & Scope (Verbal + 4 Bullet Points)
Lock down scope before drawing any boxes:
- **Vehicle & Spot Types:** `CAR`, `BIKE`, `BUS` with **strict 1:1 matching** (`CAR` cannot park in a `BUS` spot).
- **Multi-Floor Structure:** One parking lot with multiple floors (`ParkingFloor`), each holding typed spots (`ParkingSpot`).
- **Entry & Exit Flow:** Entry gate issues an `ACTIVE` `ParkingTicket`; exit gate calculates fee (`HourlyPricingStrategy` or `FlatPricingStrategy`), records `Payment` (`CASH`, `CARD`, `UPI`), frees the spot, and marks the ticket `PAID`.
- **Non-Functional Requirements:** Thread-safety on concurrent gate entries/exits (`ReentrantLock`), pluggable allocation/pricing strategies, and spot maintenance support (`SpotStatus.MAINTENANCE`).
- **Explicitly Out of Scope:** Database persistence, REST controllers, license-plate OCR, advance reservations, and live third-party payment gateway integration.

---

### 2. 5–13 min — Compact Class Diagram (Draw Only 7 Boxes)
Draw these **7 core boxes** (`ParkingLotService`, `ParkingFloor`, `ParkingSpot`, `Vehicle`, `ParkingTicket`, `SpotAllocationStrategy`, `PricingStrategy`). Group enums as fields/annotations inside boxes, and mention `EntryGate`, `ExitGate`, and `PaymentService` as thin boundary/helper arrows on the side.

```mermaid
classDiagram
    direction TB

    class ParkingLotService {
        -List~ParkingFloor~ floors
        -Map~String, ParkingTicket~ activeTickets
        -Set~String~ parkedVehicleNumbers
        -SpotAllocationStrategy spotAllocationStrategy
        -PricingStrategy pricingStrategy
        -ReentrantLock lock
        +parkVehicle(Vehicle) ParkingTicket
        +unparkVehicle(String, PaymentMode) Payment
    }

    class ParkingFloor {
        -int floorNumber
        -List~ParkingSpot~ parkingSpots
        +addParkingSpot(ParkingSpot) void
        +findAvailableSpot(Vehicle) Optional~ParkingSpot~
        +getAvailableParkingSpots(VehicleType) long
    }

    class ParkingSpot {
        -String spotId
        -VehicleType supportedVehicleType
        -SpotStatus status
        -Vehicle parkedVehicle
        +canFitVehicle(Vehicle) boolean
        +parkVehicle(Vehicle) void
        +removeVehicle() void
        +markUnderMaintenance() void
    }

    class Vehicle {
        <<abstract>>
        -String vehicleNumber
        -VehicleType vehicleType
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

    class SpotAllocationStrategy {
        <<interface>>
        +allocateSpot(List~ParkingFloor~, Vehicle) Optional~SpotAllocation~
    }

    class PricingStrategy {
        <<interface>>
        +calculateFee(ParkingTicket, LocalDateTime) double
    }

    ParkingLotService "1" *-- "0..*" ParkingFloor : manages
    ParkingFloor "1" *-- "0..*" ParkingSpot : owns
    ParkingSpot o-- "0..1" Vehicle : parks
    ParkingLotService "1" *-- "0..*" ParkingTicket : tracks
    ParkingTicket --> Vehicle
    ParkingTicket --> ParkingSpot
    ParkingLotService --> SpotAllocationStrategy : delegates allocation
    ParkingLotService --> PricingStrategy : delegates billing
```

*(Side collaborators to mention verbally or draw as light arrows: `EntryGate` / `ExitGate` → `ParkingLotService`; `ParkingLotService` → `PaymentService` → `Payment`.)*

---

### 3. 13–18 min — Explain Relationships & "Why" (Before Coding)
Explain the reasoning behind each design choice before writing code:
- **Composition (`ParkingFloor` → `ParkingSpot`):** Spots belong to a floor's lifecycle; `ParkingFloor` guards against duplicate `spotId`s and exposes an unmodifiable view (`Collections.unmodifiableList`).
- **Aggregation (`ParkingSpot` → `Vehicle`):** A spot temporarily references a parked `Vehicle` (`null` when empty), without owning the vehicle's lifecycle.
- **Strategy Pattern (`SpotAllocationStrategy` & `PricingStrategy`):** Isolates *which spot to pick* (`NearestSpotStrategy`) and *how to bill* (`HourlyPricingStrategy`, `FlatPricingStrategy`) from `ParkingLotService` (Open/Closed Principle).
- **Thin Gate Delegation (`EntryGate` / `ExitGate` → `ParkingLotService`):** Gates handle physical entry/exit boundaries while centralizing locking, ticket maps, and validation in `ParkingLotService`—avoiding duplicate concurrency logic across multiple gates.
- **Acyclic Package Layering:** `enums` & `exception` → `vehicle` → `model` → `strategy` → `service` → `gate`, ensuring models never depend on services.

---

### 4. 18–38 min — High-Signal Implementation (Write Only ~6 Core Classes)
> **Pro Tip:** Skip writing trivial getters, setters, and `toString()`—tell the interviewer: *"I'll assume standard getters and constructors so we can focus on the core logic."*

Focus your coding time in this exact order:
1. **Enums & `Vehicle` (~2 min):**
   - `VehicleType` (`CAR`, `BIKE`, `BUS`) and `SpotStatus` (`AVAILABLE`, `OCCUPIED`, `MAINTENANCE`).
   - `abstract class Vehicle` validating non-blank `vehicleNumber` and non-null `vehicleType`.
2. **`ParkingSpot` & `ParkingFloor` (~5 min):**
   - `ParkingSpot`: `canFitVehicle(vehicle)`, `synchronized parkVehicle(vehicle)`, `synchronized removeVehicle()`, `markUnderMaintenance()`.
   - `ParkingFloor`: `addParkingSpot` (duplicate `spotId` guard) and `findAvailableSpot(vehicle)`.
3. **Strategies (~5 min):**
   - `SpotAllocationStrategy` + `NearestSpotStrategy` (sorts floors by `floorNumber` ascending and returns `Optional<SpotAllocation>`).
   - `PricingStrategy` + `HourlyPricingStrategy` (minimum 1 hour, `Math.ceil(minutes / 60.0)`).
4. **`ParkingLotService` (~8 min):**
   - `parkVehicle(vehicle, entryTime)`: acquires `ReentrantLock`, checks `parkedVehicleNumbers`, allocates spot, calls `spot.parkVehicle(vehicle)`, creates `ACTIVE` `ParkingTicket` (`TKT-...`).
   - `unparkVehicle(ticketId, paymentMode, exitTime)`: acquires `ReentrantLock`, validates active ticket, calculates fee via `PricingStrategy`, processes `Payment` via `PaymentService`, frees spot, closes ticket, and updates active/completed maps.

---

### 5. 38–50 min — Dry Run, Concurrency & Edge Cases

#### End-to-End Dry Run (from `Main.java`)
1. **Setup:** 2 floors (`Floor 1`: `F1-C1`, `F1-B1`, `F1-BUS1`; `Floor 2`: `F2-C1`, `F2-B1`) → total `5` available spots (`CAR=2, BIKE=2, BUS=1`).
2. **Entry (`parkVehicle`):**
   - `car1` (`UP14AB1234`) enters at `10:00` → `NearestSpotStrategy` picks `Floor 1` (`F1-C1`), issues `ACTIVE` ticket `TKT-...`.
   - `car2`, `bike1`, `bus1` enter → `4` spots occupied, `1` `BIKE` spot left (`F2-B1`).
3. **Exit (`unparkVehicle`):**
   - `car1` exits after **2h 15m** via `UPI` → `HourlyPricingStrategy` rounds up to **3 hours** × `50.0/hr` = **`150.0`**, creates `COMPLETED` `Payment`, frees `F1-C1`, marks ticket `PAID`.
   - `bike1` exits after **45m** via `CARD` → minimum **1 hour** × `20.0/hr` = **`20.0`**.

#### Concurrency & Edge Cases to Call Out
- **Thread-safe allocation & exit:** `ReentrantLock` in `ParkingLotService` ensures spot lookup, `spot.parkVehicle()`, and `activeTickets` insertion are atomic across concurrent `EntryGate`s; `ParkingSpot` methods are also `synchronized`.
- **Full lot (`ParkingFullException`):** Attempting to park a 3rd `CAR` when `CAR=0` throws `ParkingFullException`.
- **Double-parking prevention:** `parkedVehicleNumbers` (`Set<String>`) rejects a vehicle number that already has an `ACTIVE` ticket (`IllegalStateException`).
- **Invalid or reused ticket (`InvalidTicketException`):** Re-submitting an already-`PAID` ticket or unknown `ticketId` throws `InvalidTicketException`.
- **Spot maintenance:** `markUnderMaintenance()` sets `SpotStatus.MAINTENANCE` (blocked if `OCCUPIED`), so `isAvailable()` returns `false` and allocation skips it.
- **Timestamp & rate validation:** Rejects `exitTime` before `entryTime`, negative `floorNumber`, duplicate `spotId`/`floorNumber`, and missing vehicle-type rates.

---

## How to Compile & Run

From the parent `src` directory:

```powershell
javac -d out (Get-ChildItem -Path lowleveldesgine\parking -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out lowleveldesgine.parking.Main
```
