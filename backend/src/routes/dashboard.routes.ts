import { Router, Response } from 'express';
import { query } from '../database/pool';
import { AuthenticatedRequest } from '../types';
import { sendSuccess, sendError } from '../utils/helpers';
import { authenticate } from '../middleware/auth';

const router = Router();

// All dashboard routes require authentication
router.use(authenticate);

// ─── GET /api/v1/dashboard/summary ───
// Combined latest PHQ-9 + PMQ-9 + streak info (AGENTS.md §5.4)
router.get('/summary', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;

    // Latest PHQ-9
    const latestPHQ9 = await query(
      `SELECT * FROM phq9_submissions WHERE user_id = $1 ORDER BY submitted_at DESC LIMIT 1`,
      [userId]
    );

    // Latest PMQ-9
    const latestPMQ9 = await query(
      `SELECT * FROM pmq9_submissions WHERE user_id = $1 ORDER BY submitted_at DESC LIMIT 1`,
      [userId]
    );

    // Completion streak (F-SCHED-06): count consecutive days with at least one submission
    const streakResult = await query(
      `WITH daily_submissions AS (
         SELECT DISTINCT submitted_at::date as submission_date
         FROM (
           SELECT submitted_at FROM phq9_submissions WHERE user_id = $1
           UNION ALL
           SELECT submitted_at FROM pmq9_submissions WHERE user_id = $1
         ) combined
         ORDER BY submission_date DESC
       ),
       streak AS (
         SELECT submission_date,
                submission_date - (ROW_NUMBER() OVER (ORDER BY submission_date DESC))::int AS grp
         FROM daily_submissions
       )
       SELECT COUNT(*) as streak_count
       FROM streak
       WHERE grp = (SELECT grp FROM streak LIMIT 1)`,
      [userId]
    );

    // Total submissions count
    const phq9Count = await query(
      'SELECT COUNT(*) FROM phq9_submissions WHERE user_id = $1', [userId]
    );
    const pmq9Count = await query(
      'SELECT COUNT(*) FROM pmq9_submissions WHERE user_id = $1', [userId]
    );

    // Unread notifications count
    const unreadNotifs = await query(
      'SELECT COUNT(*) FROM notification_history WHERE user_id = $1 AND is_read = false',
      [userId]
    );

    sendSuccess(res, {
      latest_phq9: latestPHQ9.rows[0] || null,
      latest_pmq9: latestPMQ9.rows[0] || null,
      streak: parseInt(streakResult.rows[0]?.streak_count || '0', 10),
      total_phq9_submissions: parseInt(phq9Count.rows[0].count, 10),
      total_pmq9_submissions: parseInt(pmq9Count.rows[0].count, 10),
      unread_notifications: parseInt(unreadNotifs.rows[0].count, 10),
    }, 'Dashboard berhasil dimuat');
  } catch (error) {
    console.error('[Dashboard] Summary error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/dashboard/trends ───
// Chart data points for visualization (F-VIZ-01, F-VIZ-04)
router.get('/trends', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const period = (req.query.period as string) || '3months';

    let interval = '3 months';
    switch (period) {
      case '1week': interval = '1 week'; break;
      case '1month': interval = '1 month'; break;
      case '3months': interval = '3 months'; break;
      case '6months': interval = '6 months'; break;
      case '1year': interval = '1 year'; break;
    }

    // PHQ-9 trend data
    const phq9Trends = await query(
      `SELECT id, submitted_at, total_score, severity_level, suicide_risk_flag
       FROM phq9_submissions
       WHERE user_id = $1 AND submitted_at >= CURRENT_TIMESTAMP - $2::interval
       ORDER BY submitted_at ASC`,
      [userId, interval]
    );

    // PMQ-9 trend data
    const pmq9Trends = await query(
      `SELECT id, submitted_at, total_score, severity_level, mania_risk_flag
       FROM pmq9_submissions
       WHERE user_id = $1 AND submitted_at >= CURRENT_TIMESTAMP - $2::interval
       ORDER BY submitted_at ASC`,
      [userId, interval]
    );

    sendSuccess(res, {
      phq9: phq9Trends.rows,
      pmq9: pmq9Trends.rows,
      period,
    }, 'Data tren berhasil dimuat');
  } catch (error) {
    console.error('[Dashboard] Trends error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/dashboard/calendar ───
// Calendar heatmap data (F-VIZ-03)
router.get('/calendar', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const month = parseInt(req.query.month as string) || new Date().getMonth() + 1;
    const year = parseInt(req.query.year as string) || new Date().getFullYear();

    // Get all submissions for the given month, picking the latest per day
    const phq9Data = await query(
      `SELECT DISTINCT ON (submitted_at::date)
         submitted_at::date as date, total_score, severity_level, 'phq9' as type
       FROM phq9_submissions
       WHERE user_id = $1
         AND EXTRACT(MONTH FROM submitted_at) = $2
         AND EXTRACT(YEAR FROM submitted_at) = $3
       ORDER BY submitted_at::date, submitted_at DESC`,
      [userId, month, year]
    );

    const pmq9Data = await query(
      `SELECT DISTINCT ON (submitted_at::date)
         submitted_at::date as date, total_score, severity_level, 'pmq9' as type
       FROM pmq9_submissions
       WHERE user_id = $1
         AND EXTRACT(MONTH FROM submitted_at) = $2
         AND EXTRACT(YEAR FROM submitted_at) = $3
       ORDER BY submitted_at::date, submitted_at DESC`,
      [userId, month, year]
    );

    sendSuccess(res, {
      month,
      year,
      phq9: phq9Data.rows,
      pmq9: pmq9Data.rows,
    }, 'Data kalender berhasil dimuat');
  } catch (error) {
    console.error('[Dashboard] Calendar error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

export default router;
