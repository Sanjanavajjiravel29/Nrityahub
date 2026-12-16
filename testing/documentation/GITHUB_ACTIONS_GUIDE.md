# GitHub Actions CI/CD Workflows Guide

Nine validated modular GitHub Actions workflow files live under `.github/workflows/`:

| Workflow File | Trigger Events | Scope & Artifacts |
|---|---|---|
| `smoke-tests.yml` | `push`, `pull_request`, `workflow_dispatch` | Rapid preflight + `npm run verify:coverage` + API/DB smoke gate |
| `web-selenium-tests.yml` | `push`, `pull_request`, `workflow_dispatch` | Headless browser Selenium Web (`84`) & Accessibility (`18`), uploads screenshots |
| `android-appium-tests.yml` | `workflow_dispatch`, scheduled (`ubuntu-latest` / KVM macOS/Linux) | Gradle `assembleDebug`, API level 34 emulator (`reactivecircus/android-emulator-runner`), Appium UiAutomator2 + ADB logcat |
| `backend-api-tests.yml` | `push`, `pull_request`, `workflow_dispatch` | MySQL 8 service container, PHP 8.2 server, `test:api` (`76`) + `test:auth` (`24`) + `test:validation` (`34`) |
| `database-integration-tests.yml` | `push`, `pull_request`, `workflow_dispatch` | Isolated `nritya_hub_test`, `test:database` (`28`) + `test:integration` (`32`) |
| `security-assessment.yml` | `push` (main/develop), weekly `schedule`, `workflow_dispatch` | `npm audit`, static PHP/JS/Kotlin scanner, uploads sanitized security findings JSON |
| `performance-tests.yml` | Weekly `schedule`, `workflow_dispatch` | Bounded local `autocannon` tests (`16`) against isolated service; avoids running heavy load on every push |
| `full-regression-tests.yml` | `workflow_dispatch`, nightly `schedule`, release tags | Coordinates all suites, guarantees report generation even on failures (`if: always()`), uploads Excel/HTML/JUnit |
| `consolidated-report.yml` | `workflow_run` / `workflow_dispatch` | Merges evidence and rebuilds `MASTER_SOFTWARE_TEST_REPORT.xlsx` & `reports/html/index.html` |

## Required GitHub Repository Secrets (Isolated CI Environments Only)
- `TEST_DB_HOST`, `TEST_DB_PORT`, `TEST_DB_NAME`, `TEST_DB_USER`, `TEST_DB_PASSWORD`
- `TEST_USER_EMAIL`, `TEST_USER_PASSWORD`, `TEST_ADMIN_EMAIL`, `TEST_ADMIN_PASSWORD`

Every workflow restricts `permissions: contents: read`, uses synthetic CI accounts, and NEVER pushes or deploys to production automatically. All 9 workflow YAML files passed structural syntax validation via `yaml.parse`.
