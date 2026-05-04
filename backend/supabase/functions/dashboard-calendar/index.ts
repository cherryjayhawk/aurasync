/**
 * Dashboard Calendar Edge Function
 *
 * GET /functions/v1/dashboard-calendar?month=5&year=2026
 *
 * Calls the `get_dashboard_calendar` PostgreSQL RPC function
 * to return heatmap data for a specific month.
 * Replaces Express dashboard.routes.ts GET /calendar.
 */

import { createClient } from 'https://esm.sh/@supabase/supabase-js@2';
import { handleCors } from '../_shared/cors.ts';
import { sendSuccess, sendError } from '../_shared/helpers.ts';

Deno.serve(async (req) => {
  const corsResponse = handleCors(req);
  if (corsResponse) return corsResponse;

  if (req.method !== 'GET') {
    return sendError('METHOD_NOT_ALLOWED', 'Hanya metode GET yang diizinkan', 405);
  }

  try {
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

    const url = new URL(req.url);
    const now = new Date();
    const month = parseInt(url.searchParams.get('month') || String(now.getMonth() + 1));
    const year = parseInt(url.searchParams.get('year') || String(now.getFullYear()));

    if (isNaN(month) || month < 1 || month > 12 || isNaN(year)) {
      return sendError('VALIDATION_ERROR', 'Parameter bulan/tahun tidak valid', 400);
    }

    const supabaseAdmin = createClient(
      Deno.env.get('SUPABASE_URL') ?? '',
      Deno.env.get('SUPABASE_SERVICE_ROLE_KEY') ?? '',
    );

    const { data, error } = await supabaseAdmin.rpc('get_dashboard_calendar', {
      p_user_id: user.id,
      p_month: month,
      p_year: year,
    });

    if (error) {
      console.error('Dashboard calendar RPC error:', error);
      return sendError('INTERNAL_ERROR', 'Terjadi kesalahan', 500);
    }

    return sendSuccess(data, 'Data kalender berhasil dimuat');
  } catch (error) {
    console.error('Dashboard calendar error:', error);
    return sendError('INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});
