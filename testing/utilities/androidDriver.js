'use strict';
const fs = require('fs');
const path = require('path');
const { spawnSync } = require('child_process');
const axios = require('axios');
const { remote } = require('webdriverio');
const { config } = require('../config/env');

async function checkAndroidRuntimeAvailability() {
  const adbPath = path.join(process.env.LOCALAPPDATA || '', 'Android', 'Sdk', 'platform-tools', 'adb.exe');
  if (!fs.existsSync(config.androidAppPath)) {
    return { available: false, reason: `Debug APK missing at ${config.androidAppPath}` };
  }
  if (!fs.existsSync(adbPath)) {
    return { available: false, reason: 'ADB binary not found in Android SDK platform-tools' };
  }
  const res = spawnSync(adbPath, ['devices'], { encoding: 'utf8' });
  const devices = (res.stdout || '')
    .split(/\r?\n/)
    .slice(1)
    .filter((l) => /\tdevice$/.test(l.trim()));
  if (devices.length === 0) {
    return {
      available: false,
      reason: 'No physical Android device connected and no AVD emulator/hypervisor available on host',
    };
  }
  try {
    await axios.get(`${config.appiumServerUrl}/status`, { timeout: 2000 });
  } catch {
    return {
      available: false,
      reason: `ADB device found (${devices[0]}), but Appium server is not listening at ${config.appiumServerUrl}`,
    };
  }
  return { available: true, deviceLine: devices[0].trim() };
}

async function createAndroidDriver() {
  const status = await checkAndroidRuntimeAvailability();
  if (!status.available) {
    return { driver: null, blockedReason: status.reason };
  }
  const driver = await remote({
    hostname: new URL(config.appiumServerUrl).hostname,
    port: Number(new URL(config.appiumServerUrl).port || 4723),
    path: '/',
    logLevel: 'error',
    capabilities: {
      platformName: 'Android',
      'appium:automationName': 'UiAutomator2',
      'appium:deviceName': config.androidDeviceName,
      'appium:app': config.androidAppPath,
      'appium:appPackage': config.androidPackage,
      'appium:appActivity': config.androidActivity,
      'appium:autoGrantPermissions': true,
      'appium:noReset': false,
      'appium:newCommandTimeout': 120,
    },
  });
  return { driver, blockedReason: null };
}

module.exports = {
  checkAndroidRuntimeAvailability,
  createAndroidDriver,
};
