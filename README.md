# Student Management System

A **desktop application** built with **Java Swing** and **MySQL**, featuring a stunning dark-purple glassmorphic UI.

---

## ✨ Features

| Feature | Detail |
|---------|--------|
| **Dashboard** | Live stat cards — Total / Active / Inactive / Graduated |
| **Add Student** | Full form with validation and date pickers |
| **Edit Student** | Pre-filled modal dialog, double-click from table |
| **Delete Student** | Confirmation dialog before hard-delete |
| **Search** | Real-time search across name, email, course, phone |
| **Security** | 100 % PreparedStatements — SQL-injection proof |
| **OOP** | Model / DAO / UI separation with encapsulation & inheritance |
| **Splash Screen** | Animated startup screen |
| **Live Clock** | Real-time clock in the top bar |

---

## 🗂 Project Structure

```
ST/
├── src/
│   └── com/sms/
│       ├── Main.java                   ← entry point + splash
│       ├── model/Student.java          ← entity (encapsulation)
│       ├── db/
│       │   ├── DatabaseManager.java    ← singleton JDBC connection
│       │   └── StudentDAO.java         ← all DB queries (PreparedStatements)
│       ├── util/
│       │   ├── UITheme.java            ← design tokens & factory methods
│       │   └── Validator.java          ← input validation
│       └── ui/
│           ├── MainFrame.java          ← root window + sidebar + topbar
│           ├── DashboardPanel.java     ← stat cards overview
│           ├── StudentTablePanel.java  ← table with CRUD controls
│           ├── StudentForm.java        ← add/edit modal dialog
│           └── ModernScrollBarUI.java  ← custom purple scrollbar
├── database/
│   └── setup.sql                       ← DB schema + sample data
├── lib/                                ← place mysql-connector-java.jar here
├── build.bat                           ← compile & package
├── run.bat                             ← launch the app
└── README.md
```

---

## 🚀 Setup & Run

### Prerequisites

| Requirement | Version |
|-------------|---------|
| JDK | 11 or higher |
| MySQL | 5.7 / 8.x |
| MySQL Connector/J | 8.x |

### Step 1 — Configure database credentials

Open `src/com/sms/db/DatabaseManager.java` and set:

```java
private static final String USER     = "root";       // ← your MySQL username
private static final String PASSWORD = "";            // ← your MySQL password
```

### Step 2 — Add JDBC driver

Download [mysql-connector-java.jar](https://dev.mysql.com/downloads/connector/j/) and place it in `lib\`.

### Step 3 — (Optional) Seed sample data

```bash
mysql -u root -p < database/setup.sql
```

### Step 4 — Build & run

```bat
build.bat        # compiles + creates SMS.jar
run.bat          # launches the app
```

Or run directly:

```bash
java -cp "SMS.jar;lib/mysql-connector-java.jar" com.sms.Main
```

> **Note:** The app automatically creates the `student_management` database and `students` table on first launch if they don't exist.

---

## 🎨 UI Theme

| Element | Value |
|---------|-------|
| Background | `#0F0F1A` (deep dark) |
| Cards | `#16162A` |
| Sidebar | `#0A0A14` |
| Accent | `#7C3AED` → `#368CE8` (purple-to-blue gradient) |
| Font | Segoe UI |

---

## 🔒 Security

All database operations use **`PreparedStatement`** with parameterised queries — user input is never concatenated into SQL strings.

---

## 📐 OOP Principles Applied

- **Encapsulation** — `Student` model with private fields and getters/setters
- **Separation of Concerns** — Model / DAO / UI layers
- **Inheritance** — Custom Swing component overrides (`navButton`, `statCard`, `ModernScrollBarUI`)
- **Singleton Pattern** — `DatabaseManager` for single shared connection

---

## 📈 Progress Tracking Module (FitFlow Pro v4.0)

Enterprise progress tracking integrated with members, dashboards, workouts, and nutrition.

### Database — `progress_records`

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Progress record ID |
| member_id | INTEGER FK | Linked member |
| record_date | DATE | Measurement date |
| current_weight, target_weight, bmi | REAL | Core metrics |
| body_fat_percentage, muscle_mass | REAL | Composition |
| chest, waist, hips, left_arm, right_arm, left_leg, right_leg | REAL | Measurements (cm) |
| calories_burned | INTEGER | Activity |
| workout_completed | INTEGER | 0/1 flag |
| trainer_notes, member_notes | TEXT | Notes |
| created_at, updated_at | TIMESTAMP | Audit fields |

**Setting:** `members_can_edit_measurements` (default `false`) — configurable in Admin → Settings.

### New classes

| Layer | Class |
|-------|-------|
| Model | `com.sms.model.Progress` |
| DAO | `com.sms.db.ProgressDAO` |
| Service | `com.sms.service.ProgressService` |
| UI | `AdminProgressPanel`, `MemberProgressPanel`, `ProgressForm` |
| Components | `ProgressRing`, `TrendChart` |

### Features

- **Admin:** CRUD progress records, filter by member/date, compare vs previous entry, trainer notes, analytics
- **Member:** View trends (weight, BMI, body fat), goal progress ring, timeline, personal notes
- **Dashboards:** Admin and member dashboards show live progress statistics
- **Goals:** Weight Loss, Weight Gain, Muscle Gain, Maintenance — progress % adapts automatically
