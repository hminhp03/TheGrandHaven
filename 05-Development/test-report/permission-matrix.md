# Permission matrix

Source: the filters declared in `web.xml` (`AuthFilter`, `HousekeepingAuthFilter`, `CheckoutAuthFilter`, `SpaAccessFilter`), `HousekeepingActor` and one Playwright run on 10-11/11/2026 (system test AUTH-SEC-03). Two rules were confirmed by the team on 11/11/2026 and the code was changed to match (see "Confirmed rules"). Cells marked **?** are not confirmed by code or by a test and are outside the scope of AUTH-SEC-03.

Roles: **G** Guest, **R** Receptionist, **A** Admin (= Manager), **H** Housekeeper, **C** Chef, **T** Spa Therapist. "Any" = any logged-in account.

| URL area | G | R | A | H | C | T | Enforced by |
|---|---|---|---|---|---|---|---|
| `/`, `/villas`, `/dining`, `/spa`, `/packages`, `/booking/new`, `/auth/*` | yes | yes | yes | yes | yes | yes | public |
| `/account/*`, `/itinerary` | yes | yes | yes | yes | yes | yes | `AuthFilter` (login only, no role check) |
| `/my-bookings/*` | yes | no | no | no | no | no | `AuthFilter` (guest only; Admin is also refused) |
| `/guest/folio`, `/guest/reviews/*`, `/checkout/review` | yes | no | no | no | no | no | `CheckoutAuthFilter` (Guest only) |
| `/reception/*` | no | yes | yes | no | no | no | `AuthFilter` (Receptionist, Admin) |
| `/reception/checkout/*`, `/checkout/*` | no | yes | yes | no | no | no | `CheckoutAuthFilter` (Receptionist; Admin inherits) |
| `/checkout/dashboard`, `/checkout/report`, `/admin/revenue-dashboard`, `/admin/analytics/*`, `/admin/report*`, `/admin/export-report` | no | no | yes | no | no | no | `CheckoutAuthFilter` (Admin) |
| `/admin/*` (dashboard, staff, master data) | no | no | yes | no | no | no | `AuthFilter` (Admin, Manager) |
| `/housekeeping/dashboard` | no | no | yes | yes | no | no | `HousekeepingAuthFilter` + servlet checks |
| `/housekeeping/minibar`, `/housekeeping/laundry` | no | no (confirmed) | yes | yes | no | no | `HousekeepingAuthFilter` + `HousekeepingActor.canWrite()` |
| `/spa/therapist/*` | no | no | yes | no | no | yes | `SpaAccessFilter` (Therapist, Manager) |
| `/spa/reception/*` | no | yes | yes | no | no | no | `SpaAccessFilter` (Receptionist, Manager) |
| other `/spa/*` (guest booking: `/spa/schedule*`, `/spa/stays`, `/spa/members`) | yes | no | no (confirmed) | no | no | no | `SpaAccessFilter` (Guest only) |
| `/spa-services`, `/spa-services/detail` | public, but the catalogue is locked for a guest without a Checked-In stay; staff and Admin (also embedded with `embed=admin`) can always view | | | | | | `SpaCatalogServlet` |
| `/fnb/meals`, `/fnb/alacarte`, `/fnb/stays` | yes | **?** | **?** | no (403 observed) | **?** | **?** | `FnbGuard` / servlets |
| `/fnb/chef/*` | no | no (403 observed) | yes (observed) | **?** | yes | **?** | `FnbGuard` / servlets |
| `/health/*`, `/api/health/*` | yes | **?** | **?** | **?** | **?** | **?** | servlets (CSRF filter only) |

## Confirmed rules (team, 11/11/2026)

1. **Receptionist cannot record minibar or laundry.** `HousekeepingActor.canWrite()` is now true only for Housekeeper and Admin/Manager. Receptionist keeps `canView()` and `canAssign()`. Result: `/housekeeping/minibar` and `/housekeeping/laundry` answer 403 for Receptionist, like `/housekeeping/dashboard`.
2. **The guest spa booking pages are for Guests only.** `SpaAccessFilter.GUEST_AREA` no longer contains Manager. Admin keeps oversight through `/spa/therapist/*`, `/spa/reception/*` and the read-only catalogue (`/spa-services`, `/spa-services/detail`). Admin could already open the booking pages, but had no guest profile, so every action ended in error M3-002.

AUTH-SEC-03 asserts these two rules plus the observed scope of Admin (opens `/housekeeping/dashboard`, `/spa/therapist/schedule`, `/fnb/chef/dashboard`, `/spa-services`; refused on `/my-bookings`, `/guest/folio`, `/spa/schedule`).

## Observed in the run of 10-11/11/2026 (before the change)

- Receptionist: `/housekeeping/dashboard` 403, `/housekeeping/minibar` 200, `/housekeeping/laundry` 200, `/spa/therapist/schedule` 403, `/fnb/chef/dashboard` 403.
- Admin: all five of the above answer 200.
- Housekeeper: `/my-bookings`, `/fnb/meals`, `/guest/folio` answer 403.

## Still open (out of scope of AUTH-SEC-03)

3. **Receptionist on `/admin/*`** is refused while Admin can enter `/reception/*`. Confirm this one-way rule is intended.
4. **Roles not covered by a filter.** `/fnb/meals`, `/fnb/alacarte`, `/health/*` and `/api/health/*` are checked inside the servlets. Confirm the intended roles so each can get a test.
5. **Role names.** Each filter reads the session role its own way: `AuthFilter` lower-cases and compares fixed strings (`admin`, `receptionist`, `guest`, `manager`); `CheckoutAuthFilter` compares the strings `Admin` / `Receptionist` / `Guest` with `equalsIgnoreCase`, accepts only a `String` session value and does not know `Manager`; `HousekeepingAuthFilter` uses the `RoleName` enum; `SpaAccessFilter` uses its own `SpaRoles` (to be removed when Module 3 is merged). Suggested rule: every filter resolves the role once with `RoleName.fromString(...)` and compares enum values. This is a refactor across Modules 1, 5 and 6, so it is a follow-up, not part of the test.
