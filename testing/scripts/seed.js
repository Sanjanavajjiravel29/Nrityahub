'use strict';
const fs = require('fs');
const path = require('path');
const { spawnSync } = require('child_process');
const { config, assertIsolatedEnvironment } = require('../config/env');
const { getTestPool, closeTestPool } = require('../utilities/db');

function hashPasswordWithPhp(plain) {
  const phpExe = 'C:\\xampp\\php\\php.exe';
  const res = spawnSync(phpExe, ['-r', `echo password_hash(${JSON.stringify(plain)}, PASSWORD_DEFAULT);`], {
    encoding: 'utf8',
  });
  if (res.status !== 0 || !res.stdout) {
    throw new Error(`PHP password_hash failed: ${res.stderr}`);
  }
  return res.stdout.trim();
}

async function seedTestData() {
  assertIsolatedEnvironment();
  const pool = getTestPool();
  const conn = await pool.getConnection();
  try {
    await conn.beginTransaction();
    await conn.query('SET FOREIGN_KEY_CHECKS = 0');
    const clearTables = [
      'adavu_attempt_criteria_results',
      'adavu_practice_attempts',
      'student_adavu_progress',
      'adavu_evaluation_criteria',
      'adavu_steps',
      'adavus',
      'notifications',
      'user_notification_devices',
      'homework_reviews',
      'ai_movement_analyses',
      'homework_submissions',
      'homework',
      'reference_videos',
      'attendance',
      'fees_records',
      'announcements',
      'batch_students',
      'batches',
      'auth_tokens',
      'users',
    ];
    for (const tbl of clearTables) {
      await conn.query(`TRUNCATE TABLE \`${tbl}\``);
    }
    await conn.query('SET FOREIGN_KEY_CHECKS = 1');

    // Copy sample reference video fixture into sandbox uploads/references
    const refDir = path.join(config.paths.sandboxBackendRoot, 'uploads', 'references');
    fs.mkdirSync(refDir, { recursive: true });
    const sampleMp4 = path.join(config.paths.fixturesDir, 'sample-reference.mp4');
    fs.copyFileSync(sampleMp4, path.join(refDir, 'qa_tatta_ref.mp4'));
    fs.copyFileSync(sampleMp4, path.join(refDir, 'qa_natta_ref.mp4'));
    fs.copyFileSync(sampleMp4, path.join(refDir, 'qa_dynamos_ref.mp4'));

    const subDir = path.join(config.paths.sandboxBackendRoot, 'uploads', 'submissions');
    fs.mkdirSync(subDir, { recursive: true });
    fs.copyFileSync(
      path.join(config.paths.fixturesDir, 'sample-practice.mp4'),
      path.join(subDir, 'qa_sub_seed.mp4'),
    );

    const adminHash = hashPasswordWithPhp(config.users.admin.password);
    const instHash = hashPasswordWithPhp(config.users.instructor.password);
    const stuHash = hashPasswordWithPhp(config.users.student.password);
    const stu2Hash = hashPasswordWithPhp(config.users.student2.password);

    // 1. Users (synthetic IDs 10, 11, 20, 21, 29 matching multi-role conventions)
    await conn.query(
      `INSERT INTO users (id, full_name, username, mobile, email, password, role, staff_role, monthly_salary, batch_id, bio, status)
       VALUES
       (10, 'QA Academy Admin', 'qa_admin', '9000000010', ?, ?, 'admin', 'Chief Director', '₹45,000 / mo', NULL, 'Synthetic QA Admin account', 'active'),
       (11, 'QA Instructor Meera', 'qa_instructor', '9000000011', ?, ?, 'instructor', 'Senior Faculty', '₹32,000 / mo', NULL, 'Synthetic QA Instructor account', 'active'),
       (20, 'QA Student One', 'qa_student1', '9000000020', ?, ?, 'student', NULL, NULL, 1, 'Foundation Bharatanatyam student', 'active'),
       (21, 'QA Student Two', 'qa_student2', '9000000021', ?, ?, 'student', NULL, NULL, 2, 'Foundation batch 2 student', 'active'),
       (29, 'QA Inactive User', 'qa_inactive', '9000000029', 'qa.inactive@nrityahub.test', ?, 'student', NULL, NULL, NULL, 'Disabled test account', 'inactive')`,
      [
        config.users.admin.email,
        adminHash,
        config.users.instructor.email,
        instHash,
        config.users.student.email,
        stuHash,
        config.users.student2.email,
        stu2Hash,
        stuHash,
      ],
    );

    // 2. Batches
    await conn.query(
      `INSERT INTO batches (id, batch_name, dance_style, level, batch_type, instructor_id, capacity, studio, days, start_time, end_time, monthly_tuition, status)
       VALUES
       (1, 'Bharatanatyam - Foundation F1', 'Bharatanatyam', 'Foundation', 'FOUNDATION', 11, 24, 'Studio 1', 'Tue, Thu, Sat', '6:00 PM', '7:00 PM', '₹2,400', 'Active'),
       (2, 'Bharatanatyam - Foundation F2', 'Bharatanatyam', 'Foundation', 'FOUNDATION', 11, 20, 'Studio 2', 'Mon, Wed, Fri', '5:00 PM', '6:00 PM', '₹2,400', 'Active'),
       (7, 'Dance Dynamos', 'Bharatanatyam', 'Advanced', 'DANCE_DYNAMOS', 11, 18, 'Studio 1', 'Sat, Sun', '4:00 PM', '5:30 PM', '₹3,200', 'Active')`,
    );

    // 3. Batch enrollments
    await conn.query(
      `INSERT INTO batch_students (batch_id, student_id, status)
       VALUES (1, 20, 'Active'), (7, 20, 'Active'), (2, 21, 'Active')`,
    );

    // 4. Reference videos (ID 3 kept as Tatta Adavu Foundation Ref)
    await conn.query(
      `INSERT INTO reference_videos (id, title, category, description, sollukattu, difficulty_level, video_path, video_filename, file_size, mime_type, reference_type, batch_id, created_by, status)
       VALUES
       (3, 'Tattadavu 1 - 8 steps', 'Tatta Adavu', 'Synthetic Foundation Tatta Adavu demonstration', 'Tai Ya Tai', 'Beginner', 'uploads/references/qa_tatta_ref.mp4', 'qa_tatta_ref.mp4', 32, 'video/mp4', 'ADMIN_COMMON', NULL, 10, 'Active'),
       (5, 'QA Dynamos Pallavi', 'Song Choreography', 'Batch-specific choreography demo', 'Tha Dhi Gi Na Thom', 'Advanced', 'uploads/references/qa_dynamos_ref.mp4', 'qa_dynamos_ref.mp4', 32, 'video/mp4', 'INSTRUCTOR_BATCH', 7, 11, 'Active'),
       (6, 'Nattadavu 1 - 8 steps', 'Nattadavu', 'Synthetic Natta Adavu demonstration', 'Thei thatha Thi tham', 'Beginner', 'uploads/references/qa_natta_ref.mp4', 'qa_natta_ref.mp4', 32, 'video/mp4', 'ADMIN_COMMON', NULL, 10, 'Active')`,
    );

    // 5. Homework & Submissions
    await conn.query(
      `INSERT INTO homework (id, batch_id, instructor_id, title, topic, description, due_date, reference_media_url, reference_type, reference_id, is_ai_evaluable)
       VALUES
       (11, 1, 11, 'Tattadavu', '1 - 8 steps', 'Record all Tatta Adavu steps cleanly', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'uploads/references/qa_tatta_ref.mp4', 'video', 3, 1),
       (12, 2, 11, 'Foundation F2 Posture', 'Araimandi Hold', 'Focus on steady torso', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'uploads/references/qa_natta_ref.mp4', 'video', 6, 1)`,
    );

    await conn.query(
      `INSERT INTO homework_submissions (id, homework_id, batch_id, student_id, topic, video_url, file_name, file_details, student_note, status)
       VALUES
       (101, 11, 1, 20, '1 - 8 steps', 'uploads/submissions/qa_sub_seed.mp4', 'qa_sub_seed.mp4', 'MP4 · 32 B', 'Synthetic seeded submission', 'Reviewed')`,
    );

    await conn.query(
      `INSERT INTO ai_movement_analyses (id, submission_id, reference_id, status, overall_score, posture_score, aramandi_score, arm_alignment_score, stability_score, timing_sync_score, detected_strengths, areas_for_improvement, processing_duration_sec, completed_at)
       VALUES
       (1, 101, 3, 'COMPLETED', 84.50, 91.00, 79.00, 85.00, 88.00, 82.00, 'Steady spinal alignment during aligned stance.', 'Deepen knee flexion slightly toward 125 deg.', 1.45, NOW())`,
    );

    await conn.query(
      `INSERT INTO homework_reviews (submission_id, ai_analysis_id, instructor_id, feedback, next_step, checklist, status, is_ai_validated)
       VALUES
       (101, 1, 11, 'Good rhythm and clear posture!', 'Try second speed cleanly.', '[]', 'Published', 1)`,
    );

    // 6. Attendance & Fees
    await conn.query(
      `INSERT INTO attendance (batch_id, student_id, attendance_date, status, marked_by)
       VALUES
       (1, 20, CURDATE(), 'Present', 11),
       (1, 20, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Present', 11),
       (2, 21, CURDATE(), 'Absent', 11)`,
    );

    const period = new Date().toISOString().slice(0, 7);
    await conn.query(
      `INSERT INTO fees_records (record_type, user_id, batch_id, billing_period, period_label, title, amount, base_amount, paid_amount, due_date, status)
       VALUES
       ('student_fee', 20, 1, ?, 'QA Current Term', 'Monthly Tuition Fee', '₹2,400', 2400, 0, '10 Dec 2026', 'Pending'),
       ('student_fee', 21, 2, ?, 'QA Current Term', 'Monthly Tuition Fee', '₹2,400', 2400, 2400, '10 Dec 2026', 'Paid'),
       ('staff_salary', 11, NULL, ?, 'QA Current Term', 'Instructor Monthly Salary', '₹32,000', 32000, 0, '31 Dec 2026', 'Pending')`,
      [period, period, period],
    );

    // 7. Announcements & Notifications
    await conn.query(
      `INSERT INTO announcements (title, body, category, event_date, start_time, end_time, venue, target_batches, status, created_by)
       VALUES
       ('Annual Salangai Pooja Showcase', 'QA synthetic showcase announcement.', 'Event', '25 Dec 2026', '5:00 PM', '8:00 PM', 'Main Auditorium', 'All Batches', 'Published', 10)`,
    );

    await conn.query(
      `INSERT INTO notifications (recipient_user_id, recipient_role, batch_id, type, category, title, body, is_read)
       VALUES
       (20, 'student', 1, 'homework_assigned', 'PRACTICE', 'QA Practice Assigned', 'Complete Tattadavu steps 1-8.', 0),
       (11, 'instructor', 1, 'ai_completed', 'PRACTICE', 'QA AI Report Ready', 'Review student #20 attempt.', 0)`,
    );

    // 8. Guided Adavu Learning (Two active test Adavus for sequential unlock + criteria tests)
    await conn.query(
      `INSERT INTO adavus (id, sequence_order, slug, name, description, reference_id, min_stars_to_unlock, is_active, activation_status, created_by, approved_by, approved_at)
       VALUES
       (1, 1, 'tatta-adavu', 'Tatta Adavu', 'QA foundational stamping sequence', 3, 4, 1, 'ACTIVE', 10, 11, NOW()),
       (2, 2, 'natta-adavu', 'Natta Adavu', 'QA sequential Adavu unlocked at 4+ stars on Tatta Adavu', 6, 4, 1, 'ACTIVE', 10, 11, NOW())`,
    );

    await conn.query(
      `INSERT INTO adavu_steps (adavu_id, step_number, title, instruction, sollukattu, ref_start_sec, ref_end_sec, practice_guidance, created_by)
       VALUES
       (1, 1, 'Araimandi Preparation', 'Bend knees equally outward keeping torso upright.', 'Tai Ya Tai', 0.00, 6.00, 'Keep heels together.', 11),
       (2, 1, 'Heel Extension Step', 'Extend right heel diagonally in Araimandi.', 'Thei thatha Thi tham', 0.00, 8.00, 'Maintain waist level.', 11)`,
    );

    await conn.query(
      `INSERT INTO adavu_evaluation_criteria (adavu_id, criterion_key, criterion_name, metric_unit, min_value, max_value, target_value, weight, display_order, positive_feedback, corrective_feedback, suggested_next_action, approval_status, approved_by, approved_at, created_by)
       VALUES
       (1, 'aramandi_knee', 'Araimandi Knee Flexion', 'degrees', 115.0, 135.0, 125.0, 1.00, 1, 'Good araimandi. Maintain this posture.', 'Bend your knees a little more.', 'Lower hips slightly before stamping.', 'APPROVED', 11, NOW(), 11),
       (1, 'spine_tilt', 'Spine Verticality', 'degrees', 0.0, 8.0, 3.0, 1.00, 2, 'Spine is steady and upright.', 'Keep your spine upright.', 'Align shoulders directly above hips.', 'APPROVED', 11, NOW(), 11),
       (2, 'aramandi_knee', 'Natta Araimandi Hold', 'degrees', 115.0, 135.0, 125.0, 1.00, 1, 'Strong Araimandi during heel extension.', 'Keep knees bent deeply.', 'Avoid bouncing upward on heel strike.', 'APPROVED', 11, NOW(), 11)`,
    );

    await conn.commit();
    console.log('Seeded isolated synthetic dataset into DB:', config.db.database);
  } catch (err) {
    await conn.rollback();
    throw err;
  } finally {
    conn.release();
    await closeTestPool();
  }
}

if (require.main === module) {
  seedTestData().catch((err) => {
    console.error('Seed failed:', err);
    process.exit(1);
  });
}

module.exports = { seedTestData };
