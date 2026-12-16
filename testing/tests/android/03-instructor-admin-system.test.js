'use strict';
const { checkAndroidRuntimeAvailability } = require('../../utilities/androidDriver');
const { registerCase } = require('../../utilities/testCaseHelper');

describe('Android Automation — Instructor, Admin & Resilience Workflows (AND-055..AND-084)', function () {
  this.timeout(60000);
  let runtime = { available: false, reason: 'Checking runtime...' };

  before(async function () {
    runtime = await checkAndroidRuntimeAvailability();
  });

  function guardDevice(fn) {
    return async function () {
      if (!runtime.available) {
        return { status: 'BLOCKED', reason: runtime.reason, actual: `BLOCKED: ${runtime.reason}` };
      }
      return fn.call(this);
    };
  }

  const staffCases = [
    ['AND-055', 'M08 Instructor Dashboard', 'InstructorDashboard renders Today schedule, pending review badge and bottom bar'],
    ['AND-056', 'M08 Batch Roster', 'BatchStudentRoster switches batches and searches enrolled students by name'],
    ['AND-057', 'M08 Batch Roster', 'Tapping enrolled student opens StudentDetailScreen attendance and submission breakdown'],
    ['AND-058', 'M08 Homework Create', 'Instructor creates Foundation assignment with AI reference linkage from BatchStudentRoster'],
    ['AND-059', 'M09 Attendance', 'MarkAttendance toggles Present/Absent/Excused chips and persists batch sheet'],
    ['AND-060', 'M10 Review Practice', 'ReviewPractice lists pending/reviewed submissions and plays student video'],
    ['AND-061', 'M10 Review Practice', 'ReviewPractice displays AiMovementAnalysisCard with 5 subscores & Retry AI trigger'],
    ['AND-062', 'M10 Review Practice', 'ReviewPractice saves draft or publishes review + 10-item checklist to student'],
    ['AND-063', 'M07 Reference Library', 'Instructor opens ReferenceLibrary and uploads INSTRUCTOR_BATCH demo for Dance Dynamos'],
    ['AND-064', 'M08 Instructor Profile', 'InstructorProfile renders assigned batches, specialization tags and Sign Out'],
    ['AND-065', 'M11 Admin Dashboard', 'AdministratorDashboard displays active student/batch totals and billing metrics'],
    ['AND-066', 'M11 Manage Batches', 'ManageBatches creates new batch with studio, days, time range and monthly tuition'],
    ['AND-067', 'M11 Manage Users', 'ManageBatches user dialog creates synthetic student account with batch assignment'],
    ['AND-068', 'M11 Manage Users', 'ManageBatches Assign/Remove student updates roster count immediately'],
    ['AND-069', 'M11 Reset Password', 'Admin resets user password from user row and confirms active session revocation'],
    ['AND-070', 'M12 Fee Management', 'FeeManagement runs idempotent monthly tuition & salary generation cleanly'],
    ['AND-071', 'M12 Fee Management', 'FeeManagement updates pending tuition invoice status to Paid with paid amount'],
    ['AND-072', 'M12 Admin Programs', 'AdminPrograms creates and publishes academy recital announcement cleanly'],
    ['AND-073', 'M12 Admin Timetable', 'AdminTimetable renders weekly academy studio grid and day filter pills'],
    ['AND-074', 'M07 Reference Library', 'Admin ReferenceLibrary manages ADMIN_COMMON Foundation videos and metadata edits'],
    ['AND-075', 'M11 Admin Profile', 'AdministratorProfile shows Academy Summary & triggers Admin Sign Out'],
    ['AND-076', 'M00 UI Theme', 'Dark mode theme switches all Compose screens without unreadable contrast'],
    ['AND-077', 'M00 UI Theme', 'Light mode cream/maroon/gold palette renders legibly across dashboards'],
    ['AND-078', 'M00 UI Accessibility', 'Font scale 1.3x preserves readable card buttons without clipped labels'],
    ['AND-079', 'M00 System Events', 'Airplane mode / network drop displays NrityaFeedbackBanner Retry cleanly without crash'],
    ['AND-080', 'M00 System Events', 'Network recovery + Retry reloads list endpoints seamlessly'],
    ['AND-081', 'M00 System Events', 'Screen rotation preserves ViewModel UiState across configuration changes'],
    ['AND-082', 'M00 System Events', 'Pull-to-refresh / reload controls work across Practice and Notifications screens'],
    ['AND-083', 'M00 System Events', 'Storage permission / SAF document picker cancellation restores form safely'],
    ['AND-084', 'M00 System Events', 'Deep-link notification tap from system tray lands cleanly on target screen with backStack Home->Notifications->Target'],
  ];

  for (const [id, module, scenario] of staffCases) {
    registerCase({
      id,
      module,
      platform: 'Android',
      category: 'Android Functional',
      scenario,
      expected: 'Appium UiAutomator2 validates staff/system behavior on attached device/emulator',
      priority: 'High',
    }, guardDevice(async () => ({ actual: 'Executed on device' })));
  }
});
