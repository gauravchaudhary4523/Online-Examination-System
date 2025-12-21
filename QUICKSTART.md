# Quick Start Guide - Online Exam GUI with Timer & Score Tracking

## What's New?
✅ **Exam Timer** - Each exam has a countdown timer that auto-submits when time expires  
✅ **Score Tracking** - Your scores are saved and you can view your progress history  
✅ **Progress Dashboard** - View all your exam attempts, statistics, and improvements

## Quick Setup (3 Steps)

### 1. Open Terminal/Command Prompt
Navigate to the project folder:
```bash
cd c:\Users\pc\Downloads\online-exam-gui-with-auth
```

### 2. Build the Project
```bash
mvn clean compile
```
Expected: "BUILD SUCCESS"

### 3. Run the Application
```bash
mvn javafx:run
```
A window will open - you're ready to go!

## Login Credentials
- **Username**: admin
- **Password**: admin

## How to Use

### Taking an Exam
1. Select an exam from the list
2. Click **"Take Exam"**
3. Watch the timer count down (top-right corner)
4. Answer the questions
5. Click **"Submit Exam"** or wait for auto-submit
6. Your score is saved automatically!

### Checking Your Scores
1. Click **"View Scores"** button
2. See all your exam attempts with:
   - Exam name
   - Score & percentage
   - Attempt date & time
   - Statistics (total attempts, average score, best score)

## Sample Exams Available
- **Java Basics** (15 minutes) - 4 questions
- **Basic Math Quiz** (10 minutes) - 3 questions  
- **General Knowledge** (12 minutes) - 3 questions

## Timer Colors
- 🟢 **Green** - More than 5 minutes left
- 🟠 **Orange** - 1-5 minutes left
- 🔴 **Red** - Less than 1 minute left

## Troubleshooting

**App won't start?**
- Make sure Java 17+ is installed: `java -version`
- Clear database: Delete `exam.db` file, restart app

**Timer not showing?**
- Check that exam duration is set (default: 60 minutes)

**Scores not saving?**
- Make sure you're logged in
- Check database permissions

## Files to Know About
- `SETUP_INSTRUCTIONS.md` - Detailed setup & usage guide
- `IMPLEMENTATION_SUMMARY.md` - Technical implementation details
- `exam.db` - Local SQLite database (auto-created)
- `pom.xml` - Maven configuration

## Need More Details?
See `SETUP_INSTRUCTIONS.md` for comprehensive documentation.

---

**Ready to take your first exam? Login with admin/admin and start now!**
