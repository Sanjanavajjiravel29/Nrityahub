# Architecture Analysis — NrityaHub Full Stack

## 1. High-Level System Architecture
```text
+---------------------------+        +---------------------------+
|   Android App (Compose)   |        |  Web App (React 19 + TS)  |
|  MainActivity (27 Screens)|        |  AppRouter (22 Routes)    |
|  Retrofit2 + OkHttp 4.12  |        |  Axios (/api dev proxy)   |
|  EncryptedSharedPrefs     |        |  localStorage session     |
+-------------+-------------+        +-------------+-------------+
              | HTTPS/HTTP + Bearer <token>        |
              +-----------------+------------------+
                                v
+----------------------------------------------------------------+
|        PHP 8 REST API Layer (XAMPP Apache / nrityahub_backend) |
|  - config/auth_middleware.php (SHA-256 Bearer token + Roles)   |
|  - config/helpers.php (CORS, JSON respond, fee cycle, AI trigger)|
|  - config/notification_helper.php (DB alerts & device tokens)  |
|  - 11 Domain Modules + 61 PHP scripts                          |
+---------------+-------------------------------+----------------+
                | MySQLi Prepared SQL           | HTTP POST :8000 /analyze
                v                               v
+-------------------------------+   +----------------------------+
|   MySQL / InnoDB (nritya_hub) |<--+ FastAPI AI Microservice    |
|   20 Normalized Tables        |   | MediaPipe PoseLandmarker   |
|   Uploads: refs/subs/reports  |   | FastDTW + OpenCV Visualizer|
+-------------------------------+   +----------------------------+
```

## 2. End-to-End Data Flows
1. **Authentication Flow:** Client submits `identifier` + `password` to `POST auth/login.php` -> PHP checks `password_verify` -> creates CSPRNG token, stores `hash('sha256', token)` in `auth_tokens` with `expires_at` -> returns `user` + raw `token`. Android persists in `EncryptedSharedPreferences`; Web persists in `localStorage`. All subsequent requests attach `Authorization: Bearer <token>`.
2. **Homework + AI Analysis Flow:** Instructor creates assignment (`POST homework/create_homework.php`, optionally linking active `reference_id` and `is_ai_evaluable=1`) -> triggers batch notification -> Student streams video via `UriRequestBody` (Android) or `FormData` (Web) to `POST homework/submit_homework.php` -> PHP stores file in `uploads/submissions/`, creates `homework_submissions` row (`Pending`) and `ai_movement_analyses` (`QUEUED`) -> calls `triggerAiMovementAnalysis()` (`POST :8000/analyze` or `run_queued.py` fallback) -> Python extracts pose landmarks + runs FastDTW vs reference -> writes scores + skeleton snapshot JPEG -> notifies Instructor (`ai_completed`) -> **AI details remain hidden from Student until Instructor publishes review** (`POST homework/review_submission.php`).
3. **Guided Adavu Learning & Progression Flow:** Staff authors/approves Adavu criteria (`save_adavu.php`, `save_adavu_steps.php`, `save_adavu_criteria.php`) linking active reference video (`id = 3` Tatta Adavu) -> Student fetches unlocked sequence (`GET adavus/list_adavus.php`), views approved reference/steps (`GET adavus/get_adavu_detail.php`) -> submits attempt (`POST adavus/record_attempt.php`) -> server gates on detection confidence (`>= 0.50` else `UNCERTAIN`), evaluates strictly against `APPROVED` criteria, updates `student_adavu_progress.best_stars = GREATEST(best_stars, stars)` -> unlocks `sequence_order + 1` once `best_stars >= min_stars_to_unlock` (default `4`).
4. **Fee & Payroll Flow:** Admin runs `POST fees/generate_monthly_cycle.php` -> idempotently creates `student_fee` invoices for active enrolled students and `staff_salary` stubs for active instructors/admins keyed by `(record_type, user_id, batch_id, billing_period)`.

## 3. Environment & Runtime Isolation for Testing
- Production database `nritya_hub` and production `C:\xampp\htdocs\nrityahub_backend\` remain untouched.
- QA harness mirrors PHP source files (excluding `.venv`/`uploads`) into `testing/.sandbox-backend/`, patches DB config to `nritya_hub_test`, launches dedicated Apache instance on `http://127.0.0.1:8090/nrityahub_backend/`, dedicated Vite web instance on `http://127.0.0.1:5174`, and dedicated AI service instance on `http://127.0.0.1:8091`.
