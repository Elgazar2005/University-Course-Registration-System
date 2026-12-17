# University Course Registration System

## Project Overview

A Java-based University Course Registration System developed using Object-Oriented Programming (OOP) principles.

The system allows students to browse available courses, register for sections, drop enrollments, and view their weekly timetables. Registrars can manage courses, sections, and semester registration settings.

## Project Features

### Student
- Browse available courses.
- View course details and prerequisites.
- Register for course sections.
- Drop course enrollments.
- View weekly timetable.

### Registrar
- Manage course catalog.
- Manage course sections.
- Manage section capacities and schedules.
- Configure semester registration dates.

## Technology Stack

- Java (JDK 21)
- Java Swing
- Object-Oriented Programming (OOP)
- Git & GitHub

## UI Complexity

**Intermediate Desktop GUI**

The system will use Java Swing to provide interactive dashboards, forms, tables, and dialogs for students and registrars.

## Project Structure

```text
src/
├── app/
│   └── App.java
├── model/
├── service/
└── ui/
    ├── LoginFrame.java
    ├── student/
    └── registrar/
```

## How to Run

1. Install JDK 21 or a compatible version.
2. Clone this repository.
3. Open the project in Visual Studio Code.
4. Compile the Java source files:

```powershell
javac -d bin (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

5. Run the application:

```powershell
java -cp bin app.App
```

## Team Members

- Omar Ahmed Elgazar
- Malak Mohamed Metwally
- Laila Mohamed Aldweek
- Shaza Kazem

## Project Status

Phase 2 – Design and Implementation.

