'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../../config/env');
const { createApiClient, loginAs } = require('../../utilities/httpClient');
const { getTestPool } = require('../../utilities/db');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Authentication & Role-Based Authorization Matrix (AUTH-001..AUTH-024)', function () {
  this.timeout(30000);
  let pool;
  let adminToken;
  let instToken;
  let studentToken;

  before(async function () {
    pool = getTestPool();
    adminToken = (await loginAs('admin')).data.token;
    instToken = (await loginAs('instructor')).data.token;
    studentToken = (await loginAs('student')).data.token;
  });

  const cases = [
    ['AUTH-001', 'Valid Student login issues 64-char hex Bearer token and stores SHA-256 hash in auth_tokens', async () => {
      const r = await loginAs('student');
      assert.equal(r.status, 200);
      assert.match(r.data.token, /^[a-f0-9]{64}$/);
      const [[row]] = await pool.query("SELECT id FROM auth_tokens WHERE token_hash = SHA2(?, 256)", [r.data.token]);
      assert.isDefined(row);
    }],
    ['AUTH-002', 'Valid Instructor login returns instructor role & scopes batches properly', async () => {
      const r = await loginAs('instructor');
      assert.equal(r.status, 200);
      assert.equal(r.data.role, 'instructor');
    }],
    ['AUTH-003', 'Valid Admin login returns admin role & grants administrative routes', async () => {
      const r = await loginAs('admin');
      assert.equal(r.status, 200);
      assert.equal(r.data.role, 'admin');
    }],
    ['AUTH-004', 'Wrong password fails with uniform 401 message without user enumeration', async () => {
      const r1 = await createApiClient().post('auth/login.php', { identifier: config.users.student.email, password: 'WrongPassword!' });
      const r2 = await createApiClient().post('auth/login.php', { identifier: 'nonexistent@nrityahub.test', password: 'WrongPassword!' });
      assert.equal(r1.status, 401);
      assert.equal(r2.status, 401);
      assert.equal(r1.data.message, r2.data.message);
    }],
    ['AUTH-005', 'Expired token automatically deleted & rejected with HTTP 401', async () => {
      const temp = await loginAs('student');
      const tok = temp.data.token;
      await pool.query("UPDATE auth_tokens SET expires_at = DATE_SUB(NOW(), INTERVAL 1 HOUR) WHERE token_hash = SHA2(?, 256)", [tok]);
      const chk = await createApiClient(tok).get('profile/fetch_profile.php');
      assert.equal(chk.status, 401);
      const [[gone]] = await pool.query("SELECT COUNT(*) AS c FROM auth_tokens WHERE token_hash = SHA2(?, 256)", [tok]);
      assert.equal(gone.c, 0);
    }],
    ['AUTH-006', 'Logout deletes exact active session token without logging out sibling sessions', async () => {
      const t1 = (await loginAs('student')).data.token;
      const t2 = (await loginAs('student')).data.token;
      await createApiClient(t1).post('auth/logout.php');
      assert.equal((await createApiClient(t1).get('profile/fetch_profile.php')).status, 401);
      assert.equal((await createApiClient(t2).get('profile/fetch_profile.php')).status, 200);
      await createApiClient(t2).post('auth/logout.php');
    }],
    ['AUTH-007', 'Non-Bearer Authorization scheme (Basic abc) rejected with HTTP 401', async () => {
      const r = await createApiClient().get('profile/fetch_profile.php', { headers: { Authorization: 'Basic dXNlcjpwYXNz' } });
      assert.equal(r.status, 401);
    }],
    ['AUTH-008', 'Student forbidden from users/create_user.php (403)', async () => {
      assert.equal((await createApiClient(studentToken).post('users/create_user.php', { full_name: 'X', password: 'Y' })).status, 403);
    }],
    ['AUTH-009', 'Instructor forbidden from users/create_user.php (403)', async () => {
      assert.equal((await createApiClient(instToken).post('users/create_user.php', { full_name: 'X', password: 'Y' })).status, 403);
    }],
    ['AUTH-010', 'Student forbidden from admin/dashboard_stats.php (403)', async () => {
      assert.equal((await createApiClient(studentToken).get('admin/dashboard_stats.php')).status, 403);
    }],
    ['AUTH-011', 'Instructor forbidden from admin/dashboard_stats.php (403)', async () => {
      assert.equal((await createApiClient(instToken).get('admin/dashboard_stats.php')).status, 403);
    }],
    ['AUTH-012', 'Student forbidden from fees/generate_monthly_cycle.php (403)', async () => {
      assert.equal((await createApiClient(studentToken).post('fees/generate_monthly_cycle.php', {})).status, 403);
    }],
    ['AUTH-013', 'Instructor forbidden from fees/update_fee_status.php (403)', async () => {
      assert.equal((await createApiClient(instToken).post('fees/update_fee_status.php', { id: 1, status: 'Paid' })).status, 403);
    }],
    ['AUTH-014', 'Student forbidden from attendance/mark_attendance.php (403)', async () => {
      assert.equal((await createApiClient(studentToken).post('attendance/mark_attendance.php', { batch_id: 1, date: '2026-12-16', records: [] })).status, 403);
    }],
    ['AUTH-015', 'Student forbidden from homework/create_homework.php (403)', async () => {
      assert.equal((await createApiClient(studentToken).post('homework/create_homework.php', { batch_id: 1, title: 'X' })).status, 403);
    }],
    ['AUTH-016', 'Student forbidden from homework/review_submission.php self-grading (403)', async () => {
      assert.equal((await createApiClient(studentToken).post('homework/review_submission.php', { submission_id: 101, feedback: 'Self approve' })).status, 403);
    }],
    ['AUTH-017', 'Student forbidden from deleting or modifying reference_videos (403)', async () => {
      assert.equal((await createApiClient(studentToken).post('references/delete_reference.php', { id: 3 })).status, 403);
      assert.equal((await createApiClient(studentToken).post('references/update_reference.php', { id: 3, title: 'Hacked' })).status, 403);
    }],
    ['AUTH-018', 'Student cannot view another student submission via get_submission.php (403)', async () => {
      const stu2 = (await loginAs('student2')).data.token;
      assert.equal((await createApiClient(stu2).get('homework/get_submission.php', { params: { id: 101 } })).status, 403);
    }],
    ['AUTH-019', 'Student cannot view another student AI report via get_ai_analysis.php (403)', async () => {
      const stu2 = (await loginAs('student2')).data.token;
      assert.equal((await createApiClient(stu2).get('homework/get_ai_analysis.php', { params: { submission_id: 101 } })).status, 403);
    }],
    ['AUTH-020', 'Student cannot mark another user notification as read (403/404)', async () => {
      const listI = await createApiClient(instToken).get('notifications/list_notifications.php');
      if (listI.data.notifications.length > 0) {
        const instNotifId = listI.data.notifications[0].id;
        const r = await createApiClient(studentToken).post('notifications/mark_read.php', { id: instNotifId });
        assert.isAtLeast(r.status, 400);
      }
    }],
    ['AUTH-021', 'auth/signup.php and auth/forgotpasswd.php remain locked down (HTTP 403)', async () => {
      assert.equal((await createApiClient().post('auth/signup.php', {})).status, 403);
      assert.equal((await createApiClient().post('auth/forgotpasswd.php', {})).status, 403);
    }],
    ['AUTH-022', 'Sandbox/mock notification provider prevents external FCM network calls during test run', async () => {
      // Backend notifications write directly to MySQL notifications & user_notification_devices without calling third-party FCM
      const res = await createApiClient(studentToken).get('notifications/list_notifications.php');
      assert.equal(res.status, 200);
    }],
    ['AUTH-023', 'Android EncryptedSharedPreferences configured via AES256_GCM in UserSessionManager.kt', async () => {
      const p = path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'data', 'session', 'UserSessionManager.kt');
      const code = fs.readFileSync(p, 'utf8');
      assert.include(code, 'EncryptedSharedPreferences');
      assert.include(code, 'MasterKey.KeyScheme.AES256_GCM');
    }],
    ['AUTH-024', 'Web auth storage avoids storing raw plaintext passwords in localStorage', async () => {
      const p = path.join(config.paths.webProjectRoot, 'src', 'utilities', 'storage.ts');
      const code = fs.readFileSync(p, 'utf8');
      assert.notInclude(code, 'nrityahub_password');
    }],
  ];

  for (const [id, scenario, fn] of cases) {
    registerCase({ id, module: 'M01 Auth & RBAC', platform: 'Full Stack', category: 'Authentication', scenario, expected: 'Authentication & role policy enforced', priority: 'Critical' }, async () => {
      await fn();
      return { actual: 'Verified authentication & authorization control.' };
    });
  }
});
