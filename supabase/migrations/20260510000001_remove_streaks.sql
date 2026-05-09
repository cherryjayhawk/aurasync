-- Drop Streaks Feature
DROP TABLE IF EXISTS public.streaks;
ALTER TABLE public.profiles DROP COLUMN IF EXISTS streak_notification_enabled;
