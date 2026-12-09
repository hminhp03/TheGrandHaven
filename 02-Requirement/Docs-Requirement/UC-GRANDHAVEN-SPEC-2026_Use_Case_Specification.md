# Use Case Specification Document

| Metadata               | Value                                                     |
| ---------------------- | --------------------------------------------------------- |
| **Document ID**  | UC-GRANDHAVEN-SPEC-2026                                   |
| **Project**      | The Grand Haven - Wellness Resort & Spa Management System |
| **Project Code** | ISP392-HOS-04                                             |
| **Course**       | Information System Programming Project (ISP392)          |
| **Version**      | 1.5                                                       |
| **Created Date** | 2026-09-16                                                |
| **Last Updated** | 2026-11-10                                                |
| **Author**       | BA Team - FA26-ISP392-IS2005-G4                           |
| **Status**       | Updated to merged implementation                                                  |

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Actor Catalog](#2-actor-catalog)
3. [Module 1 — Authentication &amp; Sensitive Health Profile](#3-module-1--authentication--sensitive-health-profile)
4. [Module 2 — Retreat Package &amp; Accommodation Booking](#4-module-2--retreat-package--accommodation-booking)
5. [Module 3 — Spa &amp; Therapy Scheduling Engine (CORE 1)](#5-module-3--spa--therapy-scheduling-engine-core-1)
6. [Module 4 — Dietary F&amp;B Management (CORE 2)](#6-module-4--dietary-fb-management-core-2)
7. [Module 5 — Consolidated Checkout &amp; Analytics](#7-module-5--consolidated-checkout--analytics)
8. [Module 6 — Housekeeping &amp; Villa Operations](#8-module-6--housekeeping--villa-operations)
9. [Traceability Matrix](#9-traceability-matrix)
10. [Appendix — Business Rules Reference](#10-appendix--business-rules-reference)

---

## 1. Introduction

### 1.1 Purpose

This document provides the detailed **Use Case Specification** for the **The Grand Haven Management System** — an integrated platform managing Villa bookings, Spa scheduling, dietary F&B management, consolidated billing, and housekeeping operations for a Wellness Resort. The specification follows the **Use Case Modeling** methodology within the SDLC.

### 1.2 Scope

The merged application covers 6 functional modules and retains the existing UC01–UC30 and UC01A identifiers. Authentication uses email/password and email-verification links. Admin manages staff and master data and inherits every staff workspace/action under its own identity. Guest notification bells and unsupported account-preference/security widgets are outside the implemented scope. External capabilities are limited to integrations present in the merged code.

### 1.3 Referenced Documents

| Ref ID | Document                                                | Location                                                              |
| ------ | ------------------------------------------------------- | --------------------------------------------------------------------- |
| REQ-01 | Information System Programming Project (ISP392-HOS-03) | 02-Requirement\ISP392-HOS-04.docx                                     |
| DIA-01 | Context Diagram & Use Case Diagram                      | 02-Requirement\Context_Diagram\Context_Diagram_The_Grand_Haven.drawio |

### 1.4 Conventions

- **Precondition**: State of the system before the use case begins
- **Postcondition**: State of the system after the use case succeeds
- **Main Flow (Basic Flow)**: The happy path — successful scenario
- **Alternative Flow**: Branching variations from the main flow
- **Exception Flow**: Error handling scenarios
- **Business Rules**: Constraints enforced by business logic (see Appendix)
- **Priority**: High / Medium / Low
- **Complexity**: High / Medium / Low

---

### 1.5 Implementation scope — 2026-11-03

Implementation root: `05-Development/TheGrandHeaven`. This Markdown revision describes the merged application. The sibling `.docx` is an older export and is not the current implementation baseline.

- UC01: email/password login, email-verification links and password reset. Existing demo credential buttons still use password login. The current demo/legacy authentication compatibility is retained; this revision does not certify a production authentication hardening.
- Guest pages: no notification bell in dashboard, account/profile, health, booking/itinerary portal, spa or dining headers. Form confirmations, validation errors and dining order-status feedback remain available; these are not a notification inbox.
- Admin inherits staff permissions in M2–M6, including mutations. Admin does not become the assigned therapist, housekeeper or Guest; audit entries keep the Admin account ID. CSRF checks, resource availability, valid status transitions, consent and transaction rules still apply.
- Guest-owned operations (personal bookings, folio, reviews and consent changes) keep their ownership restrictions. Admin staff authority does not grant the ability to submit a guest's consent or review as that guest.
- External integrations require configured credentials/services. No provider login, Google Calendar sync, scheduled therapy reminders, Stripe, PayPal, promotional-code redemption or ID-scanner integration is claimed by this revision.

| Existing use cases | Implemented workspace / behavior | Admin staff access |
| --- | --- | --- |
| UC01, UC01A | `/auth/login`, registration, email verification, password reset and logout | Admin uses its own login/session |
| UC02, UC05 | Guest health/consent/deletion; staff-filtered health read API | Admin reads consented physical, dietary and allergy data through `/api/health/profile?guestProfileId=...`; it does not grant consent for a guest |
| UC03, UC04 | `/admin/staff`, `/admin/master-data` | Staff accounts/roles and master data management |
| UC06, UC07, UC10 | Package/villa browsing, pending booking, payment confirmation, own bookings and itinerary | Guest ownership remains enforced; reception uses staff booking tools |
| UC08, UC09 | `/reception/dashboard`, arrivals/check-in, bookings, villa board and residence declarations | Full reception operations |
| UC11, UC12, UC15 | Spa availability, included/extra sessions, reception bookings and cancellation | `/spa/reception` and its staff actions |
| UC13, UC14 | Therapist schedule, session details, Completed/No-Show | `/spa/therapist/schedule` and session actions; works both directly and inside Admin workspace |
| UC16, UC19 | Guest meal preselection and extra à-la-carte orders | Guest-owned order entry remains restricted |
| UC17, UC18, UC20 | `/fnb/chef/dashboard`, order details and preparation/delivery status | Can prepare and deliver; sees staff-visible consented dietary/allergy data |
| UC21, UC22 | Reception invoice, settlement and checkout | `/reception/checkout/invoice` and checkout payment actions |
| UC23 | Guest feedback/reviews | Personal review ownership remains restricted |
| UC24, UC25 | Revenue dashboard and Excel reports | Admin reporting |
| UC26–UC30 | `/housekeeping/dashboard`, cleaning, minibar, laundry and maintenance | Full housekeeping and maintenance operations |

The existing UC/BR identifiers are retained. Ordinary staff keep their original role restrictions; the Admin inheritance above applies wherever a staff actor is named below.

### 1.6 Module 1 implementation alignment — 2026-11-10

Module 1 was aligned with the current working tree, including local authentication changes. See section 3 and the [Module 1 Technical Specification](../../04-Implement/Module%201%20Specificate/GRANDHAVEN-M1-IMP-001/GRANDHAVEN-M1-IMP-001_Technical-Specification.md). Source review is not an application/test execution or a production-security certification.

| Capability | Current implementation |
|---|---|
| Registration / verification / reset | Persisted hashed tokens; verification and reset links expire after 16 minutes. Mail errors can be swallowed. Shared token lookup does not enforce purpose, resend does not revoke old links, and consumption is not fully atomic. |
| Login / password | Actual stored password required, with BCrypt/plaintext compatibility and trimming; no master-password or demo-lockout bypass. Fifth wrong password locks for 15 minutes, including demo. New passwords are still persisted in plaintext. |
| Session / logout | Login replaces the session and sets a 30-minute idle timeout. Logout ends only the current session, with a request-origin guard and optional language retention. |
| Health / companion | Main edit confirmation is required; batch and companion saves are transactional. Only notes are encrypted. Existing companion spa-sharing can be preselected. Role-filtered read and legacy single-save gaps are detailed in UC02. |
| Staff | Search/create/edit/role/status with last-admin/self-deactivation guards. Creation does not set a password or send a welcome email. Deactivated sessions are rejected on their next dynamic request; role changes do not universally refresh existing sessions. |
| Master data | Five tabs: villa categories, physical villas, spa, packages and menu. Usage restrictions can block deactivation; the base package cannot be disabled. Audit is best-effort. |
| Health deletion | Own-health, companion-item, companion-person and companion-booking deletion have different checks. Full own-health endpoint checks password, active stays and owner bookings before its purge transaction. |
| Account privacy | Password/CSRF-confirmed EN/VI PDF export and Guest-only confirmed account erasure; erasure checks owner/member stays and finances, anonymizes/deactivates the account and retains historical keys/records. See UC01/UC05 for exact scope. |
| Admin overview / settings | Alert/access-review/audit-feed presentation samples are not a live audit query. Unsupported preference/authenticator/device controls are absent. EN/VI is interface state, not a stored marketing/SMS subscription. |

The existing UC01, UC01A, UC02–UC05 and numbered alternative/exception-flow identifiers are retained. No new BR identifiers are assigned. Differences from BR-03/BR-04/BR-05 are recorded as implementation limitations, not approved exemptions.

## 2. Actor Catalog

### 2.1 Human Actors

| Actor ID | Actor Name                                | Description                                                                                                                                                            | Associated Modules |
| -------- | ----------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ |
| ACT-01   | **Guest (Customer)**                | End-user who books retreat packages, fills out health/dietary profiles, schedules spa sessions, selects meals, and provides reviews                                    | M1, M2, M3, M4, M5 |
| ACT-02   | **Receptionist (Front Desk)**       | Staff who manages check-in/check-out, assigns villas, books extra spa services for guests, and processes consolidated invoices                                         | M2, M3, M5         |
| ACT-03   | **Spa Therapist / Yoga Instructor** | Staff who views daily schedule, accesses guest health notes (physical treatment data only), and marks session status                                                   | M3                 |
| ACT-04   | **F&B Staff / Chef**                | Kitchen staff who views aggregated daily meal orders, allergy warnings (food allergies only), and updates meal preparation status                                      | M4                 |
| ACT-05 | **System Manager (Admin)** | Manages master data, staff accounts and reports; can also perform Receptionist, Spa Therapist, Chef, F&B Staff, Housekeeper and Maintenance Staff operations using the real Admin identity. | M1, M2, M3, M4, M5, M6 |
| ACT-06   | **Housekeeper**                     | Operational staff who views prioritized room cleaning tasks, updates villa physical statuses, records minibar and laundry consumption, and reports maintenance defects | M6                 |

### 2.2 External System Actors

| Actor ID | Actor Name                                                         | Type            | Description                                                |
| -------- | ------------------------------------------------------------------ | --------------- | ---------------------------------------------------------- |
| SYS-01 | **Payment Gateway API (VNPay)** | External System | VNPay payment flows when configured; booking also provides a bank-transfer/VietQR flow. Stripe and PayPal are not implemented. |
| SYS-02 | **Configured SMTP mail service** | External System | Sends account verification and password-reset mail through EmailUtil. Automatic therapy reminders and Google Calendar synchronization are not implemented. |

---

## 3. Module 1 — Authentication & Sensitive Health Profile

*Assigned to: Student 1 — implementation alignment: 2026-11-10*

This section describes the current working tree in `05-Development/TheGrandHeaven`, including local authentication changes. Existing UC/AF/EF identifiers are retained. Supporting flows below do not introduce new use cases. Implementation limitations are stated explicitly rather than presented as completed security requirements.

### UC01: Register, Verify Email & Log In

| Field | Value |
|---|---|
| **Use Case ID** | UC01 |
| **Use Case Name** | Register, Verify Email & Log In |
| **Module** | Module 1: Authentication & Sensitive Health Profile |
| **Primary Actor** | Guest (ACT-01); existing Staff/Admin accounts also use password login |
| **Secondary Actor** | Configured email service (SYS-02) |
| **Priority** | High |
| **Complexity** | Medium |
| **Description** | A Guest registers and verifies email through a time-limited link, then signs in with the actual stored password. Existing accounts can use email or the role/demo identifier lookup supported by the application. Google/Facebook provider login is not implemented. |

**Preconditions:**

1. The application and account database are accessible.
2. Registration requires an email address; successful verification/reset email delivery requires configured mail service.
3. Successful login requires an existing, active, verified account, a matching password and no effective login lock.

**Postconditions:**

1. Registration creates an active, unverified Guest account, or updates an existing unverified account. Registration alone does not authenticate the user.
2. A successful verification marks the account verified and returns the user to Login; it does not automatically sign in.
3. Successful login resets failed attempts, invalidates the old session and creates a new authenticated session with a 30-minute idle timeout and CSRF token. The user is redirected according to role and any permitted continuation.

**Main Flow (Basic Flow):**

| Step | Actor | System |
|---|---|---|
| 1 | Guest opens `/auth/register` | Displays the registration form. |
| 2 | Guest submits name/contact information, email, password and confirmation | Checks required email, password confirmation and the shared password policy: 8–32 characters with uppercase, lowercase, digit and special character. |
| 3 | — | Creates the unverified Guest account and role, persists a verification-token hash, and attempts to send a verification link valid for 16 minutes. |
| 4 | Guest opens the email link | Checks that the token exists, is unused and unexpired; marks the account verified and the token used, then returns to Login. |
| 5 | User submits email/identifier and password at `/auth/login` | Finds the account, checks current lock, active status and verified email, then compares the actual stored password. |
| 6 | — | Resets login failures if no concurrent lock is effective; replaces the old session, stores account/role information and redirects to the permitted destination. |

**Alternative Flow:**

| ID | Condition | Steps |
|---|---|---|
| AF01-2 | User already has an account | Opens Login directly and continues from Step 5. Staff and Admin follow the same password-authentication checks. |

**Supporting flows within UC01:**

- **Unverified registration:** submitting an email belonging to an unverified account updates its submitted details/password and issues another verification link. A verified duplicate is rejected.
- **Resend verification:** the existing `resendOtp()` method sends another email link, not an OTP login challenge. The `verifyOtp()` method is deprecated and returns false.
- **Forgot/reset password:** `/auth/forgot-password` distinguishes unknown email, unverified email and link issued. A verified account receives a reset token valid for 16 minutes. `/auth/reset-password` validates the new password/confirmation, updates the password and marks the token used.
- **Account settings:** `/account/settings` and its aliases update the current account's name/phone or change its password after checking the current password, new-password policy and confirmation. Email is not changed by the contact-update method.
- **Export own account data:** `POST /account/privacy`, `action=export`, requires a session-owned identity, its dedicated CSRF token and the actual current password. The system reads allowlisted account/basic-profile, owned booking/payment/folio and consent data with a READ audit in one transaction, then returns a paginated EN/VI PDF. Passwords, tokens, identity documents, health records and other guests' details are excluded. There is no request queue or email delivery of the report.

**Exception Flow:**

| ID | Condition | Steps |
|---|---|---|
| EF01-1 | Email belongs to an already verified account | Rejects registration and asks the user to log in or recover the password. |
| EF01-2 | Verification token is invalid, expired or already used | Rejects the link; the user can request another verification email. |
| EF01-3 | Account/password check fails | Unknown identifier is rejected. For an active, verified account that reaches password checking, each wrong password updates the failure count atomically; the fifth failure locks login for 15 minutes, **including demo accounts**. A locked, inactive or unverified account is rejected before password validation. |

**Other error handling and implementation limits:**

- Password checks accept existing BCrypt hashes and legacy plaintext, compare case-sensitively and retain whitespace-trimming compatibility. There is no master/demo password bypass and no successful login with a missing stored password. New registration/change/reset paths currently persist plaintext in `password_hash`; this is not a claim of secure password storage.
- Verification tokens are 10 random alphanumeric characters; reset tokens are 32. Both are stored as SHA-256 hashes. The shared lookup does not filter token purpose, resend does not invalidate earlier tokens, and verification/reset consumption is not atomic across all writes.
- Mail failures may be logged and swallowed, so a success page or issued-link response does not prove delivery. The forgot-password controller retains a development reset link in the session.
- `POST /auth/set-demo-password` is retired and returns 410 Gone without updating credentials or creating an authenticated session.
- Wrong privacy-password confirmation five times temporarily blocks privacy operations for five minutes in that session. This is separate from the database-backed 15-minute login lock.

**Includes:** Verification by email link, password authentication, email-based reset and the supporting account settings/export flows above. Registration and email verification are separate from login.

**Business Rules:** No new BR identifier is assigned to password policy or lockout. BR-03 applies to account ownership and access control. Password-related BR numbers in source comments do not redefine the Appendix rules.

**Source evidence:** `AuthServiceImpl`, `AccountServiceImpl`, `AccountDaoImpl`, `LoginServlet`, `RegisterServlet`, `VerifyEmailServlet`, `ForgotPasswordServlet`, `ResetPasswordServlet`, `AccountSettingsServlet`, `AccountPrivacyServlet`, `AccountPrivacyServiceImpl`, `AccountDataPdf`, `PasswordPolicy` and `PasswordHasher`.

---

### UC01A: Secure Logout

| Field | Value |
|---|---|
| **Use Case ID** | UC01A |
| **Use Case Name** | Secure Logout |
| **Module** | Module 1: Authentication & Sensitive Health Profile |
| **Primary Actor** | Any authenticated user |
| **Secondary Actor** | — |
| **Priority** | Medium |
| **Complexity** | Low |
| **Description** | Ends the current authenticated session through `/auth/logout`; retains the interface language when available. |

**Preconditions:** The user has a current session. Expired/repeated requests are handled without restoring authentication.

**Postconditions:** The authenticated session is invalidated; the old session cannot access protected functions. A replacement session may contain only the language preference. The browser returns to Login.

**Main Flow (Basic Flow):**

| Step | Actor | System |
|---|---|---|
| 1 | User selects Logout | Receives GET or POST `/auth/logout`. |
| 2 | — | Checks request origin using `Sec-Fetch-Site`, or Referer/Host when that header is absent. |
| 3 | — | Invalidates the current session and optionally preserves language in a new unauthenticated session. |
| 4 | — | Redirects to `/auth/login`. |
| 5 | User reopens a protected function | Requires authentication again. |

**Alternative Flow:**

| ID | Condition | Steps |
|---|---|---|
| AF01A-1 | User has sessions on other devices | Only the current session is ended; logout-all-devices is not implemented. |
| AF01A-2 | User logs out from another module | The same handler invalidates the current session regardless of role/module. |

**Exception Flow:**

| ID | Condition | Steps |
|---|---|---|
| EF01A-1 | Session is already expired/invalid | Redirects to Login without displaying protected data. |
| EF01A-2 | Request is repeated | Does not reuse or restore the invalidated session. |

**Implementation limits:** A detected cross-site logout is ignored and redirected to Dashboard without invalidating the session. Requests lacking both origin-check headers are allowed. This handler does not require the form CSRF token. The same servlet also implements `/lang`; changing language is not logout.

**Business Rules:** Authentication/session termination; no additional BR identifier.

**Source evidence:** `LogoutServlet`.

---

### UC02: Complete Dietary & Health Profile

| Field | Value |
|---|---|
| **Use Case ID** | UC02 |
| **Use Case Name** | Complete Dietary & Health Profile |
| **Module** | Module 1: Authentication & Sensitive Health Profile |
| **Primary Actor** | Guest (ACT-01); the booker can declare data for permitted companions |
| **Secondary Actor** | Authorized staff consuming the role-filtered health API |
| **Priority** | High |
| **Complexity** | High |
| **Description** | Saves physical conditions, dietary preferences and food allergies for the account holder or a permitted companion. Explicit confirmation and notes encryption are implemented; limitations of consent, read authorization and individual save paths are stated below. |

**Preconditions:**

1. The user is authenticated; normal password login requires verified email.
2. The main own-profile flow resolves the account's guest profile. Companion operations require a Guest session and a permitted booking/declaration belonging to the booker.
3. State-changing forms must satisfy their configured CSRF checks.

**Postconditions:**

1. Submitted categories are persisted as `PHYSICAL_CONDITION`, `DIETARY_PREFERENCE` or `FOOD_ALLERGY`. Notes are encrypted; category, condition name and severity remain readable.
2. Successful nonempty edit-form batch saves record consent/timestamp and an UPDATE audit in the same transaction as health changes. Only submitted categories are replaced.
3. The system redirects to the health overview or the selected companion context with feedback.

**Main Flow (Basic Flow — own-profile edit form):**

| Step | Actor | System |
|---|---|---|
| 1 | Guest opens `/health/profile`, then Edit | Loads the account's profile and permitted stay/person choices. |
| 2 | Guest selects Myself and enters physical conditions, diets, allergies and notes | Displays existing data and the edit controls. The main confirmation checkbox starts unchecked. |
| 3 | Guest explicitly confirms consent and submits | Validates the submitted CSRF token and checks consent again on the server. No consent is recorded merely because the browser checkbox was clicked. |
| 4 | — | Builds the submitted category records; encrypts notes and replaces existing records for those categories. |
| 5 | — | Writes consent type `HEALTH_AND_DIETARY_PROFILE`, timestamp/IP and UPDATE audit using the batch transaction, then commits. |
| 6 | — | Redirects to the profile overview with a saved message. |

**Alternative Flow:**

| ID | Condition | Steps |
|---|---|---|
| AF02-1 | Guest updates existing data | Loads existing records, decrypts notes for display and resubmits with a fresh main confirmation. Only categories represented in the batch are replaced; an empty own batch returns without writes. |
| AF02-2 | Guest supplies only dietary or another subset of data | Saves the submitted categories; omitted categories are not automatically deleted. |

**Supporting companion flow within UC02:**

1. The booker chooses a stay and companion declaration in the same health-edit interface.
2. The form includes companion physical/dietary/allergy data, notes, declarant information, declaration confirmation and an optional spa-sharing choice.
3. `POST /health/companions` checks Guest access and CSRF; the service verifies the requested booking/person and booker authority rather than trusting form IDs.
4. The service validates allowed values, encrypts notes, replaces submitted categories and records consent/audit in one transaction. Companion rows use `declaration_id`, not a fabricated Guest account.
5. Physical data is shared with spa only when the sharing choice permits it. A valid sharing-only update can succeed without new rows; an empty companion submission without such a change is rejected.

The main declaration confirmation is required. The separate `consentSpa` control can be preselected when physical data was already shared; this exception must not be described as every consent checkbox always being unchecked.

**Role-filtered read flow within UC02:**

| Role | Current `/api/health/profile` and `/api/health/summary` GET behavior |
|---|---|
| Guest | Reads own profile; a different requested profile ID is rejected. |
| Spa Therapist | Reads physical-category records and decrypted notes through the shared API. |
| Chef | Reads food allergies/dietary preferences; condition notes are returned as null. |
| Admin | Reads the union of supported staff categories, with active Admin role, consent and deletion checks in SQL; READ audit shares the read transaction. |
| Receptionist/Housekeeper | Access is rejected. |
| Manager and other unsupported API roles | Do not automatically inherit the API's Admin branch; access is rejected. |

**Exception Flow:**

| ID | Condition | Steps |
|---|---|---|
| EF02-1 | Required confirmation is absent | Server rejects the submission and shows a consent message; disabling a browser button is not the only enforcement. |
| EF02-2 | Encryption/database/audit failure in batch or companion transaction | Rolls back that transaction and returns an error. The legacy single-record save uses separate DAO connections and does not provide the same atomic rollback guarantee. |

**Implementation limits:**

- The shared Therapist/Chef API query filters profile/category/deletion status but does not itself enforce therapist assignment or `consent_given=1`. Do not infer those checks from stronger spa/kitchen-specific queries elsewhere.
- Non-Admin READ audit failures can be ignored; failed notes decryption can result in empty displayed notes.
- The API POST handler accepts form parameters and resolves the profile from the session but lacks an explicit Guest-only role check. Its `/summary` alias also accepts POST, while the exact-path CSRF check lists `/api/health/profile`. These are implementation gaps, not intended exemptions from BR-03/BR-04.
- The legacy single-record save, batch save and companion save do not use one uniform consent type/transaction strategy. Account erasure later updates stored consent; consent history is not universally append-only.

**Includes:** Collect Explicit Consent; Encrypt Sensitive Health Data (implemented for notes). Per-entry removal and full-profile purge are separate UC05 supporting paths.

**Business Rules:** BR-03 (RBAC/data minimization), BR-04 (explicit consent). The limitations above remain subject to review; they do not redefine these rules.

**Source evidence:** `HealthProfileServlet`, `HealthProfileApiServlet`, `HealthProfileServiceImpl`, `ConsentServiceImpl`, `HealthProfileDaoImpl`, `CompanionHealthServlet`, `CompanionHealthServiceImpl`, `CompanionHealthDaoImpl`, `EncryptionUtil`, `CsrfProtectionFilter` and `views/health/health-profile-edit.jsp`.

---

### UC03: Manage Staff Accounts & Assign Roles

| Field | Value |
|---|---|
| **Use Case ID** | UC03 |
| **Use Case Name** | Manage Staff Accounts & Assign Roles |
| **Module** | Module 1: Authentication & Sensitive Health Profile |
| **Primary Actor** | System Manager / Admin (ACT-05) |
| **Secondary Actor** | — |
| **Priority** | High |
| **Complexity** | Medium |
| **Description** | Authorized Admin/Manager searches, creates, edits and activates/deactivates staff accounts and assigns stored roles. Staff workspace access keeps the operator's real identity. |

**Preconditions:** Authenticated Admin/Manager session; state-changing requests require the staff form CSRF token.

**Postconditions:** Account details/role/status are persisted. Newly created Staff accounts are active and verified but have no password set by this flow; no welcome email or invitation link is sent. Deactivated accounts cannot log in, and existing sessions are rejected at their next non-static request.

**Main Flow (Basic Flow):**

| Step | Actor | System |
|---|---|---|
| 1 | Admin opens `/admin/staff` | Lists staff; supports role, active/inactive and text filters. |
| 2 | Admin selects Add New Staff | Displays the staff form. |
| 3 | Admin enters name, email, phone and selects a supported role | Checks required name/email and duplicate account email. |
| 4 | Admin submits | Creates a Staff account and role assignment in the DAO transaction. |
| 5 | — | Writes a CREATE audit separately and returns updated staff feedback/list. Password onboarding remains outside this create operation. |

**Alternative Flow:**

| ID | Condition | Steps |
|---|---|---|
| AF03-1 | Admin edits staff | Updates name/email/phone/role after duplicate-email and last-active-admin checks. Role already cached in another authenticated session is not automatically refreshed by this operation. |
| AF03-2 | Admin deactivates staff | Rejects self-deactivation and removal of the last active Admin/Manager. A therapist with upcoming sessions first produces a warning; a second confirmation permits deactivation, without automatically cancelling/reassigning those sessions. Other existing sessions are invalidated on their next dynamic request, not synchronously at button click. |

**Exception Flow:**

| ID | Condition | Steps |
|---|---|---|
| EF03-1 | Email is used by another account | Rejects creation/update with duplicate-email feedback. |
| EF03-2 | Deactivation or role change would remove the last active Admin/Manager | Rejects the operation; staff hard deletion is not this use case. |

**Implementation limits:** Last-admin guards run in service logic and are not proven race-safe across simultaneous requests. Account/role writes and service audit are not a single transaction. Deactivation checks do not replace refreshing stale role information after a role change. No staff approval-request queue or automated welcome-email workflow exists.

**Business Rules:** BR-03. Each operational route/query remains responsible for its own role/resource authorization; this use case does not certify every DAO as enforcing RBAC.

**Source evidence:** `StaffManagementServlet`, `StaffServiceImpl`, `AccountDaoImpl`, `AuthFilter`, `AccountStatusFilter`.

---

### UC04: Manage Master Data

| Field | Value |
|---|---|
| **Use Case ID** | UC04 |
| **Use Case Name** | Manage Master Data (Villa Categories, Physical Villas, Spa Services, Retreat Packages, Dining Menu) |
| **Module** | Module 1: Authentication & Sensitive Health Profile |
| **Primary Actor** | System Manager / Admin (ACT-05) |
| **Secondary Actor** | — |
| **Priority** | High |
| **Complexity** | Medium |
| **Description** | Creates/edits supported reference data and controls active/available status, subject to item-specific validation and usage restrictions. |

**Preconditions:** Authenticated Admin/Manager with access to `/admin/master-data`; POST requires a valid CSRF token.

**Postconditions:** Valid changes are persisted and used by dependent catalog queries on subsequent loads. Inactivation/availability changes retain historical records; this is not hard deletion. No automatic push refresh of every open browser page is implied.

**Main Flow (Basic Flow):**

| Step | Actor | System |
|---|---|---|
| 1 | Admin opens Master Data | Displays Villa Categories (`villa`), Physical Villas (`inventory`), Spa Services (`spa`), Retreat Packages (`retreat`) and Dining Menu (`food`). |
| 2 | Admin selects a tab | Loads records; villa categories/inventory support their implemented search/filter/paging options. |
| 3 | Admin selects Add or Edit | Displays fields specific to the selected item type. |
| 4 | Admin submits details | Validates required fields, duplicate rules, price/capacity and item-specific restrictions; uploaded category images go through ImageStorageService. |
| 5 | — | Persists the record and attempts an audit entry; redirects back to the corresponding tab. |
| 6 | User later opens a dependent catalog | Reads the updated persisted content/availability. |

**Alternative Flow:**

| ID | Condition | Steps |
|---|---|---|
| AF04-1 | Admin edits an item | Saves validated changes; historical booking records are retained. Physical-villa category changes can be blocked while the villa is in use. |
| AF04-2 | Admin changes selling/availability status | Toggles active status for supported category/villa/spa/package items, or availability for menu items, subject to the restrictions below. This does not mean changing operational room status through the master-data form. |

**Exception Flow:**

| ID | Condition | Steps |
|---|---|---|
| EF04-1 | Deactivation affects unfinished bookings/services | Blocks the protected category/spa/package/villa operation rather than merely warning and always allowing an override. The base Bed and Breakfast package cannot be deactivated. |

**Other validation:** Duplicate names/number, invalid prices/capacity, missing records and invalid input are rejected according to item type. Image upload at the controller is limited to 5 MiB per file and 6 MiB per request. There is no treatment-room CRUD tab in this controller. `acknowledgeImpact` remaining in a method signature does not override a blocking service check. Master-data audit is best-effort and can fail after a successful business change.

**Business Rules:** BR-03 for administrative access; item-specific validations above do not introduce new numbered BRs.

**Source evidence:** `MasterDataServlet`, `MasterDataService`, `MasterDataServiceImpl`, relevant catalog DAOs and `ImageStorageService`.

---

### UC05: Exercise Right to Deletion

| Field | Value |
|---|---|
| **Use Case ID** | UC05 |
| **Use Case Name** | Exercise Right to Deletion — Health/Allergy Data and Supporting Account Erasure |
| **Module** | Module 1: Authentication & Sensitive Health Profile |
| **Primary Actor** | Guest (ACT-01) |
| **Secondary Actor** | — |
| **Priority** | High |
| **Complexity** | Medium |
| **Description** | Deletes the selected supported scope through distinct own-health, companion and account-erasure operations. Eligibility, confirmation and retained history differ between these paths. |

**Preconditions (main own-health purge):**

1. An authenticated session resolves the account and its guest profile.
2. The controller rejects an active stay reported by the shared stay service, then the own-profile eligibility query rejects owner bookings in Pending, Confirmed or Checked-In status. No evidence of a previous completed stay is required when neither blocker exists.
3. The form satisfies the configured CSRF check and supplies a nonempty confirmation password. If a stored account password exists, it must match.

**Postconditions:**

1. Own health rows in the purged guest-profile scope are hard-deleted, not merely hidden with a soft-delete flag.
2. A false `HEALTH_DATA_DELETION` consent record and a DELETE audit with metadata/row count are recorded in the same transaction as the purge. Deleted health content is not copied into that audit.
3. The account/basic profile and booking/payment/residence history remain unless the separate account-erasure flow is used; that flow also retains specified history and keys.

**Main Flow (Basic Flow — own-health purge):**

| Step | Actor | System |
|---|---|---|
| 1 | Guest opens Health Profile or Edit and chooses full health-data deletion | Displays the deletion warning/confirmation controls. |
| 2 | Guest confirms and submits the password | Receives `POST /health/delete` with identity resolved from the session. |
| 3 | — | Looks up the account, compares the stored password when present, checks active stays through CompanionHealthPage, requires a nonempty password and checks owner-booking eligibility. A stay-lookup error blocks deletion. |
| 4 | — | Starts a transaction, hard-deletes health rows for the guest profile, inserts consent withdrawal and DELETE audit, then commits. |
| 5 | — | Returns deletion feedback through the health flow. |

**Alternative Flow:**

| ID | Condition | Steps |
|---|---|---|
| AF05-1 | Guest removes an individual own-profile entry | `/health/profile/delete-item` deletes by item ID and guest-profile owner ID. This method does not perform the password, booking, withdrawal or audit steps of the full purge; it is not equivalent to full-profile deletion. |

**Supporting companion deletion within UC05:**

- `/health/companions/delete-item` removes one permitted declaration-linked entry, with its companion ownership checks and transactional audit. Do not assume the same ended-stay/password conditions as full companion deletion.
- `/health/companions/delete-guest` deletes one companion's data for a booking classified as past by the stay service; verifies that the declaration belongs to that booking.
- `/health/companions/delete` purges declaration-linked health for an eligible past booking of the account. Full companion paths check the stored password when present, record withdrawals and audit with the deletion transaction, and reject when nothing can be deleted.

**Supporting account erasure within UC05:**

1. At Account Settings, Guest chooses account deletion, enters the actual password and checks the initially unchecked confirmation box.
2. `POST /account/privacy`, `action=delete`, validates the dedicated CSRF token and takes the account ID only from the authenticated session user.
3. In a SERIALIZABLE transaction, the service locks/verifies the account, requires Guest type without staff roles, and rejects outstanding bookings, owner/member stays, unpaid/open folios or pending payments according to AccountPrivacyDao.
4. It deletes health linked directly through the account's guest profile, revokes stored consent and clears consent IP, clears basic-profile/identity fields, removes tokens/SSO identities/role links, anonymizes account name/email, clears phone/password and deactivates the account.
5. A DELETE audit is written in the same transaction; any failure rolls back the erasure. On success the current session is invalidated; other sessions are rejected on their next non-static request.

Account/profile keys and historical booking/payment/residence records remain. This operation does not promise to erase all backups, residence history or companion health linked only by `declaration_id`; companion deletion remains separate. Staff accounts cannot self-delete through this path. A missing stored password is rejected here; the legacy own-health/companion service checks instead skip comparison when no password is stored. The own-health controller still requires nonempty submitted text.

**Exception Flow:**

| ID | Condition | Steps |
|---|---|---|
| EF05-1 | Eligibility fails | Own-health controller blocks active stays and its DAO rejects owner Pending/Confirmed/Checked-In bookings; companion full purge requires a past booking; account erasure applies its owner/member/stay/financial checks. No deletion is performed through that failed operation. |
| EF05-2 | Guest cancels before submission | No deletion request is executed; the user returns to the previous page. |

**Other error handling and implementation limits:**

- Incorrect confirmation password, invalid target/CSRF, staff-account erasure or missing account-erasure confirmation is rejected. Five wrong privacy confirmations trigger the separate five-minute session-level privacy block.
- Own-health and full-companion service methods skip password comparison for an account without a stored password; the own-health controller additionally rejects blank submitted passwords. No SSO reauthentication fallback exists.
- Own-health password/stay/booking checks run before the deletion transaction. DataDeletionService accepts account/profile IDs without independently checking their relationship; its own booking query does not check room members or expired holds, so the separate controller stay check must not be omitted when describing the full endpoint. These boundaries differ from the account-erasure transaction.
- A failure inside a full-purge/account-erasure transaction rolls back its deletion/consent/audit writes. Individual own-entry deletion and legacy single-save paths do not inherit that guarantee.
- No decryption step is necessary before hard deletion. The previous `<<extend>> Encrypt Sensitive Health Data` explanation claiming decryption before purge is removed.

**Business Rules:** BR-05 (right to deletion), BR-03 (ownership/access); BR-04 applies to the sensitive-data consent records being managed. Current limitations are not a certification of complete compliance.

**Source evidence:** `DataDeletionServlet`, `DataDeletionServiceImpl`, `CompanionHealthPage`, `GuestProfileDaoImpl.hasActiveBookings`, `HealthProfileDaoImpl`, `CompanionHealthServlet`, `CompanionHealthServiceImpl`, `AccountPrivacyServlet`, `AccountPrivacyServiceImpl`, `AccountPrivacyDaoImpl` and `AccountStatusFilter`.

---

## 4. Module 2 — Retreat Package & Accommodation Booking

*Assigned to: Student 2*

---

### UC06: Browse & Filter Retreat Packages by Goal

| Field                     | Value                                                                                                                                      |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
| **Use Case ID**     | UC06                                                                                                                                       |
| **Use Case Name**   | Browse Available Retreat Packages and Filter by Goal                                                                                       |
| **Module**          | Module 2: Retreat Package & Accommodation Booking                                                                                          |
| **Primary Actor**   | Guest (ACT-01)                                                                                                                             |
| **Secondary Actor** | —                                                                                                                                         |
| **Priority**        | High                                                                                                                                       |
| **Complexity**      | Low                                                                                                                                        |
| **Description**     | Guest browses the catalog of available retreat packages and filters them by wellness goal (Weight Loss, Stress Relief, Yoga, Detox, etc.). |

**Preconditions:**

1. Guest has accessed the system (login optional for browsing)
2. Master data has retreat packages configured

**Postconditions:**

1. Guest views filtered list of retreat packages

**Main Flow (Basic Flow):**

| Step | Actor                                                         | System                                                                                               |
| ---- | ------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| 1    | Guest navigates to "Retreat Packages" page                    | System displays all available packages with images, descriptions, pricing                            |
| 2    | Guest selects filter criteria (goal: Weight Loss, Yoga, etc.) | System filters packages in real-time                                                                 |
| 3    | Guest views filtered results                                  | System displays matching packages with availability indicators                                       |
| 4    | Guest clicks on a package for details                         | System displays full package details (duration, included services, spa sessions, meals, villa types) |

**Alternative Flow:**

| ID     | Condition                 | Steps                                                                             |
| ------ | ------------------------- | --------------------------------------------------------------------------------- |
| AF06-1 | No packages match filter  | System displays: "No packages found. Try adjusting your filters" with suggestions |
| AF06-2 | Guest searches by keyword | System supports text-based search across package names and descriptions           |

**Exception Flow:** None

**Business Rules:** Package terms follow GWI Standards taxonomy

---

### UC07: Select Package, Choose Dates, Villa & Pay Deposit

| Field                     | Value                                                                                                            |
| ------------------------- | ---------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC07                                                                                                             |
| **Use Case Name**   | Select Package, Choose Dates, Select Villa Type & Pay Deposit                                                    |
| **Module**          | Module 2: Retreat Package & Accommodation Booking                                                                |
| **Primary Actor**   | Guest (ACT-01)                                                                                                   |
| **Secondary Actor** | Payment Gateway API (SYS-01)                                                                                     |
| **Priority**        | High                                                                                                             |
| **Complexity**      | High                                                                                                             |
| **Description**     | Guest selects a retreat package, chooses travel dates, selects a villa type, and pays a deposit securely online. |

**Preconditions:**

1. Guest is logged in
2. Guest has browsed and chosen a package (UC06)

**Postconditions:**

1. Booking is created with status "Confirmed (Deposit Paid)"
2. Deposit payment is processed and recorded
3. Villa inventory is reserved for the selected dates

**Main Flow (Basic Flow):**

| Step | Actor                                                      | System                                                                  |
| ---- | ---------------------------------------------------------- | ----------------------------------------------------------------------- |
| 1    | Guest selects a retreat package                            | System displays date selection calendar                                 |
| 2    | Guest chooses check-in and check-out dates                 | System validates availability for the selected dates                    |
| 3    | Guest selects villa type (category)                        | System shows available villas with pricing                              |
| 4    | Guest reviews booking summary (total cost, deposit amount) | System calculates total and deposit                                     |
| 5    | Guest clicks "Pay Deposit"                                 | System redirects to Payment Gateway (SYS-01)                            |
| 6    | Guest completes payment on gateway                         | Payment Gateway returns confirmation                                    |
| 7    | —                                                         | System confirms the existing pending booking, records payment and retains the reserved villa inventory |
| 8    | —                                                         | System displays booking confirmation with itinerary                     |

**Alternative Flow:**

| ID     | Condition                           | Steps                                            |
| ------ | ----------------------------------- | ------------------------------------------------ |
| AF07-1 | Selected dates have no availability | System suggests alternative dates or villa types |

**Exception Flow:**

| ID     | Condition                   | Steps                                                                                                              |
| ------ | --------------------------- | ------------------------------------------------------------------------------------------------------------------ |
| EF07-1 | Payment failed/declined     | System displays: "Payment was not processed. Please try again or use a different method" — Booking remains pending until successful payment or hold expiry |
| EF07-2 | Payment timeout             | System holds reservation for 15 minutes then releases if payment not completed                                     |
| EF07-3 | Concurrent booking conflict | System uses database locking to prevent overselling; displays: "This villa was just booked. Please select another" |

**Includes:** `<<include>>` Process Online Deposit Payment

**Business Rules:** N/A

---

### UC08: View Arrival Dashboard & Perform Check-In

| Field                     | Value                                                                                                                                                 |
| ------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC08                                                                                                                                                  |
| **Use Case Name**   | View Dashboard of Expected Arrivals & Perform Check-In                                                                                                |
| **Module**          | Module 2: Retreat Package & Accommodation Booking                                                                                                     |
| **Primary Actor**   | Receptionist (ACT-02) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                    |
| **Priority**        | High                                                                                                                                                  |
| **Complexity**      | Medium                                                                                                                                                |
| **Description**     | Receptionist views the daily arrival dashboard showing expected guests and performs the physical check-in process, assigning a specific villa number. |

**Preconditions:**

1. Receptionist is logged in
2. Guest has a confirmed booking for the day

**Postconditions:**

1. Guest is checked in
2. Specific villa number is assigned
3. Villa status changes to "Occupied"
4. Residence declaration data is collected (per Law on Residence 2020)

**Main Flow (Basic Flow):**

| Step | Actor                                              | System                                                                      |
| ---- | -------------------------------------------------- | --------------------------------------------------------------------------- |
| 1    | Receptionist opens "Today's Arrivals" dashboard    | System displays list of expected check-ins for the day with booking details |
| 2    | Receptionist selects a guest's booking             | System shows booking, stay and declaration details; ordinary reception users cannot read health/allergy records      |
| 3    | Receptionist verifies guest identity (ID/passport) | System displays ID data collection form                                     |
| 4    | Receptionist enters guest ID information     | System encrypts and stores ID data for residence declaration                |
| 5    | Receptionist assigns a specific villa number       | System validates villa availability and assigns                             |
| 6    | Receptionist confirms check-in                     | System updates booking status to "Checked-In", villa status to "Occupied"   |
| 7    | —                                                 | System makes the checked-in stay available to itinerary, spa, dining and folio functions                 |

**Alternative Flow:**

| ID     | Condition                        | Steps                                                                                  |
| ------ | -------------------------------- | -------------------------------------------------------------------------------------- |
| AF08-1 | Walk-in guest (no prior booking) | Receptionist creates new booking on-site → proceeds with check-in                     |
| AF08-2 | Guest arrives early              | Receptionist checks villa availability → assigns if available or puts on waiting list |

**Exception Flow:**

| ID     | Condition                                 | Steps                                                 |
| ------ | ----------------------------------------- | ----------------------------------------------------- |
| EF08-1 | Assigned villa is not ready (maintenance) | System warns and suggests alternative available villa |
| EF08-2 | Guest deposit not received                | System blocks check-in: "Deposit payment pending"     |

**Includes:** `<<include>>` Collect Residence Declaration Data (Law on Residence 2020)

**Business Rules:** Residence declaration for daily report to local police

---

### UC09: Manage Physical Villa Statuses

| Field                     | Value                                                                                                           |
| ------------------------- | --------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC09                                                                                                            |
| **Use Case Name**   | Manage Physical Villa Statuses                                                                                  |
| **Module**          | Module 2: Retreat Package & Accommodation Booking                                                               |
| **Primary Actor**   | Receptionist (ACT-02) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                              |
| **Priority**        | Medium                                                                                                          |
| **Complexity**      | Low                                                                                                             |
| **Description**     | Receptionist manages the real-time status of physical villas: Available, Occupied, Needs Cleaning, Maintenance. |

**Preconditions:**

1. Receptionist is logged in

**Postconditions:**

1. Villa status is updated and visible across all modules

**Main Flow (Basic Flow):**

| Step | Actor                                                                       | System                                                                                   |
| ---- | --------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------- |
| 1    | Receptionist navigates to "Villa Management"                                | System displays grid/map of all villas with current statuses (color-coded)               |
| 2    | Receptionist selects a villa                                                | System shows villa details: current status, current guest (if occupied), booking history |
| 3    | Receptionist changes status (e.g., Occupied → Needs Cleaning → Available) | System validates the state transition                                                    |
| 4    | Receptionist confirms                                                       | System updates status with timestamp                                                     |

**Alternative Flow:**

| ID     | Condition                                    | Steps                                                           |
| ------ | -------------------------------------------- | --------------------------------------------------------------- |
| AF09-1 | Bulk status update (housekeeping completion) | Receptionist selects multiple villas → sets all to "Available" |

**Exception Flow:**

| ID     | Condition                                                  | Steps                                                           |
| ------ | ---------------------------------------------------------- | --------------------------------------------------------------- |
| EF09-1 | Attempt to set "Available" while guest is still checked in | System blocks: "Guest [Name] is still checked in to this villa" |

---

### UC10: View Booking Details & Itinerary Timeline

| Field                     | Value                                                                                                          |
| ------------------------- | -------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC10                                                                                                           |
| **Use Case Name**   | View Overall Booking Details & Itinerary Timeline                                                              |
| **Module**          | Module 2: Retreat Package & Accommodation Booking                                                              |
| **Primary Actor**   | Guest (ACT-01)                                                                                                 |
| **Secondary Actor** | —                                                                                                             |
| **Priority**        | Medium                                                                                                         |
| **Complexity**      | Low                                                                                                            |
| **Description**     | Guest views their comprehensive booking details and daily itinerary timeline showing all scheduled activities. |

**Preconditions:**

1. Guest is logged in
2. Guest has at least one confirmed booking

**Postconditions:**

1. Guest views up-to-date booking and itinerary information

**Main Flow (Basic Flow):**

| Step | Actor                            | System                                                                            |
| ---- | -------------------------------- | --------------------------------------------------------------------------------- |
| 1    | Guest navigates to "My Bookings" | System displays list of all bookings (past, current, upcoming)                    |
| 2    | Guest selects a booking          | System displays booking details: package, dates, villa, payment summary           |
| 3    | Guest clicks "View Itinerary"    | System displays daily timeline: spa sessions, meals, yoga classes, check-out date |

---

## 5. Module 3 — Spa & Therapy Scheduling Engine (CORE 1)

*Assigned to: Student 3 — High Complexity*

---

### UC11: Schedule Spa/Therapy Sessions

| Field                     | Value                                                                                                                                                                                                      |
| ------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC11                                                                                                                                                                                                       |
| **Use Case Name**   | Schedule Spa/Therapy Sessions by Picking Date & Time Slot                                                                                                                                                  |
| **Module**          | Module 3: Spa & Therapy Scheduling Engine (CORE 1)                                                                                                                                                         |
| **Primary Actor**   | Guest (ACT-01)                                                                                                                                                                                             |
| **Secondary Actor** | — (internal scheduling only)                                                                                                                                                                       |
| **Priority**        | High                                                                                                                                                                                                       |
| **Complexity**      | High                                                                                                                                                                                                       |
| **Description**     | Guest who has booked a package schedules their included spa/therapy sessions by selecting a date, time slot, and preferred treatment type. The system auto-finds available therapists and treatment rooms. |

**Preconditions:**

1. Guest is logged in and checked in
2. Guest has a package with included spa sessions
3. Unused included credits remain for the selected treatment, or the Guest books it as a paid session (see EF11-2)

**Postconditions:**

1. Spa session is booked with assigned therapist and treatment room
2. Both therapist and treatment room are locked for the time slot
3. Session appears on guest's itinerary and therapist's daily schedule

**Main Flow (Basic Flow):**

| Step | Actor                                                     | System                                                                          |
| ---- | --------------------------------------------------------- | ------------------------------------------------------------------------------- |
| 1    | Guest navigates to "Schedule Spa Session"                 | System displays available treatment types (from their package)                  |
| 2    | Guest selects a treatment type                            | System displays date picker                                                     |
| 3    | Guest selects a date                                      | System queries available time slots using UC12 (Auto-Find)                      |
| 4    | —                                                        | System matches: Available Therapist AND Available Treatment Room simultaneously |
| 5    | System displays available time slots with therapist names | Guest selects a time slot                                                       |
| 6    | Guest confirms booking (a confirmation dialog shows how many more sessions the selected person can book that day) | System checks the daily session limit (BR-11), then locks therapist AND treatment room (database transaction) |
| 7    | —                                                        | System adds session to guest itinerary and therapist's schedule                 |
| 8 | — | System shows the booking confirmation; no external calendar synchronization is performed. |

**Alternative Flow:**

| ID     | Condition                           | Steps                                                                    |
| ------ | ----------------------------------- | ------------------------------------------------------------------------ |
| AF11-1 | No available slots on selected date | System suggests next available dates with open slots                     |
| AF11-2 | Guest reschedules existing session  | Guest picks a new slot; the same session is moved in place (service, price and charge line are kept) while it is still Scheduled and the change deadline (24h by default) has not passed; the new day must not already hold the maximum number of guest-booked sessions for that person (EF11-3) |
| AF11-3 | Guest cancels an existing session | Guest cancels a Scheduled session from My Itinerary before the change deadline (24h by default). A confirmation dialog states how many cancellations the room has left today and suggests Reschedule (AF11-2) instead. On confirmation the session is released and, for a paid session, the charge line is reversed |

**Exception Flow:**

| ID     | Condition                         | Steps                                                                                                           |
| ------ | --------------------------------- | --------------------------------------------------------------------------------------------------------------- |
| EF11-1 | Concurrent booking race condition | Database transaction ensures atomic lock of both therapist + room; second request fails with "Slot just booked" |
| EF11-2 | Included credits for the treatment used | System shows the treatment as a paid session with its price; booking it posts one charge line to the room folio (payment mode: Room or Pay at Use). No online payment is taken |
| EF11-3 | Daily session limit reached | The selected person already has the maximum number of non-cancelled sessions on that day (default 3; included and paid sessions both count). System refuses with error M3-024 and books nothing; the confirm button is hidden with a warning when no booking is left. Reception is not subject to this limit |
| EF11-4 | Cancellation quota used | The room has used its self-cancellation quota for the day (default max(2, 1 × number of guests), counted by cancellation date and reset at 00:00). The Cancel button is replaced by an explanation and a direct request fails with error M3-025; Reschedule stays available and Reception can still cancel |

**Includes:** `<<include>>` UC12: Auto-Find Available Therapist & Treatment Room

**Extends:**


**Business Rules:** BR-01 (2D Double-Booking Prevention), BR-11 (Guest Self-Service Limits)

---

### UC12: Auto-Find Available Therapist & Treatment Room

| Field                     | Value                                                                                                                                                                                                                                              |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC12                                                                                                                                                                                                                                               |
| **Use Case Name**   | Auto-Find Available Therapist & Treatment Room (2D Double-Booking Prevention)                                                                                                                                                                      |
| **Module**          | Module 3: Spa & Therapy Scheduling Engine (CORE 1)                                                                                                                                                                                                 |
| **Primary Actor**   | System (Internal)                                                                                                                                                                                                                                  |
| **Secondary Actor** | —                                                                                                                                                                                                                                                 |
| **Priority**        | High                                                                                                                                                                                                                                               |
| **Complexity**      | High                                                                                                                                                                                                                                               |
| **Description**     | System-driven use case that ensures a spa booking is only valid when BOTH a specific therapist AND a specific treatment room are available at the requested time. Implements 2-Dimensional double-booking prevention using database-level locking. |

**Preconditions:**

1. Treatment type and date/time are specified
2. Database contains therapist schedules and room availability

**Postconditions:**

1. A valid (Therapist, Room, Time) tuple is returned
2. Both resources are atomically locked in a database transaction

**Main Flow (Basic Flow):**

| Step | System                                                                |
| ---- | --------------------------------------------------------------------- |
| 1    | Receive query: treatment type + date + time slot                      |
| 2    | Query all therapists qualified for the treatment type                 |
| 3    | Filter therapists by availability (not booked at the requested time)  |
| 4    | Query all treatment rooms suitable for the treatment type             |
| 5    | Filter rooms by availability (not booked at the requested time)       |
| 6    | Cross-match: find combinations where BOTH therapist AND room are free |
| 7    | Return available (Therapist, Room) pairs to calling use case          |

**Exception Flow:**

| ID     | Condition                                 | Steps                                                                          |
| ------ | ----------------------------------------- | ------------------------------------------------------------------------------ |
| EF12-1 | No available therapists                   | Return empty result with message: "No therapists available for this time slot" |
| EF12-2 | No available rooms                        | Return empty result with message: "No treatment rooms available"               |
| EF12-3 | Therapists available but no matching room | Return empty result: "No valid therapist-room combination available"           |

**Business Rules:** BR-01 (Database transaction must lock both resources simultaneously)

---

### UC13: View Daily Schedule & Access Guest Health Notes

| Field                     | Value                                                                                                                                                              |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Use Case ID**     | UC13                                                                                                                                                               |
| **Use Case Name**   | View Daily Schedule & Access Guest Health Notes                                                                                                                    |
| **Module**          | Module 3: Spa & Therapy Scheduling Engine (CORE 1)                                                                                                                 |
| **Primary Actor**   | Spa Therapist / Yoga Instructor (ACT-03) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                 |
| **Priority**        | High                                                                                                                                                               |
| **Complexity**      | Medium                                                                                                                                                             |
| **Description**     | Therapist views their daily working schedule and accesses the specific health notes of assigned guests (limited to physical treatment data only — RBAC enforced). |

**Preconditions:**

1. Therapist is logged in
2. Sessions are assigned for the day

**Postconditions:**

1. Therapist views their schedule and relevant (RBAC-filtered) guest health data

**Main Flow (Basic Flow):**

| Step | Actor                                             | System                                                                                     |
| ---- | ------------------------------------------------- | ------------------------------------------------------------------------------------------ |
| 1    | Therapist opens "My Daily Schedule"               | System displays today's sessions: time, guest name, treatment type, room number            |
| 2    | Therapist selects a session to view guest details | System retrieves guest health notes                                                        |
| 3    | —                                                | System applies RBAC filter: shows only physical treatment data (e.g., back pain, injuries) |
| 4    | —                                                | System hides dietary allergies and food-related data from therapist view                   |
| 5    | Therapist reviews health notes before the session | —                                                                                         |

**Exception Flow:**

| ID     | Condition                              | Steps                                                        |
| ------ | -------------------------------------- | ------------------------------------------------------------ |
| EF13-1 | Guest has not completed health profile | System displays: "Guest has not provided health information" |

**Includes:** `<<include>>` Enforce RBAC: Physical Treatment Data Only

**Business Rules:** BR-03 (Data Minimization — backend SQL queries filter by data category)

---

### UC14: Mark Session as Completed or No-Show

| Field                     | Value                                                                                              |
| ------------------------- | -------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC14                                                                                               |
| **Use Case Name**   | Mark Session as "Completed" or "No-Show"                                                           |
| **Module**          | Module 3: Spa & Therapy Scheduling Engine (CORE 1)                                                 |
| **Primary Actor**   | Spa Therapist / Yoga Instructor (ACT-03) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                 |
| **Priority**        | Medium                                                                                             |
| **Complexity**      | Low                                                                                                |
| **Description**     | After a spa/therapy session, the therapist updates the session status to "Completed" or "No-Show". |

**Preconditions:**

1. Therapist is logged in
2. Session start time has passed

**Postconditions:**

1. Session status is updated
2. If No-Show, session credit may not be refunded (per policy)

**Main Flow (Basic Flow):**

| Step | Actor                                 | System                                                  |
| ---- | ------------------------------------- | ------------------------------------------------------- |
| 1    | Therapist views their schedule        | System shows sessions for today with status "Scheduled" |
| 2    | Therapist selects a completed session | System displays status options: "Completed", "No-Show"  |
| 3    | Therapist selects "Completed"         | System updates status, records completion time          |
| 4    | —                                    | System releases the treatment room and therapist slot   |

**Alternative Flow:**

| ID     | Condition            | Steps                                                                         |
| ------ | -------------------- | ----------------------------------------------------------------------------- |
| AF14-1 | Guest did not appear | Therapist selects "No-Show" → System logs no-show, optionally notifies guest |

---

### UC15: Manually Book Extra Spa Services & Charge to Villa Folio

| Field                     | Value                                                                                                                                                                           |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC15                                                                                                                                                                            |
| **Use Case Name**   | Manually Book Extra Spa Services for Guest & Charge to Villa Folio                                                                                                              |
| **Module**          | Module 3: Spa & Therapy Scheduling Engine (CORE 1)                                                                                                                              |
| **Primary Actor**   | Receptionist (ACT-02) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                              |
| **Priority**        | Medium                                                                                                                                                                          |
| **Complexity**      | Medium                                                                                                                                                                          |
| **Description**     | Receptionist books additional spa services for a checked-in guest (beyond package inclusions) and charges them to the guest's villa folio for consolidated billing at checkout. |

**Preconditions:**

1. Receptionist is logged in
2. Guest is currently checked in with an active booking

**Postconditions:**

1. Extra spa session is booked
2. Charge is added to guest's villa folio (linked via `Room_Booking_ID`)

**Main Flow (Basic Flow):**

| Step | Actor                                        | System                                                |
| ---- | -------------------------------------------- | ----------------------------------------------------- |
| 1    | Receptionist searches for the guest          | System displays guest booking details                 |
| 2    | Receptionist selects "Book Extra Spa"        | System displays available spa services with pricing   |
| 3    | Receptionist selects service, date, and time | System runs UC12 to find available slot               |
| 4    | Receptionist confirms booking                | System books session and adds charge to villa folio   |
| 5    | —                                           | System updates guest itinerary and therapist schedule |

---

## 6. Module 4 — Dietary F&B Management (CORE 2)

*Assigned to: Student 4*

---

### UC16: Pre-select Daily Meals from Auto-Filtered Menu

| Field                     | Value                                                                                                                                                             |
| ------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC16                                                                                                                                                              |
| **Use Case Name**   | Pre-select Daily Meals from Auto-Filtered Menu                                                                                                                    |
| **Module**          | Module 4: Dietary F&B Management (CORE 2)                                                                                                                         |
| **Primary Actor**   | Guest (ACT-01)                                                                                                                                                    |
| **Secondary Actor** | —                                                                                                                                                                |
| **Priority**        | High                                                                                                                                                              |
| **Complexity**      | Medium                                                                                                                                                            |
| **Description**     | Guest pre-selects their daily meals from a menu that is automatically filtered based on their dietary/allergy profile (e.g., vegan meals only, no peanut dishes). |
| **Decisions**       | D5 — each guest who has an account orders with their own account and gets their own filtered menu. D6 — allergy filtering applies only to account holders; servings ordered for room companions without an account are not filtered but are warned and flagged to the kitchen (see AF16-2, AF16-3). |

**Preconditions:**

1. Guest is logged in and checked in
2. Guest has completed dietary profile (UC02)
3. Daily menu is configured in the system

**Postconditions:**

1. Guest's meal selections are recorded for the day
2. Orders are aggregated in the Chef's dashboard

**Main Flow (Basic Flow):**

| Step | Actor                                                    | System                                                                                                |
| ---- | -------------------------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| 1    | Guest navigates to "Today's Menu"                        | System retrieves guest's dietary/allergy profile                                                      |
| 2    | —                                                       | System automatically filters out unsafe menu items (e.g., contains peanuts for peanut-allergic guest) |
| 3    | Guest views filtered menu for Breakfast / Lunch / Dinner | System displays safe options with nutritional info                                                    |
| 4    | Guest selects meals for each time slot                   | System validates selections                                                                           |
| 5    | Guest confirms selections                                | System saves meal orders and sends to kitchen dashboard                                               |

**Alternative Flow:**

| ID     | Condition                                            | Steps                                              |
| ------ | ---------------------------------------------------- | -------------------------------------------------- |
| AF16-1 | Guest modifies selections before kitchen cutoff time | System allows edits until 2 hours before meal time |
| AF16-2 | Guest orders more than one serving for a meal (servings for room companions without an account; maximum = number of guests in the room) | System saves the order with the note "[D6] Có suất cho người không có tài khoản — bếp hỏi trực tiếp về dị ứng" so the kitchen asks the companions about allergies directly |
| AF16-3 | The booker has declared consented food-allergy / dietary data for room companions without an account (Module 1 companion health declaration) | System still filters and blocks only by the ordering guest's own profile. Dishes that conflict with a companion's declaration stay orderable but show a warning "Not recommended to order on behalf of companions" with allergen / diet labels only (no names, no notes — BR-03) |

**Exception Flow:**

| ID     | Condition                          | Steps                                                                                                  |
| ------ | ---------------------------------- | ------------------------------------------------------------------------------------------------------ |
| EF16-1 | No profile data                    | System shows full menu with warning: "Please complete your dietary profile for personalized filtering" |
| EF16-2 | Guest selects after kitchen cutoff | System displays: "Ordering for this meal has closed"                                                   |

---

### UC17: View Daily Meal Prep Dashboard & Allergy Warnings

| Field                     | Value                                                                                                                                                                                                                                  |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC17                                                                                                                                                                                                                                   |
| **Use Case Name**   | View Daily Meal Prep Dashboard with Aggregated Orders & Allergy Warnings                                                                                                                                                               |
| **Module**          | Module 4: Dietary F&B Management (CORE 2)                                                                                                                                                                                              |
| **Primary Actor**   | F&B Staff / Chef (ACT-04) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                                                                                     |
| **Priority**        | High                                                                                                                                                                                                                                   |
| **Complexity**      | Medium                                                                                                                                                                                                                                 |
| **Description**     | Chef views the "Daily Meal Prep Dashboard" showing all aggregated meal orders for the day with specific allergy warnings per guest. System applies Data Minimization — Chef sees ONLY food allergies, NOT physical health conditions. |

**Preconditions:**

1. Chef is logged in
2. Meal orders exist for the day

**Postconditions:**

1. Chef views aggregated orders with food allergy alerts

**Main Flow (Basic Flow):**

| Step | Actor                                  | System                                                                                        |
| ---- | -------------------------------------- | --------------------------------------------------------------------------------------------- |
| 1    | Chef opens "Daily Meal Prep Dashboard" | System aggregates all meal orders by meal time (Breakfast/Lunch/Dinner)                       |
| 2    | —                                     | System applies UC20 (Data Minimization): masks all medical history, shows ONLY food allergies |
| 3    | Chef views orders grouped by dish      | System displays: dish name, quantity, villa number                                            |
| 4    | Chef views allergy warnings per order  | System highlights: "⚠ Villa 12 — Peanut Allergy", "⚠ Villa 5 — Vegan"                     |
| 5    | Chef begins meal preparation           | —                                                                                            |

**Includes:** `<<include>>` UC20: Mask Guest Medical History (Data Minimization)

**Alternative Flow:**

| ID     | Condition | Steps |
| ------ | --------- | ----- |
| AF17-1 | An order has more than one serving in total and the room has companions without an account whose consented food-allergy / dietary data was declared by the booker (D6) | System adds those allergy / diet flags to the order card together with the ordering guest's flags: labels and severity only, de-duplicated, no names or notes. Orders with a single serving show only the ordering guest's flags |

**Business Rules:** BR-03 (Chefs can ONLY see dietary allergies — enforced in backend SQL; companion flags read only category FOOD_ALLERGY / DIETARY_PREFERENCE with consent_given = 1 and is_deleted = 0)

---

### UC18: Update Meal Order Status

| Field                     | Value                                                                                   |
| ------------------------- | --------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC18                                                                                    |
| **Use Case Name**   | Update Meal Order Status (Preparing → Ready for Delivery)                              |
| **Module**          | Module 4: Dietary F&B Management (CORE 2)                                               |
| **Primary Actor**   | F&B Staff / Chef (ACT-04) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                      |
| **Priority**        | Medium                                                                                  |
| **Complexity**      | Low                                                                                     |
| **Description**     | Chef updates the status of each meal order as it progresses through preparation stages. |

**Preconditions:**

1. Chef is logged in
2. Meal orders exist with status "Ordered"

**Postconditions:**

1. Order status is updated and visible to delivery staff

**Main Flow (Basic Flow):**

| Step | Actor                                       | System                                      |
| ---- | ------------------------------------------- | ------------------------------------------- |
| 1    | Chef views orders in "Preparing" queue      | System displays orders with current status  |
| 2    | Chef selects an order                       | System shows order details                  |
| 3    | Chef updates status to "Ready for Delivery" | System records status change with timestamp |
| 4    | —                                          | System notifies delivery staff              |

---

### UC19: Order Extra A-la-carte Food/Drinks & Charge to Villa

| Field                     | Value                                                                                                                                              |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC19                                                                                                                                               |
| **Use Case Name**   | Order Extra A-la-carte Drinks/Food & Charge to Villa                                                                                               |
| **Module**          | Module 4: Dietary F&B Management (CORE 2)                                                                                                          |
| **Primary Actor**   | Guest (ACT-01)                                                                                                                                     |
| **Secondary Actor** | —                                                                                                                                                 |
| **Priority**        | Medium                                                                                                                                             |
| **Complexity**      | Low                                                                                                                                                |
| **Description**     | Guest orders additional food/drinks outside their package inclusions. Charges are added to their villa folio for consolidated billing at checkout. |

**Preconditions:**

1. Guest is logged in and checked in

**Postconditions:**

1. Extra F&B order is placed
2. Charge is added to guest's villa folio (via `Room_Booking_ID`)

**Main Flow (Basic Flow):**

| Step | Actor                                        | System                                         |
| ---- | -------------------------------------------- | ---------------------------------------------- |
| 1    | Guest navigates to "Extra Menu / A-la-carte" | System displays available items with pricing   |
| 2    | Guest selects items and quantities           | System calculates total                        |
| 3    | Guest confirms order                         | System saves order, adds charge to villa folio |
| 4    | —                                           | System sends order to kitchen dashboard        |

---

### UC20: Mask Guest Medical History (Data Minimization)

| Field                     | Value                                                                                                                                                                                                                                                                                                         |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC20                                                                                                                                                                                                                                                                                                          |
| **Use Case Name**   | Mask Guest's Full Medical History — Show Food Allergies Only                                                                                                                                                                                                                                                 |
| **Module**          | Module 4: Dietary F&B Management (CORE 2)                                                                                                                                                                                                                                                                     |
| **Primary Actor**   | System (Internal) |
| **Secondary Actor** | —                                                                                                                                                                                                                                                                                                            |
| **Priority**        | High                                                                                                                                                                                                                                                                                                          |
| **Complexity**      | Medium                                                                                                                                                                                                                                                                                                        |
| **Description**     | System-enforced data minimization use case. When Chef/F&B staff accesses guest data, the system automatically masks all medical/physical health information and only exposes food-related allergies (e.g., peanut, gluten, dairy). This MUST be enforced at the backend SQL/query level and Controller level. |

**Preconditions:**

1. A request for guest health data originates from a Chef/F&B role

**Postconditions:**

1. Only food allergy data is returned to the requesting context
2. Physical health data (back pain, injuries) is never exposed

**Main Flow (Basic Flow):**

| Step | System                                                                   |
| ---- | ------------------------------------------------------------------------ |
| 1    | Receive data access request from Chef/F&B context                        |
| 2    | Verify requesting user's role = Chef or F&B Staff                        |
| 3    | Execute SQL query with WHERE clause filtering: category = 'FOOD_ALLERGY' |
| 4    | Mask all other health categories (physical, mental, medical)             |
| 5    | Return filtered dataset to Controller layer                              |
| 6    | Controller renders only food allergy data in the view                    |

**Business Rules:** BR-03 (RBAC + Data Minimization — Receptionists cannot see either health or allergy data)

---

## 7. Module 5 — Consolidated Checkout & Analytics

*Assigned to: Student 5*

---

### UC21: Generate Consolidated Invoice at Check-Out

| Field                     | Value                                                                                                                                                                                                                 |
| ------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC21                                                                                                                                                                                                                  |
| **Use Case Name**   | Generate Consolidated Invoice at Check-Out                                                                                                                                                                            |
| **Module**          | Module 5: Consolidated Checkout & Analytics                                                                                                                                                                           |
| **Primary Actor**   | Receptionist (ACT-02) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                                                                    |
| **Priority**        | High                                                                                                                                                                                                                  |
| **Complexity**      | High                                                                                                                                                                                                                  |
| **Description**     | During guest check-out, receptionist generates a consolidated invoice that aggregates: Package cost, Extra Spa services, Extra F&B orders. System validates no pending/unpaid orders remain before allowing checkout. |

**Preconditions:**

1. Receptionist is logged in
2. Guest is currently checked in
3. Guest requests check-out

**Postconditions:**

1. Consolidated invoice is generated
2. All charges are aggregated via `Room_Booking_ID`

**Main Flow (Basic Flow):**

| Step | Actor                                          | System                                                                                               |
| ---- | ---------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| 1    | Receptionist initiates check-out for guest     | System retrieves all charges linked to`Room_Booking_ID`                                            |
| 2    | —                                             | System validates no pending/unpaid Spa or F&B orders exist                                           |
| 3    | —                                             | System aggregates: Package base cost + Extra Spa charges + Extra F&B charges − Deposit already paid |
| 4    | System displays consolidated invoice breakdown | Receptionist reviews with guest                                                                      |
| 5    | Receptionist confirms invoice is correct       | System finalizes the invoice                                                                         |

**Alternative Flow:**

| ID     | Condition               | Steps                                                                           |
| ------ | ----------------------- | ------------------------------------------------------------------------------- |
| AF21-1 | Guest disputes a charge | Receptionist can adjust/remove specific line items → System recalculates total |

**Exception Flow:**

| ID     | Condition                              | Steps                                                                                                   |
| ------ | -------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| EF21-1 | Pending/unpaid Spa or F&B orders exist | System blocks checkout: "Cannot check out: X unpaid orders remaining. Please settle before proceeding." |

**Includes:** `<<include>>` Validate No Pending Unpaid Spa/F&B Orders

**Business Rules:** BR-02 (Consolidated Billing Constraint), AHLEI Guest Folio & Night Audit Standards

---

### UC22: Process Final Payment & Change Villa Status

| Field                     | Value                                                                                                                                              |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC22                                                                                                                                               |
| **Use Case Name**   | Process Final Payment & Change Villa Status to Vacant                                                                                              |
| **Module**          | Module 5: Consolidated Checkout & Analytics                                                                                                        |
| **Primary Actor**   | Receptionist (ACT-02) or Admin (ACT-05) |
| **Secondary Actor** | Payment Gateway API (SYS-01)                                                                                                                       |
| **Priority**        | High                                                                                                                                               |
| **Complexity**      | Medium                                                                                                                                             |
| **Description**     | Receptionist processes the remaining balance payment (consolidated invoice minus deposit) and changes the villa status to "Vacant/Needs Cleaning". |

**Preconditions:**

1. Consolidated invoice is generated (UC21)
2. Guest has reviewed and accepted the invoice

**Postconditions:**

1. Final payment is processed and recorded
2. Villa status is changed to "Vacant / Needs Cleaning"
3. Booking status is updated to "Checked-Out"
4. Guest's loyalty/stay history is updated

**Main Flow (Basic Flow):**

| Step | Actor                                          | System                                                          |
| ---- | ---------------------------------------------- | --------------------------------------------------------------- |
| 1    | Receptionist selects payment method with guest | System displays remaining balance                               |
| 2    | Receptionist initiates payment                 | System sends request to Payment Gateway (SYS-01)                |
| 3    | Payment is processed                           | Gateway returns confirmation                                    |
| 4    | —                                             | System records payment, updates booking status to "Checked-Out" |
| 5    | —                                             | System changes villa status to "Needs Cleaning"                 |
| 6    | —                                             | System sends checkout summary email to guest                    |

**Exception Flow:**

| ID     | Condition     | Steps                                                                                                  |
| ------ | ------------- | ------------------------------------------------------------------------------------------------------ |
| EF22-1 | Payment fails | System keeps guest checked-in: "Payment was not processed. Please try again or use alternative method" |

**Includes:** `<<include>>` Process Payment via Payment Gateway

---

### UC23: Submit Review & Rating after Checking Out

| Field                     | Value                                                                                               |
| ------------------------- | --------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC23                                                                                                |
| **Use Case Name**   | Submit Review & Rating for Retreat Experience                                                       |
| **Module**          | Module 5: Consolidated Checkout & Analytics                                                         |
| **Primary Actor**   | Guest (ACT-01)                                                                                      |
| **Secondary Actor** | —                                                                                                  |
| **Priority**        | Low                                                                                                 |
| **Complexity**      | Low                                                                                                 |
| **Description**     | After checkout, the guest can submit a review and star rating for their overall retreat experience. |

**Preconditions:**

1. Guest has completed checkout
2. Guest is logged in

**Postconditions:**

1. Review and rating are saved
2. Rating contributes to resort's overall score

**Main Flow (Basic Flow):**

| Step | Actor                                               | System                                                      |
| ---- | --------------------------------------------------- | ----------------------------------------------------------- |
| 1    | Guest receives post-checkout email with review link | —                                                          |
| 2    | Guest clicks link and navigates to review page      | System displays review form: star rating (1-5), text review |
| 3    | Guest submits review                                | System validates (minimum content length, no profanity)     |
| 4    | —                                                  | System saves review and updates aggregate rating            |

**Alternative Flow:**

| ID     | Condition                                         | Steps                                        |
| ------ | ------------------------------------------------- | -------------------------------------------- |
| AF23-1 | Guest submits from "My Bookings" (not email link) | Same flow — accessible from booking history |

---

### UC24: View Revenue Dashboard

| Field                     | Value                                                                                                                                                   |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC24                                                                                                                                                    |
| **Use Case Name**   | View Revenue Dashboard (Pie/Bar Charts)                                                                                                                 |
| **Module**          | Module 5: Consolidated Checkout & Analytics                                                                                                             |
| **Primary Actor**   | System Manager / Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                      |
| **Priority**        | Medium                                                                                                                                                  |
| **Complexity**      | Medium                                                                                                                                                  |
| **Description**     | Admin views revenue analytics dashboard with visual breakdowns (pie charts, bar charts) showing income distribution by Packages, Spa Services, and F&B. |

**Preconditions:**

1. Admin is logged in
2. Historical transaction data exists

**Postconditions:**

1. Revenue data is displayed in visual charts

**Main Flow (Basic Flow):**

| Step | Actor                                  | System                                                                      |
| ---- | -------------------------------------- | --------------------------------------------------------------------------- |
| 1    | Admin navigates to "Revenue Dashboard" | System aggregates revenue data                                              |
| 2    | —                                     | System renders: Pie chart (revenue by category), Bar chart (monthly trends) |
| 3    | Admin selects date range filter        | System recalculates and refreshes charts                                    |
| 4    | Admin drills down into a category      | System shows detailed line items                                            |

---

### UC25: Export Monthly Occupancy & Therapist Utilization Report

| Field                     | Value                                                                                                               |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC25                                                                                                                |
| **Use Case Name**   | Export Monthly "Occupancy & Therapist Utilization" Report to Excel                                                  |
| **Module**          | Module 5: Consolidated Checkout & Analytics                                                                         |
| **Primary Actor**   | System Manager / Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                  |
| **Priority**        | Medium                                                                                                              |
| **Complexity**      | Medium                                                                                                              |
| **Description**     | Admin exports a monthly report to Excel format showing villa occupancy rates and therapist utilization percentages. |

**Preconditions:**

1. Admin is logged in
2. Data exists for the requested month

**Postconditions:**

1. Excel file (.xlsx) is generated and downloaded

**Main Flow (Basic Flow):**

| Step | Actor                                          | System                                                               |
| ---- | ---------------------------------------------- | -------------------------------------------------------------------- |
| 1    | Admin navigates to "Reports" section           | System displays available report types                               |
| 2    | Admin selects "Occupancy & Utilization Report" | System displays month selector                                       |
| 3    | Admin selects month and year                   | System calculates occupancy % per villa, utilization % per therapist |
| 4    | Admin clicks "Export to Excel"                 | System generates .xlsx file with formatted sheets                    |
| 5    | —                                             | Browser downloads the file                                           |

---

## 8. Module 6 — Housekeeping & Villa Operations

*Assigned to: Student 6*

---

### UC26: View Prioritized Housekeeping Dashboard

| Field                     | Value                                                                                                                                                                                                                                    |
| ------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC26                                                                                                                                                                                                                                     |
| **Use Case Name**   | View Prioritized Housekeeping Dashboard                                                                                                                                                                                                  |
| **Module**          | Module 6: Housekeeping & Villa Operations                                                                                                                                                                                                |
| **Primary Actor**   | Housekeeper (ACT-06) or Admin (ACT-05) |
| **Secondary Actor** | Receptionist (ACT-02)*(data dependency)*                                                                                                                                                                                               |
| **Priority**        | High                                                                                                                                                                                                                                     |
| **Complexity**      | High                                                                                                                                                                                                                                     |
| **Description**     | Housekeeper views a real-time operational dashboard of Villas and Spa treatment rooms that need cleaning. The system automatically prioritizes rooms based on Receptionist expected arrival schedules, check-out events, and room types. |

**Preconditions:**

1. Housekeeper is logged into the system
2. Villas or Spa rooms exist with status "Vacant / Needs Cleaning" or dirty state

**Postconditions:**

1. Prioritized task list is rendered dynamically in real time
2. Tasks are categorized by priority level (HIGH, MEDIUM, LOW)

**Main Flow (Basic Flow):**

| Step | Actor                                             | System                                                                                                                                                                                     |
| ---- | ------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1    | Housekeeper accesses the "Housekeeping Dashboard" | System queries all physical rooms/villas requiring cleaning                                                                                                                                |
| 2    | —                                                | System cross-references with Front Desk Expected Arrivals (Today's Arrivals from Module 2)                                                                                                 |
| 3    | —                                                | System computes priority queue: HIGH (Villas with guests arriving within 2 hours or same day), MEDIUM (Standard vacant dirty villas), LOW (Spa treatment rooms between scheduled sessions) |
| 4    | —                                                | System displays interactive dashboard with color-coded priority badges, room numbers, villa types, and cleaning time estimates                                                             |
| 5    | Housekeeper selects a room to start cleaning      | System marks task as "In Progress" and logs housekeeper assignment                                                                                                                         |

**Alternative Flow:**

| ID     | Condition                   | Steps                                                                                                    |
| ------ | --------------------------- | -------------------------------------------------------------------------------------------------------- |
| AF26-1 | Filter by Zone / Villa Type | Housekeeper filters tasks by resort zone (e.g., Beachfront, Hillside) or Spa wing → System updates view |

**Business Rules:** BR-08 (Prioritized Cleaning Dispatch based on Arrival Schedule)

---

### UC27: Complete Cleaning Task & Update Villa Status

| Field                     | Value                                                                                                                                                                                                                                                                                                         |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC27                                                                                                                                                                                                                                                                                                          |
| **Use Case Name**   | Complete Cleaning Task & Update Villa Status                                                                                                                                                                                                                                                                  |
| **Module**          | Module 6: Housekeeping & Villa Operations                                                                                                                                                                                                                                                                     |
| **Primary Actor**   | Housekeeper (ACT-06) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                                                                                                                                                            |
| **Priority**        | High                                                                                                                                                                                                                                                                                                          |
| **Complexity**      | Medium                                                                                                                                                                                                                                                                                                        |
| **Description**     | Housekeeper marks a cleaning task as completed after inspecting and sanitizing the villa/spa room. The system records the completion timestamp and automatically updates the physical status of the Villa from "Vacant/Needs Cleaning" to "Available", allowing Receptionist to proceed with guest check-ins. |

**Preconditions:**

1. Room task is currently "In Progress" or assigned to the Housekeeper
2. Physical sanitization and inspection checklist are finished

**Postconditions:**

1. Cleaning task status is set to "Completed" with completion timestamp
2. `Villa.Physical_Status` changes from "Needs Cleaning" to "Available"
3. Front desk check-in dashboard immediately reflects the room as available for guest assignment (enables UC08)

**Main Flow (Basic Flow):**

| Step | Actor                                                      | System                                                                            |
| ---- | ---------------------------------------------------------- | --------------------------------------------------------------------------------- |
| 1    | Housekeeper opens the active cleaning task card            | System displays task details and completion checklist                             |
| 2    | Housekeeper confirms standard cleaning checklist completed | System validates required checklist items                                         |
| 3    | Housekeeper clicks "Mark Completed"                        | System logs`Completed_At` timestamp and staff ID                                |
| 4    | —                                                         | System updates`CLEANING_TASK.Task_Status` = "Completed"                         |
| 5    | —                                                         | System atomically updates`VILLA.Physical_Status` = "Available"                  |
| 6    | —                                                         | System pushes real-time status update to Front Desk Check-in Dashboard (Module 2) |

**Exception Flow:**

| ID     | Condition                                         | Steps                                                                                                 |
| ------ | ------------------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| EF27-1 | Checklist incomplete or pending maintenance issue | System prevents completion, alerts housekeeper to resolve checklist or file maintenance report (UC29) |

**Business Rules:** AHLA Housekeeping & Sanitation Standards, Real-time Room Turnover Synchronization

---

### UC28: Record Minibar & Extra Amenity Consumption

| Field                     | Value                                                                                                                                                                                                                                                                                                                      |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC28                                                                                                                                                                                                                                                                                                                       |
| **Use Case Name**   | Record Minibar & Extra Amenity Consumption                                                                                                                                                                                                                                                                                 |
| **Module**          | Module 6: Housekeeping & Villa Operations                                                                                                                                                                                                                                                                                  |
| **Primary Actor**   | Housekeeper (ACT-06) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                                                                                                                                                                         |
| **Priority**        | High                                                                                                                                                                                                                                                                                                                       |
| **Complexity**      | Medium                                                                                                                                                                                                                                                                                                                     |
| **Description**     | During room makeup or checkout inspection, housekeeper audits the villa minibar inventory and extra amenity replenishment. Housekeeper records consumed items via mobile/tablet; the system automatically calculates prices and pushes corresponding charge line items directly into the guest's Central Folio (Module 5). |

**Preconditions:**

1. Villa is occupied or under post-checkout cleaning inspection
2. Active booking folio exists for the room

**Postconditions:**

1. `MINIBAR_CONSUMPTION` record is saved
2. Charge line item (`FOLIO_LINE_ITEM`) with `Category = 'MINIBAR'` is automatically created in Guest Folio (Module 5)
3. Minibar stock balance is deducted

**Main Flow (Basic Flow):**

| Step | Actor                                                                                      | System                                                                                               |
| ---- | ------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------- |
| 1    | Housekeeper inspects minibar during villa service                                          | System displays default stock list and current guest booking info                                    |
| 2    | Housekeeper inputs consumed items and quantities (e.g., 2 Coconut Waters, 1 Artisan Snack) | System validates item availability and unit price                                                    |
| 3    | Housekeeper submits consumption record                                                     | System computes total:`Quantity × Unit_Price`                                                     |
| 4    | —                                                                                         | System creates`MINIBAR_CONSUMPTION` entry linked to `Booking_ID`                                 |
| 5    | —                                                                                         | System automatically pushes charge into`FOLIO_LINE_ITEM` (Category = "MINIBAR", Status = "POSTED") |
| 6    | —                                                                                         | System displays confirmation and updates remaining villa inventory count                             |

**Alternative Flow:**

| ID     | Condition                                                 | Steps                                                                                        |
| ------ | --------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| AF28-1 | Extra Amenity Request (Aromatherapy oil, Extra silk robe) | Housekeeper records extra amenity replenishment with fee → System adds amenity fee to Folio |

**Business Rules:** BR-02 (Consolidated Billing Constraint), BR-10 (Ancillary Folio Auto-Posting)

---

### UC29: Report Maintenance Issues & Lock Villa

| Field                     | Value                                                                                                                                                                                                                                                                                                  |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Use Case ID**     | UC29                                                                                                                                                                                                                                                                                                   |
| **Use Case Name**   | Report Maintenance Issues & Lock Villa                                                                                                                                                                                                                                                                 |
| **Module**          | Module 6: Housekeeping & Villa Operations                                                                                                                                                                                                                                                              |
| **Primary Actor**   | Housekeeper (ACT-06) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                                                                                                                                                     |
| **Priority**        | High                                                                                                                                                                                                                                                                                                   |
| **Complexity**      | Medium                                                                                                                                                                                                                                                                                                 |
| **Description**     | Housekeeper detects physical damage or equipment malfunction (e.g., defective HVAC, leaking plumbing, hot tub issue) and files an incident report. The system immediately locks the villa by switching its status to "Maintenance", preventing front desk from assigning arriving guests to this unit. |

**Preconditions:**

1. Housekeeper is logged in and inspecting/cleaning the villa
2. Defect or damage is identified

**Postconditions:**

1. `MAINTENANCE_REPORT` ticket is created with severity rating
2. `VILLA.Physical_Status` is immediately changed to "Maintenance"
3. Villa is locked out from Receptionist check-in assignment (UC08)
4. The report is available in the maintenance workspace for staff/Admin to review and resolve; no external alert dispatch is implemented

**Main Flow (Basic Flow):**

| Step | Actor                                                                                                  | System                                                                                 |
| ---- | ------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------- |
| 1    | Housekeeper selects "Report Maintenance Issue" for the villa                                           | System presents maintenance reporting form                                             |
| 2    | Housekeeper enters equipment name, damage description, and selects severity (Critical / Major / Minor) | System validates input                                                                 |
| 3    | Housekeeper submits report                                                                             | System generates`MAINTENANCE_REPORT` record                                          |
| 4    | —                                                                                                     | System immediately changes`VILLA.Physical_Status` = "Maintenance"                    |
| 5    | —                                                                                                     | System locks room in Receptionist Room Matrix to prevent room assignment (blocks UC08) |
| 6    | —                                                                                                     | System routes work order alert to resort maintenance department                        |

**Alternative Flow:**

| ID     | Condition                    | Steps                                                                                                                                                    |
| ------ | ---------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------- |
| AF29-1 | Issue resolved by technician | Maintenance marks ticket "Resolved" → System sets`VILLA.Physical_Status` = "Needs Cleaning" (requires housekeeper sign-off before becoming Available) |

**Business Rules:** BR-09 (Maintenance Room Lockdown)

---

### UC30: Record Guest Laundry Services & Auto-Charge Folio

| Field                     | Value                                                                                                                                                                                                                                                                |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Use Case ID**     | UC30                                                                                                                                                                                                                                                                 |
| **Use Case Name**   | Record Guest Laundry Services & Auto-Charge Folio                                                                                                                                                                                                                    |
| **Module**          | Module 6: Housekeeping & Villa Operations                                                                                                                                                                                                                            |
| **Primary Actor**   | Housekeeper (ACT-06) or Admin (ACT-05) |
| **Secondary Actor** | —                                                                                                                                                                                                                                                                   |
| **Priority**        | Medium                                                                                                                                                                                                                                                               |
| **Complexity**      | Medium                                                                                                                                                                                                                                                               |
| **Description**     | Housekeeper picks up guest laundry bags upon request, inputs garment counts and service type (Wash & Fold, Dry Cleaning, Express Eco-Steam). The system calculates the fee and automatically posts the charge to the guest's Folio for consolidation upon check-out. |

**Preconditions:**

1. Guest is currently staying in the villa
2. Guest requests laundry pickup or places laundry bag outside villa

**Postconditions:**

1. `LAUNDRY_REQUEST` entry is logged with item counts
2. Charge line item (`FOLIO_LINE_ITEM`) with `Category = 'LAUNDRY'` is automatically pushed to Guest Folio (Module 5)
3. Laundry status is set to "Processing"

**Main Flow (Basic Flow):**

| Step | Actor                                                                            | System                                                                         |
| ---- | -------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ |
| 1    | Housekeeper collects laundry bag from guest villa                                | Housekeeper selects guest room in laundry service screen                       |
| 2    | Housekeeper enters item count, garment categories, and selected turnaround speed | System calculates fee according to published resort laundry tariff             |
| 3    | Housekeeper reviews total and confirms submission                                | System records`LAUNDRY_REQUEST`                                              |
| 4    | —                                                                               | System automatically posts charge to`FOLIO_LINE_ITEM` (Category = "LAUNDRY") |
| 5    | —                                                                               | System generates tracking ticket for laundry delivery                          |
| 6    | Laundry is processed and returned to villa                                       | Housekeeper updates laundry status to "Delivered"                              |

**Business Rules:** BR-02 (Consolidated Billing Constraint), BR-10 (Ancillary Folio Auto-Posting)

---

## 9. Traceability Matrix

### 9.1 Use Case ↔ Actor Mapping

| Use Case |    Guest    | Receptionist | Therapist | Chef | Admin | Housekeeper | Payment API | Calendar API | Auth API |
| -------- | :----------: | :----------: | :-------: | :--: | :---: | :---------: | :---------: | :----------: | :------: |
| UC01     |      ✅      |              |          |      |      |            |            |              |    ✅    |
| UC01A    |      ✅      |      ✅      |    ✅    |  ✅  |  ✅  |     ✅     |            |              |          |
| UC02     |      ✅      |              |          |      |      |            |            |              |          |
| UC03     |              |              |          |      |  ✅  |            |            |              |          |
| UC04     |              |              |          |      |  ✅  |            |            |              |          |
| UC05     |      ✅      |              |          |      |      |            |            |              |          |
| UC06     |      ✅      |              |          |      |      |            |            |              |          |
| UC07     |      ✅      |              |          |      |      |            |     ✅     |              |          |
| UC08     |              |      ✅      |          |      |      |            |            |              |          |
| UC09     |              |      ✅      |          |      |      |            |            |              |          |
| UC10     |      ✅      |              |          |      |      |            |            |              |          |
| UC11     |      ✅      |              |          |      |      |            |            |      ✅      |          |
| UC12     | *(System)* |              |          |      |      |            |            |              |          |
| UC13     |              |              |    ✅    |      |      |            |            |              |          |
| UC14     |              |              |    ✅    |      |      |            |            |              |          |
| UC15     |              |      ✅      |          |      |      |            |            |              |          |
| UC16     |      ✅      |              |          |      |      |            |            |              |          |
| UC17     |              |              |          |  ✅  |      |            |            |              |          |
| UC18     |              |              |          |  ✅  |      |            |            |              |          |
| UC19     |      ✅      |              |          |      |      |            |            |              |          |
| UC20     | *(System)* |              |          |      |      |            |            |              |          |
| UC21     |              |      ✅      |          |      |      |            |            |              |          |
| UC22     |              |      ✅      |          |      |      |            |     ✅     |              |          |
| UC23     |      ✅      |              |          |      |      |            |            |              |          |
| UC24     |              |              |          |      |  ✅  |            |            |              |          |
| UC25     |              |              |          |      |  ✅  |            |            |              |          |
| UC26     |              |              |          |      |      |     ✅     |            |              |          |
| UC27     |              |              |          |      |      |     ✅     |            |              |          |
| UC28     |              |              |          |      |      |     ✅     |            |              |          |
| UC29     |              |              |          |      |      |     ✅     |            |              |          |
| UC30     |              |              |          |      |      |     ✅     |            |              |          |

### 9.2 Use Case ↔ Module Mapping

| Module                              | Use Cases                                        | Count                    |
| ----------------------------------- | ------------------------------------------------ | ------------------------ |
| M1: Authentication & Health Profile | UC01, UC01A (supporting), UC02, UC03, UC04, UC05 | 5 primary + 1 supporting |
| M2: Booking & Accommodation         | UC06, UC07, UC08, UC09, UC10                     | 5                        |
| M3: Spa Scheduling (CORE 1)         | UC11, UC12, UC13, UC14, UC15                     | 5                        |
| M4: F&B Management (CORE 2)         | UC16, UC17, UC18, UC19, UC20                     | 5                        |
| M5: Checkout & Analytics            | UC21, UC22, UC23, UC24, UC25                     | 5                        |
| M6: Housekeeping & Operations       | UC26, UC27, UC28, UC29, UC30                     | 5                        |
| **Total**                     |                                                  | **30**             |

### 9.3 Use Case Relationships

| Source UC | Relationship    | Target UC / Internal UC                          |
| --------- | --------------- | ------------------------------------------------ |
| UC02      | `<<include>>` | Collect Explicit Consent (Decree 356/2025)       |
| UC02      | `<<include>>` | Encrypt Sensitive Health Data                    |
| UC05      | `<<extend>>`  | Encrypt Sensitive Health Data                    |
| UC07      | `<<include>>` | Process Online Deposit Payment                   |
| UC08      | `<<include>>` | Collect Residence Declaration Data               |
| UC11      | `<<include>>` | UC12: Auto-Find Available Therapist & Room       |
| UC13      | `<<include>>` | Enforce RBAC: Physical Treatment Data Only       |
| UC17      | `<<include>>` | UC20: Mask Guest Medical History                 |
| UC21      | `<<include>>` | Validate No Pending Unpaid Orders                |
| UC22      | `<<include>>` | Process Payment via Payment Gateway              |
| UC26      | `<<include>>` | Query Expected Arrivals (M2)                     |
| UC27      | `<<extend>>`  | Update Villa Physical Status to Available (M2)   |
| UC28      | `<<include>>` | Auto-push Minibar Charge to Folio Line Item (M5) |
| UC29      | `<<extend>>`  | Lock Villa Physical Status to Maintenance (M2)   |
| UC30      | `<<include>>` | Auto-push Laundry Charge to Folio Line Item (M5) |

---

## 10. Appendix — Business Rules Reference

| Rule ID         | Rule Name                           | Description                                                                                                                                                                                                                                | Affected UCs           |
| --------------- | ----------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------------- |
| **BR-01** | 2D Double-Booking Prevention (Spa)  | A spa booking is valid ONLY if BOTH a specific Therapist AND a specific Treatment Room are available at the requested time. Database transaction must lock both resources simultaneously.                                                  | UC11, UC12             |
| **BR-02** | Consolidated Billing Constraint     | A guest CANNOT be checked out if they have pending/unpaid extra Spa or F&B orders. All charges must be settled via consolidated invoice.                                                                                                   | UC21, UC22, UC28, UC30 |
| **BR-03** | Role-Based Access and Admin Inheritance | Admin can perform all staff operations without switching or impersonating accounts. Ordinary Therapists see assigned physical treatment data; Chefs see dietary/allergy data; F&B delivery staff, Receptionists and Housekeepers do not see health data. Admin may read the union of staff-visible health categories, subject to consent, deletion filters and READ audit. Route guards and SQL checks enforce the added Admin access. | UC02, UC03, UC08, UC09, UC13–UC18, UC20–UC30 |
| **BR-04** | Explicit Consent for Sensitive Data | UI must use**unchecked** consent checkboxes (no pre-checked defaults) per Vietnam Decree 356/2025. Consent timestamp must be recorded.                                                                                               | UC02                   |
| **BR-05** | Right to Deletion                   | Guests can permanently delete their health/allergy data after their retreat ends. Deletion must be irreversible and logged for audit.                                                                                                      | UC05                   |
| **BR-06** | Residence Declaration               | Check-in process must collect ID data for temporary residence declaration per Law on Residence 2020. ID data must be encrypted at rest.                                                                                                    | UC08                   |
| **BR-07** | Guest Folio Aggregation             | Module 5 must aggregate all point-of-sale data (Spa, F&B, Minibar, Laundry) using `room_booking_id` as the primary link to calculate the final invoice dynamically.                                                                       | UC21, UC22, UC28, UC30 |
| **BR-08** | Prioritized Cleaning Dispatch       | Rooms must be dynamically prioritized by expected guest arrival ETA, prioritizing turn-around of arriving guest villas before general vacant inspections.                                                                                  | UC26                   |
| **BR-09** | Maintenance Room Lockdown           | Filing an active Maintenance Report immediately transitions `villa.physical_status` to "Maintenance", preventing room assignment in Front Desk operations until resolved.                                                                 | UC08, UC09, UC29       |
| **BR-10** | Ancillary Folio Auto-Posting        | Incurred charges from Housekeeping operations (Minibar, Laundry) must automatically generate ledger line items in `folio_line_item` linked by `room_booking_id`, prohibiting checkout without settlement.                               | UC21, UC22, UC28, UC30 |
| **BR-11** | Guest Self-Service Limits (Spa) | A Guest may book at most 3 non-cancelled spa sessions per person per day (included and paid sessions both count, rescheduling included) and may cancel at most max(2, 1 × number of guests) sessions per room per day, counted by cancellation date from 00:00. The limits apply to Guest self-service only; Reception, Therapist and Admin are exempt. Values are configurable and 0 turns a limit off. | UC11 |

---

*End of Use Case Specification Document*
