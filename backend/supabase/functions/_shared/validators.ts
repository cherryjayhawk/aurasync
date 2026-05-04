/**
 * Zod validation schemas for Edge Function request bodies.
 * Migrated from backend/src/utils/validators.ts
 *
 * Enforces constraints from AGENTS.md §3 & §4.
 * Uses esm.sh for Deno-compatible Zod import.
 */

import { z } from 'https://esm.sh/zod@3.24.2';

// Score must be 0–3 (4-point Likert scale)
const scoreField = z.number().int().min(0).max(3);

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

export { z };
