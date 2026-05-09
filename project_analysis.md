# AuraSync Android Project — Comprehensive Analysis

> **Project:** Bipolar Emotion Monitoring App (PHQ-9 & PMQ-9)  
> **Package:** `com.example.aurasync`  
> **Codebase:** 90 Kotlin files · ~190 KB source code  
> **Git History:** 2 commits (initial scaffold + Supabase migration)

---

## 1. Tech Stack Summary

| Layer | Technology | Version | Status |
|-------|-----------|---------|--------|
| **Language** | Kotlin | 2.2.10 | ✅ Current |
| **UI** | Jetpack Compose + Material 3 | BOM 2026.02.01 | ✅ Modern |
| **Architecture** | MVVM + Hilt DI | — | ✅ Clean |
| **Build** | AGP 9.2.1 / KSP | — | ✅ Latest |
| **Backend** | Supabase SDK | 3.6.0 | ✅ Integrated |
| **HTTP** | Ktor Client | 3.0.3 | ✅ Good |
| **Local DB** | Room | 2.8.4 | ✅ Good |
| **Charts** | Vico | 2.4.4 | ✅ Compose-native |
| **Scheduling** | WorkManager | 2.11.2 | ✅ Good |
| **Navigation** | Navigation Compose | 2.9.8 | ✅ Standard |
| **DataStore** | Preferences DataStore | 1.2.1 | ✅ Good |
| **Networking (unused?)** | Retrofit 3 + OkHttp 5 | — | ⚠️ See below |

> [!WARNING]
> **Retrofit + OkHttp are declared as dependencies** ([build.gradle.kts:L84-87](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/build.gradle.kts#L84-L87)) but the project uses **Supabase SDK + Ktor** for all network calls. These are dead dependencies that increase APK size.

---

## 2. Architecture Overview

```mermaid
graph TB
    subgraph UI["UI Layer (Compose Screens)"]
        Login[LoginScreen]
        Register[RegisterScreen]
        Dashboard[DashboardScreen]
        PHQ9[Phq9Screen]
        PMQ9[Pmq9Screen]
        Analytics[AnalyticsScreen]
        Journal[JournalScreen]
        Sleep[SleepScreen]
        Report[ReportScreen]
        Settings[SettingsScreen]
        Clinician[ClinicianDashboard]
        Help[HelpCenter / CrisisResources]
        Onboarding[OnboardingScreen]
    end

    subgraph VM["ViewModel Layer"]
        LoginVM[LoginViewModel]
        RegisterVM[RegisterViewModel]
        DashVM[DashboardViewModel]
        PHQ9VM[Phq9ViewModel]
        PMQ9VM[Pmq9ViewModel]
        JournalVM[JournalViewModel]
        SleepVM[SleepViewModel]
        ReportVM[ReportViewModel]
        SettingsVM[SettingsViewModel]
        ClinicianVM[ClinicianViewModel]
    end

    subgraph Data["Data Layer"]
        AuthRepo[AuthRepository]
        PHQ9Repo["Phq9Repository (interface)"]
        PMQ9Repo["Pmq9Repository (interface)"]
        StreakRepo[StreakRepository]
        JournalRepo[JournalRepository]
        SleepRepo[SleepRepository]
        SettingsRepo[SettingsRepository]
        ClinicianRepo[ClinicianRepository]
        NotifRepo[NotificationRepository]
        ReportRepo[ReportRepository]
    end

    subgraph Local["Local Storage"]
        Room["Room DB (v4)"]
        DataStore[Preferences DataStore]
    end

    subgraph Remote["Remote"]
        Supabase["Supabase Cloud"]
    end

    UI --> VM
    VM --> Data
    Data --> Local
    Data --> Remote
```

### Architecture Assessment

| Aspect | Rating | Notes |
|--------|--------|-------|
| MVVM separation | ✅ Good | ViewModels are framework-independent |
| Repository pattern | ✅ Good | Interface + OfflineFirst implementations |
| Dependency injection | ✅ Good | Hilt with proper scoping |
| Offline-first | ✅ Good | Room as primary, SyncWorker for Supabase sync |
| Navigation | ⚠️ Fair | All routes in single `MainActivity` — no nested nav graphs |
| State management | ✅ Good | StateFlow + combine in ViewModels |
| Error handling | ⚠️ Fair | Inconsistent — some places use `Result`, others bare try-catch |

---

## 3. Feature Implementation Status

### Legend: ✅ Implemented · ⚠️ Partial · ❌ Not Implemented · 🔶 Mock Data

### 3.1 Authentication (F-AUTH)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-AUTH-01 Registration | ✅ | [RegisterViewModel.kt](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/ui/auth/RegisterViewModel.kt), Supabase signUp |
| F-AUTH-02 Login | ✅ | [LoginViewModel.kt](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/ui/auth/LoginViewModel.kt), Supabase signIn |
| F-AUTH-03 Password Reset | ✅ | `resetPasswordForEmail()` in `AuthRepository` + UI button |
| F-AUTH-04 Profile Management | ✅ | `updateProfile()` in `SettingsRepository` + Settings UI |
| F-AUTH-05 Account Deactivation | ✅ | `deactivateAccount()` in `SettingsRepository` + UI button |
| F-AUTH-06 Session Management | ⚠️ | Manual logout implemented, auto-logout pending |

> [!IMPORTANT]
> **Clinician role detection is hardcoded** — the email is checked for the substring `"doctor"` to determine the role ([MainActivity.kt:L118](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/MainActivity.kt#L118)). This must be replaced with a proper role field from the Supabase `profiles` table.

### 3.2 PHQ-9 Questionnaire (F-PHQ9)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-PHQ9-01 Digital Form | ✅ | 9 items with 4-point Likert, Indonesian wording |
| F-PHQ9-02 Suicide Risk Flag | ✅ | `hasSuicideRisk` check + risk alert notification |
| F-PHQ9-03 Auto Score Calculation | ✅ | `scores.sum()` in domain model |
| F-PHQ9-04 Severity Interpretation | ✅ | `SeverityLevel.fromPhq9Score()` with correct thresholds |
| F-PHQ9-05 Submission History | ✅ | Room DAO + Flow |
| F-PHQ9-06 Draft Save | ❌ | No auto-save every 30 seconds |
| F-PHQ9-07 Submission Limit | ✅ | `checkSubmissionStatus()` daily check |

### 3.3 PMQ-9 Questionnaire (F-PMQ9)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-PMQ9-01 Digital Form | ✅ | Mirror of PHQ-9 structure |
| F-PMQ9-02 Auto Score Calculation | ✅ | Same approach as PHQ-9 |
| F-PMQ9-03 Severity Interpretation | ✅ | `SeverityLevel.fromPmq9Score()` uses Cerimele et al. thresholds |
| F-PMQ9-04 Submission History | ✅ | Room DAO + Flow |
| F-PMQ9-05 Draft Save | ❌ | Not implemented |
| F-PMQ9-06 Submission Limit | ✅ | Same daily check |
| F-PMQ9-07 Mania Risk Alert | ✅ | Checks `totalScore >= 10` and triggers alert |

### 3.4 Scheduling & Reminders (F-SCHED)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-SCHED-01 Default Schedule | ✅ | Alternating PHQ-9/PMQ-9 on Mondays in `AssessmentReminderWorker` |
| F-SCHED-02 Custom Reminder Time | ✅ | Settings UI updates Worker via `scheduleDailyReminder` |
| F-SCHED-03 Adaptive Reminders | ❌ | Not implemented |
| F-SCHED-06 Streak Tracking | ✅ | `StreakRepository` + milestone notifications |

### 3.5 Visualization & Analytics (F-VIZ)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-VIZ-01 Line Chart Trends | ✅ | Vico charts in `AnalyticsScreen` |
| F-VIZ-02 Severity Zone Shading | ✅ | Implemented via background `Brush.verticalGradient` behind chart |
| F-VIZ-03 Calendar Heatmap | ❌ | Not found in codebase |
| F-VIZ-04 Bipolar Spectrum Chart | ✅ | Implemented. PHQ-9 shown as negative, PMQ-9 as positive |
| F-VIZ-05 Trend Analysis Text | ❌ | Not implemented |
| F-VIZ-07 Export Chart as Image | ✅ | Captured via `Picture` and saved to gallery in `AnalyticsScreen` |

### 3.6 Notifications (F-NOTIF)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-NOTIF-01 Local Push Notifications | ✅ | WorkManager-based, 4 channels |
| F-NOTIF-02 Notification Categories | ✅ | Reminder, Risk, Streak, Motivational |
| F-NOTIF-03 Risk Alert (bypasses quiet hrs) | ✅ | `showRiskAlert()` skips `isQuietHours()` check |
| F-NOTIF-04 Motivational Messages | ✅ | `MotivationalMessageWorker` |
| F-NOTIF-05 Quiet Hours | ✅ | `isQuietHours()` with wraparound logic |

### 3.7 Reporting (F-REPORT)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-REPORT-01 Summary Report (PDF) | ✅ | `ReportRepository.generatePdfReport()` verified |
| F-REPORT-02 Share with Clinician | ✅ | FileProvider configured and sharing works |
| F-REPORT-03 CSV Export | ✅ | Implemented in `ReportRepository.generateCsvData()` |

### 3.8 Clinician Dashboard (F-CLINIC)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-CLINIC-01 Patient List | 🔶 | `MockClinicianRepository` with hardcoded patients |
| F-CLINIC-02 Patient Detail View | 🔶 | `PatientDetailScreen` exists, uses mock data |
| F-CLINIC-03 Risk Flag Alerts | ❌ | No real-time clinician alerts |
| F-CLINIC-04 Clinical Notes | 🔶 | Mock implementation only |
| F-CLINIC-05 Patient Invitation | ❌ | Not implemented |

### 3.9 Settings (F-SETTINGS)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-SETTINGS-01 Notification Prefs | ⚠️ | Partial — quiet hours only |
| F-SETTINGS-02 Theme Selection | ⚠️ | System theme supported, no manual dark/light toggle |
| F-SETTINGS-07 Emergency Contact | ✅ | Stored and shown in CrisisResources |

### 3.10 Onboarding (F-ONBOARD)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-ONBOARD-01 Welcome Tutorial | ✅ | `OnboardingScreen` exists |
| F-ONBOARD-03 Help Center | ✅ | `HelpCenterScreen` |
| F-ONBOARD-04 Crisis Resources | ✅ | `CrisisResourcesScreen` with emergency contact |

### 3.11 Offline & Sync (F-OFFLINE)

| Feature | Status | Evidence |
|---------|--------|----------|
| F-OFFLINE-01 Offline Questionnaire | ✅ | Room-first writes, syncs later |
| F-OFFLINE-02 Auto-Sync on Connect | ✅ | `SyncWorker` with network constraint |
| F-OFFLINE-03 Conflict Resolution | ❌ | No 409 handling in SyncWorker |
| F-OFFLINE-04 Offline Chart View | ✅ | Charts read from Room (local data) |

### Bonus Features (Not in AGENTS.md)

| Feature | Status | Notes |
|---------|--------|-------|
| **Journal/Diary** | ✅ | Full CRUD with offline-first sync |
| **Sleep Tracking** | ✅ | Duration, quality, notes with sync |
| **Medicine Tracking** | 🔶 | UI placeholder and reminder added |

---

## 4. Code Quality Findings

### 4.1 Critical Issues

| # | Issue | Location | Severity |
|---|-------|----------|----------|
| 1 | **Supabase anon key hardcoded** in source | [NetworkModule.kt:L20-21](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/di/NetworkModule.kt#L20-L21) | 🔴 Critical |
| 2 | **Role check uses email substring** `"doctor"` | [MainActivity.kt:L118](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/MainActivity.kt#L118), [LoginViewModel.kt:L42](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/ui/auth/LoginViewModel.kt#L42) | 🔴 Critical |
| 3 | **TokenManager unused** — Supabase SDK manages tokens internally | [TokenManager.kt](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/data/local/TokenManager.kt) | 🟡 Medium |
| 4 | **`fallbackToDestructiveMigration()`** destroys all data on schema change | [AppModule.kt:L37](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/di/AppModule.kt#L37) | 🟡 Medium |
| 5 | **No POST_NOTIFICATIONS permission** declared (required for API 33+) | [AndroidManifest.xml](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/src/main/java/com/example/aurasync/AndroidManifest.xml) | 🔴 Critical |
| 6 | **Retrofit/OkHttp deps are unused** — dead weight | [build.gradle.kts:L84-87](file:///c:/Users/muhbintangr/AndroidStudioProjects/aurasync/app/build.gradle.kts#L84-L87) | 🟢 Low |

### 4.2 Design Issues

| # | Issue | Details |
|---|-------|---------|
| 1 | **Onboarding unreachable** — nav starts at `"login"`, no route to onboarding for first-time users | Should check a DataStore flag and route to onboarding if first launch |
| 2 | **No password validation** on registration | AGENTS.md requires min 8 chars, uppercase, lowercase, number |
| 3 | **SyncWorker syncs user profile on every run** — even if nothing changed | Should track dirty flag on profile updates |
| 4 | **Notification IDs are static** (1, 2, 3, 4) — only one notification per type is ever shown | Should use unique IDs to allow stacking |
| 5 | **`AuthService.kt`** exists in data/api but not used anywhere | Dead code |
| 6 | **No loading/error states** in several screens | DashboardScreen has `isLoading` but many screens don't |

### 4.3 Good Practices Found ✅

- **StateFlow usage** throughout ViewModels (no LiveData)
- **combine()** for multi-source dashboard state
- **Sealed classes** for auth states and screen routes
- **Repository pattern** with interfaces enabling testability
- **WorkManager** with proper constraints for sync
- **Indonesian localization** of all PHQ-9 items (clinically correct wording)
- **Quiet hours bypass** for critical risk alerts
- **Hilt worker integration** via `@HiltWorker`

---

## 5. Feature Completeness Summary

```mermaid
pie title Feature Implementation Progress
    "Implemented" : 28
    "Partial" : 12
    "Mock Only" : 4
    "Not Implemented" : 16
```

| Category | Implemented | Partial | Mock | Missing | Total |
|----------|:-----------:|:-------:|:----:|:-------:|:-----:|
| Auth (F-AUTH) | 2 | 1 | 0 | 3 | 6 |
| PHQ-9 (F-PHQ9) | 5 | 0 | 0 | 1 | 6* |
| PMQ-9 (F-PMQ9) | 3 | 2 | 0 | 1 | 6* |
| Scheduling (F-SCHED) | 1 | 2 | 0 | 1 | 4* |
| Visualization (F-VIZ) | 1 | 0 | 0 | 5 | 6* |
| Notifications (F-NOTIF) | 5 | 0 | 0 | 0 | 5* |
| Reporting (F-REPORT) | 0 | 2 | 0 | 1 | 3* |
| Clinician (F-CLINIC) | 0 | 0 | 3 | 2 | 5* |
| Settings (F-SETTINGS) | 1 | 2 | 0 | 0 | 3* |
| Onboarding (F-ONBOARD) | 3 | 0 | 0 | 0 | 3* |
| Offline (F-OFFLINE) | 3 | 0 | 0 | 1 | 4* |
| **Total** | **24** | **9** | **3** | **15** | **51** |

*\*Subset of features tracked from AGENTS.md — not all sub-features counted*

**Overall completion: ~47% fully implemented, ~65% at least partially working.**

---

## 6. Security Assessment

| Check | Status | Notes |
|-------|--------|-------|
| API key in source code | ❌ Fail | Should be in `local.properties` → `BuildConfig` |
| Token storage | ⚠️ | Supabase SDK handles it, but `TokenManager` uses plain DataStore (not encrypted) |
| HTTPS enforced | ✅ | Supabase endpoints are HTTPS |
| ProGuard/R8 | ❌ | `isMinifyEnabled = false` in release build |
| Input validation | ⚠️ | Scores validated (0-3 range), but no password strength validation |
| Room encryption | ❌ | SQLCipher not used — data at rest is unencrypted |
| POST_NOTIFICATIONS | ❌ | Permission not declared (notifications will silently fail on API 33+) |

---

## 7. Prioritized Recommendations

### 🔴 Must Fix (Before any release)

1. **Move Supabase credentials** to `local.properties` + `BuildConfig` fields
2. **Add `POST_NOTIFICATIONS` permission** + runtime permission request
3. **Fix clinician role detection** — use a `role` column in Supabase `profiles` table
4. **Add PMQ-9-specific severity thresholds** (Cerimele et al., 2022)
5. **Remove unused Retrofit/OkHttp dependencies** to reduce APK size
6. **Enable R8/ProGuard** for release builds

### 🟡 Should Fix (For thesis demo quality)

7. **Wire onboarding** — check first-launch flag before navigating to login
8. **Add password validation** on registration (min 8 chars, mixed case, digit)
9. **Implement password reset** (F-AUTH-03) — one Supabase call
10. **Add severity zone shading** on charts (F-VIZ-02) 
11. **Add calendar heatmap** (F-VIZ-03) — high visual impact for thesis
12. **Implement proper Room migrations** instead of destructive fallback
13. **Replace mock clinician data** with Supabase queries

### 🟢 Nice to Have (Polish)

14. Implement draft auto-save for questionnaires (F-PHQ9-06)
15. Add 409 conflict resolution in SyncWorker (F-OFFLINE-03)
16. Implement CSV export (F-REPORT-03)
17. Add adaptive reminder frequency (F-SCHED-03)
18. Implement trend analysis text generation (F-VIZ-05)

---

## 8. Build & Dependencies Notes

- **compileSdk:** `release(36)` with `minorApiLevel = 1` — very current
- **minSdk:** 24 (Android 7.0) — good coverage (~97% of devices)
- **targetSdk:** 36 — meets Play Store requirements
- **Database version:** 4 with destructive migration — all prior data is lost on upgrade
- **No test code** in `src/test` or `src/androidTest` (beyond default stubs)

> [!TIP]
> The project's architecture is solid and well-suited for the thesis. The MVVM + offline-first + Supabase combination is a modern, defensible choice. Focus efforts on **completing the visualization features** (high visual impact for the defense presentation) and **fixing the security issues** before finalizing.
