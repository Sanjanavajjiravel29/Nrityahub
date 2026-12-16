'use strict';
const { assert } = require('chai');
const { recordTestOutcome } = require('./evidence');

/**
 * Wraps Mocha `it()` with standardized project ID metadata, timing capture,
 * BLOCKED support (when an external runtime dependency such as Android Emulator is unavailable),
 * and automatic evidence logging for Excel/HTML master consolidation.
 */
function registerCase(meta, testFn) {
  const fullTitle = `${meta.id} | ${meta.scenario}`;
  return it(fullTitle, async function () {
    const start = Date.now();
    try {
      const result = await testFn.call(this);
      const durationMs = Date.now() - start;
      if (result && result.status === 'BLOCKED') {
        recordTestOutcome({
          id: meta.id,
          module: meta.module,
          platform: meta.platform,
          category: meta.category,
          scenario: meta.scenario,
          preconditions: meta.preconditions || '',
          testData: meta.testData || '',
          steps: meta.steps || '',
          expectedResult: meta.expected || '',
          actualResult: result.actual || result.reason || 'Blocked by unavailable environment prerequisite.',
          status: 'BLOCKED',
          priority: meta.priority || 'Medium',
          severity: meta.severity || 'Major',
          durationMs,
          evidencePath: result.evidencePath || '',
          defectRef: '',
          remarks: result.reason || 'Environment prerequisite unavailable',
          sourceFile: meta.sourceFile || '',
        });
        this.skip();
        return;
      }

      recordTestOutcome({
        id: meta.id,
        module: meta.module,
        platform: meta.platform,
        category: meta.category,
        scenario: meta.scenario,
        preconditions: meta.preconditions || '',
        testData: meta.testData || '',
        steps: meta.steps || '',
        expectedResult: meta.expected || '',
        actualResult: (result && result.actual) || meta.expected || 'Verified as expected.',
        status: 'PASSED',
        priority: meta.priority || 'Medium',
        severity: meta.severity || 'Major',
        durationMs,
        evidencePath: (result && result.evidencePath) || '',
        defectRef: '',
        remarks: (result && result.remarks) || '',
        sourceFile: meta.sourceFile || '',
      });
    } catch (err) {
      const durationMs = Date.now() - start;
      // If Mocha skipped externally
      if (err && err.message && err.message.includes('sync skip')) {
        throw err;
      }
      recordTestOutcome({
        id: meta.id,
        module: meta.module,
        platform: meta.platform,
        category: meta.category,
        scenario: meta.scenario,
        preconditions: meta.preconditions || '',
        testData: meta.testData || '',
        steps: meta.steps || '',
        expectedResult: meta.expected || '',
        actualResult: err && err.message ? err.message : String(err),
        status: 'FAILED',
        priority: meta.priority || 'High',
        severity: meta.severity || 'High',
        durationMs,
        evidencePath: (err && err.evidencePath) || '',
        defectRef: '',
        remarks: err && err.stack ? err.stack.split('\n').slice(0, 2).join(' ') : '',
        sourceFile: meta.sourceFile || '',
      });
      throw err;
    }
  });
}

module.exports = {
  registerCase,
  assert,
};
