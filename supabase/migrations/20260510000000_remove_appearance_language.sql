-- Drop Appearance and Language columns from profiles table
ALTER TABLE public.profiles
DROP COLUMN IF EXISTS preferred_language,
DROP COLUMN IF EXISTS theme_preference,
DROP COLUMN IF EXISTS font_size;
