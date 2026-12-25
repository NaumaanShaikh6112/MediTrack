# Setup Instructions

Follow these steps to set up, compile, and run **MediTrack** using pure Core Java (no external dependencies or build tools required).

## 1. Prerequisites
- **Java Development Kit (JDK) 17 or higher** (tested on OpenJDK 21.0.12 LTS).
- A terminal (PowerShell, Command Prompt, or Bash).

### Verify JDK Installation
Run the following commands to confirm `java` and `javac` are available on your `PATH`:

```powershell
java -version
javac -version
```

> *[Screenshot placeholder: Terminal showing `java -version` and `javac -version` output]*

If `javac` is not recognized, install a JDK (such as Eclipse Temurin 21) and add its `bin/` folder to your system `PATH` environment variable.

## 2. Clone the Repository
```powershell
git clone https://github.com/NaumaanShaikh6112/MediTrack.git
cd MediTrack
```

## 3. Compile the Project
Compile all Java source files into the `out/` directory:

### Windows (PowerShell)
```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
$files = Get-ChildItem -Path src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
```

### macOS / Linux (Bash)
```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
```

> *[Screenshot placeholder: Clean compilation with zero errors]*

## 4. Run the Application

### Interactive Console Menu (with sample seed data)
```powershell
java -cp out com.airtribe.meditrack.Main
```

### Interactive Console Menu (load persisted CSV data from `data/`)
```powershell
java -cp out com.airtribe.meditrack.Main --loadData
```

> *[Screenshot placeholder: MediTrack main menu in terminal]*

## 5. Run the Manual Test Suite
```powershell
java -cp out com.airtribe.meditrack.test.TestRunner
```

> *[Screenshot placeholder: `TestRunner` output showing 9 passed, 0 failed]*
