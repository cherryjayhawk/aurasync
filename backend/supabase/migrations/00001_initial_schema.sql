-- ============================================================
-- AuraSync — Initial Schema (Supabase)
-- Migrated from Express/Node backend.
-- Tables, custom types, RLS policies, and database functions.
-- ============================================================

-- ─── Enable extensions ───
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ─── Custom ENUM types ───
DO $$ BEGIN CREATE TYPE user_role AS ENUM ('patient', 'clinician'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE severity_level AS ENUM ('minimal', 'mild', 'moderate', 'moderately_severe', 'severe'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE reminder_type AS ENUM ('phq9', 'pmq9', 'daily_checkin', 'motivational'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE notification_type AS ENUM ('reminder', 'risk_alert', 'streak', 'system'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE clinician_patient_status AS ENUM ('pending', 'active', 'removed'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE theme_preference AS ENUM ('light', 'dark', 'system'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE font_size AS ENUM ('small', 'medium', 'large'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;
DO $$ BEGIN CREATE TYPE preferred_language AS ENUM ('id', 'en'); EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- ─── Profiles table (extends Supabase auth.users) ───
-- Supabase Auth handles email/password. This stores app-specific profile data.
CREATE TABLE IF NOT EXISTS profiles (
  id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  full_name VARCHAR(100) NOT NULL,
  date_of_birth DATE,
  role user_role DEFAULT 'patient',
  emergency_contact_name VARCHAR(100),
  emergency_contact_phone VARCHAR(20),
  preferred_language preferred_language DEFAULT 'id',
  reminder_time TIME DEFAULT '08:00:00',
  do_not_disturb_start TIME DEFAULT '22:00:00',
  do_not_disturb_end TIME DEFAULT '07:00:00',
  theme_preference theme_preference DEFAULT 'system',
  font_size font_size DEFAULT 'medium',
  research_consent BOOLEAN DEFAULT FALSE,
  is_active BOOLEAN DEFAULT TRUE,
  last_login_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- ─── Clinician-Patient Relationships ───
CREATE TABLE IF NOT EXISTS clinician_patients (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  clinician_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  patient_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  status clinician_patient_status DEFAULT 'pending',
  linked_at TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(clinician_id, patient_id)
);

-- ─── PHQ-9 Submissions ───
CREATE TABLE IF NOT EXISTS phq9_submissions (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  q1_score INT NOT NULL CHECK (q1_score BETWEEN 0 AND 3),
  q2_score INT NOT NULL CHECK (q2_score BETWEEN 0 AND 3),
  q3_score INT NOT NULL CHECK (q3_score BETWEEN 0 AND 3),
  q4_score INT NOT NULL CHECK (q4_score BETWEEN 0 AND 3),
  q5_score INT NOT NULL CHECK (q5_score BETWEEN 0 AND 3),
  q6_score INT NOT NULL CHECK (q6_score BETWEEN 0 AND 3),
  q7_score INT NOT NULL CHECK (q7_score BETWEEN 0 AND 3),
  q8_score INT NOT NULL CHECK (q8_score BETWEEN 0 AND 3),
  q9_score INT NOT NULL CHECK (q9_score BETWEEN 0 AND 3),
  total_score INT GENERATED ALWAYS AS (
    q1_score + q2_score + q3_score + q4_score + q5_score +
    q6_score + q7_score + q8_score + q9_score
  ) STORED,
  severity_level severity_level NOT NULL,
  suicide_risk_flag BOOLEAN DEFAULT FALSE,
  is_synced BOOLEAN DEFAULT TRUE,
  device_timestamp TIMESTAMPTZ,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

-- ─── PMQ-9 Submissions ───
CREATE TABLE IF NOT EXISTS pmq9_submissions (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  q1_score INT NOT NULL CHECK (q1_score BETWEEN 0 AND 3),
  q2_score INT NOT NULL CHECK (q2_score BETWEEN 0 AND 3),
  q3_score INT NOT NULL CHECK (q3_score BETWEEN 0 AND 3),
  q4_score INT NOT NULL CHECK (q4_score BETWEEN 0 AND 3),
  q5_score INT NOT NULL CHECK (q5_score BETWEEN 0 AND 3),
  q6_score INT NOT NULL CHECK (q6_score BETWEEN 0 AND 3),
  q7_score INT NOT NULL CHECK (q7_score BETWEEN 0 AND 3),
  q8_score INT NOT NULL CHECK (q8_score BETWEEN 0 AND 3),
  q9_score INT NOT NULL CHECK (q9_score BETWEEN 0 AND 3),
  total_score INT GENERATED ALWAYS AS (
    q1_score + q2_score + q3_score + q4_score + q5_score +
    q6_score + q7_score + q8_score + q9_score
  ) STORED,
  severity_level severity_level NOT NULL,
  mania_risk_flag BOOLEAN DEFAULT FALSE,
  is_synced BOOLEAN DEFAULT TRUE,
  device_timestamp TIMESTAMPTZ,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

-- ─── Reminders ───
CREATE TABLE IF NOT EXISTS reminders (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  reminder_type reminder_type NOT NULL,
  scheduled_at TIMESTAMPTZ NOT NULL,
  is_completed BOOLEAN DEFAULT FALSE,
  is_snoozed BOOLEAN DEFAULT FALSE,
  snooze_until TIMESTAMPTZ,
  missed_reason VARCHAR(50),
  created_at TIMESTAMPTZ DEFAULT NOW()
);

-- ─── Clinician Notes ───
CREATE TABLE IF NOT EXISTS clinician_notes (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  clinician_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  patient_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  note_text TEXT NOT NULL,
  created_at TIMESTAMPTZ DEFAULT NOW(),
  updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- ─── Notification History ───
CREATE TABLE IF NOT EXISTS notification_history (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
  notification_type notification_type NOT NULL,
  title VARCHAR(255),
  body TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  sent_at TIMESTAMPTZ DEFAULT NOW()
);

-- ─── Activity Logs (Audit) ───
CREATE TABLE IF NOT EXISTS activity_logs (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES profiles(id) ON DELETE SET NULL,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(50),
  entity_id UUID,
  metadata JSONB,
  ip_address INET,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

-- ═══════════════════════════════════════════
-- INDEXES
-- ═══════════════════════════════════════════

CREATE INDEX IF NOT EXISTS idx_phq9_user_id ON phq9_submissions(user_id);
CREATE INDEX IF NOT EXISTS idx_phq9_submitted_at ON phq9_submissions(submitted_at);
CREATE INDEX IF NOT EXISTS idx_pmq9_user_id ON pmq9_submissions(user_id);
CREATE INDEX IF NOT EXISTS idx_pmq9_submitted_at ON pmq9_submissions(submitted_at);
CREATE INDEX IF NOT EXISTS idx_reminders_user_id ON reminders(user_id);
CREATE INDEX IF NOT EXISTS idx_reminders_scheduled ON reminders(scheduled_at);
CREATE INDEX IF NOT EXISTS idx_activity_logs_user ON activity_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_notification_history_user ON notification_history(user_id);
CREATE INDEX IF NOT EXISTS idx_clinician_patients_clinician ON clinician_patients(clinician_id);
CREATE INDEX IF NOT EXISTS idx_clinician_patients_patient ON clinician_patients(patient_id);

-- ═══════════════════════════════════════════
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ═══════════════════════════════════════════

-- Enable RLS on all tables
ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE clinician_patients ENABLE ROW LEVEL SECURITY;
ALTER TABLE phq9_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE pmq9_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE reminders ENABLE ROW LEVEL SECURITY;
ALTER TABLE clinician_notes ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification_history ENABLE ROW LEVEL SECURITY;
ALTER TABLE activity_logs ENABLE ROW LEVEL SECURITY;

-- ─── Profiles ───
-- Users can read/update their own profile
CREATE POLICY "Users can view own profile"
  ON profiles FOR SELECT USING (auth.uid() = id);

CREATE POLICY "Users can update own profile"
  ON profiles FOR UPDATE USING (auth.uid() = id);

-- Clinicians can view linked patients' profiles
CREATE POLICY "Clinicians can view linked patients"
  ON profiles FOR SELECT USING (
    EXISTS (
      SELECT 1 FROM clinician_patients
      WHERE clinician_id = auth.uid()
        AND patient_id = profiles.id
        AND status = 'active'
    )
  );

-- Service role can insert profiles (for auth trigger)
CREATE POLICY "Service role can insert profiles"
  ON profiles FOR INSERT WITH CHECK (auth.uid() = id);

-- ─── PHQ-9 Submissions ───
-- Users can read their own submissions
CREATE POLICY "Users can view own PHQ-9"
  ON phq9_submissions FOR SELECT USING (auth.uid() = user_id);

-- Insert via Edge Function (service role) only — enforces daily limit + scoring
CREATE POLICY "Service role can insert PHQ-9"
  ON phq9_submissions FOR INSERT WITH CHECK (true);

-- Clinicians can view linked patients' submissions
CREATE POLICY "Clinicians can view patient PHQ-9"
  ON phq9_submissions FOR SELECT USING (
    EXISTS (
      SELECT 1 FROM clinician_patients
      WHERE clinician_id = auth.uid()
        AND patient_id = phq9_submissions.user_id
        AND status = 'active'
    )
  );

-- ─── PMQ-9 Submissions ───
CREATE POLICY "Users can view own PMQ-9"
  ON pmq9_submissions FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Service role can insert PMQ-9"
  ON pmq9_submissions FOR INSERT WITH CHECK (true);

CREATE POLICY "Clinicians can view patient PMQ-9"
  ON pmq9_submissions FOR SELECT USING (
    EXISTS (
      SELECT 1 FROM clinician_patients
      WHERE clinician_id = auth.uid()
        AND patient_id = pmq9_submissions.user_id
        AND status = 'active'
    )
  );

-- ─── Reminders ───
CREATE POLICY "Users can manage own reminders"
  ON reminders FOR ALL USING (auth.uid() = user_id);

-- ─── Clinician-Patient Relationships ───
CREATE POLICY "Clinicians can view own relationships"
  ON clinician_patients FOR SELECT USING (
    auth.uid() = clinician_id OR auth.uid() = patient_id
  );

CREATE POLICY "Clinicians can insert relationships"
  ON clinician_patients FOR INSERT WITH CHECK (auth.uid() = clinician_id);

CREATE POLICY "Clinicians can update own relationships"
  ON clinician_patients FOR UPDATE USING (
    auth.uid() = clinician_id OR auth.uid() = patient_id
  );

-- ─── Clinician Notes ───
CREATE POLICY "Clinicians can manage own notes"
  ON clinician_notes FOR ALL USING (auth.uid() = clinician_id);

CREATE POLICY "Patients can view notes about them"
  ON clinician_notes FOR SELECT USING (auth.uid() = patient_id);

-- ─── Notification History ───
CREATE POLICY "Users can view own notifications"
  ON notification_history FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can update own notifications"
  ON notification_history FOR UPDATE USING (auth.uid() = user_id);

CREATE POLICY "Service role can insert notifications"
  ON notification_history FOR INSERT WITH CHECK (true);

-- ─── Activity Logs ───
CREATE POLICY "Users can view own activity logs"
  ON activity_logs FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Service role can insert activity logs"
  ON activity_logs FOR INSERT WITH CHECK (true);

-- ═══════════════════════════════════════════
-- DATABASE FUNCTIONS
-- ═══════════════════════════════════════════

-- Auto-create profile on signup (trigger on auth.users)
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
  INSERT INTO public.profiles (id, full_name, role)
  VALUES (
    NEW.id,
    COALESCE(NEW.raw_user_meta_data->>'full_name', 'User'),
    COALESCE((NEW.raw_user_meta_data->>'role')::user_role, 'patient')
  );
  RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Drop trigger if exists before creating
DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- Auto-update updated_at on profiles
CREATE OR REPLACE FUNCTION public.handle_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = NOW();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS set_profiles_updated_at ON profiles;
CREATE TRIGGER set_profiles_updated_at
  BEFORE UPDATE ON profiles
  FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at();

-- Dashboard summary RPC function
-- Returns combined latest scores + streak for a user
CREATE OR REPLACE FUNCTION get_dashboard_summary(p_user_id UUID)
RETURNS JSON AS $$
DECLARE
  v_latest_phq9 JSON;
  v_latest_pmq9 JSON;
  v_streak INT;
  v_phq9_count INT;
  v_pmq9_count INT;
  v_unread INT;
BEGIN
  -- Latest PHQ-9
  SELECT row_to_json(t) INTO v_latest_phq9
  FROM (SELECT * FROM phq9_submissions WHERE user_id = p_user_id ORDER BY submitted_at DESC LIMIT 1) t;

  -- Latest PMQ-9
  SELECT row_to_json(t) INTO v_latest_pmq9
  FROM (SELECT * FROM pmq9_submissions WHERE user_id = p_user_id ORDER BY submitted_at DESC LIMIT 1) t;

  -- Completion streak
  WITH daily_submissions AS (
    SELECT DISTINCT submitted_at::date AS submission_date
    FROM (
      SELECT submitted_at FROM phq9_submissions WHERE user_id = p_user_id
      UNION ALL
      SELECT submitted_at FROM pmq9_submissions WHERE user_id = p_user_id
    ) combined
    ORDER BY submission_date DESC
  ),
  streak AS (
    SELECT submission_date,
           submission_date - (ROW_NUMBER() OVER (ORDER BY submission_date DESC))::int AS grp
    FROM daily_submissions
  )
  SELECT COUNT(*)::int INTO v_streak
  FROM streak
  WHERE grp = (SELECT grp FROM streak LIMIT 1);

  -- Counts
  SELECT COUNT(*)::int INTO v_phq9_count FROM phq9_submissions WHERE user_id = p_user_id;
  SELECT COUNT(*)::int INTO v_pmq9_count FROM pmq9_submissions WHERE user_id = p_user_id;
  SELECT COUNT(*)::int INTO v_unread FROM notification_history WHERE user_id = p_user_id AND is_read = false;

  RETURN json_build_object(
    'latest_phq9', v_latest_phq9,
    'latest_pmq9', v_latest_pmq9,
    'streak', COALESCE(v_streak, 0),
    'total_phq9_submissions', v_phq9_count,
    'total_pmq9_submissions', v_pmq9_count,
    'unread_notifications', v_unread
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Dashboard trends RPC function
CREATE OR REPLACE FUNCTION get_dashboard_trends(p_user_id UUID, p_interval TEXT DEFAULT '3 months')
RETURNS JSON AS $$
DECLARE
  v_phq9 JSON;
  v_pmq9 JSON;
BEGIN
  SELECT json_agg(row_to_json(t)) INTO v_phq9
  FROM (
    SELECT id, submitted_at, total_score, severity_level, suicide_risk_flag
    FROM phq9_submissions
    WHERE user_id = p_user_id AND submitted_at >= NOW() - p_interval::interval
    ORDER BY submitted_at ASC
  ) t;

  SELECT json_agg(row_to_json(t)) INTO v_pmq9
  FROM (
    SELECT id, submitted_at, total_score, severity_level, mania_risk_flag
    FROM pmq9_submissions
    WHERE user_id = p_user_id AND submitted_at >= NOW() - p_interval::interval
    ORDER BY submitted_at ASC
  ) t;

  RETURN json_build_object(
    'phq9', COALESCE(v_phq9, '[]'::json),
    'pmq9', COALESCE(v_pmq9, '[]'::json)
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Dashboard calendar RPC function
CREATE OR REPLACE FUNCTION get_dashboard_calendar(p_user_id UUID, p_month INT, p_year INT)
RETURNS JSON AS $$
DECLARE
  v_phq9 JSON;
  v_pmq9 JSON;
BEGIN
  SELECT json_agg(row_to_json(t)) INTO v_phq9
  FROM (
    SELECT DISTINCT ON (submitted_at::date)
      submitted_at::date AS date, total_score, severity_level, 'phq9' AS type
    FROM phq9_submissions
    WHERE user_id = p_user_id
      AND EXTRACT(MONTH FROM submitted_at) = p_month
      AND EXTRACT(YEAR FROM submitted_at) = p_year
    ORDER BY submitted_at::date, submitted_at DESC
  ) t;

  SELECT json_agg(row_to_json(t)) INTO v_pmq9
  FROM (
    SELECT DISTINCT ON (submitted_at::date)
      submitted_at::date AS date, total_score, severity_level, 'pmq9' AS type
    FROM pmq9_submissions
    WHERE user_id = p_user_id
      AND EXTRACT(MONTH FROM submitted_at) = p_month
      AND EXTRACT(YEAR FROM submitted_at) = p_year
    ORDER BY submitted_at::date, submitted_at DESC
  ) t;

  RETURN json_build_object(
    'month', p_month,
    'year', p_year,
    'phq9', COALESCE(v_phq9, '[]'::json),
    'pmq9', COALESCE(v_pmq9, '[]'::json)
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
