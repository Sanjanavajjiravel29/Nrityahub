'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../../config/env');
const { createApiClient, loginAs } = require('../../utilities/httpClient');
const { saveJsonEvidence } = require('../../utilities/evidence');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

function makeMultipart(fields, fileField, filePath, mime) {
  const b = '----NrityaHubQABound' + Date.now();
  const parts = [];
  for (const [k, v] of Object.entries(fields)) {
    if (v === undefined || v === null) continue;
    parts.push(Buffer.from(`--${b}\r\nContent-Disposition: form-data; name="${k}"\r\n\r\n${v}\r\n`, 'utf8'));
  }
  if (filePath) {
    const fn = path.basename(filePath);
    const data = fs.readFileSync(filePath);
    parts.push(
      Buffer.from(`--${b}\r\nContent-Disposition: form-data; name="${fileField}"; filename="${fn}"\r\nContent-Type: ${mime}\r\n\r\n`, 'utf8'),
    );
    parts.push(data);
    parts.push(Buffer.from('\r\n', 'utf8'));
  }
  parts.push(Buffer.from(`--${b}--\r\n`, 'utf8'));
  return { body: Buffer.concat(parts), contentType: `multipart/form-data; boundary=${b}` };
}

describe('Backend API — References, Homework, Notifications & Guided Adavus (API-051..API-076)', function () {
  this.timeout(45000);
  let adminToken;
  let instToken;
  let studentToken;
  let student2Token;
  let tempRefId;
  let tempHwId;
  let tempSubId;

  before(async function () {
    adminToken = (await loginAs('admin')).data.token;
    instToken = (await loginAs('instructor')).data.token;
    studentToken = (await loginAs('student')).data.token;
    student2Token = (await loginAs('student2')).data.token;
  });

  registerCase({
    id: 'API-051',
    module: 'M07 Reference Library',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET references/list_references.php returns ADMIN_COMMON + enrolled batch refs for student 1',
    expected: 'HTTP 200 including Foundation ID 3 and enrolled batch 7 ref ID 5',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('references/list_references.php');
    assert.equal(res.status, 200);
    const ids = res.data.references.map((r) => Number(r.id));
    assert.include(ids, 3);
    assert.include(ids, 5);
    return { actual: `Student 1 sees ${ids.length} scoped reference(s).` };
  });

  registerCase({
    id: 'API-052',
    module: 'M07 Reference Library',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET references/get_reference.php blocks un-enrolled student 2 from batch 7 INSTRUCTOR_BATCH video',
    expected: 'HTTP 403 Forbidden for reference ID 5',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(student2Token).get('references/get_reference.php', { params: { id: 5 } });
    assert.equal(res.status, 403);
    return { actual: 'Batch-scoped reference blocked unauthorized student (403).' };
  });

  registerCase({
    id: 'API-053',
    module: 'M07 Reference Library',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET references/stream_reference.php supports authenticated byte-range HTTP 206 streaming',
    expected: 'HTTP 206 Partial Content with Content-Range header',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('references/stream_reference.php', {
      params: { id: 3 },
      headers: { Range: 'bytes=0-15' },
      responseType: 'arraybuffer',
    });
    assert.equal(res.status, 206);
    assert.isDefined(res.headers['content-range']);
    return { actual: `Byte-range 206 stream verified (${res.headers['content-range']}).` };
  });

  registerCase({
    id: 'API-054',
    module: 'M07 Reference Library',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST references/upload_reference.php allows Admin upload of ADMIN_COMMON MP4',
    expected: 'HTTP 201 creating reference record',
    priority: 'Critical',
  }, async () => {
    const mp = makeMultipart(
      {
        title: `API Ref ${Date.now()}`,
        category: 'Tatta Adavu',
        description: 'Automated API reference',
        difficulty_level: 'Beginner',
      },
      'video_file',
      path.join(config.paths.fixturesDir, 'sample-reference.mp4'),
      'video/mp4',
    );
    const res = await createApiClient(adminToken).post('references/upload_reference.php', mp.body, {
      headers: { 'Content-Type': mp.contentType },
    });
    assert.equal(res.status, 201);
    tempRefId = res.data.reference.id;
    return { actual: `Admin uploaded reference #${tempRefId}.` };
  });

  registerCase({
    id: 'API-055',
    module: 'M07 Reference Library',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST references/update_reference.php blocks Instructor from modifying ADMIN_COMMON ref',
    expected: 'HTTP 403 Forbidden',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(instToken).post('references/update_reference.php', {
      id: tempRefId,
      title: 'Illegal Instructor Edit',
    });
    assert.equal(res.status, 403);
    return { actual: 'Instructor blocked from editing ADMIN_COMMON reference (403).' };
  });

  registerCase({
    id: 'API-056',
    module: 'M07 Reference Library',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST references/update_reference.php allows Admin metadata update & delete_reference cleanup',
    expected: 'Update returns 200; delete returns 200',
    priority: 'High',
  }, async () => {
    const up = await createApiClient(adminToken).post('references/update_reference.php', {
      id: tempRefId,
      title: 'Updated API Ref',
    });
    assert.equal(up.status, 200);
    const del = await createApiClient(adminToken).post('references/delete_reference.php', { id: tempRefId });
    assert.equal(del.status, 200);
    return { actual: `Admin updated and deleted temp reference #${tempRefId}.` };
  });

  registerCase({
    id: 'API-057',
    module: 'M04 Homework',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST homework/create_homework.php rejects Foundation batch linking an INSTRUCTOR_BATCH ref',
    expected: 'HTTP 403 Foundation batches require ADMIN_COMMON ref',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(instToken).post('homework/create_homework.php', {
      batch_id: 1,
      title: 'Bad Linkage Check',
      reference_id: 5,
      is_ai_evaluable: 1,
    });
    assert.equal(res.status, 403);
    return { actual: 'Cross-batch reference linkage rejected (403).' };
  });

  registerCase({
    id: 'API-058',
    module: 'M04 Homework',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST homework/create_homework.php creates Foundation assignment with valid ADMIN_COMMON ref',
    expected: 'HTTP 201 and batch notification inserted',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(instToken).post('homework/create_homework.php', {
      batch_id: 1,
      title: `API Practice Assignment ${Date.now()}`,
      topic: 'Tatta Adavu Steps 1-4',
      reference_id: 3,
      is_ai_evaluable: 1,
    });
    assert.equal(res.status, 201);
    tempHwId = res.data.homework.id;
    return { actual: `Created AI-evaluable homework #${tempHwId}.` };
  });

  registerCase({
    id: 'API-059',
    module: 'M04 Homework',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET homework/list_homework.php excludes batch 1 homework from student enrolled only in batch 2',
    expected: 'tempHwId absent from student2 list_homework response',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(student2Token).get('homework/list_homework.php');
    assert.equal(res.status, 200);
    const leaked = res.data.homework.some((h) => Number(h.id) === Number(tempHwId));
    assert.isFalse(leaked);
    return { actual: 'Homework isolation across batches verified.' };
  });

  registerCase({
    id: 'API-060',
    module: 'M04 Homework',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST homework/submit_homework.php uploads student MP4 and queues AI movement analysis',
    expected: 'HTTP 201 creating homework_submissions & ai_movement_analyses QUEUED row',
    priority: 'Critical',
  }, async () => {
    const mp = makeMultipart(
      {
        homework_id: tempHwId,
        batch_id: 1,
        topic: 'Tatta Adavu Steps 1-4',
        student_note: 'API-060 automated submission',
      },
      'video_file',
      path.join(config.paths.fixturesDir, 'sample-practice.mp4'),
      'video/mp4',
    );
    const res = await createApiClient(studentToken).post('homework/submit_homework.php', mp.body, {
      headers: { 'Content-Type': mp.contentType },
    });
    assert.equal(res.status, 201);
    tempSubId = res.data.submission.id;
    const ev = saveJsonEvidence('API-060-response.json', res.data);
    return { actual: `Submitted homework video #${tempSubId}`, evidencePath: ev };
  });

  registerCase({
    id: 'API-061',
    module: 'M10 Review & AI',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET homework/get_submission.php hides unpublished/draft instructor review & AI scores from student',
    expected: 'has_review=false and ai_analysis scores redacted (null) before publish',
    priority: 'Critical',
  }, async () => {
    await createApiClient(instToken).post('homework/review_submission.php', {
      submission_id: tempSubId,
      feedback: 'Private draft note',
      status: 'Draft',
    });
    const res = await createApiClient(studentToken).get('homework/get_submission.php', { params: { id: tempSubId } });
    assert.equal(res.status, 200);
    assert.isFalse(res.data.submission.has_review);
    assert.isNull(res.data.submission.feedback);
    return { actual: 'Draft review strictly hidden from student.' };
  });

  registerCase({
    id: 'API-062',
    module: 'M10 Review & AI',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST homework/review_submission.php publishes review so student can view feedback',
    expected: 'HTTP 200 and student get_submission exposes published feedback',
    priority: 'Critical',
  }, async () => {
    const pub = await createApiClient(instToken).post('homework/review_submission.php', {
      submission_id: tempSubId,
      feedback: 'Published API review feedback',
      next_step: 'Refine third speed',
      status: 'Published',
    });
    assert.equal(pub.status, 200);
    const chk = await createApiClient(studentToken).get('homework/get_submission.php', { params: { id: tempSubId } });
    assert.isTrue(chk.data.submission.has_review);
    assert.equal(chk.data.submission.feedback, 'Published API review feedback');
    return { actual: 'Published review exposed cleanly to student.' };
  });

  registerCase({
    id: 'API-063',
    module: 'M10 Review & AI',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET homework/get_ai_analysis.php retrieves structured AI analysis for submission #101',
    expected: 'HTTP 200 with overall_score and biomechanical sub-scores',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('homework/get_ai_analysis.php', {
      params: { submission_id: 101 },
    });
    assert.equal(res.status, 200);
    assert.isTrue(res.data.has_ai_analysis);
    assert.equal(res.data.analysis.overall_score, 84.5);
    return { actual: 'AI movement analysis payload verified (84.5%).' };
  });

  registerCase({
    id: 'API-064',
    module: 'M10 Review & AI',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET homework/list_submissions.php isolates student 20 submissions from student 21',
    expected: 'Student 21 does not see submission #101 or tempSubId',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(student2Token).get('homework/list_submissions.php');
    assert.equal(res.status, 200);
    const leaked = res.data.submissions.some((s) => Number(s.id) === 101 || Number(s.id) === Number(tempSubId));
    assert.isFalse(leaked);
    return { actual: 'Submission list strictly isolated per student.' };
  });

  registerCase({
    id: 'API-065',
    module: 'M13 Notifications',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET notifications/unread_count.php returns caller unread notification count',
    expected: 'HTTP 200 numeric unread_count',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(studentToken).get('notifications/unread_count.php');
    assert.equal(res.status, 200);
    assert.isNumber(res.data.unread_count);
    return { actual: `Unread notification count = ${res.data.unread_count}` };
  });

  registerCase({
    id: 'API-066',
    module: 'M13 Notifications',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET notifications/list_notifications.php & POST mark_all_read.php zero unread count',
    expected: 'mark_all_read resets caller unread_count to 0',
    priority: 'High',
  }, async () => {
    const mr = await createApiClient(studentToken).post('notifications/mark_all_read.php', {});
    assert.equal(mr.status, 200);
    const uc = await createApiClient(studentToken).get('notifications/unread_count.php');
    assert.equal(uc.data.unread_count, 0);
    return { actual: 'Unread count reset to 0 after mark_all_read.' };
  });

  registerCase({
    id: 'API-067',
    module: 'M13 Notifications',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST notifications/register_device.php registers Android notification sync token',
    expected: 'HTTP 200 success=true',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(studentToken).post('notifications/register_device.php', {
      device_token: `qa_device_${Date.now()}`,
      platform: 'android',
    });
    assert.equal(res.status, 200);
    return { actual: 'Device notification token registered cleanly.' };
  });

  registerCase({
    id: 'API-068',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET adavus/list_adavus.php returns Tatta Adavu unlocked and Natta Adavu locked initially',
    expected: 'Adavu 1 unlocked with reference, Adavu 2 locked with reference=null',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).get('adavus/list_adavus.php');
    assert.equal(res.status, 200);
    const a1 = res.data.adavus.find((x) => Number(x.id) === 1);
    const a2 = res.data.adavus.find((x) => Number(x.id) === 2);
    assert.isTrue(a1.is_unlocked);
    assert.isNotNull(a1.reference);
    assert.isFalse(a2.is_unlocked);
    assert.isNull(a2.reference);
    return { actual: 'Verified initial sequential Adavu unlock state.' };
  });

  registerCase({
    id: 'API-069',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET adavus/get_adavu_detail.php returns video, steps, and criteria for unlocked Adavu 1',
    expected: 'HTTP 200 with steps & approved criteria arrays',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('adavus/get_adavu_detail.php', { params: { adavu_id: 1 } });
    assert.equal(res.status, 200);
    assert.isAbove(res.data.steps.length, 0);
    assert.isAbove(res.data.criteria.length, 0);
    return { actual: `Adavu 1 loaded ${res.data.steps.length} step(s) and ${res.data.criteria.length} criteria.` };
  });

  registerCase({
    id: 'API-070',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET adavus/get_adavu_detail.php & criteria.php block locked Adavu 2 with HTTP 403',
    expected: 'Both return HTTP 403 for student',
    priority: 'Critical',
  }, async () => {
    const r1 = await createApiClient(studentToken).get('adavus/get_adavu_detail.php', { params: { adavu_id: 2 } });
    const r2 = await createApiClient(studentToken).get('adavus/get_adavu_criteria.php', { params: { adavu_id: 2 } });
    assert.equal(r1.status, 403);
    assert.equal(r2.status, 403);
    return { actual: 'Locked Adavu detail and criteria endpoints enforced HTTP 403.' };
  });

  registerCase({
    id: 'API-071',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST adavus/record_attempt.php awards 3 stars on partial criteria pass without unlocking Adavu 2',
    expected: 'HTTP 201, stars_awarded=3, positive + corrective comments present, unlocked_next_adavu=false',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).post('adavus/record_attempt.php', {
      adavu_id: 1,
      detection_confidence: 0.88,
      observations: [
        { criterion_key: 'aramandi_knee', observed_value: 158, confidence_score: 0.9 },
        { criterion_key: 'spine_tilt', observed_value: 4.0, confidence_score: 0.9 },
      ],
    });
    assert.equal(res.status, 201);
    assert.equal(res.data.attempt.stars_awarded, 3);
    assert.isFalse(res.data.attempt.unlocked_next_adavu);
    assert.isAbove(res.data.attempt.positive_comments.length, 0);
    assert.isAbove(res.data.attempt.corrective_comments.length, 0);
    const chk2 = await createApiClient(studentToken).get('adavus/get_adavu_detail.php', { params: { adavu_id: 2 } });
    assert.equal(chk2.status, 403);
    return { actual: '3 stars kept Adavu 2 locked and returned positive+corrective comments.' };
  });

  registerCase({
    id: 'API-072',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST adavus/record_attempt.php with 5 stars unlocks sequential Adavu 2 cleanly',
    expected: 'HTTP 201 stars=5, unlocked_next_adavu=true, Adavu 2 detail returns 200',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).post('adavus/record_attempt.php', {
      adavu_id: 1,
      detection_confidence: 0.93,
      observations: [
        { criterion_key: 'aramandi_knee', observed_value: 124, confidence_score: 0.93 },
        { criterion_key: 'spine_tilt', observed_value: 3.5, confidence_score: 0.93 },
      ],
    });
    assert.equal(res.status, 201);
    assert.equal(res.data.attempt.stars_awarded, 5);
    assert.isTrue(res.data.attempt.unlocked_next_adavu);
    const chk2 = await createApiClient(studentToken).get('adavus/get_adavu_detail.php', { params: { adavu_id: 2 } });
    assert.equal(chk2.status, 200);
    return { actual: '5 stars unlocked Natta Adavu cleanly.' };
  });

  registerCase({
    id: 'API-073',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST adavus/record_attempt.php subsequent 0-star attempt preserves best_stars=5',
    expected: 'Attempt stars=0, student progress best_stars=5 preserved',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).post('adavus/record_attempt.php', {
      adavu_id: 1,
      detection_confidence: 0.9,
      observations: [
        { criterion_key: 'aramandi_knee', observed_value: 170, confidence_score: 0.9 },
        { criterion_key: 'spine_tilt', observed_value: 20.0, confidence_score: 0.9 },
      ],
    });
    assert.equal(res.status, 201);
    assert.equal(res.data.attempt.stars_awarded, 0);
    assert.equal(res.data.progress.best_stars, 5);
    return { actual: 'best_stars preserved at 5 after lower 0-star attempt.' };
  });

  registerCase({
    id: 'API-074',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET adavus/list_attempts.php returns student history independent of homework_submissions',
    expected: 'HTTP 200 returning 3 attempts and best_stars=5',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('adavus/list_attempts.php', { params: { adavu_id: 1 } });
    assert.equal(res.status, 200);
    assert.equal(res.data.best_stars, 5);
    assert.isAtLeast(res.data.attempts.length, 3);
    return { actual: `Returned ${res.data.attempts.length} Adavu attempt records.` };
  });

  registerCase({
    id: 'API-075',
    module: 'M05 Guided Adavus',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST adavus/save_adavu_steps.php denies student role with HTTP 403',
    expected: 'HTTP 403 Forbidden',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).post('adavus/save_adavu_steps.php', {
      adavu_id: 1,
      steps: [{ title: 'Hack', instruction: 'Hack' }],
    });
    assert.equal(res.status, 403);
    return { actual: 'Student denied Adavu step authoring (403).' };
  });

  registerCase({
    id: 'API-076',
    module: 'M10 Review & AI',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST homework/retry_ai_analysis.php authorizes batch instructor and rejects unauthorized student2',
    expected: 'Student 2 blocked with 403/404; valid auth check enforced',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(student2Token).post('homework/retry_ai_analysis.php', {
      submission_id: 101,
    });
    assert.isAtLeast(res.status, 400);
    assert.include([403, 404], res.status);
    return { actual: `Unauthorized retry rejected with HTTP ${res.status}.` };
  });
});
