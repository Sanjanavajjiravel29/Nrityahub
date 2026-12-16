# Defensive Security Assessment Report (`SEC-001`..`SEC-028`)

## 1. Scope & Methodology
Non-destructive static source inspection, configuration audit, dependency scanning (`npm audit`), and isolated functional security checks conducted across PHP backend (`nrityahub_backend`), React Web (`web-app`), and Android Kotlin (`app`).

Tool availability observed on host (`SEC-023`):
- `npm audit` executed live on both `testing/` (`0` advisories) and `web-app/` (`0` advisories).
- Semgrep and Composer CLI were absent on the local Windows host (`Semgrep installed=false, Composer installed=false`); static inspection executed via custom AST/regex security scanner (`SEC-001`..`SEC-028`).

## 2. Confirmed Application Findings (Action Required)

| Finding ID | Test ID | Component & File | Severity | Confirmed Evidence & Potential Impact | Recommended Remediation | Verification Status |
|---|---|---|---|---|---|---|
| `FND-SEC-001` | `SEC-005` | `nrityahub_backend/signup.php` | **High** | Legacy root `signup.php` remains active alongside disabled `auth/signup.php` (`HTTP 200`), allowing unauthenticated self-registration as a student bypassing academy admin onboarding. | Disable/remove root `signup.php` (return HTTP `403`, matching `auth/signup.php`). | Confirmed Finding (**Failing QA Gate**) |
| `FND-SEC-002` | `SEC-006` | `nrityahub_backend/users/update_user.php` | **High** | Allows non-admin caller updating own ID (`$authUser["id"] === $userId`) without locking `$role`, `$status`, or `$monthly_salary` to admin only (vertical privilege escalation risk). | Force `$role`, `$status`, `$monthly_salary` to retain existing DB values whenever `$authUser["role"] !== "admin"`. | Confirmed Finding (**Failing QA Gate**) |
| `FND-SEC-003` | `SEC-007` | `nrityahub_backend/config/config.php` | **Medium** | Connects as MySQL `root` with empty password (`$username = "root"; $password = "";`) — local XAMPP development baseline. | Provision least-privilege `nrityahub_app` DB account scoped strictly to `nritya_hub` with env secrets before production deployment. | Confirmed (Dev Baseline) |
| `FND-SEC-004` | `SEC-008` | `nrityahub_backend/config/helpers.php` | **Medium** | Emits global wildcard CORS `Access-Control-Allow-Origin: *`. | Restrict allowed CORS origins to deployed academy web origin(s) in production. | Confirmed Finding |
| `FND-SEC-005` | `SEC-009` | `app/src/main/AndroidManifest.xml` | **Medium** | Enables `android:allowBackup="true"` and `android:usesCleartextTraffic="true"`. | Restrict cleartext HTTP exclusively to debug builds via `network_security_config.xml` and set `android:allowBackup="false"` for release APKs. | Confirmed (LAN Dev Trade-off) |

## 3. Verified Secure Controls (`26/28 PASSED`)
- Salted `password_hash` / `password_verify` bcrypt usage (`SEC-001`).
- Bearer tokens hashed via SHA-256 (`auth_tokens.token_hash`), generated via `random_bytes(32)` CSPRNG (`SEC-002`, `SEC-003`).
- Prepared SQL statements across core auth, references, homework, and Adavus (`SEC-004`).
- Android `EncryptedSharedPreferences` (`AES256_SIV` / `AES256_GCM`) + legacy plaintext purge (`SEC-012`), OkHttp `Authorization`/`Cookie` redaction (`SEC-013`).
- Randomized `random_bytes(8)` upload filenames + video allowlist + integer ID stream lookups (`SEC-017`..`SEC-019`).
- AI microservice bound strictly to `127.0.0.1` (`SEC-028`); Adavu awards blocked unless criteria are `APPROVED` (`SEC-024`); draft reviews/AI hidden from students (`SEC-025`).
- Zero npm dependency advisories (`SEC-021`, `SEC-022`).
