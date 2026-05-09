-- 1. Drop unused tables (will also drop their RLS policies)
DROP TABLE IF EXISTS public.clinician_patients;
DROP TABLE IF EXISTS public.clinician_notes;
DROP TABLE IF EXISTS public.reminders;
DROP TABLE IF EXISTS public.notification_history;
DROP TABLE IF EXISTS public.activity_logs;

-- 2. Drop unused types
DROP TYPE IF EXISTS link_status;
DROP TYPE IF EXISTS reminder_type;
DROP TYPE IF EXISTS notif_type;

-- 3. Rename 'users' to 'profiles' (since the app explicitly targets the "profiles" table)
ALTER TABLE public.users RENAME TO profiles;

-- 4. Update the trigger to insert into 'profiles' instead of 'users'
DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
DROP FUNCTION IF EXISTS public.handle_new_user();

CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS trigger AS $$
BEGIN
  INSERT INTO public.profiles (id, email, full_name, date_of_birth, emergency_contact_name, emergency_contact_phone)
  VALUES (
    new.id,
    new.email,
    new.raw_user_meta_data->>'full_name',
    (new.raw_user_meta_data->>'date_of_birth')::DATE,
    new.raw_user_meta_data->>'emergency_contact_name',
    new.raw_user_meta_data->>'emergency_contact_phone'
  );
  RETURN new;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE PROCEDURE public.handle_new_user();

-- 5. Create 'journals' table (used by SyncWorker)
CREATE TABLE public.journals (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
  content TEXT NOT NULL,
  date TIMESTAMP WITH TIME ZONE NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 6. Create 'sleep_records' table (used by SyncWorker)
CREATE TABLE public.sleep_records (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
  duration_hours REAL NOT NULL,
  quality INT CHECK (quality BETWEEN 1 AND 5),
  note TEXT,
  date TIMESTAMP WITH TIME ZONE NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 7. Enable RLS and add policies for new tables
ALTER TABLE public.journals ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.sleep_records ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view own journals" ON public.journals
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own journals" ON public.journals
  FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own journals" ON public.journals
  FOR UPDATE USING (auth.uid() = user_id);

CREATE POLICY "Users can view own sleep records" ON public.sleep_records
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can insert own sleep records" ON public.sleep_records
  FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update own sleep records" ON public.sleep_records
  FOR UPDATE USING (auth.uid() = user_id);
