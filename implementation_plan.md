# Student Management System - Implementation Plan

## Architecture
- **Language**: Java 11+
- **UI Framework**: Java Swing with FlatLaf (modern flat look & feel)
- **Database**: MySQL via JDBC
- **Build**: Plain Java with external JARs

## Package Structure
```
com.sms/
├── model/         Student.java
├── db/            DatabaseManager.java, StudentDAO.java
├── ui/            MainFrame.java, StudentForm.java, StudentTablePanel.java, DashboardPanel.java
├── util/          Validator.java, UITheme.java
└── Main.java
```

## Features
1. Dashboard with stats cards
2. Full CRUD (Add / Edit / Delete / Search)
3. Animated sidebar navigation
4. Modern FlatLaf dark theme
5. Input validation + error dialogs
6. Prepared statements everywhere
