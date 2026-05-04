import { Router, Response } from 'express';
import { query } from '../database/pool';
import { AuthenticatedRequest } from '../types';
import { sendSuccess, sendError, buildPaginationMeta } from '../utils/helpers';
import { authenticate } from '../middleware/auth';
import { authorize } from '../middleware/auth';
import { validate } from '../middleware/validate';
import { clinicianNoteSchema, clinicianInviteSchema } from '../utils/validators';

const router = Router();
router.use(authenticate);
router.use(authorize('clinician'));

// GET /api/v1/clinician/patients — F-CLINIC-01
router.get('/patients', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const id = req.user!.userId;
    const page = Math.max(1, parseInt(req.query.page as string) || 1);
    const limit = Math.min(50, Math.max(1, parseInt(req.query.limit as string) || 20));
    const offset = (page - 1) * limit;
    const cnt = await query(`SELECT COUNT(*) FROM clinician_patients WHERE clinician_id=$1 AND status='active'`, [id]);
    const total = parseInt(cnt.rows[0].count, 10);
    const result = await query(
      `SELECT cp.id as relationship_id, cp.linked_at, u.id as patient_id, u.full_name, u.email,
         (SELECT severity_level FROM phq9_submissions WHERE user_id=u.id ORDER BY submitted_at DESC LIMIT 1) as last_phq9_severity,
         (SELECT severity_level FROM pmq9_submissions WHERE user_id=u.id ORDER BY submitted_at DESC LIMIT 1) as last_pmq9_severity
       FROM clinician_patients cp JOIN users u ON cp.patient_id=u.id
       WHERE cp.clinician_id=$1 AND cp.status='active' ORDER BY u.full_name LIMIT $2 OFFSET $3`, [id, limit, offset]);
    sendSuccess(res, result.rows, 'Daftar pasien berhasil dimuat', 200, buildPaginationMeta(page, limit, total));
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// GET /api/v1/clinician/patients/:id — F-CLINIC-02
router.get('/patients/:id', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const rel = await query(`SELECT id FROM clinician_patients WHERE clinician_id=$1 AND patient_id=$2 AND status='active'`, [req.user!.userId, req.params.id]);
    if (!rel.rows.length) { sendError(res, 'FORBIDDEN', 'Tidak memiliki akses', 403); return; }
    const patient = await query(`SELECT id,email,full_name,date_of_birth,emergency_contact_name,emergency_contact_phone FROM users WHERE id=$1`, [req.params.id]);
    const phq9 = await query(`SELECT * FROM phq9_submissions WHERE user_id=$1 ORDER BY submitted_at DESC LIMIT 20`, [req.params.id]);
    const pmq9 = await query(`SELECT * FROM pmq9_submissions WHERE user_id=$1 ORDER BY submitted_at DESC LIMIT 20`, [req.params.id]);
    const notes = await query(`SELECT * FROM clinician_notes WHERE patient_id=$1 ORDER BY created_at DESC LIMIT 20`, [req.params.id]);
    sendSuccess(res, { patient: patient.rows[0], phq9_history: phq9.rows, pmq9_history: pmq9.rows, notes: notes.rows }, 'Detail pasien berhasil dimuat');
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// POST /api/v1/clinician/patients/:id/notes — F-CLINIC-04
router.post('/patients/:id/notes', validate(clinicianNoteSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const rel = await query(`SELECT id FROM clinician_patients WHERE clinician_id=$1 AND patient_id=$2 AND status='active'`, [req.user!.userId, req.params.id]);
    if (!rel.rows.length) { sendError(res, 'FORBIDDEN', 'Tidak memiliki akses', 403); return; }
    const result = await query(`INSERT INTO clinician_notes (clinician_id,patient_id,note_text) VALUES($1,$2,$3) RETURNING *`, [req.user!.userId, req.params.id, req.body.note_text]);
    await query(`INSERT INTO notification_history (user_id,notification_type,title,body) VALUES($1,'system','Catatan Baru dari Klinisi','Klinisi telah menambahkan catatan baru.')`, [req.params.id]);
    sendSuccess(res, result.rows[0], 'Catatan berhasil ditambahkan', 201);
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// GET /api/v1/clinician/alerts — F-CLINIC-03
router.get('/alerts', async (req: AuthenticatedRequest, res: Response) => {
  try {
    const alerts = await query(
      `SELECT nh.*, u.full_name as patient_name FROM notification_history nh
       JOIN clinician_patients cp ON nh.user_id=cp.patient_id
       JOIN users u ON nh.user_id=u.id
       WHERE cp.clinician_id=$1 AND cp.status='active' AND nh.notification_type='risk_alert'
       ORDER BY nh.sent_at DESC LIMIT 50`, [req.user!.userId]);
    sendSuccess(res, alerts.rows, 'Peringatan risiko berhasil dimuat');
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

// POST /api/v1/clinician/invite — F-CLINIC-05
router.post('/invite', validate(clinicianInviteSchema), async (req: AuthenticatedRequest, res: Response) => {
  try {
    const patient = await query(`SELECT id FROM users WHERE email=$1 AND role='patient' AND is_active=true`, [req.body.patient_email]);
    if (!patient.rows.length) { sendError(res, 'NOT_FOUND', 'Pasien tidak ditemukan', 404); return; }
    const pid = patient.rows[0].id;
    const existing = await query(`SELECT id,status FROM clinician_patients WHERE clinician_id=$1 AND patient_id=$2`, [req.user!.userId, pid]);
    if (existing.rows.length && existing.rows[0].status === 'active') { sendError(res, 'ALREADY_EXISTS', 'Hubungan sudah aktif', 409); return; }
    if (existing.rows.length) {
      await query(`UPDATE clinician_patients SET status='pending',linked_at=CURRENT_TIMESTAMP WHERE clinician_id=$1 AND patient_id=$2`, [req.user!.userId, pid]);
    } else {
      await query(`INSERT INTO clinician_patients (clinician_id,patient_id) VALUES($1,$2)`, [req.user!.userId, pid]);
    }
    await query(`INSERT INTO notification_history (user_id,notification_type,title,body) VALUES($1,'system','Undangan Klinisi','Seorang klinisi ingin memantau data Anda.')`, [pid]);
    sendSuccess(res, null, 'Undangan berhasil dikirim', 201);
  } catch (e) { console.error(e); sendError(res, 'INTERNAL_ERROR', 'Terjadi kesalahan', 500); }
});

export default router;
