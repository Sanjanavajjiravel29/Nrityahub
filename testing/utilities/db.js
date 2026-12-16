'use strict';
const mysql = require('mysql2/promise');
const { config, assertIsolatedEnvironment } = require('../config/env');

let pool = null;

function getTestPool() {
  assertIsolatedEnvironment();
  if (!pool) {
    pool = mysql.createPool({
      host: config.db.host,
      port: config.db.port,
      user: config.db.user,
      password: config.db.password,
      database: config.db.database,
      waitForConnections: true,
      connectionLimit: 10,
      charset: 'utf8mb4',
    });
  }
  return pool;
}

async function getRootConnection() {
  assertIsolatedEnvironment();
  return mysql.createConnection({
    host: config.db.host,
    port: config.db.port,
    user: config.db.user,
    password: config.db.password,
    multipleStatements: true,
    charset: 'utf8mb4',
  });
}

async function closeTestPool() {
  if (pool) {
    await pool.end();
    pool = null;
  }
}

module.exports = {
  getTestPool,
  getRootConnection,
  closeTestPool,
};
