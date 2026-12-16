'use strict';
const fs = require('fs');
const path = require('path');
const { merge } = require('mochawesome-merge');
const marge = require('mochawesome-report-generator');
const { config } = require('../config/env');
const { RESULTS_FILE, ensureEvidenceDirs } = require('../utilities/evidence');

function escapeXml(str) {
  return String(str || '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function generateJunitXml(records) {
  const passed = records.filter((r) => r.status === 'PASSED').length;
  const failed = records.filter((r) => r.status === 'FAILED').length;
  const skipped = records.filter((r) => r.status === 'BLOCKED' || r.status === 'SKIPPED').length;
  const totalTimeSec = (records.reduce((s, r) => s + Number(r.durationMs || 0), 0) / 1000).toFixed(3);

  const casesXml = records
    .map((r) => {
      const timeSec = (Number(r.durationMs || 0) / 1000).toFixed(3);
      if (r.status === 'FAILED') {
        return `  <testcase classname="${escapeXml(r.category)}" name="${escapeXml(r.id + ' | ' + r.scenario)}" time="${timeSec}">
    <failure message="${escapeXml(r.actualResult)}">${escapeXml(r.remarks || r.actualResult)}</failure>
  </testcase>`;
      }
      if (r.status === 'BLOCKED' || r.status === 'SKIPPED') {
        return `  <testcase classname="${escapeXml(r.category)}" name="${escapeXml(r.id + ' | ' + r.scenario)}" time="${timeSec}">
    <skipped message="${escapeXml(r.remarks || r.actualResult)}"/>
  </testcase>`;
      }
      return `  <testcase classname="${escapeXml(r.category)}" name="${escapeXml(r.id + ' | ' + r.scenario)}" time="${timeSec}"/>`;
    })
    .join('\n');

  const xml = `<?xml version="1.0" encoding="UTF-8"?>
<testsuite name="NrityaHub Full-Stack QA Suite" tests="${records.length}" failures="${failed}" skipped="${skipped}" passed="${passed}" time="${totalTimeSec}">
${casesXml}
</testsuite>
`;
  const junitPath = path.join(config.paths.reportsDir, 'junit', 'test-results.xml');
  fs.writeFileSync(junitPath, xml, 'utf8');
  return junitPath;
}

async function generateHtmlReport() {
  ensureEvidenceDirs();
  const partsDir = path.join(config.paths.reportsDir, 'json', 'mochawesome-parts');
  const partFiles = fs.existsSync(partsDir)
    ? fs.readdirSync(partsDir).filter((f) => f.endsWith('.json')).map((f) => path.join(partsDir, f))
    : [];

  let mergedReport = null;
  if (partFiles.length > 0) {
    mergedReport = await merge({ files: partFiles });
    fs.writeFileSync(
      path.join(config.paths.reportsDir, 'json', 'mochawesome-merged.json'),
      JSON.stringify(mergedReport, null, 2),
      'utf8',
    );
    await marge.create(mergedReport, {
      reportDir: path.join(config.paths.reportsDir, 'html'),
      reportFilename: 'index',
      reportTitle: 'NrityaHub Full-Stack QA Test Report',
      reportPageTitle: 'NrityaHub QA Report',
      inlineAssets: true,
      charts: true,
      overwrite: true,
    });
  }

  const evidenceMap = fs.existsSync(RESULTS_FILE) ? JSON.parse(fs.readFileSync(RESULTS_FILE, 'utf8')) : {};
  const records = Object.values(evidenceMap).sort((a, b) => a.id.localeCompare(b.id));
  const junitPath = generateJunitXml(records);

  return {
    htmlPath: path.join(config.paths.reportsDir, 'html', 'index.html'),
    junitPath,
    recordsCount: records.length,
  };
}

if (require.main === module) {
  generateHtmlReport()
    .then((r) => console.log('HTML & JUnit reports generated:', r))
    .catch((e) => {
      console.error(e);
      process.exit(1);
    });
}

module.exports = { generateHtmlReport, generateJunitXml };
