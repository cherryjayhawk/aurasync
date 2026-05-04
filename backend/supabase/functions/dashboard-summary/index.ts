/**
 * Dashboard Summary Edge Function
 *
 * GET /functions/v1/dashboard-summary
 *
 * Calls the `get_dashboard_summary` PostgreSQL RPC function
 * to return combined latest PHQ-9/PMQ-9 + streak + counts.
 * Replaces Express dashboard.routes.ts GET /summary.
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

    // Call the RPC function defined in the migration
    const supabaseAdmin = createClient(
      Deno.env.get('SUPABASE_URL') ?? '',
      Deno.env.get('SUPABASE_SERVICE_ROLE_KEY') ?? '',
    );

    const { data, error } = await supabaseAdmin.rpc('get_dashboard_summary', {
      p_user_id: user.id,
    });

    if (error) {
      console.error('Dashboard summary RPC error:', error);
      return sendError('INTERNAL_ERROR', 'Terjadi kesalahan', 500);
    }

    return sendSuccess(data, 'Dashboard berhasil dimuat');
  } catch (error) {
    console.error('Dashboard summary error:', error);
    return sendError('INTERNAL_ERROR', 'Terjadi kesalahan', 500);
  }
});
