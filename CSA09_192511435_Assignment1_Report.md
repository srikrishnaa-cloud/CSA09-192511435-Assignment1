# SIMATS – PROGRAMMING IN JAVA (CSA0901)
## ASSIGNMENT 1 – CO1: OBJECT-ORIENTED SYSTEM DESIGN AND IMPLEMENTATION

| Field | Details |
|---|---|
| **Student Name** | Srikrishna P |
| **Register Number** | 192511435 |
| **Course Outcome** | CO1 |
| **Total Marks** | 50 |
| **Submission Date** | 28-12-2026 |
| **GitHub Repository Link** | https://github.com/srikrishnaa-cloud/CSA09-192511435-Assignment1 |

---

## Assignment Scenario
**Community Health-Centre Appointment and Queue Management System:**  
A community health centre serves walk-in patients and patients with appointments. Each patient receives a token; doctors have specialisations and consultation fees; senior citizens and emergency cases follow priority rules. The centre needs a Java application to register patients, allocate tokens, manage doctor schedules, calculate bills and generate a daily summary. The design must support new patient categories and fee policies without destabilising tested code.

---

## Q1 – Analyse the Problem and Identify Objects (4 Marks)

### 1.1 Inputs and Outputs
- **Inputs:** Patient registration details (`patientId`, `name`, `age`, `category`, senior status), doctor setup (`doctorId`, `name`, `specialisation`, `consultationFee`, `slots[]`), appointment requests (`patientId`, `doctorId`, `dateTime`), and billing inputs (discount/subsidy eligibility, payment status).
- **Outputs:** Unique token slip, priority-ordered waiting queue display, itemised bill receipt, and daily operational summary (total patients served, category breakdown, total revenue).

### 1.2 Entities vs Attributes vs Operations
- **Entities (Candidate Classes):** `Patient` (`WalkInPatient`, `AppointmentPatient`, `EmergencyPatient`), `Doctor`, `Appointment`, `QueueManager`/`Token`, `Bill`, `HealthCentreService`.
- **Attributes:** `patientId`, `age`, `tokenNumber`, `consultationFee`, `slotTime`, `paymentStatus`.
- **Operations:** `calculatePriority()`, `calculateFee()`, `bookSlot()`, `allocateNextSlot()`, `selectNextPatient()`, `generateDailySummary()`.

### 1.3 Class Responsibilities & Justification
1. **`Patient` (and subclasses):** Encapsulates patient identity, age, and category-specific priority/fee rules.
2. **`Doctor`:** Isolates specialisation, base consultation fee, and available time slots from patient data.
3. **`Appointment`:** Links a `Patient` to a `Doctor` at a specific `LocalDateTime`, preventing double-booking.
4. **`QueueManager`:** Centralises token sequencing and priority ordering so queue policy is decoupled from `Patient`.
5. **`Bill`:** Encapsulates fee calculation, discounts/subsidies, and payment state independently of scheduling.
6. **`HealthCentreService`:** Coordinates registration, booking, billing, and daily summary generation.

### 1.4 Business Rules & Assumptions
- **Priority Order:** `1 = Emergency` > `2 = Senior Citizen (age >= 60)` > `3 = Scheduled Appointment` > `4 = Walk-in`.
- **Token Uniqueness:** Tokens are strictly increasing per day (`1, 2, 3...`) and unique within a branch.
- **Appointment Conflicts:** A doctor cannot hold two active appointments at the same time slot; conflicts offer the next available slot or throw a conflict error.
- **Emergency Handling:** Emergency cases bypass slot checks and are placed at the front of the active queue immediately.

---

## Q2 – Select Data Types and Represent the Data (4 Marks)

### 2.1 Data Type Selection
| Field | Java Type | Justification |
|---|---|---|
| Patient ID | `String` | Alphanumeric, preserves formatting/leading zeros, immutable. |
| Age | `byte` (validated via `int`) | Fits `0–120`; validated in `int` before storing to prevent overflow wrap. |
| Appointment Date/Time | `java.time.LocalDateTime` | Immutable, type-safe calendar handling, easy comparison. |
| Token Number | `int` | Sequential positive integers (`1..2^31-1`), ample for daily volume. |
| Consultation Fee | `long` (paise) / `BigDecimal` | Avoids IEEE-754 floating-point rounding drift (`0.1 + 0.2 != 0.3`). |
| Payment Status | `enum PaymentStatus` | Restricts values to `PENDING`, `PAID`, `PARTIAL`, `WAIVED`. |

### 2.2 Jagged-Array Representation
Doctors have different shift lengths, so a jagged array (`String[][] doctorSlots` and `int[][] waitingLists`) avoids wasted memory:
```java
String[][] doctorSlots = {
    {"09:00", "09:30", "10:00", "10:30"}, // Dr. Ananya (4 slots)
    {"10:00", "11:00"},                   // Dr. Karthik (2 slots)
    {"09:15", "09:45", "10:15"}           // Dr. Meera (3 slots)
};
```
*(Source: `Q2/DataRepresentationDemo.java`)*

### 2.3 Validation, Conversion & Precision/Overflow Risk
- Input strings are trimmed and checked for blank/null before `Integer.parseInt()`.
- **Precision Risk:** `double` introduces binary rounding errors in revenue sums; storing paise in `long` (`50000L` = Rs. 500.00) keeps arithmetic exact.
- **Overflow Risk:** Narrowing `(byte) 130` wraps to `-126`; range-checking `0 <= age <= 120` in `int` prevents silent corruption.

---

## Q3 – Develop the Decision and Iteration Logic (4 Marks)

### 3.1 SIMATS-Standard Pseudocode

#### (a) Allocating the Next Available Appointment Slot
```text
ALGORITHM ALLOCATE_NEXT_SLOT(slots[0..n-1], isBooked[0..n-1], preferredIndex)
INPUT:  slots (String[]), isBooked (boolean[]), preferredIndex (int)
OUTPUT: allocated slot index, or -1 if full
BEGIN
    IF slots IS NULL OR n = 0 THEN RETURN -1 END IF
    IF preferredIndex < 0 THEN SET start <- 0 ELSE SET start <- preferredIndex END IF

    FOR i <- start TO n - 1 DO
        IF isBooked[i] = FALSE THEN
            SET isBooked[i] <- TRUE
            RETURN i
        END IF
    END FOR
    RETURN -1
END
```

#### (b) Selecting the Next Patient from the Waiting Queue
```text
ALGORITHM SELECT_NEXT_PATIENT(queue[0..count-1], count)
INPUT:  queue (array of QueueEntry), count (int)
OUTPUT: next QueueEntry to serve, or NULL
BEGIN
    IF queue IS NULL OR count = 0 THEN RETURN NULL END IF
    SET best <- NULL
    SET bestPriority <- INFINITY

    FOR i <- 0 TO count - 1 DO
        IF queue[i] IS NULL OR queue[i].served = TRUE THEN CONTINUE END IF

        SWITCH (queue[i].category)
            CASE "EMERGENCY":   SET p <- 1
            CASE "APPOINTMENT": IF queue[i].age >= 60 THEN SET p <- 2 ELSE SET p <- 3 END IF
            CASE "WALK_IN":     IF queue[i].age >= 60 THEN SET p <- 2 ELSE SET p <- 4 END IF
            DEFAULT:            SET p <- 4
        END SWITCH

        IF p < bestPriority THEN
            SET bestPriority <- p
            SET best <- queue[i]
            IF bestPriority = 1 THEN BREAK END IF
        END IF
    END FOR

    IF best IS NOT NULL THEN SET best.served <- TRUE END IF
    RETURN best
END
```

### 3.2 Control-Flow Reasoning
- `switch` cleanly maps discrete categories, while `if–else` checks thresholds (`age >= 60`).
- `continue` skips `null` or already-served entries.
- `break` short-circuits once an `EMERGENCY` (`priority == 1`) is found.
- `return` exits early on invalid inputs or immediately upon finding a free slot.
*(Source: `Q3/SlotAndQueueLogicDemo.java`)*

---

## Q4 – Design Classes, Objects and Constructors (4 Marks)

- **`Person` (base)** -> **`Patient`** and **`Doctor`** inherit common `id`, `name`, `age` via `super(id, name, age)`.
- **Constructor Overloading & `this()`:** `Patient(id, name, age, tokenNumber)` chains to `this(id, name, age, "WALK_IN", tokenNumber)` to provide a default walk-in category.
- **`Appointment`** composes a `Patient`, `Doctor`, and `LocalDateTime`; **`Bill`** composes an `Appointment` and `discount`.
- **Invalid State Prevention:** All constructors validate non-blank IDs/names, `0 <= age <= 120`, `fee >= 0`, and non-null references, throwing `IllegalArgumentException` before object construction completes.
*(Source: `Q4/ClassesAndConstructorsDemo.java`)*

---

## Q5 – Apply `static` Members and Object Life Cycle (4 Marks)

- **`static` Members:** `nextTokenSequence` and `totalRegisteredCount` belong to the class (`TokenPatient`), because token numbering and total headcount are shared across all patients.
- **Multi-Branch Limitations:** If two branches run in separate JVMs, each JVM has its own `static` counter causing duplicate tokens (`#1`, `#2`). In a shared JVM, a single `static` counter mixes branches and is unsafe under concurrency. Fix: use a per-branch `TokenGenerator` instance backed by `AtomicInteger` or a database sequence.
- **Object Lifecycle & GC:** Objects are allocated on the Heap and remain alive while reachable from stack/static GC roots. Reassigning `p1 = null;` or overwriting `p2` makes the unreferenced object eligible for Garbage Collection.
*(Source: `Q5/StaticAndLifecycleDemo.java`)*

---

## Q6 – Build an Inheritance Hierarchy (4 Marks)

```mermaid
classDiagram
    class Patient {
        #String patientId
        #String name
        #int age
        +Patient(id, name, age)
        +getCategory() String
    }
    class WalkInPatient {
        -int arrivalOrder
        +getCategory() String
    }
    class AppointmentPatient {
        -String slotTime
        +getCategory() String
    }
    class EmergencyPatient {
        -int severityLevel
        +getCategory() String
    }
    Patient <|-- WalkInPatient
    Patient <|-- AppointmentPatient
    Patient <|-- EmergencyPatient
```

- **Constructor Order:** `Object()` -> `Patient()` (via `super(...)`) -> Subclass constructor.
- **Inheritance vs Composition:** Inheritance models fixed visit types cleanly, whereas composition (`Patient` + `VisitCategory` / `FeePolicy`) is better when a patient's status changes mid-visit (e.g., walk-in escalating to emergency) or when fee policies vary independently.
*(Source: `Q6/InheritanceHierarchyDemo.java`)*

---

## Q7 – Override Behaviour and Use Polymorphism (4 Marks)

- **Overriding & Runtime Polymorphism:** `WalkInPatient`, `AppointmentPatient`, and `EmergencyPatient` override `calculatePriority()` and `calculateFee(double baseFee)`. Iterating over `Patient[]` dispatches to each object's runtime class.
- **Compile-Time Overloading:** `calculateFee(double baseFee)` vs `calculateFee(double baseFee, double extraDiscount)` is resolved at compile time by parameter signature.
- **Dynamic Dispatch Trace:** For `Patient p = new EmergencyPatient(...)`, calling `p.calculatePriority()` inspects the vtable of the actual heap object (`EmergencyPatient`) and returns `1` instead of `Patient`'s default.
- **`@Override`, `final`, `equals()`, `hashCode()`:**
  - `@Override` catches signature typos at compile time.
  - `final getIdentityTag()` prevents subclasses from altering identity formatting.
  - `equals()` & `hashCode()` compare `patientId` so duplicate patient records are detected consistently in collections (`HashSet`, `HashMap`).
*(Source: `Q7/PolymorphismAndOverrideDemo.java`)*

---

## Q8 – Introduce Abstraction and Interfaces (4 Marks)

- **Abstract Class (`AbstractPatient`):** Holds shared fields (`id`, `name`, `baseFee`) and concrete notification logic while requiring subclasses (`EmergencyCase`, `ScheduledCase`) to implement `getPriorityRank()` and `computePayableAmount()`.
- **Interfaces:** `QueueEligible` (with `default String getQueueLabel()` and `static boolean isUrgentRank(int)`), `Payable`, and `Notifiable`.
- **Multiple Interfaces:** `AbstractPatient implements QueueEligible, Payable, Notifiable`, cleanly separating queuing, billing, and messaging contracts.
*(Source: `Q8/AbstractionAndInterfacesDemo.java`)*

---

## Q9 – Apply Encapsulation, Packages and Validation (6 Marks)

- **Package Structure:**
  - `com.simats.healthcentre.model` (`Patient`, `Doctor`)
  - `com.simats.healthcentre.service` (`AppointmentService`)
  - `com.simats.healthcentre.app` (`EncapsulationApp`)
- **Access Modifiers:** Fields are `private` (immutable `patientId`/`doctorId` are `private final`); constructors and validated getters/setters are `public`.
- **Encapsulation Benefit:** Direct field mutation (e.g., `patient.age = -5`, `doctor.consultationFee = -100`) is blocked at compile time, and setters/services enforce invariants before state changes.
*(Source: `Q9/com/simats/healthcentre/...`)*

---

## Q10 – Integrate, Test and Adapt the System (12 Marks)

### 10.1 Integrated Prototype & Extension
The integrated prototype (`Q10/HealthCentrePrototype.java`) combines registration, `PriorityQueue`-based scheduling, conflict-checked slot booking, billing, and daily summary reporting.

### 10.2 Impact Analysis: Tele-Consultation & Subsidised Fee
- **Decision:** **Retain & Extend** (no redesign needed).
- **Justification:** Adding `TeleConsultationPatient extends AppointmentPatient` and `SubsidisedFeePolicy implements FeePolicy` satisfies both new requirements without modifying `Doctor`, `WalkInPatient`, `EmergencyPatient`, or queue ordering logic (Open–Closed Principle).

### 10.3 Test Plan
| Test ID | Type | Input | Expected Result |
|---|---|---|---|
| TC01 | Normal | `WalkIn("P01", "Arun", 28)` | Token #1, Priority 4, Rs. 500.00 |
| TC02 | Boundary | `Appointment("P02", "Lakshmi", 65, 10:00)` | Token #2, Priority 2 (Senior), Rs. 400.00 |
| TC03 | Normal | `Emergency("P03", "Vikram", 40)` | Token #3, Priority 1 (served first) |
| TC04 | Extension | `TeleConsult("P04", "Divya", 32, 10:30, 50% subsidy)` | Token #4, Priority 3, Rs. 250.00 |
| TC05 | Invalid | Double-book `10:00` slot | Throws `IllegalStateException` |
| TC06 | Invalid | `WalkIn("P06", "InvalidAge", 150)` | Throws `IllegalArgumentException` |

---

## Conclusion
The object-oriented design cleanly separates domain entities (`Patient`, `Doctor`), scheduling (`Appointment`, `PriorityQueue`), and billing policies (`FeePolicy`). Using inheritance for patient categories and interfaces for fee/queue contracts allowed tele-consultation and subsidised billing to be added with zero regressions to existing classes. Key limitations include in-memory storage (replaceable with JDBC/DAO persistence) and single-JVM token sequencing (replaceable with a database sequence for multi-branch deployment).
