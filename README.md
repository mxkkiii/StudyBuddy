# StudyBuddy: Personal Study Planner and Progress Tracker

**OOP 101 – Object-Oriented Programming** · Computer Science Department · 1st Semester, AY 2026–2027
**Batangas State University – The National Engineering University, Alangilan Campus**
College of Informatics and Computing Sciences

---

## Project Title

**StudyBuddy: Personal Study Planner and Progress Tracker**

## Project Description

StudyBuddy is a Java-based desktop application with a graphical user interface that consolidates a student's subjects, tasks, deadlines, and study sessions in a single planner. Each task is classified as an assignment, quiz, exam, or reading, and is recorded with a deadline, estimated study hours, and a difficulty level.

Using these data, StudyBuddy:

- ranks every pending task with a rule-based priority score,
- builds a day-by-day study schedule from the hours the student has available,
- warns about tasks that are near or past their deadline,
- records study sessions and completed tasks, and
- produces a weekly progress report.

The **What-If Simulator** allows the student to evaluate a proposed change (for example, postponing a task or skipping a study day) using a temporary copy of the plan. The effects on deadlines and workload are presented before any commitment is made, and the saved plan is modified only if the student explicitly elects to apply the scenario.

## Problem Being Addressed

College students manage several subjects at once, each with assignments, quizzes, projects, readings, and exams. These requirements are often scattered across notebooks, sticky notes, group chats, or memory. Without one organized view, students may:

- overlook tasks and miss deadlines,
- resort to last-minute cramming,
- struggle to decide which task deserves attention first when deadlines, difficulty, and workload compete for limited study hours, and
- have little visibility into how much time they spend on each subject, so neglected subjects go unnoticed.

Students likewise lack a convenient means of assessing the consequences of a decision, such as postponing an assignment or skipping a study session, before making it. StudyBuddy addresses these concerns through a student-focused planner that organizes, ranks, and schedules academic work and enables students to test proposed changes without affecting their actual plan.

## Project Objectives

**General objective:** To develop a Java-based application that helps college students organize, prioritize, schedule, and monitor their academic tasks, while allowing them to simulate possible schedule changes before committing to them.

**Specific objectives:**

1. Organize subjects, academic tasks, deadlines, estimated study hours, and difficulty levels in one planner.
2. Rank pending tasks using a rule-based priority score based on task type, deadline proximity, and difficulty.
3. Generate a day-by-day study schedule using the student's available study hours, splitting larger tasks across days when needed.
4. Identify tasks that are nearing or past their deadlines and warn when a task may not be completed on time.
5. Provide a What-If Scenario simulator that compares the original schedule with a temporary modified schedule and shows possible deadline and workload effects.
6. Record completed tasks and study sessions, then produce a weekly progress report showing completed work and study hours per subject.
7. Save and reload planner information through local text/CSV files.
8. Demonstrate object-oriented programming concepts through a practical Java application.

**Sustainable Development Goals supported:**

- **SDG 4 (Target 4.3):** helping students manage coursework and finish their tertiary education.
- **SDG 3 (Target 3.4):** reducing stress from last-minute cramming and missed deadlines.

## Target Users

| Target user | How they use the system |
| --- | --- |
| **College student** | Adds and manages subjects and tasks; views ranked priorities; generates a daily study schedule; checks deadline alerts; marks tasks complete; logs study sessions; runs What-If scenarios to test postponements or missed study time; and views progress reports. |

## Main Features

| Feature | Description |
| --- | --- |
| **Subject and task management** | Create subjects and add assignments, quizzes, exams, and reading tasks with a deadline, estimated hours, and a difficulty level (1–5). Tasks and subjects can be edited, searched, and deleted. |
| **Input validation** | Empty titles, missing deadlines, non-positive or excessive hours, and out-of-range difficulty values are rejected, and an error message prompts the student to enter acceptable information. |
| **Priority ranking** | Each task gets a score: `(task-type weight × 2) + urgency + difficulty`, where `urgency = max(0, 10 − days left)`. Type weights are Exam 5, Assignment 4, Quiz 3, Reading 1. Tasks due today or already late receive a large bonus so they always rank first. Scores map to Critical, High, Medium, and Low levels. |
| **Study schedule generator** | Uses the student's available daily hours to build a day-by-day plan. The highest-priority task is scheduled first, and a task that does not fit is split across several days. Each task is marked **On track**, **Delayed**, or **Impossible**. |
| **Deadline alerts** | Lists tasks that are due soon (within 3 days by default), due today, or overdue, and flags tasks that may not be completed in time. |
| **Task completion and session logging** | Mark tasks as completed and log study sessions (date, hours, notes) against a task. |
| **What-If Scenario simulator** | Runs a scenario on a temporary copy of the plan: skip a study day, reduce or increase study hours, postpone a task, or prioritize another subject. Results are shown for optimistic, expected, and pessimistic duration assumptions, comparing the original and simulated schedules. The student can then **apply** the changes to the actual plan or discard them. |
| **Weekly progress report** | Shows study hours, completed, pending, and overdue tasks, and hours per subject for a chosen period (last 7 days, last 30 days, this week, or a custom range). Data can be exported to CSV, and a Python script generates the report from the exported files. |
| **Data persistence** | Saves subjects, tasks, sessions, settings, and plan adjustments to local CSV/text files automatically, and reloads them on the next run. The previous version of each file is kept as a `.bak` backup. |
| **Dashboard and settings** | A dashboard summarizes study hours, completed, pending, and overdue tasks, today's schedule, upcoming deadlines, and recent sessions. Settings hold the student profile and default daily study hours. |

## Technologies Used

| Technology | Purpose |
| --- | --- |
| **Java (JDK 11 or newer)** | Main application: model, scheduling, simulation, and storage logic. |
| **Java Swing** | Graphical user interface (dark-themed desktop interface). |
| **Python 3** | Weekly progress report script, launched from Java through `ProcessBuilder`. |
| **CSV / text files** | Local data storage using `FileWriter` and `BufferedReader`. |
| **Git and GitHub** | Version control and team collaboration. |

## Team Members and Roles

**Team name:** Voltes Five (Team 5) · **Section:** CS-2105
**Instructor:** Ms. Fatima Marie P. Agdon, MSCS

| No. | SR-Code | Name | Role and responsibilities |
| --- | --- | --- | --- |
| 1 | 25-09524 | Buendia, Beverly Rose T. | **Project Leader.** Coordinates team activities, helps define project requirements, and reviews the overall proposal and documentation. |
| 2 | 25-07947 | Dalisay, Chris David L. | **Documentation.** Prepares and maintains project documentation, written descriptions, diagrams, and supporting materials. |
| 3 | 25-08084 | Holgado, Mark Joseph P. | **Lead Programmer.** Leads Java implementation; develops the core classes, scheduling logic, and integration of project features. |

## OOP Concepts Demonstrated

| Concept | How it is used in StudyBuddy |
| --- | --- |
| **Classes and objects** | The planner's entities are modeled as classes: `Student`, `StudyPlanner`, `Subject`, `StudyItem` and its subclasses, `StudySession`, `WhatIfSimulator`, `SimulationResult`, and others. Objects hold the data and behavior for each student, subject, task, session, and simulation. |
| **Encapsulation** | Fields in `Student`, `Subject`, and `StudyItem` are private and accessed through getters and setters. Validation (title, deadline, hours, difficulty) is enforced before values are stored. |
| **Inheritance** | `Assignment`, `Quiz`, `Exam`, and `ReadingTask` extend the abstract class `StudyItem` and inherit its shared fields and behavior. Each adds its own data (for example, `Exam` stores coverage topics and `Assignment` stores a submission format). |
| **Polymorphism** | Each `StudyItem` subclass overrides `calculatePriority()` with its own task-type weight. The planner and scheduler work with `StudyItem` references, so one scheduling loop handles every task type. |
| **Abstraction** | `StudyItem` declares abstract operations such as `calculatePriority()`, `getDetails()`, and `copy()`, hiding how each task type implements them. |
| **Interfaces** | `Schedulable` (deadline and estimated hours) and `Exportable` (CSV output) are implemented by task, subject, session, and schedule classes. `StudyItem` also implements `Comparable`. |
| **Method overloading** | Methods such as `addSubject()`, `addAssignment()`, `addTask()`, `logSession()`, `getDeadlineAlerts()`, and `calculatePriority()` have overloaded versions (for example, with or without a date, description, or optional fields). |
| **Composition and association** | A `Student` has a `StudyPlanner`; the planner contains `Subject`s; each subject contains its `StudyItem`s; a `StudySession` is associated with the task it was spent on. |
| **Exception handling** | A custom exception hierarchy rooted in `StudyBuddyException` includes `InvalidInputException`, `InvalidDeadlineException`, `InvalidStudyHoursException`, `SubjectNotFoundException`, `TaskNotFoundException`, `DataStorageException`, and `ReportException`. The interface handles these exceptions and displays informative messages instead of terminating abruptly. |
| **Collections and enums** | Java collections (`ArrayList`, `HashMap`, `PriorityQueue`) store subjects, tasks, sessions, and schedules. Enums define `TaskType`, `Priority`, `TaskStatus`, `Feasibility`, `ScenarioType`, and `OutcomeType`. |
| **File I/O** | `FileManager` saves and loads data with `FileWriter` and `BufferedReader`, writing to a temporary file first and keeping a `.bak` copy of the previous version. |
| **Copying for safe simulation** | Tasks are copied through a copy constructor (`copy()`). The scheduler and `WhatIfSimulator` work only on the copies, so the real plan is never changed unless the student applies the scenario. |
| **Another language (Python)** | `weekly_report.py` builds the weekly progress report from exported CSV files, started from Java by `PythonReportRunner` using `ProcessBuilder`. |

## Instructions for Running the Program

### Requirements

- **JDK 11 or newer** (check with `java -version` and `javac -version`)
- **Python 3** (only needed for the *Generate Python report* button; `matplotlib` is optional and is used for the bar chart: `pip install matplotlib`)

### Steps

1. **Clone the repository** and open a terminal in the project folder:

   ```bash
   git clone https://github.com/mxkkiii/StudyBuddy.git
   cd StudyBuddy
   ```

2. **Compile** the Java source files into an `out` folder.

   macOS / Linux / Git Bash:

   ```bash
   mkdir -p out
   javac -d out $(find src studybuddy_02_final_oop/src -name '*.java' ! -path 'src/studybuddy/Main.java')
   ```

   Windows PowerShell:

   ```powershell
   mkdir out -Force
   javac -d out (Get-ChildItem -Path src, studybuddy_02_final_oop\src -Recurse -Filter *.java | Where-Object { $_.Name -ne 'Main.java' }).FullName
   ```

3. **Run** the application from the project folder (so the `data` folder and `python/weekly_report.py` can be found):

   ```bash
   java -cp out studybuddy.ui.StudyBuddyApp
   ```

   To use a different data folder, pass its name: `java -cp out studybuddy.ui.StudyBuddyApp myfolder`

4. On first launch, enter the student's name and course in the welcome window. The sidebar may then be used to add **Subjects** and **Tasks**, generate a **Study Schedule**, log **Study Sessions**, run the **What-If Simulator**, and view **Progress Reports**. Changes are saved automatically in the `data` folder.

## Sample Screenshots

**Dashboard**: study overview with hours, completed, pending, and overdue tasks.
![Dashboard](StudyBuddy_Screenshots/DASHBOARD.png)

**Welcome window**: shown on first launch.
![Welcome window](StudyBuddy_Screenshots/LOG%20WINDOW.png)

**Subjects**
![Subjects](StudyBuddy_Screenshots/SUBJECTS.png)

**Tasks**: ranked task list with priority levels.
![Tasks](StudyBuddy_Screenshots/TASKS.png)

**Study Schedule**: day-by-day plan built from available hours.
![Study Schedule](StudyBuddy_Screenshots/STUDY%20SCHEDULE.png)

**Study Sessions**
![Study Sessions](StudyBuddy_Screenshots/STUDY%20SESSIONS.png)

**Progress Reports**: study hours per subject and session history, with CSV export and Python report.
![Progress Reports](StudyBuddy_Screenshots/PROGRESS%20REPORT.png)

**What-If Simulator**: test a change before applying it to the real plan.
![What-If Simulator](StudyBuddy_Screenshots/WHAT-IF%20SIMULATOR.png)

**Settings**
![Settings](StudyBuddy_Screenshots/SETTING.png)

## Known Limitations

- The application is designed for a **single user per local data file**.
- The priority score is a rule-based guide and does not guarantee an optimal study plan.
- Deadline alerts are shown **inside the application only**; phone and email notifications are not included.
- The system does not connect to a school Learning Management System (LMS), official class schedules, or other school databases.
- Data is stored locally; **cloud synchronization across devices is not included**.
- What-If results are estimates based on the recorded tasks, deadlines, estimated hours, available study time, and scenario inputs. They do not predict real-life events.
- A What-If simulation does not change the saved plan unless the student explicitly chooses to apply the scenario.
- The weekly progress report requires Python 3 to be installed (and `matplotlib` for the bar chart).
- StudyBuddy is a planning aid and does not replace the student's own judgment.

## Future Improvements

- Deadline notifications through email or mobile push messages
- Multi-user support with separate profiles
- Integration with school class schedules or an LMS
- Cloud synchronization of planner data across devices
- A mobile version of the application

## Project Contributors

| Name | Role | GitHub |
| --- | --- | --- |
| Beverly Rose T. Buendia | Project Leader | [@bevsss18](https://github.com/bevsss18) |
| Chris David L. Dalisay | Documentation | [@sirchdvdl](https://github.com/sirchdvdl) |
| Mark Joseph P. Holgado | Lead Programmer | [@mxkkiii](https://github.com/mxkkiii) |

---

*Leading Innovations, Transforming Lives, Building the Nation*
