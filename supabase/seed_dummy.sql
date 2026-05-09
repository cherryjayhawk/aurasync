-- Assuming auth.users already has '9849a741-9731-4d1a-afda-48453ce157ea'
DO $$ 
DECLARE
    uid UUID := '9849a741-9731-4d1a-afda-48453ce157ea';
BEGIN

    -- Update profile (if needed, though it might be populated)
    UPDATE public.profiles
    SET full_name = COALESCE(full_name, 'Budi Dummy'),
        date_of_birth = COALESCE(date_of_birth, '1995-05-15'),
        theme_preference = 'system',
        font_size = 'medium'
    WHERE id = uid;

    -- Insert PHQ-9 Submissions (Depression)
    INSERT INTO public.phq9_submissions (id, user_id, submitted_at, q1_score, q2_score, q3_score, q4_score, q5_score, q6_score, q7_score, q8_score, q9_score, severity_level, created_at)
    VALUES 
    (gen_random_uuid(), uid, NOW() - INTERVAL '14 days', 1, 2, 1, 1, 0, 1, 1, 0, 0, 'mild', NOW() - INTERVAL '14 days'),
    (gen_random_uuid(), uid, NOW() - INTERVAL '7 days', 2, 2, 3, 1, 1, 2, 1, 0, 0, 'moderate', NOW() - INTERVAL '7 days'),
    (gen_random_uuid(), uid, NOW() - INTERVAL '1 day', 1, 1, 1, 0, 0, 1, 0, 0, 0, 'minimal', NOW() - INTERVAL '1 day');

    -- Insert PMQ-9 Submissions (Mania)
    INSERT INTO public.pmq9_submissions (id, user_id, submitted_at, q1_score, q2_score, q3_score, q4_score, q5_score, q6_score, q7_score, q8_score, q9_score, severity_level, created_at)
    VALUES 
    (gen_random_uuid(), uid, NOW() - INTERVAL '13 days', 0, 1, 0, 1, 0, 0, 0, 0, 0, 'minimal', NOW() - INTERVAL '13 days'),
    (gen_random_uuid(), uid, NOW() - INTERVAL '6 days', 1, 2, 2, 2, 1, 1, 1, 0, 0, 'mild', NOW() - INTERVAL '6 days'),
    (gen_random_uuid(), uid, NOW(), 2, 3, 3, 2, 2, 2, 1, 1, 0, 'moderate', NOW());

    -- Insert Journals
    INSERT INTO public.journals (id, user_id, content, date, created_at)
    VALUES
    (gen_random_uuid(), uid, 'Hari ini merasa lebih baik, cuaca cerah membuat mood saya naik.', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
    (gen_random_uuid(), uid, 'Pekerjaan agak menumpuk, mulai merasa sedikit tertekan tapi masih bisa di-handle.', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days'),
    (gen_random_uuid(), uid, 'Sangat bersemangat hari ini! Banyak ide-ide baru yang ingin segera dieksekusi.', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days');

    -- Insert Sleep Records
    INSERT INTO public.sleep_records (id, user_id, duration_hours, quality, note, date, created_at)
    VALUES
    (gen_random_uuid(), uid, 7.5, 4, 'Tidur nyenyak', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),
    (gen_random_uuid(), uid, 5.0, 2, 'Sering terbangun di tengah malam', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
    (gen_random_uuid(), uid, 8.0, 5, 'Sangat segar saat bangun', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days');

END $$;
