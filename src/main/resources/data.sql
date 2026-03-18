-- ============================================================
-- VitaTrack Seed Data - SQL Server 2019 (theo SDD)
-- Chạy thủ công trong SSMS sau khi schema đã được tạo
-- Password của tất cả tài khoản: Admin@123
-- ============================================================

USE DB_VitaTrack;

-- ── 1. USERS ──────────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@vitatrack.vn')
  INSERT INTO users (email, password_hash, full_name, role, is_active, created_at, updated_at)
  VALUES ('admin@vitatrack.vn',
          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVyNiSZa9i',
          N'Quản trị viên', 'ADMIN', 1, GETDATE(), GETDATE());

IF NOT EXISTS (SELECT 1 FROM users WHERE email = 'expert1@vitatrack.vn')
  INSERT INTO users (email, password_hash, full_name, role, is_active, expert_status, created_at, updated_at)
  VALUES ('expert1@vitatrack.vn',
          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVyNiSZa9i',
          N'Chuyên gia Dinh dưỡng 1', 'EXPERT', 1, 'verified', GETDATE(), GETDATE());

IF NOT EXISTS (SELECT 1 FROM users WHERE email = 'expert2@vitatrack.vn')
  INSERT INTO users (email, password_hash, full_name, role, is_active, expert_status, created_at, updated_at)
  VALUES ('expert2@vitatrack.vn',
          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVyNiSZa9i',
          N'Chuyên gia Thể hình 2', 'EXPERT', 1, 'verified', GETDATE(), GETDATE());

IF NOT EXISTS (SELECT 1 FROM users WHERE email = 'user1@vitatrack.vn')
  INSERT INTO users (email, password_hash, full_name, role, is_active, created_at, updated_at)
  VALUES ('user1@vitatrack.vn',
          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVyNiSZa9i',
          N'Nguyễn Văn A', 'USER', 1, GETDATE(), GETDATE());

IF NOT EXISTS (SELECT 1 FROM users WHERE email = 'user2@vitatrack.vn')
  INSERT INTO users (email, password_hash, full_name, role, is_active, created_at, updated_at)
  VALUES ('user2@vitatrack.vn',
          '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LPVyNiSZa9i',
          N'Trần Thị B', 'USER', 1, GETDATE(), GETDATE());

-- ── 2. HEALTH PROFILES (cho user1 và user2) ───────────────────────────────
IF NOT EXISTS (SELECT 1 FROM health_profiles WHERE user_id = (SELECT id FROM users WHERE email='user1@vitatrack.vn'))
  INSERT INTO health_profiles (user_id, height_cm, weight_kg, gender, date_of_birth,
    activity_level, goal_type, target_weight_kg, bmi, created_at, updated_at)
  VALUES (
    (SELECT id FROM users WHERE email='user1@vitatrack.vn'),
    172.0, 70.0, 'MALE', '1995-05-15',
    'MODERATELY_ACTIVE', 'MAINTAIN', 70.0, 23.66,
    GETDATE(), GETDATE()
  );

IF NOT EXISTS (SELECT 1 FROM health_profiles WHERE user_id = (SELECT id FROM users WHERE email='user2@vitatrack.vn'))
  INSERT INTO health_profiles (user_id, height_cm, weight_kg, gender, date_of_birth,
    activity_level, goal_type, target_weight_kg, bmi, created_at, updated_at)
  VALUES (
    (SELECT id FROM users WHERE email='user2@vitatrack.vn'),
    158.0, 55.0, 'FEMALE', '1998-09-20',
    'LIGHTLY_ACTIVE', 'LOSE_WEIGHT', 50.0, 22.04,
    GETDATE(), GETDATE()
  );

-- ── 3. ALLERGIES (mẫu) ────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM allergies WHERE user_id = (SELECT id FROM users WHERE email='user2@vitatrack.vn') AND allergen_name='Lactose')
  INSERT INTO allergies (user_id, allergen_name, severity)
  VALUES ((SELECT id FROM users WHERE email='user2@vitatrack.vn'), 'Lactose', 'MEDIUM');

-- ── 4. FOODS ──────────────────────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM foods WHERE name = N'Cơm trắng')
BEGIN
  INSERT INTO foods (name, category, calories_per_100g, protein_g, fat_g, carbs_g, fiber_g, sodium_mg, is_custom)
  VALUES
    (N'Cơm trắng',            N'Grain',    130.0, 2.7,  0.3, 28.2, 0.4,  1.0,  0),
    (N'Ức gà luộc',           N'Protein',  165.0,31.0,  3.6,  0.0, 0.0, 74.0,  0),
    (N'Rau muống xào',        N'Vegetable', 21.0, 2.6,  0.3,  3.1, 2.1, 48.0,  0),
    (N'Trứng chiên',          N'Protein',  196.0,13.6, 15.3,  0.6, 0.0,142.0,  0),
    (N'Bún bò',               N'Grain',    130.0, 8.0,  3.0, 18.0, 0.5,520.0,  0),
    (N'Phở bò',               N'Grain',    120.0, 7.5,  2.5, 17.0, 0.3,480.0,  0),
    (N'Bánh mì ốp la',        N'Grain',    280.0, 9.0, 13.0, 32.0, 1.2,380.0,  0),
    (N'Sữa tươi không đường', N'Dairy',     42.0, 3.4,  1.0,  5.0, 0.0, 44.0,  0),
    (N'Chuối',                N'Fruit',     89.0, 1.1,  0.3, 23.0, 2.6,  1.0,  0),
    (N'Táo',                  N'Fruit',     52.0, 0.3,  0.2, 14.0, 2.4,  1.0,  0),
    (N'Ức heo luộc',          N'Protein',  143.0,26.0,  4.0,  0.0, 0.0, 59.0,  0),
    (N'Cá hồi nướng',         N'Protein',  208.0,20.0, 13.0,  0.0, 0.0, 59.0,  0),
    (N'Bắp cải xào',          N'Vegetable', 25.0, 1.3,  0.1,  5.8, 2.5, 18.0,  0),
    (N'Đậu phụ sốt cà',       N'Protein',   80.0, 8.0,  4.0,  3.0, 0.5,240.0,  0),
    (N'Khoai lang nướng',     N'Grain',     86.0, 1.6,  0.1, 20.0, 3.0, 55.0,  0),
    (N'Yogurt không đường',   N'Dairy',     59.0,10.0,  0.4,  3.6, 0.0, 36.0,  0),
    (N'Hạt hạnh nhân',        N'Fat',      579.0,21.0, 50.0, 22.0,12.5,  1.0,  0),
    (N'Dầu ăn thực vật',      N'Fat',      884.0, 0.0,100.0,  0.0, 0.0,  0.0,  0),
    (N'Nước lọc',             N'Beverage',   0.0, 0.0,  0.0,  0.0, 0.0,  0.0,  0),
    (N'Yến mạch',             N'Grain',    389.0,17.0,  7.0, 66.0,10.6,  2.0,  0);
END;

-- ── 5. GOALS (mẫu cho user1) ──────────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM goals WHERE user_id = (SELECT id FROM users WHERE email='user1@vitatrack.vn'))
  INSERT INTO goals (user_id, goal_type, target_value, start_date, status)
  VALUES ((SELECT id FROM users WHERE email='user1@vitatrack.vn'), 'MAINTAIN', 70.0, CAST(GETDATE() AS DATE), 'ACTIVE');

-- ── 6. EXPERT CONSULTATIONS (mẫu) ────────────────────────────────────────
IF NOT EXISTS (SELECT 1 FROM expert_consultations
    WHERE expert_id = (SELECT id FROM users WHERE email='expert1@vitatrack.vn')
      AND user_id   = (SELECT id FROM users WHERE email='user1@vitatrack.vn'))
  INSERT INTO expert_consultations (expert_id, user_id, status, started_at)
  VALUES (
    (SELECT id FROM users WHERE email='expert1@vitatrack.vn'),
    (SELECT id FROM users WHERE email='user1@vitatrack.vn'),
    'ACTIVE', GETDATE()
  );
