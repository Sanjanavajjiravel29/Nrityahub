# Database Inventory — `nritya_hub` Schema (Cloned to `nritya_hub_test`)

20 InnoDB tables verified directly from `information_schema.columns` on `nritya_hub`:

1. **`users`** — Accounts (`admin`, `instructor`, `student`), `username` (`UNI`), `mobile` (`UNI`), `email` (`UNI`), bcrypt `password`, `status` (`active`|`inactive`), `batch_id`.
2. **`auth_tokens`** — Bearer session hashes: `user_id` (FK -> `users.id`), `token_hash` (`UNI`, SHA-256), `expires_at`.
3. **`batches`** — Dance classes: `batch_name`, `dance_style`, `level`, `batch_type` (`FOUNDATION`|`DANCE_DYNAMOS`), `instructor_id`, `capacity`, `studio`, `days`, `start_time`, `end_time`, `monthly_tuition`, `status`.
4. **`batch_students`** — Many-to-many student enrollments (`batch_id`, `student_id`, `status`).
5. **`attendance`** — Class attendance rows (`batch_id`, `student_id`, `attendance_date`, `status` = `Present`|`Absent`|`Excused`, `marked_by`).
6. **`fees_records`** — Tuition & payroll records (`record_type` = `student_fee`|`staff_salary`, `user_id`, `batch_id`, `billing_period`, `base_amount`, `paid_amount`, `status`).
7. **`announcements`** — Academy events/notices (`title`, `body`, `category`, `event_date`, `venue`, `target_batches`, `status`, `created_by`).
8. **`reference_videos`** — Demonstration library (`title`, `category`, `sollukattu`, `difficulty_level`, `video_path`, `file_size`, `reference_type` = `ADMIN_COMMON`|`INSTRUCTOR_BATCH`, `batch_id`, `created_by`, `status` = `Active`|`Inactive`).
9. **`homework`** — Practice assignments (`batch_id`, `instructor_id`, `title`, `topic`, `due_date`, `reference_id`, `is_ai_evaluable`).
10. **`homework_submissions`** — Student uploads (`homework_id`, `batch_id`, `student_id`, `topic`, `video_url`, `status` = `Pending`|`Reviewed`).
11. **`homework_reviews`** — Instructor feedback (`submission_id` `UNI`, `ai_analysis_id`, `instructor_id`, `feedback`, `next_step`, `checklist`, `status` = `Draft`|`Published`, `is_ai_validated`).
12. **`ai_movement_analyses`** — Python MediaPipe/FastDTW evaluation (`submission_id` `UNI`, `reference_id`, `status` = `QUEUED`|`PROCESSING`|`COMPLETED`|`FAILED`, 6 subscores, `metrics_json`, `comparison_snapshot_url`).
13. **`notifications`** — Persisted alerts (`recipient_user_id`, `recipient_role`, `type`, `category`, `event_key`, `is_read`).
14. **`user_notification_devices`** — Registered polling/device tokens (`user_id`, `auth_token_hash`, `device_token` `UNI`, `platform`, `is_active`).
15. **`adavus`** — Guided Adavu syllabus (`sequence_order` `UNI`, `slug` `UNI`, `name`, `reference_id` FK -> `reference_videos.id`, `min_stars_to_unlock`, `is_active`, `activation_status`).
16. **`adavu_steps`** — Ordered Adavu learning steps (`adavu_id` FK -> `adavus.id`, `step_number`, `sollukattu`, `ref_start_sec`, `ref_end_sec`, `UNIQUE(adavu_id, step_number)`).
17. **`adavu_evaluation_criteria`** — Teacher-approved criteria (`adavu_id`, `criterion_key`, `min_value`, `max_value`, `weight`, `positive_feedback`, `corrective_feedback`, `approval_status` = `PENDING`|`APPROVED`|`ARCHIVED`, `UNIQUE(adavu_id, criterion_key)`).
18. **`student_adavu_progress`** — Monotonic student stars (`student_id`, `adavu_id`, `best_stars`, `latest_stars`, `attempts_count`, `mastered_at`, `UNIQUE(student_id, adavu_id)`).
19. **`adavu_practice_attempts`** — Practice attempts independent of homework (`student_id`, `adavu_id`, `reference_id`, `attempt_number`, `assessment_status`, `stars_awarded`, `detection_confidence`, `confidence_status`, `unlocked_next_adavu`).
20. **`adavu_attempt_criteria_results`** — Per-criterion evaluation feedback log (`attempt_id` FK -> `adavu_practice_attempts.id`, `criterion_id` FK, `meets_criterion`, `detection_status`, `feedback_type`, `feedback_comment`, `suggested_next_action`).
