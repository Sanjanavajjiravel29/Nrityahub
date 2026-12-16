# NrityaHub Full-Stack Quality Assurance & CI/CD Automation Framework

A centralized, production-isolated **Node.js + JavaScript** software testing framework covering the **NrityaHub Bharatanatyam Dance Academy** full-stack ecosystem:
- **Web Application:** React 19 + TypeScript + Vite (`Nrityahub Web/web-app`)
- **Android Application:** Kotlin + Jetpack Compose + CameraX + Retrofit (`Nritahub`)
- **Backend REST API:** Procedural PHP 8.2 + mysqli (`nrityahub_backend`, 54 active endpoints)
- **Database:** MySQL 8 / MariaDB (`nritya_hub`, 20 InnoDB relational tables)
- **AI Movement Microservice:** Python FastAPI + MediaPipe `pose_landmarker_full.task` + FastDTW + OpenCV

---

## 1. Testing Framework Architecture

```text
Nritahub/
├── testing/
│   ├── config/                 # Isolated env loader, httpd-test.conf, local EdgeDriver
│   ├── fixtures/               # Synthetic binary generators (PNG, MP4, invalid TXT)
│   ├── test-data/              # Deterministic synthetic QA personas & payloads
│   ├── page-objects/           # Selenium POM (Web) + UiAutomator2 selectors (Android)
│   ├── tests/                  # 450 unique automated test cases across 12 suites
│   ├── utilities/              # DB pool, masked HTTP client, evidence recorder, drivers
│   ├── scripts/                # Setup, seed, preflight, server manager, Excel/HTML builders
│   ├── reports/                # Excel workbook, Mochawesome HTML, JUnit XML, PNGs, JSON
│   ├── documentation/          # Phase 1–24 technical & viva documentation
│   ├── .env.example            # Safe isolated configuration template
│   ├── .mocharc.json           # Mocha timeout & reporter defaults
│   └── wdio.conf.js            # WebdriverIO / Appium UiAutomator2 configuration
└── .github/workflows/          # 9 GitHub Actions CI pipelines
```

### Strict Environment Isolation Safeguards
1. `testing/config/env.js` runs `assertIsolatedEnvironment()` before any setup, seed, server launch, or test:
   - Stops immediately if `TEST_DB_NAME` is empty or equals `nritya_hub`.
   - Stops immediately if `API_BASE_URL` or `WEB_BASE_URL` points outside `127.0.0.1` / `localhost`.
2. Isolated ports and storage:
   - **Database:** `nritya_hub_test` (structure cloned with 0 production rows; seeded cleanly with synthetic QA accounts).
   - **Apache + PHP Sandbox:** `http://127.0.0.1:8090/nrityahub_backend/` serving `testing/.sandbox-backend` with `config/config.php` rewritten solely inside the sandbox.
   - **Web Vite Server:** `http://127.0.0.1:5174` proxied directly to isolated `:8090` and `:8091`.
   - **AI FastAPI Service:** `http://127.0.0.1:8091` connected exclusively to `nritya_hub_test`.

---

## 2. Installation Prerequisites

| Requirement | Verified Tool / Version | Notes |
|---|---|---|
| **Node.js & npm** | Node 20+ / npm 10+ | Installs `testing/package-lock.json` reproducibly (`npm ci`) |
| **Java JDK** | OpenJDK 17+ (`JAVA_HOME`) | Required by Gradle & Appium UiAutomator2 |
| **Android SDK & ADB** | Android SDK `compileSdk=36` | Required to build `app-debug.apk` & drive emulator/device |
| **XAMPP (Apache + MySQL + PHP 8.2)** | `C:\xampp` (or CI MySQL/PHP) | Runs isolated MySQL (`3306`) & isolated Apache (`8090`) |
| **Python 3.11+ venv** | `nrityahub_backend/ai_service/.venv` | Runs MediaPipe/FastDTW unit checks & Uvicorn on `:8091` |
| **Browser + Driver** | Microsoft Edge + `msedgedriver.exe` (or Chrome) | Stored locally in `testing/config/drivers/msedgedriver.exe` |

---

## 3. Environment Setup

```powershell
cd "c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub\testing"
copy .env.example .env
npm ci
node fixtures/generate-fixtures.js
npm run preflight
npm run setup
npm run seed
```

- `npm run setup`: Clones all 20 table schemas from `nritya_hub` into `nritya_hub_test` (0 production rows), mirrors PHP backend into `.sandbox-backend`, and generates `config/httpd-test.conf`.
- `npm run seed`: Populates isolated synthetic accounts (`Admin`, `Instructor`, `Student 1`, `Student 2`, `Inactive`), batches, reference videos, homework, submissions, AI row `#101`, attendance, fees, announcements, notifications, and Guided Adavu steps/criteria.
- `npm run preflight`: Checks Node, MySQL connectivity, PHP, Edge/Chrome, Driver, Android APK, ADB attached devices, Appium/UiAutomator2, and AI venv.

---

## 4. Starting the Backend, Web & Appium Services

Notice that **`npm run test:all`** and **`npm run test:<suite>`** automatically start and tear down isolated Apache (`8090`), Vite (`5174`), and FastAPI AI (`8091`) around test execution (`scripts/manage-servers.js`). You can also manage them manually:

```powershell
# Start isolated Apache (8090), Web Vite (5174), and AI Uvicorn (8091)
node scripts/manage-servers.js start

# Check status or stop all isolated servers cleanly
node scripts/manage-servers.js stop
```

### Building & Launching Android + Appium
```powershell
# 1. Build Android Debug APK
cd "c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub"
.\gradlew.bat assembleDebug

# 2. Verify emulator / physical USB-debugging device
adb devices

# 3. Start Appium server manually if debugging interactively
cd testing
npx appium --base-path /
```

---

## 5. Executing Test Suites

| Command | Scope | Count |
|---|---|---:|
| `npm run verify:coverage` | Verifies >= 400 unique IDs & zero duplicates | 450 |
| `npm run test:smoke` | Quick end-to-end health & auth sanity check | 3 |
| `npm run test:web` | Selenium WebDriver (Chrome/Edge) functional suite | 84 |
| `npm run test:android` | APK + Appium UiAutomator2 Android suite | 84 |
| `npm run test:api` | PHP REST API functional & negative suite | 76 |
| `npm run test:database` | MySQL2 schema, FK, constraint, transaction tests | 28 |
| `npm run test:integration` | Cross-platform Web <-> API <-> DB <-> Android parity | 32 |
| `npm run test:validation` | Input boundary, Tamil UTF-8, email & file limits | 34 |
| `npm run test:auth` | Auth tokens, RBAC boundaries & credential hygiene | 24 |
| `npm run test:security` | Static AST/regex audit, secret scan & `npm audit` | 28 |
| `npm run test:performance` | Bounded `autocannon` load & latency thresholds | 16 |
| `npm run test:accessibility` | 6 viewports + `axe-core` + Compose tokens | 18 |
| `npm run test:reliability` | Timeout, unreachable host, double-submit, recovery | 12 |
| `npm run test:ai` | MediaPipe geometry, FastDTW & UNCERTAIN handling | 14 |
| `npm run test:all` | Full orchestrated regression + report generation | 450 |
| `npm run test:failed` | Reruns only tests failed in previous run | Dynamic |
| `npm run cleanup` | Truncates `nritya_hub_test` & sandbox uploads | - |

---

## 6. Generating & Viewing Reports

```powershell
npm run report         # Regenerates HTML + JUnit + JSON + Excel from collected evidence
npm run report:excel   # Rebuilds MASTER_SOFTWARE_TEST_REPORT.xlsx (21 worksheets)
npm run report:html    # Rebuilds reports/html/index.html & reports/junit/test-results.xml
```

- **Master Excel Workbook (21 sheets):** `testing/reports/excel/MASTER_SOFTWARE_TEST_REPORT.xlsx` — open in Microsoft Excel or LibreOffice Calc; includes formula-driven Executive Dashboard (`COUNTIF`, `AVERAGE`), color-coded status cells (`PASSED`, `FAILED`, `BLOCKED`), embedded Bar Chart summary, hyperlinks to screenshots/evidence, Defect Register, Security Assessment, Performance metrics, and Traceability.
- **Interactive HTML Report:** `testing/reports/html/index.html` — open directly in any web browser for filterable suite/test drilldown with failure stack traces.
- **CI JUnit Report:** `testing/reports/junit/test-results.xml`
- **Selenium Screenshots:** `testing/reports/screenshots/web/` (`WEB-001` through `WEB-072`)

---

## 7. GitHub Actions CI/CD Workflows

Nine modular workflow definitions reside in `.github/workflows/`:
- `smoke-tests.yml`, `web-selenium-tests.yml`, `android-appium-tests.yml`, `backend-api-tests.yml`, `database-integration-tests.yml`, `security-assessment.yml`, `performance-tests.yml`, `full-regression-tests.yml`, `consolidated-report.yml`.
See `documentation/GITHUB_ACTIONS_GUIDE.md` for trigger strategies, runner acceleration requirements, and GitHub Secrets mapping.

---

## 8. Troubleshooting Common Failures

1. **`EdgeDriver version mismatch / session not created`:** Verify Edge version matches `testing/config/drivers/msedgedriver.exe --version`; download matching `edgedriver_win64.zip` from Microsoft Edge WebDriver Portal.
2. **MySQL WinError `10048` under load:** Ensure `load-performance.test.js` runs with bounded `overallRate` (avoiding thousands of unthrottled ephemeral `TIME_WAIT` sockets on localhost).
3. **`AND-004..AND-084` reported as `BLOCKED`:** Attach a physical Android device with USB Debugging or install Intel HAXM / Android Emulator Hypervisor Driver (`AEHD`) and create an AVD so `adb devices` lists a `device` target.
4. **Vite `--bypass-lock` or port conflict:** Stop stale Node/Apache processes with `node scripts/manage-servers.js stop` before manual restarts.
