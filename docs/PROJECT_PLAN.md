# Student Management System - Project Plan

This document outlines the phased roadmap for building the **Student Management System** desktop application using Java 21, JavaFX, Maven, and file-based persistence.

---

## Roadmap Overview

```mermaid
graph LR
    P1["Phase 1: Project Setup & UI"] --> P2["Phase 2: OOP Models & Logic"]
    P2 --> P3["Phase 3: Integration & Persistence"]
    P3 --> P4["Phase 4: Testing, Docs & Packaging"]
```

---

## Phase 1: Project Setup & UI

**Goal**: Establish a stable build and runtime foundation, and implement a modular JavaFX desktop interface with modern styling.

### Milestones & Deliverables
- [x] **Repository & Toolchain Initialization**
  - Verify Oracle JDK 21 and Apache Maven 3.9+ environments.
  - Establish Maven project configuration (`pom.xml`) with JavaFX 21 and JUnit 5 dependencies.
  - Implement writable platform data storage resolution (`StorageConfig`).
  - Configure `.gitignore`, `README.md`, `scripts/`, and documentation tree.
- [x] **Application Shell & Navigation**
  - Design the main dashboard layout with a collapsible sidebar and content container.
  - Implement `MainController` managing view switching.
- [x] **FXML Views & Styling**
  - `students-view.fxml`: Student directory table with search, filter, and pagination/controls.
  - `student-dialog.fxml`: Modal dialog for student enrollment and profile editing.
  - `marks-view.fxml`: Grade entry sheet, subject breakdown, and GPA summary panel.
  - `marks-dialog.fxml`: Modal dialog for adding and updating course evaluation marks.
  - `attendance-view.fxml`: Daily roll-call checklist, date selector, and attendance metric gauge.
  - `settings-view.fxml`: Runtime environment diagnostics and persistent storage verification.
  - Modern CSS stylesheet (`styles.css`) providing typography, accessible contrast, and clean UI components.

---

## Phase 2: OOP Models & Business Logic

**Goal**: Implement robust, encapsulated domain entities applying fundamental Object-Oriented principles and core business rules.

### Milestones & Deliverables
- [x] **Domain Entity Modeling**
  - `Person` (abstract class): Core identity attributes (ID, name, email, phone, date of birth) and abstract polymorphic methods (`getRole()`, `getDetails()`).
  - `Student` (subclass of `Person`): Student ID, enrollment metadata, department, semester validation, marks association, and attendance association.
  - `Teacher` (subclass of `Person`): Employee ID, department, qualifications, and course assignments.
  - `Marks`: Subject code, subject name, exam type, obtained score, maximum score, grade calculations.
  - `Attendance`: Student ID, date stamp, status constraint (`PRESENT`, `ABSENT`, `LATE`, `EXCUSED`), and remarks.
- [x] **Business Logic Services**
  - `StudentService`: Validation for unique student IDs, duplicate checks, student registration, updates, and filtering.
  - `MarksService`: Score validation (range checks), grade letter mapping (A/B/C/D/F), and weighted GPA computation.
  - `AttendanceService`: Daily roll recording, attendance percentage calculation, and low-attendance alert triggers.
- [x] **Custom Domain Exceptions**
  - `ValidationException`, `StudentNotFoundException`, `DuplicateStudentException`.

---

## Phase 3: Integration & Persistence

**Goal**: Implement file-based persistence ensuring data survives application restarts, and wire UI controllers to services.

### Milestones & Deliverables
- [x] **Storage & Repository Abstraction**
  - Define generic `Repository<T, ID>` interface (`save`, `findById`, `findAll`, `deleteById`, `existsById`, `reload`, `clear`).
  - Implement specialized interfaces: `StudentRepository`, `MarksRepository`, `AttendanceRepository`.
  - Implement `JsonFileStudentRepository`, `JsonFileMarksRepository`, and `JsonFileAttendanceRepository`.
- [x] **File Serialization Engine**
  - Implement structured, human-readable JSON persistence using Jackson 2.17 (`ObjectMapper`, JSR310 Date/Time module).
  - Cross-platform writable user directory resolved by `StorageConfig` (`%LOCALAPPDATA%/StudentManagementSystem/data` on Windows, `~/Library/Application Support/StudentManagementSystem/data` on macOS, with system property override support).
  - Atomic file write mechanisms (`JsonFileHelper` writing to a temporary file in the same directory and performing `StandardCopyOption.ATOMIC_MOVE` with `REPLACE_EXISTING` fallback) to guard against corruption.
  - Automatic directory and default file initialization on application launch.
- [x] **Controller-Service Integration**
  - Connect JavaFX views (`StudentController`, `MarksController`, `AttendanceController`, `DashboardController`) directly to services.
  - Dynamic real-time tab synchronization and metric re-computation via `MainController` view caching.
  - Form validation, referential integrity enforcement, cascading deletions upon student removal, and friendly user error/confirmation dialogs.
  - Graceful empty states with zero hardcoded placeholder values.

---

## Phase 4: Testing, Documentation & Packaging

**Goal**: Achieve comprehensive test coverage, complete user and developer manuals, and deliver executable distribution packages.

### Milestones & Deliverables
- [x] **Automated Testing Suite**
  - JUnit 5 unit tests for all domain models, GPA calculations, and business rules (65 total tests).
  - Repository persistence integration tests validating data write, read, update, and delete consistency across restarts using temporary test directories (`@TempDir`).
  - Edge case testing: missing files, invalid score ranges, duplicate IDs, malformed data files.
  - Demonstration data seeder verification tests (`DemoDataSeederTest`).
- [x] **Documentation & Project Reports**
  - Comprehensive `README.md` with features, setup, execution, backup/restore instructions, and OOP concepts guide.
  - Updated `docs/UML.md` reflecting concrete classes, layered architecture, and repository design.
  - Explanation of the four OOP pillars with code references tailored for college project viva/presentation.
- [x] **Packaging & Distribution**
  - Standalone portable Windows application image generated via `jpackage` (`target/dist/StudentManagementSystem/StudentManagementSystem.exe`).
  - Bundled Java 21 LTS runtime image and JavaFX 21 binaries (zero JDK/JRE installation required on target Windows PCs).
  - Portable compressed distribution archive (`target/dist/StudentManagementSystem-Windows-x64.zip`).
  - Dedicated packaging automation scripts (`scripts/package-windows.ps1` and `scripts/package-windows.bat`).
  - Enhanced launch scripts (`scripts/run.bat` and `scripts/run.ps1`) detecting standalone executables.
