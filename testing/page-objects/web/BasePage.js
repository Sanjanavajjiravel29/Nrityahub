'use strict';
const { By, until } = require('selenium-webdriver');
const { config } = require('../../config/env');
const { saveWebScreenshot } = require('../../utilities/evidence');

class BasePage {
  constructor(driver) {
    this.driver = driver;
  }

  async open(routePath = '/') {
    const cleanPath = routePath.startsWith('/') ? routePath : `/${routePath}`;
    await this.driver.get(`${config.webBaseUrl}${cleanPath}`);
  }

  async waitFor(locator, timeoutMs = 15000) {
    const deadline = Date.now() + timeoutMs;
    let lastErr = null;
    while (Date.now() < deadline) {
      try {
        const els = await this.driver.findElements(locator);
        for (const el of els) {
          if (await el.isDisplayed()) {
            return el;
          }
        }
      } catch (err) {
        lastErr = err;
      }
      await this.driver.sleep(100);
    }
    const el = await this.driver.wait(until.elementLocated(locator), 1000).catch((e) => {
      throw lastErr || e;
    });
    await this.driver.wait(until.elementIsVisible(el), 1000);
    return el;
  }

  async waitDialogText(minLen = 10, timeoutMs = 10000) {
    let captured = '';
    await this.driver.wait(async () => {
      try {
        const dlgs = await this.driver.findElements(By.css('[role="dialog"]'));
        if (!dlgs.length) return false;
        const txt = (await dlgs[0].getText()) || '';
        const inner = txt.trim().length >= minLen
          ? txt
          : await this.driver.executeScript("return (document.querySelector('[role=\"dialog\"]')?.innerText || '').trim();");
        if (inner && inner.length >= minLen) {
          captured = inner;
          return true;
        }
        return false;
      } catch {
        return false;
      }
    }, timeoutMs);
    return captured;
  }

  async waitLocated(locator, timeoutMs = 15000) {
    return this.driver.wait(until.elementLocated(locator), timeoutMs);
  }

  async waitUrlContains(fragment, timeoutMs = 15000) {
    await this.driver.wait(until.urlContains(fragment), timeoutMs);
  }

  async click(locator, timeoutMs = 15000) {
    for (let attempt = 0; attempt < 3; attempt += 1) {
      try {
        const el = await this.waitFor(locator, timeoutMs);
        await this.driver.executeScript('arguments[0].scrollIntoView({block:"center", inline:"nearest"});', el);
        await this.driver.sleep(60);
        try {
          await el.click();
        } catch (clickErr) {
          if (clickErr.name === 'ElementClickInterceptedError' || (clickErr.message || '').includes('intercepted')) {
            await this.driver.executeScript('arguments[0].click();', el);
          } else {
            throw clickErr;
          }
        }
        return el;
      } catch (err) {
        if ((err.name === 'StaleElementReferenceError' || (err.message || '').includes('stale')) && attempt < 2) {
          await this.driver.sleep(120);
          continue;
        }
        throw err;
      }
    }
  }

  async type(locator, text, clearFirst = true) {
    for (let attempt = 0; attempt < 2; attempt += 1) {
      try {
        const el = await this.waitFor(locator);
        if (clearFirst) {
          await el.clear();
        }
        await el.sendKeys(text);
        return el;
      } catch (err) {
        if ((err.name === 'StaleElementReferenceError' || (err.message || '').includes('stale')) && attempt === 0) {
          await this.driver.sleep(100);
          continue;
        }
        throw err;
      }
    }
  }

  async textOf(locator) {
    for (let attempt = 0; attempt < 2; attempt += 1) {
      try {
        const el = await this.waitFor(locator);
        return await el.getText();
      } catch (err) {
        if ((err.name === 'StaleElementReferenceError' || (err.message || '').includes('stale')) && attempt === 0) {
          await this.driver.sleep(100);
          continue;
        }
        throw err;
      }
    }
  }

  async isPresent(locator) {
    const found = await this.driver.findElements(locator);
    return found.length > 0;
  }

  async currentUrl() {
    return this.driver.getCurrentUrl();
  }

  async title() {
    return this.driver.getTitle();
  }

  async setViewport(width, height) {
    await this.driver.manage().window().setRect({ width, height, x: 0, y: 0 });
  }

  async hasHorizontalOverflow() {
    return this.driver.executeScript(
      'return document.documentElement.scrollWidth > window.innerWidth + 2;',
    );
  }

  async getBodyText() {
    for (let attempt = 0; attempt < 3; attempt += 1) {
      try {
        const body = await this.driver.findElement(By.tagName('body'));
        return await body.getText();
      } catch (err) {
        if ((err.name === 'StaleElementReferenceError' || (err.message || '').includes('stale')) && attempt < 2) {
          await this.driver.sleep(100);
          continue;
        }
        throw err;
      }
    }
  }

  async screenshot(testId, slug) {
    return saveWebScreenshot(this.driver, testId, slug);
  }
}

module.exports = { BasePage, By, until };
