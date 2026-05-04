import { Request, Response, NextFunction } from 'express';
import { ZodSchema, ZodError } from 'zod';
import { sendError } from '../utils/helpers';

/**
 * Express middleware factory that validates `req.body` against a Zod schema.
 * Returns a 400 VALIDATION_ERROR with field-level details on failure.
 */
export function validate(schema: ZodSchema) {
  return (req: Request, res: Response, next: NextFunction): void => {
    try {
      schema.parse(req.body);
      next();
    } catch (error) {
      if (error instanceof ZodError) {
        const details = error.errors.map((err) => ({
          field: err.path.join('.'),
          message: err.message,
        }));

        sendError(res, 'VALIDATION_ERROR', 'Data input tidak valid', 400, details);
      } else {
        sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan validasi', 500);
      }
    }
  };
}
