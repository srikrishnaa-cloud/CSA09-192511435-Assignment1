# Q2 – Select Data Types and Represent the Data (4 Marks)

## 1. Java Data Type Selection & Justification

| Field | Chosen Java Type | Justification |
|---|---|---|
| Patient ID | `String` | Alphanumeric format (e.g., `P-1925-001`), preserves leading zeros, immutable, safe for hashing. |
| Age | `byte` (or `int` for arithmetic) | Human age is `0–120`, fitting `byte` (`-128..127`); `int` is used during input parsing/validation to avoid overflow before range checking. |
| Appointment Date/Time | `java.time.LocalDateTime` | Immutable, ISO-8601 compliant, prevents invalid calendar dates (e.g., Feb 30), and supports clean comparison/formatting. |
| Token Number | `int` | Sequential positive integers (`1, 2, 3...`); `int` supports up to ~2.14 billion tokens, far exceeding daily capacity. |
| Consultation Fee | `long` (in paise) or `BigDecimal` | Avoids IEEE-754 floating-point rounding errors (`0.1 + 0.2 != 0.3`). Storing paise as `long` (`50000L` = Rs. 500.00) is exact and fast. |
| Payment Status | `enum PaymentStatus` (`PENDING`, `PAID`, `PARTIAL`, `WAIVED`) | Compile-time type safety; prevents invalid strings like `"paid "` or `"Unknown"`. |

---

## 2. Jagged-Array Representation
Different doctors work different shift lengths, so a rectangular 2D array wastes memory. A **jagged array** (`String[][] doctorSlots` and `int[][] waitingLists`) allocates exact column sizes per doctor:
- `doctorSlots[0]` (Dr. Ananya): 4 slots `{"09:00", "09:30", "10:00", "10:30"}`
- `doctorSlots[1]` (Dr. Karthik): 2 slots `{"10:00", "11:00"}`
- `doctorSlots[2]` (Dr. Meera): 3 slots `{"09:15", "09:45", "10:15"}`

---

## 3. Input Validation, Type Conversion & Precision/Overflow Risk
- **Input Validation:** String inputs are trimmed and checked for null/empty before `Integer.parseInt()` / `LocalDateTime.parse()`. Age is constrained to `[0, 120]`; fee must be `>= 0`.
- **Type Conversion:** Converting `String` -> `int` uses `Integer.parseInt()`; converting `long` paise -> display Rupees uses `feeInPaise / 100.0` only at the presentation layer.
- **Precision Risk:** Using `double` for currency causes binary representation drift (e.g., `0.1 + 0.2 = 0.30000000000000004`), which accumulates across daily revenue totals. Using `long` paise or `BigDecimal` eliminates this risk.
- **Overflow Risk:** If `byte` is assigned `130` via narrowing cast `(byte) 130`, it wraps to `-126`. Validating in `int` before storing prevents silent wrap-around.
