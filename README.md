# Student Management System (CampusCore)

A modular, desktop management system built with **Java 21 LTS**, **JavaFX**, **Maven**, and atomic **JSON file-based persistence**, designed as an Object-Oriented Programming (OOP) college project.

---

## 🌟 Overview & Key Features

**CampusCore** delivers an academic administrative desktop experience for universities and colleges. It cleanly decouples presentation from core business logic, enforces all four fundamental Object-Oriented Programming principles, and provides persistent, cross-platform file storage without relying on external database engines.

### Key Capabilities
- **Executive Dashboard**: Live institutional metrics (total enrolled students, faculty count, average course percentage, and attendance percentage) with 5 most recent student enrollments. Zero hardcoded placeholder values; responds dynamically to data changes.
- **Student Profile Management**: Full CRUD operations for student records with real-time substring search (across ID, name, email, department), department dropdown filters, modal add/edit dialogs, duplicate ID prevention, and cascading deletions.
- **Academic Marks & Grading**: Evaluation recording by subject and exam type (Midterm, Final, Assignment, Lab) with automated percentage computation, letter grade mapping (A+ through F), and individual/institutional GPA calculation.
- **Attendance & Roll Call**: Daily roll-call tracker with date navigation, status filtering (Present, Absent, Late, Excused), bulk "Mark All Present" initialization, and single-click / double-click status toggling.
- **Atomic File-Based Persistence**: Zero database servers required. Records are stored in structured, indented UTF-8 JSON files using Jackson 2.17. Writes are made atomic via temporary files and `StandardCopyOption.ATOMIC_MOVE` to prevent file corruption during sudden system shutdowns.
- **Demonstration Dataset Seeder**: One-click demo dataset loader in Settings for college viva / laboratory examinations. Populates realistic students, course grades, and attendance records while preserving existing user data without duplication.
- **Standalone Windows Distribution**: Packaged via `jpackage` with an embedded Java 21 runtime and native `StudentManagementSystem.exe` launcher. Can be extracted and launched on any Windows laptop without installing Java, JavaFX, or Maven.

---

## 🛠 Technology Stack

- **Language**: Java 21 LTS (Oracle JDK 21 / OpenJDK 21)
- **GUI Framework**: OpenJFX (JavaFX) 21.0.2
- **Build & Dependency Management**: Apache Maven 3.9+
- **Serialization / Persistence**: Jackson 2.17.0 (`jackson-databind`, `jackson-datatype-jsr310`)
- **Testing**: JUnit 5 (Jupiter 5.10.2)
- **Styling**: Modern CSS (`src/main/resources/css/styles.css`) with clean card containers, badges, and responsive tables
- **Platform Packaging**: JDK 21 `jpackage` (native Windows x64 binary bundling)

---

## 📁 Repository Structure

```text
StudentManagementSystem/
├── pom.xml                                     # Maven build descriptor, plugins, and dependencies
├── README.md                                   # Comprehensive project manual and documentation
├── .gitignore                                  # Git exclusion configuration (target/, data/, IDEs)
├── docs/
│   ├── UML.md                                  # Complete UML class, sequence, and architectural diagrams
│   └── PROJECT_PLAN.md                         # 4-phase milestone tracking and project roadmap
├── data/
│   └── .gitkeep                                # Development directory placeholder
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── studentmanagement/
│   │   │           ├── Main.java               # JavaFX Application entry point
│   │   │           ├── Launcher.java           # Main-Class launcher for standalone distribution
│   │   │           ├── config/
│   │   │           │   └── StorageConfig.java  # Cross-platform data directory resolver
│   │   │           ├── model/
│   │   │           │   ├── Person.java         # Abstract base entity
│   │   │           │   ├── Student.java        # Student domain entity (extends Person)
│   │   │           │   ├── Teacher.java        # Teacher domain entity (extends Person)
│   │   │           │   ├── Marks.java          # Course marks evaluation entity
│   │   │           │   └── Attendance.java     # Daily roll-call entry entity
│   │   │           ├── service/
│   │   │           │   ├── StudentService.java / StudentServiceImpl.java
│   │   │           │   ├── MarksService.java / MarksServiceImpl.java
│   │   │           │   ├── AttendanceService.java / AttendanceServiceImpl.java
│   │   │           │   └── ServiceRegistry.java# Central service dependency locator
│   │   │           ├── repository/
│   │   │           │   ├── Repository.java     # Generic CRUD interface
│   │   │           │   ├── StudentRepository.java / JsonFileStudentRepository.java
│   │   │           │   ├── MarksRepository.java / JsonFileMarksRepository.java
│   │   │           │   ├── AttendanceRepository.java / JsonFileAttendanceRepository.java
│   │   │           │   └── JsonFileHelper.java # Atomic file writing and Jackson mapper
│   │   │           ├── exception/
│   │   │           │   ├── StudentManagementException.java (Base)
│   │   │           │   ├── ValidationException.java
│   │   │           │   ├── DuplicateStudentException.java
│   │   │           │   ├── StudentNotFoundException.java
│   │   │           │   └── DataPersistenceException.java
│   │   │           ├── controller/
│   │   │           │   ├── MainController.java
│   │   │           │   ├── DashboardController.java
│   │   │           │   ├── StudentController.java
│   │   │           │   ├── StudentDialogController.java
│   │   │           │   ├── MarksController.java
│   │   │           │   ├── MarksDialogController.java
│   │   │           │   ├── AttendanceController.java
│   │   │           │   └── SettingsController.java
│   │   │           └── util/
│   │   │               ├── DemoDataSeeder.java # Viva / Presentation sample data loader
│   │   │               └── SampleData.java     # Static preview datasets
│   │   └── resources/
│   │       ├── fxml/                           # Modular view templates
│   │       ├── css/                            # External CSS stylesheets
│   │       └── images/                         # Icons and logos
│   └── test/
│       └── java/
│           └── com/
│               └── studentmanagement/          # 65 automated JUnit 5 tests
└── scripts/
    ├── run.bat / run.ps1                       # Application launchers
    ├── build.bat / build.ps1                   # Build & verification scripts
    └── package-windows.bat / package-windows.ps1 # jpackage distribution creators
```

---

## ☕ OOP Concepts Demonstrated in Codebase

For academic evaluation and viva questions, the codebase demonstrates all four OOP pillars using actual classes:

| OOP Pillar | Actual Class / Interface in Project | Technical Demonstration |
|---|---|---|
| **Abstraction** | [`Person`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Person.java)<br>[`StudentService`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/StudentService.java)<br>[`Repository`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/repository/Repository.java) | `Person` declares abstract methods `getRole()` and `getDetails()`. Service and Repository interfaces hide Jackson JSON serialization and storage logic from the presentation layer. |
| **Inheritance** | [`Student`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Student.java)<br>[`Teacher`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Teacher.java)<br>[`StudentManagementException`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/exception/StudentManagementException.java) | `Student extends Person` and `Teacher extends Person`, reusing common identity fields (`id`, `firstName`, `lastName`, `email`) while adding academic program attributes. Domain exceptions inherit from a common base exception. |
| **Polymorphism** | Method Overriding in `Student` & `Teacher`<br>Interface substitution in `ServiceRegistry` | `Student.getRole()` returns `"Student"` and displays degree details; `Teacher.getRole()` returns `"Teacher"` and displays faculty qualifications. Controllers interact with `StudentService` through polymorphic interface references. |
| **Encapsulation** | All entities in `com.studentmanagement.model` | All fields are strictly `private`. Mutator methods validate invariants (e.g., preventing empty names, invalid score ranges, negative percentages). Repositories return unmodifiable lists to protect internal state. |

---

## ⚡ Quick Start & Run Instructions

### Prerequisites
- **Operating System**: Windows 10/11, macOS, or Linux
- **Java**: JDK 21 (configured in `JAVA_HOME`)
- **Maven**: Version 3.9+ (on system `PATH`)

### Option A: Launching via Standalone Executable (No Java/Maven Required on Target Machine)
1. Double-click `target\dist\StudentManagementSystem\StudentManagementSystem.exe`
2. Or extract the portable distribution `target\dist\StudentManagementSystem-Windows-x64.zip` on any Windows PC.

### Option B: Project Launcher with "🚀 Launch Application" Button
To open the dedicated launcher with pre-flight system diagnostics and the prominent **"Launch Application"** button:
- **Windows (Double-click root or scripts)**:
  ```cmd
  launch.bat
  # or: scripts\launch.bat
  ```
- **PowerShell**:
  ```powershell
  .\launch.ps1
  # or: .\scripts\launch.ps1
  ```
- **Maven**:
  ```bash
  mvn javafx:run -Djavafx.mainClass=com.studentmanagement.launcher.ProjectLauncher
  ```

### Option C: Direct Application Launch
To launch the main Student Management System application directly:
- **Windows (Double-click root or scripts)**:
  ```cmd
  run.bat
  # or: scripts\run.bat
  ```
- **PowerShell**:
  ```powershell
  .\run.ps1
  # or: .\scripts\run.ps1
  ```
- **Maven**:
  ```bash
  mvn javafx:run
  ```

---

## 🧪 Testing & Verification

Execute the complete automated JUnit 5 test suite:

```bash
mvn clean test
# Or simply double-click: build.bat (in project root)
```

> 📖 **Full User Manual**: See [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) for step-by-step operating instructions and college viva demonstration walkthrough.

### Test Coverage Highlights (68 Tests, 0 Failures):
- **`AppLockTest`**: Validates single-instance file lock acquisition, reentrancy, and graceful release.
- **`StudentServiceTest`**: Validates addition, search, update, deletion, duplicate ID rejection, and required field validations.
- **`MarksServiceTest`**: Validates score ranges, letter grade conversions (A/B/C/D/F), and institutional average calculation.
- **`AttendanceServiceTest`**: Validates date recording, roll-call toggling, percentage formulas, and attendance history.
- **`DataPersistenceTest`**: Validates simulated application restarts, missing file graceful initialization, malformed JSON recovery, and cascading deletions.
- **`DemoDataSeederTest`**: Validates that college viva sample data loads completely without duplicating or overwriting existing user data.
- **`FxmlLoadTest`**: Confirms that all 10 FXML layouts (including Project Launcher) and stylesheets compile and load cleanly.
- **`OopPillarsTest`**: Asserts that OOP relationships (inheritance, polymorphism, abstraction) remain intact.

---

## 💾 Data Storage Location, Backup & Restore

### Storage Directory ([`StorageConfig.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/config/StorageConfig.java))
The application stores its data in the user's writable application directory:
- **Windows**: `%LOCALAPPDATA%\StudentManagementSystem\data` (e.g. `C:\Users\<Username>\AppData\Local\StudentManagementSystem\data`)
- **macOS**: `~/Library/Application Support/StudentManagementSystem/data`
- **Linux**: `~/.local/share/StudentManagementSystem/data`

### Data Files:
- `students.json`: Registered student profiles and enrollment statuses.
- `marks.json`: Subject course scores and evaluation types.
- `attendance.json`: Daily lecture attendance logs.

### Backup Procedure:
1. Close the application.
2. Navigate to your operating system's data directory listed above.
3. Copy `students.json`, `marks.json`, and `attendance.json` to a backup location.

### Restore Procedure:
1. Close the application.
2. Replace the `.json` files in the data directory with your backup copies.
3. Relaunch the application. All records will be immediately restored.

---

## 📦 Windows Standalone Packaging Procedure

To build the standalone Windows application package:

```powershell
# Using PowerShell
.\scripts\package-windows.ps1

# Or using CMD
scripts\package-windows.bat
```

This procedure uses JDK 21 `jpackage` to:
1. Compile and package the application JAR with `com.studentmanagement.Launcher` as the main class.
2. Gather all runtime JavaFX and Jackson libraries.
3. Bundle a lightweight Java 21 runtime image into `target/dist/StudentManagementSystem`.
4. Output `StudentManagementSystem.exe` and a portable `.zip` file (`StudentManagementSystem-Windows-x64.zip`) ready for USB distribution.

---

## 📝 College Demonstration (Viva) Instructions

To demonstrate this project to your examiner or instructor:
1. Launch the application via `scripts\run.bat` or `StudentManagementSystem.exe`.
2. Notice that the Dashboard starts cleanly with live statistics and zero fake data.
3. Navigate to **Settings** in the sidebar and click **"📥 Populate Demo Dataset"**.
4. Confirm the prompt. The seeder will populate 5 realistic students, 15 course evaluations across multiple subjects, and 15 attendance logs.
5. Navigate through each tab:
   - **Dashboard**: See real-time metrics update to show institutional average marks, overall attendance rate, and recent student enrollments.
   - **Student Management**: Search for students (e.g. type `"Alex"` or `"Computer Science"`), edit a student's semester, or register a new student.
   - **Course Marks**: Select different students from the dropdown to view their subject breakdown, grade badges, and calculated GPA.
   - **Attendance**: View roll-call records for today or previous dates, click `"✓ Mark All Present"`, or double-click any row to cycle through `Present` -> `Absent` -> `Late` -> `Excused`.
6. Close the application and reopen it to demonstrate persistent storage. All records will reload identically from disk.
# campuscore
