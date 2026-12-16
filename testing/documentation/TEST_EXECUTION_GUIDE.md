# Test Execution Guide — NrityaHub QA Framework

## 1. Pre-Execution Checklist
1. Ensure **MySQL** (XAMPP port `3306`) is running and reachable with test credentials in `testing/.env`.
2. Ensure **Microsoft Edge** and `testing/config/drivers/msedgedriver.exe` (matching version `159.x` or current host Edge) are present.
3. Run preflight verification:
   ```powershell
   cd "c:\Users\SCAD LAB\AndroidStudioProjects\Nritahub\testing"
   npm run preflight
   ```
4. Verify minimum unique test count (`>= 400`, currently `450`):
   ```powershell
   npm run verify:coverage
   ```

## 2. Clean Test Database Provisioning & Synthetic Seeding
```powershell
npm run setup   # Creates nritya_hub_test (empty 20-table schema) + .sandbox-backend
npm run seed    # Inserts synthetic Admin(10), Instructor(11), Students(20,21), Inactive(29), etc.
```
*Production Safety:* `config/env.js` explicitly throws a fatal error if `TEST_DB_NAME === 'nritya_hub'` or non-local hostnames appear in `API_BASE_URL` / `WEB_BASE_URL`.

## 3. Running Individual Suites vs Full Regression
- Run a single suite (`run-suite.js` starts Apache `:8090`, Vite `:5174`, AI `:8091` cleanly around execution and stops them automatically):
  ```powershell
  npm run test:api
  npm run test:database
  npm run test:web
  npm run test:integration
  npm run test:validation
  npm run test:auth
  npm run test:security
  npm run test:performance
  npm run test:accessibility
  npm run test:reliability
  npm run test:ai
  npm run test:android
  ```
- Run the complete coordinated suite (`api` -> `database` -> `authentication` -> `validation` -> `ai` -> `reliability` -> `web` -> `accessibility` -> `integration` -> `security` -> `performance` -> `android`) and rebuild every report:
  ```powershell
  npm run test:all
  ```
  Notice `run-all.js` automatically re-seeds clean baseline rows prior to `web`, `integration`, and `performance` so earlier suite mutations never pollute subsequent UI checks.

## 4. Rerunning Failed Tests & Cleanup
```powershell
npm run test:failed   # Greps failed/defective IDs recorded in defect-register.json
npm run cleanup       # Truncates nritya_hub_test & sandbox temp upload files (preserves reports/)
```

## 5. Latest Observed Full Execution Output (`2026-12-16`)
- **Total Unique Cases:** `450`
- **Executed:** `369` (`364 PASSED`, `5 FAILED` [all confirmed real application defects])
- **Blocked:** `81` (`AND-004..AND-084` — absent ADB device/emulator hypervisor on host)
- **Overall Pass Rate (Executed):** `98.64%`
- **Execution Coverage Accounted:** `100%`
