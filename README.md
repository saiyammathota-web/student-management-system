# Student Management System (Java, Console)

A menu-driven console app for managing students, courses, enrollments, grades/GPA, and attendance.
Data is kept in memory, so it resets each time the program exits.

## Features

- **Students**: add, list, view details, update, delete, search/filter (by name and/or department)
- **Courses**: add, list, update, delete (unique course codes enforced)
- **Enrollments & grades**: enroll students, assign/update/clear grades, view transcripts and credit-weighted GPA, view course rosters, remove enrollments
- **Attendance**: mark Present/Absent/Late by student + course + date, view records by student/course, view summary with attendance rate
- Deleting a student or course also cleans up related enrollments and attendance records
- Optional sample data on startup

Grade points: A=4.0, A-=3.7, B+=3.3, B=3.0, B-=2.7, C+=2.3, C=2.0, C-=1.7, D+=1.3, D=1.0, D-=0.7, F=0.0.
GPA is weighted by course credits and only includes graded enrollments. Attendance rate counts Present and Late as attended.

## Requirements

- JDK 17 or newer (tested with JDK 27)

## Build and run

From this folder in PowerShell:

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName })
java -cp out com.sms.Main
```

If `out` already exists, `mkdir` will report an error you can ignore, or use:

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
```

## Project structure

```
src/
  com/sms/
    Main.java                    entry point
    model/
      Student.java
      Course.java
      Enrollment.java
      AttendanceRecord.java
      AttendanceStatus.java
    service/
      StudentService.java        CRUD + search
      CourseService.java         course catalog
      EnrollmentService.java     enrollments, grades, GPA
      AttendanceService.java     attendance + summary
    ui/
      ConsoleUI.java             menus and console output
    util/
      InputUtil.java             safe input/validation helpers
      DataSeeder.java            optional demo data
```

## Typical flow

1. Answer `y` at startup to load sample data.
2. Open **Students > List all students** to see IDs.
3. Open **Courses > List all courses** to see course IDs.
4. Use **Enrollments & Grades > View student transcript & GPA** to inspect a student.
5. Use **Attendance > Mark attendance** and then **Attendance summary**.
