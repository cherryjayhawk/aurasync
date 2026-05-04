import { Response, NextFunction } from 'express';
import jwt from 'jsonwebtoken';
import config from '../config';
import { AuthenticatedRequest, JwtPayload } from '../types';
import { sendError } from '../utils/helpers';

/**
 * JWT authentication middleware.
 * Verifies the Bearer token from the Authorization header,
 * and attaches the decoded user payload to `req.user`.
 */
export function authenticate(
  req: AuthenticatedRequest,
  res: Response,
  next: NextFunction
): void {
  const authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    sendError(res, 'UNAUTHORIZED', 'Token autentikasi diperlukan', 401);
    return;
  }

  const token = authHeader.split(' ')[1];

  try {
    const decoded = jwt.verify(token, config.jwt.secret) as JwtPayload;
    req.user = decoded;
    next();
  } catch (error) {
    if (error instanceof jwt.TokenExpiredError) {
      sendError(res, 'TOKEN_EXPIRED', 'Token telah kadaluarsa', 401);
    } else {
      sendError(res, 'INVALID_TOKEN', 'Token tidak valid', 401);
    }
  }
}

/**
 * Role-based authorization middleware.
 * Must be used AFTER `authenticate`.
 */
export function authorize(...roles: string[]) {
  return (req: AuthenticatedRequest, res: Response, next: NextFunction): void => {
    if (!req.user) {
      sendError(res, 'UNAUTHORIZED', 'Pengguna tidak terautentikasi', 401);
      return;
    }

    if (!roles.includes(req.user.role)) {
      sendError(res, 'FORBIDDEN', 'Anda tidak memiliki izin untuk mengakses resource ini', 403);
      return;
    }

    next();
  };
}
