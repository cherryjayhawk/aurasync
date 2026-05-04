/**
 * Dashboard Trends Edge Function
 *
 * GET /functions/v1/dashboard-trends?period=3months
 *
 * Calls the `get_dashboard_trends` PostgreSQL RPC function
 * to return PHQ-9 and PMQ-9 trend data for charting.
 * Replaces Express dashboard.routes.ts GET /trends.
 */

import { createClient } from 'https://esm.sh/@supabase/supabase-js@2';
import { handleCors } from '../_shared/cors.ts';
import { sendSuccess, sendError } from '../_shared/helpers.ts';

const PERIOD_MAP: Record<string, string> = {
  '1week': '1 week',
  '1month': '1 month',
  '3months': '3 months',
  '6months': '6 months',
  '1year': '1 year',
};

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
    const period = url.searchParams.get('period') || '3months';
    const interval = PERIOD_MAP[period] || '3 months';

    const supabaseAdmin = createClient(
      Deno.env.get('SUPABASE_URL') ?? '',
      Deno.env.get('SUPABASE_SERVICE_ROLE_KEY') ?? '',
    );

    const { data, error } = await supabaseAdmin.rpc('get_dashboard_trends', {
      p_user_id: user.id,
      p_interval: interval,
    });

    if (error) {
      console.error('Dashboard trends RPC error:', error);
      return sendError('INTERNAL_ERROR', 'Terjadi kesalahan', 500);
    }

    return sendSuccess({ ...data, period }, 'Data tren berhasil dimuat');
  } catch (error) {
    console.error('Dashboard trends error:', error);
    return sendError('INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});
