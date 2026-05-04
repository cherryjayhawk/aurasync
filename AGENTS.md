# AGENTS.md — Bipolar Emotion Monitoring Mobile App

> **Project:** Aplikasi Mobile untuk Pemantauan Emosi Penderita Bipolar menggunakan PHQ-9 dan PMQ-9  
> **Author:** Maylieska Divaliana Setiawan (2100018188)  
> **Institution:** Universitas Ahmad Dahlan — S1 Informatika  
> **Supervisor:** Ir. Dinan Yulianto S.T., M.Eng.  
> **Document Version:** 1.1  
> **Date:** 2025

---

## 1. Project Overview

This is a **final-year thesis (skripsi)** project developing an Android mobile application for **self-monitoring of bipolar disorder emotions** using two standardized psychological instruments:

- **PHQ-9** (Patient Health Questionnaire-9) — screens and measures **depression** severity
- **PMQ-9** (Patient Mania Questionnaire-9) — screens and measures **mania/hypomania** severity

The app enables **real-time, periodic, self-reported mood tracking** with visualization, adaptive reminders, and statistical reporting to support both patients and healthcare providers.

---

## 2. Tech Stack & Architecture

### 2.1 Core Technologies
| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Mobile Frontend** | Kotlin + Android Studio | Native Android app |
| **Backend** | Node.js + TypeScript | REST API server |
| **Database** | PostgreSQL | Relational data storage |
| **IDE / Editor** | Android Studio (frontend), VS Code (backend) | Development |
| **API Testing** | Postman | Manual endpoint verification |
| **Architecture** | MVVM (Model-View-ViewModel) | Frontend pattern |
| **SDLC** | Waterfall | Sequential development model |

### 2.2 MVVM Structure (Frontend)
```
Model          → Data classes, Room/Retrofit data sources, Repository
View           → Activities, Fragments, XML layouts (UI layer)
ViewModel      → Business logic, LiveData/StateFlow holders, UI state management
```

**Rules:**
- View must **never** contain business logic
- ViewModel must be **framework-independent** (testable without Android framework)
- Use **data binding** or **Kotlin Flow** for View ↔ ViewModel communication

### 2.3 Backend Structure
- **Runtime:** Node.js
- **Language:** TypeScript (strict mode preferred)
- **API Style:** RESTful JSON
- **Key Responsibilities:**
  - User authentication & authorization
  - PHQ-9 / PMQ-9 submission handling
  - Score calculation & interpretation
  - Statistics aggregation (trends, history)
  - Push notification scheduling (adaptive reminders)

---

## 3. Feature Definitions

### 3.1 Authentication & Account Management (F-AUTH)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-AUTH-01 | User Registration | New users can create an account with email, password, full name, date of birth, and optional emergency contact. Password must meet security requirements (min 8 chars, uppercase, lowercase, number). | High |
| F-AUTH-02 | User Login | Registered users can log in with email and password. Implement JWT token-based authentication with refresh token mechanism. | High |
| F-AUTH-03 | Password Reset | Users can request a password reset via email. Send a time-limited reset link (valid for 1 hour). | Medium |
| F-AUTH-04 | Profile Management | Users can view and edit their profile information (name, contact, emergency contact). Users cannot change their registered email. | Medium |
| F-AUTH-05 | Account Deactivation | Users can deactivate their account, which soft-deletes all personal data but retains anonymized questionnaire scores for research purposes (with prior consent). | Low |
| F-AUTH-06 | Session Management | Auto-logout after 30 minutes of inactivity. Display last login timestamp on dashboard. | Medium |

**User Roles:**
- **Patient:** Full access to self-monitoring features
- **Healthcare Provider (Clinician):** Read-only access to linked patients' data, can add notes

---

### 3.2 PHQ-9 Questionnaire Module (F-PHQ9)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-PHQ9-01 | Digital PHQ-9 Form | Display all 9 PHQ-9 items with 4-point Likert scale (0=Not at all, 1=Several days, 2=More than half the days, 3=Nearly every day). Each item must show the original clinical wording in Indonesian. | High |
| F-PHQ9-02 | Item 9 Suicide Risk Flag | Item 9 (thoughts of self-harm) triggers an immediate alert if scored > 0. Display crisis resources (hotline numbers, emergency contact) and log the event for clinician notification. | Critical |
| F-PHQ9-03 | Auto Score Calculation | Calculate total score (0–27) immediately upon submission. Display score breakdown per item. | High |
| F-PHQ9-04 | Severity Interpretation | Map total score to severity level: 0–4 (Minimal), 5–9 (Mild), 10–14 (Moderate), 15–19 (Moderately Severe), 20–27 (Severe). Display with color coding and clinical disclaimer. | High |
| F-PHQ9-05 | Submission History | Store all submissions with timestamp. Allow users to view complete history in chronological order. | High |
| F-PHQ9-06 | Draft Save | Auto-save partial questionnaire progress every 30 seconds. Allow resumption within 24 hours. | Medium |
| F-PHQ9-07 | Submission Limit | Allow only 1 submission per day to prevent score manipulation and encourage consistent daily reflection. | Medium |

---

### 3.3 PMQ-9 Questionnaire Module (F-PMQ9)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-PMQ9-01 | Digital PMQ-9 Form | Display all 9 PMQ-9 items with the same 4-point Likert scale as PHQ-9. Items assess manic symptoms (elevated mood, decreased sleep, racing thoughts, increased activity, etc.) in Indonesian. | High |
| F-PMQ9-02 | Auto Score Calculation | Calculate total score (0–27) immediately upon submission. Display score breakdown per item. | High |
| F-PMQ9-03 | Severity Interpretation | Map total score to severity level based on Cerimele et al. (2022) validated thresholds. Display with color coding and clinical disclaimer. | High |
| F-PMQ9-04 | Submission History | Store all submissions with timestamp. Allow users to view complete history in chronological order. | High |
| F-PMQ9-05 | Draft Save | Auto-save partial questionnaire progress every 30 seconds. Allow resumption within 24 hours. | Medium |
| F-PMQ9-06 | Submission Limit | Allow only 1 submission per day to prevent score manipulation. | Medium |
| F-PMQ9-07 | Mania Risk Alert | If PMQ-9 total score exceeds clinically significant threshold (≥ 10), display warning about potential manic episode and advise contacting healthcare provider. | High |

---

### 3.4 Dual Assessment Scheduling (F-SCHED)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-SCHED-01 | Default Schedule | Set default reminder schedule: PHQ-9 every 2 weeks, PMQ-9 every 2 weeks, alternating weeks (e.g., PHQ-9 on Week 1, PMQ-9 on Week 2). | High |
| F-SCHED-02 | Custom Reminder Time | Users can set their preferred reminder time (e.g., 08:00 AM daily check-in, 20:00 PM for questionnaires). | Medium |
| F-SCHED-03 | Adaptive Reminders | If user misses 2 consecutive questionnaires, increase reminder frequency (e.g., from weekly to every 3 days) and send motivational messages. | Medium |
| F-SCHED-04 | Snooze Function | Allow users to snooze reminders for 1 hour, 3 hours, or until next day. | Low |
| F-SCHED-05 | Pre-Reminder Notification | Send a gentle notification 15 minutes before the scheduled questionnaire time. | Low |
| F-SCHED-06 | Completion Streak Tracking | Track consecutive completed questionnaires. Display streak counter on dashboard to encourage adherence. | Medium |
| F-SCHED-07 | Missed Assessment Log | Log all missed assessments with reasons (optional user input: "Forgot", "Too busy", "Felt unwell", "Technical issue"). | Low |

---

### 3.5 Mood Visualization & Analytics (F-VIZ)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-VIZ-01 | Line Chart Trends | Display PHQ-9 and PMQ-9 scores over time on a dual-line chart. X-axis: dates, Y-axis: scores (0–27). Allow zooming (1 week, 1 month, 3 months, 6 months, 1 year). | High |
| F-VIZ-02 | Severity Zone Shading | Overlay severity zones on the chart (Minimal/Mild/Moderate/Severe) as background color bands for instant visual context. | High |
| F-VIZ-03 | Calendar Heatmap | Monthly calendar view where each day is color-coded based on the most recent assessment: green (minimal), yellow (mild), orange (moderate), red (severe). Days without data are gray. | High |
| F-VIZ-04 | Bipolar Spectrum Chart | Special dual-axis chart showing PHQ-9 (depression) and PMQ-9 (mania) scores simultaneously to visualize the bipolar spectrum (both poles at once). | High |
| F-VIZ-05 | Trend Analysis Text | Auto-generate a brief text summary of trends: "Your depression scores have improved by 30% over the last month" or "Mania scores show an upward trend — consider contacting your clinician." | Medium |
| F-VIZ-06 | Comparison Periods | Allow users to compare two time periods side-by-side (e.g., "This month vs. Last month"). | Low |
| F-VIZ-07 | Export Chart as Image | Allow saving any chart as PNG to device gallery for sharing with clinicians. | Medium |

---

### 3.6 Notification & Reminder System (F-NOTIF)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-NOTIF-01 | Local Push Notifications | Schedule and display local push notifications for questionnaire reminders using Android AlarmManager + WorkManager. Must work without internet. | High |
| F-NOTIF-02 | Notification Categories | Separate notification channels: Reminders, Alerts (risk flags), Streak Milestones, System Messages. | Medium |
| F-NOTIF-03 | Risk Alert Notifications | Immediate push notification for Item 9 suicide risk flag or high PMQ-9 scores. Include crisis hotline and emergency contact actions. | Critical |
| F-NOTIF-04 | Motivational Messages | Send periodic motivational messages (e.g., "Great job tracking your mood for 7 days straight!"). Content must be clinically appropriate and non-triggering. | Low |
| F-NOTIF-05 | Quiet Hours | Allow users to set "Do Not Disturb" hours (e.g., 22:00–07:00) during which no notifications are sent except critical risk alerts. | Medium |
| F-NOTIF-06 | Notification History | Store last 30 days of notification history with read/unread status. | Low |

---

### 3.7 Reporting & Data Export (F-REPORT)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-REPORT-01 | Summary Report Generation | Generate a comprehensive PDF report containing: user info, assessment history (last 3 months), trend charts, severity summaries, and clinician notes. | High |
| F-REPORT-02 | Share with Clinician | Allow sending the PDF report via email, WhatsApp, or generating a shareable link (valid for 7 days, password-protected). | High |
| F-REPORT-03 | CSV Data Export | Export raw questionnaire data as CSV for advanced analysis or research participation. | Medium |
| F-REPORT-04 | Report Scheduling | Auto-generate monthly summary reports and notify user when ready. | Low |
| F-REPORT-05 | Clinician Notes | Allow linked clinicians to add notes to a patient's record (visible to patient). | Medium |

---

### 3.8 Clinician Dashboard (F-CLINIC)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-CLINIC-01 | Patient List | Clinicians can view a list of linked patients with last assessment date and current severity status. | High |
| F-CLINIC-02 | Patient Detail View | View individual patient's full assessment history, charts, and trend analysis. | High |
| F-CLINIC-03 | Risk Flag Alerts | Real-time alerts when any linked patient triggers a suicide risk flag or severe mania score. | Critical |
| F-CLINIC-04 | Add Clinical Notes | Add timestamped notes to patient records. | Medium |
| F-CLINIC-05 | Patient Invitation | Send invitation link to patients to establish a monitoring relationship. | Medium |
| F-CLINIC-06 | Bulk Report Export | Export all linked patients' data (anonymized or identified based on consent) for research or clinic records. | Low |

---

### 3.9 Settings & Preferences (F-SETTINGS)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-SETTINGS-01 | Notification Preferences | Toggle each notification type on/off individually. | Medium |
| F-SETTINGS-02 | Theme Selection | Light mode, dark mode, or system default. | Low |
| F-SETTINGS-03 | Font Size Adjustment | Small, medium, large font sizes for accessibility. | Medium |
| F-SETTINGS-04 | Language Toggle | Indonesian (default) and English. All questionnaire items must be professionally translated. | Medium |
| F-SETTINGS-05 | Data Backup | Manual backup to cloud (Google Drive) or local export. Include encryption option with user-defined password. | Low |
| F-SETTINGS-06 | Privacy Settings | View data usage policy, manage consent for anonymized research data sharing, request data deletion. | Medium |
| F-SETTINGS-07 | Emergency Contact | Add/edit emergency contact name and phone number. Displayed during risk alerts. | High |

---

### 3.10 Onboarding & Help (F-ONBOARD)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-ONBOARD-01 | Welcome Tutorial | 3–4 screen onboarding explaining: what bipolar disorder is, how PHQ-9/PMQ-9 work, how to use the app, and privacy assurances. | High |
| F-ONBOARD-02 | Interactive Questionnaire Guide | First-time users see a guided walkthrough of how to answer questionnaire items. | Medium |
| F-ONBOARD-03 | Help Center | In-app FAQ covering: "What is PHQ-9?", "What is PMQ-9?", "How are scores calculated?", "What should I do if my score is high?", "How to share with my doctor?" | Medium |
| F-ONBOARD-04 | Crisis Resources | Permanent, easily accessible page with national crisis hotlines, nearest emergency services, and user's configured emergency contact. | Critical |
| F-ONBOARD-05 | App Tour | Optional re-playable tutorial accessible from settings. | Low |

---

### 3.11 Offline & Sync (F-OFFLINE)

| Feature ID | Feature Name | Description | Priority |
|-----------|-------------|-------------|----------|
| F-OFFLINE-01 | Offline Questionnaire | Allow completing PHQ-9/PMQ-9 without internet. Store locally in Room database. | High |
| F-OFFLINE-02 | Auto-Sync on Connect | Automatically sync pending submissions when internet connection is restored. | High |
| F-OFFLINE-03 | Conflict Resolution | If a submission was made offline and the daily limit was already reached via another device, queue for next available day or notify user. | Medium |
| F-OFFLINE-04 | Offline Chart View | Cache last 30 days of chart data for offline viewing. | Medium |

---

## 4. Database Schema (PostgreSQL)

### Core Tables
```sql
-- Users
users (
  id UUID PRIMARY KEY,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  date_of_birth DATE,
  role ENUM('patient', 'clinician') DEFAULT 'patient',
  emergency_contact_name VARCHAR(100),
  emergency_contact_phone VARCHAR(20),
  preferred_language ENUM('id', 'en') DEFAULT 'id',
  reminder_time TIME DEFAULT '08:00:00',
  do_not_disturb_start TIME DEFAULT '22:00:00',
  do_not_disturb_end TIME DEFAULT '07:00:00',
  theme_preference ENUM('light', 'dark', 'system') DEFAULT 'system',
  font_size ENUM('small', 'medium', 'large') DEFAULT 'medium',
  research_consent BOOLEAN DEFAULT FALSE,
  is_active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

-- Clinician-Patient Relationships
clinician_patients (
  id UUID PRIMARY KEY,
  clinician_id UUID REFERENCES users(id),
  patient_id UUID REFERENCES users(id),
  status ENUM('pending', 'active', 'removed') DEFAULT 'pending',
  linked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(clinician_id, patient_id)
)

-- PHQ-9 Submissions
phq9_submissions (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id),
  submitted_at TIMESTAMP NOT NULL,
  q1_score INT CHECK (q1_score BETWEEN 0 AND 3),
  q2_score INT CHECK (q2_score BETWEEN 0 AND 3),
  q3_score INT CHECK (q3_score BETWEEN 0 AND 3),
  q4_score INT CHECK (q4_score BETWEEN 0 AND 3),
  q5_score INT CHECK (q5_score BETWEEN 0 AND 3),
  q6_score INT CHECK (q6_score BETWEEN 0 AND 3),
  q7_score INT CHECK (q7_score BETWEEN 0 AND 3),
  q8_score INT CHECK (q8_score BETWEEN 0 AND 3),
  q9_score INT CHECK (q9_score BETWEEN 0 AND 3),
  total_score INT GENERATED ALWAYS AS (
    q1_score + q2_score + q3_score + q4_score + q5_score + 
    q6_score + q7_score + q8_score + q9_score
  ) STORED,
  severity_level ENUM('minimal', 'mild', 'moderate', 'moderately_severe', 'severe'),
  is_synced BOOLEAN DEFAULT TRUE,
  device_timestamp TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

-- PMQ-9 Submissions
pmq9_submissions (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id),
  submitted_at TIMESTAMP NOT NULL,
  q1_score INT CHECK (q1_score BETWEEN 0 AND 3),
  q2_score INT CHECK (q2_score BETWEEN 0 AND 3),
  q3_score INT CHECK (q3_score BETWEEN 0 AND 3),
  q4_score INT CHECK (q4_score BETWEEN 0 AND 3),
  q5_score INT CHECK (q5_score BETWEEN 0 AND 3),
  q6_score INT CHECK (q6_score BETWEEN 0 AND 3),
  q7_score INT CHECK (q7_score BETWEEN 0 AND 3),
  q8_score INT CHECK (q8_score BETWEEN 0 AND 3),
  q9_score INT CHECK (q9_score BETWEEN 0 AND 3),
  total_score INT GENERATED ALWAYS AS (
    q1_score + q2_score + q3_score + q4_score + q5_score + 
    q6_score + q7_score + q8_score + q9_score
  ) STORED,
  severity_level ENUM('minimal', 'mild', 'moderate', 'moderately_severe', 'severe'),
  is_synced BOOLEAN DEFAULT TRUE,
  device_timestamp TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

-- Reminders / Notifications
reminders (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id),
  reminder_type ENUM('phq9', 'pmq9', 'daily_checkin', 'motivational') NOT NULL,
  scheduled_at TIMESTAMP NOT NULL,
  is_completed BOOLEAN DEFAULT FALSE,
  is_snoozed BOOLEAN DEFAULT FALSE,
  snooze_until TIMESTAMP,
  missed_reason VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

-- Clinician Notes
clinician_notes (
  id UUID PRIMARY KEY,
  clinician_id UUID REFERENCES users(id),
  patient_id UUID REFERENCES users(id),
  note_text TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

-- Notification History
notification_history (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id),
  notification_type ENUM('reminder', 'risk_alert', 'streak', 'system') NOT NULL,
  title VARCHAR(255),
  body TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

-- Activity Logs (Audit)
activity_logs (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id),
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(50),
  entity_id UUID,
  metadata JSONB,
  ip_address INET,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)
```

**Constraints:**
- All scores are integers (0–3 per item)
- `severity_level` is computed server-side and stored as ENUM
- Soft deletes via `is_active` flag on users table
- All timestamp fields use UTC, converted to local time in the app

---

## 5. API Design

### 5.1 Authentication Endpoints
```
POST   /api/v1/auth/register           → Create new account
POST   /api/v1/auth/login              → Authenticate, return JWT + refresh token
POST   /api/v1/auth/refresh            → Refresh access token
POST   /api/v1/auth/logout             → Invalidate tokens
POST   /api/v1/auth/forgot-password    → Send reset email
POST   /api/v1/auth/reset-password     → Reset with token
GET    /api/v1/auth/me                 → Get current user profile
PUT    /api/v1/auth/me                 → Update profile
DELETE /api/v1/auth/me                 → Deactivate account
```

### 5.2 PHQ-9 Endpoints
```
POST   /api/v1/phq9                    → Submit new PHQ-9 assessment
GET    /api/v1/phq9                    → List user's PHQ-9 history (paginated)
GET    /api/v1/phq9/:id                → Get single submission detail
GET    /api/v1/phq9/statistics         → Get trend statistics (avg, min, max, count)
GET    /api/v1/phq9/latest             → Get most recent submission
```

### 5.3 PMQ-9 Endpoints
```
POST   /api/v1/pmq9                    → Submit new PMQ-9 assessment
GET    /api/v1/pmq9                    → List user's PMQ-9 history (paginated)
GET    /api/v1/pmq9/:id                → Get single submission detail
GET    /api/v1/pmq9/statistics         → Get trend statistics
GET    /api/v1/pmq9/latest             → Get most recent submission
```

### 5.4 Dashboard Endpoints
```
GET    /api/v1/dashboard/summary       → Combined latest PHQ-9 + PMQ-9 + streak info
GET    /api/v1/dashboard/trends        → Chart data points for visualization
GET    /api/v1/dashboard/calendar      → Calendar heatmap data for date range
```

### 5.5 Reminder Endpoints
```
GET    /api/v1/reminders               → List upcoming reminders
POST   /api/v1/reminders               → Create custom reminder
PUT    /api/v1/reminders/:id           → Update reminder (time, snooze)
DELETE /api/v1/reminders/:id           → Cancel reminder
POST   /api/v1/reminders/:id/complete  → Mark reminder as completed
```

### 5.6 Report Endpoints
```
POST   /api/v1/reports/generate        → Generate PDF report (async, return job ID)
GET    /api/v1/reports/:id             → Download generated report
GET    /api/v1/reports                 → List generated reports
POST   /api/v1/reports/share           → Generate shareable link
```

### 5.7 Clinician Endpoints
```
GET    /api/v1/clinician/patients      → List linked patients
GET    /api/v1/clinician/patients/:id  → View patient detail
POST   /api/v1/clinician/patients/:id/notes  → Add clinical note
GET    /api/v1/clinician/alerts        → Get active risk alerts
POST   /api/v1/clinician/invite        → Send patient invitation
```

### 5.8 Response Format
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "meta": {
    "page": 1,
    "limit": 20,
    "total": 150,
    "total_pages": 8
  },
  "timestamp": "2025-07-23T10:00:00Z"
}
```

### 5.9 Error Format
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input data",
    "details": [
      { "field": "q1_score", "message": "Must be between 0 and 3" }
    ]
  },
  "timestamp": "2025-07-23T10:00:00Z"
}
```

---

## 6. UI/UX Principles

1. **Simplicity First:** Target users include individuals experiencing cognitive fluctuations. Keep navigation minimal (3–4 main tabs max).
2. **Accessibility:**
   - Large touch targets (min 48dp)
   - High contrast colors (WCAG AA compliance)
   - Clear, non-clinical language
   - Support for screen readers (TalkBack)
   - Dynamic font size support
3. **Calming Design:** Avoid aggressive reds or alarming colors. Use neutral, soothing palettes (blues, soft greens, warm grays).
4. **Progress Indication:** Show clear progress during questionnaire completion (e.g., "Question 3 of 9 — 33% complete").
5. **Privacy Indicators:** Visible reminders that data is private and secure on every data entry screen.
6. **Error Recovery:** Gentle error messages without blame (e.g., "Something went wrong. Please try again." instead of "Error!")
7. **Loading States:** Skeleton screens instead of spinners where possible to reduce anxiety.

---

## 7. Testing Strategy

### 7.1 Black-Box Testing (Primary)
Focus on **functional validation** from the user perspective without examining internal code.

**Techniques to apply:**
- **Equivalence Partitioning:** Group inputs into valid/invalid classes
  - Valid: scores 0, 1, 2, 3
  - Invalid: -1, 4, null, empty, non-integer
- **Boundary Value Analysis:** Test edges
  - Score boundaries: 0, 3 (per item); 0, 27 (total)
  - Severity boundaries: 4→5, 9→10, 14→15, 19→20

### 7.2 Test Scenarios Matrix
| Feature | Test Case | Expected Result |
|---------|-----------|-----------------|
| F-PHQ9-01 | Submit all 0s | Total = 0, Severity = "Minimal" |
| F-PHQ9-01 | Submit all 3s | Total = 27, Severity = "Severe" |
| F-PHQ9-02 | Item 9 score = 1 | Display crisis resources, notify clinician |
| F-PHQ9-04 | Total score = 10 | Severity = "Moderate" (boundary test) |
| F-PHQ9-07 | Submit 2nd PHQ-9 same day | Error: "Daily limit reached" |
| F-AUTH-01 | Password = "123" | Validation error: min 8 chars required |
| F-AUTH-02 | Wrong password | Error: "Invalid credentials" (no user enumeration) |
| F-OFFLINE-01 | Submit without internet | Store locally, show "Will sync when online" |
| F-OFFLINE-02 | Restore connection | Auto-sync pending submissions |
| F-NOTIF-01 | Schedule reminder for 08:00 | Notification fires at 08:00 local time |
| F-NOTIF-03 | Item 9 > 0 at 23:00 | Notification fires immediately despite quiet hours |
| F-VIZ-01 | View 3-month chart | Correct data points displayed, zoomable |
| F-REPORT-01 | Generate report | PDF contains last 3 months of data |

### 7.3 Integration Testing
- Verify frontend ↔ backend API contracts using Postman collections
- Verify database persistence after submission
- Verify notification scheduling accuracy across device reboots
- Verify offline → online sync consistency

### 7.4 Usability Testing
- Pilot study with 5–10 bipolar patients
- System Usability Scale (SUS) questionnaire
- Task completion rate: registration, PHQ-9 submission, view chart, export report

---

## 8. Constraints & Non-Functional Requirements

1. **No Medical Diagnosis:** The app is a **screening and monitoring tool only**. All interpretations must include disclaimers: "This app does not diagnose medical conditions. Consult a healthcare professional."
2. **Data Privacy (Critical):** Mental health data is highly sensitive.
   - Encrypted data at rest (PostgreSQL TDE or application-level encryption)
   - HTTPS/TLS 1.3 for all API communications
   - No third-party analytics without explicit informed consent
   - GDPR/PDP Law Indonesia compliance-ready
3. **Offline Capability:** Core functionality (questionnaires, chart viewing) must work without internet.
4. **Performance:**
   - App cold start < 2 seconds on mid-range device
   - Questionnaire submission < 1 second (local) / < 3 seconds (with sync)
   - Chart rendering < 2 seconds for 6 months of data
5. **Compatibility:** Android API 26+ (Android 8.0 Oreo) minimum; target API 34+
6. **Language:** Indonesian (primary), English (secondary). All clinical content must be professionally translated and back-translated.
7. **Battery Efficiency:** Background sync and reminders must use WorkManager with battery-aware constraints.
8. **Storage:** App size < 50MB; cache auto-cleanup for data older than 1 year.

---

## 9. Development Workflow (Waterfall)

This project follows a **strict Waterfall model**. Do **not** iterate backward without explicit supervisor approval:

| Phase | Deliverables | Duration |
|-------|-------------|----------|
| 1. Requirements Analysis | Locked feature list, questionnaire specs, user stories, acceptance criteria | 2 weeks |
| 2. System Design | DB schema, API contracts (OpenAPI/Swagger), UI mockups (Figma), architecture diagrams | 3 weeks |
| 3. Implementation | Frontend (Android), Backend (Node.js), Database setup, Integration | 8 weeks |
| 4. Testing | Unit tests, black-box tests, integration tests, bug fixes | 3 weeks |
| 5. Evaluation | Pilot study with target users, data collection, analysis | 2 weeks |
| 6. Reporting | Thesis documentation, final presentation, source code archive | 2 weeks |

**Change Control:** Any requirement changes after Phase 2 must be documented in a Change Request Form approved by the supervisor.

---

## 10. Reference Materials

Key citations from the proposal:
- **PHQ-9:** Kroenke et al. — validity 88% sensitivity/specificity at cutoff ≥10
- **PMQ-9:** Cerimele et al. (2022) — Cronbach's α = 0.88, test-retest = 0.85
- **Bipolar Criteria:** DSM-5 (via APA / NAMI references)
- **mHealth Framework:** JMIR, PLOS ONE validation studies

---

## 11. Agent Instructions

When working on this codebase:

1. **Respect the thesis context:** This is academic work. Code must be clean, well-commented, and justifiable in a thesis defense.
2. **Maintain separation of concerns:** Strict MVVM on Android; clear service/repository layers in Node.js.
3. **Document API changes:** Update Postman collections and this AGENTS.md if endpoints change.
4. **Validate scoring logic:** Any changes to PHQ-9/PMQ-9 calculation must be backed by clinical literature.
5. **Prioritize stability over features:** Waterfall methodology means requirements are fixed; avoid scope creep.
6. **Use Indonesian for user-facing strings** unless explicitly specified otherwise.
7. **Test black-box scenarios:** Before marking any feature complete, verify with equivalence partitioning and boundary values.
8. **Never hardcode credentials:** Use environment variables for all secrets, API keys, and database URLs.
9. **Commit message convention:** Use conventional commits (`feat:`, `fix:`, `docs:`, `test:`, `refactor:`) with Indonesian or English descriptions.
10. **Risk alerts are sacred:** The suicide risk flag (F-PHQ9-02) and mania alert (F-PMQ9-07) must never fail silently. Implement fallback mechanisms.

---

*End of AGENTS.md v1.1*
