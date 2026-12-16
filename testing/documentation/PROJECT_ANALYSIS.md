# Project Analysis — NrityaHub Full-Stack Dance Academy Platform

## 1. Executive Overview
NrityaHub is a multi-platform Bharatanatyam dance academy management, homework practice, and AI biomechanical evaluation system serving **three user roles** (`admin`, `instructor`, `student`) across **Android (Jetpack Compose)**, **Web (React + TypeScript + Vite)**, and a unified **PHP + MySQL + Python FastAPI AI backend**.

## 2. Verified Repository & Workspace Locations
| Component | Path on Workstation | Git Repository / Remote |
|---|---|---|
| **Android App** | `c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub` | `origin -> https://github.com/Sanjanavajjiravel29/Nritahub.git` |
| **Web Application** | `C:\Users\SCAD LAB\Desktop\NRITYA HUB\Nrityahub Web\web-app` | Git repo in `C:\Users\SCAD LAB\Desktop\NRITYA HUB\Nrityahub Web` (`main`) |
| **Backend API & Python AI** | `C:\xampp\htdocs\nrityahub_backend` | `origin -> https://github.com/Sanjanavajjiravel29/nritya_backend` |
| **Production Database** | MySQL 8/MariaDB (`localhost:3306`, schema `nritya_hub`) | Managed by XAMPP (`mysqld.exe`) |
| **Centralized QA Framework** | `c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub\testing` | Contained cleanly inside Android workspace |

## 3. Technology Stack
- **Android Client (`com.simats.nritahub`):**
  - Kotlin `2.2.10`, Android Gradle Plugin `9.4.1`, `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`.
  - Jetpack Compose (Material 3, Compose BOM `2026.02.01`), `MainActivity` single-activity custom `NotificationBackStack`, Retrofit `2.11.0`, OkHttp `4.12.0` (`UriRequestBody` 8 KB streaming uploads), AndroidX `security-crypto` (`EncryptedSharedPreferences`).
  - Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.
- **Web Client (`web-app`):**
  - React `19.3.1`, TypeScript `~7.0.2`, Vite `8.4.0`, `@tailwindcss/vite` `4.3.5`, React Router DOM `7.18.7`, Axios `1.22.0`, Lucide Icons.
  - Dev proxy `/api` forwarding to backend URL; role-guarded routes (`ProtectedRoute`).
- **Backend REST API (`nrityahub_backend`):**
  - PHP 8.x running on XAMPP Apache 2.4 (`httpd.exe`), MySQLi prepared statements, `.htaccess` Authorization header passthrough.
  - Authentication: `auth_tokens` table storing SHA-256 hashes of 32-byte CSPRNG Bearer tokens with 30-day expiration (`config/auth_middleware.php`), `password_verify` / `password_hash(..., PASSWORD_DEFAULT)`.
- **AI Movement Evaluation Microservice (`nrityahub_backend/ai_service`):**
  - Python `3.11.9`, FastAPI `0.165.0`, Uvicorn `0.54.0`, MediaPipe `1.2.3` (`pose_landmarker_full.task`), `fastdtw == 0.3.4`, `opencv-python-headless == 5.1.0.95`, NumPy, SciPy, Matplotlib.
  - Background queue worker polling/triggered for `ai_movement_analyses` rows (`QUEUED -> PROCESSING -> COMPLETED / FAILED`), writing comparison skeleton snapshots under `uploads/ai_reports/`.

## 4. User Roles & Security Policy
1. **Student (`student`):** Views enrolled batch timetable (`batches`/`batch_students`), attendance history, tuition invoices, academy announcements, Daily Sadhana homework, active Foundation + batch reference videos, Guided Adavu Path (`adavus`), practice submissions + instructor-approved AI analysis, and notifications.
2. **Instructor (`instructor`):** Views today's assigned batches, batch student rosters, marks batch attendance, creates/lists homework (restricted by batch ownership and `batch_type`), uploads/manages batch reference videos (`INSTRUCTOR_BATCH`), reviews student submissions & approves AI feedback (`homework_reviews`), curates Adavu steps/criteria.
3. **Administrator (`admin`):** Full academy oversight (`admin/dashboard_stats.php`), creates/updates/deletes users & resets passwords (`auth/resetpasswd.php`), manages batches & student assignments, manages monthly fees & staff salary payroll, creates/updates announcements, manages Foundation reference videos (`ADMIN_COMMON`), views academy attendance/reviews.
4. **Public Signup / Password Recovery:** Disabled via `auth/signup.php` and `auth/forgotpasswd.php` (HTTP `403`) — **Note:** legacy root `signup.php` remains reachable and is documented as a security finding in Phase 12.
