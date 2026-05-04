import { Router, Response } from 'express';
import { query } from '../database/pool';
import { AuthenticatedRequest } from '../types';
import { sendSuccess, sendError, buildPaginationMeta } from '../utils/helpers';
import { authenticate } from '../middleware/auth';
import { validate } from '../middleware/validate';
import { createReminderSchema, updateReminderSchema } from '../utils/validators';

const router = Router();

// All reminder routes require authentication
router.use(authenticate);

// ─── GET /api/v1/reminders ───
// List upcoming reminders (AGENTS.md §5.5)
router.get('/', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const page = Math.max(1, parseInt(req.query.page as string) || 1);
    const limit = Math.min(50, Math.max(1, parseInt(req.query.limit as string) || 20));
    const offset = (page - 1) * limit;

    const countResult = await query(
      'SELECT COUNT(*) FROM reminders WHERE user_id = $1', [userId]
    );
    const total = parseInt(countResult.rows[0].count, 10);

    const result = await query(
      `SELECT * FROM reminders
       WHERE user_id = $1
       ORDER BY scheduled_at ASC
       LIMIT $2 OFFSET $3`,
      [userId, limit, offset]
    );

    sendSuccess(
      res,
      result.rows,
      'Daftar pengingat berhasil dimuat',
      200,
      buildPaginationMeta(page, limit, total)
    );
  } catch (error) {
    console.error('[Reminders] List error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── POST /api/v1/reminders ───
// Create custom reminder
router.post('/', validate(createReminderSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const { reminder_type, scheduled_at } = req.body;

    const result = await query(
      `INSERT INTO reminders (user_id, reminder_type, scheduled_at)
       VALUES ($1, $2, $3)
       RETURNING *`,
      [userId, reminder_type, scheduled_at]
    );

    sendSuccess(res, result.rows[0], 'Pengingat berhasil dibuat', 201);
  } catch (error) {
    console.error('[Reminders] Create error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat membuat pengingat', 500);
  }
});

// ─── PUT /api/v1/reminders/:id ───
// Update reminder (time, snooze) — F-SCHED-04
router.put('/:id', validate(updateReminderSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const reminderId = req.params.id;

    // Verify ownership
    const existing = await query(
      'SELECT id FROM reminders WHERE id = $1 AND user_id = $2',
      [reminderId, userId]
    );
    if (existing.rows.length === 0) {
      sendError(res, 'NOT_FOUND', 'Pengingat tidak ditemukan', 404);
      return;
    }

    const updates = req.body;
    const fields: string[] = [];
    const values: unknown[] = [];
    let paramIndex = 1;

    for (const [key, value] of Object.entries(updates)) {
      fields.push(`${key} = $${paramIndex}`);
      values.push(value);
      paramIndex++;
    }

    if (fields.length === 0) {
      sendError(res, 'VALIDATION_ERROR', 'Tidak ada data yang diperbarui', 400);
      return;
    }

    values.push(reminderId);
    values.push(userId);

    const result = await query(
      `UPDATE reminders SET ${fields.join(', ')}
       WHERE id = $${paramIndex} AND user_id = $${paramIndex + 1}
       RETURNING *`,
      values
    );

    sendSuccess(res, result.rows[0], 'Pengingat berhasil diperbarui');
  } catch (error) {
    console.error('[Reminders] Update error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat memperbarui pengingat', 500);
  }
});

// ─── DELETE /api/v1/reminders/:id ───
// Cancel reminder
router.delete('/:id', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      'DELETE FROM reminders WHERE id = $1 AND user_id = $2 RETURNING id',
      [req.params.id, req.user!.userId]
    );

    if (result.rows.length === 0) {
      sendError(res, 'NOT_FOUND', 'Pengingat tidak ditemukan', 404);
      return;
    }

    sendSuccess(res, null, 'Pengingat berhasil dihapus');
  } catch (error) {
    console.error('[Reminders] Delete error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── POST /api/v1/reminders/:id/complete ───
// Mark reminder as completed
router.post('/:id/complete', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      `UPDATE reminders SET is_completed = true
       WHERE id = $1 AND user_id = $2
       RETURNING *`,
      [req.params.id, req.user!.userId]
    );

    if (result.rows.length === 0) {
      sendError(res, 'NOT_FOUND', 'Pengingat tidak ditemukan', 404);
      return;
    }

    sendSuccess(res, result.rows[0], 'Pengingat ditandai selesai');
  } catch (error) {
    console.error('[Reminders] Complete error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

export default router;
