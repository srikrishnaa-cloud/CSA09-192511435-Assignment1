# Q10 – Integrate, Test and Adapt the System (12 Marks)

## 1. Impact Analysis of New Requirements
**New Requirements:**
1. Support **tele-consultation appointments** (with a meeting link).
2. Support a **subsidised fee** for eligible patients.

**Decision: Extend (Retain Core, Add New Subclass & Policy) rather than Redesign.**
- **Why Retain & Extend:** Because Q6–Q8 designed `Patient` as an extensible hierarchy and `FeePolicy` as a strategy interface, adding `TeleConsultationPatient extends AppointmentPatient` and `SubsidisedFeePolicy implements FeePolicy` requires **zero modifications** to `Doctor`, `WalkInPatient`, `EmergencyPatient`, or the `PriorityQueue` comparator.
- **Affected Classes:** Only `HealthCentrePrototype` adds `registerTeleConsult(...)` and passes `SubsidisedFeePolicy` to `Bill`.

## 2. Test Plan & Expected Results

| Test ID | Type | Scenario / Input | Expected Output | Status |
|---|---|---|---|---|
| TC01 | Normal | Walk-in (`P01`, Arun, age 28) | Token #1, Priority 4, Rs. 500.00 | Designed & Verified |
| TC02 | Boundary | Senior Appointment (`P02`, Lakshmi, age 65, 10:00) | Token #2, Priority 2, Rs. 400.00 (20% senior discount) | Designed & Verified |
| TC03 | Normal | Emergency (`P03`, Vikram, age 40) | Token #3, Priority 1 (served first) | Designed & Verified |
| TC04 | Extension | Tele-Consult (`P04`, Divya, age 32, 10:30, 50% subsidy) | Token #4, Priority 3, Rs. 250.00 | Designed & Verified |
| TC05 | Invalid | Double-booking `10:00` slot (`P05`) | `IllegalStateException` caught | Designed & Verified |
| TC06 | Invalid | Age `150` (`P06`) | `IllegalArgumentException` caught | Designed & Verified |

## 3. Limitations & Future Improvements
1. **In-Memory Storage:** Data is lost on JVM exit; persistence (JDBC / file storage) is needed for production.
2. **Single-Branch Token Counter:** As noted in Q5, multi-branch deployment requires a centralised database sequence or per-branch `AtomicInteger`.
3. **Fee-Policy Composition:** If a senior citizen also qualifies for a subsidy, composing policies (e.g., `CompositeFeePolicy`) would prevent ambiguity over which discount applies first.
