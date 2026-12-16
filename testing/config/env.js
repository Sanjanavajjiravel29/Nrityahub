'use strict';
const path = require('path');
const dotenv = require('dotenv');

const TESTING_ROOT = path.resolve(__dirname, '..');
dotenv.config({ path: path.join(TESTING_ROOT, '.env') });

const config = {
  testingRoot: TESTING_ROOT,
  nodeEnv: process.env.NODE_ENV || 'test',
  webBaseUrl: (process.env.WEB_BASE_URL || 'http://127.0.0.1:5174').replace(/\/+$/, ''),
  apiBaseUrl: (process.env.API_BASE_URL || 'http://127.0.0.1:8090/nrityahub_backend/').replace(/\/+$/, '') + '/',
  aiServiceUrl: (process.env.AI_SERVICE_URL || 'http://127.0.0.1:8091').replace(/\/+$/, ''),
  androidAppPath: path.resolve(TESTING_ROOT, process.env.ANDROID_APP_PATH || '../app/build/outputs/apk/debug/app-debug.apk'),
  androidPackage: process.env.ANDROID_PACKAGE || 'com.simats.nritahub',
  androidActivity: process.env.ANDROID_ACTIVITY || '.MainActivity',
  appiumServerUrl: process.env.APPIUM_SERVER_URL || 'http://127.0.0.1:4723',
  androidDeviceName: process.env.ANDROID_DEVICE_NAME || 'Android Emulator',
  androidPlatformVersion: process.env.ANDROID_PLATFORM_VERSION || '15',
  users: {
    student: {
      email: process.env.TEST_USER_EMAIL || 'qa.student1@nrityahub.test',
      password: process.env.TEST_USER_PASSWORD || 'TestStudent@2026!',
    },
    student2: {
      email: process.env.TEST_STUDENT2_EMAIL || 'qa.student2@nrityahub.test',
      password: process.env.TEST_STUDENT2_PASSWORD || 'TestStudent@2026!',
    },
    instructor: {
      email: process.env.TEST_INSTRUCTOR_EMAIL || 'qa.instructor@nrityahub.test',
      password: process.env.TEST_INSTRUCTOR_PASSWORD || 'TestInstructor@2026!',
    },
    admin: {
      email: process.env.TEST_ADMIN_EMAIL || 'qa.admin@nrityahub.test',
      password: process.env.TEST_ADMIN_PASSWORD || 'TestAdmin@2026!',
    },
  },
  db: {
    host: process.env.TEST_DB_HOST || '127.0.0.1',
    port: Number(process.env.TEST_DB_PORT || 3306),
    database: process.env.TEST_DB_NAME || 'nritya_hub_test',
    user: process.env.TEST_DB_USER || 'root',
    password: process.env.TEST_DB_PASSWORD || '',
  },
  productionDbName: process.env.PRODUCTION_DB_NAME || 'nritya_hub',
  timeout: Number(process.env.TEST_TIMEOUT || 30000),
  browser: (process.env.BROWSER || 'edge').toLowerCase(),
  headless: String(process.env.HEADLESS || 'true').toLowerCase() === 'true',
  paths: {
    androidProjectRoot: path.resolve(TESTING_ROOT, process.env.ANDROID_PROJECT_ROOT || '..'),
    webProjectRoot: process.env.WEB_PROJECT_ROOT || 'C:/Users/SCAD LAB/Desktop/NRITYA HUB/Nrityahub Web/web-app',
    backendProjectRoot: process.env.BACKEND_PROJECT_ROOT || 'C:/xampp/htdocs/nrityahub_backend',
    sandboxBackendRoot: path.join(TESTING_ROOT, '.sandbox-backend', 'nrityahub_backend'),
    reportsDir: path.join(TESTING_ROOT, 'reports'),
    fixturesDir: path.join(TESTING_ROOT, 'fixtures'),
  },
};

function assertIsolatedEnvironment() {
  if (!config.db.database || config.db.database === config.productionDbName) {
    throw new Error(
      `SAFETY STOP: TEST_DB_NAME ("${config.db.database}") matches production database "${config.productionDbName}". Aborting execution.`,
    );
  }
  const prodHostIndicators = ['ngrok', 'nrityahub_backend/'];
  if (config.apiBaseUrl.includes('ngrok') || /^https?:\/\/(localhost|127\.0\.0\.1)\/nrityahub_backend\/?$/i.test(config.apiBaseUrl)) {
    throw new Error(
      `SAFETY STOP: API_BASE_URL ("${config.apiBaseUrl}") points to production/shared Apache or ngrok instead of isolated test backend port. Aborting.`,
    );
  }
  if (!/^https?:\/\/(127\.0\.0\.1|localhost)(:\d+)?/i.test(config.webBaseUrl)) {
    throw new Error(`SAFETY STOP: WEB_BASE_URL ("${config.webBaseUrl}") is not a local test target.`);
  }
  return config;
}

module.exports = {
  config,
  assertIsolatedEnvironment,
};
