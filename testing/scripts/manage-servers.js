'use strict';
const fs = require('fs');
const path = require('path');
const { spawn } = require('child_process');
const axios = require('axios');
const { config, assertIsolatedEnvironment } = require('../config/env');

const PIDS_FILE = path.join(config.testingRoot, '.sandbox-backend', 'server-pids.json');

async function waitForHttp(url, label, timeoutMs = 20000) {
  const start = Date.now();
  while (Date.now() - start < timeoutMs) {
    try {
      const res = await axios.get(url, { timeout: 2000, validateStatus: () => true });
      if (res.status > 0) {
        console.log(`[READY] ${label} (${url}) -> HTTP ${res.status}`);
        return true;
      }
    } catch {
      // retry
    }
    await new Promise((r) => setTimeout(r, 400));
  }
  throw new Error(`Timed out waiting for ${label} at ${url}`);
}

function loadPids() {
  if (!fs.existsSync(PIDS_FILE)) return {};
  try {
    return JSON.parse(fs.readFileSync(PIDS_FILE, 'utf8'));
  } catch {
    return {};
  }
}

function savePids(pids) {
  fs.mkdirSync(path.dirname(PIDS_FILE), { recursive: true });
  fs.writeFileSync(PIDS_FILE, JSON.stringify(pids, null, 2), 'utf8');
}

async function startServers() {
  assertIsolatedEnvironment();
  const pids = loadPids();

  // 1. Start Isolated Apache Test Instance on port 8090
  const apacheConf = path.join(config.testingRoot, 'config', 'httpd-test.conf');
  const httpdExe = 'C:\\xampp\\apache\\bin\\httpd.exe';
  let apacheAlive = false;
  try {
    await axios.get(`${config.apiBaseUrl}announcements/list_announcements.php`, { timeout: 1500, validateStatus: () => true });
    apacheAlive = true;
    console.log(`[SKIP] Isolated Apache already listening at ${config.apiBaseUrl}`);
  } catch {
    const outLog = fs.openSync(path.join(config.testingRoot, '.sandbox-apache-logs', 'apache-stdout.log'), 'a');
    const apacheProc = spawn(httpdExe, ['-f', apacheConf], {
      detached: true,
      stdio: ['ignore', outLog, outLog],
      windowsHide: true,
    });
    apacheProc.unref();
    pids.apachePid = apacheProc.pid;
    await waitForHttp(`${config.apiBaseUrl}announcements/list_announcements.php`, 'Isolated Apache PHP Backend');
  }

  // 2. Start Isolated Vite Web Server on port 5174 proxying exclusively to test Apache backend
  const webUrlObj = new URL(config.webBaseUrl);
  const webPort = webUrlObj.port || '5174';
  try {
    await axios.get(config.webBaseUrl, { timeout: 1500, validateStatus: () => true });
    console.log(`[SKIP] Isolated Web server already listening at ${config.webBaseUrl}`);
  } catch {
    const viteJs = path.join(config.paths.webProjectRoot, 'node_modules', 'vite', 'bin', 'vite.js');
    const viteLog = fs.openSync(path.join(config.testingRoot, '.sandbox-apache-logs', 'vite-test.log'), 'a');
    const viteProc = spawn(
      process.execPath,
      [viteJs, '--host', '127.0.0.1', '--port', webPort, '--strictPort', '--bypass-lock'],
      {
      cwd: config.paths.webProjectRoot,
      env: {
        ...process.env,
        VITE_API_BASE_URL: config.apiBaseUrl,
        VITE_USE_DEV_PROXY: 'true',
        VITE_AI_SERVICE_URL: config.aiServiceUrl,
      },
      detached: true,
      stdio: ['ignore', viteLog, viteLog],
      windowsHide: true,
    });
    viteProc.unref();
    pids.vitePid = viteProc.pid;
    await waitForHttp(config.webBaseUrl, 'Isolated Vite Web Application', 25000);
  }

  // 3. Start Isolated FastAPI AI Service on port 8091 pointing at nritya_hub_test
  const aiUrlObj = new URL(config.aiServiceUrl);
  const aiPort = aiUrlObj.port || '8091';
  const aiVenvPy = path.join(config.paths.backendProjectRoot, 'ai_service', '.venv', 'Scripts', 'python.exe');
  const aiSandboxDir = path.join(config.paths.sandboxBackendRoot, 'ai_service');
  if (fs.existsSync(aiVenvPy) && fs.existsSync(path.join(aiSandboxDir, 'main.py'))) {
    try {
      await axios.get(`${config.aiServiceUrl}/health`, { timeout: 1500, validateStatus: () => true });
      console.log(`[SKIP] Isolated AI Service already listening at ${config.aiServiceUrl}`);
    } catch {
      const aiLog = fs.openSync(path.join(config.testingRoot, '.sandbox-apache-logs', 'ai-service-test.log'), 'a');
      const aiProc = spawn(aiVenvPy, ['-m', 'uvicorn', 'main:app', '--host', '127.0.0.1', '--port', aiPort], {
        cwd: aiSandboxDir,
        detached: true,
        stdio: ['ignore', aiLog, aiLog],
        windowsHide: true,
      });
      aiProc.unref();
      pids.aiPid = aiProc.pid;
      await waitForHttp(`${config.aiServiceUrl}/health`, 'Isolated AI Movement Microservice', 35000);
    }
  }

  savePids(pids);
  return { apacheAlive, pids };
}

function killPidTree(pid) {
  if (!pid) return;
  try {
    if (process.platform === 'win32') {
      require('child_process').execSync(`taskkill /F /T /PID ${pid}`, { stdio: 'ignore' });
    } else {
      process.kill(-pid, 'SIGTERM');
    }
  } catch {
    // already exited
  }
}

async function stopServers() {
  const pids = loadPids();
  killPidTree(pids.vitePid);
  killPidTree(pids.aiPid);
  killPidTree(pids.apachePid);
  savePids({});
  console.log('Stopped isolated QA test servers cleanly.');
}

if (require.main === module) {
  const cmd = process.argv[2] || 'start';
  if (cmd === 'start') {
    startServers().catch((e) => {
      console.error(e);
      process.exit(1);
    });
  } else if (cmd === 'stop') {
    stopServers();
  }
}

module.exports = { startServers, stopServers, waitForHttp };
