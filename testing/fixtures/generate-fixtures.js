'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../config/env');

function ensureFixtures() {
  const dir = config.paths.fixturesDir;
  fs.mkdirSync(dir, { recursive: true });

  // 1. Minimal valid 1x1 PNG image (for avatar upload tests)
  const pngB64 =
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=';
  fs.writeFileSync(path.join(dir, 'sample-avatar.png'), Buffer.from(pngB64, 'base64'));

  // 2. Minimal valid ISO BMFF / MP4 ftyp+moov stub (< 2 KB, accepted by extension + MIME tests)
  const ftyp = Buffer.from([
    0x00, 0x00, 0x00, 0x18, 0x66, 0x74, 0x79, 0x70, // ftyp
    0x69, 0x73, 0x6f, 0x6d, 0x00, 0x00, 0x02, 0x00, // isom
    0x69, 0x73, 0x6f, 0x6d, 0x6d, 0x70, 0x34, 0x31, // isommp41
    0x00, 0x00, 0x00, 0x08, 0x6d, 0x64, 0x61, 0x74, // mdat
  ]);
  fs.writeFileSync(path.join(dir, 'sample-practice.mp4'), ftyp);
  fs.writeFileSync(path.join(dir, 'sample-reference.mp4'), ftyp);

  // 3. Invalid extension / disguised file for negative upload validation
  fs.writeFileSync(path.join(dir, 'invalid-script.txt'), 'Not a valid video or image payload.');
  fs.writeFileSync(path.join(dir, 'malformed-image.png'), 'CORRUPT_PNG_BYTES_NOT_AN_IMAGE');

  return dir;
}

if (require.main === module) {
  const dir = ensureFixtures();
  console.log('Generated synthetic test fixtures in:', dir);
}

module.exports = { ensureFixtures };
