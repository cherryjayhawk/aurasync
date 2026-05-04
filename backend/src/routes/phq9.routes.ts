import { Router, Response } from 'express';
import { query } from '../database/pool';
import { AuthenticatedRequest } from '../types';
import {
  sendSuccess,
  sendError,
  calculatePHQ9Severity,
  buildPaginationMeta,
} from '../utils/helpers';
import { authenticate } from '../middleware/auth';
import { validate } from '../middleware/validate';
import { phq9SubmissionSchema } from '../utils/validators';

const router = Router();

// All PHQ-9 routes require authentication
router.use(authenticate);

// ─── POST /api/v1/phq9 ───
// F-PHQ9-01, F-PHQ9-02, F-PHQ9-03, F-PHQ9-04, F-PHQ9-07
router.post('/', validate(phq9SubmissionSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const {
      q1_score, q2_score, q3_score, q4_score, q5_score,
      q6_score, q7_score, q8_score, q9_score,
      device_timestamp,
    } = req.body;

    // F-PHQ9-07: Submission limit — only 1 per day
    const todayCheck = await query(
      `SELECT id FROM phq9_submissions
       WHERE user_id = $1
         AND submitted_at::date = CURRENT_DATE`,
      [userId]
    );
    if (todayCheck.rows.length > 0) {
      sendError(res, 'DAILY_LIMIT_REACHED', 'Anda sudah mengisi kuesioner PHQ-9 hari ini. Silakan coba lagi besok.', 429);
      return;
    }

    // F-PHQ9-03: Calculate total score
    const totalScore = q1_score + q2_score + q3_score + q4_score + q5_score +
                       q6_score + q7_score + q8_score + q9_score;

    // F-PHQ9-04: Determine severity level
    const severityLevel = calculatePHQ9Severity(totalScore);

    // F-PHQ9-02: Suicide risk flag — Item 9 > 0 triggers alert
    // Risk alerts must NEVER fail silently (AGENTS.md rule #10)
    const suicideRiskFlag = q9_score > 0;

    const result = await query(
      `INSERT INTO phq9_submissions
        (user_id, q1_score, q2_score, q3_score, q4_score, q5_score,
         q6_score, q7_score, q8_score, q9_score, severity_level,
         suicide_risk_flag, device_timestamp)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12, $13)
       RETURNING *`,
      [
        userId, q1_score, q2_score, q3_score, q4_score, q5_score,
        q6_score, q7_score, q8_score, q9_score, severityLevel,
        suicideRiskFlag, device_timestamp || null,
      ]
    );

    const submission = result.rows[0];

    // If suicide risk flag is triggered, create a notification for clinicians
    if (suicideRiskFlag) {
      // Log the risk alert event
      await query(
        `INSERT INTO activity_logs (user_id, action, entity_type, entity_id, metadata)
         VALUES ($1, $2, $3, $4, $5)`,
        [userId, 'SUICIDE_RISK_FLAG', 'phq9_submission', submission.id,
         JSON.stringify({ q9_score, total_score: totalScore, severity: severityLevel })]
      );

      // Create notification for the patient
      await query(
        `INSERT INTO notification_history (user_id, notification_type, title, body)
         VALUES ($1, $2, $3, $4)`,
        [
          userId,
          'risk_alert',
          'Peringatan Risiko - PHQ-9',
          'Jawaban Anda pada item 9 menunjukkan risiko. Jika Anda membutuhkan bantuan segera, hubungi layanan krisis atau kontak darurat Anda.',
        ]
      );

      // Notify linked clinicians
      const clinicians = await query(
        `SELECT clinician_id FROM clinician_patients WHERE patient_id = $1 AND status = 'active'`,
        [userId]
      );
      for (const row of clinicians.rows) {
        await query(
          `INSERT INTO notification_history (user_id, notification_type, title, body)
           VALUES ($1, $2, $3, $4)`,
          [
            row.clinician_id,
            'risk_alert',
            'Peringatan Risiko Pasien - PHQ-9',
            `Pasien menunjukkan risiko pada item 9 PHQ-9 (skor: ${q9_score}). Total skor: ${totalScore} (${severityLevel}).`,
          ]
        );
      }
    }

    sendSuccess(res, {
      ...submission,
      suicide_risk_flag: suicideRiskFlag,
      crisis_resources: suicideRiskFlag ? {
        message: 'Jika Anda memiliki pikiran untuk menyakiti diri sendiri, segera hubungi bantuan.',
        hotlines: [
          { name: 'Into The Light Indonesia', phone: '119 ext. 8' },
          { name: 'Yayasan Pulih', phone: '(021) 788-42580' },
        ],
      } : undefined,
    }, 'Kuesioner PHQ-9 berhasil disimpan', 201);
  } catch (error) {
    console.error('[PHQ9] Submit error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat menyimpan kuesioner', 500);
  }
});

// ─── GET /api/v1/phq9 ───
// F-PHQ9-05: Submission history (paginated)
router.get('/', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const page = Math.max(1, parseInt(req.query.page as string) || 1);
    const limit = Math.min(50, Math.max(1, parseInt(req.query.limit as string) || 20));
    const offset = (page - 1) * limit;

    const countResult = await query(
      'SELECT COUNT(*) FROM phq9_submissions WHERE user_id = $1',
      [userId]
    );
    const total = parseInt(countResult.rows[0].count, 10);

    const result = await query(
      `SELECT * FROM phq9_submissions
       WHERE user_id = $1
       ORDER BY submitted_at DESC
       LIMIT $2 OFFSET $3`,
      [userId, limit, offset]
    );

    sendSuccess(
      res,
      result.rows,
      'Riwayat PHQ-9 berhasil dimuat',
      200,
      buildPaginationMeta(page, limit, total)
    );
  } catch (error) {
    console.error('[PHQ9] List error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/phq9/latest ───
// Get most recent submission
router.get('/latest', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      `SELECT * FROM phq9_submissions
       WHERE user_id = $1
       ORDER BY submitted_at DESC
       LIMIT 1`,
      [req.user!.userId]
    );

    if (result.rows.length === 0) {
      sendSuccess(res, null, 'Belum ada data PHQ-9');
      return;
    }

    sendSuccess(res, result.rows[0], 'Data PHQ-9 terbaru berhasil dimuat');
  } catch (error) {
    console.error('[PHQ9] Latest error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/phq9/statistics ───
// Trend statistics (avg, min, max, count)
router.get('/statistics', async (req: AuthenticatedRequest, res: Response) => {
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

    const result = await query(
      `SELECT
         COUNT(*) as total_submissions,
         ROUND(AVG(total_score)::numeric, 2) as average_score,
         MIN(total_score) as min_score,
         MAX(total_score) as max_score,
         MODE() WITHIN GROUP (ORDER BY severity_level) as most_common_severity
       FROM phq9_submissions
       WHERE user_id = $1
         AND submitted_at >= CURRENT_TIMESTAMP - $2::interval`,
      [userId, interval]
    );

    // Get trend data points for charting
    const trends = await query(
      `SELECT submitted_at, total_score, severity_level
       FROM phq9_submissions
       WHERE user_id = $1
         AND submitted_at >= CURRENT_TIMESTAMP - $2::interval
       ORDER BY submitted_at ASC`,
      [userId, interval]
    );

    sendSuccess(res, {
      summary: result.rows[0],
      trends: trends.rows,
      period,
    }, 'Statistik PHQ-9 berhasil dimuat');
  } catch (error) {
    console.error('[PHQ9] Statistics error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/phq9/:id ───
// Get single submission detail
router.get('/:id', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      'SELECT * FROM phq9_submissions WHERE id = $1 AND user_id = $2',
      [req.params.id, req.user!.userId]
    );

    if (result.rows.length === 0) {
      sendError(res, 'NOT_FOUND', 'Data PHQ-9 tidak ditemukan', 404);
      return;
    }

    sendSuccess(res, result.rows[0], 'Detail PHQ-9 berhasil dimuat');
  } catch (error) {
    console.error('[PHQ9] Get by ID error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

export default router;
