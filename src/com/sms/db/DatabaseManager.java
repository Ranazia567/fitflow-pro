package com.sms.db;

import com.sms.util.PasswordHasher;

import java.sql.*;

/**
 * Singleton DB manager for FitFlow Pro.
 * Manages a shared SQLite connection and initializes all schema tables.
 */
public class DatabaseManager {

    private static final String DATABASE = "fitflow.db";
    private static final String URL = "jdbc:sqlite:" + DATABASE;

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
            } catch (ClassNotFoundException e) {
                throw new SQLException("SQLite JDBC Driver not found.", e);
            }
        }
        return connection;
    }

    public void initializeSchema() throws SQLException {
        try { Class.forName("org.sqlite.JDBC"); }
        catch (ClassNotFoundException e) { throw new SQLException("SQLite JDBC Driver not found.", e); }

        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("PRAGMA foreign_keys = ON");

            // ── Members ────────────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS members (
                    id                INTEGER PRIMARY KEY AUTOINCREMENT,
                    username          VARCHAR(50)  NOT NULL UNIQUE,
                    password          VARCHAR(255) NOT NULL,
                    full_name         VARCHAR(100) NOT NULL,
                    email             VARCHAR(100),
                    phone             VARCHAR(20),
                    age               INTEGER,
                    gender            VARCHAR(20),
                    height            REAL,
                    current_weight    REAL,
                    goal_weight       REAL,
                    bmi               REAL,
                    body_fat          REAL,
                    membership_plan   VARCHAR(50),
                    joining_date      DATE,
                    expiry_date       DATE,
                    goal              VARCHAR(50) DEFAULT 'Maintenance',
                    workout_plan_id   INTEGER DEFAULT 0,
                    nutrition_plan_id INTEGER DEFAULT 0,
                    status            VARCHAR(20) DEFAULT 'Active',
                    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");

            // ── Attendance ─────────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS attendance (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    member_id   INTEGER NOT NULL,
                    date        DATE    NOT NULL,
                    check_time  TIME    NOT NULL,
                    status      VARCHAR(20) DEFAULT 'Present',
                    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE,
                    UNIQUE(member_id, date)
                )""");

            // ── Workout Plans ──────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS workout_plans (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        VARCHAR(100) NOT NULL,
                    description TEXT,
                    difficulty  VARCHAR(20) DEFAULT 'Intermediate',
                    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");

            // ── Workout Exercises ──────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS workout_exercises (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    plan_id       INTEGER NOT NULL,
                    week_day      INTEGER NOT NULL,
                    exercise_name VARCHAR(100) NOT NULL,
                    sets          INTEGER DEFAULT 3,
                    reps          VARCHAR(20) DEFAULT '10-12',
                    rest_seconds  INTEGER DEFAULT 60,
                    difficulty    VARCHAR(20) DEFAULT 'Intermediate',
                    notes         TEXT,
                    FOREIGN KEY (plan_id) REFERENCES workout_plans(id) ON DELETE CASCADE
                )""");

            // ── Nutrition Plans ────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS nutrition_plans (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        VARCHAR(100) NOT NULL,
                    category    VARCHAR(50)  NOT NULL,
                    calories    INTEGER DEFAULT 2000,
                    protein_g   REAL DEFAULT 150,
                    carbs_g     REAL DEFAULT 200,
                    fat_g       REAL DEFAULT 70,
                    fiber_g     REAL DEFAULT 25,
                    water_ml    INTEGER DEFAULT 2500,
                    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");

            // ── Nutrition Meals ────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS nutrition_meals (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    plan_id     INTEGER NOT NULL,
                    meal_type   VARCHAR(20) NOT NULL,
                    foods       TEXT,
                    description TEXT,
                    calories    INTEGER DEFAULT 0,
                    FOREIGN KEY (plan_id) REFERENCES nutrition_plans(id) ON DELETE CASCADE
                )""");

            // ── Payments ───────────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS payments (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    member_id   INTEGER NOT NULL,
                    amount      REAL    NOT NULL,
                    plan        VARCHAR(50),
                    paid_date   DATE,
                    due_date    DATE,
                    status      VARCHAR(20) DEFAULT 'Paid',
                    notes       TEXT,
                    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
                )""");

            // ── App Settings ───────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS settings (
                    key   VARCHAR(50) PRIMARY KEY,
                    value TEXT
                )""");

            // ── Halal Foods ────────────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS halal_foods (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    name          VARCHAR(100) NOT NULL UNIQUE,
                    category      VARCHAR(50),
                    calories      INTEGER,
                    protein       REAL,
                    carbs         REAL,
                    fat           REAL,
                    fiber         REAL,
                    sugar         REAL DEFAULT 0,
                    serving_size  VARCHAR(50),
                    suitable_goal VARCHAR(100),
                    meal_type     VARCHAR(100)
                )""");
            migrateHalalFoodColumns(conn);

            // ── Motivation Quotes ──────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS motivation_quotes (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    text        TEXT NOT NULL,
                    category    VARCHAR(50) NOT NULL,
                    status      VARCHAR(20) DEFAULT 'Active',
                    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )""");

            // ── Membership Plans ───────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS memberships (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    name            VARCHAR(50) NOT NULL,
                    price           REAL,
                    duration_months INTEGER,
                    benefits        TEXT,
                    status          VARCHAR(20) DEFAULT 'Active'
                )""");

            // ── Progress Records ───────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS progress_records (
                    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                    member_id           INTEGER NOT NULL,
                    record_date         DATE NOT NULL,
                    current_weight      REAL,
                    target_weight       REAL,
                    bmi                 REAL,
                    body_fat_percentage REAL,
                    muscle_mass         REAL,
                    chest               REAL,
                    waist               REAL,
                    hips                REAL,
                    left_arm            REAL,
                    right_arm           REAL,
                    left_leg            REAL,
                    right_leg           REAL,
                    calories_burned     INTEGER DEFAULT 0,
                    workout_completed   INTEGER DEFAULT 0,
                    trainer_notes       TEXT,
                    member_notes        TEXT,
                    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
                )""");

            // ── Seed: Settings ─────────────────────────────────────────────────
            stmt.executeUpdate("INSERT OR IGNORE INTO settings (key, value) VALUES ('gym_name', 'FitFlow Pro Gym')");
            stmt.executeUpdate("INSERT OR IGNORE INTO settings (key, value) VALUES ('admin_username', 'admin')");
            stmt.executeUpdate("INSERT OR IGNORE INTO settings (key, value) VALUES ('admin_password', 'admin')");
            stmt.executeUpdate("INSERT OR IGNORE INTO settings (key, value) VALUES ('currency', 'USD')");
            stmt.executeUpdate("INSERT OR IGNORE INTO settings (key, value) VALUES ('members_can_edit_measurements', 'false')");

            // ── Seed: Halal Foods (200+ items) ─────────────────────────────────
            HalalFoodSeedData.seedIfNeeded(conn);
            MotivationSeedData.seedIfNeeded(conn);

            // ── Seed: Default Workout Plan (only once) ─────────────────────────
            ResultSet wCheck = stmt.executeQuery("SELECT COUNT(*) FROM workout_plans");
            if (wCheck.next() && wCheck.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO workout_plans (name, description, difficulty) VALUES ('General Fitness Plan', 'A balanced 7-day plan for all fitness levels.', 'Intermediate')");
                ResultSet planRs = stmt.executeQuery("SELECT last_insert_rowid()");
                int pid = planRs.next() ? planRs.getInt(1) : 1;

                // Mon=1 Chest+Triceps
                insertEx(conn, pid, 1, "Bench Press",          4, "8-10",    90, "Intermediate", "Keep back flat on bench");
                insertEx(conn, pid, 1, "Incline DB Press",     3, "10-12",   60, "Intermediate", "Control the descent");
                insertEx(conn, pid, 1, "Tricep Pushdowns",     3, "12-15",   45, "Beginner",     "Keep elbows tucked at sides");
                insertEx(conn, pid, 1, "Dips",                 3, "8-12",    60, "Intermediate", "Lean forward slightly for chest focus");

                // Tue=2 Back+Biceps
                insertEx(conn, pid, 2, "Pull-Ups",             4, "6-10",    90, "Intermediate", "Full range of motion");
                insertEx(conn, pid, 2, "Bent-Over Rows",       4, "8-10",    75, "Intermediate", "Keep back straight");
                insertEx(conn, pid, 2, "Barbell Bicep Curls",  3, "10-12",   60, "Beginner",     "Avoid swinging body");
                insertEx(conn, pid, 2, "Lat Pulldowns",        3, "12",      60, "Beginner",     "Pull bar to upper chest");

                // Wed=3 Legs
                insertEx(conn, pid, 3, "Back Squats",          4, "8-10",   120, "Intermediate", "Depth below parallel");
                insertEx(conn, pid, 3, "Romanian Deadlifts",   3, "10-12",   90, "Intermediate", "Hinge at hips, soft knees");
                insertEx(conn, pid, 3, "Leg Press",            3, "12-15",   75, "Beginner",     "Do not lock out knees");
                insertEx(conn, pid, 3, "Standing Calf Raises", 4, "15-20",   45, "Beginner",     "Full stretch at the bottom");

                // Thu=4 Shoulders
                insertEx(conn, pid, 4, "Overhead Press",       4, "8-10",    90, "Intermediate", "Brace core throughout");
                insertEx(conn, pid, 4, "Lateral Raises",       3, "12-15",   45, "Beginner",     "Slight bend in elbows");
                insertEx(conn, pid, 4, "Face Pulls",           3, "15",      45, "Beginner",     "Excellent for rotator cuff health");
                insertEx(conn, pid, 4, "Arnold Press",         3, "10-12",   60, "Intermediate", "Rotate wrists as you press overhead");

                // Fri=5 Full Body
                insertEx(conn, pid, 5, "Conventional Deadlift",3, "5",      120, "Advanced",     "Perfect form is non-negotiable");
                insertEx(conn, pid, 5, "Push-Ups",             3, "15-20",   45, "Beginner",     "Keep core tight, body straight");
                insertEx(conn, pid, 5, "Walking Lunges",       3, "12 each", 60, "Beginner",     "Step far enough to protect knees");
                insertEx(conn, pid, 5, "Plank Hold",           3, "60 sec",  45, "Beginner",     "Do not let hips rise or sag");

                // Sat=6 Cardio+Core
                insertEx(conn, pid, 6, "Treadmill / Brisk Walk", 1, "25 min",0, "Intermediate", "Maintain conversational pace");
                insertEx(conn, pid, 6, "Crunches",             3, "20",      30, "Beginner",     "Controlled upward movement");
                insertEx(conn, pid, 6, "Bicycle Crunches",     3, "20 each", 30, "Beginner",     "Elbow to opposite knee");
                insertEx(conn, pid, 6, "Mountain Climbers",    3, "30 sec",  30, "Intermediate", "Keep hips level");

                // Sun=7 Stretching + Recovery
                insertEx(conn, pid, 7, "Full Body Stretch",    1, "10 min",   0, "Beginner",     "Hold each stretch for 30 seconds");
                insertEx(conn, pid, 7, "Foam Rolling",         1, "10 min",   0, "Beginner",     "Slow rolls on tight muscle groups");
                insertEx(conn, pid, 7, "Child's Pose",         3, "60 sec",   0, "Beginner",     "Focus on deep, slow breathing");
                insertEx(conn, pid, 7, "Hip Flexor Stretch",   2, "30 sec each",0,"Beginner",    "Keep torso upright, lunge position");
            }

            // ── Seed: Default Nutrition Plans (only once) ──────────────────────
            ResultSet nCheck = stmt.executeQuery("SELECT COUNT(*) FROM nutrition_plans");
            if (nCheck.next() && nCheck.getInt(1) == 0) {
                seedNutritionPlan(conn, stmt, "Weight Loss Plan",   "Weight Loss",   1600, 160, 120, 50, 35, 3000,
                    new String[]{"Oats, Eggs (2), Banana",                          "Grilled Chicken, Brown Rice, Salad",      "Tuna, Sweet Potato, Steamed Broccoli",             "Greek Yogurt, Almonds, Dates"},
                    new int[]{390, 490, 440, 280});
                seedNutritionPlan(conn, stmt, "Weight Gain Plan",   "Weight Gain",   3200, 220, 370, 110, 30, 3500,
                    new String[]{"Oats, Eggs (4), Whole Wheat Toast, Banana",       "Chicken Breast, Brown Rice, Lentils",     "Salmon, Quinoa, Sweet Potato, Olive Oil",          "Almonds, Cottage Cheese, Dates, Walnuts"},
                    new int[]{800, 950, 900, 550});
                seedNutritionPlan(conn, stmt, "Muscle Gain Plan",   "Muscle Gain",   2800, 250, 300, 80, 28, 3200,
                    new String[]{"Eggs (3), Oats, Greek Yogurt, Blueberries",       "Chicken Breast, Brown Rice, Chickpeas",   "Beef/Tuna, Sweet Potato, Salad, Olive Oil",        "Cottage Cheese, Almonds, Banana, Walnuts"},
                    new int[]{700, 850, 800, 450});
                seedNutritionPlan(conn, stmt, "Maintenance Plan",   "Maintenance",   2200, 165, 250, 75, 28, 2800,
                    new String[]{"Whole Wheat Bread, Eggs (2), Avocado, Banana",    "Grilled Chicken, Quinoa, Vegetables",     "Salmon, Brown Rice, Lentils",                      "Greek Yogurt, Almonds, Blueberries"},
                    new int[]{550, 680, 620, 350});
            }

            // ── Seed: Membership Plans ─────────────────────────────────────────
            seedMembershipPlans(conn);

            // ── Migrate admin password to hash if still plain text ─────────────
            migrateAdminPasswordHash(stmt);

            System.out.println("[DB] FitFlow schema ready.");
        }
    }

    private static void insertEx(Connection conn, int planId, int day, String name, int sets, String reps, int rest, String diff, String notes) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO workout_exercises (plan_id,week_day,exercise_name,sets,reps,rest_seconds,difficulty,notes) VALUES (?,?,?,?,?,?,?,?)")) {
            ps.setInt(1, planId); ps.setInt(2, day); ps.setString(3, name);
            ps.setInt(4, sets);   ps.setString(5, reps); ps.setInt(6, rest);
            ps.setString(7, diff); ps.setString(8, notes);
            ps.executeUpdate();
        }
    }

    private static void seedNutritionPlan(Connection conn, Statement stmt, String name, String cat,
            int cal, int protein, int carbs, int fat, int fiber, int water,
            String[] foods, int[] cals) throws SQLException {
        int pid;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO nutrition_plans (name,category,calories,protein_g,carbs_g,fat_g,fiber_g,water_ml) VALUES (?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, cat);
            ps.setInt(3, cal);
            ps.setInt(4, protein);
            ps.setInt(5, carbs);
            ps.setInt(6, fat);
            ps.setInt(7, fiber);
            ps.setInt(8, water);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            pid = keys.next() ? keys.getInt(1) : 0;
        }
        String[] types = {"Breakfast", "Lunch", "Dinner", "Snacks"};
        String[] desc  = {"Start your day strong", "Fuel your afternoon", "Recover and rebuild", "Smart snacking"};
        for (int i = 0; i < 4; i++) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO nutrition_meals (plan_id,meal_type,foods,description,calories) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, pid); ps.setString(2, types[i]); ps.setString(3, foods[i]);
                ps.setString(4, desc[i]); ps.setInt(5, cals[i]);
                ps.executeUpdate();
            }
        }
    }

    private static void seedMembershipPlans(Connection conn) throws SQLException {
        ResultSet check = conn.createStatement().executeQuery("SELECT COUNT(*) FROM memberships");
        if (check.next() && check.getInt(1) > 0) return;

        String[][] plans = {
            {"Basic — Monthly",       "29.99",  "1",  "Gym floor access, locker, basic equipment"},
            {"Basic — Quarterly",     "79.99",  "3",  "Gym floor access, locker, 10% savings"},
            {"Basic — 6 Months",     "149.99",  "6",  "Gym floor access, locker, 15% savings"},
            {"Basic — 12 Months",    "279.99", "12",  "Gym floor access, locker, best value basic"},
            {"Premium — Monthly",    "49.99",  "1",  "All Basic + group classes, sauna, priority booking"},
            {"Premium — Quarterly",  "129.99", "3",  "All Premium features, 12% savings"},
            {"Premium — 6 Months",   "239.99", "6",  "All Premium features, 20% savings"},
            {"Premium — 12 Months",  "449.99", "12",  "All Premium features, maximum savings"},
            {"VIP — Monthly",        "79.99",  "1",  "All Premium + personal trainer, nutrition plan, 24/7 access"},
            {"VIP — Quarterly",     "209.99",  "3",  "VIP experience with dedicated trainer support"},
            {"VIP — 6 Months",      "389.99",  "6",  "VIP experience with progress tracking included"},
            {"VIP — 12 Months",     "749.99", "12",  "Ultimate VIP — trainer, nutrition, priority everything"}
        };
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO memberships (name, price, duration_months, benefits, status) VALUES (?, ?, ?, ?, 'Active')")) {
            for (String[] p : plans) {
                ps.setString(1, p[0]);
                ps.setDouble(2, Double.parseDouble(p[1]));
                ps.setInt(3, Integer.parseInt(p[2]));
                ps.setString(4, p[3]);
                ps.executeUpdate();
            }
        }
    }

    private static void migrateHalalFoodColumns(Connection conn) throws SQLException {
        ensureColumn(conn, "halal_foods", "category", "VARCHAR(50)");
        ensureColumn(conn, "halal_foods", "sugar", "REAL DEFAULT 0");
        ensureColumn(conn, "halal_foods", "suitable_goal", "VARCHAR(100)");
        ensureColumn(conn, "halal_foods", "meal_type", "VARCHAR(100)");
    }

    private static void ensureColumn(Connection conn, String table, String column, String definition) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("SELECT " + column + " FROM " + table + " LIMIT 0");
        } catch (SQLException e) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            }
        }
    }

    private static void migrateAdminPasswordHash(Statement stmt) throws SQLException {
        ResultSet rs = stmt.executeQuery("SELECT value FROM settings WHERE key = 'admin_password'");
        if (rs.next()) {
            String stored = rs.getString("value");
            if (stored != null && !PasswordHasher.isHashed(stored)) {
                try (PreparedStatement ps = stmt.getConnection().prepareStatement(
                        "UPDATE settings SET value = ? WHERE key = 'admin_password'")) {
                    ps.setString(1, PasswordHasher.hash(stored));
                    ps.executeUpdate();
                }
            }
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            com.sms.util.AppLogger.error("Failed to close database connection", e);
        }
    }
}
