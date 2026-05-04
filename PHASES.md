# PHASES.md — Bipolar Emotion Monitoring Mobile App

> **Project:** Aplikasi Mobile untuk Pemantauan Emosi Penderita Bipolar menggunakan PHQ-9 dan PMQ-9  
> **Model:** Waterfall SDLC  
> **Document Version:** 1.0  
> **Date:** 2025

---

## Overview

This document breaks the thesis project into **6 sequential Waterfall phases**. Each phase contains:
- **Tasks:** Actionable work items
- **Agent Prompts:** Instructions for AI agents working within that phase
- **Deliverables:** Tangible outputs required to exit the phase
- **Entry/Exit Criteria:** Preconditions and completion gates

> **Waterfall Rule:** No phase may begin until the previous phase's exit criteria are met and signed off by the supervisor. Changes after sign-off require a formal Change Request.

---

## Phase 1: Requirements Analysis
**Duration:** 2 weeks  
**Goal:** Lock all functional and non-functional requirements before any design or code is written.

### 1.1 Tasks

| # | Task | Owner | Deliverable |
|---|------|-------|-------------|
| 1.1.1 | Finalize literature review on PHQ-9, PMQ-9, mHealth, and bipolar disorder | Researcher | Annotated bibliography (min 20 sources) |
| 1.1.2 | Validate PHQ-9 Indonesian translation against clinical standards | Researcher | Translation validation memo |
| 1.1.3 | Validate PMQ-9 Indonesian translation against Cerimele et al. (2022) | Researcher | Translation validation memo |
| 1.1.4 | Define complete feature set with Feature IDs (see AGENTS.md §3) | Analyst | Feature specification table |
| 1.1.5 | Write user stories for every feature in Indonesian | Analyst | User story document |
| 1.1.6 | Define acceptance criteria for each feature (Given-When-Then format) | Analyst | Acceptance criteria sheet |
| 1.1.7 | Define non-functional requirements (performance, security, accessibility) | Analyst | NFR specification |
| 1.1.8 | Identify target user personas (Patient, Clinician) | Analyst | Persona cards |
| 1.1.9 | Define questionnaire scoring rules and severity thresholds | Domain Expert | Scoring algorithm spec |
| 1.1.10 | Define crisis protocol for Item 9 suicide risk flag | Domain Expert | Crisis response protocol |
| 1.1.11 | Create glossary of clinical and technical terms | Researcher | Glossary document |
| 1.1.12 | Requirements review meeting with supervisor | All | Signed approval memo |

### 1.2 Agent Prompts

```
ROLE: Requirements Analyst
CONTEXT: You are analyzing requirements for a bipolar mood monitoring Android 
thesis app using PHQ-9 and PMQ-9.

TASK: Generate the following deliverables:
1. User stories for feature F-PHQ9-01 through F-PHQ9-07 in Indonesian, using 
   the format: "Sebagai [peran], saya ingin [tujuan] sehingga [manfaat]."
2. Acceptance criteria for F-PHQ9-02 (Suicide Risk Flag) in Given-When-Then 
   format covering: score input, threshold detection, alert display, 
   notification trigger, and logging.
3. A comparison table showing how this app's feature set differs from 
   eMoods, PolarUs, and MoodTools (referencing the thesis proposal §2.2).

CONSTRAINTS:
- All clinical content must reference DSM-5 or validated instruments only.
- Do NOT invent scoring thresholds; use only validated literature values.
- Output in Indonesian with English technical terms in parentheses.
```

```
ROLE: Clinical Content Validator
CONTEXT: You are validating mental health screening content for an academic 
thesis app.

TASK: Review the PHQ-9 and PMQ-9 item translations and verify:
1. All 9 PHQ-9 items match the validated Indonesian version.
2. All 9 PMQ-9 items are accurately translated from Cerimele et al. (2022).
3. The 4-point Likert scale wording is consistent across both instruments.
4. The suicide risk protocol (Item 9) complies with ethical guidelines 
   for mental health apps.

OUTPUT: A validation report with pass/fail per item and recommended fixes.
```

### 1.3 Exit Criteria
- [ ] All features in AGENTS.md §3 have user stories and acceptance criteria
- [ ] Supervisor has signed the Requirements Specification Document
- [ ] PHQ-9 and PMQ-9 translations are validated
- [ ] Crisis protocol is documented and approved
- [ ] No open questions remain about scope or functionality

---

## Phase 2: System Design
**Duration:** 3 weeks  
**Goal:** Produce complete technical specifications that a developer can implement without further clarification.

### 2.1 Tasks

| # | Task | Owner | Deliverable |
|---|------|-------|-------------|
| 2.1.1 | Design PostgreSQL database schema (tables, constraints, indexes, relationships) | DBA | ERD diagram + DDL scripts |
| 2.1.2 | Design REST API specification using OpenAPI 3.0 | Backend Architect | `openapi.yaml` |
| 2.1.3 | Design MVVM component diagram for Android frontend | Mobile Architect | Component diagram |
| 2.1.4 | Create low-fidelity wireframes for all screens (pen & paper / Excalidraw) | UX Designer | Wireframe set |
| 2.1.5 | Create high-fidelity UI mockups in Figma for all screens | UI Designer | Figma prototype |
| 2.1.6 | Design use case diagram covering all actors and features | System Analyst | Use case diagram |
| 2.1.7 | Design activity diagram for critical flows (submit PHQ-9, risk alert, sync) | System Analyst | Activity diagrams |
| 2.1.8 | Design sequence diagram for frontend-backend interactions | System Analyst | Sequence diagrams |
| 2.1.9 | Define color palette, typography, and component library | UI Designer | Design system doc |
| 2.1.10 | Design offline sync strategy (Room schema, sync queue, conflict resolution) | Mobile Architect | Sync architecture doc |
| 2.1.11 | Design notification architecture (local push, WorkManager, AlarmManager) | Mobile Architect | Notification design doc |
| 2.1.12 | Design security model (JWT flow, encryption at rest, HTTPS) | Security Lead | Security architecture doc |
| 2.1.13 | Design black-box test cases (equivalence classes, boundary values) | QA Engineer | Test design document |
| 2.1.14 | Design review meeting with supervisor | All | Signed approval memo |

### 2.2 Agent Prompts

```
ROLE: Database Architect
CONTEXT: You are designing the PostgreSQL schema for a bipolar monitoring app.
The schema must support PHQ-9/PMQ-9 submissions, user management, clinician 
relationships, reminders, and audit logs.

TASK: Generate:
1. A complete Entity-Relationship Diagram (ERD) in text/ASCII or Mermaid format 
   showing all entities, cardinalities, and foreign keys.
2. DDL SQL scripts (PostgreSQL) for all tables with:
   - Proper data types (UUID primary keys, TIMESTAMP WITH TIME ZONE)
   - CHECK constraints (scores 0-3)
   - Generated columns for total_score
   - Indexes on frequently queried columns (user_id, submitted_at)
   - Foreign key constraints with ON DELETE behavior
3. A data dictionary table explaining each column's purpose.

REFERENCES: Use the schema defined in AGENTS.md §4 as the baseline, but 
normalize where needed and justify every design decision.
```

```
ROLE: API Designer
CONTEXT: You are designing a REST API for a Node.js/TypeScript backend serving 
an Android mood monitoring app.

TASK: Generate an OpenAPI 3.0 specification (`openapi.yaml`) covering:
1. All endpoints listed in AGENTS.md §5
2. Request/response schemas with examples for:
   - PHQ-9 submission (all 9 items)
   - PMQ-9 submission (all 9 items)
   - Dashboard summary response
   - Error response format
3. Security scheme (Bearer JWT)
4. Pagination parameters (page, limit) for list endpoints
5. Rate limiting headers (X-RateLimit-Remaining)

CONSTRAINTS:
- All score fields must be documented as integer 0-3.
- All timestamps must be ISO 8601 UTC.
- Include 400, 401, 403, 404, 409, 422, and 500 response examples.
```

```
ROLE: Android MVVM Architect
CONTEXT: You are designing the Android frontend architecture for a Kotlin app 
using MVVM, Room, Retrofit, and Jetpack components.

TASK: Generate:
1. A package structure diagram:
   ```
   com.ahmad_dahlan.bipolarmonitor
   ├── data
   │   ├── local (Room entities, DAOs, Database)
   │   ├── remote (Retrofit API interfaces, DTOs)
   │   └── repository
   ├── domain
   │   ├── model (data classes)
   │   └── usecase
   ├── presentation
   │   ├── auth
   │   ├── phq9
   │   ├── pmq9
   │   ├── dashboard
   │   ├── report
   │   └── settings
   └── utils
   ```
2. For the PHQ-9 feature module, define:
   - Entity classes (Room)
   - DTO classes (Retrofit)
   - Repository interface + implementation
   - ViewModel with StateFlow/ LiveData
   - UI State sealed class (Loading, Success, Error)
3. A dependency injection module outline using Hilt.

RULES:
- ViewModel must not reference Android View classes.
- Repository pattern must abstract data sources.
- Use Kotlin coroutines + Flow for async operations.
```

```
ROLE: UI/UX Designer
CONTEXT: You are designing screens for a mental health monitoring app targeting 
bipolar patients in Indonesia. The app must be calming, accessible, and simple.

TASK: Generate a detailed screen inventory with specifications for:
1. Login Screen
2. Registration Screen
3. Dashboard/Home Screen (with mood summary, streak, quick actions)
4. PHQ-9 Questionnaire Screen (one question per view with progress indicator)
5. PMQ-9 Questionnaire Screen (same layout as PHQ-9)
6. Results Screen (score + severity + disclaimer + next steps)
7. History Screen (list of past submissions)
8. Chart/Visualization Screen (line chart + calendar)
9. Settings Screen
10. Crisis Resources Screen

For EACH screen, specify:
- Purpose and user goal
- Layout structure (ConstraintLayout guidelines)
- Color usage (referencing design system)
- Accessibility considerations ( TalkBack labels, touch targets)
- Navigation flow (where it leads to/from)

CONSTRAINTS:
- Primary language: Indonesian
- Touch targets minimum 48dp
- Use calming colors (soft blue #E3F2FD, soft green #E8F5E9, neutral gray #F5F5F5)
- Avoid red for non-critical elements; use amber for warnings, red only for crisis alerts.
```

```
ROLE: Test Designer
CONTEXT: You are designing black-box test cases for a bipolar monitoring app.

TASK: Generate a comprehensive test design document with:
1. Equivalence Partitioning tables for:
   - PHQ-9 item scores (valid: 0-3, invalid: <0, >3, null, non-integer)
   - Total score severity boundaries (0, 4, 5, 9, 10, 14, 15, 19, 20, 27)
   - Password validation (valid/invalid partitions)
2. Boundary Value Analysis tables for all score inputs.
3. Decision tables for:
   - Risk alert triggering (Item 9 > 0 AND/OR total score thresholds)
   - Offline sync behavior (pending count, connection status, daily limit)
4. Test case templates (ID, Description, Precondition, Steps, Expected Result, Priority)

OUTPUT: A markdown table with at least 50 test cases covering all F-IDs from 
AGENTS.md §3.
```

### 2.3 Exit Criteria
- [ ] ERD and DDL scripts are complete and reviewed
- [ ] OpenAPI spec is complete and can generate client stubs
- [ ] Figma prototype covers all screens in the screen inventory
- [ ] All UML diagrams (use case, activity, sequence) are drawn
- [ ] Test design document has ≥50 test cases
- [ ] Supervisor has signed the System Design Document

---

## Phase 3: Implementation
**Duration:** 8 weeks  
**Goal:** Build the complete working application according to the signed design documents.

### 3.1 Sprint Breakdown

#### Week 1–2: Foundation & Auth
| # | Task | Feature IDs | Deliverable |
|---|------|-------------|-------------|
| 3.1.1 | Initialize Android project (Kotlin, minSdk 26, targetSdk 34) | — | Project scaffold |
| 3.1.2 | Initialize Node.js backend (TypeScript, Express, tsconfig strict) | — | Server scaffold |
| 3.1.3 | Set up PostgreSQL database and run DDL scripts | — | Working database |
| 3.1.4 | Configure Hilt dependency injection (Android) | — | DI module structure |
| 3.1.5 | Configure Retrofit + OkHttp with JWT interceptor | — | Network layer |
| 3.1.6 | Configure Room database with entities and DAOs | — | Local persistence |
| 3.1.7 | Implement user registration API + screen | F-AUTH-01 | Working feature |
| 3.1.8 | Implement login API + screen | F-AUTH-02 | Working feature |
| 3.1.9 | Implement JWT token refresh mechanism | F-AUTH-02 | Working feature |
| 3.1.10 | Implement profile management API + screen | F-AUTH-04 | Working feature |
| 3.1.11 | Implement password reset flow | F-AUTH-03 | Working feature |

#### Week 3–4: Core Questionnaires
| # | Task | Feature IDs | Deliverable |
|---|------|-------------|-------------|
| 3.2.1 | Implement PHQ-9 questionnaire UI (single question per screen, progress bar) | F-PHQ9-01 | UI complete |
| 3.2.2 | Implement PHQ-9 submission API with server-side scoring | F-PHQ9-03 | API complete |
| 3.2.3 | Implement PHQ-9 Item 9 suicide risk detection and alert | F-PHQ9-02 | Critical feature |
| 3.2.4 | Implement PHQ-9 severity interpretation display | F-PHQ9-04 | UI complete |
| 3.2.5 | Implement PHQ-9 submission history list | F-PHQ9-05 | UI + API |
| 3.2.6 | Implement PHQ-9 draft auto-save (Room) | F-PHQ9-06 | Local feature |
| 3.2.7 | Implement daily submission limit enforcement | F-PHQ9-07 | Validation |
| 3.2.8 | Implement PMQ-9 questionnaire UI | F-PMQ9-01 | UI complete |
| 3.2.9 | Implement PMQ-9 submission API with server-side scoring | F-PMQ9-02 | API complete |
| 3.2.10 | Implement PMQ-9 severity interpretation display | F-PMQ9-03 | UI complete |
| 3.2.11 | Implement PMQ-9 mania risk alert | F-PMQ9-07 | Critical feature |
| 3.2.12 | Implement PMQ-9 history and draft save | F-PMQ9-04, F-PMQ9-05, F-PMQ9-06 | Features complete |

#### Week 5–6: Visualization, Reminders & Notifications
| # | Task | Feature IDs | Deliverable |
|---|------|-------------|-------------|
| 3.3.1 | Implement dashboard summary API | F-VIZ-01 | API complete |
| 3.3.2 | Implement line chart for PHQ-9 trends (MPAndroidChart or Compose Canvas) | F-VIZ-01 | UI complete |
| 3.3.3 | Implement line chart for PMQ-9 trends | F-VIZ-01 | UI complete |
| 3.3.4 | Implement severity zone shading on charts | F-VIZ-02 | UI complete |
| 3.3.5 | Implement calendar heatmap view | F-VIZ-03 | UI complete |
| 3.3.6 | Implement bipolar spectrum dual-axis chart | F-VIZ-04 | UI complete |
| 3.3.7 | Implement trend analysis text generation | F-VIZ-05 | Feature complete |
| 3.3.8 | Implement chart export as PNG | F-VIZ-07 | Feature complete |
| 3.3.9 | Implement reminder scheduling API | F-SCHED-01 | API complete |
| 3.3.10 | implement local push notifications (WorkManager + AlarmManager) | F-NOTIF-01 | Feature complete |
| 3.3.11 | Implement default alternating PHQ-9/PMQ-9 reminder schedule | F-SCHED-01 | Feature complete |
| 3.3.12 | Implement adaptive reminder frequency (missed 2+ = increase) | F-SCHED-03 | Feature complete |
| 3.3.13 | Implement streak tracking and display | F-SCHED-06 | Feature complete |
| 3.3.14 | Implement notification channels and quiet hours | F-NOTIF-02, F-NOTIF-05 | Feature complete |
| 3.3.15 | Implement risk alert notification override for quiet hours | F-NOTIF-03 | Critical feature |

#### Week 7: Reporting, Clinician & Settings
| # | Task | Feature IDs | Deliverable |
|---|------|-------------|-------------|
| 3.4.1 | Implement PDF report generation (iText or PDFBox) | F-REPORT-01 | Feature complete |
| 3.4.2 | Implement report sharing (email, WhatsApp intent) | F-REPORT-02 | Feature complete |
| 3.4.3 | Implement CSV export | F-REPORT-03 | Feature complete |
| 3.4.4 | Implement clinician patient list API + screen | F-CLINIC-01 | Feature complete |
| 3.4.5 | Implement clinician patient detail view | F-CLINIC-02 | Feature complete |
| 3.4.6 | Implement clinician risk alert dashboard | F-CLINIC-03 | Critical feature |
| 3.4.7 | Implement clinician notes API + UI | F-CLINIC-04 | Feature complete |
| 3.4.8 | Implement patient invitation flow | F-CLINIC-05 | Feature complete |
| 3.4.9 | Implement settings screen (notifications, theme, font, language) | F-SETTINGS-01, F-SETTINGS-02, F-SETTINGS-03, F-SETTINGS-04 | Feature complete |
| 3.4.10 | Implement emergency contact configuration | F-SETTINGS-07 | Feature complete |
| 3.4.11 | Implement privacy settings and data deletion request | F-SETTINGS-06 | Feature complete |

#### Week 8: Offline, Onboarding, Polish & Integration
| # | Task | Feature IDs | Deliverable |
|---|------|-------------|-------------|
| 3.5.1 | Implement offline questionnaire submission with Room queue | F-OFFLINE-01 | Feature complete |
| 3.5.2 | Implement auto-sync on connectivity restoration | F-OFFLINE-02 | Feature complete |
| 3.5.3 | Implement sync conflict resolution (daily limit check) | F-OFFLINE-03 | Feature complete |
| 3.5.4 | Implement offline chart data caching | F-OFFLINE-04 | Feature complete |
| 3.5.5 | Implement onboarding tutorial screens (4 pages) | F-ONBOARD-01 | Feature complete |
| 3.5.6 | Implement interactive questionnaire guide (first-time only) | F-ONBOARD-02 | Feature complete |
| 3.5.7 | Implement help center with FAQ | F-ONBOARD-03 | Feature complete |
| 3.5.8 | Implement crisis resources screen (permanent access) | F-ONBOARD-04 | Critical feature |
| 3.5.9 | End-to-end integration testing (frontend ↔ backend ↔ database) | — | Integration report |
| 3.5.10 | Performance optimization (app size, startup time, chart rendering) | — | Performance report |
| 3.5.11 | Code review and documentation (KDoc, README) | — | Documented codebase |

### 3.2 Agent Prompts

```
ROLE: Android Developer
PHASE: Implementation Week 1-2
CONTEXT: You are building the authentication module for a Kotlin Android app 
using MVVM, Hilt, Room, Retrofit, and Jetpack Navigation.

TASK: Generate production-ready Kotlin code for:
1. A `User` data class (domain model) and `UserEntity` (Room entity).
2. A `AuthRepository` interface with methods: register, login, refreshToken, 
   getProfile, updateProfile.
3. A `AuthRepositoryImpl` that uses Retrofit API and Room cache.
4. A `LoginViewModel` with StateFlow<LoginUiState> handling:
   - Email/password validation
   - API call via repository
   - Token storage in EncryptedSharedPreferences
   - Error state with user-friendly messages in Indonesian
5. A `LoginFragment` with XML layout using ConstraintLayout.

CONSTRAINTS:
- Use Hilt for dependency injection.
- Use Kotlin Coroutines + Flow.
- Encrypt sensitive data at rest.
- Follow the package structure from Phase 2 design.
- All user-facing strings in `@strings.xml` (Indonesian).
```

```
ROLE: Backend Developer
PHASE: Implementation Week 1-2
CONTEXT: You are building a Node.js/TypeScript backend for a mood monitoring app.

TASK: Generate production-ready TypeScript code for:
1. Express server setup with:
   - CORS configuration
   - Helmet security headers
   - Rate limiting (100 req/15min per IP)
   - Request logging (Winston)
   - Global error handling middleware
2. User registration endpoint (`POST /api/v1/auth/register`) with:
   - Input validation (Zod schema)
   - Password hashing (bcrypt, 12 rounds)
   - PostgreSQL insertion via Prisma or raw SQL
   - JWT generation (access + refresh tokens)
3. User login endpoint with:
   - Credential verification
   - JWT response
   - Failed attempt tracking (optional)
4. Prisma schema or TypeScript interfaces matching AGENTS.md §4.

CONSTRAINTS:
- Strict TypeScript (`strict: true` in tsconfig).
- Never return stack traces in production errors.
- Use environment variables for secrets.
- All database queries parameterized (prevent SQL injection).
```

```
ROLE: Android Developer
PHASE: Implementation Week 3-4
CONTEXT: You are implementing the PHQ-9 questionnaire flow.

TASK: Generate production-ready Kotlin code for:
1. A `Phq9Question` data class containing: id, questionText, options (List<String>).
2. A `Phq9ViewModel` that manages:
   - Current question index (0-8)
   - Selected answers map (questionId -> score)
   - Progress percentage
   - Draft auto-save to Room every 30 seconds
   - Final submission to repository
   - Item 9 risk detection (if q9_score > 0, trigger alert)
3. A `Phq9QuestionFragment` that displays one question at a time with:
   - RadioGroup for 4 options
   - ProgressBar showing "Pertanyaan X dari 9"
   - Next/Previous buttons
   - Animations between questions (slide)
4. A `Phq9ResultFragment` showing:
   - Total score and severity level
   - Color-coded severity card
   - Disclaimer text
   - "Kembali ke Beranda" button
   - Crisis hotline button if Item 9 > 0

CONSTRAINTS:
- Use ViewPager2 or manual fragment transaction with shared ViewModel.
- All PHQ-9 questions must be loaded from a local JSON file (for i18n).
- Item 9 must trigger an immediate alert dialog before showing results.
```

```
ROLE: Full-Stack Developer
PHASE: Implementation Week 5-6
CONTEXT: You are implementing the dashboard visualization module.

TASK: Generate code for:
1. Backend API endpoint `GET /api/v1/dashboard/trends` that returns:
   ```json
   {
     "phq9": [{"date": "2025-01-01", "score": 12, "severity": "moderate"}, ...],
     "pmq9": [{"date": "2025-01-01", "score": 8, "severity": "mild"}, ...]
   }
   ```
2. Android `DashboardViewModel` that fetches trend data and exposes:
   - `phq9Entries: List<Entry>` (for MPAndroidChart)
   - `pmq9Entries: List<Entry>`
   - `currentStreak: Int`
   - `latestPhq9: AssessmentSummary?`
   - `latestPmq9: AssessmentSummary?`
3. Android XML layout with:
   - Summary cards (latest scores)
   - LineChart view (MPAndroidChart)
   - Calendar RecyclerView (7 columns, scrollable vertically)
   - Streak badge

CONSTRAINTS:
- Charts must have severity zone backgrounds (drawables or limit lines).
- Calendar days must be color-coded based on most recent assessment.
- Handle empty state (no data yet) gracefully with illustration and CTA.
```

```
ROLE: Android Developer
PHASE: Implementation Week 8
CONTEXT: You are implementing offline sync functionality.

TASK: Generate production-ready Kotlin code for:
1. A `SyncManager` class using WorkManager that:
   - Observes network connectivity (ConnectivityManager)
   - When online, reads pending submissions from Room `pending_submissions` table
   - Sends them to backend API in chronological order
   - Marks each as synced on success
   - Handles 409 Conflict (daily limit reached) by notifying user
2. A `PendingSubmission` Room entity with:
   - id, user_id, questionnaire_type (phq9/pmq9), answers JSON, created_at, sync_status
3. A `SyncWorker` that runs:
   - Immediately when connectivity is restored
   - Periodically every 15 minutes when charging + unmetered
4. A `SyncStatus` sealed class: Idle, Syncing, Success(errorCount), Failed

CONSTRAINTS:
- Must handle device reboot (use BootReceiver to reschedule WorkManager).
- Must retry with exponential backoff on network errors.
- Must preserve submission timestamp (use device_timestamp field).
```

### 3.3 Exit Criteria
- [ ] All features in AGENTS.md §3 are implemented and build successfully
- [ ] Backend API passes all Postman integration tests
- [ ] Android app installs and runs on API 26 and API 34 emulators
- [ ] Offline sync works (airplane mode test)
- [ ] All critical features (risk alerts, auth, sync) are functional
- [ ] Code is documented with KDoc and README

---

## Phase 4: Testing
**Duration:** 3 weeks  
**Goal:** Verify that the application meets all requirements and is free of critical defects.

### 4.1 Tasks

| # | Task | Owner | Deliverable |
|---|------|-------|-------------|
| 4.1.1 | Execute unit tests for backend services (Jest) | Backend Dev | Unit test report |
| 4.1.2 | Execute unit tests for Android ViewModels (JUnit + MockK) | Mobile Dev | Unit test report |
| 4.1.3 | Execute black-box test cases (equivalence partitioning) | QA Engineer | Black-box test report |
| 4.1.4 | Execute boundary value analysis test cases | QA Engineer | BVA test report |
| 4.1.5 | Execute integration tests (Postman collection runner) | QA Engineer | Integration test report |
| 4.1.6 | Perform security testing (OWASP Mobile Top 10 check) | Security Lead | Security audit |
| 4.1.7 | Perform accessibility testing (TalkBack, font scaling, color contrast) | QA Engineer | Accessibility report |
| 4.1.8 | Perform performance testing (startup time, memory usage, API latency) | QA Engineer | Performance report |
| 4.1.9 | Perform offline scenario testing | QA Engineer | Offline test report |
| 4.1.10 | Bug triage and fix verification | All | Bug tracker (closed) |
| 4.1.11 | Regression testing after bug fixes | QA Engineer | Regression report |
| 4.1.12 | Prepare test summary report for thesis | QA Engineer | Test summary chapter |

### 4.2 Agent Prompts

```
ROLE: QA Engineer
PHASE: Testing
CONTEXT: You are executing black-box tests for a bipolar monitoring Android app.

TASK: Generate a detailed test execution report for the following test cases:
1. TC-BB-001: Submit PHQ-9 with all scores = 0 → expect "Minimal" severity.
2. TC-BB-002: Submit PHQ-9 with all scores = 3 → expect "Severe" severity.
3. TC-BB-003: Submit PHQ-9 Item 9 = 1, others = 0 → expect crisis alert.
4. TC-BB-004: Submit PHQ-9 with score = 4 on any item → expect validation error.
5. TC-BB-005: Submit second PHQ-9 same day → expect daily limit error.
6. TC-BB-006: Login with wrong password → expect generic error (no enumeration).
7. TC-BB-007: Complete questionnaire offline → expect queued status.
8. TC-BB-008: Restore connectivity → expect auto-sync and success toast.
9. TC-BB-009: Set quiet hours 22:00-07:00, trigger risk alert at 23:00 → expect notification.
10. TC-BB-010: Generate report with 3 months data → expect PDF with correct charts.

For each test case, provide:
- Precondition
- Step-by-step actions
- Expected result
- Actual result (template)
- Pass/Fail status (template)
- Screenshot reference (template)
- Severity (Critical/High/Medium/Low)

FORMAT: Markdown table + detailed narrative per failed test.
```

```
ROLE: Security Auditor
PHASE: Testing
CONTEXT: You are auditing a mental health Android app and Node.js backend 
for security vulnerabilities.

TASK: Generate a security checklist and audit report covering:
1. OWASP Mobile Top 10:
   - M1: Improper Platform Usage
   - M2: Insecure Data Storage (Room encryption, SharedPreferences)
   - M3: Insecure Communication (certificate pinning, TLS)
   - M4: Insecure Authentication (JWT expiry, refresh token rotation)
   - M5: Insufficient Cryptography
   - M6: Insecure Authorization (role-based access)
   - M7: Client Code Quality
   - M8: Code Tampering (root detection, obfuscation)
   - M9: Reverse Engineering (ProGuard/R8 rules)
   - M10: Extraneous Functionality (debug flags, test endpoints)
2. Backend-specific:
   - SQL injection prevention
   - JWT secret strength and rotation
   - Rate limiting effectiveness
   - CORS policy strictness
   - Input validation completeness

OUTPUT: A pass/fail checklist with remediation steps for any failed items.
```

```
ROLE: Accessibility Tester
PHASE: Testing
CONTEXT: You are testing an Android mental health app for accessibility 
compliance (WCAG 2.1 Level AA, Android Accessibility Guidelines).

TASK: Generate an accessibility test report with:
1. Screen reader tests (TalkBack):
   - Can user navigate login screen with TalkBack only?
   - Are all questionnaire options announced correctly?
   - Is severity result announced with context?
2. Visual tests:
   - Color contrast ratios (min 4.5:1 for normal text)
   - Text scaling at 200% font size
   - Touch target sizes (min 48dp)
3. Cognitive tests:
   - Error messages are clear and actionable
   - No time limits on questionnaires
   - Consistent navigation patterns

For each test, provide: Test ID, Method, Result, Screenshot, Recommendation.
```

### 4.3 Exit Criteria
- [ ] All critical and high-severity bugs are resolved
- [ ] Black-box test coverage ≥ 90% of features
- [ ] Unit test coverage ≥ 70% (backend) and ≥ 60% (ViewModels)
- [ ] Security audit has no critical vulnerabilities
- [ ] Accessibility report shows WCAG AA compliance
- [ ] Test summary report is ready for thesis inclusion

---

## Phase 5: Evaluation
**Duration:** 2 weeks  
**Goal:** Validate the app's effectiveness through a pilot study with real users.

### 5.1 Tasks

| # | Task | Owner | Deliverable |
|---|------|-------|-------------|
| 5.1.1 | Recruit 5–10 participants with bipolar disorder (via clinician referral) | Researcher | Participant consent forms |
| 5.1.2 | Prepare pilot study protocol (ethical clearance, consent, withdrawal rights) | Researcher | Ethics approval document |
| 5.1.3 | Deploy app to participants' devices (APK + backend access) | DevOps | Deployment package |
| 5.1.4 | Conduct pre-study briefing (app usage, privacy, support contact) | Researcher | Briefing slides |
| 5.1.5 | Run 14-day pilot study with daily/weekly questionnaire tasks | Researcher | Study execution log |
| 5.1.6 | Collect quantitative metrics: adherence rate, completion time, sync success | Researcher | Metrics spreadsheet |
| 5.1.7 | Administer System Usability Scale (SUS) questionnaire post-study | Researcher | SUS scores |
| 5.1.8 | Conduct semi-structured interviews (5 questions, 15 min each) | Researcher | Interview transcripts |
| 5.1.9 | Analyze quantitative data (descriptive statistics, trend charts) | Analyst | Statistical analysis |
| 5.1.10 | Analyze qualitative data (thematic coding of interview responses) | Analyst | Thematic analysis |
| 5.1.11 | Prepare evaluation report with findings and recommendations | Researcher | Evaluation chapter |

### 5.2 Agent Prompts

```
ROLE: Research Methodologist
PHASE: Evaluation
CONTEXT: You are designing the evaluation protocol for a thesis pilot study 
on a bipolar mood monitoring app.

TASK: Generate:
1. A participant information sheet in Indonesian explaining:
   - Study purpose and duration (14 days)
   - What participants will do (fill PHQ-9 weekly, PMQ-9 weekly, use app daily)
   - Data privacy protections
   - Right to withdraw anytime
   - Contact information for support
2. A consent form template with signature fields.
3. A pre-study demographics questionnaire (age, gender, diagnosis duration, 
   current treatment, smartphone experience).
4. A post-study interview guide with 5 open-ended questions in Indonesian:
   - "Bagaimana pengalaman Anda menggunakan aplikasi ini?"
   - "Apakah pengingat (reminder) membantu Anda?"
   - "Apakah visualisasi skor membantu Anda memahami kondisi emosi?"
   - "Fitur apa yang paling bermanfaat? Fitur apa yang kurang?"
   - "Apakah Anda akan merekomendasikan aplikasi ini? Mengapa?"

CONSTRAINTS:
- Must comply with research ethics for vulnerable populations.
- Include crisis protocol if participant reports distress.
- Keep interviews under 15 minutes to avoid fatigue.
```

```
ROLE: Data Analyst
PHASE: Evaluation
CONTEXT: You have collected pilot study data from 8 participants over 14 days.

TASK: Generate an analysis plan and sample output for:
1. Quantitative analysis:
   - Adherence rate = (completed questionnaires / expected questionnaires) × 100
   - Average completion time per questionnaire
   - Sync success rate
   - SUS score calculation (0-100 scale, interpret as: >68 = above average)
   - PHQ-9 and PMQ-9 score trends per participant (line charts)
2. Qualitative analysis:
   - Thematic coding framework for interview responses
   - Codebook with definitions (e.g., "Usability", "Motivation", "Privacy Concern")
   - Sample coded excerpts
3. A results summary table combining quantitative and qualitative findings.

OUTPUT: Markdown document with tables, chart placeholders, and interpretation 
guidelines suitable for a thesis chapter.
```

### 5.3 Exit Criteria
- [ ] Ethics approval is documented
- [ ] All participant consent forms are collected and stored securely
- [ ] Quantitative metrics are analyzed and charted
- [ ] Qualitative themes are coded and validated
- [ ] Evaluation report answers the thesis research questions

---

## Phase 6: Reporting & Finalization
**Duration:** 2 weeks  
**Goal:** Complete all academic deliverables and archive the project.

### 6.1 Tasks

| # | Task | Owner | Deliverable |
|---|------|-------|-------------|
| 6.1.1 | Write thesis Chapter 1: Introduction (background, problem, objectives, scope) | Author | Chapter 1 draft |
| 6.1.2 | Write thesis Chapter 2: Literature Review (bipolar, PHQ-9, PMQ-9, mHealth, related works) | Author | Chapter 2 draft |
| 6.1.3 | Write thesis Chapter 3: Methodology (Waterfall, tools, data collection, analysis) | Author | Chapter 3 draft |
| 6.1.4 | Write thesis Chapter 4: System Design (architecture, database, UI, API) | Author | Chapter 4 draft |
| 6.1.5 | Write thesis Chapter 5: Implementation (screenshots, code snippets, features) | Author | Chapter 5 draft |
| 6.1.6 | Write thesis Chapter 6: Testing (black-box results, test cases, bug reports) | Author | Chapter 6 draft |
| 6.1.7 | Write thesis Chapter 7: Evaluation (pilot study, SUS, interview analysis) | Author | Chapter 7 draft |
| 6.1.8 | Write thesis Chapter 8: Conclusion & Future Work | Author | Chapter 8 draft |
| 6.1.9 | Compile references in APA 7th edition format | Author | Reference list |
| 6.1.10 | Create presentation slides (PPT) for thesis defense | Author | Defense slides |
| 6.1.11 | Record app demo video (3–5 minutes) | Author | Demo video |
| 6.1.12 | Prepare source code archive (GitHub repository + local backup) | Author | Code archive |
| 6.1.13 | Prepare APK release build (signed, proguarded) | Author | Release APK |
| 6.1.14 | Final review and formatting by supervisor | Supervisor | Approved thesis |
| 6.1.15 | Print and bind thesis copies | Author | Physical thesis |

### 6.2 Agent Prompts

```
ROLE: Academic Writer
PHASE: Reporting
CONTEXT: You are writing a thesis chapter for an undergraduate Computer Science 
thesis at Universitas Ahmad Dahlan.

TASK: Generate a well-structured draft for Chapter 5: "Implementasi Sistem" 
(System Implementation) including:
1. Overview of development environment (Android Studio, Node.js, PostgreSQL, 
   hardware specs).
2. Implementation of Authentication Module:
   - 2-3 key code snippets (Kotlin) with explanations
   - Screenshot of login and registration screens
   - Challenges faced and solutions
3. Implementation of PHQ-9 Module:
   - Code snippet of scoring algorithm
   - Screenshot of questionnaire screen and result screen
   - Explanation of Item 9 risk flag implementation
4. Implementation of Dashboard/Visualization:
   - Screenshot of line chart and calendar heatmap
   - Brief explanation of chart library used
5. Implementation of Offline Sync:
   - Code snippet of sync worker
   - Explanation of conflict resolution strategy

WRITING STYLE:
- Formal Indonesian academic style
- Use passive voice where appropriate ("dibangun", "dimplementasikan")
- Reference AGENTS.md features using Feature IDs
- Include figure captions and table titles
- Cite sources using APA 7th in-text citations
```

```
ROLE: Technical Writer
PHASE: Reporting
CONTEXT: You are documenting the source code for a thesis project archive.

TASK: Generate:
1. A comprehensive README.md for the GitHub repository containing:
   - Project title and description in both Indonesian and English
   - Feature list with checkmarks
   - Tech stack table
   - Installation instructions (backend + frontend + database)
   - Environment variable template (.env.example)
   - API endpoint summary
   - Screenshot gallery
   - License (MIT or proprietary for academic use)
   - Author and supervisor credits
2. A setup guide for future developers who want to run the project:
   - Prerequisites (Node 18+, Android Studio Hedgehog+, PostgreSQL 15+)
   - Step-by-step backend setup
   - Step-by-step frontend setup
   - Database seeding instructions
   - Troubleshooting common issues

CONSTRAINTS:
- Must be beginner-friendly (assume reader is a fellow student).
- Include actual command-line commands.
- Warn about common pitfalls (e.g., JDK version mismatch, Gradle sync issues).
```

```
ROLE: Presentation Designer
PHASE: Reporting
CONTEXT: You are creating a thesis defense presentation for a 20-minute 
presentation + 10-minute Q&A.

TASK: Generate a slide outline with speaker notes:
1. Title Slide (Judul, Nama, NIM, Pembimbing, Universitas)
2. Agenda
3. Latar Belakang (1 slide with key statistics)
4. Rumusan Masalah & Tujuan (1 slide)
5. Batasan Masalah (1 slide)
6. Tinjauan Pustaka / Related Works (1 slide with comparison table)
7. Metodologi Pengembangan (1 slide with Waterfall diagram)
8. Analisis Kebutuhan (1 slide with use case diagram)
9. Perancangan Sistem (1 slide with ERD + architecture diagram)
10. Implementasi — Fitur Utama (2-3 slides with screenshots)
11. Pengujian — Black Box (1 slide with test results table)
12. Evaluasi — Pilot Study (1 slide with SUS score + quotes)
13. Kesimpulan & Saran (1 slide)
14. Daftar Pustaka (1 slide)
15. Terima Kasih / Q&A

For each slide, provide:
- Slide title
- Key bullet points (max 5 per slide)
- Visual suggestion (diagram, screenshot, chart)
- Speaker notes (what to say, ~1-2 minutes per slide)
```

### 6.3 Exit Criteria
- [ ] Thesis is printed, bound, and submitted to faculty
- [ ] Defense presentation is prepared and rehearsed
- [ ] Source code is archived on GitHub (private or public as appropriate)
- [ ] Release APK is signed and tested
- [ ] Demo video is recorded and uploaded
- [ ] All project documentation is complete

---

## Appendix A: Change Control Process

Since this is a Waterfall project, changes after phase sign-off must follow this process:

1. **Change Request Form** submitted to supervisor containing:
   - Feature ID affected
   - Description of change
   - Justification
   - Impact on schedule, cost, and other features
   - Alternative considered

2. **Impact Analysis** by the team

3. **Approve / Reject** decision by supervisor

4. If approved, update AGENTS.md and PHASES.md, and revise design documents

---

## Appendix B: Feature-to-Phase Mapping

| Feature Module | Design Phase | Implementation Phase | Testing Phase |
|---------------|-------------|---------------------|---------------|
| F-AUTH | Week 2 | Week 1–2 | Week 9 |
| F-PHQ9 | Week 2 | Week 3–4 | Week 9–10 |
| F-PMQ9 | Week 2 | Week 3–4 | Week 9–10 |
| F-SCHED | Week 2 | Week 5–6 | Week 10 |
| F-VIZ | Week 2 | Week 5–6 | Week 10 |
| F-NOTIF | Week 2 | Week 5–6 | Week 10 |
| F-REPORT | Week 2 | Week 7 | Week 10 |
| F-CLINIC | Week 2 | Week 7 | Week 10 |
| F-SETTINGS | Week 2 | Week 7 | Week 10 |
| F-ONBOARD | Week 2 | Week 8 | Week 10 |
| F-OFFLINE | Week 2 | Week 8 | Week 10–11 |

---

*End of PHASES.md v1.0*
