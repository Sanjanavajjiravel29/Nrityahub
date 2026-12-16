'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../config/env');
const { sanitizeForEvidence } = require('./httpClient');

const RESULTS_FILE = path.join(config.paths.reportsDir, 'json', 'collected-evidence.json');

function ensureEvidenceDirs() {
  const dirs = [
    path.join(config.paths.reportsDir, 'excel'),
    path.join(config.paths.reportsDir, 'html'),
    path.join(config.paths.reportsDir, 'json'),
    path.join(config.paths.reportsDir, 'junit'),
    path.join(config.paths.reportsDir, 'screenshots', 'web'),
    path.join(config.paths.reportsDir, 'screenshots', 'android'),
    path.join(config.paths.reportsDir, 'logs'),
    path.join(config.paths.reportsDir, 'performance'),
    path.join(config.paths.reportsDir, 'security'),
  ];
  for (const d of dirs) fs.mkdirSync(d, { recursive: true });
}

function saveJsonEvidence(filename, payload) {
  ensureEvidenceDirs();
  const target = path.join(config.paths.reportsDir, 'json', filename);
  fs.writeFileSync(target, JSON.stringify(sanitizeForEvidence(payload), null, 2), 'utf8');
  return path.relative(config.testingRoot, target).replace(/\\/g, '/');
}

function saveLogEvidence(filename, content) {
  ensureEvidenceDirs();
  const target = path.join(config.paths.reportsDir, 'logs', filename);
  fs.writeFileSync(target, sanitizeForEvidence(String(content)), 'utf8');
  return path.relative(config.testingRoot, target).replace(/\\/g, '/');
}

async function saveWebScreenshot(driver, testId, slug) {
  ensureEvidenceDirs();
  if (!driver) return null;
  const safeName = `${testId}-${slug}.png`.replace(/[^a-zA-Z0-9._-]/g, '-');
  const target = path.join(config.paths.reportsDir, 'screenshots', 'web', safeName);
  const b64 = await driver.takeScreenshot();
  fs.writeFileSync(target, Buffer.from(b64, 'base64'));
  return path.relative(config.testingRoot, target).replace(/\\/g, '/');
}

function recordTestOutcome(entry) {
  ensureEvidenceDirs();
  let map = {};
  if (fs.existsSync(RESULTS_FILE)) {
    try {
      map = JSON.parse(fs.readFileSync(RESULTS_FILE, 'utf8'));
    } catch {
      map = {};
    }
  }
  map[entry.id] = {
    ...entry,
    executedAt: new Date().toISOString(),
  };
  fs.writeFileSync(RESULTS_FILE, JSON.stringify(map, null, 2), 'utf8');
}

module.exports = {
  RESULTS_FILE,
  ensureEvidenceDirs,
  saveJsonEvidence,
  saveLogEvidence,
  saveWebScreenshot,
  recordTestOutcome,
};
