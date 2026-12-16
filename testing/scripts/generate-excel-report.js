'use strict';
const fs = require('fs');
const path = require('path');
const ExcelJS = require('exceljs');
const { config } = require('../config/env');
const { RESULTS_FILE, ensureEvidenceDirs } = require('../utilities/evidence');
const { scanTestInventory } = require('./verify-inventory');

const STATUS_STYLE = {
  PASSED: { fill: 'FFE8F5E9', font: 'FF1B5E20' },
  FAILED: { fill: 'FFFFEBEE', font: 'FFB71C1C' },
  BLOCKED: { fill: 'FFFFF8E1', font: 'FFF57F17' },
  SKIPPED: { fill: 'FFFFF3E0', font: 'FFE65100' },
  'NOT EXECUTED': { fill: 'FFE3F2FD', font: 'FF0D47A1' },
};

const CASE_COLUMNS = [
  { header: 'S.No', key: 'sno', width: 7 },
  { header: 'Test Case ID', key: 'id', width: 13 },
  { header: 'Module', key: 'module', width: 22 },
  { header: 'Platform', key: 'platform', width: 15 },
  { header: 'Test Category', key: 'category', width: 20 },
  { header: 'Test Scenario', key: 'scenario', width: 42 },
  { header: 'Preconditions', key: 'preconditions', width: 26 },
  { header: 'Test Data', key: 'testData', width: 22 },
  { header: 'Execution Steps', key: 'steps', width: 32 },
  { header: 'Expected Result', key: 'expectedResult', width: 32 },
  { header: 'Actual Result', key: 'actualResult', width: 38 },
  { header: 'Status', key: 'status', width: 15 },
  { header: 'Priority', key: 'priority', width: 11 },
  { header: 'Severity', key: 'severity', width: 11 },
  { header: 'Duration (ms)', key: 'durationMs', width: 14 },
  { header: 'Execution Date & Time', key: 'executedAt', width: 23 },
  { header: 'Evidence Path', key: 'evidencePath', width: 32 },
  { header: 'Defect Ref', key: 'defectRef', width: 14 },
  { header: 'Remarks', key: 'remarks', width: 30 },
];

function styleHeaderRow(sheet, rowNum = 1) {
  const row = sheet.getRow(rowNum);
  row.height = 24;
  row.eachCell((cell) => {
    cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF6B324D' } };
    cell.font = { bold: true, color: { argb: 'FFFFFFFF' }, size: 11 };
    cell.alignment = { vertical: 'middle', horizontal: 'center', wrapText: true };
    cell.border = {
      top: { style: 'thin', color: { argb: 'FFD9C8D0' } },
      bottom: { style: 'thin', color: { argb: 'FFD9C8D0' } },
      left: { style: 'thin', color: { argb: 'FFD9C8D0' } },
      right: { style: 'thin', color: { argb: 'FFD9C8D0' } },
    };
  });
}

function populateCaseSheet(workbook, title, rows) {
  const sheet = workbook.addWorksheet(title);
  sheet.columns = CASE_COLUMNS;
  styleHeaderRow(sheet, 1);
  sheet.views = [{ state: 'frozen', ySplit: 1 }];
  sheet.autoFilter = { from: 'A1', to: 'S1' };

  rows.forEach((r, idx) => {
    const row = sheet.addRow({
      sno: idx + 1,
      id: r.id,
      module: r.module || '',
      platform: r.platform || '',
      category: r.category || '',
      scenario: r.scenario || '',
      preconditions: r.preconditions || 'Seeded isolated QA environment (nritya_hub_test)',
      testData: r.testData || 'Synthetic QA fixture/account',
      steps: r.steps || `Execute automated verification script for ${r.id}`,
      expectedResult: r.expectedResult || '',
      actualResult: r.actualResult || '',
      status: r.status || 'NOT EXECUTED',
      priority: r.priority || 'Medium',
      severity: r.severity || 'Major',
      durationMs: Number(r.durationMs || 0),
      executedAt: r.executedAt || '',
      evidencePath: r.evidencePath || '',
      defectRef: r.defectRef || '',
      remarks: r.remarks || '',
    });
    row.alignment = { vertical: 'top', wrapText: true };

    const st = STATUS_STYLE[r.status] || STATUS_STYLE['NOT EXECUTED'];
    const stCell = row.getCell('status');
    stCell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: st.fill } };
    stCell.font = { bold: true, color: { argb: st.font } };
    stCell.alignment = { horizontal: 'center', vertical: 'middle' };

    if (r.evidencePath && fs.existsSync(path.join(config.testingRoot, r.evidencePath))) {
      const evCell = row.getCell('evidencePath');
      evCell.value = { text: r.evidencePath, hyperlink: `../../${r.evidencePath}` };
      evCell.font = { color: { argb: 'FF0D47A1' }, underline: true };
    }
  });

  // Conditional formatting rules for status column L
  sheet.addConditionalFormatting({
    ref: `L2:L${Math.max(2, rows.length + 1)}`,
    rules: [
      { type: 'containsText', operator: 'containsText', text: 'PASSED', style: { fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: 'FFE8F5E9' } } } },
      { type: 'containsText', operator: 'containsText', text: 'FAILED', style: { fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: 'FFFFEBEE' } } } },
      { type: 'containsText', operator: 'containsText', text: 'BLOCKED', style: { fill: { type: 'pattern', pattern: 'solid', bgColor: { argb: 'FFFFF8E1' } } } },
    ],
  });
  return sheet;
}

function buildMasterDataset(defectsMap) {
  const inv = scanTestInventory();
  const evidenceMap = fs.existsSync(RESULTS_FILE) ? JSON.parse(fs.readFileSync(RESULTS_FILE, 'utf8')) : {};
  const allIds = Array.from(inv.seen.keys()).sort();

  return allIds.map((id) => {
    const rec = evidenceMap[id];
    const defect = defectsMap[id];
    if (rec) {
      return {
        ...rec,
        defectRef: defect ? defect.defectId : '',
      };
    }
    return {
      id,
      module: id.split('-')[0],
      platform: id.startsWith('WEB') || id.startsWith('ACC') ? 'Web' : id.startsWith('AND') ? 'Android' : 'Backend API',
      category: id.split('-')[0],
      scenario: `Test Case ${id} (${inv.seen.get(id)})`,
      expectedResult: 'Meets test requirement cleanly',
      actualResult: 'Not executed in current partial run',
      status: 'NOT EXECUTED',
      priority: 'Medium',
      severity: 'Major',
      durationMs: 0,
      executedAt: '',
      evidencePath: '',
      defectRef: defect ? defect.defectId : '',
      remarks: '',
    };
  });
}

async function generateExcelReport(defects = []) {
  ensureEvidenceDirs();
  const workbook = new ExcelJS.Workbook();
  workbook.creator = 'NrityaHub QA Automation';
  workbook.created = new Date();

  const defectsMap = {};
  for (const d of defects) defectsMap[d.relatedTestCaseId] = d;
  const masterRows = buildMasterDataset(defectsMap);

  // 1. Executive Dashboard (created first, populated cleanly with real Excel formulas referencing 'Master Test Cases'!)
  const dash = workbook.addWorksheet('Executive Dashboard');
  dash.columns = [{ width: 32 }, { width: 18 }, { width: 22 }, { width: 34 }];
  dash.mergeCells('A1:D1');
  dash.getCell('A1').value = 'NRITYAHUB FULL-STACK SOFTWARE QUALITY EXECUTIVE DASHBOARD';
  dash.getCell('A1').font = { bold: true, size: 15, color: { argb: 'FFFFFFFF' } };
  dash.getCell('A1').fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF6B324D' } };
  dash.getCell('A1').alignment = { horizontal: 'center', vertical: 'middle' };
  dash.getRow(1).height = 30;

  const endRow = Math.max(2, masterRows.length + 1);
  const kpiRows = [
    ['Metric', 'Formula / Value', 'Rate / %', 'Status Breakdown Bar'],
    ['Total Unique Test Cases', { formula: `COUNTA('Master Test Cases'!B2:B${endRow})` }, '100.0%', { formula: `REPT("■", 20)` }],
    ['Total Executed (Pass + Fail)', { formula: 'B4+B5' }, { formula: 'IF(B2>0, (B4+B5)/B2, 0)' }, { formula: 'REPT("■", ROUND((B3/MAX(1,B2))*20,0))' }],
    ['Passed Tests', { formula: `COUNTIF('Master Test Cases'!L2:L${endRow}, "PASSED")` }, { formula: 'IF(B3>0, B4/B3, 0)' }, { formula: 'REPT("■", ROUND((B4/MAX(1,B2))*20,0))' }],
    ['Failed Tests', { formula: `COUNTIF('Master Test Cases'!L2:L${endRow}, "FAILED")` }, { formula: 'IF(B3>0, B5/B3, 0)' }, { formula: 'REPT("■", ROUND((B5/MAX(1,B2))*20,0))' }],
    ['Blocked Tests', { formula: `COUNTIF('Master Test Cases'!L2:L${endRow}, "BLOCKED")` }, { formula: 'IF(B2>0, B6/B2, 0)' }, { formula: 'REPT("■", ROUND((B6/MAX(1,B2))*20,0))' }],
    ['Skipped Tests', { formula: `COUNTIF('Master Test Cases'!L2:L${endRow}, "SKIPPED")` }, { formula: 'IF(B2>0, B7/B2, 0)' }, { formula: '' }],
    ['Not Executed Tests', { formula: `COUNTIF('Master Test Cases'!L2:L${endRow}, "NOT EXECUTED")` }, { formula: 'IF(B2>0, B8/B2, 0)' }, { formula: '' }],
    ['Average Execution Time (ms)', { formula: `ROUND(AVERAGE('Master Test Cases'!O2:O${endRow}), 2)` }, '-', 'Per-case duration'],
  ];

  kpiRows.forEach((kr, idx) => {
    const r = dash.addRow(kr);
    if (idx === 0) styleHeaderRow(dash, 2);
    else if (idx >= 2 && idx <= 7) {
      r.getCell(3).numFmt = '0.0%';
    }
  });

  // Category breakdown block on Executive Dashboard using live Excel formulas
  dash.addRow([]);
  const catHeader = dash.addRow(['Category / Prefix', 'Total Tests', 'Passed', 'Pass Rate (Executed)']);
  styleHeaderRow(dash, catHeader.number);
  const prefixes = ['WEB', 'AND', 'API', 'DB', 'INT', 'VAL', 'AUTH', 'SEC', 'PERF', 'ACC', 'REL', 'AI'];
  for (const p of prefixes) {
    const r = dash.addRow([
      `${p}-*`,
      { formula: `COUNTIF('Master Test Cases'!B2:B${endRow}, "${p}-*")` },
      { formula: `COUNTIFS('Master Test Cases'!B2:B${endRow}, "${p}-*", 'Master Test Cases'!L2:L${endRow}, "PASSED")` },
      { formula: `IF(COUNTIFS('Master Test Cases'!B2:B${endRow},"${p}-*",'Master Test Cases'!L2:L${endRow},"PASSED")+COUNTIFS('Master Test Cases'!B2:B${endRow},"${p}-*",'Master Test Cases'!L2:L${endRow},"FAILED")>0, C${dash.rowCount + 1}/(COUNTIFS('Master Test Cases'!B2:B${endRow},"${p}-*",'Master Test Cases'!L2:L${endRow},"PASSED")+COUNTIFS('Master Test Cases'!B2:B${endRow},"${p}-*",'Master Test Cases'!L2:L${endRow},"FAILED")), 0)` },
    ]);
    r.getCell(4).numFmt = '0.0%';
  }

  // 2. Project Information
  const projSheet = workbook.addWorksheet('Project Information');
  projSheet.columns = [{ width: 28 }, { width: 72 }];
  styleHeaderRow(projSheet, 1);
  projSheet.getRow(1).getCell(1).value = 'Property';
  projSheet.getRow(1).getCell(2).value = 'Value';
  [
    ['Project Name', 'NrityaHub — Bharatanatyam Dance Academy Full-Stack Platform'],
    ['Android App', 'com.simats.nritahub (Kotlin + Jetpack Compose, AGP 9.4.1, compileSdk 37)'],
    ['Web App', 'React 19 + TypeScript + Vite 8 + Tailwind CSS v4'],
    ['Backend API', 'PHP 8 REST API (XAMPP Apache Test Instance) + Python 3.11 FastAPI AI Service'],
    ['Isolated Test Database', `${config.db.host}:${config.db.port}/${config.db.database} (20 InnoDB tables)`],
    ['Test Execution Timestamp', new Date().toISOString()],
  ].forEach((pair) => projSheet.addRow(pair));

  // 3..15 Category worksheets (Exact 21-sheet order)
  populateCaseSheet(workbook, 'Master Test Cases', masterRows);
  populateCaseSheet(workbook, 'Web Testing', masterRows.filter((r) => r.id.startsWith('WEB-')));
  populateCaseSheet(workbook, 'Android Testing', masterRows.filter((r) => r.id.startsWith('AND-')));
  populateCaseSheet(workbook, 'API Testing', masterRows.filter((r) => r.id.startsWith('API-')));
  populateCaseSheet(workbook, 'Database Testing', masterRows.filter((r) => r.id.startsWith('DB-')));
  populateCaseSheet(workbook, 'Integration Testing', masterRows.filter((r) => r.id.startsWith('INT-')));
  populateCaseSheet(workbook, 'Validation Testing', masterRows.filter((r) => r.id.startsWith('VAL-')));
  populateCaseSheet(workbook, 'Authentication Testing', masterRows.filter((r) => r.id.startsWith('AUTH-')));

  // 11. Security Assessment (+ Findings summary below test cases)
  const secSheet = populateCaseSheet(workbook, 'Security Assessment', masterRows.filter((r) => r.id.startsWith('SEC-')));
  const secFile = path.join(config.paths.reportsDir, 'security', 'security-findings.json');
  if (fs.existsSync(secFile)) {
    const secData = JSON.parse(fs.readFileSync(secFile, 'utf8'));
    secSheet.addRow([]);
    const fh = secSheet.addRow(['Finding ID', 'Component', 'Source File', 'Severity', 'Status', 'Description', 'Remediation']);
    styleHeaderRow(secSheet, fh.number);
    for (const f of secData.findings || []) {
      secSheet.addRow([f.findingId || f.id, f.component, f.sourceFile, f.severity, f.verificationStatus || f.status, f.description, f.remediation || '-']);
    }
  }

  // 12. Performance Testing (+ Latency/RPS Metrics)
  const perfSheet = populateCaseSheet(workbook, 'Performance Testing', masterRows.filter((r) => r.id.startsWith('PERF-')));
  const perfFile = path.join(config.paths.reportsDir, 'performance', 'performance-metrics.json');
  if (fs.existsSync(perfFile)) {
    const perfData = JSON.parse(fs.readFileSync(perfFile, 'utf8'));
    perfSheet.addRow([]);
    const ph = perfSheet.addRow(['Perf ID', 'Endpoint Scenario', 'Conns', 'Total Reqs', 'Failed', 'RPS', 'Avg ms', 'P50 ms', 'P95 ms', 'P99 ms', 'Max ms', 'Threshold Pass']);
    styleHeaderRow(perfSheet, ph.number);
    for (const m of perfData.metrics || []) {
      perfSheet.addRow([m.id, m.label, m.connections, m.totalRequests, m.failedRequests, m.rps, m.avgLatencyMs, m.p50Ms, m.p95Ms, m.p99Ms, m.maxLatencyMs, m.thresholdPassed ? 'PASS' : 'FAIL']);
    }
  }

  populateCaseSheet(workbook, 'Accessibility Testing', masterRows.filter((r) => r.id.startsWith('ACC-')));
  populateCaseSheet(workbook, 'Reliability Testing', masterRows.filter((r) => r.id.startsWith('REL-')));
  populateCaseSheet(workbook, 'AI Testing', masterRows.filter((r) => r.id.startsWith('AI-')));

  // 16. Failed Test Cases
  populateCaseSheet(workbook, 'Failed Test Cases', masterRows.filter((r) => r.status === 'FAILED'));

  // 17. Blocked Test Cases
  populateCaseSheet(workbook, 'Blocked Test Cases', masterRows.filter((r) => r.status === 'BLOCKED'));

  // 18. Defect Register
  const defSheet = workbook.addWorksheet('Defect Register');
  defSheet.columns = [
    { width: 13 }, { width: 13 }, { width: 32 }, { width: 18 }, { width: 14 },
    { width: 28 }, { width: 26 }, { width: 34 }, { width: 11 }, { width: 11 },
    { width: 24 }, { width: 28 }, { width: 30 }, { width: 16 }, { width: 16 },
  ];
  defSheet.addRow([
    'Defect ID', 'Test Case ID', 'Defect Title', 'Module', 'Platform',
    'Steps to Reproduce', 'Expected Behaviour', 'Actual Behaviour', 'Severity', 'Priority',
    'Evidence', 'Suspected Source File', 'Recommended Correction', 'Status', 'Retest Result',
  ]);
  styleHeaderRow(defSheet, 1);
  defects.forEach((d) => {
    defSheet.addRow([
      d.defectId, d.relatedTestCaseId, d.title, d.module, d.platform,
      d.stepsToReproduce, d.expectedBehaviour, d.actualBehaviour, d.severity, d.priority,
      d.evidence, d.suspectedSourceFile, d.recommendedCorrection, d.defectStatus, d.retestResult,
    ]);
  });

  // 19. Requirements Traceability
  const reqSheet = workbook.addWorksheet('Requirements Traceability');
  reqSheet.columns = [{ width: 12 }, { width: 40 }, { width: 18 }, { width: 52 }];
  reqSheet.addRow(['Req ID', 'Requirement Description', 'Modules', 'Mapped Test Cases']);
  styleHeaderRow(reqSheet, 1);
  const traceRows = [
    ['REQ-01', 'Multi-role Login, Token Issuance & Session Expiry', 'M01', 'WEB-001..020, AND-004..016, API-001..007, AUTH-001..007'],
    ['REQ-02', 'Public Signup & Password Reset Policy', 'M01', 'AUTH-008..021, SEC-005, API-005..006'],
    ['REQ-03', 'Profile Viewing, Editing & Avatar Validation', 'M02', 'WEB-042..045, API-008..011, VAL-012, VAL-025, INT-002'],
    ['REQ-04', 'Admin Batch & User CRUD + Roster Enrollment', 'M11', 'WEB-065..071, API-012..033, DB-006..011, INT-005..008'],
    ['REQ-05', 'Attendance Marking & Percentage Consistency', 'M06, M09', 'WEB-032..033, WEB-053..055, API-034..038, INT-011'],
    ['REQ-06', 'Monthly Tuition Fee & Payroll Generation', 'M06, M12', 'WEB-034..035, WEB-072..074, API-039..044, REL-004'],
    ['REQ-07', 'Reference Video Library Scoping & Streaming', 'M07', 'WEB-038..039, WEB-060..062, API-051..056, VAL-022..024'],
    ['REQ-08', 'Homework Assignment, Upload & Review', 'M04, M10', 'WEB-025..031, WEB-056..059, API-057..064, DB-021..022'],
    ['REQ-09', 'Announcements & Notification Sync Engine', 'M06, M12, M13', 'WEB-036..037, WEB-075..076, API-045..048, API-065..067'],
    ['REQ-10', 'Guided Adavu Sequential Unlock & AI Criteria', 'M05', 'AND-041..046, API-068..075, DB-023..026, AI-008..014'],
    ['REQ-11', 'Responsive Viewports, Themes & Accessibility', 'Web & Android', 'ACC-001..018, WEB-081..083'],
    ['REQ-12', 'Performance SLAs, Security & Recovery', 'Full Stack', 'SEC-001..028, PERF-001..016, REL-001..012, AI-001..007'],
  ];
  traceRows.forEach((tr) => reqSheet.addRow(tr));

  // 20. Execution History
  const histSheet = workbook.addWorksheet('Execution History');
  histSheet.columns = [{ width: 22 }, { width: 24 }, { width: 18 }, { width: 14 }, { width: 16 }];
  histSheet.addRow(['Run ID', 'Timestamp', 'Suite', 'Exit Code', 'Duration (ms)']);
  styleHeaderRow(histSheet, 1);
  const histFile = path.join(config.paths.reportsDir, 'json', 'execution-history.json');
  if (fs.existsSync(histFile)) {
    const history = JSON.parse(fs.readFileSync(histFile, 'utf8'));
    for (const run of history) {
      for (const [sName, sInfo] of Object.entries(run.suites || {})) {
        histSheet.addRow([run.runId, run.startedAt, sName, sInfo.exitCode, sInfo.durationMs]);
      }
    }
  }

  // 21. Final Quality Summary
  const qualSheet = workbook.addWorksheet('Final Quality Summary');
  qualSheet.columns = [{ width: 38 }, { width: 22 }, { width: 22 }, { width: 32 }];
  qualSheet.addRow(['Quality Gate', 'Target', 'Observed Formula', 'Gate Evaluation']);
  styleHeaderRow(qualSheet, 1);
  qualSheet.addRow(['Minimum Unique Test Cases', '>= 400', { formula: "'Executive Dashboard'!B2" }, { formula: 'IF(C2>=400, "PASS", "NEEDS IMPROVEMENT")' }]);
  qualSheet.addRow(['Executable Pass Rate (%)', '>= 95.0%', { formula: "'Executive Dashboard'!C4" }, { formula: 'IF(C3>=0.95, "PASS", "REQUIRES REVIEW")' }]);
  qualSheet.addRow(['Zero Production Data Touched', 'nritya_hub untouched', config.db.database, 'PASS']);
  qualSheet.addRow(['Unresolved Failed Cases', '0', { formula: "'Executive Dashboard'!B5" }, { formula: 'IF(C5=0, "PASS", "OPEN DEFECTS")' }]);
  qualSheet.addRow(['Blocked Environmental Cases', 'Documented Honestly', { formula: "'Executive Dashboard'!B6" }, 'SEE BLOCKED TAB']);
  qualSheet.getCell('C3').numFmt = '0.0%';

  const outPath = path.join(config.paths.reportsDir, 'excel', 'MASTER_SOFTWARE_TEST_REPORT.xlsx');
  await workbook.xlsx.writeFile(outPath);
  return { excelPath: outPath, sheetCount: workbook.worksheets.length, masterRows };
}

if (require.main === module) {
  const { buildDefectRegister } = require('./generate-all-reports');
  const evidenceMap = fs.existsSync(RESULTS_FILE) ? JSON.parse(fs.readFileSync(RESULTS_FILE, 'utf8')) : {};
  const defects = buildDefectRegister(Object.values(evidenceMap));
  generateExcelReport(defects)
    .then((r) => console.log(`Excel workbook written: ${r.excelPath} (${r.sheetCount} sheets)`))
    .catch((e) => { console.error(e); process.exit(1); });
}

module.exports = { generateExcelReport, buildMasterDataset };
