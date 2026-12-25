# Design Decisions

This document explains the architectural, OOP, and implementation choices made in **MediTrack**.

## 1. Package Naming (`interfaces` vs `interface`)
- `interface` is a reserved keyword in Java and cannot be used as a package identifier.
- Therefore, all contracts (`Searchable`, `Payable`) live under `com.airtribe.meditrack.interfaces`.

## 2. Object-Oriented Design & SOLID Principles
- **Inheritance & Abstraction:** `MedicalEntity` (abstract) defines shared identity (`id`, `createdAt`, `equals`, `hashCode`) and entity-creation tracking, `Person` adds validated personal details via constructor chaining (`this(...)` / `super(...)`), and `Doctor` and `Patient` specialize domain behavior.
- **Encapsulation & Centralized Validation:** All fields are `private`, mutated only through validated setters/constructors backed by `Validator`, throwing `InvalidDataException` on invalid input.
- **Polymorphism:**
  - *Compile-time (Overloading):* `PatientService.searchPatient` is overloaded by query string (`String`), exact age (`int`), and name + age (`String, int`).
  - *Runtime (Overriding & Dynamic Dispatch):* `Bill.generateBill()` is overridden in `EmergencyBill` and `FollowUpBill`, and invoked polymorphically through the `Payable` interface.
- **Interface Default Methods:** `Searchable` provides `containsIgnoreCase(...)` and `Payable` provides `calculateTax(...)` and `formatCurrency(...)` so implementations reuse common logic without boilerplate.

## 3. Deep Copy vs. Shallow Copy (`Cloneable`)
- `Patient` holds a mutable `List<String> medicalHistory`. A shallow copy (`super.clone()`) shares the same list reference, causing mutations in one object to leak into the other.
- `Patient.clone()` and `Appointment.clone()` perform **deep copies** by cloning nested `Patient` objects and copying mutable collections into fresh `ArrayList` instances.

## 4. Immutability (`BillSummary`)
- `BillSummary` is declared `final` with `private final` fields and no setters. Once generated, a bill summary cannot be altered and is inherently thread-safe.

## 5. Design Patterns
- **Singleton (`IdGenerator`):** Thread-safe double-checked locking with `AtomicInteger` counters (`DOC-`, `PAT-`, `APT-`, `BILL-`), plus `syncCounter(...)` when loading CSV data so new IDs never collide.
- **Factory (`Bill.create`):** Encapsulates creation of `STANDARD`, `EMERGENCY`, and `FOLLOW_UP` bills.
- **Strategy (`Bill.BillingStrategy`):** Functional interface calculating base fees cleanly before tax.
- **Observer (`AppointmentService`):** Notifies registered `Consumer<String>` listeners on appointment confirmation and cancellation.

## 6. Persistence & Zero-Dependency Simplicity
- `CSVUtil` uses `try-with-resources` (`BufferedReader` / `BufferedWriter`) and `String.split(",", -1)` to persist doctors, patients, and appointments into `data/*.csv`, keeping the project 100% pure Core Java with no external libraries.
