# Q5 – Apply `static` Members and Object Life Cycle (4 Marks)

## 1. Class-Level (`static`) vs Instance-Level Information
- **Static members:** `nextTokenSequence` (`int`), `totalRegisteredCount` (`int`), and `resetDailyTokens()` belong to the class (`TokenPatient`), not individual patients, because token numbering and total headcount are shared across all patients.
- **Instance members:** `tokenNumber` and `name` belong to each `Patient` object.

## 2. Multi-Branch Limitations
If two health-centre branches operate simultaneously:
1. **Separate JVMs:** Each branch has its own JVM and its own `static` variables, so both branches will issue duplicate tokens (`#1`, `#2`, ...) and maintain fragmented counts.
2. **Shared JVM (Multi-tenant):** A single `static nextTokenSequence` would mix Branch A and Branch B tokens together, and `nextTokenSequence++` is not thread-safe without synchronization (`AtomicInteger`).
**Solution:** Replace `static` counters with an instance-level `BranchContext` / `TokenGenerator` per branch, backed by a database sequence or `AtomicInteger`.

## 3. Object References, Lifetime & Garbage Collection (GC)
- **Creation:** `new TokenPatient("Arun")` allocates the object on the Heap and stores a reference in stack variable `p1`.
- **Lifetime:** The object stays alive as long as it is reachable from a GC Root (active stack frame, static field, etc.).
- **GC Eligibility:** When `p1 = null;` or `p2 = new TokenPatient(...)` overwrites the last reference, the old object becomes unreachable and eligible for Garbage Collection. Static fields themselves live until the classloader unloads.
