import { query } from './pool';

/**
 * Database migration script.
 * Creates all tables defined in the AGENTS.md §4 schema.
 *
 * PostgreSQL does not have native ENUM type like MySQL,
 * so we create custom types first, then the tables.
 *
 * Run: npm run db:migrate
 */
async function migrate(): Promise<void> {
  console.log('[Migrate] Starting database migration...');

  try {
    // ─── Create custom ENUM types ───
    await query(`
      DO $$ BEGIN
        CREATE TYPE user_role AS ENUM ('patient', 'clinician');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE severity_level AS ENUM ('minimal', 'mild', 'moderate', 'moderately_severe', 'severe');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE reminder_type AS ENUM ('phq9', 'pmq9', 'daily_checkin', 'motivational');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE notification_type AS ENUM ('reminder', 'risk_alert', 'streak', 'system');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE clinician_patient_status AS ENUM ('pending', 'active', 'removed');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE theme_preference AS ENUM ('light', 'dark', 'system');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE font_size AS ENUM ('small', 'medium', 'large');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    await query(`
      DO $$ BEGIN
        CREATE TYPE preferred_language AS ENUM ('id', 'en');
      EXCEPTION WHEN duplicate_object THEN NULL;
      END $$;
    `);

    console.log('[Migrate] Custom types created.');

    // ─── Enable UUID extension ───
    await query(`CREATE EXTENSION IF NOT EXISTS "uuid-ossp";`);

    // ─── Users table ───
    await query(`
      CREATE TABLE IF NOT EXISTS users (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        email VARCHAR(255) UNIQUE NOT NULL,
        password_hash VARCHAR(255) NOT NULL,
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
        last_login_at TIMESTAMP WITH TIME ZONE,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] users table created.');

    // ─── Refresh tokens table ───
    await query(`
      CREATE TABLE IF NOT EXISTS refresh_tokens (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        token VARCHAR(500) NOT NULL UNIQUE,
        expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] refresh_tokens table created.');

    // ─── Clinician-Patient Relationships ───
    await query(`
      CREATE TABLE IF NOT EXISTS clinician_patients (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        clinician_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        patient_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        status clinician_patient_status DEFAULT 'pending',
        linked_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
        UNIQUE(clinician_id, patient_id)
      );
    `);

    console.log('[Migrate] clinician_patients table created.');

    // ─── PHQ-9 Submissions ───
    await query(`
      CREATE TABLE IF NOT EXISTS phq9_submissions (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
        device_timestamp TIMESTAMP WITH TIME ZONE,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] phq9_submissions table created.');

    // ─── PMQ-9 Submissions ───
    await query(`
      CREATE TABLE IF NOT EXISTS pmq9_submissions (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
        device_timestamp TIMESTAMP WITH TIME ZONE,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] pmq9_submissions table created.');

    // ─── Reminders ───
    await query(`
      CREATE TABLE IF NOT EXISTS reminders (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        reminder_type reminder_type NOT NULL,
        scheduled_at TIMESTAMP WITH TIME ZONE NOT NULL,
        is_completed BOOLEAN DEFAULT FALSE,
        is_snoozed BOOLEAN DEFAULT FALSE,
        snooze_until TIMESTAMP WITH TIME ZONE,
        missed_reason VARCHAR(50),
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] reminders table created.');

    // ─── Clinician Notes ───
    await query(`
      CREATE TABLE IF NOT EXISTS clinician_notes (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        clinician_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        patient_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        note_text TEXT NOT NULL,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] clinician_notes table created.');

    // ─── Notification History ───
    await query(`
      CREATE TABLE IF NOT EXISTS notification_history (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
        notification_type notification_type NOT NULL,
        title VARCHAR(255),
        body TEXT,
        is_read BOOLEAN DEFAULT FALSE,
        sent_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] notification_history table created.');

    // ─── Activity Logs (Audit) ───
    await query(`
      CREATE TABLE IF NOT EXISTS activity_logs (
        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
        user_id UUID REFERENCES users(id) ON DELETE SET NULL,
        action VARCHAR(100) NOT NULL,
        entity_type VARCHAR(50),
        entity_id UUID,
        metadata JSONB,
        ip_address INET,
        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
      );
    `);

    console.log('[Migrate] activity_logs table created.');

    // ─── Indexes for performance ───
    await query(`CREATE INDEX IF NOT EXISTS idx_phq9_user_id ON phq9_submissions(user_id);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_phq9_submitted_at ON phq9_submissions(submitted_at);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_pmq9_user_id ON pmq9_submissions(user_id);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_pmq9_submitted_at ON pmq9_submissions(submitted_at);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_reminders_user_id ON reminders(user_id);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_reminders_scheduled ON reminders(scheduled_at);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_activity_logs_user ON activity_logs(user_id);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user ON refresh_tokens(user_id);`);
    await query(`CREATE INDEX IF NOT EXISTS idx_notification_history_user ON notification_history(user_id);`);

    console.log('[Migrate] Indexes created.');
    console.log('[Migrate] ✅ Migration completed successfully!');
  } catch (error) {
    console.error('[Migrate] ❌ Migration failed:', error);
    throw error;
  }

  process.exit(0);
}

migrate();
