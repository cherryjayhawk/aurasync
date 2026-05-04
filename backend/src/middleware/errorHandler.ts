import { Request, Response, NextFunction } from 'express';
import { sendError } from '../utils/helpers';

/**
 * Global error handling middleware.
 * Catches unhandled errors and returns a consistent error response.
 * Per AGENTS.md §6 rule 6: gentle error messages without blame.
 */
export function errorHandler(
  err: Error,
  _req: Request,
  res: Response,
  _next: NextFunction
): void {
  console.error('[Error]', err.stack || err.message);

  sendError(
    res,
    'INTERNAL_ERROR',
    'Terjadi kesalahan. Silakan coba lagi.',
    500
  );
}

/**
 * 404 handler for unmatched routes.
 */
export function notFoundHandler(req: Request, res: Response): void {
  sendError(
    res,
    'NOT_FOUND',
    `Route ${req.method} ${req.path} tidak ditemukan`,
    404
  );
}
