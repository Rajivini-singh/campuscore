# 🎙 CampusCore — College Viva & Presentation Script
> **Format**: Tag-Team 2-Presenter Script (Easily adaptable for 1 presenter).  
> **Estimated Duration**: 5 to 7 Minutes.  
> **Target Audience**: College Professor, External Evaluator, or Viva Panel.

---

## 👥 Presenter Roles & Setup

- **Speaker 1 (The Host & Core OOP Lead)**: Delivers intro, architecture, Dashboard, Student Management, and concluding remarks.
- **Speaker 2 (The Features & Persistence Lead)**: Demos Marks, Attendance, Settings, and demonstrates Persistence and App Locking.
- **Laptop Setup before the Professor sits down**:
  1. Have the project folder open (`c:\Users\MK\Desktop\campuscore`).
  2. Close any already-running Java windows so the launcher starts fresh.
  3. Keep this script on a phone or index cards.

---

## 🎬 Minute-by-Minute Script

```
0:00 - 0:45 | Introduction & Architecture Overview (Speaker 1)
0:45 - 1:15 | Project Launcher & Pre-flight Diagnostics (Speaker 1)
1:15 - 2:00 | Executive Dashboard & Real-Time Analytics (Speaker 1)
2:00 - 3:15 | Student Management & Validation (Speaker 1)
3:15 - 4:15 | Academic Marks & Automatic Grading (Speaker 2)
4:15 - 5:15 | Daily Attendance & Roll-Call Cycling (Speaker 2)
5:15 - 6:00 | Persistence Proof & Single-Instance Lock (Speaker 2)
6:00 - 6:30 | Conclusion & Transition to Viva Q&A (Speaker 1 & 2)
```

---

### Part 1: Introduction (0:00 – 0:45)

**[Speaker 1 takes the floor]**

> *"Good morning, Professor / Evaluator. Today my partner and I are excited to present **CampusCore**, a modern desktop Student Management System built using **Java 21 LTS**, **JavaFX**, and an atomic **JSON file-based persistence engine**.*
>
> *Our objective with this project was twofold:*
> 1. *First, to build a clean, production-grade desktop application that handles everyday university workflows: student registration, course marks calculation, and daily attendance tracking.*
> 2. *Second, to rigorously implement all **four foundational pillars of Object-Oriented Programming** — Abstraction, Encapsulation, Inheritance, and Polymorphism — within a decoupled, 3-tier Layered Architecture.*
>
> *Let's begin by launching the system."*

---

### Part 2: Launcher & Diagnostics (0:45 – 1:15)

**[Action: Speaker 1 double-clicks `launch.bat` in the project folder]**

*(The dark-themed Project Launcher window appears with green checkmarks)*

**[Speaker 1 continues]**

> *"To ensure reliability before any administrative session starts, we built a dedicated **Project Launcher**.
>
> As you can see on screen, it automatically executes real-time pre-flight diagnostic checks:
> - It confirms the **Java 21 runtime**,
> - Verifies the **OpenJFX 21 UI framework**,
> - Confirms that local persistent storage is writable, and
> - Checks that no conflicting instances are currently running.
>
> Now, we will click **'Launch Application'**."*

**[Action: Speaker 1 clicks the blue "🚀 Launch Application" button]**

*(The launcher smoothly closes and the full-sized CampusCore main window opens on the Dashboard)*

---

### Part 3: Executive Dashboard (1:15 – 2:00)

**[Speaker 1 continues]**

> *"This brings us to the **Executive Dashboard**.
>
> Across the top, university administrators get real-time Key Performance Indicators:
> - **Total Students** currently registered in the database,
> - **Active Faculty Count**,
> - The campus-wide **Cumulative Average Marks percentage**, and
> - The overall **Campus Attendance Rate**.
>
> None of these numbers are hardcoded placeholders. Every single card calculates dynamically through our service layer.
>
> Below the KPI cards is the **Recent Enrollments** table, showing the latest students admitted along with status badges for Active, On Leave, or Suspended.
>
> Now, let's look at how student data is created and validated."*

---

### Part 4: Student Management & OOP Validation (2:00 – 3:15)

**[Action: Speaker 1 clicks "Students" on the sidebar menu]**

**[Speaker 1 continues]**

> *"Here in the **Student Directory**, we manage student profiles.
>
> First, notice the **search bar** at the top. If I type 'Computer', or an ID like 'STU-1002', the table filters instantly in real time across ID, name, email, and department. We can also filter specifically by department using the dropdown.*

**[Action: Speaker 1 types a quick letter in the search box, shows filter, clears it, then clicks the "+ Add Student" button]**

*(The Add Student modal dialog appears)*

> *"When registering a student, our model strictly enforces **Encapsulation**. All member fields are private and protected by validation logic:
> - Names cannot contain numbers or illegal symbols,
> - Emails must follow valid email formats, and
> - The system automatically rejects duplicate Student IDs.*
>
> *Let's add a new student: ID **STU-1006**, Name **David Miller**, Email **david.m@campus.edu**, Department **Computer Science**, Semester **4**."*

**[Action: Speaker 1 fills in the fields and clicks "Save"]**

*(A success alert confirms registration, the modal closes, and STU-1006 appears highlighted in the table)*

> *"Notice that the student is registered immediately, the status badge increments, and this student is now accessible across all academic modules.
>
> I will now hand over to my partner to demonstrate Academic Marks and Attendance."*

---

### Part 5: Academic Marks & Grading (3:15 – 4:15)

**[Speaker 2 takes over]**

**[Action: Speaker 2 clicks "Marks" on the sidebar menu]**

**[Speaker 2 speaks]**

> *"Thank you. In the **Marks & Academic Performance** module, we manage course evaluations and semester grading.
>
> Using the **Select Student** dropdown at the top, we can select any student — for example, our newly registered student **David Miller**."*

**[Action: Speaker 2 selects "David Miller (STU-1006)" from the dropdown]**

> *"Because David was just admitted, the system gracefully handles the empty state with a helpful placeholder. Now let's record an evaluation by clicking **'+ Add Subject Mark'**."*

**[Action: Speaker 2 clicks "+ Add Subject Mark"]**

*(The Marks Dialog opens)*

> *"We select Subject Code **CS-201**, enter Subject Name **Data Structures & Algorithms**, select assessment type **Midterm Exam**, and enter a score of **92**."*

**[Action: Speaker 2 fills in the dialog and clicks "Save"]**

*(The marks table updates immediately)*

> *"Notice what just happened:
> 1. The score of 92/100 was automatically converted into a letter grade of **A+** and status **Passed**.
> 2. The cumulative average score updated to **92.0%**.
> 3. Our institutional grading scheme follows university standards: 90% and above is A+, 80% is A, down to below 50% which is an F.
> 4. If an administrator tries to enter an invalid score like 120 or a negative number, encapsulation catches it immediately with a validation error.*
>
> *We also support editing marks and deleting marks with full confirmation dialogs."*

---

### Part 6: Daily Attendance Tracker (4:15 – 5:15)

**[Speaker 2 continues]**

**[Action: Speaker 2 clicks "Attendance" on the sidebar menu]**

> *"Next is the **Student Attendance Tracker**.
>
> Here, faculty members manage daily roll call.
>
> We have a **Date Picker** at the top to navigate to any date.
>
> For large classrooms, calling roll one by one can be time-consuming. That's why we included the **'✓ Mark All Present'** button."*

**[Action: Speaker 2 clicks "✓ Mark All Present"]**

*(A confirmation dialog appears, all enrolled students populate the roster with green 'Present' badges)*

> *"With one click, every registered student is marked present for today's session, and the session attendance displays **100%**.
>
> Now, suppose David Miller arrived late, and another student was absent.
> We simply double-click any row to cycle their status!"*

**[Action: Speaker 2 double-clicks David Miller's row twice: it toggles from Present -> Absent -> Late]**

> *"Each double-click cycles seamlessly: **Present $\rightarrow$ Absent $\rightarrow$ Late $\rightarrow$ Excused $\rightarrow$ Present**.
>
> As we cycle the status, notice that:
> - The progress bar and attendance percentage recalculate live.
> - The 'Present', 'Absent', and 'Late/Excused' KPI cards update instantly.
> - Faculty can filter the view to see only Absent or Late students using the status dropdown."*

---

### Part 7: Persistence & Single-Instance Protection (5:15 – 6:00)

**[Speaker 2 continues]**

**[Action: Speaker 2 clicks "Settings" on the sidebar menu]**

> *"Now, the most critical engineering requirement: **Data Persistence**.
>
> Many student projects lose all data the moment the window is closed. CampusCore uses an atomic JSON file storage system.
>
> Let's click **'📂 Open Data Directory'** to inspect where the data lives."*

**[Action: Speaker 2 clicks "📂 Open Data Directory"]**

*(Windows File Explorer opens showing `%LOCALAPPDATA%\StudentManagementSystem\data` with `students.json`, `marks.json`, `attendance.json`)*

> *"Here in Windows AppData, we see the actual persistent database: `students.json`, `marks.json`, and `attendance.json`.
>
> Notice also the `.app.lock` file. To prevent two people from opening the app simultaneously and corrupting data, our `AppLock` class uses an OS-level file lock. If another instance attempts to start, it alerts the user and safely terminates.
>
> Let's prove full persistence: We will close CampusCore right now."*

**[Action: Speaker 2 closes the CampusCore window]**

**[Action: Speaker 2 double-clicks `run.bat` in the root folder]**

*(The application relaunches in 2 seconds)*

> *"As you can see, the application reopens immediately. The Dashboard count shows our newly added student, their marks are intact, and their attendance record is fully preserved.
>
> Finally, our codebase is backed by **68 automated JUnit 5 tests** covering every service, model, and persistence layer."*

---

### Part 8: Conclusion (6:00 – 6:30)

**[Speaker 1 steps back in alongside Speaker 2]**

**[Speaker 1 speaks]**

> *"In summary, CampusCore demonstrates:
> - Full implementation of **all 4 OOP pillars**,
> - A clean **Model-View-Controller and Service-Repository architecture**,
> - Reliable, atomic **file persistence** with zero external database dependencies, and
> - A desktop user interface built with JavaFX and CSS.
>
> We are now ready and welcome any questions you may have. Thank you!"*

---

## 🛡 Professor Viva Defense Cheat Sheet (Top 10 Questions & Exact Answers)

If the professor starts grilling you, don't panic! Find the question below and give this exact answer:

---

### Q1: *"Where is Polymorphism in your code? Show me the exact lines."*
**Answer**:
> *"Polymorphism is implemented through our abstract base class `Person.java`. It declares two abstract methods: `getRole()` and `getDetails()`. Both `Student` and `Teacher` extend `Person` and override these methods. When we iterate through a collection of `Person` objects, calling `person.getRole()` dynamically dispatches to either the `Student` or `Teacher` implementation at runtime without knowing the concrete class in advance. You can see this tested in our automated test `OopPillarsTest.java`."*

---

### Q2: *"Where is Encapsulation? What prevents me from setting invalid marks?"*
**Answer**:
> *"All attributes in our model classes—such as `score` in `Marks.java` and `email` in `Student.java`—are declared `private`. They can only be accessed through public getters and setters. In `Marks.java`, the `setScore()` method explicitly validates that `score >= 0` and `score <= 100`, throwing a `ValidationException` if invalid. Similarly, `Student.java` validates email regex formats and rejects empty names."*

---

### Q3: *"Where is Inheritance? Why did you use it?"*
**Answer**:
> *"Inheritance is implemented where `Student extends Person` and `Teacher extends Person`. Common personal attributes like `id`, `firstName`, `lastName`, and `email`, along with identity getters and setters, are defined once in `Person`. The child classes reuse this code using `super(...)` and only introduce their specialized domain attributes, like `semester` and `department` in `Student`."*

---

### Q4: *"Where is Abstraction? Why not just put all code in the UI controllers?"*
**Answer**:
> *"We apply Abstraction at two levels:
> 1. In our domain models, `Person` is an `abstract class` because a generic person cannot exist without being a Student or Teacher.
> 2. In our architecture, the UI controllers only interact with service interfaces (`StudentService`, `MarksService`, `AttendanceService`) rather than concrete implementations. The UI has no knowledge of whether data is stored in JSON files, an SQL database, or an in-memory cache."*

---

### Q5: *"Why did you use JSON files instead of MySQL or SQLite?"*
**Answer**:
> *"We chose an atomic JSON file-based approach using Jackson 2.17 for three practical software engineering reasons:
> 1. **Portability**: The application runs out-of-the-box on any computer without needing the user to install, configure, or run a database server.
> 2. **Atomicity**: We write to a temporary file first and perform an atomic file rename (`StandardCopyOption.ATOMIC_MOVE`), preventing partial file corruption if the PC loses power.
> 3. **Human-Readable Auditing**: Administrators can inspect or back up the raw `.json` files directly from their local AppData directory."*

---

### Q6: *"What happens if a user deletes a student who has marks and attendance?"*
**Answer**:
> *"We implemented **Cascading Deletion** in `StudentController.java`. When a student is deleted, `studentService.deleteStudent()` is called, immediately followed by `marksService.deleteAllMarksForStudent()` and `attendanceService.deleteAllAttendanceForStudent()`. This prevents orphaned records and maintains relational integrity across our JSON files."*

---

### Q7: *"What stops two users or two windows from modifying the JSON files at the same time?"*
**Answer**:
> *"We implemented a file-channel mutex lock in `AppLock.java`. When CampusCore launches, it calls `FileChannel.tryLock()` on a `.app.lock` file in the data directory. If a second window is launched, `tryLock()` returns null, triggering a warning dialog: 'Application Already Running', and safely exiting before any files can be touched."*

---

### Q8: *"What design pattern or architecture did you follow?"*
**Answer**:
> *"We followed a 3-tier Layered Architecture incorporating the **Model-View-Controller (MVC)** and **Repository** patterns:
> - **View**: FXML layouts styled with CSS.
> - **Controller**: JavaFX controllers handling button events and user interactions.
> - **Service Layer**: Business logic, grade computations, and validation rules.
> - **Repository Layer**: Data access layer reading and writing JSON files via Jackson."*

---

### Q9: *"How do you know your calculations and services actually work?"*
**Answer**:
> *"We wrote **68 automated JUnit 5 tests** covering every layer:
> - `StudentServiceTest` tests CRUD operations and duplicate ID rejection.
> - `MarksServiceTest` tests average calculations and boundary grade mappings.
> - `AttendanceServiceTest` tests roll-call percentages.
> - `DataPersistenceTest` simulates application shutdowns and restarts to verify persistent recovery.
> - All 68 tests run and pass cleanly via `mvn clean test` or our `build.bat` script."*

---

### Q10: *"Can this application run on a laptop that doesn't have Java installed?"*
**Answer**:
> *"Yes. We configured a Windows packaging script using JDK 21's native `jpackage` utility located in `scripts/package-windows.ps1`. It bundles a minimal Java runtime and produces a standalone `StudentManagementSystem.exe` that can be zipped and run on any 64-bit Windows laptop with zero setup."*
