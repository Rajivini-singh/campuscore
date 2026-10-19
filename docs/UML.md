# Student Management System - UML & Architecture Design

This document details the complete Object-Oriented design, class diagrams, repository architecture, and layered design for the **Student Management System** desktop application.

---

## 1. Object-Oriented Design Principles (Pillars of OOP)

The system is architected as an exemplar college-level Java OOP project, utilizing all four fundamental pillars:

### A. Abstraction
- **Abstract Base Entity**: [`Person`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Person.java) models high-level attributes (ID, first name, last name, email) and enforces polymorphic behavior through abstract methods:
  - `public abstract String getRole()`
  - `public abstract String getDetails()`
- **Service Interfaces**: Business rules are decoupled from presentation using interfaces:
  - [`StudentService`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/StudentService.java)
  - [`MarksService`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/MarksService.java)
  - [`AttendanceService`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/AttendanceService.java)
- **Repository Abstraction**: Generic [`Repository<T, ID>`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/repository/Repository.java) hides underlying JSON disk operations from business logic.

### B. Inheritance
- **Domain Specialization**: [`Student`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Student.java) and [`Teacher`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Teacher.java) extend `Person`, inheriting personal identity fields and constructors (`super(...)`) while adding domain-specific fields:
  - `Student` adds `department`, `semester`, `enrollmentDate`, and `status`.
  - `Teacher` adds `department`, `designation`, and `qualification`.
- **Exception Hierarchy**: Custom exceptions extend [`StudentManagementException`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/exception/StudentManagementException.java) which inherits from `RuntimeException`.

### C. Polymorphism
- **Dynamic Method Dispatch**: Subclasses override abstract base methods to provide specialized outputs:
  - `Student.getRole()` returns `"Student"`; `Teacher.getRole()` returns `"Teacher"`.
  - `Student.getDetails()` provides academic degree enrollment details; `Teacher.getDetails()` provides faculty department and qualification.
- **Interface Substitution**: Controllers depend strictly on service interfaces, allowing in-memory, mock, or file-backed implementations to be swapped without modifying UI code.

### D. Encapsulation
- **Strict Data Hiding**: All member fields across models are marked `private`.
- **Validation on Mutation**: Mutators and constructors enforce constraints (e.g. non-null names, valid email formats, score bounds: `0.0 <= score <= maxScore`).
- **Defensive Copying**: Repository methods return unmodifiable list views (`Collections.unmodifiableList(...)`) to prevent callers from corrupting cached internal state.

---

## 2. Domain Model Class Diagram

```mermaid
classDiagram
    direction TB

    %% Abstract Base Entity
    class Person {
        <<abstract>>
        -String id
        -String firstName
        -String lastName
        -String email
        +Person()
        +Person(id, firstName, lastName, email)
        +getId() String
        +setId(String id) void
        +getFirstName() String
        +setFirstName(String firstName) void
        +getLastName() String
        +setLastName(String lastName) void
        +getFullName() String
        +getEmail() String
        +setEmail(String email) void
        +getRole()* String
        +getDetails()* String
    }

    %% Student Entity
    class Student {
        -String department
        -String semester
        -LocalDate enrollmentDate
        -String status
        +Student()
        +Student(id, firstName, lastName, email, department, semester)
        +Student(id, firstName, lastName, email, department, semester, enrollmentDate, status)
        +getStudentId() String
        +getDepartment() String
        +setDepartment(String department) void
        +getSemester() String
        +setSemester(String semester) void
        +getEnrollmentDate() LocalDate
        +setEnrollmentDate(LocalDate date) void
        +getStatus() String
        +setStatus(String status) void
        +getRole() String
        +getDetails() String
    }

    %% Teacher Entity
    class Teacher {
        -String department
        -String designation
        -String qualification
        +Teacher()
        +Teacher(id, firstName, lastName, email, department, designation, qualification)
        +getEmployeeId() String
        +getDepartment() String
        +getDesignation() String
        +getQualification() String
        +getRole() String
        +getDetails() String
    }

    %% Marks Entity
    class Marks {
        -String studentId
        -String subjectCode
        -String subjectName
        -String examType
        -double score
        -double maxScore
        +Marks()
        +Marks(studentId, subjectCode, subjectName, examType, score, maxScore)
        +getPercentage() double
        +getGrade() String
        +getStatus() String
        +isPassed() boolean
    }

    %% Attendance Entity
    class Attendance {
        -String studentId
        -String studentName
        -String department
        -LocalDate date
        -String status
        -String remarks
        +Attendance()
        +Attendance(studentId, studentName, department, date, status, remarks)
        +isPresent() boolean
    }

    Person <|-- Student : extends
    Person <|-- Teacher : extends
    Student "1" ..> "0..*" Marks : evaluated by
    Student "1" ..> "0..*" Attendance : logged in
```

---

## 3. Service & Repository Architecture Diagram

```mermaid
classDiagram
    direction TB

    %% Generic Repository
    class Repository~T, ID~ {
        <<interface>>
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +save(T entity) T
        +saveAll(List~T~ entities) List~T~
        +deleteById(ID id) boolean
        +existsById(ID id) boolean
        +count() long
        +reload() void
        +clear() void
    }

    class StudentRepository {
        <<interface>>
        +search(String query) List~Student~
    }

    class MarksRepository {
        <<interface>>
        +findByStudentId(String studentId) List~Marks~
        +deleteByStudentId(String studentId) void
    }

    class AttendanceRepository {
        <<interface>>
        +findByStudentId(String studentId) List~Attendance~
        +findByDate(LocalDate date) List~Attendance~
        +deleteByStudentId(String studentId) void
    }

    class JsonFileStudentRepository {
        -Path dataFile
        -Map~String, Student~ cache
        +reload() void
        +clear() void
    }

    class JsonFileMarksRepository {
        -Path dataFile
        -List~Marks~ cache
        +reload() void
        +clear() void
    }

    class JsonFileAttendanceRepository {
        -Path dataFile
        -List~Attendance~ cache
        +reload() void
        +clear() void
    }

    Repository <|-- StudentRepository
    Repository <|-- MarksRepository
    Repository <|-- AttendanceRepository

    StudentRepository <|.. JsonFileStudentRepository
    MarksRepository <|.. JsonFileMarksRepository
    AttendanceRepository <|.. JsonFileAttendanceRepository
```

---

## 4. Layered Application Architecture

```mermaid
graph TD
    subgraph UI ["Presentation Layer (JavaFX Controllers)"]
        Dashboard["DashboardController"]
        StudentCtrl["StudentController"]
        MarksCtrl["MarksController"]
        AttCtrl["AttendanceController"]
        SettingsCtrl["SettingsController"]
        MainCtrl["MainController (View Swapping & Shell)"]
    end

    subgraph ServiceLayer ["Business Logic Layer"]
        SS["StudentServiceImpl"]
        MS["MarksServiceImpl"]
        AS["AttendanceServiceImpl"]
        SR["ServiceRegistry"]
    end

    subgraph RepoLayer ["Persistence & Repository Layer"]
        SRepo["JsonFileStudentRepository"]
        MRepo["JsonFileMarksRepository"]
        ARepo["JsonFileAttendanceRepository"]
        Helper["JsonFileHelper (Atomic Move / UTF-8)"]
        Storage["StorageConfig (Platform Path Resolution)"]
    end

    subgraph StorageFiles ["Physical Flat-File Storage"]
        SF[("students.json")]
        MF[("marks.json")]
        AF[("attendance.json")]
    end

    MainCtrl --> Dashboard
    MainCtrl --> StudentCtrl
    MainCtrl --> MarksCtrl
    MainCtrl --> AttCtrl
    MainCtrl --> SettingsCtrl

    Dashboard --> SR
    StudentCtrl --> SR
    MarksCtrl --> SR
    AttCtrl --> SR
    SettingsCtrl --> SR

    SR --> SS
    SR --> MS
    SR --> AS

    SS --> SRepo
    MS --> MRepo
    AS --> ARepo

    SS -.->|Cascading Delete| MRepo
    SS -.->|Cascading Delete| ARepo
    MS -.->|Referential Integrity| SRepo
    AS -.->|Referential Integrity| SRepo

    SRepo --> Helper
    MRepo --> Helper
    ARepo --> Helper

    Helper --> SF
    Helper --> MF
    Helper --> AF
    Helper -.-> Storage
```

---

## 5. Exception Hierarchy

```mermaid
classDiagram
    direction TB

    class RuntimeException {
        <<Java Standard Library>>
    }

    class StudentManagementException {
        <<abstract>>
        +StudentManagementException(String message)
        +StudentManagementException(String message, Throwable cause)
    }

    class ValidationException {
        -String fieldName
        +getFieldName() String
    }

    class DuplicateStudentException {
        -String studentId
        +getStudentId() String
    }

    class StudentNotFoundException {
        -String studentId
        +getStudentId() String
    }

    class DataPersistenceException {
        -Path path
        +getPath() Path
    }

    RuntimeException <|-- StudentManagementException
    StudentManagementException <|-- ValidationException
    StudentManagementException <|-- DuplicateStudentException
    StudentManagementException <|-- StudentNotFoundException
    StudentManagementException <|-- DataPersistenceException
```
