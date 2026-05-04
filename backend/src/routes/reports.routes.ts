import { Router, Response } from 'express';
import { query } from '../database/pool';
import { AuthenticatedRequest } from '../types';
import { sendSuccess, sendError, buildPaginationMeta } from '../utils/helpers';
import { authenticate } from '../middleware/auth';

const router = Router();
router.use(authenticate);

// POST /api/v1/reports/generate — F-REPORT-01
router.post('/generate', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    // In production: queue a background job for PDF generation.
    // For now, return a job ID placeholder.
    const jobId = require('uuid').v4();

    await query(
      `INSERT INTO activity_logs (user_id, action, entity_type, metadata)
       VALUES ($1, 'REPORT_GENERATE', 'report', $2)`,
      [userId, JSON.stringify({ job_id: jobId, status: 'queued' })]
    );

    sendSuccess(res, { job_id: jobId, status: 'queued' }, 'Laporan sedang dibuat', 202);
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// GET /api/v1/reports — List generated reports
router.get('/', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const page = Math.max(1, parseInt(req.query.page as string) || 1);
    const limit = Math.min(50, Math.max(1, parseInt(req.query.limit as string) || 20));
    const offset = (page - 1) * limit;

    const cnt = await query(
      `SELECT COUNT(*) FROM activity_logs WHERE user_id=$1 AND action='REPORT_GENERATE'`,
      [req.user!.userId]
    );
    const total = parseInt(cnt.rows[0].count, 10);

    const result = await query(
      `SELECT id, metadata, created_at FROM activity_logs
       WHERE user_id=$1 AND action='REPORT_GENERATE'
       ORDER BY created_at DESC LIMIT $2 OFFSET $3`,
      [req.user!.userId, limit, offset]
    );

    sendSuccess(res, result.rows, 'Daftar laporan berhasil dimuat', 200, buildPaginationMeta(page, limit, total));
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// GET /api/v1/reports/:id — Download report (placeholder)
router.get('/:id', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      `SELECT id, metadata, created_at FROM activity_logs
       WHERE id=$1 AND user_id=$2 AND action='REPORT_GENERATE'`,
      [req.params.id, req.user!.userId]
    );
    if (!result.rows.length) { sendError(res, 'NOT_FOUND', 'Laporan tidak ditemukan', 404); return; }
    sendSuccess(res, result.rows[0], 'Detail laporan berhasil dimuat');
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// POST /api/v1/reports/share — F-REPORT-02
router.post('/share', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const shareToken = require('uuid').v4();
    sendSuccess(res, {
      share_url: `/api/v1/reports/shared/${shareToken}`,
      expires_in: '7 days',
    }, 'Tautan berbagi berhasil dibuat', 201);
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

export default router;
