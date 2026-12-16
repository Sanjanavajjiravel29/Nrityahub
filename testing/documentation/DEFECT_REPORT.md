# Automated Defect Report (`DEF-001`..`DEF-005`)

All 5 failures observed in the final full QA execution (`364 PASSED`, `5 FAILED`, `81 BLOCKED`) represent **confirmed genuine application defects** in existing backend PHP endpoints — zero failures came from unstable test scripts or environment setup errors. Application source files were **preserved unmodified** per QA safeguards.

| Defect ID | Related Test | Title | Module | Severity / Priority | Suspected File |
|---|---|---|---|---|---|
| `DEF-001` | `SEC-005` | Legacy unauthenticated root `signup.php` still active | Legacy Endpoint Exposure | **High / Critical** | `nrityahub_backend/signup.php` |
| `DEF-002` | `SEC-006` | `users/update_user.php` lacks server-side lock on non-admin self-role modification | Privilege Escalation Check | **High / Critical** | `nrityahub_backend/users/update_user.php` |
| `DEF-003` | `VAL-011` | Creating user with Tamil Unicode `full_name` produces truncated UTF-8 JSON body | Users Provisioning | **High / High** | `nrityahub_backend/users/create_user.php` (line 191) |
| `DEF-004` | `VAL-012` | Profile edit accepts malformed email (`invalid@@email`) with HTTP 200 | Profile Validation | **High / High** | `nrityahub_backend/profile/edit_profile.php` |
| `DEF-005` | `VAL-016` | Negative fee string `'-500'` silently stripped to `+500` (`₹500`) instead of HTTP 400 | Fee Validation | **High / High** | `nrityahub_backend/fees/create_fee.php` & `config/helpers.php` |

## Detailed Defect Specifications

### DEF-001 (`SEC-005`) — Legacy `signup.php` Exposure
- **Steps:** Request root `signup.php` or inspect PHP routes (`nrityahub_backend/signup.php`).
- **Expected:** Unauthenticated public self-registration disabled with HTTP `403` (matching `auth/signup.php`).
- **Actual:** `signup.php` remains active and returns HTTP `200`.
- **Recommended Correction:** Return HTTP `403` JSON error or remove legacy root `signup.php` completely.

### DEF-002 (`SEC-006`) — Privilege Escalation Risk in `users/update_user.php`
- **Steps:** Inspect / invoke `users/update_user.php` with non-admin caller updating their own `user_id` while sending `"role": "admin"`.
- **Expected:** Non-admin updates cannot alter `role`, `status`, `monthly_salary`, or `batch_id`.
- **Actual:** Line 41 binds `$role` from request input even when `$authUser["role"] !== "admin"`.
- **Recommended Correction:** Lock `$role`, `$status`, `$monthlySalary`, and `$batchId` to existing DB column values whenever `$authUser["role"] !== "admin"`.

### DEF-003 (`VAL-011`) — Byte-Level `substr()` Breaks UTF-8 Tamil Initials
- **Steps:** Admin `POST users/create_user.php` with `full_name: "அருண் பாரதி"`.
- **Expected:** HTTP `201` with valid JSON payload containing `user.id`.
- **Actual:** `users/create_user.php:191` runs `substr($fullName, 0, 1)`, slicing a 3-byte Tamil character mid-sequence; `json_encode` fails on malformed UTF-8 so response body lacks valid JSON `user` object (`Cannot read properties of undefined`).
- **Recommended Correction:** Use `mb_substr($fullName, 0, 1, 'UTF-8')` and check `mb_strpos(..., 'UTF-8')`.

### DEF-004 (`VAL-012`) — Missing Email Validation in `profile/edit_profile.php`
- **Steps:** Authenticated user calls `POST profile/edit_profile.php` with `email: "invalid@@email"`.
- **Expected:** HTTP `400 Bad Request` rejecting malformed email format (matching `users/create_user.php`).
- **Actual:** Persisted without format check and returned HTTP `200 OK`.
- **Recommended Correction:** Add `if (!filter_var($email, FILTER_VALIDATE_EMAIL)) { respond(false, "Enter a valid email address.", 400); }`.

### DEF-005 (`VAL-016`) — Negative Amount Sign Stripping in `parseMoneyAmount()`
- **Steps:** Admin calls `POST fees/create_fee.php` with `amount: "-500"`.
- **Expected:** HTTP `400 Bad Request` rejecting negative monetary values.
- **Actual:** `helpers.php:parseMoneyAmount()` runs `preg_replace('/[^0-9]/', '', $raw)`, turning `"-500"` into positive `500` (`₹500`) and returning HTTP `201 Created`.
- **Recommended Correction:** Reject inputs containing leading `-` in `fees/create_fee.php` (`if (str_contains((string)$amount, '-')) respond(false, ..., 400)`).
