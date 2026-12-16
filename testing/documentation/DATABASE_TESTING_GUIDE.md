# Database Testing Guide (`DB-001`..`DB-028`)

## 1. Test Database Isolation
- Client library: **`mysql2/promise`** (`testing/utilities/db.js`).
- Target database: **`nritya_hub_test`** (never `nritya_hub`; guarded by `assertIsolatedEnvironment()`).
- Provisioned cleanly by `npm run setup` via `SHOW CREATE TABLE` cloning across all **20 InnoDB tables** (`0` production records copied).

## 2. Validated Schema & Integrity Coverage (`28/28 PASSED`)
| Range | Focus Area | Key Assertions Verified |
|---|---|---|
| `DB-001`..`DB-005` | Connectivity & Schema Metadata | Pool connects to `nritya_hub_test`; all 20 tables present, `ENGINE=InnoDB`, primary keys on every table, foreign keys on `auth_tokens` and Adavu hierarchy |
| `DB-006`..`DB-011` | Constraints & Defaults | `UNIQUE` violations (`ER_DUP_ENTRY`) on duplicate `users.email`, `users.username`, `adavus.sequence_order`, `ai_movement_analyses.submission_id`; `NOT NULL` enforcement on `batches.batch_name`; default column values |
| `DB-012`..`DB-015` | Referential Integrity & Transactions | Foreign key rejects orphan `adavu_steps.adavu_id`; cascade delete removes child `auth_tokens`; InnoDB explicit `COMMIT` persists and `ROLLBACK` cleanly reverts uncommitted inserts |
| `DB-016`..`DB-020` | Types, Enums & UTF-8mb4 | Seeded persona counts; `attendance.status` `ENUM('Present','Absent','Excused')`; `fees_records` integer INR arithmetic (`base_amount`); UTF-8 `₹` & Tamil script round-trip (`பயிற்சி ₹2,400`); auto `created_at` |
| `DB-021`..`DB-028` | Domain Consistency & Clean Isolation | Homework joins; AI subscores strictly in `[0, 100]`; active Adavus linked to valid `reference_id` and `>= 1` `APPROVED` criterion; `student_adavu_progress.best_stars` in `0..5`; `UNCERTAIN` attempts store `NULL` stars; Adavu attempts isolated from `homework_submissions`; `nritya_hub` production DB untouched |

## 3. Running Database Tests Standalone
```powershell
cd "c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub\testing"
npm run test:database
```
