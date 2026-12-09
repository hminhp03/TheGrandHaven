# The Grand Haven — merged Module 1, 2, 3, 5 & 6

This deployable combines:

- **Module 1 (Tuyết):** authentication, staff/master data, guest profile, explicit consent and health/dietary profile.
- **Module 2 (Minh Phan):** retreat packages, villa catalogue and availability, booking, payment, reception arrivals, villa assignment/status, check-in and residence declaration.
- **Module 3 (Trường):** spa catalogue, slot search with therapist + treatment-room locking (BR-01), guest and reception spa booking, therapist schedule and session notes.
- **Module 5 (Gia Huy):** consolidated folio checkout, payment reconciliation, guest reviews and admin revenue/occupancy reports.
- **Module 6 (Thảo Bích):** housekeeping dashboard, cleaning tasks, minibar and laundry (auto-posted to the guest folio), maintenance reports.

The integrated source is in `src/java`; static files are under `web/assets/{css,js}` (Coding-Convention §12) and `web/images`; deploy `dist/TheGrandHeaven.war` to Tomcat 10.1+ (Jakarta Servlet 6, Java 17).
Reception starts checkout from **Checkout & invoice** (`/reception/checkout/invoice`); Admin opens **Revenue & reports**
(`/admin/revenue-dashboard`); guests review a checked-out stay from **My Bookings**.
After changing source, run **Clean and Build** in NetBeans: `build/` and `dist/` are generated and can be stale.

## Database setup

The database source of truth is `03-Design/Database/resort.sql` (46 tables, snake_case, demo data). It initializes a new
database and leaves an existing `TheGrandHaven` database intact. Run it with `-I` (QUOTED_IDENTIFIER ON is required by
the filtered indexes) and `-b` (stop at the first error):

```powershell
sqlcmd -S localhost,1433 -U sa -P "<password>" -I -b -f 65001 -i ../../03-Design/Database/resort.sql
```

For an existing database, back it up and run `03-Design/Database/resort_sync_existing_db.sql`; it applies compatible schema
updates without deleting existing rows. Check the result with `SELECT COUNT(*) FROM sys.tables` — it must return 46.

## Currency

VND (Vietnamese dong) is the only currency of the system: every amount in the database, the services and the views is
in VND, with no decimals (`DECIMAL(18,2)` columns always hold `.00`). There is no exchange-rate setting any more; the
old `VIETQR_VND_PER_USD` environment variable is no longer read. The demo data in `resort.sql` was converted from USD at
the fixed rate 1 USD = 25,766 VND. Use `com.grandhaven.util.MoneyUtil` to round (`round`) and display (`format`) money in
Java; tax, service charge and the 50% deposit are rounded half-up to whole dong.

Before starting Tomcat, configure the database credentials (the values below show the development defaults):

```text
GH_DB_URL=jdbc:sqlserver://localhost:1433;databaseName=TheGrandHaven;encrypt=false
GH_DB_USER=sa
GH_DB_PASSWORD=MyPassword*
```

The context path is the name the WAR is deployed under: in NetBeans it is *Project Properties → Run → Context Path*, and
copying `dist/TheGrandHeaven.war` into Tomcat's `webapps` gives `/TheGrandHeaven`. Check the real one in **Tomcat Manager →
Applications**. In the current NetBeans setup the app is deployed as `/TheGrandHaven` (note `Haven`, not `Heaven`), so the
initial URL is:

```text
http://localhost:8080/TheGrandHaven/
```

## Performance notes

A public page used to download 5–10 MB and spend over a second of CPU translating its text. What keeps it fast now:

- **gzip** — `CompressionFilter` compresses HTML/CSS/JS/SVG (Tomcat does not by default). `assets/css/styles.css` goes from
  2.5 MB to ~130 KB on the wire.
- **WebP images** — `scripts/optimize-images.sh` writes a `.webp` twin next to every large PNG/JPEG in `web/images`;
  `StaticAssetFilter` serves it under the original URL to browsers that accept WebP (1.7 MB hero → ~140 KB). Nothing in the
  JSPs, CSS or database changes. **Run the script again after adding or replacing an image** (needs `cwebp`:
  `brew install webp` / `apt install webp`), and commit the `.webp` files.
- **Cache headers** — images/fonts 7 days; CSS/JS 1 day when the URL carries `?v=…`, otherwise revalidated. Bump `?v=` when
  you change a stylesheet or script that is already linked with one.
- **Static files skip the session/DB filters** — `LocaleFilter` and `AccountStatusFilter` no longer run for CSS/JS/images
  (`StaticResources`).
- **i18n engine** (`assets/js/i18n.js`) memoises lookups; a miss used to scan the whole dictionary and hundreds of template
  regexes for every text node. The memo is cleared whenever a dictionary pack is registered.

All shared CSS/JS lives under `web/assets/{css,js}` (Coding-Convention §12). Do not re-add copies at the `web/` root: the
old root `styles.css` / `i18n.js` were stale duplicates and some pages were still loading them. Module 4 keeps its own
`web/css/fnb.css` and `web/js/fnb*.js`.

## Demo accounts

All active demo accounts use the common development password `Staff@123` in the database.

| Role | Login | Seed password |
|------|-------|---------------|
| Guest | `lily@guest.com` | `Staff@123` |
| Guest | `alex@guest.com` | `Staff@123` |
| Receptionist | `robert@staff.com` | `Staff@123` |
| Housekeeper | `elena@staff.com` | `Staff@123` |
| Admin | `admin@staff.com` | `Staff@123` |
| Chef / Spa Therapist | `marco@staff.com` / `sarah@staff.com` | `Staff@123` |
| 23 more therapists | `mai@`, `linh@`, … `@staff.com` | `Staff@123` |

## How the modules hand over to each other

1. **M2 booking → payment:** a booking is `Pending` until `booking_payment` is `Completed` (50% deposit or full), then `Confirmed`.
2. **M2 check-in:** needs a full residence declaration per guest (BR-06) and the balance paid; it assigns the villa and
   **opens the guest folio** (`folio`, status `Open`) in the same transaction.
3. **M6 minibar / laundry:** only stays with an `Open` folio are listed; each record posts a `folio_line_item` priced from
   `ancillary_item.unit_price` / `laundry_pricing` and updates the folio totals (BR-07).
4. **M3 spa:** a spa session belongs to a `room_booking` (the stay must be checked in); extra sessions beyond the package
   credits post to the same folio. A Spa Therapist signing in lands on `/spa/therapist/schedule`; reception reaches
   `/spa/reception` from the "Spa & Therapy" item of its menu.

5. **M5 checkout:** completed `booking_payment` rows are copied into the `payment` ledger when check-in opens the folio, in the
   same transaction. Reception reviews the folio, resolves pending spa / F&B orders, finalizes it, then settles by
   **Credit Card** (VNPay) or **QR Code** (VietQR transfer confirmed by reception). Checkout sets the stay to `Checked-Out`, the
   villa to `Vacant` / `Dirty` (M6 then cleans it) and enables the guest review. Checkout and review POSTs are CSRF protected.

Module 4 (F&B) is implemented: guests choose a stay and pre-select meals (`/fnb/stays`, `/fnb/meals`) or order à la carte
(`/fnb/alacarte`); the Chef account (`marco@staff.com`) opens the meal-preparation dashboard at `/fnb/chef/dashboard`, reads each
order (`/fnb/chef/order`) and updates its status (`/fnb/chef/order-status`). Kitchen cut-off and ownership checks live in `FnbGuard`.

`resort.sql` seeds master data and accounts only — **no bookings**. Bookings, payments, check-ins, spa sessions, orders and folios
are created at run time through the application (book as a guest, pay, check in at reception).

`resort.sql` is the only database script (schema, VNPay sandbox payment columns and sample data in one file). The former
`seed_demo_module5.sql` fixture (a sample invoice) was removed: create the invoice yourself by booking, checking in and
checking out through the application. Its `jane@guest.com` test guest account now lives in `resort.sql`.

Module 5 runtime configuration (optional unless the integration is used):

| Variable | Purpose |
| --- | --- |
| `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET` | VNPay merchant credentials for **Credit Card**; never commit them. |
| `VNPAY_RETURN_URL` | Public return URL ending in `/payments/vnpay/return` (VNPay IPN: `/payments/vnpay/ipn`). |
| `VNPAY_PAYMENT_URL` | Optional; defaults to the VNPay sandbox endpoint. |
| `VIETQR_BANK_CODE`, `VIETQR_ACCOUNT_NUMBER`, `VIETQR_ACCOUNT_NAME` | Receiving account for **QR Code**; without them starting a QR transfer fails with a configuration message. |
| `SEPAY_WEBHOOK_SECRET` | HMAC-SHA256 secret (at least 32 characters) matching the SePay webhook configuration. Never commit or send this secret in chat. |
| `GH_PUBLIC_BASE_URL` | Public application URL (with context) used in the checkout review e-mail. |
| `GH_REVIEW_BLOCKED_WORDS`, `GH_LOYALTY_POINTS_PER_STAY` | Optional review word filter / loyalty points per completed stay. |

Without gateway variables the application never fabricates a successful online payment. Module 5 regression tests are in
`test/com/grandhaven/checkout` (see `test/MODULE5-NOTES.md`; `test/run-module5-tests.ps1 [-SqlServer]`, where `-SqlServer`
only reads / rolls back inside the database that `GH_DB_*` points to).

### Booking VietQR confirmation (UC07)

The QR page checks `/my-bookings/vietqr-status?reference=...` every five seconds and opens the booking confirmation only
after the authenticated, owner-scoped service returns `completed`. It also provides a manual check, bilingual status,
and a sign-in link if the browser session expires. A bank app's successful-transfer screen is not itself confirmation
inside this application. If confirmation is delayed, retain the transfer reference and contact reception; do not pay again.

In SePay → Integrations → Webhooks, configure the linked receiving account as follows:

- Event: incoming money; enable the webhook and its delivery retries.
- URL: `https://<public-host>/<actual-context>/payments/sepay/webhook`. The context must match the application that
  serves the QR page (for example, `/TheGrandHaven`); update the URL when the tunnel host changes.
- Payload format: `application/json`.
- Authentication: **HMAC-SHA256**, using exactly the value of the running Tomcat process's `SEPAY_WEBHOOK_SECRET`.
  The endpoint expects `X-SePay-Timestamp` and `X-SePay-Signature`, not API Key/OAuth or unauthenticated callbacks.
- If filtering by payment prefix, use `VQR`; keep the QR's amount and transfer memo unchanged.

The handler verifies the raw request signature/timestamp and the service checks the recipient, amount, reference,
ownership, active hold and duplicate event before committing payment and booking updates. Successful callbacks return
HTTP 201 and `{"success":true}` for compatibility with older SePay webhooks. Rejections log only the reason category:
401 signature, 400 payload/transfer mismatch, 409 expired hold/reconciliation, 503 missing webhook configuration.
An expired hold requires reconciliation; it must not be auto-confirmed simply because money arrived.

Use the webhook's delivery history to verify that POST reaches the URL and receives 201. If no request reaches Tomcat,
check SePay's account/event filters, webhook enablement and public URL before changing the application.
References: [SePay webhook setup](https://developer.sepay.vn/vi/sepay-webhooks/tao-webhook),
[HMAC authentication](https://developer.sepay.vn/vi/sepay-webhooks/xac-thuc).

Isolated regressions (no bank or DB mutations):

```powershell
node --test test/js/booking-vietqr.test.cjs
```

`test/com/grandhaven/controller/booking/SepayWebhookServletRegressionTest.java` also covers signed callback acceptance,
bad/stale signatures, missing configuration, malformed/oversized bodies and reconciliation failures using a fake service.

Optional environment variables: `GH_DATA_KEY` (AES key for spa session notes, Module 3), `AES_SECRET_KEY` (health data,
Module 1), `GH_SMTP_*` / `SMTP_*` (mail).
