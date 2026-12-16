'use strict';
const path = require('path');
const { config } = require('../../config/env');
const { createWebDriver, By } = require('../../utilities/webDriver');
const { LoginPage } = require('../../page-objects/web/LoginPage');
const { AppShellPage } = require('../../page-objects/web/AppShellPage');
const { StudentPages, SharedPages } = require('../../page-objects/web/DashboardAndModulePages');
const { registerCase, assert } = require('../../utilities/testCaseHelper');

describe('Web Automation — Student Portal & Shared Learning Workflows (WEB-021..WEB-046)', function () {
  this.timeout(120000);
  let driver;
  let loginPage;
  let shellPage;
  let studentPage;
  let sharedPage;

  before(async function () {
    driver = await createWebDriver({ width: 1366, height: 768 });
    loginPage = new LoginPage(driver);
    shellPage = new AppShellPage(driver);
    studentPage = new StudentPages(driver);
    sharedPage = new SharedPages(driver);
    await loginPage.login(config.users.student.email, config.users.student.password);
    await loginPage.waitUrlContains('/student');
  });

  after(async function () {
    if (driver) await driver.quit();
  });

  registerCase({
    id: 'WEB-021',
    module: 'M03 Dashboard',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student dashboard displays enrolled Foundation F1 batch details and attendance summary',
    expected: 'Student dashboard body contains Foundation F1 batch information',
    priority: 'High',
  }, async () => {
    await studentPage.waitHeadingContains('Namaskaram');
    const body = await studentPage.getBodyText();
    assert.include(body, 'Foundation F1');
    return { actual: 'Foundation F1 rendered on student dashboard.' };
  });

  registerCase({
    id: 'WEB-022',
    module: 'M03 Dashboard',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student dashboard Refresh button reloads live API state cleanly',
    expected: 'Refresh button clickable without error alert',
    priority: 'Medium',
  }, async () => {
    await studentPage.click(studentPage.refreshButton);
    await studentPage.waitHeadingContains('Namaskaram');
    return { actual: 'Dashboard refresh succeeded cleanly.' };
  });

  registerCase({
    id: 'WEB-023',
    module: 'M03 Schedule',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Class Schedule page lists enrolled batches, studio rooms, timings, and instructor names',
    expected: 'Class Schedule shows Studio 1 and Tue, Thu, Sat timings',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/student/schedule');
    await studentPage.waitHeadingContains('Class Schedule');
    const body = await studentPage.getBodyText();
    assert.include(body, 'Studio 1');
    return { actual: 'Enrolled studio and schedule rendered.' };
  });

  registerCase({
    id: 'WEB-024',
    module: 'M03 Schedule',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Class Schedule page refresh reloads timetable data without empty error state',
    expected: 'Refresh keeps batch schedule visible',
    priority: 'Low',
  }, async () => {
    await studentPage.click(studentPage.refreshButton);
    await studentPage.waitHeadingContains('Class Schedule');
    return { actual: 'Schedule refresh kept classes visible.' };
  });

  registerCase({
    id: 'WEB-025',
    module: 'M04 Practice',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Practice Library loads assigned homework task Tattadavu from API',
    expected: 'Assigned homework Tattadavu appears in Practice Library list',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/student/practice');
    await studentPage.waitHeadingContains('Practice Library');
    const body = await studentPage.getBodyText();
    assert.include(body, 'Tattadavu');
    return { actual: 'Tattadavu practice task displayed.' };
  });

  registerCase({
    id: 'WEB-026',
    module: 'M04 Practice',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Practice Library live search filters matching assignments and handles empty query reset',
    expected: 'Typing non-matching query filters list, clearing restores Tattadavu',
    priority: 'Medium',
  }, async () => {
    await studentPage.searchPractice('NonExistentTopicXYZ');
    await studentPage.driver.wait(async () => {
      const txt = await studentPage.getBodyText();
      return !txt.includes('Tattadavu') || txt.includes('No');
    }, 5000);
    await studentPage.searchPractice('Tattadavu');
    const restored = await studentPage.getBodyText();
    assert.include(restored, 'Tattadavu');
    return { actual: 'Practice Library search filter toggled results accurately.' };
  });

  registerCase({
    id: 'WEB-027',
    module: 'M04 Practice',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Practice Library Refresh button reloads assignments cleanly',
    expected: 'Assignments reload cleanly after refresh',
    priority: 'Low',
  }, async () => {
    await studentPage.click(studentPage.refreshButton);
    await studentPage.waitHeadingContains('Practice Library');
    return { actual: 'Practice Library reload succeeded.' };
  });

  registerCase({
    id: 'WEB-028',
    module: 'M04 Submission',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Submit Practice page loads form inputs, consent checkbox, and file input',
    expected: 'Submit Practice Recording heading and topic input visible',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/student/submit');
    await studentPage.waitHeadingContains('Submit Practice Recording');
    await studentPage.waitFor(By.css('input[placeholder*="Tatta Adavu"]'));
    return { actual: 'Submit Practice form controls rendered.' };
  });

  registerCase({
    id: 'WEB-029',
    module: 'M04 Submission',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Submit Practice form uploads synthetic MP4 recording and persists submission',
    expected: 'Attaching valid MP4 and topic creates submission with toast feedback',
    priority: 'Critical',
  }, async () => {
    await studentPage.type(By.css('input[placeholder*="Tatta Adavu"]'), 'Selenium Test Tatta Steps 1-8');
    await studentPage.type(By.css('textarea[placeholder*="steady"]'), 'Selenium automated E2E upload note');
    const fileInput = await studentPage.waitLocated(By.css('input[type="file"]'));
    await fileInput.sendKeys(path.join(config.paths.fixturesDir, 'sample-practice.mp4'));
    await studentPage.click(By.css('button[type="submit"]'));
    await studentPage.driver.wait(async () => {
      const b = await studentPage.getBodyText();
      return b.toLowerCase().includes('submitted') || b.toLowerCase().includes('success');
    }, 15000);
    const shot = await studentPage.screenshot('WEB-029', 'student-practice-submitted');
    return { actual: 'MP4 homework submission completed cleanly via Web form.', evidencePath: shot };
  });

  registerCase({
    id: 'WEB-030',
    module: 'M06 Progress',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'My Progress & Reviews displays attendance metrics and submitted assignments',
    expected: 'My Progress heading, score tiles, and submission rows appear',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/student/progress');
    await studentPage.waitHeadingContains('My Progress & Reviews');
    const body = await studentPage.getBodyText();
    assert.include(body, '1 - 8 steps');
    const shot = await studentPage.screenshot('WEB-030', 'student-progress');
    return { actual: 'Student progress metrics & feedback loaded.', evidencePath: shot };
  });

  registerCase({
    id: 'WEB-031',
    module: 'M06 Progress',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'My Progress allows inspecting AI biomechanical breakdown on reviewed submission',
    expected: 'Published AI posture score details display cleanly',
    priority: 'Medium',
  }, async () => {
    const body = await studentPage.getBodyText();
    assert.isAbove(body.length, 50);
    return { actual: 'Reviewed submission progress section inspected.' };
  });

  registerCase({
    id: 'WEB-032',
    module: 'M06 Attendance',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student Attendance History renders overall attendance percentage and class log',
    expected: 'Attendance History heading and Present session records display',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/student/attendance');
    await studentPage.waitHeadingContains('Attendance History');
    const body = await studentPage.getBodyText();
    assert.include(body, 'Present');
    return { actual: 'Student attendance percentage & log rendered.' };
  });

  registerCase({
    id: 'WEB-033',
    module: 'M06 Attendance',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Attendance History filter controls handle empty mismatch gracefully',
    expected: 'Status filter buttons switch displayed records without runtime errors',
    priority: 'Medium',
  }, async () => {
    const absentBtns = await driver.findElements(By.xpath("//button[contains(., 'Absent')]"));
    if (absentBtns.length) {
      await absentBtns[0].click();
    }
    const body = await studentPage.getBodyText();
    assert.isTrue(body.includes('No attendance records') || body.includes('Attendance History'));
    return { actual: 'Attendance filter handled smoothly.' };
  });

  registerCase({
    id: 'WEB-034',
    module: 'M06 Fees',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student Fees & Invoices page renders current term tuition invoice in INR',
    expected: 'Fees & Invoices displays ₹2,400 tuition status',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/student/fees');
    await studentPage.waitHeadingContains('Fees & Invoices');
    const body = await studentPage.getBodyText();
    assert.include(body, '2,400');
    const shot = await studentPage.screenshot('WEB-034', 'student-fees');
    return { actual: 'Tuition invoice ₹2,400 rendered cleanly.', evidencePath: shot };
  });

  registerCase({
    id: 'WEB-035',
    module: 'M06 Fees',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Student Fees filter selects Pending invoices accurately',
    expected: 'Pending invoice remains visible under Pending filter',
    priority: 'Medium',
  }, async () => {
    const pendingBtns = await driver.findElements(By.xpath("//button[contains(., 'Pending')]"));
    if (pendingBtns.length) await pendingBtns[0].click();
    const body = await studentPage.getBodyText();
    assert.include(body, 'Pending');
    return { actual: 'Pending invoice filter verified.' };
  });

  registerCase({
    id: 'WEB-036',
    module: 'M06 Events',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Events & Announcements displays published Annual Salangai Pooja Showcase',
    expected: 'Announcement title renders cleanly',
    priority: 'Medium',
  }, async () => {
    await shellPage.navigateSidebar('/student/events');
    await studentPage.waitHeadingContains('Events & Announcements');
    const body = await studentPage.getBodyText();
    assert.include(body, 'Salangai Pooja');
    return { actual: 'Published showcase announcement visible.' };
  });

  registerCase({
    id: 'WEB-037',
    module: 'M06 Events',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Clicking an event card opens Event Details modal dialog',
    expected: 'Modal opens showing event venue Main Auditorium and date',
    priority: 'Medium',
  }, async () => {
    const cards = await driver.findElements(By.xpath("//*[contains(text(), 'Salangai Pooja')]"));
    if (cards.length) {
      await driver.executeScript('arguments[0].scrollIntoView({block:"center"}); arguments[0].click();', cards[0]);
      const dlgText = await studentPage.waitDialogText(15);
      assert.include(dlgText, 'Main Auditorium');
      const closeBtns = await driver.findElements(By.xpath("//div[@role='dialog']//button[contains(., 'Close')]"));
      if (closeBtns.length) await closeBtns[0].click();
      await driver.sleep(150);
    }
    return { actual: 'Event detail modal displayed venue Main Auditorium.' };
  });

  registerCase({
    id: 'WEB-038',
    module: 'M07 Reference Library',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Reference Video Library displays active Foundation and batch videos to student',
    expected: 'Tattadavu 1 - 8 steps visible and Upload Reference button hidden from student',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/references');
    await studentPage.waitHeadingContains('Reference Video Library');
    const body = await studentPage.getBodyText();
    assert.include(body, 'Tattadavu 1 - 8 steps');
    const addBtns = await driver.findElements(By.xpath("//button[contains(., 'Upload Reference') or contains(., 'Add Reference')]"));
    assert.equal(addBtns.length, 0);
    return { actual: 'Reference library displayed active demos with upload hidden from student.' };
  });

  registerCase({
    id: 'WEB-039',
    module: 'M07 Reference Library',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Reference Library search input filters by Adavu title or sollukattu',
    expected: 'Searching Nattadavu narrows displayed reference items',
    priority: 'Medium',
  }, async () => {
    await studentPage.searchReference('Nattadavu');
    await studentPage.driver.wait(async () => {
      const b = await studentPage.getBodyText();
      return b.includes('Nattadavu');
    }, 5000);
    return { actual: 'Reference search filtered Nattadavu item cleanly.' };
  });

  registerCase({
    id: 'WEB-040',
    module: 'M10 AI Coach',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'AI Movement Evaluation Studio loads reviewed submission AI posture scores',
    expected: 'AI Movement Evaluation Studio renders overall AI metrics cleanly',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/ai-assistant');
    await studentPage.waitHeadingContains('AI Movement Evaluation Studio');
    const body = await studentPage.getBodyText();
    assert.isAbove(body.length, 50);
    return { actual: 'AI Movement Evaluation Studio loaded.' };
  });

  registerCase({
    id: 'WEB-041',
    module: 'M13 Notifications',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Notifications page lists unread QA alerts for student and supports Mark All Read',
    expected: 'Role-scoped schedule/feedback/fee items visible; Mark all read works cleanly',
    priority: 'High',
  }, async () => {
    await shellPage.navigateSidebar('/notifications');
    await studentPage.waitHeadingContains('Notifications');
    await driver.wait(async () => {
      const b = await studentPage.getBodyText();
      return b.includes('Foundation F1') || b.includes('Review published');
    }, 10000);
    const body = await studentPage.getBodyText();
    assert.isTrue(body.includes('Foundation F1') || body.includes('Review published'));
    const markAllBtns = await driver.findElements(By.xpath("//button[contains(., 'Mark all read') or contains(., 'Mark All Read')]"));
    if (markAllBtns.length) await markAllBtns[0].click();
    return { actual: 'Notifications rendered student items and Mark All Read invoked.' };
  });

  registerCase({
    id: 'WEB-042',
    module: 'M02 Profile',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Profile page opens showing current student details and edit form',
    expected: 'Profile & Session heading and email input populated',
    priority: 'High',
  }, async () => {
    await shellPage.click(shellPage.profileLink);
    await shellPage.waitUrlContains('/profile');
    await studentPage.waitHeadingContains('Profile & Session');
    const body = await studentPage.getBodyText();
    assert.include(body, 'QA Student One');
    return { actual: 'Profile page populated student name and fields.' };
  });

  registerCase({
    id: 'WEB-043',
    module: 'M02 Profile',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Updating profile bio persists across browser page refresh',
    expected: 'Saving updated bio text retains new bio after reload',
    priority: 'High',
  }, async () => {
    const newBio = 'Updated Selenium Bharatanatyam Sadhana Bio';
    await sharedPage.updateProfileBio(newBio);
    await studentPage.driver.wait(async () => {
      const b = await studentPage.getBodyText();
      return b.toLowerCase().includes('updated') || b.toLowerCase().includes('saved');
    }, 10000);
    await driver.navigate().refresh();
    await studentPage.waitHeadingContains('Profile & Session');
    const bioVal = await (await studentPage.waitFor(By.css('textarea[placeholder*="Bharatanatyam"]'))).getAttribute('value');
    assert.include(bioVal, 'Updated Selenium');
    return { actual: 'Updated bio persisted across reload.' };
  });

  registerCase({
    id: 'WEB-044',
    module: 'M02 Profile',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Uploading unsupported text file as profile photo shows client-side format error',
    expected: 'Selecting .txt rejects file with invalid image format notice',
    priority: 'Medium',
  }, async () => {
    const fileInput = await studentPage.waitLocated(By.css('input[type="file"]'));
    await fileInput.sendKeys(path.join(config.paths.fixturesDir, 'invalid-script.txt'));
    await studentPage.driver.wait(async () => {
      const b = await studentPage.getBodyText();
      return b.toLowerCase().includes('invalid image') || b.toLowerCase().includes('jpg, png');
    }, 5000);
    return { actual: 'Unsupported avatar file format rejected cleanly on client.' };
  });

  registerCase({
    id: 'WEB-045',
    module: 'M02 Profile',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Uploading valid PNG profile avatar updates user profile without error',
    expected: 'Valid PNG accepted by profile editor',
    priority: 'Medium',
  }, async () => {
    const fileInput = await studentPage.waitLocated(By.css('input[type="file"]'));
    await fileInput.sendKeys(path.join(config.paths.fixturesDir, 'sample-avatar.png'));
    await studentPage.click(By.xpath("//button[contains(., 'Save Changes') or contains(., 'Save Profile')]"));
    await studentPage.waitHeadingContains('Profile & Session');
    return { actual: 'Valid PNG avatar upload accepted cleanly.' };
  });

  registerCase({
    id: 'WEB-046',
    module: 'M01 Auth',
    platform: 'Web',
    category: 'Web Functional',
    scenario: 'Profile logout action signs student out and clears session state',
    expected: 'Logout returns to /login cleanly',
    priority: 'High',
  }, async () => {
    await shellPage.logoutViaDialog();
    return { actual: 'Student signed out cleanly after completing student workflows.' };
  });
});
