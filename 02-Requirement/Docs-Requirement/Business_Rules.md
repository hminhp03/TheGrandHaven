# Business Rules — The Grand Haven

| Metadata               | Value                                                      |
| ---------------------- | ---------------------------------------------------------- |
| **Document ID**  | BR-GH-2026                                                 |
| **Project**      | The Grand Haven — Wellness Resort & Spa Management System |
| **Project Code** | ISP392-HOS-04                                              |
| **Version**      | 1.1                                                        |
| **Last Updated** | 2026-11-10                                                 |
| **Status**       | Draft                                                      |

> Nguồn: mục *3.3 Data Business Rules* và mục *5. Business Rules (Strict Constraints)* trong tài liệu SRS của nhóm. Giữ nguyên câu chữ gốc, chỉ chuyển sang Markdown và đánh số để tiện trích dẫn.
>
> Bổ sung 2026-11-10: quy tắc **Guest Self-Service Limits (Spa)** (mã BR-11) là quyết định của chủ Module 3 (Q31 trong `GRANDHAVEN-M3-IMP-003`), **không** có trong SRS gốc; ghi ở mục 2 và mục 3 để UC11 trích dẫn được.

---

## 1. Data Business Rules

| #  | Rule                                       | Description                                                                                                                                                                                                                                                                | Enforced On                                        |
| -- | ------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------- |
| 1  | Unique email                               | No two users may share the same email address.                                                                                                                                                                                                                             | Account creation and email change                  |
| 2  | Explicit Consent (Decree 356/2025)         | A guest's sensitive data cannot be stored unless is_consented is explicitly set to TRUE. UI cannot pre-check this box.                                                                                                                                                     | Consent_Record and Health_Profile creation         |
| 3  | Data Minimization / RBAC                   | Physical conditions are strictly viewable by Therapists. Dietary allergies are strictly viewable by Chefs. Receptionists cannot view either.                                                                                                                               | API/Database View querying on Health_Profile       |
| 4  | Right to Deletion                          | Health and allergy data must be soft-deleted (is_deleted=true) upon guest request, with an immutable record left in the Audit_Log verifying the deletion.                                                                                                                  | Health_Profile deletion                            |
| 5  | Encrypted Identity & Health Data           | Guest ID numbers, Passport details, and specific medical notes must be encrypted at rest in the database.                                                                                                                                                                  | Guest_Profile and Health_Profile insertion/updates |
| 6  | 2D Double-Booking Prevention               | A Spa_Session cannot be created if the chosen therapist_account_id OR treatment_room_id is already associated with another session that overlaps the requested start_time and end_time.                                                                                    | Spa_Session scheduling                             |
| 7  | Housekeeping & Folio Integration           | When a Minibar_Consumption or Laundry_Request is logged against a Room_Booking, the cost must instantly auto-generate a Folio_Line_Item.                                                                                                                                   | Minibar/Laundry entry creation                     |
| 8  | Booking requires Active Package            | A Guest may only book a Retreat_Package whose status is Active.                                                                                                                                                                                                            | Booking creation                                   |
| 9  | Audit Logs are Permanent                   | Once written, an Audit_Log entry cannot be edited or deleted by any user, including System Admins.                                                                                                                                                                         | Audit_Log manipulation                             |
| 10 | Consolidated Billing Lock                  | A Folio status cannot be changed to "Paid" (and consequently, a Villa cannot transition out of "Occupied") if there are unpaid Folio_Line_Items linked to it.                                                                                                              | Folio checkout / Payment processing                |
| 11 | Strict Check-In Prerequisites              | A Receptionist can ONLY check a guest into a Villa if its front_desk_status is 'Vacant' (or 'Expected Arrival') AND its housekeeping_status is 'Clean'. All other combinations (e.g., Vacant/Dirty) block the check-in action.                                             | Room_Booking check-in (System Controller)          |
| 12 | Overnight Dirty Guarantee                  | Every night at a system-defined time (e.g., 00:00 or during Night Audit), an automated job must query all Villas where front_desk_status is 'Occupied' and change their housekeeping_status to 'Dirty'. This guarantees the room appears on the morning cleaning schedule. | Daily Night Audit / Scheduled CRON Job             |
| 13 | Checkout Status Transition                 | When a Room_Booking is successfully Checked-Out, the Villa's front_desk_status immediately changes from 'Departure' to 'Vacant', AND its housekeeping_status automatically changes to 'Dirty'.                                                                             | Folio checkout / Room_Booking update               |
| 14 | Out of Order (OOO) vs Out of Service (OOS) | If a Maintenance_Report is filed with impact_level = 'OOO', the room is pulled from the sellable inventory entirely (major defect). If impact_level = 'OOS', the room remains in the sellable inventory but cannot be assigned to a guest today (minor/quick defect).      | Maintenance_Report creation / Inventory queries    |
| 15 | Expected Arrival Lifecycle                 | When the system date matches the check_in_date of a Booking, the assigned Villa's front_desk_status automatically changes from 'Vacant' to 'Expected Arrival' to alert Housekeeping of priority.                                                                           | Daily Morning initialization job                   |
| 16 | Departure Lifecycle                        | When the system date matches the check_out_date of an active Room_Booking, the Villa's front_desk_status automatically changes from 'Occupied' to 'Departure' to alert Housekeeping of impending check-out cleaning.                                                       | Daily Morning initialization job                   |

---

## 2. Business Rules (Strict Constraints)

- **2-Dimensional Double-Booking Prevention (Spa):** A Spa booking is only valid if both a specific Therapist AND a specific Treatment Room are available at the requested time. The database transaction must lock both resources simultaneously.
- **Consolidated Billing Constraint:** A guest CANNOT be checked out if they have pending/unpaid extra Spa or F&B orders.
- **Data Minimization (RBAC):**
  - Therapists can only see health data related to physical treatments (e.g., injuries, back pain).
  - Chefs can only see dietary allergies (e.g., peanut allergy, vegan).
  - Receptionists cannot see either. This must be enforced in the backend SQL queries and Controllers.
- **Guest Self-Service Limits (Spa)** *(added 2026-11-10, not in the original SRS)*: A guest may book at most 3 non-cancelled spa sessions per person per day and cancel at most max(2, 1 × number of guests) sessions per room per day (by cancellation date, from 00:00). The limits apply to guest self-service only; Reception, Therapist and Admin are exempt. Both values are configurable; 0 turns a limit off.

---

## 3. Ánh xạ sang mã BR trong Use Case Specification

Tài liệu `UC-XOAI-SPEC-2026_Use_Case_Specification.md` §10 dùng mã `BR-01`…`BR-11`. Bảng dưới nối hai hệ:

| Mã BR | Quy tắc tương ứng ở mục 1 / mục 2                      |
| ------ | ------------------------------------------------------------- |
| BR-01  | 2-Dimensional Double-Booking Prevention (mục 2)              |
| BR-02  | Consolidated Billing Constraint (mục 2)                      |
| BR-03  | #3 Data Minimization / RBAC                                   |
| BR-04  | #2 Explicit Consent (Decree 356/2025)                         |
| BR-05  | #4 Right to Deletion                                          |
| BR-06  | #5 Encrypted Identity & Health Data                           |
| BR-07  | #7 Housekeeping & Folio Integration                           |
| BR-08  | #15 Expected Arrival Lifecycle, #12 Overnight Dirty Guarantee |
| BR-09  | #14 Out of Order (OOO) vs Out of Service (OOS)                |
| BR-10  | #7 Housekeeping & Folio Integration (auto-posting)            |
| BR-11  | Guest Self-Service Limits (Spa) (mục 2, bổ sung 2026-11-10)  |
