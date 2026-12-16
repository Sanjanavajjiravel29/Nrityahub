'use strict';
const fs = require('fs');
const path = require('path');
const { config, assertIsolatedEnvironment } = require('../config/env');
const { getRootConnection } = require('../utilities/db');
const { ensureFixtures } = require('../fixtures/generate-fixtures');
const { ensureEvidenceDirs } = require('../utilities/evidence');

function copyPhpBackendToSandbox(srcRoot, dstRoot) {
  fs.mkdirSync(dstRoot, { recursive: true });
  const skipDirs = new Set(['.venv', 'uploads', '.git', '.postman', 'postman', '__pycache__', '.vscode']);
  for (const entry of fs.readdirSync(srcRoot, { withFileTypes: true })) {
    if (skipDirs.has(entry.name)) continue;
    const srcPath = path.join(srcRoot, entry.name);
    const dstPath = path.join(dstRoot, entry.name);
    if (entry.isDirectory()) {
      copyPhpBackendToSandbox(srcPath, dstPath);
    } else if (entry.isFile()) {
      fs.copyFileSync(srcPath, dstPath);
    }
  }
}

function writeTestDbConfigs(sandboxBackendRoot) {
  const cfgContent = `<?php
date_default_timezone_set('Asia/Kolkata');

$host = ${JSON.stringify(config.db.host)};
$username = ${JSON.stringify(config.db.user)};
$password = ${JSON.stringify(config.db.password)};
$database = ${JSON.stringify(config.db.database)};

$conn = new mysqli($host, $username, $password, $database, ${Number(config.db.port)});
if ($conn->connect_error) {
    die("Isolated test database connection failed.");
}
$conn->set_charset("utf8mb4");
@$conn->query("SET time_zone = '+05:30'");
?>
`;
  fs.writeFileSync(path.join(sandboxBackendRoot, 'config', 'config.php'), cfgContent, 'utf8');
  fs.writeFileSync(path.join(sandboxBackendRoot, 'config.php'), cfgContent, 'utf8');

  // Create clean sandbox uploads subdirectories without copying production media
  for (const sub of ['references', 'submissions', 'profiles', 'ai_reports']) {
    fs.mkdirSync(path.join(sandboxBackendRoot, 'uploads', sub), { recursive: true });
  }
  // Redirect AI calls from helpers.php triggerAiMovementAnalysis to isolated AI test port when reachable
  const helpersPath = path.join(sandboxBackendRoot, 'config', 'helpers.php');
  if (fs.existsSync(helpersPath)) {
    const raw = fs.readFileSync(helpersPath, 'utf8');
    const updated = raw.replace('http://127.0.0.1:8000/analyze', `${config.aiServiceUrl}/analyze`);
    fs.writeFileSync(helpersPath, updated, 'utf8');
  }
}

function writeIsolatedApacheConfig() {
  const apiUrl = new URL(config.apiBaseUrl);
  const port = apiUrl.port || '8090';
  const docRoot = path.join(config.testingRoot, '.sandbox-backend').replace(/\\/g, '/');
  const logsDir = path.join(config.testingRoot, '.sandbox-apache-logs').replace(/\\/g, '/');
  fs.mkdirSync(logsDir, { recursive: true });

  const xamppHttpd = fs.readFileSync('C:/xampp/apache/conf/httpd.conf', 'utf8');
  let replacedListen = false;
  const lines = xamppHttpd.split(/\r?\n/).map((line) => {
    if (/^\s*Listen\s+/i.test(line)) {
      if (!replacedListen) {
        replacedListen = true;
        return `Listen 127.0.0.1:${port}`;
      }
      return `# disabled secondary Listen in test conf`;
    }
    if (/^\s*ServerName\s+/i.test(line)) return `ServerName 127.0.0.1:${port}`;
    if (/^\s*DocumentRoot\s+/i.test(line)) return `DocumentRoot "${docRoot}"`;
    if (/^\s*<Directory\s+"C:\/xampp\/htdocs">/i.test(line)) return `<Directory "${docRoot}">`;
    if (/^\s*ErrorLog\s+/i.test(line)) return `ErrorLog "${logsDir}/error.log"`;
    if (/^\s*CustomLog\s+/i.test(line)) return `CustomLog "${logsDir}/access.log" combined`;
    if (/httpd-ssl\.conf/i.test(line)) return `# disabled ssl in test conf`;
    if (/httpd-vhosts\.conf/i.test(line)) return `# disabled vhosts in test conf`;
    if (/httpd-xampp\.conf/i.test(line)) return `# replaced xampp inline below`;
    return line;
  });

  const extraFooter = `
PidFile "${logsDir}/httpd-test.pid"
LoadFile "C:/xampp/php/libsqlite3.dll"
LoadFile "C:/xampp/php/libpq.dll"
LoadModule php_module "C:/xampp/php/php8apache2_4.dll"
PHPINIDir "C:/xampp/php"
<FilesMatch "\\.php$">
    SetHandler application/x-httpd-php
</FilesMatch>
<Directory "${docRoot}">
    Options Indexes FollowSymLinks Includes ExecCGI
    AllowOverride All
    Require all granted
</Directory>
`;
  const confPath = path.join(config.testingRoot, 'config', 'httpd-test.conf');
  fs.writeFileSync(confPath, lines.join('\n') + '\n' + extraFooter, 'utf8');
  return confPath;
}

function setupIsolatedAiSandbox() {
  const aiSrc = path.join(config.paths.backendProjectRoot, 'ai_service');
  const aiDst = path.join(config.paths.sandboxBackendRoot, 'ai_service');
  if (!fs.existsSync(aiSrc)) return;
  fs.mkdirSync(aiDst, { recursive: true });
  for (const entry of fs.readdirSync(aiSrc, { withFileTypes: true })) {
    if (entry.name === '.venv' || entry.name === '__pycache__' || entry.name.endsWith('.jpg')) continue;
    const s = path.join(aiSrc, entry.name);
    const d = path.join(aiDst, entry.name);
    if (entry.isDirectory()) {
      fs.mkdirSync(d, { recursive: true });
      for (const f of fs.readdirSync(s)) {
        fs.copyFileSync(path.join(s, f), path.join(d, f));
      }
    } else if (entry.isFile()) {
      fs.copyFileSync(s, d);
    }
  }
  const aiCfgPath = path.join(aiDst, 'config.py');
  if (fs.existsSync(aiCfgPath)) {
    const port = new URL(config.aiServiceUrl).port || '8091';
    let py = fs.readFileSync(aiCfgPath, 'utf8');
    py = py.replace('"database": "nritya_hub"', `"database": "${config.db.database}"`);
    py = py.replace('"host": "localhost"', `"host": "${config.db.host}"`);
    py = py.replace('"port": 3306', `"port": ${config.db.port}`);
    py = py.replace('SERVICE_PORT = 8000', `SERVICE_PORT = ${port}`);
    fs.writeFileSync(aiCfgPath, py, 'utf8');
  }
}

async function provisionTestDatabaseSchema() {
  const conn = await getRootConnection();
  try {
    await conn.query(`CREATE DATABASE IF NOT EXISTS \`${config.db.database}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`);
    const [tables] = await conn.query(
      `SELECT table_name FROM information_schema.tables WHERE table_schema = ? ORDER BY table_name`,
      [config.productionDbName],
    );
    await conn.query(`USE \`${config.db.database}\`; SET FOREIGN_KEY_CHECKS = 0;`);
    for (const row of tables) {
      const tName = row.TABLE_NAME || row.table_name;
      await conn.query(`DROP TABLE IF EXISTS \`${tName}\`;`);
    }
    // Clone exact structure from production schema (zero production rows)
    const created = new Set();
    let remaining = tables.map((r) => r.TABLE_NAME || r.table_name);
    while (remaining.length > 0) {
      let progress = false;
      const next = [];
      for (const tName of remaining) {
        try {
          const [[ddlRow]] = await conn.query(`SHOW CREATE TABLE \`${config.productionDbName}\`.\`${tName}\``);
          const ddl = ddlRow['Create Table'];
          await conn.query(ddl);
          created.add(tName);
          progress = true;
        } catch {
          next.push(tName);
        }
      }
      if (!progress && next.length > 0) {
        throw new Error(`Could not resolve FK creation order for tables: ${next.join(', ')}`);
      }
      remaining = next;
    }
    await conn.query('SET FOREIGN_KEY_CHECKS = 1;');
    return created.size;
  } finally {
    await conn.end();
  }
}

async function setup() {
  assertIsolatedEnvironment();
  ensureEvidenceDirs();
  ensureFixtures();

  console.log('[1/4] Mirroring PHP backend into isolated test sandbox...');
  copyPhpBackendToSandbox(config.paths.backendProjectRoot, config.paths.sandboxBackendRoot);
  writeTestDbConfigs(config.paths.sandboxBackendRoot);
  setupIsolatedAiSandbox();

  console.log('[2/4] Writing isolated Apache test configuration...');
  const confPath = writeIsolatedApacheConfig();
  console.log(`      Apache conf: ${confPath}`);

  console.log(`[3/4] Provisioning clean schema in isolated MySQL DB "${config.db.database}"...`);
  const tableCount = await provisionTestDatabaseSchema();
  console.log(`      Cloned ${tableCount} tables cleanly (0 production rows copied).`);

  console.log('[4/4] Environment setup complete.');
}

if (require.main === module) {
  setup().catch((err) => {
    console.error('Setup failed:', err);
    process.exit(1);
  });
}

module.exports = { setup };
