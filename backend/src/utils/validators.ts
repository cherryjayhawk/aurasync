import { z } from 'zod';

/**
 * Zod validation schemas for all API request bodies.
 * Enforces constraints from AGENTS.md §3 & §4.
 */

// Score must be 0–3 (4-point Likert scale)
const scoreField = z.number().int().min(0).max(3);

// ─── Auth Schemas ───

/**
 * Registration: F-AUTH-01
 * Password must meet security requirements:
 *   min 8 chars, uppercase, lowercase, number.
 */
export const registerSchema = z.object({
  email: z.string().email('Email tidak valid'),
  password: z
    .string()
    .min(8, 'Password minimal 8 karakter')
    .regex(/[A-Z]/, 'Password harus mengandung huruf besar')
    .regex(/[a-z]/, 'Password harus mengandung huruf kecil')
    .regex(/[0-9]/, 'Password harus mengandung angka'),
  full_name: z.string().min(1, 'Nama lengkap wajib diisi').max(100),
  date_of_birth: z.string().optional(),
  role: z.enum(['patient', 'clinician']).optional().default('patient'),
  emergency_contact_name: z.string().max(100).optional(),
  emergency_contact_phone: z.string().max(20).optional(),
});

export const loginSchema = z.object({
  email: z.string().email('Email tidak valid'),
  password: z.string().min(1, 'Password wajib diisi'),
});

export const refreshTokenSchema = z.object({
  refresh_token: z.string().min(1, 'Refresh token wajib diisi'),
});

export const forgotPasswordSchema = z.object({
  email: z.string().email('Email tidak valid'),
});

export const resetPasswordSchema = z.object({
  token: z.string().min(1, 'Token wajib diisi'),
  new_password: z
    .string()
    .min(8, 'Password minimal 8 karakter')
    .regex(/[A-Z]/, 'Password harus mengandung huruf besar')
    .regex(/[a-z]/, 'Password harus mengandung huruf kecil')
    .regex(/[0-9]/, 'Password harus mengandung angka'),
});

export const updateProfileSchema = z.object({
  full_name: z.string().min(1).max(100).optional(),
  date_of_birth: z.string().optional(),
  emergency_contact_name: z.string().max(100).optional().nullable(),
  emergency_contact_phone: z.string().max(20).optional().nullable(),
  preferred_language: z.enum(['id', 'en']).optional(),
  reminder_time: z.string().optional(),
  do_not_disturb_start: z.string().optional(),
  do_not_disturb_end: z.string().optional(),
  theme_preference: z.enum(['light', 'dark', 'system']).optional(),
  font_size: z.enum(['small', 'medium', 'large']).optional(),
  research_consent: z.boolean().optional(),
});

// ─── PHQ-9 Schema (F-PHQ9-01) ───
export const phq9SubmissionSchema = z.object({
  q1_score: scoreField,
  q2_score: scoreField,
  q3_score: scoreField,
  q4_score: scoreField,
  q5_score: scoreField,
  q6_score: scoreField,
  q7_score: scoreField,
  q8_score: scoreField,
  q9_score: scoreField,
  device_timestamp: z.string().optional(),
});

// ─── PMQ-9 Schema (F-PMQ9-01) ───
export const pmq9SubmissionSchema = z.object({
  q1_score: scoreField,
  q2_score: scoreField,
  q3_score: scoreField,
  q4_score: scoreField,
  q5_score: scoreField,
  q6_score: scoreField,
  q7_score: scoreField,
  q8_score: scoreField,
  q9_score: scoreField,
  device_timestamp: z.string().optional(),
});

// ─── Reminder Schema ───
export const createReminderSchema = z.object({
  reminder_type: z.enum(['phq9', 'pmq9', 'daily_checkin', 'motivational']),
  scheduled_at: z.string().min(1, 'Waktu jadwal wajib diisi'),
});

export const updateReminderSchema = z.object({
  scheduled_at: z.string().optional(),
  is_snoozed: z.boolean().optional(),
  snooze_until: z.string().optional().nullable(),
  missed_reason: z.string().max(50).optional().nullable(),
});

// ─── Clinician Note Schema ───
export const clinicianNoteSchema = z.object({
  note_text: z.string().min(1, 'Catatan tidak boleh kosong'),
});

// ─── Clinician Invite Schema ───
export const clinicianInviteSchema = z.object({
  patient_email: z.string().email('Email pasien tidak valid'),
});
