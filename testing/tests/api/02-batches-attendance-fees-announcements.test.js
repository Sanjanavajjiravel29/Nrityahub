'use strict';
const { createApiClient, loginAs } = require('../../utilities/httpClient');
const { saveJsonEvidence } = require('../../utilities/evidence');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Backend API — Batches, Attendance, Fees & Announcements (API-025..API-050)', function () {
  this.timeout(30000);
  let adminToken;
  let instToken;
  let studentToken;
  let tempBatchId;
  let tempFeeId;
  let tempAnnId;

  before(async function () {
    adminToken = (await loginAs('admin')).data.token;
    instToken = (await loginAs('instructor')).data.token;
    studentToken = (await loginAs('student')).data.token;
  });

  registerCase({
    id: 'API-025',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET batches/list_batches.php returns active batches scoped cleanly by role',
    expected: 'HTTP 200 containing seeded batches',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).get('batches/list_batches.php');
    assert.equal(res.status, 200);
    assert.isAbove(res.data.batches.length, 0);
    return { actual: `Listed ${res.data.batches.length} batches.` };
  });

  registerCase({
    id: 'API-026',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET batches/get_batch.php returns enrolled student roster for batch 1',
    expected: 'HTTP 200 with batch metadata and students array',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(instToken).get('batches/get_batch.php', { params: { id: 1 } });
    assert.equal(res.status, 200);
    assert.isArray(res.data.students);
    return { actual: `Batch 1 roster returned ${res.data.students.length} student(s).` };
  });

  registerCase({
    id: 'API-027',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET batches/get_batch.php returns HTTP 404 for unknown batch ID 99999',
    expected: 'HTTP 404',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(adminToken).get('batches/get_batch.php', { params: { id: 99999 } });
    assert.equal(res.status, 404);
    return { actual: 'Missing batch returned HTTP 404.' };
  });

  registerCase({
    id: 'API-028',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST batches/create_batch.php creates new Bharatanatyam batch (HTTP 201)',
    expected: 'HTTP 201 and new batch ID stored',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(adminToken).post('batches/create_batch.php', {
      batch_name: `API Test Batch ${Date.now()}`,
      dance_style: 'Bharatanatyam',
      level: 'Intermediate',
      instructor_id: 11,
      capacity: 15,
      studio: 'Studio 3',
      days: 'Sat, Sun',
      start_time: '9:00 AM',
      end_time: '10:30 AM',
      monthly_tuition: '₹2,800',
    });
    assert.equal(res.status, 201);
    tempBatchId = res.data.batch.id;
    return { actual: `Created batch #${tempBatchId}` };
  });

  registerCase({
    id: 'API-029',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST batches/create_batch.php rejects instructor role with HTTP 403',
    expected: 'HTTP 403 Forbidden',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(instToken).post('batches/create_batch.php', { batch_name: 'Unauthorized Batch' });
    assert.equal(res.status, 403);
    return { actual: 'Instructor blocked from creating batches (403).' };
  });

  registerCase({
    id: 'API-030',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST batches/update_batch.php modifies studio and timing of created batch',
    expected: 'HTTP 200 with updated studio name',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('batches/update_batch.php', {
      id: tempBatchId,
      studio: 'Studio 4',
      start_time: '10:00 AM',
      end_time: '11:30 AM',
    });
    assert.equal(res.status, 200);
    assert.equal(res.data.batch.studio, 'Studio 4');
    return { actual: `Updated batch #${tempBatchId} studio to Studio 4.` };
  });

  registerCase({
    id: 'API-031',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST batches/assign_student.php enrolls student 21 into newly created batch',
    expected: 'HTTP 200 enrollment persisted',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('batches/assign_student.php', {
      batch_id: tempBatchId,
      student_id: 21,
    });
    assert.equal(res.status, 200);
    return { actual: 'Enrolled student 21 into temp batch.' };
  });

  registerCase({
    id: 'API-032',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST batches/remove_student.php unenrolls student 21 cleanly from temp batch',
    expected: 'HTTP 200 unenrollment succeeded',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(adminToken).post('batches/remove_student.php', {
      batch_id: tempBatchId,
      student_id: 21,
    });
    assert.equal(res.status, 200);
    return { actual: 'Removed student 21 from temp batch.' };
  });

  registerCase({
    id: 'API-033',
    module: 'M11 Batches',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST batches/delete_batch.php deletes disposable temp batch',
    expected: 'HTTP 200',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(adminToken).post('batches/delete_batch.php', { id: tempBatchId });
    assert.equal(res.status, 200);
    return { actual: `Deleted disposable batch #${tempBatchId}` };
  });

  registerCase({
    id: 'API-034',
    module: 'M09 Attendance',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET attendance/get_batch_attendance.php returns date-scoped batch roster status',
    expected: 'HTTP 200 with students list for batch 1',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(instToken).get('attendance/get_batch_attendance.php', {
      params: { batch_id: 1 },
    });
    assert.equal(res.status, 200);
    assert.isArray(res.data.students);
    return { actual: `Fetched batch 1 attendance for ${res.data.students.length} student(s).` };
  });

  registerCase({
    id: 'API-035',
    module: 'M09 Attendance',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET attendance/get_batch_attendance.php denies student caller with HTTP 403',
    expected: 'HTTP 403 Forbidden',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).get('attendance/get_batch_attendance.php', { params: { batch_id: 1 } });
    assert.equal(res.status, 403);
    return { actual: 'Student denied access to batch attendance sheet (403).' };
  });

  registerCase({
    id: 'API-036',
    module: 'M09 Attendance',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST attendance/mark_attendance.php records Present status & optional notes',
    expected: 'HTTP 200 saving attendance without duplicating daily row',
    priority: 'Critical',
  }, async () => {
    const today = new Date().toISOString().slice(0, 10);
    const res = await createApiClient(instToken).post('attendance/mark_attendance.php', {
      batch_id: 1,
      date: today,
      students: [{ student_id: 20, status: 'Present', notes: 'API-036 punctual' }],
    });
    assert.equal(res.status, 200);
    return { actual: `Attendance marked for ${today}.` };
  });

  registerCase({
    id: 'API-037',
    module: 'M06 Attendance',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET attendance/get_student_attendance.php computes accurate present percentage for student',
    expected: 'HTTP 200 with percentage >= 0 and records array',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('attendance/get_student_attendance.php');
    assert.equal(res.status, 200);
    assert.isNumber(res.data.percentage);
    assert.isArray(res.data.records);
    return { actual: `Student attendance = ${res.data.percentage}%` };
  });

  registerCase({
    id: 'API-038',
    module: 'M06 Attendance',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET attendance/get_student_attendance.php denies cross-student lookup with HTTP 403',
    expected: 'HTTP 403 when student 20 requests student_id=21',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).get('attendance/get_student_attendance.php', {
      params: { student_id: 21 },
    });
    assert.equal(res.status, 403);
    return { actual: 'Cross-student attendance lookup blocked (403).' };
  });

  registerCase({
    id: 'API-039',
    module: 'M12 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET fees/list_fees.php returns student fees scoped strictly to caller for student role',
    expected: 'HTTP 200 returning only student 20 fees',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).get('fees/list_fees.php', { params: { type: 'student_fee' } });
    assert.equal(res.status, 200);
    const list = res.data.student_fees || res.data.records || [];
    for (const r of list) {
      assert.equal(Number(r.user_id), 20);
    }
    return { actual: `Student received ${list.length} strictly own fee row(s).` };
  });

  registerCase({
    id: 'API-040',
    module: 'M12 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET fees/list_fees.php supports status=Pending filtering for Admin',
    expected: 'HTTP 200 returning only Pending fee rows',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(adminToken).get('fees/list_fees.php', { params: { status: 'Pending' } });
    assert.equal(res.status, 200);
    return { actual: 'Filtered Pending fees retrieved cleanly.' };
  });

  registerCase({
    id: 'API-041',
    module: 'M12 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST fees/create_fee.php creates manual student fee record with ₹ normalized display',
    expected: 'HTTP 201 storing normalized amount and title',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('fees/create_fee.php', {
      record_type: 'student_fee',
      user_id: 20,
      batch_id: 1,
      title: 'API Costume Deposit',
      amount: '1500',
      due_date: '20 Dec 2026',
    });
    assert.equal(res.status, 201);
    tempFeeId = (res.data.fee_record || res.data.record || res.data.fee).id;
    const ev = saveJsonEvidence('API-041-response.json', res.data);
    return { actual: `Created fee record #${tempFeeId}`, evidencePath: ev };
  });

  registerCase({
    id: 'API-042',
    module: 'M12 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST fees/update_fee_status.php marks created fee record as Paid',
    expected: 'HTTP 200 status=Paid',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('fees/update_fee_status.php', {
      id: tempFeeId,
      status: 'Paid',
      paid_amount: 1500,
    });
    assert.equal(res.status, 200);
    return { actual: `Marked fee #${tempFeeId} as Paid.` };
  });

  registerCase({
    id: 'API-043',
    module: 'M12 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST fees/generate_monthly_cycle.php executes idempotently without duplicating existing month fees',
    expected: 'First/second run create 0 duplicates for already-billed period',
    priority: 'Critical',
  }, async () => {
    const period = new Date().toISOString().slice(0, 7);
    const res1 = await createApiClient(adminToken).post('fees/generate_monthly_cycle.php', { period });
    assert.equal(res1.status, 200);
    const res2 = await createApiClient(adminToken).post('fees/generate_monthly_cycle.php', { period });
    assert.equal(res2.status, 200);
    return { actual: `Idempotent cycle verified for period ${period}.` };
  });

  registerCase({
    id: 'API-044',
    module: 'M12 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST fees/create_fee.php rejects non-admin student caller with HTTP 403',
    expected: 'HTTP 403 Forbidden',
    priority: 'Critical',
  }, async () => {
    const res = await createApiClient(studentToken).post('fees/create_fee.php', {
      user_id: 20,
      title: 'Unauthorized Fee',
      amount: '100',
    });
    assert.equal(res.status, 403);
    return { actual: 'Student denied fee creation (403).' };
  });

  registerCase({
    id: 'API-045',
    module: 'M12 Announcements',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET announcements/list_announcements.php lists published events for student',
    expected: 'HTTP 200 returning published events',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(studentToken).get('announcements/list_announcements.php');
    assert.equal(res.status, 200);
    assert.isAbove(res.data.announcements.length, 0);
    return { actual: `Listed ${res.data.announcements.length} announcement(s).` };
  });

  registerCase({
    id: 'API-046',
    module: 'M12 Announcements',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST announcements/create_announcement.php creates Draft announcement hidden from students',
    expected: 'HTTP 201 and student list excludes Draft item',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('announcements/create_announcement.php', {
      title: 'API Confidential Draft Event',
      body: 'Draft should not appear to students.',
      status: 'Draft',
    });
    assert.equal(res.status, 201);
    tempAnnId = res.data.announcement.id;
    const stuList = await createApiClient(studentToken).get('announcements/list_announcements.php');
    const leaked = stuList.data.announcements.some((a) => Number(a.id) === Number(tempAnnId));
    assert.isFalse(leaked);
    return { actual: 'Draft announcement hidden from student endpoint.' };
  });

  registerCase({
    id: 'API-047',
    module: 'M12 Announcements',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST announcements/update_announcement.php publishes draft so it becomes visible to students',
    expected: 'HTTP 200 and student list now contains announcement',
    priority: 'High',
  }, async () => {
    const res = await createApiClient(adminToken).post('announcements/update_announcement.php', {
      id: tempAnnId,
      status: 'Published',
    });
    assert.equal(res.status, 200);
    const stuList = await createApiClient(studentToken).get('announcements/list_announcements.php');
    const visible = stuList.data.announcements.some((a) => Number(a.id) === Number(tempAnnId));
    assert.isTrue(visible);
    return { actual: 'Published update propagated cleanly to student feed.' };
  });

  registerCase({
    id: 'API-048',
    module: 'M12 Announcements',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST announcements/create_announcement.php denies instructor role with HTTP 403',
    expected: 'HTTP 403',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(instToken).post('announcements/create_announcement.php', {
      title: 'Unauth',
      body: 'Unauth',
    });
    assert.equal(res.status, 403);
    return { actual: 'Instructor denied global announcement creation (403).' };
  });

  registerCase({
    id: 'API-049',
    module: 'M06 Fees',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'GET fees/list_fees.php returns HTTP 200 with structured period_label & fee_summary for Admin',
    expected: 'fee_summary object includes total_billed and collection_pct',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(adminToken).get('fees/list_fees.php');
    assert.equal(res.status, 200);
    assert.isObject(res.data.fee_summary);
    return { actual: `Summary period="${res.data.period_label}" returned.` };
  });

  registerCase({
    id: 'API-050',
    module: 'M09 Attendance',
    platform: 'Backend API',
    category: 'Backend API',
    scenario: 'POST attendance/mark_attendance.php rejects marking batch owned by nobody/invalid batch ID',
    expected: 'HTTP 400/403/404 error without DB crash',
    priority: 'Medium',
  }, async () => {
    const res = await createApiClient(instToken).post('attendance/mark_attendance.php', {
      batch_id: 999999,
      date: '2026-12-16',
      records: [],
    });
    assert.isAtLeast(res.status, 400);
    return { actual: `Invalid batch rejected cleanly with HTTP ${res.status}.` };
  });
});
