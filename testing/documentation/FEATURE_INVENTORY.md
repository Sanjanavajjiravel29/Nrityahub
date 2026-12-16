# Feature Inventory — NrityaHub Web, Android & Backend

| Module ID | Feature / Module | User Roles | Web Route | Android Screen (`Screen`) | Backend Endpoints |
|---|---|---|---|---|---|
| `M01` | Authentication & Session | All | `/login` | `JoinAcademy`, `Splash` | `auth/login.php`, `auth/logout.php`, `auth/resetpasswd.php`, `auth/signup.php`, `auth/forgotpasswd.php` |
| `M02` | User Profile & Avatar | All | `/profile` | Dashboard Profile Sheets | `profile/fetch_profile.php`, `profile/edit_profile.php` |
| `M03` | Student Dashboard & Schedule | Student | `/student`, `/student/schedule` | `StudentHome`, `ClassSchedule` | `profile/fetch_profile.php`, `attendance/get_student_attendance.php`, `fees/list_fees.php`, `homework/list_homework.php` |
| `M04` | Student Practice & Homework Submission | Student | `/student/practice`, `/student/submit/:homeworkId?` | `PracticeLibrary`, `SubmitAssignment` | `homework/list_homework.php`, `homework/submit_homework.php`, `homework/list_submissions.php`, `homework/get_submission.php` |
| `M05` | Guided Adavu Learning Path | Student / Staff | Via Backend API | `AdavuPath`, `AdavuDetail` | `adavus/list_adavus.php`, `get_adavu_detail.php`, `get_adavu_criteria.php`, `record_attempt.php`, `list_attempts.php`, `save_*` |
| `M06` | Student Progress, Attendance, Fees, Events | Student | `/student/progress`, `/student/attendance`, `/student/fees`, `/student/events` | `MyProgress`, `AttendanceHistory`, `FeesInvoices`, `EventsAnnouncements` | `attendance/get_student_attendance.php`, `fees/list_fees.php`, `announcements/list_announcements.php` |
| `M07` | Reference Video Library & Streaming | Student, Instructor, Admin | `/references` | `ReferenceLibrary` | `references/list_references.php`, `get_reference.php`, `upload_reference.php`, `update_reference.php`, `delete_reference.php`, `stream_reference.php` |
| `M08` | Instructor Batch Roster & Homework | Instructor | `/instructor`, `/instructor/batches`, `/instructor/students/:id` | `InstructorDashboard`, `BatchStudentRoster`, `StudentDetail`, `InstructorProfile` | `batches/list_batches.php`, `get_batch.php`, `homework/create_homework.php`, `users/get_user.php` |
| `M09` | Attendance Marking | Instructor, Admin | `/attendance` | `MarkAttendance` | `attendance/get_batch_attendance.php`, `attendance/mark_attendance.php` |
| `M10` | Practice Review & AI Coach | Instructor, Admin, Student (view approved) | `/reviews/:submissionId?`, `/ai-assistant` | `ReviewPractice` | `homework/list_submissions.php`, `get_submission.php`, `review_submission.php`, `get_ai_analysis.php`, `retry_ai_analysis.php` |
| `M11` | Admin Overview, Batches & Users | Admin | `/admin`, `/admin/batches` | `AdministratorDashboard`, `ManageBatches`, `AdministratorProfile` | `admin/dashboard_stats.php`, `users/*`, `batches/*` |
| `M12` | Admin Fees, Payroll, Programs & Timetable | Admin | `/admin/fees`, `/admin/programs`, `/admin/timetable` | `FeeManagement`, `AdminPrograms`, `AdminTimetable` | `fees/*`, `announcements/*`, `batches/*` |
| `M13` | Notifications & Device Sync | All | `/notifications` | `Notifications` | `notifications/list_notifications.php`, `mark_read.php`, `mark_all_read.php`, `unread_count.php`, `register_device.php` |
