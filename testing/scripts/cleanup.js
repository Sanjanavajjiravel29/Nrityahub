'use strict';
const fs = require('fs');
const path = require('path');
const { config, assertIsolatedEnvironment } = require('../config/env');
const { getTestPool, closeTestPool } = require('../utilities/db');

async function cleanupTestData() {
  assertIsolatedEnvironment();
  const pool = getTestPool();
  const conn = await pool.getConnection();
  try {
    await conn.query('SET FOREIGN_KEY_CHECKS = 0');
    const tables = [
      'adavu_attempt_criteria_results',
      'adavu_practice_attempts',
      'student_adavu_progress',
      'notifications',
      'user_notification_devices',
      'auth_tokens',
      'attendance',
      'fees_records',
      'announcements',
      'homework_reviews',
      'ai_movement_analyses',
      'homework_submissions',
      'homework',
      'batch_students',
      'batches',
      'adavu_evaluation_criteria',
      'adavu_steps',
      'adavus',
      'reference_videos',
      'users',
    ];
    for (const t of tables) {
      await conn.query(`TRUNCATE TABLE \`${t}\``);
    }
    await conn.query('SET FOREIGN_KEY_CHECKS = 1');

    // Prune test uploads created during tests inside sandbox only
    const sandboxUploads = path.join(config.paths.sandboxBackendRoot, 'uploads');
    if (fs.existsSync(sandboxUploads)) {
      for (const sub of ['submissions', 'profiles', 'ai_reports']) {
        const dir = path.join(sandboxUploads, sub);
        if (!fs.existsSync(dir)) continue;
        for (const f of fs.readdirSync(dir)) {
          fs.unlinkSync(path.join(dir, f));
        }
      }
    }
    console.log('Cleaned isolated test database and sandbox temporary uploads:', config.db.database);
  } finally {
    conn.release();
    await closeTestPool();
  }
}

if (require.main === module) {
  cleanupTestData().catch((err) => {
    console.error('Cleanup failed:', err);
    process.exit(1);
  });
}

module.exports = { cleanupTestData };
