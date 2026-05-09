-- Remove is_active from medicines to fully migrate to hard deletes
ALTER TABLE public.medicines DROP COLUMN IF EXISTS is_active;
