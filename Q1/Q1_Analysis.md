# Q1 – Analyse the Problem and Identify Objects (4 Marks)

## 1. System Overview
**Scenario:** Community Health-Centre Appointment and Queue Management System (`CSA0901 – CO1`).  
The system manages walk-in patients, scheduled appointment patients, and emergency cases; assigns unique tokens; tracks doctor schedules and consultation fees; applies priority rules for senior citizens and emergencies; computes bills; and generates a daily summary.

---

## 2. Inputs and Outputs

### Inputs
| Category | Input Data | Source |
|---|---|---|
| Patient Registration | Patient ID, Name, Age, Contact Number, Category (`WALK_IN`, `APPOINTMENT`, `EMERGENCY`), Senior Citizen status | Reception Desk / Kiosk |
| Doctor Setup | Doctor ID, Name, Specialisation, Base Consultation Fee, Available Time Slots | Admin / Schedule |
| Appointment Booking | Patient ID, Doctor ID, Requested Date & Time Slot | Reception / Patient |
| Billing & Payment | Appointment/Visit ID, Discount/Subsidy eligibility, Payment Status | Billing Counter |

### Outputs
| Category | Output Data | Destination |
|---|---|---|
| Token Slip | Unique Token Number, Patient Name, Priority Level, Assigned Doctor, Slot | Patient / Display Screen |
| Queue Display | Ordered Waiting Queue (Emergency -> Senior -> Appointment -> Walk-in) | Waiting Area Monitor |
| Bill Receipt | Patient & Doctor Details, Base Fee, Priority/Discount Adjustments, Total Fee, Payment Status | Patient / Accounts |
| Daily Summary | Total Patients Served, Category Breakdown, Emergency Count, Total Revenue Collected | Health-Centre Admin |

---

## 3. Candidate Classes, Attributes, Operations, and Responsibilities

Distinguishing **Entities** (nouns/domain objects with identity & lifecycle), **Attributes** (data properties), and **Operations** (behaviours):

| Candidate Class (Entity) | Key Attributes | Key Operations | Responsibility & Justification |
|---|---|---|---|
| `Patient` (and subclasses `WalkInPatient`, `AppointmentPatient`, `EmergencyPatient`) | `patientId`, `name`, `age`, `phone`, `tokenNumber` | `calculatePriority()`, `calculateFee()`, `getDetails()` | Represents a person receiving care. Required to encapsulate patient identity, age-based senior status, and category-specific priority/fee rules. |
| `Doctor` | `doctorId`, `name`, `specialisation`, `consultationFee`, `slots[]` | `isSlotAvailable()`, `bookSlot()`, `getAvailableSlots()` | Represents a medical practitioner and their schedule. Required to isolate doctor availability and specialisation fees from patient data. |
| `Appointment` | `appointmentId`, `patient`, `doctor`, `dateTime`, `status` | `confirm()`, `cancel()`, `reschedule()` | Links a `Patient` to a `Doctor` at a specific time slot. Required to prevent double-booking and track consultation state. |
| `Token` / `QueueManager` | `nextTokenNumber`, `waitingQueue[]` | `issueToken()`, `enqueue()`, `dequeueNext()` | Manages sequential token generation and priority-based patient ordering. Required so queue policy is centralised and decoupled from `Patient`. |
| `Bill` | `billId`, `patient`, `doctor`, `baseFee`, `discount`, `finalAmount`, `paid` | `computeTotal()`, `markPaid()`, `printReceipt()` | Encapsulates financial calculation and payment tracking. Required to keep billing/tax/subsidy rules independent of clinical scheduling. |
| `HealthCentreService` | `patients[]`, `doctors[]`, `appointments[]`, `bills[]` | `registerPatient()`, `allocateAppointment()`, `generateDailySummary()` | Coordinates workflows across entities and produces the daily summary report. Required as the application service/controller layer. |

---

## 4. Business Rules & Assumptions

### Business Rules
1. **Priority Ordering:** Emergency patients have the highest priority (`Priority 1`), followed by Senior Citizens aged `>= 60` (`Priority 2`), Scheduled Appointment patients (`Priority 3`), and regular Walk-in patients (`Priority 4`).
2. **Token Allocation:** Every registered visit receives a strictly increasing, unique token number for the day.
3. **Appointment Conflict Rule:** A doctor cannot have two active (`BOOKED`) appointments in the same date and time slot.
4. **Billing Rule:** Consultation fee is based on the doctor's base fee, adjusted by patient category (e.g., emergency surcharge or senior/subsidy discount).

### Assumptions
1. **Token Uniqueness:** Tokens are unique per day per branch (`T-001`, `T-002`, ...) and reset at the start of a new operational day.
2. **Appointment Conflicts:** If a requested slot is already booked for the chosen doctor, the system offers the next available slot for that doctor or rejects the booking if the day is full.
3. **Emergency Handling:** Emergency patients bypass slot availability checks and are placed at the front of the active queue immediately, even if all regular slots are full.
4. **Single-Branch Scope (Initial):** The core prototype assumes one health-centre branch running in a single JVM instance (multi-branch implications are analysed in Q5).
