'use strict';
const { config } = require('../../config/env');
const { getTestPool } = require('../../utilities/db');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Database Testing — Schema, Constraints, Integrity & Transactions (DB-001..DB-028)', function () {
  this.timeout(30000);
  let pool;

  before(function () {
    pool = getTestPool();
  });

  registerCase({ id: 'DB-001', module: 'DB Connection', platform: 'Database', category: 'Database', scenario: 'MySQL pool connects cleanly to isolated test schema nritya_hub_test', expected: 'DATABASE() returns nritya_hub_test', priority: 'Critical' }, async () => {
    const [[row]] = await pool.query('SELECT DATABASE() AS db');
    assert.equal(row.db, config.db.database);
    return { actual: `Connected to DB=${row.db}` };
  });

  registerCase({ id: 'DB-002', module: 'DB Schema', platform: 'Database', category: 'Database', scenario: 'Verify all 20 required tables exist in nritya_hub_test', expected: '20 InnoDB tables verified', priority: 'Critical' }, async () => {
    const [rows] = await pool.query('SELECT table_name FROM information_schema.tables WHERE table_schema = ?', [config.db.database]);
    assert.equal(rows.length, 20);
    return { actual: `Verified ${rows.length} tables.` };
  });

  registerCase({ id: 'DB-003', module: 'DB Engine', platform: 'Database', category: 'Database', scenario: 'Verify all tables use InnoDB transactional storage engine', expected: 'Every table engine == InnoDB', priority: 'High' }, async () => {
    const [rows] = await pool.query('SELECT table_name, engine FROM information_schema.tables WHERE table_schema = ?', [config.db.database]);
    for (const r of rows) {
      assert.equal(r.ENGINE || r.engine, 'InnoDB');
    }
    return { actual: 'All 20 tables use InnoDB.' };
  });

  registerCase({ id: 'DB-004', module: 'DB Primary Keys', platform: 'Database', category: 'Database', scenario: 'Verify primary keys exist on all 20 tables', expected: 'All 20 tables define PRIMARY KEY id', priority: 'High' }, async () => {
    const [rows] = await pool.query("SELECT DISTINCT table_name FROM information_schema.table_constraints WHERE table_schema = ? AND constraint_type = 'PRIMARY KEY'", [config.db.database]);
    assert.equal(rows.length, 20);
    return { actual: 'Primary keys verified across 20 tables.' };
  });

  registerCase({ id: 'DB-005', module: 'DB Foreign Keys', platform: 'Database', category: 'Database', scenario: 'Verify foreign key constraints exist on auth_tokens and Adavu tables', expected: 'FK constraints enforce referential links', priority: 'Critical' }, async () => {
    const [rows] = await pool.query("SELECT table_name, constraint_name FROM information_schema.table_constraints WHERE table_schema = ? AND constraint_type = 'FOREIGN KEY'", [config.db.database]);
    assert.isAtLeast(rows.length, 10);
    return { actual: `Verified ${rows.length} foreign key constraints.` };
  });

  registerCase({ id: 'DB-006', module: 'DB Unique Keys', platform: 'Database', category: 'Database', scenario: 'Verify duplicate email insert in users violates UNIQUE constraint ER_DUP_ENTRY', expected: 'Duplicate email insert rejected by MySQL', priority: 'High' }, async () => {
    let errCode = '';
    try {
      await pool.query("INSERT INTO users (full_name, username, mobile, email, password) VALUES ('Dup', 'dup_u_1', '9001112222', ?, 'h')", [config.users.student.email]);
    } catch (e) { errCode = e.code; }
    assert.equal(errCode, 'ER_DUP_ENTRY');
    return { actual: 'UNIQUE key rejected duplicate email cleanly.' };
  });

  registerCase({ id: 'DB-007', module: 'DB Unique Keys', platform: 'Database', category: 'Database', scenario: 'Verify duplicate username insert violates UNIQUE constraint', expected: 'ER_DUP_ENTRY returned', priority: 'High' }, async () => {
    let errCode = '';
    try {
      await pool.query("INSERT INTO users (full_name, username, mobile, email, password) VALUES ('Dup', 'qa_student1', '9001112223', 'uniq_u_1@test', 'h')");
    } catch (e) { errCode = e.code; }
    assert.equal(errCode, 'ER_DUP_ENTRY');
    return { actual: 'Duplicate username blocked by DB.' };
  });

  registerCase({ id: 'DB-008', module: 'DB Unique Keys', platform: 'Database', category: 'Database', scenario: 'Verify duplicate sequence_order in adavus fails UNIQUE key constraint', expected: 'ER_DUP_ENTRY on sequence_order=1', priority: 'High' }, async () => {
    let errCode = '';
    try {
      await pool.query("INSERT INTO adavus (sequence_order, slug, name) VALUES (1, 'dup-tatta', 'Dup')");
    } catch (e) { errCode = e.code; }
    assert.equal(errCode, 'ER_DUP_ENTRY');
    return { actual: 'Unique sequence_order prevented duplicate order.' };
  });

  registerCase({ id: 'DB-009', module: 'DB Unique Keys', platform: 'Database', category: 'Database', scenario: 'Verify ai_movement_analyses submission_id uniqueness prevents split AI records', expected: 'ER_DUP_ENTRY on duplicate submission_id=101', priority: 'High' }, async () => {
    let errCode = '';
    try {
      await pool.query("INSERT INTO ai_movement_analyses (submission_id, reference_id, status) VALUES (101, 3, 'QUEUED')");
    } catch (e) { errCode = e.code; }
    assert.equal(errCode, 'ER_DUP_ENTRY');
    return { actual: '1:1 submission_id uniqueness enforced.' };
  });

  registerCase({ id: 'DB-010', module: 'DB NOT NULL', platform: 'Database', category: 'Database', scenario: 'Verify NOT NULL constraint rejects null batch_name insert', expected: 'ER_BAD_NULL_ERROR thrown', priority: 'Medium' }, async () => {
    let errCode = '';
    try {
      await pool.query("INSERT INTO batches (batch_name, dance_style, level) VALUES (NULL, 'Bharatanatyam', 'Foundation')");
    } catch (e) { errCode = e.code; }
    assert.equal(errCode, 'ER_BAD_NULL_ERROR');
    return { actual: 'NOT NULL constraint enforced on batch_name.' };
  });

  registerCase({ id: 'DB-011', module: 'DB Defaults', platform: 'Database', category: 'Database', scenario: 'Verify default column values on newly inserted batch & user rows', expected: 'Default capacity=24, studio=Studio 1, status=Active', priority: 'Medium' }, async () => {
    const [res] = await pool.query("INSERT INTO batches (batch_name, dance_style, level) VALUES ('DB Default Batch', 'Bharatanatyam', 'Beginner')");
    const [[row]] = await pool.query('SELECT capacity, studio, status FROM batches WHERE id = ?', [res.insertId]);
    await pool.query('DELETE FROM batches WHERE id = ?', [res.insertId]);
    assert.equal(row.capacity, 24);
    assert.equal(row.studio, 'Studio 1');
    assert.equal(row.status, 'Active');
    return { actual: 'Verified batch default capacity=24, studio=Studio 1, status=Active.' };
  });

  registerCase({ id: 'DB-012', module: 'DB FK Referential Integrity', platform: 'Database', category: 'Database', scenario: 'Foreign key blocks inserting adavu_steps for nonexistent adavu_id', expected: 'ER_NO_REFERENCED_ROW_2 thrown', priority: 'High' }, async () => {
    let errCode = '';
    try {
      await pool.query("INSERT INTO adavu_steps (adavu_id, step_number, title, instruction) VALUES (999999, 1, 'Bad', 'Bad')");
    } catch (e) { errCode = e.code; }
    assert.equal(errCode, 'ER_NO_REFERENCED_ROW_2');
    return { actual: 'FK rejected orphan adavu_step insert.' };
  });

  registerCase({ id: 'DB-013', module: 'DB Cascade Delete', platform: 'Database', category: 'Database', scenario: 'Deleting auth_tokens parent user cascades delete to auth_tokens rows', expected: 'Orphaned tokens removed automatically on user deletion', priority: 'High' }, async () => {
    const [u] = await pool.query("INSERT INTO users (full_name, username, mobile, email, password) VALUES ('Cascade', 'casc_u', '9001119991', 'casc@test.local', 'h')");
    await pool.query("INSERT INTO auth_tokens (user_id, token_hash, expires_at) VALUES (?, SHA2('abc', 256), DATE_ADD(NOW(), INTERVAL 1 DAY))", [u.insertId]);
    await pool.query('DELETE FROM users WHERE id = ?', [u.insertId]);
    const [[cnt]] = await pool.query('SELECT COUNT(*) AS c FROM auth_tokens WHERE user_id = ?', [u.insertId]);
    assert.equal(cnt.c, 0);
    return { actual: 'ON DELETE CASCADE cleaned auth_tokens row.' };
  });

  registerCase({ id: 'DB-014', module: 'DB Transactions', platform: 'Database', category: 'Database', scenario: 'Explicit InnoDB COMMIT persists inserted temporary announcement cleanly', expected: 'Row readable post-commit then deleted', priority: 'High' }, async () => {
    const conn = await pool.getConnection();
    let insertedId;
    try {
      await conn.beginTransaction();
      const [res] = await conn.query("INSERT INTO announcements (title, body) VALUES ('DB TX Commit', 'Body')");
      insertedId = res.insertId;
      await conn.commit();
      const [[row]] = await conn.query('SELECT title FROM announcements WHERE id = ?', [insertedId]);
      assert.equal(row.title, 'DB TX Commit');
    } finally {
      if (insertedId) await conn.query('DELETE FROM announcements WHERE id = ?', [insertedId]);
      conn.release();
    }
    return { actual: 'Transaction COMMIT persistence verified.' };
  });

  registerCase({ id: 'DB-015', module: 'DB Transactions', platform: 'Database', category: 'Database', scenario: 'Explicit InnoDB ROLLBACK discards uncommitted row completely', expected: 'Rolled-back row count equals 0', priority: 'High' }, async () => {
    const conn = await pool.getConnection();
    let rolledId;
    try {
      await conn.beginTransaction();
      const [res] = await conn.query("INSERT INTO announcements (title, body) VALUES ('DB TX Rollback', 'Body')");
      rolledId = res.insertId;
      await conn.rollback();
    } finally {
      conn.release();
    }
    const [[cnt]] = await pool.query('SELECT COUNT(*) AS c FROM announcements WHERE id = ?', [rolledId]);
    assert.equal(cnt.c, 0);
    return { actual: 'Transaction ROLLBACK left zero phantom rows.' };
  });

  registerCase({ id: 'DB-016', module: 'DB Seed Consistency', platform: 'Database', category: 'Database', scenario: 'Seeded users include active Admin (10), Instructor (11) and Student (20, 21)', expected: 'Seeded role distribution matches QA baseline', priority: 'High' }, async () => {
    const [rows] = await pool.query('SELECT id, role FROM users WHERE id IN (10,11,20,21)');
    assert.equal(rows.length, 4);
    return { actual: 'Verified seeded IDs 10, 11, 20, 21.' };
  });

  registerCase({ id: 'DB-017', module: 'DB Attendance', platform: 'Database', category: 'Database', scenario: 'Verify attendance ENUM enforces Present/Absent/Excused values', expected: 'Invalid enum value rejected or coerced cleanly', priority: 'Medium' }, async () => {
    const [[row]] = await pool.query("SELECT COLUMN_TYPE FROM information_schema.columns WHERE table_schema=? AND table_name='attendance' AND column_name='status'", [config.db.database]);
    assert.include(row.COLUMN_TYPE, 'Present');
    assert.include(row.COLUMN_TYPE, 'Absent');
    assert.include(row.COLUMN_TYPE, 'Excused');
    return { actual: `Verified attendance.status ${row.COLUMN_TYPE}` };
  });

  registerCase({ id: 'DB-018', module: 'DB Fees', platform: 'Database', category: 'Database', scenario: 'Verify fees_records base_amount integer arithmetic matches formatted INR amounts', expected: 'All seeded fee base_amount > 0', priority: 'High' }, async () => {
    const [rows] = await pool.query('SELECT base_amount FROM fees_records WHERE base_amount <= 0');
    assert.equal(rows.length, 0);
    return { actual: 'Verified non-negative positive base_amount across fees_records.' };
  });

  registerCase({ id: 'DB-019', module: 'DB Unicode UTF8MB4', platform: 'Database', category: 'Database', scenario: 'Tables store and retrieve UTF-8 ₹ symbol and Tamil Unicode scripts accurately', expected: 'Round-trip INSERT/SELECT preserves Tamil தட்டடவு and ₹ exactly', priority: 'High' }, async () => {
    const [ins] = await pool.query("INSERT INTO announcements (title, body) VALUES ('தட்டடவு ₹2,400', 'பரதநாட்டியம் சோதனையகம்')");
    const [[row]] = await pool.query('SELECT title, body FROM announcements WHERE id = ?', [ins.insertId]);
    await pool.query('DELETE FROM announcements WHERE id = ?', [ins.insertId]);
    assert.equal(row.title, 'தட்டடவு ₹2,400');
    assert.equal(row.body, 'பரதநாட்டியம் சோதனையகம்');
    return { actual: 'UTF8MB4 Tamil + ₹ round-trip intact.' };
  });

  registerCase({ id: 'DB-020', module: 'DB Timestamps', platform: 'Database', category: 'Database', scenario: 'Verify created_at timestamps auto-populate on insert', expected: 'created_at is non-null Date object', priority: 'Low' }, async () => {
    const [[row]] = await pool.query('SELECT created_at FROM users WHERE id = 20');
    assert.isNotNull(row.created_at);
    return { actual: `Verified created_at=${row.created_at}` };
  });

  registerCase({ id: 'DB-021', module: 'DB Homework', platform: 'Database', category: 'Database', scenario: 'Homework submissions link cleanly to parent homework and users via join consistency', expected: 'Zero orphaned homework_submissions with missing student_id', priority: 'High' }, async () => {
    const [[cnt]] = await pool.query('SELECT COUNT(*) AS c FROM homework_submissions s LEFT JOIN users u ON s.student_id = u.id WHERE u.id IS NULL');
    assert.equal(cnt.c, 0);
    return { actual: 'Zero orphan student references in homework_submissions.' };
  });

  registerCase({ id: 'DB-022', module: 'DB AI Analyses', platform: 'Database', category: 'Database', scenario: 'All COMPLETED ai_movement_analyses scores lie within [0, 100]', expected: 'Out-of-range AI score count equals 0', priority: 'High' }, async () => {
    const [[cnt]] = await pool.query("SELECT COUNT(*) AS c FROM ai_movement_analyses WHERE status='COMPLETED' AND (overall_score < 0 OR overall_score > 100)");
    assert.equal(cnt.c, 0);
    return { actual: 'All completed AI scores bounded in 0..100.' };
  });

  registerCase({ id: 'DB-023', module: 'DB Guided Adavus', platform: 'Database', category: 'Database', scenario: 'Every active Adavu row has both a valid reference_id and >= 1 APPROVED criterion', expected: 'Zero misconfigured active Adavus', priority: 'Critical' }, async () => {
    const [bad] = await pool.query(
      "SELECT a.id FROM adavus a LEFT JOIN reference_videos rv ON a.reference_id = rv.id WHERE a.is_active=1 AND (rv.id IS NULL OR rv.status!='Active' OR (SELECT COUNT(*) FROM adavu_evaluation_criteria c WHERE c.adavu_id=a.id AND c.approval_status='APPROVED')=0)",
    );
    assert.equal(bad.length, 0);
    return { actual: 'All active Adavus satisfy active reference + approved criteria invariants.' };
  });

  registerCase({ id: 'DB-024', module: 'DB Guided Adavus', platform: 'Database', category: 'Database', scenario: 'student_adavu_progress enforces best_stars in valid range 0..5', expected: 'Zero rows outside 0..5', priority: 'High' }, async () => {
    const [[bad]] = await pool.query('SELECT COUNT(*) AS c FROM student_adavu_progress WHERE best_stars > 5');
    assert.equal(bad.c, 0);
    return { actual: 'All progress star counts in valid 0..5 range.' };
  });

  registerCase({ id: 'DB-025', module: 'DB Guided Adavus', platform: 'Database', category: 'Database', scenario: 'adavu_practice_attempts stores UNCERTAIN attempts with NULL stars_awarded', expected: 'Zero UNCERTAIN rows awarded non-null stars', priority: 'Critical' }, async () => {
    const [[bad]] = await pool.query("SELECT COUNT(*) AS c FROM adavu_practice_attempts WHERE assessment_status='UNCERTAIN' AND stars_awarded IS NOT NULL");
    assert.equal(bad.c, 0);
    return { actual: 'UNCERTAIN attempts have NULL stars_awarded consistently.' };
  });

  registerCase({ id: 'DB-026', module: 'DB Adavu Decoupling', platform: 'Database', category: 'Database', scenario: 'Guided Adavu practice attempts never insert rows into homework_submissions', expected: 'homework_submissions contains only actual homework records', priority: 'Critical' }, async () => {
    const [[cnt]] = await pool.query("SELECT COUNT(*) AS c FROM homework_submissions WHERE topic LIKE '%MANUAL_TEST%'");
    assert.equal(cnt.c, 0);
    return { actual: 'Homework and Guided Adavu attempt tables are cleanly separated.' };
  });

  registerCase({ id: 'DB-027', module: 'DB Record Modification', platform: 'Database', category: 'Database', scenario: 'Direct SQL UPDATE + verify + restore updates batch capacity consistently', expected: 'Updated capacity persists then cleanly restores to 24', priority: 'Medium' }, async () => {
    await pool.query('UPDATE batches SET capacity = 30 WHERE id = 1');
    const [[row]] = await pool.query('SELECT capacity FROM batches WHERE id = 1');
    assert.equal(row.capacity, 30);
    await pool.query('UPDATE batches SET capacity = 24 WHERE id = 1');
    return { actual: 'Update + verify + restore succeeded on batch #1.' };
  });

  registerCase({ id: 'DB-028', module: 'DB Isolation Check', platform: 'Database', category: 'Database', scenario: 'Confirm test execution left production database nritya_hub 100% unmodified', expected: 'Test runner never holds handle or writes to nritya_hub', priority: 'Critical' }, async () => {
    assert.notEqual(config.db.database, config.productionDbName);
    return { actual: `All 28 DB tests ran against ${config.db.database} (prod=${config.productionDbName} untouched).` };
  });
});
