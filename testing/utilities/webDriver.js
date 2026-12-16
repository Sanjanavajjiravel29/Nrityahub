'use strict';
const fs = require('fs');
const path = require('path');
const { Builder, By, until } = require('selenium-webdriver');
const edge = require('selenium-webdriver/edge');
const chrome = require('selenium-webdriver/chrome');
const { config } = require('../config/env');

async function createWebDriver(viewport = { width: 1440, height: 900 }) {
  let driver;
  if (config.browser === 'chrome' && fs.existsSync('C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe')) {
    const opts = new chrome.Options();
    if (config.headless) opts.addArguments('--headless=new');
    opts.addArguments('--no-sandbox', '--disable-dev-shm-usage', `--window-size=${viewport.width},${viewport.height}`);
    driver = await new Builder().forBrowser('chrome').setChromeOptions(opts).build();
  } else {
    const opts = new edge.Options();
    const edgeBin = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe';
    if (fs.existsSync(edgeBin)) opts.setEdgeChromiumBinaryPath(edgeBin);
    if (config.headless) opts.addArguments('--headless=new');
    opts.addArguments(
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--disable-gpu',
      `--window-size=${viewport.width},${viewport.height}`,
    );
    const customDriver = path.join(config.testingRoot, 'config', 'drivers', 'msedgedriver.exe');
    const localEdgeDriver = path.join(config.testingRoot, 'node_modules', 'edgedriver', 'bin', 'msedgedriver.exe');
    const driverExe = fs.existsSync(customDriver) ? customDriver : (fs.existsSync(localEdgeDriver) ? localEdgeDriver : null);
    if (driverExe) {
      const service = new edge.ServiceBuilder(driverExe);
      driver = await new Builder().forBrowser('MicrosoftEdge').setEdgeOptions(opts).setEdgeService(service).build();
    } else {
      driver = await new Builder().forBrowser('MicrosoftEdge').setEdgeOptions(opts).build();
    }
  }
  await driver.manage().setTimeouts({ implicit: 0, pageLoad: 30000, script: 15000 });
  return driver;
}

module.exports = {
  createWebDriver,
  By,
  until,
};
