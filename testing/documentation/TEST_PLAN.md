# Master Test Plan — NrityaHub Full-Stack QA

## 1. Objectives
Validate functional correctness, cross-platform data consistency (Web + Android -> PHP API -> MySQL + Python AI), security hygiene, performance boundaries, accessibility, and recovery behavior using an isolated environment (`nritya_hub_test`) with zero impact on production data (`nritya_hub`).

## 2. Planned Test Distribution (>= 400 Unique Test Cases)
| Category | Prefix | Minimum | Planned Target | Runner / Engine |
|---|---|---:|---:|---|
| Web Functional Tests | `WEB-` | 80 | 84 | Selenium WebDriver (Edge/Chrome headless) + Mocha |
| Android Functional Tests | `AND-` | 80 | 84 | Appium 2 + UiAutomator2 + WebdriverIO |
| Backend API Tests | `API-` | 70 | 76 | Axios + Mocha + Chai |
| Database Tests | `DB-` | 25 | 28 | MySQL2 (`nritya_hub_test`) |
| Cross-Platform Integration | `INT-` | 30 | 32 | Multi-client API / Web / DB verification |
| Input Validation & Boundary | `VAL-` | 30 | 34 | Axios + Form Validation checks |
| Auth & Authorization | `AUTH-` | 20 | 24 | Role & Token isolation suite |
| Defensive Security Checks | `SEC-` | 25 | 28 | Static analysis, audit, safe HTTP checks |
| Performance & Load Tests | `PERF-` | 15 | 16 | Autocannon (bounded local concurrency) |
| Responsive & Accessibility | `ACC-` | 15 | 18 | Selenium multi-viewport + `axe-core` |
| Reliability & Recovery | `REL-` | 10 | 12 | Fault injection & retry checks |
| AI / Movement Evaluation | `AI-` | Extra | 14 | FastAPI + MediaPipe/DTW + Adavu confidence gating |
| **Total Unique Test Cases** | **All** | **400** | **450** | **Unified Node Orchestrator** |

## 3. Environment & Isolation Rules
- Database: `TEST_DB_NAME=nritya_hub_test` (strict guard aborts any run referencing `nritya_hub`).
- Web server: `http://127.0.0.1:5174` (Vite test instance).
- API server: `http://127.0.0.1:8090/nrityahub_backend/` (dedicated Apache MPM test instance).
- AI server: `http://127.0.0.1:8091` (isolated FastAPI pointing at `nritya_hub_test`).
- Quality Gates: >= 95% pass target on executable suites, 0 unresolved critical defects, 100% honest reporting of `BLOCKED` Android runtime tests if no ADB device/AVD emulator is attached.
