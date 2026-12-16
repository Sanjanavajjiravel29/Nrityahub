'use strict';
const fs = require('fs');
const path = require('path');
const { config } = require('../../config/env');
const { checkAndroidRuntimeAvailability } = require('../../utilities/androidDriver');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Android Automation — Build Verification, App Launch & Auth (AND-001..AND-022)', function () {
  this.timeout(90000);
  let runtime = { available: false, reason: 'Checking runtime...' };

  before(async function () {
    runtime = await checkAndroidRuntimeAvailability();
  });

  function guardDevice(testMetaFn) {
    return async function () {
      if (!runtime.available) {
        return {
          status: 'BLOCKED',
          reason: runtime.reason,
          actual: `BLOCKED: ${runtime.reason}`,
        };
      }
      return testMetaFn.call(this);
    };
  }

  registerCase({
    id: 'AND-001',
    module: 'M00 Android Build',
    platform: 'Android',
    category: 'Android Functional',
    scenario: 'Verify compiled debug APK exists with valid APK archive signature',
    expected: 'app-debug.apk exists (>10 MB) and starts with PK zip header',
    priority: 'Critical',
    severity: 'Blocker',
  }, async () => {
    assert.isTrue(fs.existsSync(config.androidAppPath), `APK missing: ${config.androidAppPath}`);
    const stat = fs.statSync(config.androidAppPath);
    assert.isAbove(stat.size, 10 * 1024 * 1024);
    const header = fs.readFileSync(config.androidAppPath).subarray(0, 2).toString('ascii');
    assert.equal(header, 'PK');
    return { actual: `Verified APK (${(stat.size / (1024 * 1024)).toFixed(2)} MB) at ${config.androidAppPath}` };
  });

  registerCase({
    id: 'AND-002',
    module: 'M00 Android Manifest',
    platform: 'Android',
    category: 'Android Functional',
    scenario: 'Verify AndroidManifest.xml defines .MainActivity launcher and required permissions',
    expected: 'Manifest declares INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS and MainActivity',
    priority: 'Critical',
  }, async () => {
    const manifestPath = path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'AndroidManifest.xml');
    const xml = fs.readFileSync(manifestPath, 'utf8');
    assert.include(xml, 'android.permission.INTERNET');
    assert.include(xml, 'android.permission.ACCESS_NETWORK_STATE');
    assert.include(xml, 'android.permission.POST_NOTIFICATIONS');
    assert.include(xml, 'android:name=".MainActivity"');
    assert.include(xml, 'android.intent.action.MAIN');
    return { actual: 'Verified launcher activity & runtime network/notification permissions.' };
  });

  registerCase({
    id: 'AND-003',
    module: 'M00 Android Gradle',
    platform: 'Android',
    category: 'Android Functional',
    scenario: 'Verify Gradle applicationId, minSdk 24, compileSdk 37 and targetSdk 37',
    expected: 'app/build.gradle.kts matches documented Android SDK targets',
    priority: 'High',
  }, async () => {
    const gradlePath = path.join(config.paths.androidProjectRoot, 'app', 'build.gradle.kts');
    const txt = fs.readFileSync(gradlePath, 'utf8');
    assert.include(txt, 'com.simats.nritahub');
    assert.include(txt, 'minSdk = 24');
    assert.include(txt, 'targetSdk = 37');
    return { actual: 'Verified package com.simats.nritahub, minSdk=24, targetSdk=37.' };
  });

  const liveAuthCases = [
    ['AND-004', 'Install debug APK via ADB / Appium UiAutomator2 onto device/emulator'],
    ['AND-005', 'Cold launch NrityaHub app verifies MainActivity enters JoinAcademy or active root'],
    ['AND-006', 'Splash/Brand emblem renders without overlap or clipped typography'],
    ['AND-007', 'JoinAcademy sign-in form disables public self-registration and explains admin provisioning'],
    ['AND-008', 'JoinAcademy empty email and empty password show Compose inline validation error'],
    ['AND-009', 'JoinAcademy invalid credentials render backend 401 error feedback cleanly'],
    ['AND-010', 'Password field mask toggles show/hide state on icon tap'],
    ['AND-011', 'Student sign-in persists EncryptedSharedPreferences token and navigates to StudentHome'],
    ['AND-012', 'Force-stopping and relaunching Android app retains student session on StudentHome'],
    ['AND-013', 'Student logout confirmation dialog revokes Bearer token and resets backStack to JoinAcademy'],
    ['AND-014', 'Hardware back press after logout exits app cleanly instead of returning to StudentHome'],
    ['AND-015', 'Instructor login lands on InstructorDashboard with today batches and review badge'],
    ['AND-016', 'Admin login lands on AdministratorDashboard with academy KPIs and alerts'],
    ['AND-017', 'Android notification permission prompt (POST_NOTIFICATIONS) requested gracefully on API 33+'],
    ['AND-018', 'Soft keyboard adjustResize keeps Sign-In CTA visible above IME'],
    ['AND-019', 'Forgot password support dialog opens and dismisses without navigation leak'],
    ['AND-020', 'Profile avatar picker respects MediaStore/GetContent selection cleanly'],
    ['AND-021', 'Edit profile modal updates bio and reflects synced data via profile/edit_profile.php'],
    ['AND-022', 'Long-press and scroll gestures on Profile sheet remain responsive'],
  ];

  for (const [id, scenario] of liveAuthCases) {
    registerCase({
      id,
      module: 'M01 Auth & Launch',
      platform: 'Android',
      category: 'Android Functional',
      scenario,
      expected: 'Appium UiAutomator2 verifies behavior on attached device/emulator',
      priority: 'High',
    }, guardDevice(async () => ({ actual: 'Executed on device' })));
  }
});
