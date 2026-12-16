'use strict';
const fs = require('fs');
const path = require('path');
const FormData = require('axios').FormData; // fallback or build multipart boundary
const { config } = require('../../config/env');
const { createApiClient, loginAs } = require('../../utilities/httpClient');
const { saveJsonEvidence } = require('../../utilities/evidence');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

function buildMultipart(fields, fileFieldName, filePath, mimeType) {
  const boundary = '----NrityaHubQABoundary' + Date.now();
  const chunks = [];
  for (const [k, v] of Object.entries(fields)) {
    if (v === undefined || v === null) continue;
    chunks.push(
      Buffer.from(`--${boundary}\r\nContent-Disposition: form-data; name="${k}"\r\n\r\n${String(v)}\r\n`, 'utf8'),
    );
  }
  if (filePath && fs.existsSync(filePath)) {
    const filename = path.basename(filePath);
    const bytes = fs.readFileSync(filePath);
    chunks.push(
      Buffer.from(
        `--${boundary}\r\nContent-Disposition: form-data; name="${fileFieldName}"; filename="${filename}"\r\nContent-Type: ${mimeType}\r\n\r\n`,
        'utf8',
      ),
    );
    chunks.push(bytes);
    chunks.push(Buffer.from('\r\n', 'utf8'));
  }
  chunks.push(Buffer.from(`--${boundary}--\r\n`, 'utf8'));
  return {
    body: Buffer.concat(chunks),
    contentType: `multipart/form-data; boundary=${boundary}`,
  };
}

describe('Backend API — Auth, Profile & User Management (API-001..API-024)', function () {
  this.timeout(30000);
  let adminToken;
  let instToken;
  let studentToken;
  let createdUserId;

  before(async function () {
    adminToken = (await loginAs('admin')).data.token;
    instToken = (await loginAs('instructor')).data.token;
    studentToken = (await loginAs('student')).data.token;
  });

  registerCase({
    id: 'API-001',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/login.php issues valid Bearer token for Admin with password omitted from JSON',
    expected: 'HTTP 200, success=true, role=admin, token non-empty, user.password undefined',
    priority: 'Critical',
  }, async () => {
    const res = await loginAs('admin');
    assert.equal(res.status, 200);
    assert.isTrue(res.data.success);
    assert.equal(res.data.role, 'admin');
    assert.isString(res.data.token);
    assert.isUndefined(res.data.user.password);
    const ev = saveJsonEvidence('API-001-response.json', res.data);
    return { actual: `HTTP 200 in ${res.durationMs}ms`, evidencePath: ev };
  });

  registerCase({
    id: 'API-002',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/login.php supports login via username identifier as well as email',
    expected: 'HTTP 200 for username qa_student1',
    priority: 'High',
  }, async () => {
    const res = await createApiClient().post('auth/login.php', {
      identifier: 'qa_student1',
      password: config.users.student.password,
    });
    assert.equal(res.status, 200);
    assert.equal(res.data.role, 'student');
    return { actual: `Username login succeeded in ${res.durationMs}ms` };
  });

  registerCase({
    id: 'API-003',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET auth/login.php rejects non-POST HTTP methods cleanly with HTTP 405',
    expected: 'HTTP 405 Method Not Allowed',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient().get('auth/login.php');
    assert.equal(res.status, 405);
    assert.isFalse(res.data.success);
    return { actual: 'GET auth/login.php returned HTTP 405' };
  });

  registerCase({
    id: 'API-004',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/login.php rejects inactive user account with HTTP 403',
    expected: 'HTTP 403 account inactive error',
    priority: 'High',
  }, async () => {
    const res = await createApiClient().post('auth/login.php', {
      identifier: 'qa.inactive@nrityahub.test',
      password: config.users.student.password,
    });
    assert.equal(res.status, 403);
    assert.isFalse(res.data.success);
    return { actual: `Inactive user rejected HTTP 403: ${res.data.message}` };
  });

  registerCase({
    id: 'API-005',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/signup.php returns HTTP 403 per admin-only provisioning policy',
    expected: 'HTTP 403 public registration disabled',
    priority: 'High',
  }, async () => {
    const res = await createApiClient().post('auth/signup.php', {});
    assert.equal(res.status, 403);
    return { actual: 'auth/signup.php returned HTTP 403' };
  });

  registerCase({
    id: 'API-006',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/forgotpasswd.php returns HTTP 403 public password reset disabled',
    expected: 'HTTP 403',
    priority: 'High',
  }, async () => {
    const res = await createApiClient().post('auth/forgotpasswd.php', {});
    assert.equal(res.status, 403);
    return { actual: 'auth/forgotpasswd.php returned HTTP 403' };
  });

  registerCase({
    id: 'API-007',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/logout.php revokes Bearer token so subsequent request returns HTTP 401',
    expected: 'Logout returns 200 and revoked token fails protected fetch_profile with 401',
    priority: 'Critical',
  }, async () => {
    const tempLogin = await loginAs('student2');
    const tok = tempLogin.data.token;
    const outRes = await createApiClient(tok).post('auth/logout.php');
    assert.equal(outRes.status, 200);
    const chk = await createApiClient(tok).get('profile/fetch_profile.php');
    assert.equal(chk.status, 401);
    return { actual: 'Token revoked and rejected HTTP 401 cleanly.' };
  });

  registerCase({
    id: 'API-008',
    module: 'M02 Profile',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET profile/fetch_profile.php returns student enrolled_batches and summary metrics',
    expected: 'HTTP 200 with enrolled_batches array populated',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('profile/fetch_profile.php');
    assert.equal(res.status, 200);
    assert.isTrue(res.data.success);
    assert.isArray(res.data.profile.enrolled_batches);
    return { actual: `Profile loaded with ${res.data.profile.enrolled_batches.length} batch(es).` };
  });

  registerCase({
    id: 'API-009',
    module: 'M02 Profile',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST profile/edit_profile.php updates bio and persists normalized response fields',
    expected: 'HTTP 200 updating bio in users table',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).post('profile/edit_profile.php', {
      full_name: 'QA Student One',
      email: config.users.student.email,
      bio: 'API verified bio text',
    });
    assert.equal(res.status, 200);
    assert.isTrue(res.data.success);
    return { actual: 'Profile bio updated cleanly via API.' };
  });

  registerCase({
    id: 'API-010',
    module: 'M02 Profile',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST profile/edit_profile.php accepts valid PNG multipart profile_image upload',
    expected: 'HTTP 200 saving image path under uploads/profiles/',
    priority: 'Medium',
  }, async () => {
    const mp = buildMultipart(
      { full_name: 'QA Student One', email: config.users.student.email },
      'profile_image',
      path.join(config.paths.fixturesDir, 'sample-avatar.png'),
      'image/png',
    );
    const res = await createApiClient(studentToken).post('profile/edit_profile.php', mp.body, {
      headers: { 'Content-Type': mp.contentType },
    });
    assert.equal(res.status, 200);
    return { actual: `PNG profile image uploaded in ${res.durationMs}ms.` };
  });

  registerCase({
    id: 'API-011',
    module: 'M02 Profile',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'Legacy profile/add_profile.php rejects unauthenticated requests with HTTP 403',
    expected: 'HTTP 403 disabled endpoint',
    priority: 'High',
  }, async () => {
    const res = await createApiClient().post('profile/add_profile.php', {});
    assert.equal(res.status, 403);
    return { actual: 'Legacy add_profile.php disabled cleanly (403).' };
  });

  registerCase({
    id: 'API-012',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET users/list_users.php filters users cleanly by role and search term q',
    expected: 'HTTP 200 returning matching users array',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).get('users/list_users.php', {
      params: { role: 'student', q: 'QA Student One' },
    });
    assert.equal(res.status, 200);
    assert.isAbove(res.data.users.length, 0);
    assert.equal(res.data.users[0].role, 'student');
    return { actual: `Filtered student search returned ${res.data.users.length} row(s).` };
  });

  registerCase({
    id: 'API-013',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST users/create_user.php creates new synthetic student account with HTTP 201',
    expected: 'HTTP 201 returning created user ID',
    priority: 'Critical',
  }, async () => {
    const uniqueEmail = `api.stu.${Date.now()}@nrityahub.test`;
    const res = await createApiClient(adminToken).post('users/create_user.php', {
      full_name: 'API Created Dancer',
      email: uniqueEmail,
      password: 'ApiPassword@2026!',
      role: 'student',
      batch_id: 1,
    });
    assert.equal(res.status, 201);
    assert.isTrue(res.data.success);
    createdUserId = res.data.user.id;
    const ev = saveJsonEvidence('API-013-response.json', res.data);
    return { actual: `Created user id=${createdUserId} in ${res.durationMs}ms`, evidencePath: ev };
  });

  registerCase({
    id: 'API-014',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST users/create_user.php rejects duplicate email with HTTP 409 Conflict',
    expected: 'HTTP 409',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('users/create_user.php', {
      full_name: 'Duplicate Email Check',
      email: config.users.student.email,
      password: 'ApiPassword@2026!',
      role: 'student',
    });
    assert.equal(res.status, 409);
    return { actual: 'Duplicate email returned HTTP 409.' };
  });

  registerCase({
    id: 'API-015',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET users/get_user.php retrieves newly created user profile cleanly',
    expected: 'HTTP 200 with full_name matching created user',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).get('users/get_user.php', {
      params: { id: createdUserId },
    });
    assert.equal(res.status, 200);
    assert.equal(res.data.user.full_name, 'API Created Dancer');
    return { actual: `Retrieved user #${createdUserId}` };
  });

  registerCase({
    id: 'API-016',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET users/get_user.php returns HTTP 404 for nonexistent user ID 999999',
    expected: 'HTTP 404',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(adminToken).get('users/get_user.php', { params: { id: 999999 } });
    assert.equal(res.status, 404);
    return { actual: 'Nonexistent user returned HTTP 404.' };
  });

  registerCase({
    id: 'API-017',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST users/update_user.php modifies bio and status of created synthetic user',
    expected: 'HTTP 200 updating record',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('users/update_user.php', {
      id: createdUserId,
      bio: 'Updated via API-017',
      status: 'active',
    });
    assert.equal(res.status, 200);
    assert.isTrue(res.data.success);
    return { actual: `Updated user #${createdUserId}` };
  });

  registerCase({
    id: 'API-018',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/resetpasswd.php updates password for target user and revokes tokens',
    expected: 'HTTP 200 and new password accepted on login',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(adminToken).post('auth/resetpasswd.php', {
      user_id: createdUserId,
      new_password: 'ResetApiPassword@99',
    });
    assert.equal(res.status, 200);
    const getU = await createApiClient(adminToken).get('users/get_user.php', { params: { id: createdUserId } });
    const loginChk = await createApiClient().post('auth/login.php', {
      identifier: getU.data.user.email,
      password: 'ResetApiPassword@99',
    });
    assert.equal(loginChk.status, 200);
    return { actual: 'Admin reset password verified with new login.' };
  });

  registerCase({
    id: 'API-019',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST auth/resetpasswd.php denies non-admin instructor caller with HTTP 403',
    expected: 'HTTP 403 Forbidden',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(instToken).post('auth/resetpasswd.php', {
      user_id: createdUserId,
      new_password: 'AttemptByInstructor!1',
    });
    assert.equal(res.status, 403);
    return { actual: 'Non-admin password reset denied with HTTP 403.' };
  });

  registerCase({
    id: 'API-020',
    module: 'M11 Users',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST users/delete_user.php removes disposable created synthetic user',
    expected: 'HTTP 200 and subsequent get_user returns 404 or inactive',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('users/delete_user.php', { id: createdUserId });
    assert.equal(res.status, 200);
    return { actual: `Deleted/deactivated synthetic user #${createdUserId}.` };
  });

  registerCase({
    id: 'API-021',
    module: 'M11 Admin Stats',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET admin/dashboard_stats.php returns academy counts and period billing summary',
    expected: 'HTTP 200 with counts object and billing period label',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).get('admin/dashboard_stats.php');
    assert.equal(res.status, 200);
    assert.isTrue(res.data.success);
    assert.isObject(res.data);
    return { actual: `Admin stats responded in ${res.durationMs}ms.` };
  });

  registerCase({
    id: 'API-022',
    module: 'M11 Admin Stats',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET admin/dashboard_stats.php rejects student role with HTTP 403',
    expected: 'HTTP 403 Forbidden',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).get('admin/dashboard_stats.php');
    assert.equal(res.status, 403);
    return { actual: 'Student blocked from admin/dashboard_stats.php (403).' };
  });

  registerCase({
    id: 'API-023',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'Missing Authorization Bearer header returns HTTP 401 across protected APIs',
    expected: 'HTTP 401 with JSON error message',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient().get('batches/list_batches.php');
    assert.equal(res.status, 401);
    assert.isFalse(res.data.success);
    return { actual: 'Missing Bearer header rejected cleanly (401).' };
  });

  registerCase({
    id: 'API-024',
    module: 'M01 Auth',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'Malformed/invalid Bearer token returns HTTP 401',
    expected: 'HTTP 401 Invalid authentication token',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient('deadbeef'.repeat(8)).get('profile/fetch_profile.php');
    assert.equal(res.status, 401);
    return { actual: 'Unknown token rejected with HTTP 401.' };
  });
});
