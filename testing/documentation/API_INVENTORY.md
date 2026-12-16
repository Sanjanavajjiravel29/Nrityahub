# Backend API Inventory — `nrityahub_backend`

Total discovered PHP endpoints: **54 executable endpoints** (+ 5 internal helper/config scripts + 3 Python FastAPI AI endpoints).

| Endpoint | Method | Auth / Roles | Required Inputs | Optional Inputs | Success HTTP | Feature |
|---|---|---|---|---|---|---|
| `auth/login.php` | POST | Public | `identifier`, `password` | — | 200 | Login & Bearer token issue |
| `auth/logout.php` | POST | Bearer (header) | — | — | 200 | Revoke active token |
| `auth/resetpasswd.php` | POST | `admin` | `new_password` (>=8), (`email` \| `user_id`) | — | 200 | Admin password reset + token wipe |
| `auth/signup.php` | ANY | Public (Disabled) | — | — | 403 | Policy block |
| `auth/forgotpasswd.php` | ANY | Public (Disabled) | — | — | 403 | Policy block |
| `signup.php` | POST | Public (Legacy) | `full_name`, `mobile`, `email`, `password` | — | 201 | Legacy open signup *(Security Finding)* |
| `profile/fetch_profile.php` | GET | Authenticated | — | `user_id` | 200 | Profile & enrolled batch stats |
| `profile/edit_profile.php` | POST | Authenticated | `full_name`, `email` | `user_id`, `mobile`, `bio`, `profile_image` | 200 | Update self / Admin update user |
| `profile/add_profile.php` | ANY | Disabled | — | — | 403 | Legacy endpoint disabled |
| `users/list_users.php` | GET | Authenticated (Staff) | — | `role`, `batch_id`, `q` | 200 | User directory search/filter |
| `users/get_user.php` | GET | Authenticated | `id` | — | 200 | Single user detail |
| `users/create_user.php` | POST | `admin` | `full_name`, `password` | `email`, `username`, `mobile`, `role`, `batch_id`, `staff_role`, `monthly_salary`, `bio` | 201 | Create student/instructor/admin |
| `users/update_user.php` | POST | `admin` or Self | `id` | `full_name`, `email`, `mobile`, `role`, `batch_id`, `status`, `password`, `profile_image` | 200 | Update user account |
| `users/delete_user.php` | POST | `admin` | `id` | — | 200 | Delete/deactivate user |
| `batches/list_batches.php` | GET | Authenticated | — | `status`, `instructor_id`, `student_id` | 200 | Role-scoped batch list |
| `batches/get_batch.php` | GET | Authenticated | `id` | — | 200 | Batch detail & student roster |
| `batches/create_batch.php` | POST | `admin` | `batch_name` | `dance_style`, `level`, `batch_type`, `instructor_id`, `capacity`, `studio`, `days`, `start_time`, `end_time`, `monthly_tuition`, `status` | 201 | Create batch |
| `batches/update_batch.php` | POST | `admin` | `id` | batch fields | 200 | Update batch + schedule alerts |
| `batches/delete_batch.php` | POST | `admin` | `id` | — | 200 | Delete/archive batch |
| `batches/assign_student.php` | POST | `admin` | `batch_id`, `student_id` | — | 200 | Enroll student into batch |
| `batches/remove_student.php` | POST | `admin` | `batch_id`, `student_id` | — | 200 | Unenroll student from batch |
| `attendance/get_batch_attendance.php` | GET | `admin`, `instructor` | `batch_id` | `date` | 200 | Batch roster attendance sheet |
| `attendance/mark_attendance.php` | POST | `admin`, `instructor` | `batch_id`, `date`, `records[]` | — | 200 | Record Present/Absent/Late |
| `attendance/get_student_attendance.php` | GET | Authenticated | — | `student_id` | 200 | Student attendance metrics & log |
| `fees/list_fees.php` | GET | Authenticated | — | `type`, `user_id`, `status`, `period` | 200 | Invoices, salaries & summaries |
| `fees/create_fee.php` | POST | `admin` | `user_id`, `title`, `amount` | `record_type`, `batch_id`, `due_date`, `period`, `status` | 201 | Create invoice/salary stub |
| `fees/update_fee_status.php` | POST | `admin` | `id`, `status` | `paid_amount` | 200 | Mark Paid/Pending/Overdue |
| `fees/generate_monthly_cycle.php` | POST | `admin` | — | `period`, `include_salary` | 200 | Idempotent monthly billing run |
| `announcements/list_announcements.php` | GET | Authenticated | — | `status` | 200 | Academy programs & notices |
| `announcements/create_announcement.php` | POST | `admin` | `title`, `body` | `category`, `event_date`, `start_time`, `end_time`, `venue`, `target_batches`, `status` | 201 | Publish announcement |
| `announcements/update_announcement.php` | POST | `admin` | `id` | announcement fields | 200 | Edit announcement / publish state |
| `references/list_references.php` | GET | Authenticated | — | `type`, `batch_id`, `category`, `status` | 200 | Role & batch scoped references |
| `references/get_reference.php` | GET | Authenticated | `id` | — | 200 | Reference details |
| `references/upload_reference.php` | POST | `admin`, `instructor` | `title`, `category`, `video_file` | `description`, `sollukattu`, `difficulty_level`, `batch_id` | 201 | Multipart video reference upload |
| `references/update_reference.php` | POST | `admin`, `instructor` | `id` | metadata + optional `video_file` | 200 | Update metadata or replace video |
| `references/delete_reference.php` | POST | `admin`, `instructor` | `id` | — | 200 | Soft/hard delete reference |
| `references/stream_reference.php` | GET | Authenticated | `id` | `Range` header | 200/206 | Authenticated byte-range video stream |
| `homework/list_homework.php` | GET | Authenticated | — | `batch_id`, `instructor_id`, `student_id` | 200 | List assignments & submission state |
| `homework/create_homework.php` | POST | `admin`, `instructor` | `batch_id`, `title` | `topic`, `description`, `due_date`, `reference_id`, `is_ai_evaluable` | 201 | Create assignment + notify students |
| `homework/submit_homework.php` | POST | Authenticated | `topic` (+ `homework_id` \| `batch_id`) | `video_file`, `student_note` | 201 | Submit practice video + queue AI |
| `homework/list_submissions.php` | GET | Authenticated | — | `batch_id`, `instructor_id`, `student_id`, `status` | 200 | Submissions list (draft reviews hidden from students) |
| `homework/get_submission.php` | GET | Authenticated | `id` | — | 200 | Submission detail + checklist + AI |
| `homework/review_submission.php` | POST | `admin`, `instructor` | `submission_id` | `feedback`, `next_step`, `checklist`, `status` | 200 | Publish review + approve AI for student |
| `homework/get_ai_analysis.php` | GET | Authenticated | `submission_id` | — | 200 | AI score breakdown & snapshot |
| `homework/retry_ai_analysis.php` | POST | Authenticated | `submission_id` | — | 200 | Re-queue failed/queued AI job |
| `notifications/list_notifications.php` | GET | Authenticated | — | `limit`, `unread_only` | 200 | Persisted role alerts |
| `notifications/unread_count.php` | GET | Authenticated | — | — | 200 | Unread count badge |
| `notifications/mark_read.php` | POST | Authenticated | `id` | — | 200 | Mark single notification read |
| `notifications/mark_all_read.php` | POST | Authenticated | — | — | 200 | Mark all caller notifications read |
| `notifications/register_device.php` | POST | Authenticated | `device_token` | `platform` | 200 | Device notification sync |
| `admin/dashboard_stats.php` | GET | `admin` | — | `period` | 200 | Academy analytics summary |
| `adavus/list_adavus.php` | GET | Authenticated | — | `include_inactive`, `student_id` | 200 | Guided Adavus + lock/unlock status |
| `adavus/get_adavu_detail.php` | GET | Authenticated | `adavu_id` | `student_id` | 200 | Steps, criteria, reference (403 locked) |
| `adavus/get_adavu_criteria.php` | GET | Authenticated | `adavu_id` | — | 200 | Approved criteria (403 locked) |
| `adavus/record_attempt.php` | POST | Authenticated | `adavu_id`, `detection_confidence`, `observations[]` | `source_mode`, `confidence_status` | 201 | Confidence-gated scoring + unlock |
| `adavus/list_attempts.php` | GET | Authenticated | — | `adavu_id`, `student_id` | 200 | Practice attempts & feedback log |
| `adavus/save_adavu.php` | POST | `admin`, `instructor` | `name`, `sequence_order` (create) / `id` (update) | `reference_id`, `min_stars_to_unlock`, `is_active` | 200 | Create/update Adavu & activation gate |
| `adavus/save_adavu_steps.php` | POST | `admin`, `instructor` | `adavu_id`, `steps[]` | — | 200 | Save ordered steps & sollukattu |
| `adavus/save_adavu_criteria.php` | POST | `admin`, `instructor` | `adavu_id`, `criteria[]` | `activate` | 200 | Save/approve criteria & feedback text |
| AI `GET /health` | GET | Internal (:8000) | — | — | 200 | AI service healthcheck |
| AI `POST /analyze` | POST | Internal (:8000) | `submission_id`, `reference_id` | `student_video_path`, `reference_video_path`, `category` | 200 | Queue background MediaPipe+DTW run |
| AI `GET /analysis/{id}` | GET | Internal (:8000) | `submission_id` | — | 200 | Fetch AI row from MySQL |
