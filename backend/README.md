# AuraSync Backend — Supabase

Serverless backend for the AuraSync bipolar emotion monitoring app.  
Powered by **Supabase** (Auth + PostgreSQL + Edge Functions + RLS).

## Architecture

```
┌──────────────────────────────────────────────────────────┐
│  Android App (Kotlin)                                    │
│  └─ @supabase/supabase-kt client                        │
├──────────────────────────────────────────────────────────┤
│  Supabase                                                │
│  ├─ Auth          → Register, Login, Logout, Reset       │
│  ├─ PostgREST     → CRUD reads (PHQ-9/PMQ-9 history,     │
│  │                   reminders, notifications, profiles)  │
│  ├─ Edge Functions → Business logic                      │
│  │   ├─ phq9-submit      → Score calc + risk alerts      │
│  │   ├─ pmq9-submit      → Score calc + risk alerts      │
│  │   ├─ dashboard-summary → Aggregated dashboard         │
│  │   ├─ dashboard-trends  → Chart data                   │
│  │   └─ dashboard-calendar → Heatmap data                │
│  └─ RLS Policies  → Row-level security on all tables     │
├──────────────────────────────────────────────────────────┤
│  PostgreSQL                                              │
│  ├─ profiles, phq9_submissions, pmq9_submissions         │
│  ├─ reminders, clinician_notes, notification_history     │
│  ├─ clinician_patients, activity_logs                    │
│  └─ RPC functions (dashboard aggregations)               │
└──────────────────────────────────────────────────────────┘
```

## What Supabase Replaces

| Before                   | After                          |
|--------------------------|--------------------------------|
| Express server           | PostgREST + Edge Functions     |
| `pg` connection pool     | Supabase client SDK            |
| bcrypt + JWT auth        | Supabase Auth                  |
| helmet, cors, morgan     | Supabase infrastructure        |
| Custom auth middleware   | RLS policies                   |
| Raw SQL migrations       | Supabase migrations            |

## Quick Start

### 1. Create a Supabase Project

Go to [supabase.com/dashboard](https://supabase.com/dashboard) and create a new project.

### 2. Configure Environment

```bash
cp .env.example .env
# Fill in your Supabase URL, anon key, and service role key
```

### 3. Install Dependencies

```bash
npm install
```

### 4. Run Migrations

Apply the database schema to your Supabase project:

```bash
npx supabase link --project-ref YOUR_PROJECT_REF
npx supabase db push
```

### 5. Deploy Edge Functions

```bash
npx supabase functions deploy phq9-submit
npx supabase functions deploy pmq9-submit
npx supabase functions deploy dashboard-summary
npx supabase functions deploy dashboard-trends
npx supabase functions deploy dashboard-calendar
```

### 6. Set Edge Function Secrets

```bash
npx supabase secrets set SUPABASE_URL=https://xxx.supabase.co
npx supabase secrets set SUPABASE_ANON_KEY=xxx
npx supabase secrets set SUPABASE_SERVICE_ROLE_KEY=xxx
```

## API Reference

### Auth (Supabase Auth — no custom endpoints needed)

The Android app uses `supabase-kt` SDK directly:

```kotlin
// Register
supabase.auth.signUpWith(Email) {
    email = "user@example.com"
    password = "Password123"
    data = buildJsonObject {
        put("full_name", "Budi Santoso")
        put("role", "patient")
    }
}

// Login
supabase.auth.signInWith(Email) {
    email = "user@example.com"
    password = "Password123"
}

// Logout
supabase.auth.signOut()
```

### PHQ-9 / PMQ-9 Submissions (Edge Functions)

```
POST /functions/v1/phq9-submit   → Submit PHQ-9 (score calc + risk alerts)
POST /functions/v1/pmq9-submit   → Submit PMQ-9 (score calc + risk alerts)
```

### CRUD Reads (PostgREST — direct Supabase queries)

```kotlin
// PHQ-9 history
supabase.from("phq9_submissions")
    .select()
    .eq("user_id", userId)
    .order("submitted_at", Order.DESCENDING)

// PMQ-9 latest
supabase.from("pmq9_submissions")
    .select()
    .eq("user_id", userId)
    .order("submitted_at", Order.DESCENDING)
    .limit(1)
    .single()

// Reminders
supabase.from("reminders")
    .select()
    .eq("user_id", userId)
    .order("scheduled_at")

// Profile
supabase.from("profiles")
    .select()
    .eq("id", userId)
    .single()
```

### Dashboard (Edge Functions)

```
GET /functions/v1/dashboard-summary
GET /functions/v1/dashboard-trends?period=3months
GET /functions/v1/dashboard-calendar?month=5&year=2026
```

## File Structure

```
backend/
├── supabase/
│   ├── config.toml                    # Local dev config
│   ├── migrations/
│   │   └── 00001_initial_schema.sql   # Tables + RLS + functions
│   └── functions/
│       ├── _shared/
│       │   ├── cors.ts                # CORS headers
│       │   ├── helpers.ts             # Response format + severity calc
│       │   └── validators.ts          # Zod schemas
│       ├── phq9-submit/index.ts
│       ├── pmq9-submit/index.ts
│       ├── dashboard-summary/index.ts
│       ├── dashboard-trends/index.ts
│       └── dashboard-calendar/index.ts
├── .env                               # Supabase credentials
├── .env.example
├── .gitignore
├── package.json
└── README.md
```

## Security

- **RLS (Row Level Security)**: Every table has RLS policies ensuring users can only access their own data
- **Supabase Auth**: Handles password hashing, JWT tokens, refresh tokens, and session management
- **Service Role**: Edge Functions use the service role key for privileged operations (multi-table writes) while still verifying user identity via their JWT
- **Auto-profile creation**: A database trigger creates a profile row when a user signs up via Supabase Auth
