# 🤝 CampusCore — Project Handoff & Quick-Study Guide
> **Written for Presenters**: Everything you need to know about this project to speak confidently, understand what's happening under the hood, and answer any question without a technical background.

---

## 📌 1. Project at a Glance: The 30-Second Elevator Pitch

**What is CampusCore?**
> *"CampusCore is a modern desktop Student Management System built using Java 21 and JavaFX. It allows colleges to manage student profiles, enter course marks with automatic GPA/grade calculations, track daily lecture attendance, and view real-time administrative statistics on an executive dashboard — with all data saved safely in local JSON files without needing an external database server."*

### Why is this project impressive for an OOP college submission?
1. **Zero Database Configuration**: It doesn't need MySQL, Oracle, or Docker. It saves data automatically into structured JSON files that survive app restarts.
2. **True Layered Architecture**: The visual screens (UI) are completely separated from the business rules (Services) and file storage (Repositories).
3. **Implements All 4 Pillars of OOP**: Abstraction, Encapsulation, Inheritance, and Polymorphism are baked into the core code, not just added as an afterthought.
4. **Crash-Proof & Conflict-Proof**: It uses an OS-level file lock (`AppLock`) so nobody can accidentally open two copies and corrupt the data files.
5. **68 Automated Tests**: Every calculation, validation, and storage method is verified by 68 automated JUnit 5 tests with 0 errors.

---

## 🚗 2. Real-World Analogy: How the Code is Structured

Think of this project like a modern car:

| Tech / Component | Car Analogy | What it actually does in CampusCore |
| :--- | :--- | :--- |
| **Java 21 LTS** | **The Engine** | The core programming language that runs all calculations and logic. |
| **JavaFX & FXML** | **The Dashboard & Steering Wheel** | The graphical user interface (buttons, tables, cards, dialogs) that the user sees and clicks. |
| **CSS (`styles.css`)** | **The Paint & Interior Design** | Colors, card borders, subtle shadows, and hover effects that give the app its sleek, professional slate-blue look. |
| **JSON Files** | **The Glovebox / Trunk** | Where all records (`students.json`, `marks.json`, `attendance.json`) are stored on the hard drive. |
| **Maven** | **The Assembly Line / Mechanic** | Compiles the code, downloads dependencies (like Jackson for JSON), runs tests, and packages the app. |
| **`AppLock`** | **The Car Key** | Only one person can drive the car at once. Prevents opening two windows simultaneously so the files don't get scrambled. |

---

## 🏛 3. The 4 Pillars of OOP (What the Professor WILL Ask!)

In almost every college viva or demo, the professor will say: *"Show me where the 4 OOP principles are in your code."*
Here is your cheat sheet with the exact file names and what to explain:

### 1. 📦 Encapsulation ("Data Protection & Validation")
- **Plain English**: Variables inside an object are kept `private`. Outsiders cannot tamper with them directly; they can only read them via Getters or modify them via Setters that enforce validation rules.
- **Where to show in code**: [`Student.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Student.java) or [`Marks.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Marks.java).
- **Example to mention**:
  - In `Marks.java`, the score field is `private double score`.
  - If someone tries to set a score of `150` or `-10`, the setter throws a `ValidationException` because marks must be between `0` and `100`.
  - In `Student.java`, student names cannot contain digits, and emails must have an `@` symbol.

### 2. 🧬 Inheritance ("Reusing Base Code")
- **Plain English**: Creating a general parent class and letting specialized child classes inherit all its shared fields and methods.
- **Where to show in code**: [`Person.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Person.java) (Parent) $\rightarrow$ [`Student.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Student.java) and [`Teacher.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Teacher.java) (Children).
- **Example to mention**:
  - `Person` has `id`, `firstName`, `lastName`, and `email`.
  - `Student extends Person` automatically inherits those personal identity fields, and adds university-specific fields: `department`, `semester`, and `enrollmentDate`.
  - `Teacher extends Person` inherits those same fields and adds `designation` and `qualification`.

### 3. 🎭 Polymorphism ("One Method, Different Behaviors")
- **Plain English**: Calling the exact same method name on different objects, but each object responds in its own unique way.
- **Where to show in code**: The abstract methods `getRole()` and `getDetails()` declared in [`Person.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/model/Person.java#L64-L65).
- **Example to mention**:
  - If you call `person.getRole()`:
    - If the object is a `Student`, it returns `"Student"`.
    - If the object is a `Teacher`, it returns `"Teacher"`.
  - In `getDetails()`:
    - A student returns their department and semester.
    - A teacher returns their academic qualification and faculty department.

### 4. 🧩 Abstraction ("Hiding Complexity Behind Clean Interfaces")
- **Plain English**: Hiding internal mechanics and only showing the caller a clean, high-level interface.
- **Where to show in code**:
  - `Person` is declared as an `abstract class` (you cannot instantiate a generic "Person", only a concrete `Student` or `Teacher`).
  - Service interfaces: [`StudentService.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/StudentService.java), [`MarksService.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/MarksService.java), and [`AttendanceService.java`](file:///c:/Users/MK/Desktop/campuscore/src/main/java/com/studentmanagement/service/AttendanceService.java).
- **Example to mention**:
  - The UI button only calls `studentService.addStudent(...)`. The UI doesn't know (and doesn't care) whether the student is saved to a JSON file, an in-memory cache, or an SQL database.

---

## 🗂 4. How the App Stores Data (Persistence)

- **No SQL Server Needed**: The application doesn't require installing MySQL, PostgreSQL, or SQLite.
- **Where does it live?** In the user's standard Windows application data folder:
  ```text
  C:\Users\<YourUsername>\AppData\Local\StudentManagementSystem\data\
  ├── students.json      <- Holds all student profiles
  ├── marks.json         <- Holds all subject marks and exams
  ├── attendance.json    <- Holds daily attendance roll-call logs
  └── .app.lock          <- Temporary lock while app is open
  ```
- **How to prove this during the viva**:
  In the app, click **Settings** on the left menu $\rightarrow$ click the button **"📂 Open Data Directory"**.
  Windows File Explorer will pop open immediately showing the actual `.json` files! You can even open `students.json` in Notepad to prove it's real human-readable data.

---

## 🖥 5. The 5 Screens: What Each Screen Does

1. **Dashboard (`dashboard-view.fxml`)**:
   - Executive overview showing: Total Students, Total Teachers, Average Marks %, and Attendance %.
   - Lists the 5 most recently added students.
   - Everything updates automatically when records change.

2. **Students (`students-view.fxml`)**:
   - The master student registry.
   - You can: Add, Edit, Delete, or Search students by name/ID, or filter by Department.
   - **Important feature**: Deleting a student triggers a *cascading deletion* (it automatically cleans up all marks and attendance for that student too).

3. **Marks (`marks-view.fxml`)**:
   - View course marks per student.
   - Select a student from the dropdown $\rightarrow$ displays their cumulative average %, overall letter grade (A+, A, B+, B, C, D, F), and their list of evaluated subjects.
   - You can add/update marks out of 100 with exam types (Midterm, Final, Lab, Assignment).

4. **Attendance (`attendance-view.fxml`)**:
   - Daily roll-call tracker.
   - Pick a date $\rightarrow$ click **"✓ Mark All Present"** for bulk roll call.
   - Double-click any student to cycle status: `Present` $\rightarrow$ `Absent` $\rightarrow$ `Late` $\rightarrow$ `Excused`.
   - Real-time progress bar and percentage calculation.

5. **Settings (`settings-view.fxml`)**:
   - Displays environment info (Java 21, OpenJFX 21, Windows).
   - "Verify Writable Access" button (checks if folder permissions are OK).
   - "📂 Open Data Directory" button (opens the JSON storage folder).
   - "📥 Populate Demo Data" button (loads 5 sample students, 15 marks, 15 attendance entries in 1 second).

---

## 🚀 6. Launching and Troubleshooting

### How to launch the app:
- **Recommended**: Double-click [`run.bat`](file:///c:/Users/MK/Desktop/campuscore/run.bat) in the root folder (`c:\Users\MK\Desktop\campuscore\run.bat`).
- **If you want the fancy Launcher screen**: Double-click [`launch.bat`](file:///c:/Users/MK/Desktop/campuscore/launch.bat).
- **If you want to run automated tests**: Double-click [`build.bat`](file:///c:/Users/MK/Desktop/campuscore/build.bat) (runs all 68 unit tests).

### What if it says "Application Already Running"?
- The single-instance lock is doing its job! You already have an active window open on your taskbar. Just click into that window, or close it if you want to start fresh.

### What if the app starts completely empty?
- That's normal on a brand-new computer! Just click **Settings** $\rightarrow$ **"📥 Populate Demo Data"**, and realistic college records will appear instantly.
