import { Router, Response } from 'express';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import { v4 as uuidv4 } from 'uuid';
import { query } from '../database/pool';
import config from '../config';
import { AuthenticatedRequest, JwtPayload } from '../types';
import { sendSuccess, sendError, sanitizeUser } from '../utils/helpers';
import { authenticate } from '../middleware/auth';
import { validate } from '../middleware/validate';
import {
  registerSchema,
  loginSchema,
  refreshTokenSchema,
  updateProfileSchema,
  forgotPasswordSchema,
  resetPasswordSchema,
} from '../utils/validators';

const router = Router();

/**
 * Generate JWT access + refresh token pair.
 */
function generateTokens(payload: JwtPayload) {
  const accessToken = jwt.sign(payload, config.jwt.secret, {
    expiresIn: config.jwt.expiresIn as string | number,
  } as jwt.SignOptions);
  const refreshToken = jwt.sign(payload, config.jwt.refreshSecret, {
    expiresIn: config.jwt.refreshExpiresIn as string | number,
  } as jwt.SignOptions);
  return { accessToken, refreshToken };
}

// ─── POST /api/v1/auth/register ───
// F-AUTH-01: User Registration
router.post('/register', validate(registerSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const { email, password, full_name, date_of_birth, role, emergency_contact_name, emergency_contact_phone } = req.body;

    // Check if email already exists
    const existing = await query('SELECT id FROM users WHERE email = $1', [email]);
    if (existing.rows.length > 0) {
      sendError(res, 'EMAIL_EXISTS', 'Email sudah terdaftar', 409);
      return;
    }

    // Hash password
    const salt = await bcrypt.genSalt(12);
    const password_hash = await bcrypt.hash(password, salt);

    // Insert user
    const result = await query(
      `INSERT INTO users (email, password_hash, full_name, date_of_birth, role, emergency_contact_name, emergency_contact_phone)
       VALUES ($1, $2, $3, $4, $5, $6, $7)
       RETURNING *`,
      [email, password_hash, full_name, date_of_birth || null, role || 'patient', emergency_contact_name || null, emergency_contact_phone || null]
    );

    const user = result.rows[0];

    // Generate tokens
    const tokenPayload: JwtPayload = { userId: user.id, email: user.email, role: user.role };
    const { accessToken, refreshToken } = generateTokens(tokenPayload);

    // Store refresh token
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000); // 7 days
    await query(
      'INSERT INTO refresh_tokens (user_id, token, expires_at) VALUES ($1, $2, $3)',
      [user.id, refreshToken, expiresAt.toISOString()]
    );

    // Log activity
    await query(
      `INSERT INTO activity_logs (user_id, action, entity_type, entity_id, ip_address)
       VALUES ($1, $2, $3, $4, $5)`,
      [user.id, 'REGISTER', 'user', user.id, req.ip]
    );

    sendSuccess(res, {
      user: sanitizeUser(user),
      access_token: accessToken,
      refresh_token: refreshToken,
    }, 'Registrasi berhasil', 201);
  } catch (error) {
    console.error('[Auth] Register error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat registrasi', 500);
  }
});

// ─── POST /api/v1/auth/login ───
// F-AUTH-02: User Login
router.post('/login', validate(loginSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const { email, password } = req.body;

    // Find user by email
    const result = await query('SELECT * FROM users WHERE email = $1 AND is_active = true', [email]);
    if (result.rows.length === 0) {
      // Generic message to prevent user enumeration (F-AUTH-02 / Testing §7.2)
      sendError(res, 'INVALID_CREDENTIALS', 'Email atau password salah', 401);
      return;
    }

    const user = result.rows[0];

    // Verify password
    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      sendError(res, 'INVALID_CREDENTIALS', 'Email atau password salah', 401);
      return;
    }

    // Generate tokens
    const tokenPayload: JwtPayload = { userId: user.id, email: user.email, role: user.role };
    const { accessToken, refreshToken } = generateTokens(tokenPayload);

    // Store refresh token
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);
    await query(
      'INSERT INTO refresh_tokens (user_id, token, expires_at) VALUES ($1, $2, $3)',
      [user.id, refreshToken, expiresAt.toISOString()]
    );

    // Update last login timestamp
    await query('UPDATE users SET last_login_at = CURRENT_TIMESTAMP WHERE id = $1', [user.id]);

    // Log activity
    await query(
      `INSERT INTO activity_logs (user_id, action, entity_type, entity_id, ip_address)
       VALUES ($1, $2, $3, $4, $5)`,
      [user.id, 'LOGIN', 'user', user.id, req.ip]
    );

    sendSuccess(res, {
      user: sanitizeUser(user),
      access_token: accessToken,
      refresh_token: refreshToken,
    }, 'Login berhasil');
  } catch (error) {
    console.error('[Auth] Login error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat login', 500);
  }
});

// ─── POST /api/v1/auth/refresh ───
// Refresh access token using a valid refresh token
router.post('/refresh', validate(refreshTokenSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const { refresh_token } = req.body;

    // Verify refresh token
    let decoded: JwtPayload;
    try {
      decoded = jwt.verify(refresh_token, config.jwt.refreshSecret) as JwtPayload;
    } catch {
      sendError(res, 'INVALID_TOKEN', 'Refresh token tidak valid', 401);
      return;
    }

    // Check if refresh token exists in DB
    const tokenResult = await query(
      'SELECT * FROM refresh_tokens WHERE token = $1 AND expires_at > CURRENT_TIMESTAMP',
      [refresh_token]
    );
    if (tokenResult.rows.length === 0) {
      sendError(res, 'INVALID_TOKEN', 'Refresh token tidak ditemukan atau kadaluarsa', 401);
      return;
    }

    // Delete old refresh token
    await query('DELETE FROM refresh_tokens WHERE token = $1', [refresh_token]);

    // Generate new token pair
    const tokenPayload: JwtPayload = { userId: decoded.userId, email: decoded.email, role: decoded.role };
    const { accessToken, refreshToken: newRefreshToken } = generateTokens(tokenPayload);

    // Store new refresh token
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);
    await query(
      'INSERT INTO refresh_tokens (user_id, token, expires_at) VALUES ($1, $2, $3)',
      [decoded.userId, newRefreshToken, expiresAt.toISOString()]
    );

    sendSuccess(res, {
      access_token: accessToken,
      refresh_token: newRefreshToken,
    }, 'Token berhasil diperbarui');
  } catch (error) {
    console.error('[Auth] Refresh error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat refresh token', 500);
  }
});

// ─── POST /api/v1/auth/logout ───
// Invalidate refresh tokens
router.post('/logout', authenticate, async (req: AuthenticatedRequest, res: Response) => {
  try {
    // Delete all refresh tokens for this user
    await query('DELETE FROM refresh_tokens WHERE user_id = $1', [req.user!.userId]);

    // Log activity
    await query(
      `INSERT INTO activity_logs (user_id, action, entity_type, entity_id, ip_address)
       VALUES ($1, $2, $3, $4, $5)`,
      [req.user!.userId, 'LOGOUT', 'user', req.user!.userId, req.ip]
    );

    sendSuccess(res, null, 'Logout berhasil');
  } catch (error) {
    console.error('[Auth] Logout error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat logout', 500);
  }
});

// ─── POST /api/v1/auth/forgot-password ───
// F-AUTH-03: Password Reset (send reset token)
router.post('/forgot-password', validate(forgotPasswordSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const { email } = req.body;

    // Always return success to prevent user enumeration
    const result = await query('SELECT id FROM users WHERE email = $1 AND is_active = true', [email]);
    if (result.rows.length > 0) {
      // In production: send email with reset link containing a signed JWT
      const resetToken = jwt.sign({ userId: result.rows[0].id }, config.jwt.secret, { expiresIn: '1h' } as jwt.SignOptions);
      console.log(`[Auth] Password reset token for ${email}: ${resetToken}`);
      // TODO: Integrate email service to send reset link
    }

    sendSuccess(res, null, 'Jika email terdaftar, tautan reset password telah dikirim');
  } catch (error) {
    console.error('[Auth] Forgot password error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── POST /api/v1/auth/reset-password ───
// F-AUTH-03: Reset password with token
router.post('/reset-password', validate(resetPasswordSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const { token, new_password } = req.body;

    let decoded: { userId: string };
    try {
      decoded = jwt.verify(token, config.jwt.secret) as { userId: string };
    } catch {
      sendError(res, 'INVALID_TOKEN', 'Token reset tidak valid atau telah kadaluarsa', 400);
      return;
    }

    const salt = await bcrypt.genSalt(12);
    const password_hash = await bcrypt.hash(new_password, salt);

    await query('UPDATE users SET password_hash = $1, updated_at = CURRENT_TIMESTAMP WHERE id = $2', [password_hash, decoded.userId]);

    // Invalidate all refresh tokens
    await query('DELETE FROM refresh_tokens WHERE user_id = $1', [decoded.userId]);

    sendSuccess(res, null, 'Password berhasil direset');
  } catch (error) {
    console.error('[Auth] Reset password error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat reset password', 500);
  }
});

// ─── GET /api/v1/auth/me ───
// F-AUTH-04: Get current user profile
router.get('/me', authenticate, async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query('SELECT * FROM users WHERE id = $1 AND is_active = true', [req.user!.userId]);
    if (result.rows.length === 0) {
      sendError(res, 'NOT_FOUND', 'Pengguna tidak ditemukan', 404);
      return;
    }

    sendSuccess(res, sanitizeUser(result.rows[0]), 'Profil berhasil dimuat');
  } catch (error) {
    console.error('[Auth] Get profile error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── PUT /api/v1/auth/me ───
// F-AUTH-04: Update profile (cannot change email)
router.put('/me', authenticate, validate(updateProfileSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const updates = req.body;
    const fields: string[] = [];
    const values: unknown[] = [];
    let paramIndex = 1;

    // Build dynamic UPDATE query
    for (const [key, value] of Object.entries(updates)) {
      fields.push(`${key} = $${paramIndex}`);
      values.push(value);
      paramIndex++;
    }

    if (fields.length === 0) {
      sendError(res, 'VALIDATION_ERROR', 'Tidak ada data yang diperbarui', 400);
      return;
    }

    fields.push(`updated_at = CURRENT_TIMESTAMP`);
    values.push(req.user!.userId);

    const result = await query(
      `UPDATE users SET ${fields.join(', ')} WHERE id = $${paramIndex} RETURNING *`,
      values
    );

    sendSuccess(res, sanitizeUser(result.rows[0]), 'Profil berhasil diperbarui');
  } catch (error) {
    console.error('[Auth] Update profile error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat memperbarui profil', 500);
  }
});

// ─── DELETE /api/v1/auth/me ───
// F-AUTH-05: Account Deactivation (soft delete)
router.delete('/me', authenticate, async (req: AuthenticatedRequest, res: Response) => {
  try {
    await query(
      'UPDATE users SET is_active = false, updated_at = CURRENT_TIMESTAMP WHERE id = $1',
      [req.user!.userId]
    );

    // Invalidate all tokens
    await query('DELETE FROM refresh_tokens WHERE user_id = $1', [req.user!.userId]);

    // Log activity
    await query(
      `INSERT INTO activity_logs (user_id, action, entity_type, entity_id, ip_address)
       VALUES ($1, $2, $3, $4, $5)`,
      [req.user!.userId, 'DEACTIVATE_ACCOUNT', 'user', req.user!.userId, req.ip]
    );

    sendSuccess(res, null, 'Akun berhasil dinonaktifkan');
  } catch (error) {
    console.error('[Auth] Deactivate error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat menonaktifkan akun', 500);
  }
});

export default router;
