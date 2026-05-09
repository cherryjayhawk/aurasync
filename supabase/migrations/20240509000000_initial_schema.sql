-- Enum Types
CREATE TYPE user_role AS ENUM('patient', 'clinician');
CREATE TYPE preferred_language AS ENUM('id', 'en');
CREATE TYPE theme_preference AS ENUM('light', 'dark', 'system');
CREATE TYPE font_size AS ENUM('small', 'medium', 'large');
CREATE TYPE severity_level AS ENUM('minimal', 'mild', 'moderate', 'moderately_severe', 'severe');
CREATE TYPE link_status AS ENUM('pending', 'active', 'removed');
CREATE TYPE reminder_type AS ENUM('phq9', 'pmq9', 'daily_checkin', 'motivational');
CREATE TYPE notif_type AS ENUM('reminder', 'risk_alert', 'streak', 'system');

-- Users Table
CREATE TABLE users (
  id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  email VARCHAR(255) UNIQUE NOT NULL,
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
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Clinician-Patient Relationships
CREATE TABLE clinician_patients (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  clinician_id UUID REFERENCES users(id) ON DELETE CASCADE,
  patient_id UUID REFERENCES users(id) ON DELETE CASCADE,
  status link_status DEFAULT 'pending',
  linked_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(clinician_id, patient_id)
);

-- PHQ-9 Submissions
CREATE TABLE phq9_submissions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
  q1_score INT CHECK (q1_score BETWEEN 0 AND 3),
  q2_score INT CHECK (q2_score BETWEEN 0 AND 3),
  q3_score INT CHECK (q3_score BETWEEN 0 AND 3),
  q4_score INT CHECK (q4_score BETWEEN 0 AND 3),
  q5_score INT CHECK (q5_score BETWEEN 0 AND 3),
  q6_score INT CHECK (q6_score BETWEEN 0 AND 3),
  q7_score INT CHECK (q7_score BETWEEN 0 AND 3),
  q8_score INT CHECK (q8_score BETWEEN 0 AND 3),
  q9_score INT CHECK (q9_score BETWEEN 0 AND 3),
  total_score INT GENERATED ALWAYS AS (
    q1_score + q2_score + q3_score + q4_score + q5_score + 
    q6_score + q7_score + q8_score + q9_score
  ) STORED,
  severity_level severity_level,
  is_synced BOOLEAN DEFAULT TRUE,
  device_timestamp TIMESTAMP WITH TIME ZONE,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- PMQ-9 Submissions
CREATE TABLE pmq9_submissions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
  q1_score INT CHECK (q1_score BETWEEN 0 AND 3),
  q2_score INT CHECK (q2_score BETWEEN 0 AND 3),
  q3_score INT CHECK (q3_score BETWEEN 0 AND 3),
  q4_score INT CHECK (q4_score BETWEEN 0 AND 3),
  q5_score INT CHECK (q5_score BETWEEN 0 AND 3),
  q6_score INT CHECK (q6_score BETWEEN 0 AND 3),
  q7_score INT CHECK (q7_score BETWEEN 0 AND 3),
  q8_score INT CHECK (q8_score BETWEEN 0 AND 3),
  q9_score INT CHECK (q9_score BETWEEN 0 AND 3),
  total_score INT GENERATED ALWAYS AS (
    q1_score + q2_score + q3_score + q4_score + q5_score + 
    q6_score + q7_score + q8_score + q9_score
  ) STORED,
  severity_level severity_level,
  is_synced BOOLEAN DEFAULT TRUE,
  device_timestamp TIMESTAMP WITH TIME ZONE,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Reminders / Notifications
CREATE TABLE reminders (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  reminder_type reminder_type NOT NULL,
  scheduled_at TIMESTAMP WITH TIME ZONE NOT NULL,
  is_completed BOOLEAN DEFAULT FALSE,
  is_snoozed BOOLEAN DEFAULT FALSE,
  snooze_until TIMESTAMP WITH TIME ZONE,
  missed_reason VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Clinician Notes
CREATE TABLE clinician_notes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  clinician_id UUID REFERENCES users(id) ON DELETE CASCADE,
  patient_id UUID REFERENCES users(id) ON DELETE CASCADE,
  note_text TEXT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Notification History
CREATE TABLE notification_history (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  notification_type notif_type NOT NULL,
  title VARCHAR(255),
  body TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  sent_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Activity Logs (Audit)
CREATE TABLE activity_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(50),
  entity_id UUID,
  metadata JSONB,
  ip_address INET,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Row Level Security (RLS) Configuration

-- Enable RLS on all tables
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE clinician_patients ENABLE ROW LEVEL SECURITY;
ALTER TABLE phq9_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE pmq9_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE reminders ENABLE ROW LEVEL SECURITY;
ALTER TABLE clinician_notes ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification_history ENABLE ROW LEVEL SECURITY;
ALTER TABLE activity_logs ENABLE ROW LEVEL SECURITY;

-- Basic RLS Policies

-- Users: can read and update their own data
CREATE POLICY "Users can view their own profile" ON users
  FOR SELECT USING (auth.uid() = id);

CREATE POLICY "Users can update their own profile" ON users
  FOR UPDATE USING (auth.uid() = id);

-- PHQ-9 Submissions: users can read and insert their own
CREATE POLICY "Users can view own PHQ-9 submissions" ON phq9_submissions
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own PHQ-9 submissions" ON phq9_submissions
  FOR INSERT WITH CHECK (auth.uid() = user_id);

-- PMQ-9 Submissions: users can read and insert their own
CREATE POLICY "Users can view own PMQ-9 submissions" ON pmq9_submissions
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own PMQ-9 submissions" ON pmq9_submissions
  FOR INSERT WITH CHECK (auth.uid() = user_id);

-- Reminders: users can manage their own
CREATE POLICY "Users can manage own reminders" ON reminders
  FOR ALL USING (auth.uid() = user_id);

-- Clinician-Patients: 
-- Patients can see their linked clinicians
CREATE POLICY "Patients can view their linked clinicians" ON clinician_patients
  FOR SELECT USING (auth.uid() = patient_id);

-- Clinicians can see their linked patients
CREATE POLICY "Clinicians can view their linked patients" ON clinician_patients
  FOR SELECT USING (auth.uid() = clinician_id);

-- Clinician Notes:
CREATE POLICY "Clinicians can manage notes for their patients" ON clinician_notes
  FOR ALL USING (auth.uid() = clinician_id);

-- Notification History: users can manage their own
CREATE POLICY "Users can manage own notifications" ON notification_history
  FOR ALL USING (auth.uid() = user_id);

-- Trigger to create a user profile when a new auth user signs up
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS trigger AS $$
BEGIN
  INSERT INTO public.users (id, email, full_name, date_of_birth, emergency_contact_name, emergency_contact_phone)
  VALUES (
    new.id,
    new.email,
    new.raw_user_meta_data->>'full_name',
    (new.raw_user_meta_data->>'date_of_birth')::DATE,
    new.raw_user_meta_data->>'emergency_contact_name',
    new.raw_user_meta_data->>'emergency_contact_phone'
  );
  RETURN new;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE PROCEDURE public.handle_new_user();
