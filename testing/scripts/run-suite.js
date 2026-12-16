'use strict';
const fs = require('fs');
const path = require('path');
const { spawnSync } = require('child_process');
const { config, assertIsolatedEnvironment } = require('../config/env');
const { ensureEvidenceDirs } = require('../utilities/evidence');
const { setup } = require('./setup');
const { seedTestData } = require('./seed');
const { startServers, stopServers } = require('./manage-servers');

const SUITE_MAP = {
  smoke: [
    'tests/api/01-auth-profile-users.test.js',
    'tests/database/database-integrity.test.js',
    'tests/web/01-auth-and-navigation.test.js',
  ],
  web: ['tests/web/*.test.js'],
  android: ['tests/android/*.test.js'],
  api: ['tests/api/*.test.js'],
  database: ['tests/database/*.test.js'],
  integration: ['tests/integration/*.test.js'],
  validation: ['tests/validation/*.test.js'],
  authentication: ['tests/authentication/*.test.js'],
  security: ['tests/security/*.test.js'],
  performance: ['tests/performance/*.test.js'],
  accessibility: ['tests/accessibility/*.test.js'],
  reliability: ['tests/reliability/*.test.js'],
  ai: ['tests/ai/*.test.js'],
  regression: [
    'tests/api/*.test.js',
    'tests/database/*.test.js',
    'tests/authentication/*.test.js',
    'tests/validation/*.test.js',
    'tests/integration/*.test.js',
    'tests/reliability/*.test.js',
    'tests/ai/*.test.js',
    'tests/web/*.test.js',
    'tests/accessibility/*.test.js',
    'tests/security/*.test.js',
  ],
};

function runMochaFiles(suiteName, fileGlobs, options = {}) {
  const mochaBin = path.join(config.testingRoot, 'node_modules', 'mocha', 'bin', 'mocha.js');
  const junitOut = path.join(config.paths.reportsDir, 'junit', `${suiteName}-junit.xml`);
  const mochaJsonDir = path.join(config.paths.reportsDir, 'json', 'mochawesome-parts');
  fs.mkdirSync(mochaJsonDir, { recursive: true });

  const args = [
    mochaBin,
    ...fileGlobs,
    '--timeout',
    String(config.timeout * 4),
    '--reporter',
    'mochawesome',
    '--reporter-options',
    `reportDir=${mochaJsonDir},reportFilename=${suiteName},json=true,html=false,quiet=true,overwrite=true`,
    '--exit',
  ];
  if (options.grep) {
    args.push('--grep', options.grep);
  }
  const res = spawnSync(process.execPath, args, {
    cwd: config.testingRoot,
    stdio: 'inherit',
    env: { ...process.env, JUNIT_REPORT_PATH: junitOut },
  });
  return res.status || 0;
}

async function runSuite(suiteName, options = {}) {
  assertIsolatedEnvironment();
  ensureEvidenceDirs();
  const globs = SUITE_MAP[suiteName];
  if (!globs) {
    throw new Error(`Unknown suite "${suiteName}". Valid: ${Object.keys(SUITE_MAP).join(', ')}`);
  }

  let managedLocally = false;
  if (!options.skipServerSetup) {
    await setup();
    await seedTestData();
    await startServers();
    managedLocally = true;
  }

  try {
    console.log(`\n>>> Running QA Suite: ${suiteName.toUpperCase()} <<<`);
    const code = runMochaFiles(suiteName, globs, options);
    console.log(`<<< Suite ${suiteName} exited with code ${code} >>>\n`);
    return code;
  } finally {
    if (managedLocally) {
      await stopServers();
    }
  }
}

if (require.main === module) {
  const suiteName = process.argv[2] || 'smoke';
  runSuite(suiteName)
    .then((code) => process.exit(code))
    .catch((err) => {
      console.error(err);
      process.exit(1);
    });
}

module.exports = { runSuite, runMochaFiles, SUITE_MAP };
