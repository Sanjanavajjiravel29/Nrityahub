'use strict';
const fs = require('fs');
const path = require('path');
const { spawnSync } = require('child_process');
const axios = require('axios');
const { config, assertIsolatedEnvironment } = require('../config/env');
const { getRootConnection } = require('../utilities/db');

async function checkPortUrl(url) {
  try {
    const res = await axios.get(url, { timeout: 2500, validateStatus: () => true });
    return { reachable: true, status: res.status };
  } catch (err) {
    return { reachable: false, error: err.message };
  }
}

async function runPreflight() {
  console.log('=== NrityaHub QA Preflight Verification ===');
  assertIsolatedEnvironment();
  console.log(`[PASS] Isolation Guard: Target DB="${config.db.database}" (!= "${config.productionDbName}")`);
  console.log(`[PASS] API Test Target: ${config.apiBaseUrl}`);
  console.log(`[PASS] Web Test Target: ${config.webBaseUrl}`);

  const results = {
    isolation: true,
    mysql: false,
    testSchemaReady: false,
    sandboxBackendReady: false,
    apacheRunning: false,
    webRunning: false,
    aiVenvReady: false,
    debugApkExists: false,
    browserExecutableFound: false,
    adbDeviceAttached: false,
  };

  try {
    const conn = await getRootConnection();
    await conn.query('SELECT 1');
    results.mysql = true;
    const [rows] = await conn.query(
      'SELECT COUNT(*) AS cnt FROM information_schema.tables WHERE table_schema = ?',
      [config.db.database],
    );
    results.testSchemaReady = Number(rows[0].cnt) >= 20;
    await conn.end();
    console.log(`[PASS] MySQL reachable (${config.db.host}:${config.db.port}), test tables=${rows[0].cnt}`);
  } catch (err) {
    console.error(`[FAIL] MySQL check failed: ${err.message}`);
  }

  results.sandboxBackendReady = fs.existsSync(path.join(config.paths.sandboxBackendRoot, 'config', 'config.php'));
  console.log(`[${results.sandboxBackendReady ? 'PASS' : 'WARN'}] Sandbox PHP mirror: ${results.sandboxBackendReady}`);

  const apiHealth = await checkPortUrl(`${config.apiBaseUrl}announcements/list_announcements.php`);
  results.apacheRunning = apiHealth.reachable;
  console.log(`[${results.apacheRunning ? 'PASS' : 'WARN'}] Isolated Apache PHP backend reachable: ${results.apacheRunning} (status=${apiHealth.status || 'offline'})`);

  const webHealth = await checkPortUrl(config.webBaseUrl);
  results.webRunning = webHealth.reachable;
  console.log(`[${results.webRunning ? 'PASS' : 'WARN'}] Isolated Vite Web App reachable: ${results.webRunning} (status=${webHealth.status || 'offline'})`);

  const aiPython = path.join(config.paths.backendProjectRoot, 'ai_service', '.venv', 'Scripts', 'python.exe');
  results.aiVenvReady = fs.existsSync(aiPython);
  console.log(`[${results.aiVenvReady ? 'PASS' : 'WARN'}] AI Service Python venv: ${results.aiVenvReady}`);

  results.debugApkExists = fs.existsSync(config.androidAppPath);
  console.log(`[${results.debugApkExists ? 'PASS' : 'WARN'}] Android Debug APK: ${results.debugApkExists ? config.androidAppPath : 'Missing'}`);

  const edgePath = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe';
  const chromePath = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
  results.browserExecutableFound = fs.existsSync(edgePath) || fs.existsSync(chromePath);
  console.log(`[${results.browserExecutableFound ? 'PASS' : 'FAIL'}] Browser binary (Edge/Chrome): ${results.browserExecutableFound}`);

  const adbPath = path.join(process.env.LOCALAPPDATA || '', 'Android', 'Sdk', 'platform-tools', 'adb.exe');
  if (fs.existsSync(adbPath)) {
    const adbOut = spawnSync(adbPath, ['devices'], { encoding: 'utf8' });
    const attached = (adbOut.stdout || '')
      .split(/\r?\n/)
      .slice(1)
      .filter((l) => /\tdevice$/.test(l.trim()));
    results.adbDeviceAttached = attached.length > 0;
  }
  console.log(
    `[${results.adbDeviceAttached ? 'PASS' : 'BLOCKED'}] ADB Android device/emulator attached: ${results.adbDeviceAttached}`,
  );
  if (!results.adbDeviceAttached) {
    console.log('       -> Android live Appium suite will mark device-dependent checks as BLOCKED honestly.');
  }
  return results;
}

if (require.main === module) {
  runPreflight().catch((err) => {
    console.error('Preflight error:', err);
    process.exit(1);
  });
}

module.exports = { runPreflight, checkPortUrl };
