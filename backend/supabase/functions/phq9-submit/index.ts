/**
 * PHQ-9 Submission Edge Function
 *
 * POST /functions/v1/phq9-submit
 *
 * Handles:
 * - F-PHQ9-01: Accept 9 item scores
 * - F-PHQ9-02: Suicide risk flag on Item 9 > 0
 * - F-PHQ9-03: Auto score calculation
 * - F-PHQ9-04: Severity interpretation
 * - F-PHQ9-07: Daily submission limit
 *
 * Uses service_role key for multi-table writes (submission + notifications + logs).
 * User auth is verified via the JWT in the Authorization header.
 */

import { createClient } from 'https://esm.sh/@supabase/supabase-js@2';
import { handleCors } from '../_shared/cors.ts';
import { sendSuccess, sendError, calculatePHQ9Severity } from '../_shared/helpers.ts';
import { phq9SubmissionSchema } from '../_shared/validators.ts';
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

    // Create a client with the user's JWT to verify identity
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
    const parsed = phq9SubmissionSchema.safeParse(body);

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

    // ─── F-PHQ9-07: Daily submission limit ───
    const today = new Date().toISOString().split('T')[0];
    const { data: existing } = await supabaseAdmin
      .from('phq9_submissions')
      .select('id')
      .eq('user_id', userId)
      .gte('submitted_at', `${today}T00:00:00Z`)
      .lt('submitted_at', `${today}T23:59:59Z`)
      .limit(1);

    if (existing && existing.length > 0) {
      return sendError(
        'DAILY_LIMIT_REACHED',
        'Anda sudah mengisi kuesioner PHQ-9 hari ini. Silakan coba lagi besok.',
        429,
      );
    }

    // ─── F-PHQ9-03: Calculate total score ───
    const totalScore = q1_score + q2_score + q3_score + q4_score + q5_score +
                       q6_score + q7_score + q8_score + q9_score;

    // ─── F-PHQ9-04: Severity level ───
    const severityLevel = calculatePHQ9Severity(totalScore);

    // ─── F-PHQ9-02: Suicide risk flag ───
    const suicideRiskFlag = q9_score > 0;

    // ─── Insert submission ───
    const { data: submission, error: insertError } = await supabaseAdmin
      .from('phq9_submissions')
      .insert({
        user_id: userId,
        q1_score, q2_score, q3_score, q4_score, q5_score,
        q6_score, q7_score, q8_score, q9_score,
        severity_level: severityLevel,
        suicide_risk_flag: suicideRiskFlag,
        device_timestamp: device_timestamp || null,
      })
      .select()
      .single();

    if (insertError) {
      console.error('PHQ-9 insert error:', insertError);
      return sendError('INTERNAL_ERROR', 'Terjadi kesalahan saat menyimpan kuesioner', 500);
    }

    // ─── Risk alert handling ───
    if (suicideRiskFlag) {
      // Log the risk event
      await supabaseAdmin.from('activity_logs').insert({
        user_id: userId,
        action: 'SUICIDE_RISK_FLAG',
        entity_type: 'phq9_submission',
        entity_id: submission.id,
        metadata: { q9_score, total_score: totalScore, severity: severityLevel },
      });

      // Notify the patient
      await supabaseAdmin.from('notification_history').insert({
        user_id: userId,
        notification_type: 'risk_alert',
        title: 'Peringatan Risiko - PHQ-9',
        body: 'Jawaban Anda pada item 9 menunjukkan risiko. Jika Anda membutuhkan bantuan segera, hubungi layanan krisis atau kontak darurat Anda.',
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
          title: 'Peringatan Risiko Pasien - PHQ-9',
          body: `Pasien menunjukkan risiko pada item 9 PHQ-9 (skor: ${q9_score}). Total skor: ${totalScore} (${severityLevel}).`,
        }));

        if (clinicianNotifs.length > 0) {
          await supabaseAdmin.from('notification_history').insert(clinicianNotifs);
        }
      }
    }

    // ─── Success response ───
    const responseData: Record<string, unknown> = {
      ...submission,
      suicide_risk_flag: suicideRiskFlag,
    };

    if (suicideRiskFlag) {
      responseData.crisis_resources = {
        message: 'Jika Anda memiliki pikiran untuk menyakiti diri sendiri, segera hubungi bantuan.',
        hotlines: [
          { name: 'Into The Light Indonesia', phone: '119 ext. 8' },
          { name: 'Yayasan Pulih', phone: '(021) 788-42580' },
        ],
      };
    }

    return sendSuccess(responseData, 'Kuesioner PHQ-9 berhasil disimpan', 201);
  } catch (error) {
    console.error('PHQ-9 submit error:', error);

    if (error instanceof SyntaxError) {
      return sendError('VALIDATION_ERROR', 'Request body bukan JSON valid', 400);
    }

    return sendError('INTERNAL_ERROR', 'Terjadi kesalahan saat menyimpan kuesioner', 500);
  }
});
