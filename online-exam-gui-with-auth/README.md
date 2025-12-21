# Online Exam GUI (JavaFX) with Authentication & Subjects

## Features added
- User registration and login (simple username/password stored in SQLite).
- Subjects table; exams are linked to subjects.
- Creating an exam requires selecting a subject.
- Questions are associated with an exam (hence with subject).

## How to run
1. Install JDK 17+ and Maven.
2. From the project folder run:
   ```
   mvn -U clean install
   mvn javafx:run
   ```
