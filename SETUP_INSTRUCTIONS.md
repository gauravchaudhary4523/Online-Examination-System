# Online Exam GUI with Auth - Setup & Run Instructions

## Overview
This is a JavaFX-based Online Exam application with user authentication, exam management, and a new **timer feature** for each exam and **score tracking** for progress monitoring.

### New Features Added
1. **Exam Timer**: Each exam has a configurable duration (in minutes) with a countdown timer displayed during the exam. The timer color changes based on remaining time (green > 5 min, orange 1-5 min, red < 1 min). When time expires, the exam is automatically submitted.

2. **Score Tracking & Progress**: User scores are saved to the database after each exam submission. Students can view their exam history, including:
   - Exam name and attempt date
   - Score obtained and total points
   - Percentage score
   - Total attempts and average score across all exams
   - Best score achieved

## System Requirements

- **Java**: JDK 17 or higher
- **Maven**: Version 3.6 or higher
- **Operating System**: Windows, macOS, or Linux
- **JavaFX**: Version 20 (included in Maven dependencies)
- **SQLite**: Used for local database (automatically created)

## Installation & Setup

### Step 1: Verify Java Installation

Open your terminal/command prompt and run:

```bash
java -version
```

You should see Java 17 or higher. If not installed, download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or use OpenJDK.

### Step 2: Verify Maven Installation

```bash
mvn -v
```

If Maven is not installed, download from [Apache Maven](https://maven.apache.org/download.cgi) and add it to your PATH.

### Step 3: Navigate to Project Directory

```bash
cd c:\Users\pc\Downloads\online-exam-gui-with-auth
```

Or navigate to wherever you've extracted the project.

### Step 4: Clean and Build the Project

```bash
mvn clean compile
```

This command will:
- Clean any previous builds
- Download all dependencies
- Compile the Java source code
- Create the database schema (SQLite)

**Expected Output**: You should see `BUILD SUCCESS` at the end.

### Step 5: Run the Application

```bash
mvn javafx:run
```

This will start the JavaFX application. A window will open with the login/registration screen.

## Using the Application

### Initial Login

When you first run the application:

1. **Default Credentials** (Admin Account):
   - Username: `admin`
   - Password: `admin`

2. Click **"Login"** button

### Main Screen Features

After login, you'll see the main exam list screen with:

- **Filter by Subject**: Use the dropdown to filter exams by subject (Java, Math, General Knowledge)
- **Refresh Button**: Reload the exam list
- **Available Exams**: List of all exams
- **Take Exam Button**: Select an exam and click to start it
- **View Scores Button**: View your exam history and progress
- **Create Exam Button**: Create new exams (admin feature)
- **Logout Button**: Return to login screen

### Taking an Exam

1. Select an exam from the list
2. Click **"Take Exam"**
3. The exam window will show:
   - Exam title and subject
   - **Countdown Timer** (top right) showing remaining time in MM:SS format
   - All questions with multiple choice options
   - **Submit Exam** button

#### Timer Behavior:
- **Green**: More than 5 minutes remaining
- **Orange**: 1-5 minutes remaining
- **Red**: Less than 1 minute remaining
- **Auto-submit**: When time reaches 0, exam is automatically submitted

#### Answering Questions:
- Select one radio button per question
- Unanswered questions receive 0 points
- Leave blank if unsure (only correct answers count)

#### Submitting:
- Click **"Submit Exam"** when done (or wait for auto-submit)
- You'll see your score, total points, and percentage
- Score is automatically saved to your progress history

### Viewing Your Score History

1. After logging in, click **"View Scores"** button
2. You'll see a table with:
   - Exam name
   - Score obtained / Total points
   - Percentage score
   - Attempt date and time
3. At the top, statistics show:
   - Total exam attempts
   - Average percentage across all exams
   - Best score achieved

### Creating New Exams (Admin Feature)

1. Click **"Create Exam"** button
2. Fill in:
   - Exam title
   - Subject (select from dropdown)
   - Duration in minutes
   - Questions with options
3. Click **"Save Exam"**

The new exam will appear in the list for all users.

## Sample Data

The application comes with pre-loaded sample exams:

1. **Java Basics (Java Subject)** - 15 minutes
   - 4 multiple choice questions
   - 2 points each

2. **Basic Math Quiz (Math Subject)** - 10 minutes
   - 3 multiple choice questions
   - 1 point each

3. **General Knowledge Quiz (General Knowledge Subject)** - 12 minutes
   - 3 multiple choice questions
   - 1 point each

## Database

The application uses SQLite for local data storage. The database file (`exam.db`) is created in the project directory.

### Database Tables:
- `users` - User login credentials
- `subject` - Exam subjects
- `exam` - Exam details (including duration)
- `question` - Exam questions
- `option_tbl` - Multiple choice options
- `user_scores` - User exam scores and attempts

**Note**: Delete `exam.db` to reset the database (useful for testing).

## Troubleshooting

### Application won't start

1. **Check Java version**: Ensure you have Java 17+
   ```bash
   java -version
   ```

2. **Check Maven**: Ensure Maven is installed and in PATH
   ```bash
   mvn -v
   ```

3. **Clean and rebuild**:
   ```bash
   mvn clean compile
   ```

### Database errors

1. If you encounter database errors, delete `exam.db` file:
   ```bash
   del exam.db
   ```

2. Run the app again - it will recreate the database with fresh sample data

### Port conflicts (if running on custom port)

The application uses an embedded SQLite database, so there are no port conflicts.

### Maven build issues

1. Clear Maven cache:
   ```bash
   rmdir /s /q %USERPROFILE%\.m2\repository
   ```

2. Try building again:
   ```bash
   mvn clean compile
   ```

## Project Structure

```
online-exam-gui-with-auth/
├── src/main/java/com/example/onlineexam/
│   ├── MainApp.java                 # Entry point
│   ├── db/
│   │   └── Database.java            # Database initialization & schema
│   ├── dao/
│   │   ├── ExamDao.java             # Exam database operations
│   │   ├── SubjectDao.java          # Subject database operations
│   │   ├── UserDao.java             # User database operations
│   │   └── ScoreDao.java            # Score database operations (NEW)
│   ├── model/
│   │   ├── Exam.java                # Exam model (with duration field)
│   │   ├── Question.java            # Question model
│   │   ├── Option.java              # Multiple choice option model
│   │   ├── Subject.java             # Subject model
│   │   ├── User.java                # User model
│   │   └── Score.java               # Score model (NEW)
│   └── ui/
│       ├── MainApp.java             # Application entry
│       ├── LoginRegisterView.java   # Login/Register screen
│       ├── LoginView.java
│       ├── RegisterView.java
│       ├── ExamListView.java        # Main exam list (updated with View Scores button)
│       ├── TakeExamView.java        # Exam taking screen (with timer & score saving)
│       ├── CreateExamView.java      # Exam creation screen
│       └── ScoresView.java          # Score history & progress (NEW)
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

## Key Classes & Features

### Timer Implementation (TakeExamView.java)
- `Timeline` animation for countdown
- Updates every second
- Color changes based on remaining time
- Auto-submit functionality

### Score Storage (ScoreDao.java)
- Saves scores with timestamp
- Retrieves user score history
- Calculates statistics (average, best score)

### Progress Tracking (ScoresView.java)
- Table view of all exam attempts
- Statistics panel showing:
  - Total attempts
  - Average percentage
  - Best score achieved

## Future Enhancements

Possible features for future versions:
- User registration with email verification
- Question types beyond multiple choice (short answer, essay)
- Exam analytics and detailed reports
- Admin dashboard with statistics
- Question bank and randomization
- Negative marking for wrong answers
- Exam scheduling and notifications
- PDF reports of scores

## Support & Contact

For issues or questions, please refer to the code comments or contact the development team.

---

**Last Updated**: December 21, 2025
**Version**: 1.1 (with Timer & Score Tracking)
