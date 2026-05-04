/**
 * PMQ-9 Submission Edge Function
 *
 * POST /functions/v1/pmq9-submit
 *
 * Handles:
 * - F-PMQ9-01: Accept 9 item scores
 * - F-PMQ9-02: Auto score calculation
 * - F-PMQ9-03: Severity interpretation
 * - F-PMQ9-06: Daily submission limit
 * - F-PMQ9-07: Mania risk alert (total ≥ 10)
 *
 * Uses service_role key for multi-table writes (submission + notifications + logs).
 * User auth is verified via the JWT in the Authorization header.
 */

import { createClient } from 'https://esm.sh/@supabase/supabase-js@2';
import { handleCors } from '../_shared/cors.ts';
import { sendSuccess, sendError, calculatePMQ9Severity } from '../_shared/helpers.ts';
import { pmq9SubmissionSchema } from '../_shared/validators.ts';
import { z } from 'https://esm.sh/zod@3.24.2';

Deno.serve(async (req) => {
  // Handle CORS preflight
  const corsResponse = handleCors(req);
  if (corsResponse) return corsResponse;

  if (req.method !== 'POST') {
    return sendError('METHOD_NOT_ALLOWED', 'Hanya metode POST yang diizinkan', 405);
  }

  try {
    // ─── Authenticate user ───
    const authHeader = req.headers.get('Authorization');
    if (!authHeader) {
      return sendError('UNAUTHORIZED', 'Token autentikasi diperlukan', 401);
    }

    const supabaseUser = createClient(
      Deno.env.get('SUPABASE_URL') ?? '',
      Deno.env.get('SUPABASE_ANON_KEY') ?? '',
      { global: { headers: { Authorization: authHeader } } },
    );

    const { data: { user }, error: authError } = await supabaseUser.auth.getUser();
    if (authError || !user) {
      return sendError('UNAUTHORIZED', 'Token tidak valid', 401);
    }

    const userId = user.id;

    // ─── Parse & validate body ───
    const body = await req.json();
    const parsed = pmq9SubmissionSchema.safeParse(body);

    if (!parsed.success) {
      const details = parsed.error.errors.map((err) => ({
        field: err.path.join('.'),
        message: err.message,
      }));
      return sendError('VALIDATION_ERROR', 'Data input tidak valid', 400, details);
    }

    const {
      q1_score, q2_score, q3_score, q4_score, q5_score,
      q6_score, q7_score, q8_score, q9_score,
      device_timestamp,
    } = parsed.data;

    // ─── Service role client for privileged operations ───
    const supabaseAdmin = createClient(
      Deno.env.get('SUPABASE_URL') ?? '',
      Deno.env.get('SUPABASE_SERVICE_ROLE_KEY') ?? '',
    );

    // ─── F-PMQ9-06: Daily submission limit ───
    const today = new Date().toISOString().split('T')[0];
    const { data: existing } = await supabaseAdmin
      .from('pmq9_submissions')
      .select('id')
      .eq('user_id', userId)
      .gte('submitted_at', `${today}T00:00:00Z`)
      .lt('submitted_at', `${today}T23:59:59Z`)
      .limit(1);

    if (existing && existing.length > 0) {
      return sendError(
        'DAILY_LIMIT_REACHED',
        'Anda sudah mengisi kuesioner PMQ-9 hari ini. Silakan coba lagi besok.',
        429,
      );
    }

    // ─── F-PMQ9-02: Calculate total score ───
    const totalScore = q1_score + q2_score + q3_score + q4_score + q5_score +
                       q6_score + q7_score + q8_score + q9_score;

    // ─── F-PMQ9-03: Severity level ───
    const severityLevel = calculatePMQ9Severity(totalScore);

    // ─── F-PMQ9-07: Mania risk flag (threshold ≥ 10) ───
    const maniaRiskFlag = totalScore >= 10;

    // ─── Insert submission ───
    const { data: submission, error: insertError } = await supabaseAdmin
      .from('pmq9_submissions')
      .insert({
        user_id: userId,
        q1_score, q2_score, q3_score, q4_score, q5_score,
        q6_score, q7_score, q8_score, q9_score,
        severity_level: severityLevel,
        mania_risk_flag: maniaRiskFlag,
        device_timestamp: device_timestamp || null,
      })
      .select()
      .single();

    if (insertError) {
      console.error('PMQ-9 insert error:', insertError);
      return sendError('INTERNAL_ERROR', 'Terjadi kesalahan saat menyimpan kuesioner', 500);
    }

    // ─── Risk alert handling ───
    if (maniaRiskFlag) {
      // Log the risk event
      await supabaseAdmin.from('activity_logs').insert({
        user_id: userId,
        action: 'MANIA_RISK_FLAG',
        entity_type: 'pmq9_submission',
        entity_id: submission.id,
        metadata: { total_score: totalScore, severity: severityLevel },
      });

      // Notify the patient
      await supabaseAdmin.from('notification_history').insert({
        user_id: userId,
        notification_type: 'risk_alert',
        title: 'Peringatan Risiko Mania - PMQ-9',
        body: 'Skor PMQ-9 Anda menunjukkan potensi episode mania. Disarankan untuk segera menghubungi tenaga kesehatan Anda.',
      });

      // Notify linked clinicians
      const { data: clinicians } = await supabaseAdmin
        .from('clinician_patients')
        .select('clinician_id')
        .eq('patient_id', userId)
        .eq('status', 'active');

      if (clinicians) {
        const clinicianNotifs = clinicians.map((row) => ({
          user_id: row.clinician_id,
          notification_type: 'risk_alert' as const,
          title: 'Peringatan Risiko Mania Pasien - PMQ-9',
          body: `Pasien menunjukkan skor PMQ-9 tinggi: ${totalScore} (${severityLevel}). Segera lakukan evaluasi.`,
        }));

        if (clinicianNotifs.length > 0) {
          await supabaseAdmin.from('notification_history').insert(clinicianNotifs);
        }
      }
    }

    // ─── Success response ───
    const responseData: Record<string, unknown> = {
      ...submission,
      mania_risk_flag: maniaRiskFlag,
    };

    if (maniaRiskFlag) {
      responseData.mania_warning = {
        message: 'Skor Anda melebihi ambang batas klinis. Harap hubungi tenaga kesehatan Anda.',
        recommendation: 'Disarankan untuk segera berkonsultasi dengan psikiater atau psikolog.',
      };
    }

    return sendSuccess(responseData, 'Kuesioner PMQ-9 berhasil disimpan', 201);
  } catch (error) {
    console.error('PMQ-9 submit error:', error);

    if (error instanceof SyntaxError) {
      return sendError('VALIDATION_ERROR', 'Request body bukan JSON valid', 400);
    }

    return sendError('INTERNAL_ERROR', 'Terjadi kesalahan saat menyimpan kuesioner', 500);
  }
});
