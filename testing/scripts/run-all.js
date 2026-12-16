'use strict';
const fs = require('fs');
const path = require('path');
const { config, assertIsolatedEnvironment } = require('../config/env');
const { RESULTS_FILE, ensureEvidenceDirs } = require('../utilities/evidence');
const { setup } = require('./setup');
const { seedTestData } = require('./seed');
const { startServers, stopServers } = require('./manage-servers');
const { runMochaFiles, SUITE_MAP } = require('./run-suite');
const { generateAllReports } = require('./generate-all-reports');

const ORDERED_SUITES = [
  'api',
  'database',
  'authentication',
  'validation',
  'ai',
  'reliability',
  'web',
  'accessibility',
  'integration',
  'security',
  'performance',
  'android',
];

async function runAllSuites() {
  assertIsolatedEnvironment();
  ensureEvidenceDirs();

  // Clear previous run collected-evidence so results reflect this full execution strictly
  if (fs.existsSync(RESULTS_FILE)) fs.unlinkSync(RESULTS_FILE);
  const partsDir = path.join(config.paths.reportsDir, 'json', 'mochawesome-parts');
  if (fs.existsSync(partsDir)) {
    for (const f of fs.readdirSync(partsDir)) fs.unlinkSync(path.join(partsDir, f));
  }

  await setup();
  await seedTestData();
  await startServers();

  const suiteCodes = {};
  const executionHistoryEntry = {
    runId: `RUN-${Date.now()}`,
    startedAt: new Date().toISOString(),
    suites: {},
  };

  try {
    for (const name of ORDERED_SUITES) {
      // Re-seed core records before web & integration so cross-suite mutations don't cascade false negatives
      if (name === 'web' || name === 'integration' || name === 'performance') {
        await seedTestData();
      }
      console.log(`\n=======================================================`);
      console.log(` EXECUTING SUITE: ${name.toUpperCase()}`);
      console.log(`=======================================================`);
      const t0 = Date.now();
      const code = runMochaFiles(name, SUITE_MAP[name]);
      suiteCodes[name] = code;
      executionHistoryEntry.suites[name] = {
        exitCode: code,
        durationMs: Date.now() - t0,
      };
    }
  } finally {
    await stopServers();
  }

  executionHistoryEntry.finishedAt = new Date().toISOString();
  const histFile = path.join(config.paths.reportsDir, 'json', 'execution-history.json');
  let history = [];
  if (fs.existsSync(histFile)) {
    try { history = JSON.parse(fs.readFileSync(histFile, 'utf8')); } catch { history = []; }
  }
  history.push(executionHistoryEntry);
  fs.writeFileSync(histFile, JSON.stringify(history, null, 2), 'utf8');

  const reportSummary = await generateAllReports(suiteCodes);
  console.log('\n=== Master QA Run Complete ===');
  console.log(JSON.stringify(reportSummary, null, 2));

  // Return nonzero if any mandatory non-security-advisory functional suite crashed cleanly
  const mandatoryFailed = ['api', 'database', 'authentication', 'validation', 'web', 'integration', 'ai', 'reliability', 'accessibility', 'performance']
    .some((s) => (suiteCodes[s] || 0) !== 0);
  if (mandatoryFailed) {
    process.exitCode = 1;
  }
  return reportSummary;
}

if (require.main === module) {
  runAllSuites().catch((err) => {
    console.error(err);
    process.exit(1);
  });
}

module.exports = { runAllSuites, ORDERED_SUITES };
