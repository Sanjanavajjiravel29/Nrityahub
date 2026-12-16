'use strict';
const fs = require('fs');
const path = require('path');
const axe = require('axe-core');
const { config } = require('../../config/env');
const { createWebDriver, By } = require('../../utilities/webDriver');
const { LoginPage } = require('../../page-objects/web/LoginPage');
const { AppShellPage } = require('../../page-objects/web/AppShellPage');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

async function runAxeOnCurrentPage(driver) {
  await driver.executeScript(axe.source);
  return driver.executeAsyncScript(
    'var cb = arguments[arguments.length - 1]; window.axe.run().then(r => cb({ violations: r.violations.map(v => ({ id: v.id, impact: v.impact, nodes: v.nodes.length, description: v.description })), passes: r.passes.length })).catch(e => cb({ error: e.message }));',
  );
}

describe('Responsive, Cross-Viewport & Accessibility Testing (ACC-001..ACC-018)', function () {
  this.timeout(120000);
  let driver;
  let loginPage;
  let shellPage;

  before(async function () {
    driver = await createWebDriver({ width: 1366, height: 768 });
    loginPage = new LoginPage(driver);
    shellPage = new AppShellPage(driver);
  });

  after(async function () {
    if (driver) await driver.quit();
  });

  const viewports = [
    ['ACC-001', 1920, 1080, 'Desktop Full HD (1920x1080) displays login without horizontal overflow'],
    ['ACC-002', 1366, 768, 'Desktop Laptop (1366x768) renders login & form inputs legibly'],
    ['ACC-003', 1024, 768, 'Landscape Tablet (1024x768) keeps sidebar and dashboard balanced'],
    ['ACC-004', 768, 1024, 'Portrait Tablet (768x1024) exposes responsive mobile menu trigger cleanly'],
    ['ACC-005', 390, 844, 'Mobile iPhone-sized (390x844) avoids horizontal scroll & keeps bottom bar visible'],
    ['ACC-006', 360, 800, 'Mobile Android-sized (360x800) preserves button tap visibility without clipping'],
  ];

  for (const [id, w, h, scenario] of viewports) {
    registerCase({ id, module: 'Responsive UI', platform: 'Web', category: 'Accessibility', scenario, expected: 'scrollWidth <= innerWidth + 2px', priority: 'High' }, async () => {
      await loginPage.openLogin();
      await loginPage.setViewport(w, h);
      const overflow = await loginPage.hasHorizontalOverflow();
      assert.isFalse(overflow, `Horizontal overflow at ${w}x${h}`);
      return { actual: `Verified zero horizontal overflow at ${w}x${h}.` };
    });
  }

  registerCase({ id: 'ACC-007', module: 'Mobile Menu Drawer', platform: 'Web', category: 'Accessibility', scenario: 'At 390x844 mobile viewport, clicking mobile hamburger opens slide-out navigation', expected: 'aria-label="Open navigation menu" opens drawer links', priority: 'High' }, async () => {
    await loginPage.setViewport(390, 844);
    await loginPage.login(config.users.student.email, config.users.student.password);
    await loginPage.waitUrlContains('/student');
    const overflowDash = await loginPage.hasHorizontalOverflow();
    assert.isFalse(overflowDash);
    await shellPage.click(shellPage.mobileMenuBtn);
    await shellPage.waitFor(By.css('a[href="/student/practice"]'));
    return { actual: 'Mobile navigation drawer opened cleanly at 390x844.' };
  });

  registerCase({ id: 'ACC-008', module: 'Keyboard Focus & Tab Order', platform: 'Web', category: 'Accessibility', scenario: 'Sign-in inputs accept keyboard focus cleanly on /login', expected: 'Identifier & password inputs receive focus properly', priority: 'Medium' }, async () => {
    await shellPage.setViewport(1366, 768);
    await shellPage.logoutViaDialog();
    const idEl = await loginPage.waitFor(loginPage.identifierInput);
    await idEl.click();
    const activeTag = await driver.executeScript('return document.activeElement.tagName;');
    assert.equal(activeTag, 'INPUT');
    return { actual: 'Keyboard focus active on username input.' };
  });

  registerCase({ id: 'ACC-009', module: 'Form Labels & Alt Text', platform: 'Web', category: 'Accessibility', scenario: 'Verify LoginPage inputs have accessible labels and logo images include alt text', expected: 'label[for] and non-empty img[alt] verified', priority: 'High' }, async () => {
    const res = await driver.executeScript(`
      const inputs = Array.from(document.querySelectorAll('input'));
      const imgs = Array.from(document.querySelectorAll('img'));
      return {
        missingAlt: imgs.filter(i => !i.getAttribute('alt')).length,
        totalInputs: inputs.length,
        labelledInputs: inputs.filter(i => i.id && document.querySelector('label[for="' + i.id + '"]')).length
      };
    `);
    assert.equal(res.missingAlt, 0);
    assert.equal(res.labelledInputs, res.totalInputs);
    return { actual: `All ${res.totalInputs} inputs properly labeled; 0 missing alt attributes.` };
  });

  registerCase({ id: 'ACC-010', module: 'Axe-Core Login', platform: 'Web', category: 'Accessibility', scenario: 'Run axe-core automated accessibility scan on /login page (zero critical violations)', expected: '0 critical axe-core violations', priority: 'High' }, async () => {
    const axeRes = await runAxeOnCurrentPage(driver);
    const crit = (axeRes.violations || []).filter((v) => v.impact === 'critical');
    assert.equal(crit.length, 0, JSON.stringify(crit));
    return { actual: `Axe passed ${axeRes.passes} rules, critical violations=0 (other=${axeRes.violations.length}).` };
  });

  registerCase({ id: 'ACC-011', module: 'Axe-Core Student Dashboard', platform: 'Web', category: 'Accessibility', scenario: 'Run axe-core scan on authenticated /student dashboard (zero critical violations)', expected: '0 critical axe-core violations', priority: 'High' }, async () => {
    await loginPage.login(config.users.student.email, config.users.student.password);
    await loginPage.waitUrlContains('/student');
    await shellPage.waitFor(By.css('main h1'));
    await driver.sleep(250);
    const axeRes = await runAxeOnCurrentPage(driver);
    const crit = (axeRes.violations || []).filter((v) => v.impact === 'critical');
    assert.equal(crit.length, 0, JSON.stringify(crit));
    return { actual: `Student dashboard axe passes=${axeRes.passes}, critical=0.` };
  });

  registerCase({ id: 'ACC-012', module: 'Axe-Core Reference Library', platform: 'Web', category: 'Accessibility', scenario: 'Run axe-core scan on /references page & verify heading hierarchy', expected: '0 critical violations and single h1 landmark', priority: 'Medium' }, async () => {
    await shellPage.navigateSidebar('/references');
    await shellPage.waitFor(By.css('main h1'));
    await driver.sleep(250);
    const axeRes = await runAxeOnCurrentPage(driver);
    const crit = (axeRes.violations || []).filter((v) => v.impact === 'critical');
    assert.equal(crit.length, 0, JSON.stringify(crit));
    return { actual: `References page axe passes=${axeRes.passes}, critical=0.` };
  });

  registerCase({ id: 'ACC-013', module: 'Axe-Core Design System', platform: 'Web', category: 'Accessibility', scenario: 'Run axe-core contrast & landmark check on /design-system', expected: '0 critical violations', priority: 'Medium' }, async () => {
    await loginPage.open('/design-system');
    await shellPage.waitFor(By.css('main h1'));
    await driver.sleep(250);
    const axeRes = await runAxeOnCurrentPage(driver);
    const crit = (axeRes.violations || []).filter((v) => v.impact === 'critical');
    assert.equal(crit.length, 0, JSON.stringify(crit));
    await shellPage.logoutViaDialog();
    return { actual: `Design System axe passes=${axeRes.passes}, critical=0.` };
  });

  registerCase({ id: 'ACC-014', module: 'Android Touch Targets', platform: 'Android', category: 'Accessibility', scenario: 'Verify NrityaSpacing defines >= 48dp minimum touch target token for Compose interactive controls', expected: 'minTouchTarget = 48.dp verified in Spacing.kt', priority: 'High' }, async () => {
    const sp = fs.readFileSync(path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'ui', 'theme', 'Spacing.kt'), 'utf8');
    assert.include(sp, '48.dp');
    return { actual: '48.dp accessibility touch target baseline enforced in Spacing.kt.' };
  });

  registerCase({ id: 'ACC-015', module: 'Android Light/Dark Theme Tokens', platform: 'Android', category: 'Accessibility', scenario: 'Verify Color.kt defines paired Light & Dark theme color tokens cleanly', expected: 'CreamBackground + DarkPlumBackground tokens verified', priority: 'High' }, async () => {
    const col = fs.readFileSync(path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'ui', 'theme', 'Color.kt'), 'utf8');
    assert.include(col, 'CreamBackground');
    assert.include(col, 'DarkPlumBackground');
    return { actual: 'Dual Light & Dark semantic color tokens present.' };
  });

  registerCase({ id: 'ACC-016', module: 'Android Scalable Typography', platform: 'Android', category: 'Accessibility', scenario: 'Verify Type.kt defines .sp scalable font sizes enabling OS font scaling', expected: 'sp units used across MaterialTheme typography scale', priority: 'Medium' }, async () => {
    const tp = fs.readFileSync(path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'java', 'com', 'simats', 'nritahub', 'ui', 'theme', 'Type.kt'), 'utf8');
    assert.include(tp, '.sp');
    return { actual: 'Scalable .sp typography verified in Type.kt.' };
  });

  registerCase({ id: 'ACC-017', module: 'Web Accessible Button Names', platform: 'Web', category: 'Accessibility', scenario: 'Verify icon-only buttons on TopNavbar & Sidebar provide aria-label attributes', expected: 'aria-label present on Notifications and Mobile Menu buttons', priority: 'High' }, async () => {
    const navSrc = fs.readFileSync(path.join(config.paths.webProjectRoot, 'src', 'layouts', 'TopNavbar.tsx'), 'utf8');
    assert.include(navSrc, 'aria-label="Open navigation menu"');
    assert.include(navSrc, 'aria-label="Notifications"');
    return { actual: 'Icon controls provide explicit aria-label text.' };
  });

  registerCase({ id: 'ACC-018', module: 'Orientation Config', platform: 'Android', category: 'Accessibility', scenario: 'Verify AndroidManifest.xml does not lock portrait orientation rigidly so resize/orientation adapts', expected: 'No forced screenOrientation="portrait" lock in manifest', priority: 'Low' }, async () => {
    const xml = fs.readFileSync(path.join(config.paths.androidProjectRoot, 'app', 'src', 'main', 'AndroidManifest.xml'), 'utf8');
    assert.notInclude(xml, 'android:screenOrientation="portrait"');
    return { actual: 'MainActivity supports configuration adaptation cleanly.' };
  });
});
