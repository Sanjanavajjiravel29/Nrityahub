'use strict';
const axios = require('axios');
const { config, assertIsolatedEnvironment } = require('../config/env');

function createApiClient(token = null, timeoutMs = config.timeout) {
  assertIsolatedEnvironment();
  const instance = axios.create({
    baseURL: config.apiBaseUrl,
    timeout: timeoutMs,
    validateStatus: () => true,
  });

  instance.interceptors.request.use((req) => {
    req.metadata = { startTime: Date.now() };
    if (token && !req.headers.Authorization) {
      req.headers.Authorization = `Bearer ${token}`;
    }
    return req;
  });

  instance.interceptors.response.use((res) => {
    const start = res.config?.metadata?.startTime || Date.now();
    res.durationMs = Date.now() - start;
    return res;
  });

  return instance;
}

function sanitizeForEvidence(value) {
  if (value === null || value === undefined) return value;
  if (typeof value === 'string') {
    return value.replace(/(Bearer\s+)[A-Za-z0-9._\-]+/gi, '$1***REDACTED***');
  }
  if (Array.isArray(value)) {
    return value.map(sanitizeForEvidence);
  }
  if (typeof value === 'object') {
    const out = {};
    for (const [k, v] of Object.entries(value)) {
      if (/password|token|authorization|secret|cookie/i.test(k)) {
        out[k] = v ? '***REDACTED***' : v;
      } else {
        out[k] = sanitizeForEvidence(v);
      }
    }
    return out;
  }
  return value;
}

async function loginAs(roleOrCreds) {
  const creds = typeof roleOrCreds === 'string' ? config.users[roleOrCreds] : roleOrCreds;
  const client = createApiClient();
  const res = await client.post('auth/login.php', {
    identifier: creds.email,
    password: creds.password,
  });
  return res;
}

module.exports = {
  createApiClient,
  loginAs,
  sanitizeForEvidence,
};
