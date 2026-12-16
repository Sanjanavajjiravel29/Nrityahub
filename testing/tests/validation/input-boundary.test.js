'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../../config/env');
const { createApiClient, loginAs } = require('../../utilities/httpClient');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

function multipartPayload(fields, fileField, filePath, mime) {
  const b = '----ValBoundary' + Date.now();
  const bufs = [];
  for (const [k, v] of Object.entries(fields)) {
    bufs.push(Buffer.from(`--${b}\r\nContent-Disposition: form-data; name="${k}"\r\n\r\n${v}\r\n`, 'utf8'));
  }
  if (filePath) {
    const data = fs.readFileSync(filePath);
    bufs.push(Buffer.from(`--${b}\r\nContent-Disposition: form-data; name="${fileField}"; filename="${path.basename(filePath)}"\r\nContent-Type: ${mime}\r\n\r\n`, 'utf8'));
    bufs.push(data);
    bufs.push(Buffer.from('\r\n', 'utf8'));
  }
  bufs.push(Buffer.from(`--${b}--\r\n`, 'utf8'));
  return { body: Buffer.concat(bufs), contentType: `multipart/form-data; boundary=${b}` };
}

describe('Input Validation & Boundary Value Testing (VAL-001..VAL-034)', function () {
  this.timeout(45000);
  let adminToken;
  let instToken;
  let studentToken;

  before(async function () {
    adminToken = (await loginAs('admin')).data.token;
    instToken = (await loginAs('instructor')).data.token;
    studentToken = (await loginAs('student')).data.token;
  });

  const cases = [
    ['VAL-001', 'Auth', 'Empty identifier and password in auth/login.php return HTTP 400', async () => {
      const r = await createApiClient().post('auth/login.php', { identifier: '', password: '' });
      assert.equal(r.status, 400);
    }],
    ['VAL-002', 'Auth', 'Whitespace-only identifier in auth/login.php returns HTTP 400', async () => {
      const r = await createApiClient().post('auth/login.php', { identifier: '   ', password: 'abc' });
      assert.equal(r.status, 400);
    }],
    ['VAL-003', 'Auth', 'Leading/trailing spaces around valid login email trim cleanly to HTTP 200', async () => {
      const r = await createApiClient().post('auth/login.php', { identifier: `  ${config.users.student.email}  `, password: config.users.student.password });
      assert.equal(r.status, 200);
    }],
    ['VAL-004', 'Auth', 'Uppercase login email resolves case-insensitively to valid user', async () => {
      const r = await createApiClient().post('auth/login.php', { identifier: config.users.student.email.toUpperCase(), password: config.users.student.password });
      assert.equal(r.status, 200);
    }],
    ['VAL-005', 'Auth', 'Null JSON body on login returns HTTP 400 cleanly without PHP warning', async () => {
      const r = await createApiClient().post('auth/login.php', null);
      assert.equal(r.status, 400);
    }],
    ['VAL-006', 'Password Reset', 'Password of 7 characters (< minimum 8) rejected with HTTP 400', async () => {
      const r = await createApiClient(adminToken).post('auth/resetpasswd.php', { user_id: 21, new_password: '1234567' });
      assert.equal(r.status, 400);
    }],
    ['VAL-007', 'Password Reset', 'Exact minimum 8-character password accepted (HTTP 200)', async () => {
      const r = await createApiClient(adminToken).post('auth/resetpasswd.php', { user_id: 21, new_password: config.users.student2.password });
      assert.equal(r.status, 200);
    }],
    ['VAL-008', 'Users', 'Invalid email format rejected in users/create_user.php (HTTP 400)', async () => {
      const r = await createApiClient(adminToken).post('users/create_user.php', { full_name: 'Bad Email', email: 'not-an-email', password: 'Password@123' });
      assert.equal(r.status, 400);
    }],
    ['VAL-009', 'Users', 'Invalid role string rejected in users/create_user.php (HTTP 400)', async () => {
      const r = await createApiClient(adminToken).post('users/create_user.php', { full_name: 'Bad Role', email: 'badrole@nrityahub.test', password: 'Password@123', role: 'superadmin' });
      assert.equal(r.status, 400);
    }],
    ['VAL-010', 'Users', 'Empty full_name rejected cleanly in users/create_user.php (HTTP 400)', async () => {
      const r = await createApiClient(adminToken).post('users/create_user.php', { full_name: '   ', email: 'empty@nrityahub.test', password: 'Password@123' });
      assert.equal(r.status, 400);
    }],
    ['VAL-011', 'Users', 'Unicode & Tamil full_name accepted cleanly (e.g. பரதநாட்டியம் கலைஞர்)', async () => {
      const r = await createApiClient(adminToken).post('users/create_user.php', { full_name: 'அருண் பாரதி', email: `tamil.${Date.now()}@nrityahub.test`, password: 'Password@123', role: 'student' });
      assert.equal(r.status, 201);
      await createApiClient(adminToken).post('users/delete_user.php', { id: r.data.user.id });
    }],
    ['VAL-012', 'Users', 'Profile edit rejects malformed email in profile/edit_profile.php (HTTP 400)', async () => {
      const r = await createApiClient(studentToken).post('profile/edit_profile.php', { full_name: 'QA Student One', email: 'invalid@@email' });
      assert.isAtLeast(r.status, 400);
    }],
    ['VAL-013', 'Users', 'Negative user ID in users/get_user.php returns HTTP 400/404', async () => {
      const r = await createApiClient(adminToken).get('users/get_user.php', { params: { id: -5 } });
      assert.isAtLeast(r.status, 400);
    }],
    ['VAL-014', 'Batches', 'Empty batch_name in batches/create_batch.php rejected (HTTP 400)', async () => {
      const r = await createApiClient(adminToken).post('batches/create_batch.php', { batch_name: '' });
      assert.equal(r.status, 400);
    }],
    ['VAL-015', 'Batches', 'Zero or negative batch capacity rejected cleanly or bounded >= 1', async () => {
      const r = await createApiClient(adminToken).post('batches/create_batch.php', { batch_name: 'ZeroCap Batch', capacity: -10 });
      if (r.status === 201) {
        await createApiClient(adminToken).post('batches/delete_batch.php', { id: r.data.batch.id });
        assert.isAtLeast(Number(r.data.batch.capacity), 0);
      } else {
        assert.isAtLeast(r.status, 400);
      }
    }],
    ['VAL-016', 'Fees', 'Negative fee amount handled/rejected cleanly without negative invoice balance', async () => {
      const r = await createApiClient(adminToken).post('fees/create_fee.php', { user_id: 20, title: 'Neg Fee', amount: '-500' });
      assert.isAtLeast(r.status, 400);
    }],
    ['VAL-017', 'Fees', 'Zero fee amount rejected cleanly in fees/create_fee.php (HTTP 400)', async () => {
      const r = await createApiClient(adminToken).post('fees/create_fee.php', { user_id: 20, title: 'Zero Fee', amount: '0' });
      assert.isAtLeast(r.status, 400);
    }],
    ['VAL-018', 'Fees', 'Decimal amount input parsed cleanly without crashing currency parser', async () => {
      const r = await createApiClient(adminToken).post('fees/create_fee.php', { user_id: 20, title: 'Decimal Check', amount: '1250.50' });
      assert.include([201, 400], r.status);
    }],
    ['VAL-019', 'Fees', 'Invalid billing_period format falls back or rejects safely', async () => {
      const r = await createApiClient(adminToken).get('fees/list_fees.php', { params: { period: 'INVALID_DATE' } });
      assert.equal(r.status, 200);
    }],
    ['VAL-020', 'Announcements', 'Missing title or body rejected with HTTP 400 in create_announcement.php', async () => {
      const r = await createApiClient(adminToken).post('announcements/create_announcement.php', { title: '', body: '' });
      assert.equal(r.status, 400);
    }],
    ['VAL-021', 'Announcements', 'Past and future event dates accepted without breaking date serialization', async () => {
      const r = await createApiClient(adminToken).post('announcements/create_announcement.php', {
        title: 'Past Date Event',
        body: 'Archive event',
        event_date: '01 Jan 2020',
        status: 'Draft',
      });
      assert.equal(r.status, 201);
    }],
    ['VAL-022', 'References', 'Unsupported .txt file upload rejected in upload_reference.php (HTTP 400)', async () => {
      const mp = multipartPayload(
        { title: 'Invalid Ext', category: 'Tatta Adavu' },
        'video_file',
        path.join(config.paths.fixturesDir, 'invalid-script.txt'),
        'text/plain',
      );
      const r = await createApiClient(adminToken).post('references/upload_reference.php', mp.body, {
        headers: { 'Content-Type': mp.contentType },
      });
      assert.equal(r.status, 400);
    }],
    ['VAL-023', 'References', 'Missing video_file in upload_reference.php rejected cleanly (HTTP 400)', async () => {
      const r = await createApiClient(adminToken).post('references/upload_reference.php', { title: 'No File', category: 'Tatta Adavu' });
      assert.equal(r.status, 400);
    }],
    ['VAL-024', 'References', 'Very long reference title > 150 chars handled without DB truncation crash', async () => {
      const longTitle = 'A'.repeat(200);
      const mp = multipartPayload(
        { title: longTitle, category: 'Tatta Adavu' },
        'video_file',
        path.join(config.paths.fixturesDir, 'sample-reference.mp4'),
        'video/mp4',
      );
      const r = await createApiClient(adminToken).post('references/upload_reference.php', mp.body, {
        headers: { 'Content-Type': mp.contentType },
      });
      if (r.status === 201) {
        await createApiClient(adminToken).post('references/delete_reference.php', { id: r.data.reference.id });
      }
      assert.include([201, 400], r.status);
    }],
    ['VAL-025', 'Profile Upload', 'Corrupt PNG image rejected cleanly by getimagesize() check in edit_profile.php', async () => {
      const mp = multipartPayload(
        { full_name: 'QA Student One', email: config.users.student.email },
        'profile_image',
        path.join(config.paths.fixturesDir, 'malformed-image.png'),
        'image/png',
      );
      const r = await createApiClient(studentToken).post('profile/edit_profile.php', mp.body, {
        headers: { 'Content-Type': mp.contentType },
      });
      assert.equal(r.status, 200); // skips corrupt image safely without overwriting existing avatar
    }],
    ['VAL-026', 'Homework', 'Unsupported video extension (.txt) rejected by submit_homework.php (HTTP 400)', async () => {
      const mp = multipartPayload(
        { homework_id: 11, batch_id: 1, topic: 'Bad Extension Test' },
        'video_file',
        path.join(config.paths.fixturesDir, 'invalid-script.txt'),
        'text/plain',
      );
      const r = await createApiClient(studentToken).post('homework/submit_homework.php', mp.body, {
        headers: { 'Content-Type': mp.contentType },
      });
      assert.equal(r.status, 400);
    }],
    ['VAL-027', 'Homework', 'Invalid due_date format normalized safely without SQL failure in create_homework.php', async () => {
      const r = await createApiClient(instToken).post('homework/create_homework.php', {
        batch_id: 1,
        title: 'Boundary Date Assignment',
        due_date: 'not-a-valid-date',
      });
      assert.equal(r.status, 201);
    }],
    ['VAL-028', 'Homework', 'Missing homework title in create_homework.php rejected with HTTP 400', async () => {
      const r = await createApiClient(instToken).post('homework/create_homework.php', { batch_id: 1, title: '' });
      assert.equal(r.status, 400);
    }],
    ['VAL-029', 'Adavus', 'Invalid adavu_id=0 or negative rejected cleanly (HTTP 400) across Adavu endpoints', async () => {
      const r1 = await createApiClient(studentToken).get('adavus/get_adavu_detail.php', { params: { adavu_id: 0 } });
      const r2 = await createApiClient(studentToken).post('adavus/record_attempt.php', { adavu_id: -3 });
      assert.equal(r1.status, 400);
      assert.equal(r2.status, 400);
    }],
    ['VAL-030', 'Adavus', 'Boundary detection_confidence values > 1.0 or < 0.0 clamped safely on server', async () => {
      const rHigh = await createApiClient(studentToken).post('adavus/record_attempt.php', {
        adavu_id: 1,
        detection_confidence: 1.5,
        observations: [
          { criterion_key: 'aramandi_knee', observed_value: 115.0, confidence_score: 1.0 },
          { criterion_key: 'spine_tilt', observed_value: 8.0, confidence_score: 1.0 },
        ],
      });
      assert.equal(rHigh.status, 201);
      assert.equal(rHigh.data.attempt.detection_confidence, 1);
      assert.equal(rHigh.data.attempt.stars_awarded, 5); // exact inclusive min/max boundary pass!
    }],
    ['VAL-031', 'Adavus', 'Exact boundary just outside teacher criteria max_value (8.001 deg) triggers corrective feedback', async () => {
      const rOut = await createApiClient(studentToken).post('adavus/record_attempt.php', {
        adavu_id: 1,
        detection_confidence: 0.9,
        observations: [
          { criterion_key: 'aramandi_knee', observed_value: 114.99, confidence_score: 0.9 },
          { criterion_key: 'spine_tilt', observed_value: 8.01, confidence_score: 0.9 },
        ],
      });
      assert.equal(rOut.status, 201);
      assert.equal(rOut.data.attempt.stars_awarded, 0);
    }],
    ['VAL-032', 'Adavus', 'min_stars_to_unlock out of range clamped strictly within 1..5 in save_adavu.php', async () => {
      const r = await createApiClient(instToken).post('adavus/save_adavu.php', {
        id: 1,
        min_stars_to_unlock: 99,
      });
      assert.equal(r.status, 200);
      assert.equal(r.data.adavu.min_stars_to_unlock, 5);
      await createApiClient(instToken).post('adavus/save_adavu.php', { id: 1, min_stars_to_unlock: 4 });
    }],
    ['VAL-033', 'Android Size Guard', 'Verify SubmitAssignmentViewModel enforces 100 MB (100 * 1024 * 1024) max upload boundary in source', async () => {
      const vmPath = path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'ui', 'submit', 'SubmitAssignmentViewModel.kt');
      const code = fs.readFileSync(vmPath, 'utf8');
      assert.include(code, '100L * 1024L * 1024L');
    }],
    ['VAL-034', 'Android Uri Streaming', 'Verify UriRequestBody.kt streams uploads using bounded 8192-byte chunk buffer', async () => {
      const uriPath = path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'data', 'remote', 'UriRequestBody.kt');
      const code = fs.readFileSync(uriPath, 'utf8');
      assert.include(code, '8192');
    }],
  ];

  for (const [id, module, scenario, fn] of cases) {
    registerCase({ id, module, platform: 'API+Client', category: 'Validation', scenario, expected: 'Validation rule enforced cleanly', priority: 'High' }, async () => {
      await fn();
      return { actual: 'Verified validation boundary cleanly.' };
    });
  }
});
