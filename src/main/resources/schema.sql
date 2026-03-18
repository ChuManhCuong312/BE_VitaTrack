-- ============================================================
-- VitaTrack - SQL Server 2019 - DDL theo SDD (13 bảng)
-- Chạy thủ công trong SSMS một lần duy nhất
-- ============================================================

USE DB_VitaTrack;

-- ── 1. USERS ──────────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='users')
BEGIN
  CREATE TABLE users (
    id                   BIGINT IDENTITY(1,1) PRIMARY KEY,
    email                NVARCHAR(255) NOT NULL,
    password_hash        NVARCHAR(255) NOT NULL,
    full_name            NVARCHAR(200) NOT NULL,
    role                 NVARCHAR(20)  NOT NULL DEFAULT 'USER'
                         CONSTRAINT chk_users_role CHECK (role IN ('USER','EXPERT','ADMIN')),
    is_active            BIT           NOT NULL DEFAULT 1,
    avatar_url           NVARCHAR(500),
    expert_status        NVARCHAR(20)  CONSTRAINT chk_expert_status
                         CHECK (expert_status IN ('pending','verified','rejected') OR expert_status IS NULL),
    expert_reject_reason NVARCHAR(500),
    reset_token          NVARCHAR(255),
    reset_token_expiry   DATETIME2,
    created_at           DATETIME2     NOT NULL DEFAULT GETDATE(),
    updated_at           DATETIME2     NOT NULL DEFAULT GETDATE(),
    CONSTRAINT UQ_users_email UNIQUE (email)
  );
  CREATE NONCLUSTERED INDEX IX_Users_Email ON users(email);
END;

-- ── 2. HEALTH PROFILES ────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='health_profiles')
BEGIN
  CREATE TABLE health_profiles (
    id               BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id          BIGINT         NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    height_cm        DECIMAL(5,2),
    weight_kg        DECIMAL(5,2),
    gender           NVARCHAR(10)   CONSTRAINT chk_hp_gender CHECK (gender IS NULL OR gender IN ('MALE','FEMALE','OTHER')),
    date_of_birth    DATE,
    activity_level   NVARCHAR(30)   CONSTRAINT chk_hp_activity CHECK (activity_level IS NULL OR activity_level IN
                     ('SEDENTARY','LIGHTLY_ACTIVE','MODERATELY_ACTIVE','VERY_ACTIVE','EXTRA_ACTIVE')),
    goal_type        NVARCHAR(30)   CONSTRAINT chk_hp_goal CHECK (goal_type IS NULL OR goal_type IN
                     ('LOSE_WEIGHT','MAINTAIN','GAIN_MUSCLE')),
    target_weight_kg DECIMAL(5,2),
    bmi              DECIMAL(4,2),
    bmr              DECIMAL(8,2),
    tdee             DECIMAL(8,2),
    created_at       DATETIME2      NOT NULL DEFAULT GETDATE(),
    updated_at       DATETIME2      NOT NULL DEFAULT GETDATE()
  );
  CREATE NONCLUSTERED INDEX IX_HealthProfiles_UserId ON health_profiles(user_id);
END;

-- ── 3. ALLERGIES ──────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='allergies')
BEGIN
  CREATE TABLE allergies (
    id            BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id       BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    allergen_name NVARCHAR(100) NOT NULL,
    severity      NVARCHAR(20)  CONSTRAINT chk_allergy_sev CHECK (severity IS NULL OR severity IN ('LOW','MEDIUM','HIGH')),
    noted_at      DATETIME2     NOT NULL DEFAULT GETDATE(),
    CONSTRAINT UQ_Allergies_UserAllergen UNIQUE (user_id, allergen_name)
  );
END;

-- ── 4. FOODS ──────────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='foods')
BEGIN
  CREATE TABLE foods (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    name              NVARCHAR(200)  NOT NULL,
    category          NVARCHAR(100),
    calories_per_100g DECIMAL(8,2)   NOT NULL CONSTRAINT chk_food_cal CHECK (calories_per_100g >= 0),
    protein_g         DECIMAL(6,2)   NOT NULL DEFAULT 0,
    fat_g             DECIMAL(6,2)   NOT NULL DEFAULT 0,
    carbs_g           DECIMAL(6,2)   NOT NULL DEFAULT 0,
    fiber_g           DECIMAL(6,2),
    sodium_mg         DECIMAL(8,2),
    sugar_g           DECIMAL(6,2),
    allergen_tags     NVARCHAR(500),
    is_custom         BIT            NOT NULL DEFAULT 0,
    created_by        BIGINT         REFERENCES users(id),
    created_at        DATETIME2      NOT NULL DEFAULT GETDATE(),
    updated_at        DATETIME2      NOT NULL DEFAULT GETDATE()
  );
  CREATE NONCLUSTERED INDEX IX_Foods_Name     ON foods(name);
  CREATE NONCLUSTERED INDEX IX_Foods_Category ON foods(category);
END;

-- ── 5. MEALS ──────────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='meals')
BEGIN
  CREATE TABLE meals (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id        BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    log_date       DATE          NOT NULL,
    meal_type      NVARCHAR(20)  NOT NULL CONSTRAINT chk_meal_type CHECK (meal_type IN ('BREAKFAST','LUNCH','DINNER','SNACK')),
    meal_name      NVARCHAR(200),
    total_calories DECIMAL(8,2),
    notes          NVARCHAR(1000),
    created_at     DATETIME2     NOT NULL DEFAULT GETDATE()
  );
  CREATE NONCLUSTERED INDEX IX_Meals_UserDate ON meals(user_id, log_date);
END;

-- ── 6. MEAL ITEMS ─────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='meal_items')
BEGIN
  CREATE TABLE meal_items (
    id                BIGINT IDENTITY(1,1) PRIMARY KEY,
    meal_id           BIGINT        NOT NULL REFERENCES meals(id) ON DELETE CASCADE,
    food_id           BIGINT        NOT NULL REFERENCES foods(id),
    quantity_g        DECIMAL(8,2)  NOT NULL CONSTRAINT chk_mi_qty CHECK (quantity_g > 0),
    calories_consumed DECIMAL(8,2)
  );
  CREATE NONCLUSTERED INDEX IX_MealItems_MealId ON meal_items(meal_id);
END;

-- ── 7. DAILY NUTRITION LOGS ───────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='daily_nutrition_logs')
BEGIN
  CREATE TABLE daily_nutrition_logs (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    log_date        DATE         NOT NULL,
    total_calories  DECIMAL(8,2),
    total_protein_g DECIMAL(8,2),
    total_fat_g     DECIMAL(8,2),
    total_carbs_g   DECIMAL(8,2),
    calorie_budget  DECIMAL(8,2),
    calorie_balance DECIMAL(8,2),
    CONSTRAINT UQ_DailyLog_UserDate UNIQUE (user_id, log_date)
  );
END;

-- ── 8. GOALS ──────────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='goals')
BEGIN
  CREATE TABLE goals (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    goal_type    NVARCHAR(30) NOT NULL,
    target_value DECIMAL(8,2),
    start_date   DATE         NOT NULL,
    end_date     DATE,
    status       NVARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
                 CONSTRAINT chk_goal_status CHECK (status IN ('ACTIVE','COMPLETED','ABANDONED'))
  );
END;

-- ── 9. WEARABLE DEVICES ───────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='wearable_devices')
BEGIN
  CREATE TABLE wearable_devices (
    id                 BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id            BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    device_type        NVARCHAR(50)  NOT NULL CONSTRAINT chk_device_type
                       CHECK (device_type IN ('FITBIT','GARMIN','APPLE_WATCH','SAMSUNG','GENERIC')),
    external_device_id NVARCHAR(200) NOT NULL,
    access_token       NVARCHAR(500),
    refresh_token      NVARCHAR(500),
    token_expiry       DATETIME2,
    last_sync_at       DATETIME2,
    is_active          BIT           NOT NULL DEFAULT 1
  );
END;

-- ── 10. ACTIVITY LOGS ─────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='activity_logs')
BEGIN
  CREATE TABLE activity_logs (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    device_id       BIGINT       REFERENCES wearable_devices(id),
    activity_date   DATE         NOT NULL,
    steps           INT,
    calories_burned DECIMAL(8,2),
    active_minutes  INT,
    heart_rate_avg  INT,
    heart_rate_max  INT,
    sleep_hours     DECIMAL(4,2),
    sync_source     NVARCHAR(50)
  );
  CREATE NONCLUSTERED INDEX IX_ActivityLogs_UserDate ON activity_logs(user_id, activity_date);
END;

-- ── 11. AI ANALYSIS RESULTS ───────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='ai_analysis_results')
BEGIN
  CREATE TABLE ai_analysis_results (
    id                       BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id                  BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    image_url                NVARCHAR(500) NOT NULL,
    detected_foods           NVARCHAR(MAX),
    total_estimated_calories DECIMAL(8,2),
    raw_api_response         NVARCHAR(MAX),
    status                   NVARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                             CONSTRAINT chk_ai_status CHECK (status IN ('PENDING','PROCESSING','COMPLETED','FAILED')),
    created_at               DATETIME2     NOT NULL DEFAULT GETDATE(),
    completed_at             DATETIME2
  );
END;

-- ── 12. HEALTH ALERTS ─────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='health_alerts')
BEGIN
  CREATE TABLE health_alerts (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    alert_type      NVARCHAR(50)   NOT NULL,
    severity        NVARCHAR(10)   NOT NULL CONSTRAINT chk_alert_sev CHECK (severity IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    message         NVARCHAR(1000) NOT NULL,
    triggered_value DECIMAL(10,2),
    threshold_value DECIMAL(10,2),
    is_read         BIT            NOT NULL DEFAULT 0,
    created_at      DATETIME2      NOT NULL DEFAULT GETDATE()
  );
END;

-- ── 13. EXPERT CONSULTATIONS ──────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='expert_consultations')
BEGIN
  CREATE TABLE expert_consultations (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    expert_id  BIGINT       NOT NULL REFERENCES users(id),
    user_id    BIGINT       NOT NULL REFERENCES users(id),
    status     NVARCHAR(20) NOT NULL DEFAULT 'PENDING'
               CONSTRAINT chk_consult_status CHECK (status IN ('PENDING','ACTIVE','CLOSED')),
    notes      NVARCHAR(MAX),
    started_at DATETIME2,
    closed_at  DATETIME2
  );
END;

-- ── 14. REFRESH TOKENS (hỗ trợ auth) ─────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name='refresh_tokens')
BEGIN
  CREATE TABLE refresh_tokens (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    token      NVARCHAR(512) NOT NULL UNIQUE,
    user_id    BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expires_at DATETIME2     NOT NULL,
    created_at DATETIME2     NOT NULL DEFAULT GETDATE()
  );
END;
