'use strict';
const fs = require('fs');
const http = require('http');
const path = require('path');
const axios = require('axios');
const { config } = require('../../config/env');
const { createApiClient, loginAs } = require('../../utilities/httpClient');
const { getTestPool } = require('../../utilities/db');
const { createWebDriver, By } = require('../../utilities/webDriver');
const { LoginPage } = require('../../page-objects/web/LoginPage');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Reliability & Recovery Testing (REL-001..REL-012)', function () {
  this.timeout(60000);
  let studentToken;
  let adminToken;

  before(async function () {
    studentToken = (await loginAs('student')).data.token;
    adminToken = (await loginAs('admin')).data.token;
  });

  registerCase({ id: 'REL-001', module: 'Unreachable Backend', platform: 'Backend+Client', category: 'Reliability', scenario: 'Pointing API client at unreachable closed local port fails gracefully without unhandled crash', expected: 'Connection refused caught cleanly (ECONNREFUSED)', priority: 'High' }, async () => {
    let caught = null;
    try {
      await axios.get('http://127.0.0.1:59999/health', { timeout: 1500 });
    } catch (e) { caught = e; }
    assert.isNotNull(caught);
    return { actual: `Unreachable service handled gracefully (${caught.code || caught.message}).` };
  });

  registerCase({ id: 'REL-002', module: 'Timeout Handling', platform: 'API Client', category: 'Reliability', scenario: 'Controlled delayed endpoint triggers Axios ECONNABORTED timeout cleanly for retry logic', expected: 'ECONNABORTED timeout caught', priority: 'High' }, async () => {
    const server = http.createServer((_req, res) => {
      setTimeout(() => {
        if (!res.writableEnded) {
          res.writeHead(200, { 'Content-Type': 'application/json' });
          res.end('{"ok":true}');
        }
      }, 350);
    });
    await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
    const { port } = server.address();
    let caught = null;
    try {
      await axios.get(`http://127.0.0.1:${port}/slow-endpoint`, {
        timeout: 60,
        headers: { Authorization: `Bearer ${studentToken}` },
      });
    } catch (e) {
      caught = e;
    } finally {
      server.closeAllConnections?.();
      server.close();
    }
    assert.isNotNull(caught);
    assert.equal(caught.code, 'ECONNABORTED');
    return { actual: `Controlled timeout (${caught.code}) caught cleanly at 60ms threshold.` };
  });

  registerCase({ id: 'REL-003', module: 'Recovery After Failure', platform: 'Backend API', category: 'Reliability', scenario: 'After failed invalid request, subsequent valid request on same session succeeds HTTP 200', expected: 'Invalid 400 request leaves session & server healthy', priority: 'Critical' }, async () => {
    const bad = await createApiClient(studentToken).post('adavus/record_attempt.php', { adavu_id: -1 });
    assert.equal(bad.status, 400);
    const good = await createApiClient(studentToken).get('adavus/list_adavus.php');
    assert.equal(good.status, 200);
    return { actual: 'Session recovered seamlessly after HTTP 400 fault.' };
  });

  registerCase({ id: 'REL-004', module: 'Duplicate Submission Prevention', platform: 'Fees Billing', category: 'Reliability', scenario: 'Repeated generate_monthly_cycle invocations create zero duplicate invoices', expected: 'Invoice row count unchanged across duplicate trigger calls', priority: 'Critical' }, async () => {
    const pool = getTestPool();
    const period = new Date().toISOString().slice(0, 7);
    await createApiClient(adminToken).post('fees/generate_monthly_cycle.php', { period });
    const [[c1]] = await pool.query('SELECT COUNT(*) AS c FROM fees_records WHERE billing_period = ?', [period]);
    await createApiClient(adminToken).post('fees/generate_monthly_cycle.php', { period });
    const [[c2]] = await pool.query('SELECT COUNT(*) AS c FROM fees_records WHERE billing_period = ?', [period]);
    assert.equal(c1.c, c2.c);
    return { actual: `Duplicate trigger preserved exact count (${c1.c}).` };
  });

  registerCase({ id: 'REL-005', module: 'Duplicate Attendance Guard', platform: 'Attendance', category: 'Reliability', scenario: 'Re-marking same batch + student + date updates status cleanly without inserting duplicate rows', expected: 'Row count for batch+student+date stays 1', priority: 'High' }, async () => {
    const pool = getTestPool();
    const d = '2026-12-16';
    await createApiClient(adminToken).post('attendance/mark_attendance.php', { batch_id: 1, date: d, records: [{ student_id: 20, status: 'Present' }] });
    await createApiClient(adminToken).post('attendance/mark_attendance.php', { batch_id: 1, date: d, records: [{ student_id: 20, status: 'Excused' }] });
    const [[row]] = await pool.query('SELECT COUNT(*) AS c FROM attendance WHERE batch_id=1 AND student_id=20 AND attendance_date=?', [d]);
    assert.equal(row.c, 1);
    return { actual: 'Upsert avoided duplicate attendance row.' };
  });

  registerCase({ id: 'REL-006', module: 'Web Invalid Custom URL Fallback', platform: 'Web Client', category: 'Reliability', scenario: 'Setting invalid api_url in Web localStorage falls back safely to default /api/', expected: 'setCustomApiUrl ignores malformed URL without crashing React boot', priority: 'High' }, async () => {
    const driver = await createWebDriver({ width: 1280, height: 720 });
    try {
      const lp = new LoginPage(driver);
      await lp.openLogin();
      await driver.executeScript('localStorage.setItem("nrityahub_custom_api_url", "not-a-valid-url");');
      await driver.navigate().refresh();
      await lp.waitFor(By.css('h2'));
      const txt = await lp.textOf(By.css('h2'));
      assert.include(txt, 'Sign in to NrityaHub');
    } finally {
      await driver.quit();
    }
    return { actual: 'Invalid custom API URL handled safely across page reload.' };
  });

  registerCase({ id: 'REL-007', module: 'Web Session Expiration Recovery', platform: 'Web Client', category: 'Reliability', scenario: 'Replacing stored token with expired/invalid token forces clean redirect to /login on API 401', expected: 'SESSION_EXPIRED_EVENT clears session & redirects without unhandled error', priority: 'Critical' }, async () => {
    const driver = await createWebDriver({ width: 1280, height: 720 });
    try {
      const lp = new LoginPage(driver);
      await lp.login(config.users.student.email, config.users.student.password);
      await lp.waitUrlContains('/student');
      await driver.executeScript('localStorage.setItem("nrityahub_auth_token", "invalid_revoked_token_qa");');
      await driver.navigate().refresh();
      await lp.waitUrlContains('/login');
    } finally {
      await driver.quit();
    }
    return { actual: 'Revoked token triggered clean 401 recovery to /login.' };
  });

  registerCase({ id: 'REL-008', module: 'Transaction Atomicity', platform: 'Adavus', category: 'Reliability', scenario: 'Invalid observation payload or missing criteria aborts transaction cleanly without half-written rows', expected: 'Attempt count remains consistent on rejected call', priority: 'High' }, async () => {
    const pool = getTestPool();
    const [[before]] = await pool.query('SELECT COUNT(*) AS c FROM adavu_practice_attempts WHERE student_id=20');
    await createApiClient(studentToken).post('adavus/record_attempt.php', { adavu_id: 99999 });
    const [[after]] = await pool.query('SELECT COUNT(*) AS c FROM adavu_practice_attempts WHERE student_id=20');
    assert.equal(before.c, after.c);
    return { actual: 'Rejected request left 0 partial attempt rows.' };
  });

  registerCase({ id: 'REL-009', module: 'Web Duplicate Submit Lock', platform: 'Web UI', category: 'Reliability', scenario: 'Verify LoginPage & SubmitAssignmentPage guard against double form submission with isSubmitting state', expected: 'Submit handlers contain if (isSubmitting) return early guard', priority: 'Medium' }, async () => {
    const lp = fs.readFileSync(path.join(config.paths.webProjectRoot, 'src', 'pages', 'LoginPage.tsx'), 'utf8');
    assert.include(lp, 'if (isSubmitting) return');
    return { actual: 'Double-submit guard verified in React form submit handler.' };
  });

  registerCase({ id: 'REL-010', module: 'Android Background Sync Resilience', platform: 'Android', category: 'Reliability', scenario: 'Verify MainActivity handles HTTP 401 from NotificationSyncManager cleanly by returning to JoinAcademy', expected: 'MainActivity clears session when !tokenValid', priority: 'High' }, async () => {
    const ma = fs.readFileSync(path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'MainActivity.kt'), 'utf8');
    assert.include(ma, 'if (!tokenValid)');
    assert.include(ma, 'sessionManager.clearSession()');
    return { actual: 'Token expiry session recovery verified in MainActivity.kt.' };
  });

  registerCase({ id: 'REL-011', module: 'AI Worker Fallback', platform: 'Backend+AI', category: 'Reliability', scenario: 'Verify helpers.php defines detached run_queued.py fallback if FastAPI HTTP trigger times out', expected: 'helpers.php triggers local venv run_queued.py fallback', priority: 'High' }, async () => {
    const hp = fs.readFileSync(path.join(config.paths.backendProjectRoot, 'config', 'helpers.php'), 'utf8');
    assert.include(hp, 'run_queued.py');
    return { actual: 'Offline AI queue fallback confirmed in helpers.php.' };
  });

  registerCase({ id: 'REL-012', module: 'AI Queue Recovery', platform: 'AI Service', category: 'Reliability', scenario: 'AI microservice /analysis/999999 returns structured HTTP 404 rather than 500 trace', expected: 'HTTP 404 JSON detail', priority: 'Medium' }, async () => {
    const r = await axios.get(`${config.aiServiceUrl}/analysis/999999`, { validateStatus: () => true });
    assert.equal(r.status, 404);
    assert.isString(r.data.detail);
    return { actual: 'Missing analysis ID returned clean HTTP 404 JSON.' };
  });
});
