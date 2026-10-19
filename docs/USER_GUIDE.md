# 📖 CampusCore — User Guide & Demonstration Manual

Welcome to **CampusCore (Student Management System)**. This manual provides a complete, step-by-step walkthrough for launching, operating, and demonstrating the application.

---

## 🚀 1. How to Launch the Application

You have **3 convenient ways** to start CampusCore on Windows:

### Option A: Direct Launch (Recommended for Daily Use)
- **File**: Double-click [`run.bat`](file:///c:/Users/MK/Desktop/campuscore/run.bat) in the project root folder.
- **What happens**: Instantly checks for the native executable `target\dist\StudentManagementSystem\StudentManagementSystem.exe` and launches it. If not found, it runs via `mvn javafx:run`.
- **Auto-detection**: Automatically finds JDK 21 and Maven on your PC even if they are not in your system `PATH`.

### Option B: Dedicated Project Launcher (Recommended for Evaluations & Viva)
- **File**: Double-click [`launch.bat`](file:///c:/Users/MK/Desktop/campuscore/launch.bat) in the project root folder.
- **What happens**: Opens the **CampusCore Project Launcher** window.
- **Features**:
  1. Performs real-time **System Pre-flight Diagnostics** (Java 21, OpenJFX, persistent storage writable check, single-instance verification).
  2. Offers a prominent **"🚀 Launch Application"** button that initializes the main workstation and safely transitions to the application.
  3. Provides one-click buttons to verify storage or pre-populate demo data.

### Option C: Standalone Native Windows App
- **File**: Double-click `target\dist\StudentManagementSystem\StudentManagementSystem.exe`.
- **What happens**: Runs directly without requiring Maven in your terminal.

---

## ⚡ 2. Quick Setup: 1-Click Demo Data

If you are opening the application for the first time or preparing for an evaluation:
1. In either the **Project Launcher** or under **Settings** in the application, click **"📥 Populate Demo Data"**.
2. This loads 5 realistic college students, 15 course evaluations, and 15 attendance logs.
3. **Safety Guarantee**: Existing records are never overwritten, and existing student IDs are safely preserved.

---

## 🖥 3. Module-by-Module Operation Guide

### 📊 Module 1: Executive Dashboard
- **Access**: Click **Dashboard** on the left navigation sidebar.
- **Key Metrics**:
  - **Total Students**: Real-time count of registered students.
  - **Faculty Members**: Academic department count.
  - **Institutional Average**: Real-time cumulative average across all graded subjects.
  - **Attendance Rate**: Cumulative campus-wide presence percentage.
- **Recent Students Table**: Displays the 5 most recently enrolled students with status badges (Active, On Leave, Suspended).
- **Quick Action**: Click **"View All Students →"** to jump straight into student directory management.

---

### 👨‍🎓 Module 2: Student Management
- **Access**: Click **Students** on the left sidebar.
- **Features**:
  1. **Add Student**: Click **"➕ Add Student"**.
     - Fill in: Student ID (e.g., `STU-1006`), First Name, Last Name, Email, Department, and Semester.
     - Validation: Required fields cannot be empty; names cannot contain digits; emails must have valid format; duplicate IDs are rejected.
  2. **Search & Filter**:
     - Type in the search box to filter live by Name, Student ID, Email, or Department.
     - Use the **Department Filter** dropdown to view students by faculty.
     - Click **"Reset Filter"** to clear.
  3. **Edit Student**:
     - Double-click any row **OR** select a row and click **"✏ Edit Student"**.
     - Note: Student ID is permanent (read-only) to protect historical course and attendance links.
  4. **Delete Student**:
     - Select a student and click **"🗑 Delete Student"**.
     - Confirm the dialog. The system performs a **cascading deletion**, cleanly removing the student's profile, all course marks, and all attendance logs.

---

### 📝 Module 3: Academic Performance & Marks
- **Access**: Click **Marks** on the left sidebar.
- **Features**:
  1. **Select Student**: Use the **"Select Student"** dropdown at the top to pick an enrolled student.
  2. **Performance Cards**:
     - Displays the student's program, cumulative average %, overall letter grade (A+, A, B+, B, C, D, F), and total completed assessments.
  3. **Add Subject Evaluation**:
     - Click **"➕ Add Subject Mark"**.
     - Select Subject Code (e.g., `CS-201`), enter Subject Name (e.g., `Data Structures & Algorithms`), choose assessment type (Midterm Exam, Final Exam, Lab Exam, Assignment), and enter score (0–100).
     - Automatic grading scale:
       - **A+**: $\ge 90\%$
       - **A**: $\ge 80\%$
       - **B+**: $\ge 75\%$
       - **B**: $\ge 70\%$
       - **C**: $\ge 60\%$
       - **D**: $\ge 50\%$
       - **F**: $< 50\%$ (Fail)
  4. **Update Evaluation**:
     - Double-click any row in the table **OR** select a row and click **"✏ Update Selected Mark"**.
  5. **Delete Evaluation**:
     - Select a row and click **"🗑 Delete Selected Mark"** with confirmation.

---

### 📅 Module 4: Student Attendance Tracker
- **Access**: Click **Attendance** on the left sidebar.
- **Features**:
  1. **Select Session Date**: Pick any date using the **Attendance Date** calendar picker.
  2. **Bulk Roll Call**: Click **"✓ Mark All Present"** to automatically mark all enrolled students as *Present* for that date in one click.
  3. **Toggle Status**:
     - Double-click any student row **OR** select a row and click **"🔄 Toggle Selected Status"**.
     - Cycling sequence: **Present** ➔ **Absent** ➔ **Late** ➔ **Excused** ➔ **Present**.
  4. **Filter by Status**: Filter the roster by Present, Absent, Late, or Excused.
  5. **Analytics Cards**: Real-time session attendance %, progress bar, present count, absent count, and late/excused tally.

---

### ⚙ Module 5: Settings & System Diagnostics
- **Access**: Click **Settings** on the left sidebar.
- **Features**:
  1. **Application Environment**: Displays JDK version, OpenJFX version, and host OS.
  2. **Persistent Storage**:
     - Click **"🔍 Verify Writable Access"** to verify file read/write permissions.
     - Click **"📂 Open Data Directory"** to open the actual JSON database folder in Windows File Explorer.
  3. **Load Demo Data**: One-click demo dataset loading.
  4. **Academic Preferences**: Set active academic year (e.g., `2026 - 2027`) and term.
  5. **Single-Instance Diagnostics**: Indicates active session lock status.

---

## 💾 4. Data Persistence & File Location

All application data is automatically saved in readable JSON files in the user's local application data directory:
- **Windows Path**: `%LOCALAPPDATA%\StudentManagementSystem\data\`
  - `students.json`: Student profiles.
  - `marks.json`: Subject course scores and evaluations.
  - `attendance.json`: Roll-call logs.
  - `.app.lock`: Active session file mutex lock.

> [!TIP]
> All changes persist across restarts. Even if the application crashes or the PC restarts, no data is lost.

---

## 🎯 5. College Viva / Demo Walkthrough Script (2 Minutes)

When presenting to evaluators or professors:
1. **Launch**: Double-click [`launch.bat`](file:///c:/Users/MK/Desktop/campuscore/launch.bat). Show the pre-flight diagnostics and click **"🚀 Launch Application"**.
2. **Dashboard**: Point out real-time KPI metrics (student count, average marks, attendance rate).
3. **Student Registration**: Click **Students**, click **"+ Add Student"**, enter a new student, and show how the table and count badge update immediately. Show search filtering by typing in the search box.
4. **Marks Entry**: Click **Marks**, select the new student, click **"+ Add Subject Mark"**, enter `92` marks, and show how the letter grade `A+` and average update dynamically.
5. **Attendance**: Click **Attendance**, click **"✓ Mark All Present"**, and then double-click a row to toggle to `Absent`. Show the session attendance percentage update in real time.
6. **Data Persistence**: Close the application. Reopen it with [`run.bat`](file:///c:/Users/MK/Desktop/campuscore/run.bat). Show that all created records persist intact.
7. **Storage Folder**: In **Settings**, click **"📂 Open Data Directory"** to show the underlying JSON database files in Windows Explorer.
