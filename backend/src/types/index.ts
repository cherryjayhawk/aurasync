/**
 * Shared type definitions for the AuraSync backend.
 * Maps to the database schema in AGENTS.md §4.
 */

// ─── User Roles ───
export type UserRole = 'patient' | 'clinician';

// ─── Severity Levels (PHQ-9 & PMQ-9) ───
export type SeverityLevel = 'minimal' | 'mild' | 'moderate' | 'moderately_severe' | 'severe';

// ─── Reminder Types ───
export type ReminderType = 'phq9' | 'pmq9' | 'daily_checkin' | 'motivational';

// ─── Notification Types ───
export type NotificationType = 'reminder' | 'risk_alert' | 'streak' | 'system';

// ─── Clinician-Patient Status ───
export type ClinicianPatientStatus = 'pending' | 'active' | 'removed';

// ─── Theme Preference ───
export type ThemePreference = 'light' | 'dark' | 'system';

// ─── Font Size ───
export type FontSize = 'small' | 'medium' | 'large';

// ─── Language ───
export type PreferredLanguage = 'id' | 'en';

// ─── User ───
export interface User {
  id: string;
  email: string;
  password_hash: string;
  full_name: string;
  date_of_birth: string | null;
  role: UserRole;
  emergency_contact_name: string | null;
  emergency_contact_phone: string | null;
  preferred_language: PreferredLanguage;
  reminder_time: string;
  do_not_disturb_start: string;
  do_not_disturb_end: string;
  theme_preference: ThemePreference;
  font_size: FontSize;
  research_consent: boolean;
  is_active: boolean;
  last_login_at: string | null;
  created_at: string;
  updated_at: string;
}

/**
 * Sanitized user object (without password_hash) for API responses.
 */
export type SafeUser = Omit<User, 'password_hash'>;

// ─── PHQ-9 Submission ───
export interface PHQ9Submission {
  id: string;
  user_id: string;
  submitted_at: string;
  q1_score: number;
  q2_score: number;
  q3_score: number;
  q4_score: number;
  q5_score: number;
  q6_score: number;
  q7_score: number;
  q8_score: number;
  q9_score: number;
  total_score: number;
  severity_level: SeverityLevel;
  suicide_risk_flag: boolean;
  is_synced: boolean;
  device_timestamp: string | null;
  created_at: string;
}

// ─── PMQ-9 Submission ───
export interface PMQ9Submission {
  id: string;
  user_id: string;
  submitted_at: string;
  q1_score: number;
  q2_score: number;
  q3_score: number;
  q4_score: number;
  q5_score: number;
  q6_score: number;
  q7_score: number;
  q8_score: number;
  q9_score: number;
  total_score: number;
  severity_level: SeverityLevel;
  mania_risk_flag: boolean;
  is_synced: boolean;
  device_timestamp: string | null;
  created_at: string;
}

// ─── Reminder ───
export interface Reminder {
  id: string;
  user_id: string;
  reminder_type: ReminderType;
  scheduled_at: string;
  is_completed: boolean;
  is_snoozed: boolean;
  snooze_until: string | null;
  missed_reason: string | null;
  created_at: string;
}

// ─── Clinician Note ───
export interface ClinicianNote {
  id: string;
  clinician_id: string;
  patient_id: string;
  note_text: string;
  created_at: string;
  updated_at: string;
}

// ─── Notification History ───
export interface NotificationHistoryItem {
  id: string;
  user_id: string;
  notification_type: NotificationType;
  title: string;
  body: string;
  is_read: boolean;
  sent_at: string;
}

// ─── API Response Format (AGENTS.md §5.8) ───
export interface ApiResponse<T = unknown> {
  success: boolean;
  message: string;
  data: T;
  meta?: PaginationMeta;
  timestamp: string;
}

// ─── API Error Format (AGENTS.md §5.9) ───
export interface ApiError {
  success: false;
  error: {
    code: string;
    message: string;
    details?: Array<{ field: string; message: string }>;
  };
  timestamp: string;
}

// ─── Pagination ───
export interface PaginationMeta {
  page: number;
  limit: number;
  total: number;
  total_pages: number;
}

// ─── JWT Payload ───
export interface JwtPayload {
  userId: string;
  email: string;
  role: UserRole;
}

// ─── Express Request with authenticated user ───
import { Request } from 'express';

export interface AuthenticatedRequest extends Request {
  user?: JwtPayload;
}
