import { Router, Response } from 'express';
import { query } from '../database/pool';
import { AuthenticatedRequest } from '../types';
import {
  sendSuccess,
  sendError,
  calculatePMQ9Severity,
  buildPaginationMeta,
} from '../utils/helpers';
import { authenticate } from '../middleware/auth';
import { validate } from '../middleware/validate';
import { pmq9SubmissionSchema } from '../utils/validators';

const router = Router();

// All PMQ-9 routes require authentication
router.use(authenticate);

// ─── POST /api/v1/pmq9 ───
// F-PMQ9-01, F-PMQ9-02, F-PMQ9-03, F-PMQ9-06, F-PMQ9-07
router.post('/', validate(pmq9SubmissionSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const {
      q1_score, q2_score, q3_score, q4_score, q5_score,
      q6_score, q7_score, q8_score, q9_score,
      device_timestamp,
    } = req.body;

    // F-PMQ9-06: Submission limit — only 1 per day
    const todayCheck = await query(
      `SELECT id FROM pmq9_submissions
       WHERE user_id = $1
         AND submitted_at::date = CURRENT_DATE`,
      [userId]
    );
    if (todayCheck.rows.length > 0) {
      sendError(res, 'DAILY_LIMIT_REACHED', 'Anda sudah mengisi kuesioner PMQ-9 hari ini. Silakan coba lagi besok.', 429);
      return;
    }

    // F-PMQ9-02: Calculate total score
    const totalScore = q1_score + q2_score + q3_score + q4_score + q5_score +
                       q6_score + q7_score + q8_score + q9_score;

    // F-PMQ9-03: Determine severity level
    const severityLevel = calculatePMQ9Severity(totalScore);

    // F-PMQ9-07: Mania risk alert — threshold ≥ 10
    // Risk alerts must NEVER fail silently (AGENTS.md rule #10)
    const maniaRiskFlag = totalScore >= 10;

    const result = await query(
      `INSERT INTO pmq9_submissions
        (user_id, q1_score, q2_score, q3_score, q4_score, q5_score,
         q6_score, q7_score, q8_score, q9_score, severity_level,
         mania_risk_flag, device_timestamp)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12, $13)
       RETURNING *`,
      [
        userId, q1_score, q2_score, q3_score, q4_score, q5_score,
        q6_score, q7_score, q8_score, q9_score, severityLevel,
        maniaRiskFlag, device_timestamp || null,
      ]
    );

    const submission = result.rows[0];

    // If mania risk flag is triggered, create notifications
    if (maniaRiskFlag) {
      // Log the risk event
      await query(
        `INSERT INTO activity_logs (user_id, action, entity_type, entity_id, metadata)
         VALUES ($1, $2, $3, $4, $5)`,
        [userId, 'MANIA_RISK_FLAG', 'pmq9_submission', submission.id,
         JSON.stringify({ total_score: totalScore, severity: severityLevel })]
      );

      // Create notification for the patient
      await query(
        `INSERT INTO notification_history (user_id, notification_type, title, body)
         VALUES ($1, $2, $3, $4)`,
        [
          userId,
          'risk_alert',
          'Peringatan Risiko Mania - PMQ-9',
          'Skor PMQ-9 Anda menunjukkan potensi episode mania. Disarankan untuk segera menghubungi tenaga kesehatan Anda.',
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
            'Peringatan Risiko Mania Pasien - PMQ-9',
            `Pasien menunjukkan skor PMQ-9 tinggi: ${totalScore} (${severityLevel}). Segera lakukan evaluasi.`,
          ]
        );
      }
    }

    sendSuccess(res, {
      ...submission,
      mania_risk_flag: maniaRiskFlag,
      mania_warning: maniaRiskFlag ? {
        message: 'Skor Anda melebihi ambang batas klinis. Harap hubungi tenaga kesehatan Anda.',
        recommendation: 'Disarankan untuk segera berkonsultasi dengan psikiater atau psikolog.',
      } : undefined,
    }, 'Kuesioner PMQ-9 berhasil disimpan', 201);
  } catch (error) {
    console.error('[PMQ9] Submit error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan saat menyimpan kuesioner', 500);
  }
});

// ─── GET /api/v1/pmq9 ───
// F-PMQ9-04: Submission history (paginated)
router.get('/', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user!.userId;
    const page = Math.max(1, parseInt(req.query.page as string) || 1);
    const limit = Math.min(50, Math.max(1, parseInt(req.query.limit as string) || 20));
    const offset = (page - 1) * limit;

    const countResult = await query(
      'SELECT COUNT(*) FROM pmq9_submissions WHERE user_id = $1',
      [userId]
    );
    const total = parseInt(countResult.rows[0].count, 10);

    const result = await query(
      `SELECT * FROM pmq9_submissions
       WHERE user_id = $1
       ORDER BY submitted_at DESC
       LIMIT $2 OFFSET $3`,
      [userId, limit, offset]
    );

    sendSuccess(
      res,
      result.rows,
      'Riwayat PMQ-9 berhasil dimuat',
      200,
      buildPaginationMeta(page, limit, total)
    );
  } catch (error) {
    console.error('[PMQ9] List error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/pmq9/latest ───
router.get('/latest', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      `SELECT * FROM pmq9_submissions
       WHERE user_id = $1
       ORDER BY submitted_at DESC
       LIMIT 1`,
      [req.user!.userId]
    );

    if (result.rows.length === 0) {
      sendSuccess(res, null, 'Belum ada data PMQ-9');
      return;
    }

    sendSuccess(res, result.rows[0], 'Data PMQ-9 terbaru berhasil dimuat');
  } catch (error) {
    console.error('[PMQ9] Latest error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/pmq9/statistics ───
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
       FROM pmq9_submissions
       WHERE user_id = $1
         AND submitted_at >= CURRENT_TIMESTAMP - $2::interval`,
      [userId, interval]
    );

    const trends = await query(
      `SELECT submitted_at, total_score, severity_level
       FROM pmq9_submissions
       WHERE user_id = $1
         AND submitted_at >= CURRENT_TIMESTAMP - $2::interval
       ORDER BY submitted_at ASC`,
      [userId, interval]
    );

    sendSuccess(res, {
      summary: result.rows[0],
      trends: trends.rows,
      period,
    }, 'Statistik PMQ-9 berhasil dimuat');
  } catch (error) {
    console.error('[PMQ9] Statistics error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

// ─── GET /api/v1/pmq9/:id ───
router.get('/:id', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const result = await query(
      'SELECT * FROM pmq9_submissions WHERE id = $1 AND user_id = $2',
      [req.params.id, req.user!.userId]
    );

    if (result.rows.length === 0) {
      sendError(res, 'NOT_FOUND', 'Data PMQ-9 tidak ditemukan', 404);
      return;
    }

    sendSuccess(res, result.rows[0], 'Detail PMQ-9 berhasil dimuat');
  } catch (error) {
    console.error('[PMQ9] Get by ID error:', error);
    sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});

export default router;
