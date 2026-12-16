# Selenium WebDriver Testing Guide (`WEB-001`..`WEB-084`)

## 1. Architecture & Pattern: Page Object Model (POM)
All Web functional (`84` tests) and Responsive/Accessibility (`ACC-001`..`ACC-013`) tests use **Selenium WebDriver + Mocha + Chai** with strict Page Object abstraction under `testing/page-objects/web/`:

| Page Object | File | Responsibilities |
|---|---|---|
| `BasePage` | `page-objects/web/BasePage.js` | Stale-element retry wrapper, visible element lookup, scroll-into-view + JS fallback click, dialog text wait, horizontal overflow check, PNG screenshot helper |
| `LoginPage` | `page-objects/web/LoginPage.js` | Login form inputs (`autocomplete="username"`, `current-password`), eye visibility toggle, alert banner, Forgot Password & New Academy Account modal triggers |
| `AppShellPage` | `page-objects/web/AppShellPage.js` | Sidebar `a[href=...]` routing, `button[aria-label="Log out"]`, confirmation modal logout, mobile drawer trigger |
| `DashboardAndModulePages` | `page-objects/web/DashboardAndModulePages.js` | `StudentPages`, `InstructorPages`, `AdminPages`, `SharedPages` heading synchronization, table/card filters, profile bio updates |

## 2. Browser Configuration (`testing/utilities/webDriver.js`)
- Headless execution controlled by `HEADLESS=true` in `.env` (default `true` in CI and local automated runs).
- Default viewport `1440x900` (`--window-size=1440,900`), DPI & `--disable-gpu`, `0ms` implicit wait paired with explicit `15000ms` waits to avoid race conditions or flaky sleeps.
- Local driver resolution: uses `testing/config/drivers/msedgedriver.exe` (Edge `159.0.4402.55`) with Chrome fallback when `BROWSER=chrome`.

## 3. Modules Verified (`84/84 PASSED`)
1. **Authentication & RBAC (`WEB-001`..`WEB-020`):** Unauthenticated redirects, client required validation, password mask toggle, modal dialogs, invalid credential alert, direct URL protection (`/admin/fees` blocked for students), 404 fallback, Back/Forward history, Student/Instructor/Admin dashboard entry, confirmation modal logout.
2. **Student Workflows (`WEB-021`..`WEB-046`):** Foundation F1 dashboard cards, Refresh reload, Class Schedule, Practice Library live search, Submit Practice MP4 upload (`sample-practice.mp4`), My Progress & AI biomechanical breakdown, Attendance History, Student Fees & Pending filter, Events & Event Details modal, Reference Library visibility (`Upload Reference` hidden), AI Studio scores, Notifications & Mark All Read, Profile bio persistence & invalid/valid avatar upload.
3. **Instructor Workflows (`WEB-047`..`WEB-064`):** Instructor Studio metrics, `/admin/batches` block, Batch Roster & student detail navigation (`/instructor/students/:id`), Create Homework modal, Mark Attendance, Review Practice Studio queue filtering & 10-point evaluation rubric + Publish Review, Upload `INSTRUCTOR_BATCH` MP4 reference, category pills, Notifications.
4. **Admin & Design System (`WEB-065`..`WEB-084`):** Academy Overview stats & refresh, Manage Batches & Academy Directory (`Create Batch`, `Create Account`, `Reset Password`), Fee & Salary Management + Idempotent Monthly Cycle + Add Record modal, Academy Programs publish recital modal, Academy Timetable filters, Global Reference Library (`ADMIN_COMMON` + `INSTRUCTOR_BATCH`) + Edit dialog, `/design-system`, Admin Profile badge, Sidebar collapse/expand toggle, Admin Sign Out.

## 4. Captured Web Evidence Screenshots (`reports/screenshots/web/`)
`WEB-001-login-launch.png`, `WEB-007-invalid-login.png`, `WEB-010-student-login-dashboard.png`, `WEB-029-student-practice-submitted.png`, `WEB-030-student-progress.png`, `WEB-034-student-fees.png`, `WEB-047-instructor-dashboard.png`, `WEB-055-instructor-mark-attendance.png`, `WEB-059-instructor-publish-review.png`, `WEB-065-admin-overview.png`, `WEB-072-admin-fees.png`.
