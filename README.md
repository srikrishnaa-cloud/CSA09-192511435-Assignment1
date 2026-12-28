# CSA0901 – Programming in Java: Assignment 1 (CO1)

## Student Details
- **Student Name:** Srikrishna P
- **Register Number:** 192511435
- **Course:** CSA0901 – Programming in Java (CO1)
- **Scenario:** Community Health-Centre Appointment and Queue Management System
- **GitHub Repository:** https://github.com/srikrishnaa-cloud/CSA09-192511435-Assignment1
- **Target Java Version:** Java 8+ (compatible with JDK 8 / 11 / 17 / 21)

---

## Repository Structure

| Folder / File | Description |
|---|---|
| `CSA09_192511435_Assignment1_Report.md` | Complete assignment report covering Q1–Q10, pseudocode, UML diagrams, test tables, and conclusion |
| `Q1/` | Problem analysis, inputs/outputs, candidate classes, business rules, and assumptions |
| `Q2/` | Java data types, jagged-array representation (`DataRepresentationDemo.java`), sample input |
| `Q3/` | SIMATS-standard pseudocode and decision/iteration logic (`SlotAndQueueLogicDemo.java`) |
| `Q4/` | Class definitions, constructors, `this`, `super`, overloading (`ClassesAndConstructorsDemo.java`) |
| `Q5/` | `static` members, multi-branch limitations, object lifecycle & GC (`StaticAndLifecycleDemo.java`) |
| `Q6/` | Inheritance hierarchy, UML class diagram, `super` trace (`InheritanceHierarchyDemo.java`) |
| `Q7/` | Method overriding, overloading, runtime polymorphism, `final`, `equals()`, `hashCode()` (`PolymorphismAndOverrideDemo.java`) |
| `Q8/` | Abstract class, multiple interfaces, `default`/`static` interface methods (`AbstractionAndInterfacesDemo.java`) |
| `Q9/` | Package structure (`model`, `service`, `app`), access modifiers, validation (`EncapsulationApp.java`) |
| `Q10/` | Integrated prototype with tele-consultation & subsidised fee extension (`HealthCentrePrototype.java`), `test_cases.csv` |

---

## Compilation & Execution Steps (JDK 8+)

### Single-file demos (Q2–Q8, Q10)
```bash
cd Q10
javac HealthCentrePrototype.java
java HealthCentrePrototype
```

### Multi-package demo (Q9)
```bash
cd Q9
javac com/simats/healthcentre/model/*.java com/simats/healthcentre/service/*.java com/simats/healthcentre/app/*.java
java com.simats.healthcentre.app.EncapsulationApp
```
