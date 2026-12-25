# MediTrack — Clinic & Appointment Management System

A pure Core Java console application for managing clinic doctors, patients, appointments, billing, analytics, and CSV persistence.

## Features
- **Doctor & Patient CRUD:** Register, view, update, delete, and dynamically search doctors and patients.
- **Appointment Lifecycle:** Book, view, and cancel appointments with `AppointmentStatus` (`CONFIRMED`, `PENDING`, `CANCELLED`) and slot conflict prevention.
- **Billing & Immutability:** Generate `STANDARD`, `EMERGENCY` (+25% surcharge), and `FOLLOW_UP` (-20% discount) bills with 18% GST (`Constants.TAX_RATE`), producing immutable `BillSummary` records.
- **OOP & Design Patterns:**
  - Inheritance (`MedicalEntity` → `Person` → `Doctor` / `Patient`)
  - Method overloading (`PatientService.searchPatient`) & overriding (`Bill.generateBill`)
  - Deep cloning via `Cloneable` on `Patient` and `Appointment`
  - Singleton (`IdGenerator` + `AtomicInteger`), Factory (`Bill.create`), Strategy (`BillingStrategy`), and Observer (appointment reminders)
- **Java Streams & Lambdas:** Filter doctors by specialization, compute average consultation fee, and group appointment counts per doctor.
- **Rule-Based AIHelper:** Recommends doctor specialization from symptom keywords and suggests unbooked time slots.
- **CSV Persistence:** Save and load doctors, patients, and appointments using `try-with-resources` and `String.split(",")`, with `--loadData` CLI flag support.

## Project Structure
```text
src/main/java/com/airtribe/meditrack/
├── Main.java
├── constants/Constants.java
├── entity/
│   ├── Appointment.java
│   ├── AppointmentStatus.java
│   ├── Bill.java
│   ├── BillSummary.java
│   ├── Doctor.java
│   ├── MedicalEntity.java
│   ├── Patient.java
│   ├── Person.java
│   └── Specialization.java
├── exception/
│   ├── AppointmentNotFoundException.java
│   └── InvalidDataException.java
├── interfaces/
│   ├── Payable.java
│   └── Searchable.java
├── service/
│   ├── AppointmentService.java
│   ├── DoctorService.java
│   └── PatientService.java
├── test/
│   └── TestRunner.java
└── util/
    ├── AIHelper.java
    ├── CSVUtil.java
    ├── DataStore.java
    ├── DateUtil.java
    ├── IdGenerator.java
    └── Validator.java

docs/
├── Design_Decisions.md
├── JVM_Report.md
└── Setup_Instructions.md
```

## Compile & Run

### Compile (Windows PowerShell)
```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
$files = Get-ChildItem -Path src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
```

### Run Console App
```powershell
java -cp out com.airtribe.meditrack.Main
```

### Run Console App with Persisted CSV Data
```powershell
java -cp out com.airtribe.meditrack.Main --loadData
```

### Run Manual Test Suite
```powershell
java -cp out com.airtribe.meditrack.test.TestRunner
```

## Sample `TestRunner` Output
```text
====================================================
       MediTrack - Manual TestRunner Suite
====================================================
[PASS] 1. Singleton IdGenerator
[PASS] 2. Doctor & Patient CRUD + Overloaded Search
[PASS] 3. Validation & Custom Exceptions
[PASS] 4. Deep Cloning vs Shallow Cloning
[PASS] 5. Immutable BillSummary
[PASS] 6. Appointments, Factory/Strategy Billing & Polymorphism
[PASS] 7. CSV Save & Load Persistence
[PASS] 8. Java Streams Analytics
[PASS] 9. AIHelper Recommendations & Slot Suggestions
====================================================
SUMMARY: 9 passed, 0 failed (Total: 9)
====================================================
```

## Documentation
- [Setup Instructions](docs/Setup_Instructions.md)
- [Design Decisions](docs/Design_Decisions.md)
- [JVM Report](docs/JVM_Report.md)
