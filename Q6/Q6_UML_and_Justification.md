# Q6 – Build an Inheritance Hierarchy (4 Marks)

## 1. UML Class Diagram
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
        +WalkInPatient(id, name, age, arrivalOrder)
        +getCategory() String
    }
    class AppointmentPatient {
        -String slotTime
        +AppointmentPatient(id, name, age, slotTime)
        +getCategory() String
    }
    class EmergencyPatient {
        -int severityLevel
        +EmergencyPatient(id, name, age, severityLevel)
        +getCategory() String
    }
    Patient <|-- WalkInPatient
    Patient <|-- AppointmentPatient
    Patient <|-- EmergencyPatient
```

## 2. Constructor Execution Order & `super`
When `new EmergencyPatient(...)` is called, Java executes constructors top-down:
1. `Object()` (implicit root)
2. `Patient(...)` via `super(id, name, age)` — initializes shared identity fields first
3. `EmergencyPatient(...)` body — initializes `severityLevel`.

## 3. Inheritance vs Composition Justification
- **Inheritance (`is-a`)** works well when a visit's category is fixed for that registration (e.g., `EmergencyPatient` *is-a* `Patient`).
- **Composition (`has-a`)** is superior when a patient's category or priority changes dynamically (e.g., a `WalkInPatient` deteriorates into an `EMERGENCY` case without creating a new `Patient` object, or a `FeePolicy` strategy is swapped for senior/subsidised discounts). Thus, a hybrid approach—`Patient` hierarchy or `Patient` + `VisitCategory`/`FeePolicy` composition—prevents class explosion when new categories are added.
