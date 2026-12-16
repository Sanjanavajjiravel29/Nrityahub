'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../config/env');
const { RESULTS_FILE } = require('../utilities/evidence');
const { setup } = require('./setup');
const { seedTestData } = require('./seed');
const { startServers, stopServers } = require('./manage-servers');
const { runMochaFiles } = require('./run-suite');

async function rerunFailedTests() {
  if (!fs.existsSync(RESULTS_FILE)) {
    console.log('No prior collected-evidence.json found. Run npm run test:all first.');
    return;
  }
  const previous = JSON.parse(fs.readFileSync(RESULTS_FILE, 'utf8'));
  const failedIds = Object.values(previous)
    .filter((t) => t.status === 'FAILED')
    .map((t) => t.id);

  if (failedIds.length === 0) {
    console.log('Zero FAILED test cases to rerun.');
    return;
  }

  // Preserve initial failures archive per Phase 17 requirement
  const archivePath = path.join(config.paths.reportsDir, 'json', `initial-failures-${Date.now()}.json`);
  fs.writeFileSync(archivePath, JSON.stringify(failedIds, null, 2), 'utf8');
  console.log(`Archived ${failedIds.length} initial failed test ID(s) to ${archivePath}`);

  await setup();
  await seedTestData();
  await startServers();
  try {
    const pattern = failedIds.join('|');
    const code = runMochaFiles('rerun-failed', ['tests/**/*.test.js'], { grep: pattern });
    console.log(`Rerun finished with exit code ${code}. Initial failures preserved.`);
    process.exitCode = code;
  } finally {
    await stopServers();
  }
}

if (require.main === module) {
  rerunFailedTests().catch((err) => {
    console.error(err);
    process.exit(1);
  });
}
