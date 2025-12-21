# Online Exam GUI (JavaFX) with Authentication, Subjects, Timer & Score Tracking

## Features (v1.1) - Updated

### New Features
- ✅ **Exam Timer**: Countdown timer for each exam with auto-submission
- ✅ **Score Tracking**: Store exam scores with timestamp  
- ✅ **Progress Dashboard**: View exam history and performance statistics

### Existing Features
- User registration and login (username/password in SQLite)
- Subjects table; exams linked to subjects
- Creating exams with questions and multiple choice options
- Questions associated with exams

## How to run
1. Install JDK 17+ and Maven.
2. From the project folder run:
   ```bash
   mvn clean compile
   mvn javafx:run
   ```
3. Default login credentials: **admin** / **admin**

## Documentation
- `SETUP_INSTRUCTIONS.md` - Complete setup and usage guide
- `QUICKSTART.md` - Quick reference guide  
- `IMPLEMENTATION_SUMMARY.md` - Technical implementation details
- `CHANGES.md` - Summary of all changes

## What's New in v1.1

### Exam Timer Feature
- Configurable duration per exam (in minutes)
- Real-time countdown display (MM:SS format)
- Color-coded visual feedback:
  - 🟢 Green: More than 5 minutes
  - 🟠 Orange: 1-5 minutes
  - 🔴 Red: Less than 1 minute
- Auto-submission when time expires
- User notification on timeout

### Score Tracking & Progress
- Scores automatically saved to database after submission
- View complete exam history with details
- Statistics display:
  - Total exam attempts
  - Average percentage across all exams
  - Best score achieved
- Detailed score table with exam name, score, percentage, attempt date

## Database
- Local SQLite (`exam.db`) - auto-created on first run
- Tables: users, subject, exam, question, option_tbl, user_scores (new)
- Pre-loaded with sample exams and data

## Sample Exams
- Java Basics (15 min) - 4 questions, 2 pts each
- Basic Math Quiz (10 min) - 3 questions, 1 pt each
- General Knowledge (12 min) - 3 questions, 1 pt each

## Project Structure
```
src/main/java/com/example/onlineexam/
├── MainApp.java           # Entry point
├── db/Database.java       # Schema & sample data
├── model/
│   ├── User.java
│   ├── Exam.java (updated with duration)
│   ├── Question.java
│   ├── Option.java
│   ├── Subject.java
│   └── Score.java (NEW)
├── dao/
│   ├── UserDao.java
│   ├── ExamDao.java (updated)
│   ├── SubjectDao.java
│   └── ScoreDao.java (NEW)
└── ui/
    ├── LoginRegisterView.java
    ├── LoginView.java
    ├── RegisterView.java
    ├── ExamListView.java (updated)
    ├── TakeExamView.java (updated with timer)
    ├── CreateExamView.java
    └── ScoresView.java (NEW)
```

**Version**: 1.1 - Timer & Score Tracking  
**Status**: ✅ Production Ready  
**Last Updated**: December 21, 2025
