# Backend Performance & Bounded Load Testing Guide (`PERF-001`..`PERF-016`)

## 1. Execution Safeguards (`testing/tests/performance/load-performance.test.js`)
- Powered by **`autocannon`** strictly targeting local isolated endpoints (`127.0.0.1:8090`, `5174`, `8091`) against `nritya_hub_test`.
- Enforces `assertIsolatedEnvironment()`, short 2-second bounded bursts, concurrency `1..6`, bounded request rate (`overallRate: 40`, `20` for Python AI `/analysis/101`) to avoid Windows ephemeral port exhaustion (`WSAEADDRINUSE 10048`), and `bailout: 25` auto-stop thresholds.
- Results automatically saved to `testing/reports/performance/performance-metrics.json` and exported to Excel sheet `Performance Testing`.

## 2. Observed Results Summary (`16/16 PASSED`, `thresholdPassed=true` for all 16)
| ID | Endpoint / Scenario | Conns | Reqs | Avg (ms) | p95 (ms) | p99 (ms) | Max Target (ms) | RPS | Result |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|
| `PERF-001` | AI `/health` | 1 | 80 | 0.08 | 1 | 1 | 500 | 40 | PASS |
| `PERF-002` | Web Vite `/` | 1 | 80 | 1.51 | 5 | 6 | 500 | 40 | PASS |
| `PERF-003` | `auth/signup.php` (403 policy) | 1 | 78 | 14.58 | 30 | 32 | 500 | 39 | PASS |
| `PERF-004` | `profile/fetch_profile.php` | 1 | 73 | 15.23 | 31 | 32 | 800 | 36.5 | PASS |
| `PERF-005` | `batches/list_batches.php` | 3 | 80 | 7.97 | 24 | 27 | 1000 | 40 | PASS |
| `PERF-006` | `references/list_references.php` | 5 | 80 | 3.34 | 10 | 12 | 1200 | 40 | PASS |
| `PERF-007` | Reference filter `category=Tatta Adavu` | 4 | 80 | 5.97 | 24 | 30 | 1000 | 40 | PASS |
| `PERF-008` | `users/list_users.php?q=QA` | 4 | 80 | 3.05 | 10 | 12 | 1000 | 40 | PASS |
| `PERF-009` | `homework/list_homework.php` | 4 | 80 | 6.08 | 21 | 24 | 1000 | 40 | PASS |
| `PERF-010` | `homework/list_submissions.php` | 4 | 80 | 3.81 | 14 | 17 | 1200 | 40 | PASS |
| `PERF-011` | `fees/list_fees.php` | 3 | 80 | 3.91 | 15 | 19 | 1200 | 40 | PASS |
| `PERF-012` | `admin/dashboard_stats.php` | 3 | 80 | 7.94 | 27 | 30 | 1500 | 40 | PASS |
| `PERF-013` | `adavus/list_adavus.php` | 4 | 80 | 6.62 | 24 | 26 | 1000 | 40 | PASS |
| `PERF-014` | `notifications/unread_count.php` | 6 | 80 | 6.81 | 23 | 29 | 1000 | 40 | PASS |
| `PERF-015` | AI `/analysis/101` | 2 | 40 | 2.47 | 8 | 10 | 800 | 20 | PASS |
| `PERF-016` | Post-load health recovery | 1 | 78 | 13.26 | 30 | 32 | 800 | 39 | PASS |

Peak Node harness RSS memory stayed bounded at `~88.8–108.3 MB` with `0%` unexpected transport errors across all scenarios.
