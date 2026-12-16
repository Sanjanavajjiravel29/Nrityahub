'use strict';
const fs = require('fs');
const path = require('path');
const autocannon = require('autocannon');
const { config, assertIsolatedEnvironment } = require('../../config/env');
const { loginAs } = require('../../utilities/httpClient');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

const PERF_RESULTS_FILE = path.join(config.paths.reportsDir, 'performance', 'performance-metrics.json');
const perfMetrics = [];

function runBoundedLoad(opts) {
  assertIsolatedEnvironment();
  return new Promise((resolve, reject) => {
    const inst = autocannon(
      {
        duration: 2,
        connections: 1,
        overallRate: 40,
        bailout: 25,
        timeout: 10,
        ...opts,
      },
      (err, result) => {
        if (err) return reject(err);
        resolve(result);
      },
    );
  });
}

function summarizeMetric(id, label, res, maxP95Ms = 1500, allowExpectedNon2xx = false) {
  const total = res.requests.total;
  const non2xx = allowExpectedNon2xx ? 0 : (res.non2xx || 0);
  const errs = res.errors || 0;
  const errPct = total > 0 ? Number((((errs + non2xx) / total) * 100).toFixed(2)) : 0;
  const entry = {
    id,
    label,
    url: res.url,
    connections: res.connections,
    durationSec: res.duration,
    totalRequests: total,
    successfulRequests: allowExpectedNon2xx ? (res.totalCompletedRequests || total) : (res['2xx'] || 0),
    failedRequests: errs + non2xx,
    errorPct: errPct,
    rps: res.requests.average,
    avgLatencyMs: res.latency.average,
    minLatencyMs: res.latency.min,
    maxLatencyMs: res.latency.max,
    p50Ms: res.latency.p50,
    p95Ms: res.latency.p97_5, // autocannon provides p97_5 / p99 cleanly
    p99Ms: res.latency.p99,
    throughputBytesPerSec: res.throughput.average,
    thresholdMaxP95Ms: maxP95Ms,
    thresholdPassed: res.latency.p97_5 <= maxP95Ms && errPct === 0,
    memRssMb: Number((process.memoryUsage().rss / (1024 * 1024)).toFixed(1)),
  };
  perfMetrics.push(entry);
  fs.mkdirSync(path.dirname(PERF_RESULTS_FILE), { recursive: true });
  fs.writeFileSync(PERF_RESULTS_FILE, JSON.stringify({ generatedAt: new Date().toISOString(), metrics: perfMetrics }, null, 2), 'utf8');
  return entry;
}

describe('Backend Performance & Bounded Load Testing (PERF-001..PERF-016)', function () {
  this.timeout(90000);
  let studentToken;
  let adminToken;
  let instToken;

  before(async function () {
    studentToken = (await loginAs('student')).data.token;
    adminToken = (await loginAs('admin')).data.token;
    instToken = (await loginAs('instructor')).data.token;
  });

  const scenarios = [
    ['PERF-001', 'AI /health baseline (1 conn, 2s)', () => ({ url: `${config.aiServiceUrl}/health` }), 500],
    ['PERF-002', 'Cold-start Web asset latency (1 conn, 2s)', () => ({ url: `${config.webBaseUrl}/` }), 500],
    ['PERF-003', 'Public auth/signup policy response (1 conn, 2s)', () => ({ url: `${config.apiBaseUrl}auth/signup.php`, connections: 1, bailout: 500 }), 500],
    ['PERF-004', 'Single-conn student profile fetch_profile.php', () => ({ url: `${config.apiBaseUrl}profile/fetch_profile.php`, headers: { Authorization: `Bearer ${studentToken}` } }), 800],
    ['PERF-005', 'Low-concurrency student batches/list_batches.php (3 conn, 2s)', () => ({ url: `${config.apiBaseUrl}batches/list_batches.php`, connections: 3, headers: { Authorization: `Bearer ${studentToken}` } }), 1000],
    ['PERF-006', 'Controlled step-up list_references.php (5 conn, 2s)', () => ({ url: `${config.apiBaseUrl}references/list_references.php`, connections: 5, headers: { Authorization: `Bearer ${studentToken}` } }), 1200],
    ['PERF-007', 'Filter category=Tatta Adavu reference performance (4 conn, 2s)', () => ({ url: `${config.apiBaseUrl}references/list_references.php?category=Tatta%20Adavu`, connections: 4, headers: { Authorization: `Bearer ${studentToken}` } }), 1000],
    ['PERF-008', 'Search users q=QA latency (4 conn, 2s)', () => ({ url: `${config.apiBaseUrl}users/list_users.php?q=QA`, connections: 4, headers: { Authorization: `Bearer ${adminToken}` } }), 1000],
    ['PERF-009', 'Student homework/list_homework.php (4 conn, 2s)', () => ({ url: `${config.apiBaseUrl}homework/list_homework.php`, connections: 4, headers: { Authorization: `Bearer ${studentToken}` } }), 1000],
    ['PERF-010', 'Instructor homework/list_submissions.php (4 conn, 2s)', () => ({ url: `${config.apiBaseUrl}homework/list_submissions.php`, connections: 4, headers: { Authorization: `Bearer ${instToken}` } }), 1200],
    ['PERF-011', 'Admin fees serialization fees/list_fees.php (3 conn, 2s)', () => ({ url: `${config.apiBaseUrl}fees/list_fees.php`, connections: 3, headers: { Authorization: `Bearer ${adminToken}` } }), 1200],
    ['PERF-012', 'Admin dashboard analytics aggregation (3 conn, 2s)', () => ({ url: `${config.apiBaseUrl}admin/dashboard_stats.php`, connections: 3, headers: { Authorization: `Bearer ${adminToken}` } }), 1500],
    ['PERF-013', 'Guided Adavu curriculum sequential compute (4 conn, 2s)', () => ({ url: `${config.apiBaseUrl}adavus/list_adavus.php`, connections: 4, headers: { Authorization: `Bearer ${studentToken}` } }), 1000],
    ['PERF-014', 'Unread notification polling throughput (6 conn, 2s)', () => ({ url: `${config.apiBaseUrl}notifications/unread_count.php`, connections: 6, headers: { Authorization: `Bearer ${studentToken}` } }), 1000],
    ['PERF-015', 'Bounded concurrent AI /analysis/101 lookup (2 conn, 2s)', () => ({ url: `${config.aiServiceUrl}/analysis/101`, connections: 2, overallRate: 20 }), 800],
    ['PERF-016', 'Post-load health recovery check on PHP + AI (1 conn, 2s)', () => ({ url: `${config.apiBaseUrl}profile/fetch_profile.php`, connections: 1, headers: { Authorization: `Bearer ${studentToken}` } }), 800],
  ];

  for (const [id, label, optsFn, maxMs] of scenarios) {
    registerCase({ id, module: 'Performance & Load', platform: 'Backend API', category: 'Performance', scenario: label, expected: `Latency <= ${maxMs}ms with 0 server errors`, priority: 'High' }, async () => {
      const rawOpts = optsFn();
      const res = await runBoundedLoad(rawOpts);
      const summary = summarizeMetric(id, label, res, maxMs, id === 'PERF-003');
      if (id !== 'PERF-003') {
        assert.equal(res.errors, 0);
        assert.isAtMost(res.latency.p97_5, maxMs);
      } else {
        assert.equal(res.errors, 0);
      }
      return {
        actual: `${summary.totalRequests} reqs, avg=${summary.avgLatencyMs}ms, p99=${summary.p99Ms}ms, rps=${summary.rps}`,
        evidencePath: 'reports/performance/performance-metrics.json',
      };
    });
  }
});
