# Backend PHP API Testing Guide (`API-001`..`API-076`)

## 1. Scope & Architecture
All `76` REST API tests run directly via **Node.js + Axios + Mocha + Chai** against the isolated Apache/PHP sandbox (`http://127.0.0.1:8090/nrityahub_backend/`) connected strictly to `nritya_hub_test`. Sensitive headers (`Authorization: Bearer ...`) and passwords are automatically masked before saving JSON evidence (`testing/utilities/httpClient.js`).

## 2. Test Suites & Coverage (`76/76 PASSED`)
1. **Auth, Profile & User Provisioning (`tests/api/01-auth-profile-users.test.js`, `API-001`..`API-024`):**
   - Admin/Instructor/Student login (`POST auth/login.php`), username login support, GET HTTP 405 enforcement, inactive user HTTP 403 block, locked public `auth/signup.php` & `auth/forgotpasswd.php` (403), `auth/logout.php` token revocation (subsequent request HTTP 401), profile fetch + edit + multipart PNG upload, legacy `profile/add_profile.php` auth rejection (403), user CRUD (`create_user.php` 201, duplicate email 409, `get_user.php` 200 & 404, `update_user.php`, `resetpasswd.php` admin-only + token invalidation, `delete_user.php`), `admin/dashboard_stats.php` RBAC, missing/malformed Bearer HTTP 401.
2. **Batches, Attendance, Fees & Announcements (`tests/api/02-batches-attendance-fees-announcements.test.js`, `API-025`..`API-050`):**
   - Role-scoped `batches/list_batches.php`, batch roster retrieval & 404, Admin-only batch CRUD, `assign_student.php` & `remove_student.php`, attendance marking (`students` array) + UPSERT idempotency + percentage calculation + cross-student 403 block, `fees/list_fees.php` caller isolation & status filtering, `fees/create_fee.php` INR formatting (`₹`), `fees/update_fee_status.php`, idempotent `fees/generate_monthly_cycle.php`, announcement CRUD & Draft/Published visibility rules.
3. **References, Homework, Notifications & Guided Adavus (`tests/api/03-references-homework-notifications-adavus.test.js`, `API-051`..`API-076`):**
   - `ADMIN_COMMON` vs `INSTRUCTOR_BATCH` scoping, cross-batch 403 protection on `get_reference.php`, HTTP 206 byte-range streaming (`stream_reference.php`), MP4 multipart upload (`sample-reference.mp4`), Foundation/INSTRUCTOR_BATCH homework mismatch guard, MP4 submission (`submit_homework.php`), hidden draft reviews & AI scores (`get_submission.php`), review publish unlocking AI view (`review_submission.php` + `get_ai_analysis.php`), unread count + `mark_all_read.php` + device registration, sequential Adavu unlocking (`list_adavus.php`, `get_adavu_detail.php` 403 on locked Adavu 2, 3-star no-unlock, 5-star unlock, 0-star best-score preservation, teacher `save_adavu_steps.php` RBAC).

## 3. Running API Tests Standalone
```powershell
cd "c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub\testing"
npm run test:api
```
