/**
 * Shared helper functions for Supabase Edge Functions.
 * Migrated from backend/src/utils/helpers.ts
 *
 * Severity calculation logic and standardized response format
 * per AGENTS.md §5.8 and §5.9.
 */

import { corsHeaders } from './cors.ts';

// ─── Types ───

export type SeverityLevel = 'minimal' | 'mild' | 'moderate' | 'moderately_severe' | 'severe';

export interface ApiResponse<T = unknown> {
  success: boolean;
  message: string;
  data: T;
  meta?: {
    page: number;
    limit: number;
    total: number;
    total_pages: number;
  };
  timestamp: string;
}

export interface ApiError {
  success: false;
  error: {
    code: string;
    message: string;
    details?: Array<{ field: string; message: string }>;
  };
  timestamp: string;
}

// ─── Response Helpers ───

/**
 * Send a standardized success JSON response (AGENTS.md §5.8).
 */
export function sendSuccess<T>(
  data: T,
  message = 'Operation successful',
  statusCode = 200,
): Response {
  const body: ApiResponse<T> = {
    success: true,
    message,
    data,
    timestamp: new Date().toISOString(),
  };

  return new Response(JSON.stringify(body), {
    status: statusCode,
    headers: { ...corsHeaders, 'Content-Type': 'application/json' },
  });
}

/**
 * Send a standardized error JSON response (AGENTS.md §5.9).
 */
export function sendError(
  code: string,
  message: string,
  statusCode = 400,
  details?: Array<{ field: string; message: string }>,
): Response {
  const body: ApiError = {
    success: false,
    error: { code, message },
    timestamp: new Date().toISOString(),
  };

  if (details && details.length > 0) {
    body.error.details = details;
  }

  return new Response(JSON.stringify(body), {
    status: statusCode,
    headers: { ...corsHeaders, 'Content-Type': 'application/json' },
  });
}

// ─── Severity Calculation ───

/**
 * Calculate PHQ-9 severity level from total score.
 * Based on Kroenke et al. scoring thresholds (AGENTS.md §3.2, F-PHQ9-04):
 *   0–4: Minimal, 5–9: Mild, 10–14: Moderate,
 *   15–19: Moderately Severe, 20–27: Severe
 */
export function calculatePHQ9Severity(totalScore: number): SeverityLevel {
  if (totalScore <= 4) return 'minimal';
  if (totalScore <= 9) return 'mild';
  if (totalScore <= 14) return 'moderate';
  if (totalScore <= 19) return 'moderately_severe';
  return 'severe';
}

/**
 * Calculate PMQ-9 severity level from total score.
 * Based on Cerimele et al. (2022) validated thresholds (AGENTS.md §3.3, F-PMQ9-03).
 */
export function calculatePMQ9Severity(totalScore: number): SeverityLevel {
  if (totalScore <= 4) return 'minimal';
  if (totalScore <= 9) return 'mild';
  if (totalScore <= 14) return 'moderate';
  if (totalScore <= 19) return 'moderately_severe';
  return 'severe';
}
