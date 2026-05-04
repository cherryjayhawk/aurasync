import { Response } from 'express';
import { ApiResponse, ApiError, PaginationMeta, SeverityLevel } from '../types';

/**
 * Send a standardized success response (AGENTS.md §5.8).
 */
export function sendSuccess<T>(
  res: Response,
  data: T,
  message = 'Operation successful',
  statusCode = 200,
  meta?: PaginationMeta
): void {
  const response: ApiResponse<T> = {
    success: true,
    message,
    data,
    timestamp: new Date().toISOString(),
  };

  if (meta) {
    response.meta = meta;
  }

  res.status(statusCode).json(response);
}

/**
 * Send a standardized error response (AGENTS.md §5.9).
 */
export function sendError(
  res: Response,
  code: string,
  message: string,
  statusCode = 400,
  details?: Array<{ field: string; message: string }>
): void {
  const response: ApiError = {
    success: false,
    error: {
      code,
      message,
    },
    timestamp: new Date().toISOString(),
  };

  if (details && details.length > 0) {
    response.error.details = details;
  }

  res.status(statusCode).json(response);
}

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
 * Uses the same bracket ranges as PHQ-9 for consistency.
 */
export function calculatePMQ9Severity(totalScore: number): SeverityLevel {
  if (totalScore <= 4) return 'minimal';
  if (totalScore <= 9) return 'mild';
  if (totalScore <= 14) return 'moderate';
  if (totalScore <= 19) return 'moderately_severe';
  return 'severe';
}

/**
 * Remove sensitive fields from a user object before sending to the client.
 */
export function sanitizeUser(user: Record<string, unknown>): Record<string, unknown> {
  const { password_hash, ...safeUser } = user;
  return safeUser;
}

/**
 * Build pagination metadata.
 */
export function buildPaginationMeta(
  page: number,
  limit: number,
  total: number
): PaginationMeta {
  return {
    page,
    limit,
    total,
    total_pages: Math.ceil(total / limit),
  };
}
