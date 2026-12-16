'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../config/env');

const MINIMUMS = {
  WEB: 80,
  AND: 80,
  API: 70,
  DB: 25,
  INT: 30,
  VAL: 30,
  AUTH: 20,
  SEC: 25,
  PERF: 15,
  ACC: 15,
  REL: 10,
  AI: 0,
};

function scanTestInventory() {
  const testsRoot = path.join(config.testingRoot, 'tests');
  const seen = new Map();
  const counts = {};
  for (const k of Object.keys(MINIMUMS)) counts[k] = 0;

  function walk(dir) {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const full = path.join(dir, entry.name);
      if (entry.isDirectory()) walk(full);
      else if (entry.isFile() && entry.name.endsWith('.test.js')) {
        const text = fs.readFileSync(full, 'utf8');
        const matches = text.match(/['"`]((?:WEB|AND|API|DB|INT|VAL|AUTH|SEC|PERF|ACC|REL|AI)-\d{3})['"`]/g) || [];
        const uniqueInFile = new Set(matches.map((m) => m.slice(1, -1)));
        for (const id of uniqueInFile) {
          if (seen.has(id)) {
            throw new Error(`Duplicate Test ID detected: ${id} in ${full} and ${seen.get(id)}`);
          }
          seen.set(id, path.relative(config.testingRoot, full));
          const prefix = id.split('-')[0];
          counts[prefix] = (counts[prefix] || 0) + 1;
        }
      }
    }
  }

  walk(testsRoot);
  return { totalUnique: seen.size, counts, seen };
}

if (require.main === module) {
  const inv = scanTestInventory();
  console.log('=== Test Inventory & Coverage Verification ===');
  let ok = true;
  for (const [prefix, min] of Object.entries(MINIMUMS)) {
    const actual = inv.counts[prefix] || 0;
    const pass = actual >= min;
    if (!pass) ok = false;
    console.log(`  ${prefix.padEnd(5)} : ${String(actual).padStart(3)} / min ${String(min).padStart(3)} [${pass ? 'OK' : 'SHORT'}]`);
  }
  console.log(`  TOTAL : ${inv.totalUnique} unique test cases (required >= 400) [${inv.totalUnique >= 400 ? 'OK' : 'SHORT'}]`);
  if (!ok || inv.totalUnique < 400) {
    process.exit(1);
  }
}

module.exports = { scanTestInventory, MINIMUMS };
