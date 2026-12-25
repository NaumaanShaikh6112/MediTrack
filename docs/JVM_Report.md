# JVM Architecture Report

This report explains how the Java Virtual Machine (JVM) compiles and executes the **MediTrack** Core Java application.

## 1. Class Loader Subsystem
When you run `java -cp out com.airtribe.meditrack.Main`, the JVM's **Class Loader** loads `.class` bytecode files on demand in three phases:
1. **Loading:** Reads `.class` files from the classpath (`out/`) using:
   - **Bootstrap Class Loader:** Loads core JDK classes (`java.lang.*`, `java.util.*`, `java.io.*`).
   - **Platform Class Loader:** Loads standard JDK extension modules.
   - **Application Class Loader:** Loads MediTrack classes (`com.airtribe.meditrack.*`).
2. **Linking:**
   - **Verification:** Ensures bytecode is structurally valid and type-safe.
   - **Preparation:** Allocates memory for `static` fields (such as `Constants.TAX_RATE` and `IdGenerator.instance`) with default values.
   - **Resolution:** Replaces symbolic references with direct memory references.
3. **Initialization:** Executes `static` variable assignments and `static { ... }` blocks (for example, `Constants.APP_VERSION` and `MedicalEntity.totalEntitiesCreated`).

## 2. Runtime Data Areas
- **Method Area (Metaspace):** Stores class metadata, method bytecode, runtime constant pool, and `static` variables.
- **Heap:** Shared memory where all objects (`Doctor`, `Patient`, `Appointment`, `Bill`, `ArrayList`, `HashMap`) are allocated and managed by the Garbage Collector.
- **JVM Stacks (Thread Stacks):** One stack per thread; each method call pushes a **Stack Frame** holding local variables, operand stack, and return address.
- **PC (Program Counter) Register:** Holds the address of the current bytecode instruction being executed by each thread.
- **Native Method Stack:** Supports native OS/C calls used internally by the JDK (e.g., file I/O and console output).

## 3. Execution Engine: Interpreter vs. JIT Compiler
- **Interpreter:** Reads bytecode instructions one by one and executes them immediately. This gives fast startup for short runs like `TestRunner`.
- **JIT (Just-In-Time) Compiler:** Monitors "hot" methods/loops executed frequently (e.g., stream pipelines or repeated validations) and compiles their bytecode into native machine code for near-C execution speed.
- **Garbage Collector (GC):** Automatically reclaims Heap memory for unreachable objects (e.g., temporary `BillSummary` or cloned `Patient` instances after use).

## 4. "Write Once, Run Anywhere" (WORA)
`javac` compiles `.java` source files into platform-independent **bytecode** (`.class` files). Any operating system (Windows, macOS, Linux) with a compatible JVM translates that identical bytecode into its own native machine instructions, allowing MediTrack to run without recompiling source code.
