# Q3 – Develop the Decision and Iteration Logic (4 Marks)

## 1. SIMATS-Standard Algorithmic Pseudocode

### (a) Algorithm: `ALLOCATE_NEXT_SLOT(slots, isBooked, preferredIndex)`
```text
ALGORITHM ALLOCATE_NEXT_SLOT(slots[0..n-1], isBooked[0..n-1], preferredIndex)
INPUT:
    slots           : array of time-slot strings of size n
    isBooked        : boolean array of size n (true if booked)
    preferredIndex  : starting slot index (>= 0)
OUTPUT:
    allocatedIndex  : index of allocated slot, or -1 if no slot available

BEGIN
    IF slots IS NULL OR n = 0 THEN
        RETURN -1
    END IF

    IF preferredIndex < 0 THEN
        SET start <- 0
    ELSE
        SET start <- preferredIndex
    END IF

    FOR i <- start TO n - 1 DO
        IF isBooked[i] = FALSE THEN
            SET isBooked[i] <- TRUE
            RETURN i
        END IF
    END FOR

    // No slot available from preferredIndex to end of day
    RETURN -1
END
```

### (b) Algorithm: `SELECT_NEXT_PATIENT(queue, count)`
```text
ALGORITHM SELECT_NEXT_PATIENT(queue[0..count-1], count)
INPUT:
    queue   : array of PatientQueueEntry records
    count   : number of entries in queue
OUTPUT:
    best    : next PatientQueueEntry to serve, or NULL if queue empty

BEGIN
    IF queue IS NULL OR count = 0 THEN
        RETURN NULL
    END IF

    SET best <- NULL
    SET bestPriority <- INFINITY

    FOR i <- 0 TO count - 1 DO
        IF queue[i] IS NULL OR queue[i].served = TRUE THEN
            CONTINUE
        END IF

        SWITCH (queue[i].category)
            CASE "EMERGENCY":
                SET p <- 1
            CASE "APPOINTMENT":
                IF queue[i].age >= 60 THEN SET p <- 2 ELSE SET p <- 3 END IF
            CASE "WALK_IN":
                IF queue[i].age >= 60 THEN SET p <- 2 ELSE SET p <- 4 END IF
            DEFAULT:
                SET p <- 4
        END SWITCH

        IF p < bestPriority THEN
            SET bestPriority <- p
            SET best <- queue[i]
            IF bestPriority = 1 THEN
                BREAK   // Emergency is highest priority; no need to scan further
            END IF
        END IF
    END FOR

    IF best IS NOT NULL THEN
        SET best.served <- TRUE
    END IF
    RETURN best
END
```

---

## 2. Decision, Loop & Boundary-Case Reasoning
- **`if–else` vs `switch`:** `switch` cleanly dispatches on discrete patient categories (`EMERGENCY`, `APPOINTMENT`, `WALK_IN`), while `if–else` evaluates continuous/threshold conditions (`age >= 60`, `isBooked[i] == false`).
- **`continue`:** Skips `null` slots or already-served patients without nesting the remaining loop body.
- **`break`:** Immediately exits the queue scan when an `EMERGENCY` (`priority == 1`) is found, saving unnecessary comparisons.
- **`return`:** Used for early exit on invalid/empty inputs (`-1` or `null`) and immediate return once a free slot is allocated.
- **Boundary Conditions:**
  - Empty or `null` arrays -> returns `-1` / `null` safely.
  - `preferredIndex < 0` -> clamped to `0`.
  - All slots booked -> loop terminates after `n - 1` and returns `-1` (caller places patient on waitlist or suggests next day).
