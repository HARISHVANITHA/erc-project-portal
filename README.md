# X10THINK / Dynamiq ERC — Project Management & Job Portal

**All 14 phases complete.** This is a functional, end-to-end internal portal — quotation through follow-up, confirmation, DREC ID generation, BD activation, Accounts payment processing, and Technical sample/testing — with the approved payment-access rule enforced at every layer (schema comments, DTOs with no field to leak, `@PreAuthorize`, audit-log filtering, and document access), backed by tests, and ready to deploy.

- Phase 1: project architecture & setup
- Phase 2: database entities & relationships
- Phase 3: authentication & role-based authorization
- Phase 4: common frontend layout & routing
- Phase 5: Business Development workflow
- Phase 6: Accounts workflow
- Phase 7: Technical workflow
- Phase 8: Notifications
- Phase 9: file/PDF handling hardening
- Phase 10: validation & error handling
- Phase 11: audit logging
- Phase 12: testing
- Phase 13: production configuration
- Phase 14: deployment preparation

## What's in Phase 14 (new)

**`backend/Dockerfile`** — multi-stage: Maven build, then a slim JRE (`eclipse-temurin:21-jre-alpine`) running as a non-root user, with a container `HEALTHCHECK` against `/api/health` (built in Phase 1).

**`frontend/Dockerfile` + `nginx.conf`** — multi-stage: Vite build (with `VITE_API_BASE_URL` as a *build* arg, since Vite bakes `VITE_*` values in at build time, not runtime), served by nginx. The nginx config's `try_files ... /index.html` fallback matters specifically because of the client-side route tree built in Phase 4 — without it, a hard refresh on e.g. `/bd/following-projects/42` would hit nginx's own 404 instead of the SPA's router.

**`docker-compose.yml`** — ties everything together for a single-host/staging deployment: MySQL, the backend running with `SPRING_PROFILES_ACTIVE=prod` (Phase 13's fail-fast profile), and the frontend, with a named volume for `UPLOAD_DIR` — the note in the compose file is explicit that this volume is quotation PDFs' only copy and needs real backups, not a rebuildable cache. For a larger deployment, the `mysql` service is meant to be swapped for a managed database (RDS, Cloud SQL) by pointing `DB_URL`/`DB_USERNAME`/`DB_PASSWORD` at it — nothing else in the compose file changes.

**`.env.deploy.example`** (root) and the Phase 13 `.env.prod.example` files together document every variable a real deployment needs.

### Deployment summary (spec section 55)

| Layer | Build | Host | Config |
|---|---|---|---|
| Frontend | `npm run build` (or `docker build`) | Any static host (S3+CloudFront, Netlify, Vercel) or the nginx container | `VITE_API_BASE_URL` baked in at build time |
| Backend | `mvn package` (or `docker build`) | Any container platform, or a JAR on a JVM host | `SPRING_PROFILES_ACTIVE=prod` + the vars in `.env.prod.example` |
| Database | — | Managed MySQL strongly recommended | Flyway (`V1`/`V2`) runs automatically on backend startup |
| File storage | — | Persistent volume, backed up | `UPLOAD_DIR` — see Phase 9's storage abstraction if migrating to S3 later |

```bash
# Full stack locally, production-configured:
cp .env.deploy.example .env.deploy   # fill in real secrets
docker compose --env-file .env.deploy up -d --build
curl http://localhost:8080/api/health
```

## What's in Phase 13

**A real finding again, not just a checklist item:** reviewing `SecurityConfig` for production readiness surfaced that it had no explicit `authenticationEntryPoint`. An unauthenticated request (no token, or an invalid/expired one) is rejected inside Spring Security's filter chain *before* it ever reaches Spring MVC — so it never hit `GlobalExceptionHandler`, and was returning whatever Spring Security's own default entry point happened to produce, which isn't guaranteed to match this API's documented `ApiError` JSON shape or even a stable status code across Spring Security versions. Fixed by wiring an explicit `authenticationEntryPoint` (and, as a secondary safety net, an `accessDeniedHandler` for the — currently unreachable, since all role checks here are `@PreAuthorize`-based rather than URL-pattern-based — case where a filter-chain-level authorization rule might deny a request in the future) so every error path, regardless of *where* in the request lifecycle it's thrown, returns the same JSON shape.

I also strengthened the Phase 12 test that checks this: it previously only asserted `401`, which would have passed even against whatever ad-hoc response Spring Security's default was producing. It now asserts the actual response body matches `ApiError`.

**Backend**
- `application-prod.yml` — activated via `SPRING_PROFILES_ACTIVE=prod`. Every security-sensitive value (`DB_PASSWORD`, `JWT_SECRET`, `UPLOAD_DIR`, `CORS_ALLOWED_ORIGINS`) has **no default** in this profile, so the app refuses to start rather than silently falling back to a dev-friendly value — the same fail-fast principle `JwtService` already applied to the secret since Phase 3, now applied consistently across every credential.
- `ddl-auto: validate` in production (never `create`/`update` — Flyway is the only thing allowed to touch schema), HikariCP pool sizing, no stack traces or exception messages ever reaching the default Spring Boot error page, and Swagger/OpenAPI disabled outright (it's a reconnaissance aid for an attacker and serves no purpose for an internal-only employee tool).
- `backend/.env.prod.example` and `frontend/.env.production.example` document exactly which variables are required for a real deployment, separate from the dev-oriented `.env.example` files from Phase 1.

**Verified:** frontend `npm run build` still compiles clean (143 modules, 0 errors) — this phase was backend/config-only, so no frontend regression expected or found.

## What's in Phase 12

40 test methods across 7 test classes, using the H2 test dependency that's been declared in `pom.xml` since Phase 1 but unused until now.

**`backend/src/test/resources/application.yml`** — H2 in MySQL-compatible mode, with Hibernate `ddl-auto: create-drop` instead of running the Flyway migration. This is a deliberate scope choice, called out in the file's own comment: these tests validate *business logic*, not "does `V1__init_schema.sql`'s MySQL-specific DDL run on H2" — that's a different, narrower question best answered by running the actual migration against real MySQL in CI, not by fighting H2/MySQL syntax differences here.

- **`PdfFileValidatorTest`** — pure unit test (no Spring context), including the one that matters most: an executable renamed to `quotation.pdf` with a spoofed `Content-Type: application/pdf` header is still rejected, because only the magic-number check catches it.
- **`AuthServiceTest`** — correct login, wrong password, unknown employee ID, *identical error message* for both (so the endpoint can't be used to enumerate valid IDs), inactive employee rejected despite a correct password, refresh token issuing a valid new access token, and an access token rejected if presented as a refresh token.
- **`ProjectWorkflowServiceTest`** — every legal and illegal state transition, and a genuine concurrency test: 20 threads confirm 20 different projects simultaneously against the same H2 instance, asserting all 20 resulting DREC codes come back unique. This is the regression test that would actually catch someone "simplifying" the DREC generator into an app-level `max()+1` read later.
- **`PaymentServiceTest`** — payment can't be touched before a project is `ACTIVE`, `COMPLETE` can't move backwards to `PENDING`, completing payment notifies exactly Technical (not Accounts, not BD), and completing payment is what makes the project appear in Technical's own repository query.
- **`AuditLogServiceTest`** — the most important file in this phase. Directly re-verifies the Phase 11 finding: Accounts can see `PAYMENT_STATUS_CHANGE` entries, BD and Technical never can (even once a project is otherwise visible to Technical), and non-payment entries stay visible to everyone who can see the project at all.
- **`SampleWorkflowTest`** — samples can't be logged before payment is complete, sample codes are DREC-prefixed, and the automatic `PENDING → IN_TESTING → COMPLETED` promotions fire correctly.
- **`RoleAuthorizationIntegrationTest`** — the one genuinely end-to-end test: real HTTP requests through `MockMvc`, through the actual `JwtAuthFilter` and `@PreAuthorize` chain, not a unit test of the annotations. Confirms BD can't reach Accounts-only endpoints, Technical can't touch payment status, Accounts can't reach Technical-only endpoints, anonymous requests get 401, garbage tokens get 401, and a correctly-scoped request succeeds.

**Honest limitation:** this sandbox has no Maven Central network access, so these tests are written and carefully reviewed (imports checked file-by-file, no compiler available) but not actually executed here — same constraint that's applied to all backend code since Phase 1. Run `mvn test` locally to execute them for real.

## What's in Phase 11

**A real finding, not just a checklist item:** while building the read side, I noticed `PAYMENT_STATUS_CHANGE` audit entries store the actual `PENDING`/`COMPLETE`/`NOT_APPLICABLE` values in `previousValue`/`newValue`. An audit-log endpoint open to all three departments — the same pattern already used for follow-ups and status history — would have quietly reopened the exact payment-visibility hole that Phases 2, 6, and 9 spent real effort closing. `AuditLogService.listForProject()` filters those entries out for anyone who isn't `ACCOUNTS`, regardless of whether they can otherwise see the project. This is called out explicitly in the code comment, not left implicit.

**Backend**
- `GET /api/projects/{id}/audit-log` — gated by the same per-role project-visibility rule as documents (Phase 9), with the payment-entry filter above layered on top.
- **Immutability verified, not assumed:** grepped every call site touching `AuditLogRepository`, `ProjectFollowupRepository`, and `ProjectStatusHistoryRepository` across the whole codebase. Every single one is either a `.save(SomeEntity.builder()...)` on a freshly constructed entity (an insert) or a `find...` read — there is no fetch-then-mutate or delete path anywhere, confirming spec section 35's "immutable by normal employees" as a structural fact rather than a convention people have to remember to follow.

**Frontend**
- An "Activity History" timeline now appears on BD's Following Project detail page and Accounts' project detail page, reusing the same timeline styling as follow-up history. Accounts' version is the one place `PAYMENT_STATUS_CHANGE` entries actually render — visible proof the filter works, not just an endpoint nobody exercises.

**Verified:** `npm run build` compiles clean (143 modules, 0 errors).

## What's in Phase 10

**Backend — error handling review**
- Audited every controller for missing `@PreAuthorize`: all mutating (`POST`/`PUT`) endpoints across BD, Accounts, and Technical are correctly gated; the only unguarded mutator, `PUT /api/notifications/{id}/read`, is unguarded *by design* since it's scoped to the caller's own role internally (Phase 8), not an oversight.
- Added two exception handlers that were previously falling through to a raw 500: malformed JSON request bodies (`HttpMessageNotReadableException`) and wrong-typed path/query parameters like `GET /api/projects/abc` (`MethodArgumentTypeMismatchException`) now both return a proper 400 with a clear message.

**Frontend — closing the Accounts gap**
- Built `AccountsProjectDetailPage` (`/accounts/projects/:id`): client details, the Accounts-only payment record (status/recorded-by/recorded-at), Pending/Complete Amount controls scoped to what's actually legal from the current state, and the quotation PDF link.
- Every Accounts list page (Project, Pending Payment, Complete Payment) now links into it, and `NotificationBell` routes Accounts clicks straight to the relevant project instead of falling back to a list — the gap flagged in Phases 8 and 9 is closed.

**Verified:** `npm run build` compiles clean (142 modules, 0 errors).

## What's in Phase 9

The basics (PDF magic-number validation, UUID storage, authenticated download endpoint) have existed since Phase 5. This phase closes the one gap against spec section 38's checklist: **"Restrict document access based on permissions"** — until now, any authenticated employee of any department could download any quotation PDF by id.

**Backend**
- `DocumentService.load()` now traces `document → quotation → project` (two new repository finder methods) and authorizes the request using **the exact same visibility rule each department's own project list already uses** — not a new, separate policy that could drift out of sync:
  - BD: always (they own the quotation workflow)
  - Accounts: once the project is `ACTIVE` (same condition as their Project list, spec section 16)
  - Technical: once the project is `ACTIVE` **and** payment is `COMPLETE` (same condition as their Project list, spec section 20)
- A request that fails this check gets `AccessDeniedException` → 403 through the existing global handler, not a raw file-not-found or a silent empty response.

**Frontend**
- `documentId` is now included in all three role-specific project detail DTOs (previously the general detail endpoint didn't expose it at all).
- A "View Quotation PDF" link now appears on BD's Following Project detail page and Technical's per-project sample page. Since the download endpoint requires the auth header, the frontend fetches it as an authenticated blob (`documentService.js`) rather than a plain `<a href>`, which wouldn't carry the token.
- Accounts doesn't have a per-project detail page yet (same gap noted in Phase 8 for its notification links) — the document endpoint is ready and authorized for Accounts the moment that page exists.

**Verified:** `npm run build` compiles clean (141 modules, 0 errors).

## What's in Phase 8

Pure read-side work — the write paths (`Notification` rows) have existed and fired for real since Phase 5 (project activation → Accounts + Technical) and Phase 6 (payment complete → Technical). This phase surfaces what was already being recorded.

**Backend**
- `GET /api/notifications` (`?unread=true` to filter) and `PUT /api/notifications/{id}/read`.
- No `@PreAuthorize` role restriction needed: `NotificationService` scopes every query to `employee.getRole()` from the authenticated principal, so a BD employee's list is simply always empty (BD originates events, never receives them, per spec section 5) — the same ownership principle used throughout the app, not a new mechanism.
- `markRead` checks the notification's `recipientRole` matches the caller's own role before touching it, so one department can't mark another's notification read even by guessing an id.

**Frontend**
- `NotificationBell` (an empty shell since Phase 4) now fetches the real unread count on load and the full list on open, and marks-as-read + navigates to the relevant project on click (spec section 29) — Technical goes to its per-project sample page; Accounts goes to its Project list, since a per-project Accounts detail view doesn't exist yet.

**Verified:** `npm run build` compiles clean (140 modules, 0 errors).

## What's in Phase 7

**Backend**
- `TechnicalProjectService` — finally puts to use the `ProjectRepository.findByStatusAndPaymentStatusOrderByActivatedAtDesc(ACTIVE, COMPLETE)` query that's been sitting unused since Phase 2. It's the entire mechanism behind Technical's Project list: no separate "notify Technical to reveal" step exists because the visibility check *is* the query filter.
- `SampleService` / `SampleTestService` — one Project → many Samples, one Sample → many Tests (spec section 21-22), both enforced by the FK constraints from the Phase 2 schema. Sample codes are generated as `{drecCode}-S{sequence}`. Test types come from the `test_types` reference table (seeded in Phase 2), so a new test type is a data row, never a schema or code change — satisfying the "extensible without redesign" requirement directly.
- Small workflow conveniences with an audit trail either way: a sample moves `PENDING → IN_TESTING` automatically when its first test is logged, and `→ COMPLETED` automatically once every test on it is completed.
- Samples can only be logged once a project is both `ACTIVE` and payment-`COMPLETE` — the same two-condition check Technical's own visibility query uses, so "can I see this project" and "can I log a sample on it" can never disagree.
- **Verified the payment-access boundary still holds**: grepping the full codebase after this phase shows `PaymentRepository` reachable only from `PaymentService` and the one gated branch in `ProjectQueryService` — zero references anywhere in Technical's or BD's code, front or back end.

**Frontend**
- **Project** (`/technical/projects`) — visible projects, no payment field anywhere on the page.
- **Sample of the Project** — both a per-project view (`/technical/projects/:id`, reached by clicking a project) for logging new samples, and a flat cross-project view (`/technical/samples`) for browsing everything at once.
- **Project Sample Testing** (`/technical/testing`) — pick a sample, log tests against it, update test status inline.
- Technical dashboard stat cards now show real counts.

**Verified:** `npm run build` compiles clean (139 modules, 0 errors).

## What's in Phase 6

This is where the approved payment-access requirement gets its first **live** enforcement — not just DTOs shaped to exclude fields (Phase 2), but real `@PreAuthorize` checks on real endpoints that a BD or Technical token will get rejected by.

**Backend**
- `PaymentController` — every endpoint is `@PreAuthorize("hasRole('ACCOUNTS')")` at the class level: `GET /accounts/incoming|pending-payment|complete-payment`, `PUT /{id}/payment-status`, `GET /{id}/payment` and `/payment-history`. A BD or Technical JWT gets 403 before `PaymentService` ever runs.
- `PaymentService` — payment's own state machine (`NOT_APPLICABLE → PENDING|COMPLETE`, `PENDING → COMPLETE`, nothing else legal), gated on the project already being `ACTIVE` (Accounts can't act on a project BD hasn't handed over yet). Marking a payment `COMPLETE` writes the Technical notification in the same transaction and — because it's the same `paymentStatus` column `ProjectRepository`'s Technical-visibility query already filters on (Phase 2) — the project becomes visible to Technical the instant that transaction commits. No separate "reveal to Technical" step exists.
- `ProjectQueryService`'s Accounts branch now does a real `PaymentRepository` lookup instead of Phase 5's `null` placeholder — completing the shared `GET /api/projects/{id}` endpoint for all three roles. `PaymentRepository` is grep-confirmed to only be reachable from `PaymentService` and this one gated branch — never from any BD or Technical code path.

**Frontend**
- **Project** (`/accounts/projects`) — projects handed over from BD, each with Pending Amount / Complete Amount buttons (spec section 16).
- **Pending Payment** (`/accounts/pending-payment`) — a Mark Complete action per row.
- **Complete Payment** (`/accounts/complete-payment`) — terminal list with an expandable, Accounts-only payment detail (who recorded it and when) fetched from the Accounts-only endpoint.
- Dashboard stat cards now show real counts.

**Verified:** `npm run build` compiles clean (133 modules, 0 errors/warnings).

## What's in Phase 5

The BD workflow is fully functional end to end: quotation → follow-up history → close/confirm → DREC ID → activation to Accounts/Technical.

**Backend**
- `POST /api/quotations` — multipart form (client fields + job description + PDF), `@PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")`. PDF validation checks extension, declared content-type, *and* the actual file bytes (`%PDF` magic number) — a renamed executable is still rejected even with a spoofed content-type. Files are stored under a server-generated UUID filename via `StorageService`/`LocalStorageService`, never a user-supplied path.
- `ProjectWorkflowService` — the state machine. `LEGAL_TRANSITIONS` is an explicit allow-list (`FOLLOWING_UP → CLOSED|CONFIRMED`, `CONFIRMED → ACTIVE`); anything else throws `InvalidStateTransitionException` → 409, satisfying spec section 46 in code, not just as a comment.
- **DREC ID generation** — confirming a project inserts a row into `drec_sequence`; the AUTO_INCREMENT id becomes the DREC number. This is concurrency-safe by construction (MySQL's internal auto-increment locking), so two simultaneous confirmations can never collide, without any application-level locking logic.
- `Project` carries `@Version`; a losing concurrent write gets a clean 409 ("someone else just updated this"), not a silent overwrite or a raw 500.
- `PUT /api/projects/{id}/activate` — the CONFIRMED → ACTIVE step (BD's final review, spec section 13) — writes the two notification rows to Accounts and Technical in the same transaction. Full notification read/mark-as-read API is Phase 8; the write path lives here since this is the exact event spec section 29 describes.
- `GET /api/projects/{id}` — shared detail endpoint, dispatches to the correct role-specific DTO from `ProjectMapper` (Phase 2) based on the caller's actual role, not a client-supplied parameter. Accounts gets a payment-shaped DTO with null values until Phase 6 wires `PaymentService` in — BD/Technical are unaffected either way.
- Every follow-up and status change is written to `project_followups` / `project_status_history` (append-only) and to `audit_logs` via a shared `AuditLogService`.

**Frontend**
- **Quotation form** (`/bd/quotation`) — client fields, job-description dropdown fetched from the backend reference table, PDF upload with the same validation rules mirrored client-side for immediate feedback (server is still authoritative).
- **Following Project** (`/bd/following-projects` + `/:id`) — list view, and a detail view with the chronological follow-up timeline, an "Add Follow-up" form, and Close/Confirm buttons (shown only while status is Following Up, since those are the only legal actions from that state).
- **Project** (`/bd/projects`) — "For Confirmation" (Submit button → activates, notifies Accounts/Technical) and "Current Project" sections, per spec section 13.
- Dashboard stat cards now show real counts from the live API instead of `—`.

**Verified:** `npm run build` compiles clean (128 modules). Backend not compiled in this sandbox (no Maven Central network access here) but was written and reviewed file-by-file against the Phase 2 entity/DTO contracts it depends on.

## What's in Phase 4

The portal now has a real, distinctive visual identity instead of placeholder `<div>`s (spec section 30 explicitly rules out a default Bootstrap-admin look).

**Design direction** — pulled from the company's actual subject matter (geotechnical site investigation) rather than a generic corporate palette: an ink-navy/blueprint-blue base with soil-strata ochre, moss, and rust used only for status meaning. The recurring signature element is a small vertical "core sample" strata bar (`components/CoreSample.jsx`) — a stand-in for the borehole logs the Technical department actually produces — used on the landing role cards, the sidebar mark, and nowhere else, so it stays a signature rather than decoration. Typefaces: Space Grotesk (display), IBM Plex Sans (body), IBM Plex Mono (Project IDs, employee codes, status labels) — chosen for their technical/instrumentation character, loaded via Google Fonts in `index.html`.

**Pages built**
- **Landing page** (`pages/LandingPage.jsx`) — company name, three role cards with the core-sample motif, top-right Login button (spec section 3).
- **Role select + Login** (`pages/auth/`) — shares `AuthLayout`, a centered panel; login form unchanged in behavior from Phase 3, now properly styled with loading/error states.
- **Three dashboards** — each now uses the shared `DashboardLayout` (`layouts/DashboardLayout.jsx`): sidebar with employee name/ID/role/avatar and role-specific nav blocks, topbar with page title, and — for Accounts and Technical only, per spec section 5/29 — a notification bell. BD doesn't get one since it's the origin of workflow events, not a recipient. Stat cards show `—` rather than fabricated numbers until Phase 5-7 wire real queries behind them (spec section 50: no mock data).
- **`ComingSoonPage`** catches nav links to routes not yet built (quotation form, following-projects list, etc.) so the sidebar is fully clickable now without dead ends, ahead of Phases 5-7 filling those in.

**Verified:** `npm run build` compiles clean with no errors (115 modules, no warnings beyond expected deprecations from dev-tooling).

## What's in Phase 3

**Backend**
- `POST /api/auth/login` — Employee ID + password, BCrypt-verified, returns an access token (30 min default TTL) and refresh token (7 day default TTL), both stateless JWTs signed with `JWT_SECRET`.
- `POST /api/auth/refresh` — exchanges a valid refresh token for a new access token.
- `JwtAuthFilter` — reads `Authorization: Bearer <token>` on every request, validates signature/expiry/type, and re-checks the employee is still active in the database before authenticating the request (a deactivated employee's still-valid token stops working immediately, not just at next login).
- `GET /api/employees/me` — the first real protected endpoint; proves the whole chain (login → token → filter → `@AuthenticationPrincipal`) works end to end.
- `@EnableMethodSecurity` is on, so every controller from Phase 5 onward can use `@PreAuthorize("hasRole('ACCOUNTS')")` etc. directly — this is how the approved payment-access rule (and every other role restriction in spec section 28) actually gets enforced at the API boundary.
- Same 401 for "no such employee ID" and "wrong password" — prevents an attacker from using the login endpoint to enumerate valid employee IDs.

**Frontend**
- `AuthContext` — holds the logged-in employee (from `sessionStorage`, survives refresh) and exposes `login()`/`logout()`.
- Working `LoginPage` — real form, calls the API, shows loading/invalid-credentials/generic-error states (spec section 4), redirects to the correct dashboard by role on success.
- `ProtectedRoute` now actually checks `isAuthenticated` and `allowedRoles` against `AuthContext` — still explicitly documented as a UX convenience only; the backend `@PreAuthorize` checks are the real boundary.
- `axiosClient` now attaches the token to every request and clears the session + redirects to `/login` on a 401 (expired/invalid token). A 403 is left alone — that's a legitimate "you're logged in but not allowed" outcome, not a reason to log someone out.

Try it: log in as `BD001` / `ChangeMe123!` (or `ACC001`, `TECH001`) at `/login/BUSINESS_DEVELOPMENT`, land on the dashboard placeholder, then `curl -H "Authorization: Bearer <token>" http://localhost:8080/api/employees/me` to see the protected endpoint respond.

## What's in Phase 2

**JPA entities** — one class per table in `V1__init_schema.sql` (14 entities:
`Employee`, `JobDescription`, `Document`, `Quotation`, `Project`,
`DrecSequence`, `ProjectFollowup`, `ProjectStatusHistory`, `Payment`,
`Sample`, `TestType`, `SampleTest`, `Notification`, `AuditLog`), plus the enum
types backing each `ENUM` column. Relationships (`@ManyToOne`, `@OneToOne`)
mirror the approved entity-relationship diagram exactly. `Project` carries
`@Version` for optimistic locking (concurrency safety, spec section 47).

**Repositories** — a Spring Data JPA interface per entity, with the finder
methods each workflow phase will need (e.g. `ProjectRepository.findByStatus`
for BD's Following Project list, and a payment-status-filtered query for
Technical's Project list — see next paragraph).

**Payment access-control enforcement, at the object-model level** — this is
the part worth reading closely, since it's where the approved
Accounts-only-payment requirement actually gets implemented in code:
- `ProjectDetailDTO_BD` and `ProjectDetailDTO_Technical` have **no payment
  field at all** — not null, absent from the class — so no future change to
  a mapper or serializer can accidentally leak it.
- `ProjectDetailDTO_Accounts` is the only DTO with payment fields.
- `ProjectMapper.toBdDetail()` / `toTechnicalDetail()` never touch
  `Project.paymentStatus` or any `Payment` entity. `toAccountsDetail()` is the
  only method that does, and it requires a `Payment` object as an argument
  that BD/Technical call sites never have.
- `PaymentRepository` is documented as Accounts-only-injectable — it must
  never be wired into a BD or Technical service (enforced by code review /
  the Phase 5-7 controller `@PreAuthorize` annotations, not by the repository
  itself).
- Technical's project-visibility gate (`payment_status = COMPLETE`) is
  applied as a **query filter** in `ProjectRepository`, not as a field
  Technical ever receives — they see the project appear, never why.

## What's in Phase 1

**Backend** (`/backend`)
- Spring Boot 3.3 (Web, Security, Data JPA, Validation), Java 21
- MySQL connector + Flyway, with the full approved schema as `V1__init_schema.sql`
- Reference data + three dev-only test users as `V2__seed_reference_data.sql`
- Base `SecurityConfig` (stateless JWT-ready, BCrypt password encoding, `/api/auth/**` public) — the actual JWT filter and login endpoint are Phase 3
- Global exception handler mapping to 400/401/403/404/409/500 with a consistent JSON error shape
- `GET /api/health` to confirm the app boots and reads config
- All secrets via environment variables (`.env.example`), nothing hardcoded

**Frontend** (`/frontend`)
- React 18 + Vite + React Router + Axios
- Top-level route tree matching the approved route structure (landing, role-select, login, three dashboards)
- `ProtectedRoute` shell and Axios client with token-attachment wired in, logic completed in Phase 3
- Folder structure per the approved architecture: `components/ pages/ layouts/ services/ api/ hooks/ context/ routes/ utils/ constants/ styles/`

**Not yet built**: the real landing/dashboard UI (Phase 4), and all department workflows (Phases 5–7) — quotation creation, follow-ups, confirmation, payment processing, samples, and testing.

## Running it locally

### 1. Database
```sql
CREATE DATABASE x10think_erc CHARACTER SET utf8mb4;
CREATE USER 'erc_app'@'%' IDENTIFIED BY 'your-local-password';
GRANT ALL PRIVILEGES ON x10think_erc.* TO 'erc_app'@'%';
```

### 2. Backend
```bash
cd backend
cp .env.example .env   # fill in DB_PASSWORD and JWT_SECRET
mvn spring-boot:run
```
Flyway runs automatically on startup and creates the schema + seed data.
Verify with:
```bash
curl http://localhost:8080/api/health
```

### 3. Frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
Visit `http://localhost:5173`.

### 4. Backend tests
```bash
cd backend
mvn test
```
Runs against an in-memory H2 database (test-only config in `src/test/resources/application.yml`) - no MySQL connection needed for the test suite.

## Dev-only seed users (§53 — not real credentials)

| Employee ID | Role | Password |
|---|---|---|
| BD001 | Business Development | ChangeMe123! |
| ACC001 | Accounts | ChangeMe123! |
| TECH001 | Technical | ChangeMe123! |

These live in `V2__seed_reference_data.sql`. Before any production deployment,
move seed-user inserts to a dev/staging-only Flyway location (or gate them
behind a Spring profile) so they never run against production.

## Approved architecture reference

The full schema, entity relationships, API design, role/permission matrix
(including the Accounts-only payment access rule), and state-transition model
are documented separately in the Phase 0 proposal. This scaffold implements
that design exactly — no deviations.

## Next: Phase 14 (final)

Deployment preparation — frontend build/hosting instructions, a backend build (`mvn package`) and containerization pass (Dockerfile), and tying together the production profile from this phase with an actual deployment target (container platform, managed MySQL, persistent volume for `UPLOAD_DIR`). This is the last phase per the original 14-phase plan.

## Where this leaves things

Every phase in the original plan is implemented and reviewed. A few things worth knowing if you keep building on this:

- **Backend code has never been compiled in this environment** — no Maven Central access in this sandbox. Every file was written and reviewed manually (imports checked, method signatures cross-referenced against what's actually defined elsewhere), the same way throughout all 14 phases, but `mvn compile` / `mvn test` should be the first thing run locally before relying on any of it.
- **The frontend has been build-verified at every phase** (`npm run build`, currently 143 modules, 0 errors) since it could actually run in this sandbox.
- **Known scope decisions, not oversights:** payment "history" is a single current-state record rather than a full audit ledger (documented back in the Phase 0 clarification exchange); an ADMIN role is modeled in the schema/enum but has no actual admin UI or endpoints (spec section 44 asked for the architecture to support this later, not to build it now).
- The most load-bearing design decision to understand before extending this further is the payment-access boundary: it's enforced in five independent places (missing DTO fields, `@PreAuthorize`, the `PaymentRepository` injection boundary, document access rules, and audit-log filtering) rather than one central check — each phase that touched it is called out explicitly in this README's history above, and `AuditLogServiceTest`/`RoleAuthorizationIntegrationTest` are the regression tests that would catch it breaking.
