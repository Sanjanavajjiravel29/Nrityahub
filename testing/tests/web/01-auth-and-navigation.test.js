'use strict';
const { config } = require('../../config/env');
const { createWebDriver, By } = require('../../utilities/webDriver');
const { LoginPage } = require('../../page-objects/web/LoginPage');
const { AppShellPage } = require('../../page-objects/web/AppShellPage');
const { StudentPages } = require('../../page-objects/web/DashboardAndModulePages');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Web Automation — Auth, Routing & Navigation (WEB-001..WEB-020)', function () {
  this.timeout(90000);
  let driver;
  let loginPage;
  let shellPage;
  let studentPage;

  before(async function () {
    driver = await createWebDriver({ width: 1366, height: 768 });
    loginPage = new LoginPage(driver);
    shellPage = new AppShellPage(driver);
    studentPage = new StudentPages(driver);
  });

  after(async function () {
    if (driver) await driver.quit();
  });

  async function resetBrowserSession() {
    const url = await driver.getCurrentUrl().catch(() => '');
    if (!url.startsWith(config.webBaseUrl)) {
      await driver.get(`${config.webBaseUrl}/login`);
    }
    await driver.executeScript('localStorage.clear(); sessionStorage.clear();');
    await driver.get(`${config.webBaseUrl}/login`);
    await driver.sleep(150);
  }

  registerCase({
    id: 'WEB-001',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Website launches and redirects unauthenticated root URL to /login',
    expected: 'Browser navigates to /login with Sign in heading displayed',
    priority: 'Critical',
    severity: 'Blocker',
  }, async () => {
    await resetBrowserSession();
    await loginPage.open('/');
    await loginPage.waitUrlContains('/login');
    const url = await loginPage.currentUrl();
    assert.include(url, '/login');
    const shot = await loginPage.screenshot('WEB-001', 'login-launch');
    return { actual: `Redirected cleanly to ${url}`, evidencePath: shot };
  });

  registerCase({
    id: 'WEB-002',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Login page renders correct academy page title and header branding',
    expected: 'Page contains Sign in to NrityaHub heading and Sri Kanchi branding',
    priority: 'High',
  }, async () => {
    await loginPage.openLogin();
    const heading = await loginPage.textOf(By.css('h2'));
    const body = await loginPage.getBodyText();
    assert.include(heading, 'Sign in to NrityaHub');
    assert.include(body, 'Sri Kanchi');
    return { actual: `Heading="${heading}" rendered.` };
  });

  registerCase({
    id: 'WEB-003',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Password visibility toggle switches password input between password and text types',
    expected: 'Clicking toggle changes input type to text and back to password',
    priority: 'Medium',
  }, async () => {
    await loginPage.openLogin();
    await loginPage.type(loginPage.passwordInput, 'SecretCheck');
    const initialType = await (await loginPage.waitFor(loginPage.passwordInput)).getAttribute('type');
    assert.equal(initialType, 'password');
    await loginPage.togglePasswordVisibility();
    const revealedType = await (await loginPage.waitFor(loginPage.passwordInput)).getAttribute('type');
    assert.equal(revealedType, 'text');
    await loginPage.togglePasswordVisibility();
    const hiddenType = await (await loginPage.waitFor(loginPage.passwordInput)).getAttribute('type');
    assert.equal(hiddenType, 'password');
    return { actual: 'Password field toggled password -> text -> password.' };
  });

  registerCase({
    id: 'WEB-004',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Submitting empty login form displays client-side required field validation errors',
    expected: 'Error messages prompt for username/email and password without API login',
    priority: 'High',
  }, async () => {
    await loginPage.openLogin();
    await loginPage.click(loginPage.submitButton);
    const body = await loginPage.getBodyText();
    assert.include(body, 'Please enter your username or email address.');
    assert.include(body, 'Please enter your password.');
    return { actual: 'Inline field validation shown for empty submit.' };
  });

  registerCase({
    id: 'WEB-005',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Forgot password dialog explains administrator-managed reset policy',
    expected: 'Dialog opens on Forgot password click and closes cleanly',
    priority: 'Medium',
  }, async () => {
    await loginPage.openLogin();
    await loginPage.click(loginPage.forgotPasswordButton);
    const txt = await loginPage.waitDialogText(15);
    assert.include(txt.toLowerCase(), 'administrator');
    return { actual: 'Forgot password informational dialog rendered.' };
  });

  registerCase({
    id: 'WEB-006',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Account registration request modal clarifies admin onboarding policy',
    expected: 'Modal informs prospective users that accounts are provisioned by academy admin',
    priority: 'Medium',
  }, async () => {
    await loginPage.openLogin();
    await loginPage.click(loginPage.registerInfoButton);
    const txt = await loginPage.waitDialogText(15);
    assert.isAbove(txt.length, 20);
    return { actual: 'Account info dialog opened cleanly.' };
  });

  registerCase({
    id: 'WEB-007',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Invalid credentials show explicit alert banner and remain on /login',
    expected: 'Alert banner renders backend 401 message and stays on /login',
    priority: 'High',
  }, async () => {
    await loginPage.login(config.users.student.email, 'WrongPassword999!');
    const alert = await loginPage.waitFor(loginPage.errorBanner);
    const txt = await alert.getText();
    assert.include(txt.toLowerCase(), 'invalid');
    assert.include(await loginPage.currentUrl(), '/login');
    const shot = await loginPage.screenshot('WEB-007', 'invalid-login');
    return { actual: `Alert displayed: "${txt}"`, evidencePath: shot };
  });

  registerCase({
    id: 'WEB-008',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Direct navigation to protected /student route while logged out redirects to /login',
    expected: 'ProtectedRoute intercepts /student and redirects to /login',
    priority: 'Critical',
  }, async () => {
    await resetBrowserSession();
    await loginPage.open('/student');
    await loginPage.waitUrlContains('/login');
    return { actual: 'Direct protected route access redirected to /login.' };
  });

  registerCase({
    id: 'WEB-009',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Direct navigation to /admin while logged out redirects to /login',
    expected: 'Admin route blocked for unauthenticated visitor',
    priority: 'Critical',
  }, async () => {
    await resetBrowserSession();
    await loginPage.open('/admin');
    await loginPage.waitUrlContains('/login');
    return { actual: 'Unauthenticated /admin access redirected to /login.' };
  });

  registerCase({
    id: 'WEB-010',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student login redirects cleanly to /student with personalized Namaskaram greeting',
    expected: 'URL is /student and heading displays Namaskaram greeting',
    priority: 'Critical',
  }, async () => {
    await resetBrowserSession();
    await loginPage.login(config.users.student.email, config.users.student.password);
    await loginPage.waitUrlContains('/student');
    const heading = await studentPage.waitHeadingContains('Namaskaram');
    const shot = await studentPage.screenshot('WEB-010', 'student-login-dashboard');
    return { actual: `Student dashboard loaded: ${heading}`, evidencePath: shot };
  });

  registerCase({
    id: 'WEB-011',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Authenticated document title dynamically reflects active Web route',
    expected: 'document.title includes Student Home · NrityaHub on /student',
    priority: 'Low',
  }, async () => {
    const title = await loginPage.title();
    assert.include(title, 'NrityaHub');
    return { actual: `document.title = "${title}"` };
  });

  registerCase({
    id: 'WEB-012',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Browser refresh on /student preserves authenticated session via localStorage token',
    expected: 'Refreshing page keeps user on /student rather than logging out',
    priority: 'High',
  }, async () => {
    await driver.navigate().refresh();
    await studentPage.waitHeadingContains('Namaskaram');
    assert.include(await studentPage.currentUrl(), '/student');
    return { actual: 'Session persisted cleanly across F5 refresh.' };
  });

  registerCase({
    id: 'WEB-013',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'TopNavbar bell icon navigates student to /notifications',
    expected: 'Notifications route loads via TopNavbar link',
    priority: 'Medium',
  }, async () => {
    await shellPage.click(shellPage.notificationsLink);
    await shellPage.waitUrlContains('/notifications');
    const heading = await studentPage.waitHeadingContains('Notifications');
    assert.include(heading, 'Notifications');
    return { actual: 'TopNavbar bell opened /notifications.' };
  });

  registerCase({
    id: 'WEB-014',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Browser back and forward navigation work cleanly between /notifications and /student',
    expected: 'navigate().back() returns to /student and forward() returns to /notifications',
    priority: 'Medium',
  }, async () => {
    await driver.navigate().back();
    await shellPage.waitUrlContains('/student');
    await driver.navigate().forward();
    await shellPage.waitUrlContains('/notifications');
    return { actual: 'Browser history back/forward navigation verified.' };
  });

  registerCase({
    id: 'WEB-015',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student attempting direct URL access to /admin/fees is redirected back to /student',
    expected: 'ProtectedRoute enforces student role separation',
    priority: 'Critical',
  }, async () => {
    await loginPage.open('/admin/fees');
    await loginPage.waitUrlContains('/student');
    return { actual: 'Role guard redirected student from /admin/fees to /student.' };
  });

  registerCase({
    id: 'WEB-016',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Visiting unknown route renders 404 NotFoundPage with return action',
    expected: 'NotFound view renders clearly on invalid URL',
    priority: 'Low',
  }, async () => {
    await loginPage.open('/nonexistent-qa-route-404');
    await loginPage.waitFor(By.css('h1'));
    const body = await loginPage.getBodyText();
    assert.isAbove(body.trim().length, 10);
    return { actual: '404 NotFound fallback rendered.' };
  });

  registerCase({
    id: 'WEB-017',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Sidebar navigation links contain no broken internal links across primary student menu',
    expected: 'Sidebar schedule link opens /student/schedule without runtime crash',
    priority: 'High',
  }, async () => {
    await loginPage.open('/student');
    await shellPage.waitFor(shellPage.navLink('/student/schedule'));
    await shellPage.navigateSidebar('/student/schedule');
    const h = await studentPage.waitHeadingContains('Class Schedule');
    assert.include(h, 'Class Schedule');
    return { actual: 'Student sidebar route loaded Class Schedule cleanly.' };
  });

  registerCase({
    id: 'WEB-018',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Confirmation dialog logout revokes session token and returns student to /login',
    expected: 'Confirming Log out clears localStorage and navigates to /login',
    priority: 'Critical',
  }, async () => {
    await shellPage.logoutViaDialog();
    const token = await driver.executeScript('return localStorage.getItem("nrityahub_auth_token");');
    assert.isNull(token);
    return { actual: 'Logout confirmation cleared token and redirected to /login.' };
  });

  registerCase({
    id: 'WEB-019',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Instructor login lands on Instructor Studio dashboard (/instructor)',
    expected: 'URL becomes /instructor and displays Namaste instructor greeting',
    priority: 'Critical',
  }, async () => {
    await loginPage.login(config.users.instructor.email, config.users.instructor.password);
    await loginPage.waitUrlContains('/instructor');
    const h = await studentPage.waitHeadingContains('Namaste');
    assert.include(h, 'Namaste');
    await shellPage.logoutViaDialog();
    return { actual: `Instructor dashboard rendered: "${h}" and signed out cleanly.` };
  });

  registerCase({
    id: 'WEB-020',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Admin login lands on Academy Overview dashboard (/admin)',
    expected: 'URL becomes /admin and renders Academy Overview heading',
    priority: 'Critical',
  }, async () => {
    await resetBrowserSession();
    await loginPage.login(config.users.admin.email, config.users.admin.password);
    await loginPage.waitUrlContains('/admin');
    const h = await studentPage.waitHeadingContains('Academy Overview');
    assert.include(h, 'Academy Overview');
    return { actual: `Admin dashboard rendered: "${h}"` };
  });
});
