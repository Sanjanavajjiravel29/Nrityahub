'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../config/env');
const { RESULTS_FILE, ensureEvidenceDirs } = require('../utilities/evidence');
const { generateHtmlReport } = require('./generate-html-report');
const { generateExcelReport } = require('./generate-excel-report');
const { scanTestInventory } = require('./verify-inventory');

function buildDefectRegister(evidenceRecords) {
  const defects = [];
  let idx = 1;

  for (const r of evidenceRecords) {
    if (r.status !== 'FAILED') continue;
    let sourceFile = '';
    let recommendation = 'Investigate failing assertion against isolated test specification.';
    let severity = r.severity || 'High';

    if (r.id === 'SEC-005') {
      sourceFile = 'nrityahub_backend/signup.php';
      recommendation = 'Disable or remove legacy root signup.php cleanly matching auth/signup.php (HTTP 403).';
      severity = 'High';
    } else if (r.id === 'SEC-006') {
      sourceFile = 'nrityahub_backend/users/update_user.php';
      recommendation = 'Enforce role/status/salary immutability for non-admin callers when $authUser["role"] !== "admin".';
      severity = 'High';
    }

    defects.push({
      defectId: `DEF-${String(idx++).padStart(3, '0')}`,
      relatedTestCaseId: r.id,
      title: `${r.id}: ${r.scenario}`,
      module: r.module,
      platform: r.platform,
      stepsToReproduce: r.steps || `Run test ${r.id} via npm run test:all`,
      expectedBehaviour: r.expectedResult,
      actualBehaviour: r.actualResult,
      severity,
      priority: r.priority || 'High',
      evidence: r.evidencePath || 'reports/json/master-results.json',
      suspectedSourceFile: sourceFile || r.sourceFile || 'See failing stack trace',
      recommendedCorrection: recommendation,
      defectStatus: 'Open (Application Defect)',
      retestResult: 'Pending fix',
    });
  }

  const outFile = path.join(config.paths.reportsDir, 'json', 'defect-register.json');
  fs.writeFileSync(outFile, JSON.stringify({ generatedAt: new Date().toISOString(), defects }, null, 2), 'utf8');
  return defects;
}

async function generateAllReports(suiteCodes = {}) {
  ensureEvidenceDirs();
  const inv = scanTestInventory();
  const evidenceMap = fs.existsSync(RESULTS_FILE) ? JSON.parse(fs.readFileSync(RESULTS_FILE, 'utf8')) : {};
  const records = Object.values(evidenceMap).sort((a, b) => a.id.localeCompare(b.id));

  const defects = buildDefectRegister(records);
  const htmlRes = await generateHtmlReport();
  const excelRes = await generateExcelReport(defects);

  const passed = records.filter((r) => r.status === 'PASSED').length;
  const failed = records.filter((r) => r.status === 'FAILED').length;
  const blocked = records.filter((r) => r.status === 'BLOCKED').length;
  const skipped = records.filter((r) => r.status === 'SKIPPED').length;
  const executed = passed + failed;
  const notExecuted = Math.max(0, inv.totalUnique - (executed + blocked + skipped));
  const passPct = executed > 0 ? Number(((passed / executed) * 100).toFixed(2)) : 0;
  const execCovPct = Number((((executed + blocked) / inv.totalUnique) * 100).toFixed(2));

  const masterJson = {
    generatedAt: new Date().toISOString(),
    project: 'NrityaHub Full-Stack Dance Academy Platform',
    databaseTested: config.db.database,
    suiteExitCodes: suiteCodes,
    totals: {
      totalUnique: inv.totalUnique,
      executed,
      passed,
      failed,
      blocked,
      skipped,
      notExecuted,
      overallPassPct: passPct,
      executionCoveragePct: execCovPct,
    },
    categoryCounts: inv.counts,
    defectsCount: defects.length,
    artifacts: {
      excelReport: excelRes.excelPath,
      excelSheets: excelRes.sheetCount,
      htmlReport: htmlRes.htmlPath,
      junitXml: htmlRes.junitPath,
    },
    results: excelRes.masterRows,
  };

  fs.writeFileSync(
    path.join(config.paths.reportsDir, 'json', 'master-results.json'),
    JSON.stringify(masterJson, null, 2),
    'utf8',
  );

  return masterJson.totals;
}

if (require.main === module) {
  generateAllReports()
    .then((summary) => console.log('All reports generated cleanly:', summary))
    .catch((err) => {
      console.error(err);
      process.exit(1);
    });
}

module.exports = { generateAllReports, buildDefectRegister };
