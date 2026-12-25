# Aya Unified Document Management System (DMS) — Architecture & Design

## 1. Baseline Confirmation

Forensic verification across `stacks/db/mysql/`, `stacks/backend/php/`, and `stacks/mobile/android-native/` confirms that prior to this design:

- Only `student_documents` (`stacks/db/mysql/migrations/001_aya_v1_reconcile.sql`) existed as a legacy single-entity table (`student_id`, `text`, `image_link`, `document_link`).
- Legacy `tools/student.php` (`listOfStudentDocuments`, `createStudentDocument`, `updateStudentDocument`) relied on raw `mysqli_query` and external Firebase links; `app/api/fileUpload.php` is retired and absent from `stacks/backend/php/`.
- No unified DMS existed with folders, document versioning, SHA-256 checksums, polymorphic entity links, audit trails, tenant/guardian-child RBAC, or pluggable stream-based storage.

## 2. Goals & Non-Functional Requirements

1. **Multi-tenant isolation:** Every folder, document, version, entity link, and audit log entry is strictly scoped to `school_id` (`prime_schools.school_id`).
2. **Memory-safe streaming under 64 MiB PHP limit:** Upload ingestion and download delivery stream directly through PHP file/stream resources without buffering full payloads in PHP memory (`memory_limit = 64M` in `php:8.4-fpm-alpine`).
3. **Pluggable storage backends:** Abstract storage behind `Aya\Storage\StorageAdapterInterface` with a zero-dependency local disk default (`LocalDiskStorageAdapter` backed by Docker volume `aya_dms_data`) and an S3/Cloudflare R2 option (`S3CompatibleStorageAdapter` via streaming `curl` + AWS SigV4).
4. **Backward compatibility with `student_documents`:** Preserve `student_documents` untouched in MySQL 8.4 and surface legacy records as read-only compatibility items when `?include_legacy=true` is passed to `GET /api/v1/dms/documents`.
5. **Client decoupling:** Expose clean REST + `multipart/form-data` contracts under `/api/v1/dms/*` in `spec/openapi/aya-v1.yaml` so Flutter Web, Flutter Mobile, React Web, and Native Android consume the same API via `AYA_API_BASE_URL`.

## 3. Domain Model & MySQL 8.4 Schema (`002_aya_dms.sql`)

All tables use `InnoDB` with `utf8mb4` / `utf8mb4_0900_ai_ci`, zero `DEFINER=` clauses, and zero `'0000-00-00'` dates.

### 3.1 Tables

- **`dms_folders`**: Hierarchical folders (`parent_folder_id` self-FK) scoped by `school_id`, optional `school_class_id` and `school_div_id`, `category`, `visibility_scope` (`school|staff|class|division|student|guardian|private`), `created_by_prime_id`, `is_deleted`, timestamps.
- **`dms_documents`**: Logical document record (`school_id`, optional `folder_id`, `school_class_id`, `school_div_id`, `title`, `description`, `category`, `visibility_scope`, `current_version_id` nullable FK to `dms_document_versions.version_id` with `ON DELETE SET NULL`, `version_count`, creator metadata, `is_deleted`, `deleted_at`, timestamps).
  - **Circular FK avoidance:** New document creation inserts `dms_documents` with `current_version_id = NULL`, inserts version `1` into `dms_document_versions`, and updates `dms_documents.current_version_id` inside the same database transaction.
- **`dms_document_versions`**: Immutable file versions (`document_id` FK `ON DELETE CASCADE`, `school_id`, `version_number`, `storage_driver` `local|s3`, `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`, uploader metadata, `created_at`) with `UNIQUE(document_id, version_number)`.
- **`dms_entity_links`**: Polymorphic links attaching documents to Aya entities (`school|class|division|student|staff|notice|assignment|fee|exam`) with `UNIQUE(school_id, document_id, entity_type, entity_id)`.
- **`dms_audit_logs`**: Append-only compliance trail recording `upload|download|view|update_meta|new_version|link|unlink|delete` with `actor_user_id`, `actor_prime_id`, `actor_role`, and `detail_json`.

### 3.2 Legacy `student_documents` Compatibility

- `002_aya_dms.sql` never alters or drops `student_documents`.
- `GET /api/v1/dms/documents?include_legacy=true` joins `student_documents` with `prime_students` (`prime_students.school_id = :school_id AND student_documents.is_deleted = 0 AND prime_students.is_deleted = 0`), enforces student/guardian RBAC (own `student_id` or linked child `student_id`), and returns read-only items tagged with `source: "legacy_student_document"`, `read_only: true`, and `external_url`.
- All new uploads, versions, and entity links persist exclusively in `dms_*`.

## 4. Stream-Based Storage Adapter Contract

`Aya\Storage\StorageAdapterInterface` defines:

- `putStream(string $storageKey, mixed $stream, int $byteSize, string $mimeType): void`
- `getStream(string $storageKey): mixed` (returns readable PHP stream resource for chunked PSR-7 response streaming)
- `exists(string $storageKey): bool`
- `delete(string $storageKey): void`
- `driverName(): string` (`'local'` | `'s3'`)

### 4.1 `LocalDiskStorageAdapter` (Default)

- Root directory comes from `AYA_DMS_LOCAL_ROOT` (default `/var/lib/aya/dms`, outside `public/` so web servers never serve raw uploads directly).
- Storage keys must match strict canonical patterns (`schools/<school_id>/docs/<document_id>/v<n>_<uuid>.<ext>`): rejects `..`, null bytes, leading slashes, backslashes, and control characters.
- Uploads stream via `stream_copy_to_stream` to a staging temp file inside the destination directory, verify byte size and `hash_file('sha256', $tmpPath)` without loading the file into RAM, and atomically `rename()` into place.

### 4.2 `S3CompatibleStorageAdapter` (Cloudflare R2 / S3 Option)

- Selected when `AYA_DMS_STORAGE_DRIVER=s3`.
- Uses streaming `curl` (`CURLOPT_INFILE` / `CURLOPT_WRITEFUNCTION`) with AWS Signature Version 4 (`AYA_DMS_S3_ENDPOINT`, `AYA_DMS_S3_BUCKET`, `AYA_DMS_S3_REGION`, `AYA_DMS_S3_ACCESS_KEY`, `AYA_DMS_S3_SECRET_KEY`).
- Fails closed at startup/factory resolution if `s3` is enabled without required endpoint/bucket/credentials.

## 5. Security, MIME Validation & CORS

1. **Server-side MIME inspection:** Every upload is inspected on disk via `finfo_file(FILEINFO_MIME_TYPE)` (never trusting client `Content-Type` or filename extension alone) against a strict allowlist:
   - `application/pdf`
   - `image/png`
   - `image/jpeg`
   - `image/webp`
   - `text/plain`
   - `text/csv`
   - `application/vnd.openxmlformats-officedocument.wordprocessingml.document`
   - `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
   - HTML (`text/html`), SVG (`image/svg+xml`), PHP (`text/x-php`), and executables are rejected with `422 validation_error`.
2. **Upload size limit:** Enforced dynamically per tenant up to `AYA_DMS_MAX_UPLOAD_CEILING_BYTES` (default `10485760` = 10 MiB for default storage, configurable up to `104857600` = 100 MiB for BYO storage; rejects `0`-byte or oversized files with `422 validation_error`). Demo school (`school_id = 1`) is separately capped by `AYA_DMS_DEMO_SCHOOL_QUOTA_BYTES` (`20971520` = 20 MiB).
3. **Safe download headers:** Every `GET /api/v1/dms/documents/{document_id}/download` sets:
   - `Content-Type: <validated_mime_type>`
   - `X-Content-Type-Options: nosniff`
   - `Content-Disposition: attachment; filename="<sanitized>"`
   - `ETag: "<sha256>"`
   - `Cache-Control: private, no-store`
4. **CORS exposure:** `CorsMiddleware` includes `Access-Control-Expose-Headers: Content-Disposition, ETag` on allowed-origin responses so browser clients (`https://app.aya.shamik.app`) can read filenames and checksums.
5. **RBAC Matrix:**
   - **Tenant isolation:** Any folder/document/link outside `$session->requireSchoolId()` returns `403 forbidden_school_access`.
   - **`school_admin` / `principal`:** Full read, upload, metadata edit, versioning, linking, and soft delete across the school.
   - **`teacher`:** Read non-private (`school`, `staff`, `class`, `division`, `student`, `guardian`) documents; upload, version, link, and soft-delete documents they created or staff-managed (`school`/`staff`/`class`/`division`) documents.
   - **`guardian`:** Read-only (`403 forbidden_role` on writes) for `school` documents, documents matching the active linked child's `school_class_id`/`school_div_id` (column or `dms_entity_links` `class`/`division`), and documents linked to a linked `student_id` (`403 forbidden_child_link` if requesting another student).
   - **`student`:** Read-only (`403 forbidden_role` on writes) for `school` documents, own `school_class_id`/`school_div_id` documents, and documents linked to own `student_id`.

## 6. Soft-Delete Lifecycle & `aya_dms_data` Backup/Restore Runbook

- `DELETE /api/v1/dms/documents/{document_id}` performs a soft delete (`is_deleted = 1`, `deleted_at = NOW(6)`), writes a `delete` entry in `dms_audit_logs`, and retains underlying version blobs on disk/S3 so point-in-time recovery and audit forensics remain intact.
- **Production Storage (`hosted-server` -> Cloudflare R2 `aya-dms`):**
  - Production `hosted-server` uses `AYA_DMS_STORAGE_DRIVER=s3` talking via AWS SigV4 to `deploy/cloudflare/aya-dms-r2-gateway/` backed by Cloudflare R2 bucket `aya-dms` (\$0 10 GB free tier, zero egress).
  - Self-hosted deployments without S3/R2 default to `AYA_DMS_STORAGE_DRIVER=local` on volume `aya_dms_data:/var/lib/aya/dms`.
- **Per-Tenant BYO Storage & NGO Profile (Migration `013_aya_byo_storage_and_org_profiles.sql`):**
  - Schools and NGOs can connect their own **Google Shared Drive** (`GoogleDriveStorageAdapter`) or **custom S3-compatible bucket** (R2/MinIO/B2/Wasabi/AWS S3) via `GET/PUT /api/v1/dms/storage/config`, `POST /api/v1/dms/storage/test`, and `POST /api/v1/dms/storage/verify-integrity`. Credentials are encrypted at rest (`AYA_STORAGE_ENCRYPTION_KEY`, falling back to `AYA_AUTH_SECRET`).
  - `POST /api/v1/dms/org-profile/seed-ngo-starter` switches a tenant into NGO/foundation vocabulary (`org_vocabulary.dart`) and seeds starter folders.
  - Note: Presign responses continue to return the authenticated `/api/v1/dms/documents/{id}/preview?presign_token=...` route so tenant auth checks are never bypassed.

---

## 7. DMS 2.0 Expansion Specification (Stage 1 Target — Approved 2026-12-20)

DMS v1 established tenant-isolated tables, immutable SHA-256 versions, and streaming Cloudflare R2 storage. **DMS 2.0** expands Aya into a complete enterprise School Document Management System built for **both Academic users and School Backend Office Staff (`StaffTypeA/B/C/D`, Registrar, HR, Accounts, Transport/Estate, Exam Cell)** across 8 pillars (`004_aya_dms_v2.sql` + `/api/v1/dms/*` + Flutter `features/dms/`):

1. **Nested Folder Tree, Bulk Back-Office Intake & Split-Pane Vault Explorer:**
   - Full recursive `parent_folder_id` folder tree, breadcrumb bar, multi-file drag-and-drop batch upload (for clerks scanning stacks of admission forms or invoices), bulk folder move/tag/archive, and right-hand metadata/version/audit inspector on Desktop/Tablet (`>=840px`).
2. **Inline Authenticated Document Previewer (`pdfrx` + `InteractiveViewer`):**
   - Renders PDFs inline via **`pdfrx`** (PDFium, MIT, Web + Android + iOS), images/scans via pinch-zoom `InteractiveViewer`, and text/CSV/DOCX summaries directly inside Aya from authenticated bytes (plus 5-minute presigned R2 GET URLs for files `> 5 MB`), eliminating legacy `docs.google.com/gview` URL leaks.
3. **Department-Scoped Back-Office Staff RBAC (`StaffTypeA/B/C/D` & Confidential Vaults):**
   - Extends `visibility_scope` and folder/department ACLs beyond `school|staff|class|division|student|guardian|private` to support **`admissions_office` (`StaffTypeA`), `hr_confidential` (`StaffTypeB`), `accounts_finance` (`StaffTypeC`), `operations_compliance` (`StaffTypeD`), and `exam_confidential`**:
     - **Front-Desk / Registrar (`StaffTypeA`):** Manages student admission dossiers, missing-document follow-ups, Bonafide/TC issuance, and Inward/Outward dispatch — **cannot** view HR salary/disciplinary files, vendor invoices, or sealed exam papers.
     - **HR & Establishment (`StaffTypeB`):** Manages teaching & non-teaching personnel files (degrees, POCSO/police verification, contracts, leave medical certificates, driver licenses) — hidden from general staff/teachers.
     - **Accounts & Procurement (`StaffTypeC`):** Manages fee concession/scholarship/RTE proofs, bank UTR/cheque slips, payroll runs, and **Vendor Invoices / Purchase Orders / Petty Cash Vouchers** linked to `cash_flow` for CA & Trustee audit.
     - **Estate, Transport & Operations (`StaffTypeD`):** Manages bus fleet RC/Insurance/Fitness/PUC, Fire & Building Safety NOCs, Board Affiliation orders, and vendor AMC contracts.
     - **Principal / School Admin / Trustee (Read-Audit):** Full oversight with every sensitive view/download logged immutably in `dms_audit_logs`.
4. **Required-Document Checklists, Verification Queue & Original-Document Custody Log (`dms_requirements` + `dms_physical_custody`):**
   - Adds `dms_requirements` (`requirement_id`, `school_id`, `target_role` `student|guardian|teacher|staff|candidate|vendor|school_bus`, `school_class_id` nullable, `department_scope`, `title`, `category`, `is_mandatory`, `requires_expiry`, `requires_physical_original`).
   - Extends `dms_documents` with `requirement_id`, `owner_entity_type`, `owner_entity_id`, `verification_status` (`not_required|pending_review|verified|rejected`), `verified_by_prime_id`, `verified_at`, `rejection_reason`, and `expires_at`.
   - **Back-Office Batch Verification & Missing-Doc Follow-Up:** Registrar and HR clerks get a dedicated **"Pending Verification & Missing Dossiers Queue"** with side-by-side preview, 1-click `Verify` / `Reject with note`, and 1-click missing-document reminder notice to parents/staff.
   - **Physical Original Custody Register (`dms_physical_custody`):** Tracks physical originals held by the school office (e.g., original Transfer Certificate or Migration Certificate submitted at admission): `received_by_prime_id`, `received_at`, `vault_rack_code`, `returned_to_name`, `returned_at`, preventing lost-original disputes.
5. **Statutory Inward / Outward Dispatch Register (`dms_dispatch_register` — School Office "Dak" Book):**
   - Digital replacement for the physical school office Inward/Outward register: assigns sequential immutable serial numbers (e.g., `AYA/2026-27/IN/0104`, `AYA/2026-27/OUT/0089`), sender/recipient, Education Dept / Board / Government circular category, linked DMS scan, assigned action owner (`Staff`/`Principal`), and due date.
6. **1-Click Official School Certificate, Letter & Voucher Generator (`POST /api/v1/dms/generate`):**
   - Generates serialized, QR-verifiable PDF/DOCX school records (`phpoffice/phpword ^1.3` + PDF) on school letterhead (tracking Original vs `DUPLICATE COPY` re-issuance count for TCs!) and auto-files them into the target entity's DMS vault & Outward Register:
     - **Admissions / Registrar:** Bonafide Certificate, Character Certificate, Transfer / Leaving Certificate (TC), Admission Confirmation Letter
     - **Accounts Office:** Serialized Fee Receipt, Annual Tuition Tax (80C) Certificate, No-Dues Clearance Certificate, Cashflow Payment Voucher
     - **HR Office:** Staff Offer / Appointment Letter, Confirmation Letter, Experience / Relieving Letter, Salary Slip
     - **Academic / Exam Cell:** Official Report Card, Hall Ticket / Admit Card, Question & Solution Papers
7. **Compliance & Expiry Radar (`GET /api/v1/dms/expiring`):**
   - Tracks `expires_at` + `reminder_days_before` across back-office compliance records (**School Bus Fitness, Insurance, Permit, PUC & Driver Heavy-License Expiry**, **Fire Safety NOC**, **Building Stability & Water Safety Certificates**, **Board Affiliation Renewal**, **Staff Probation/Contracts & Background Checks**, **Vendor AMCs**, and **Student Medical Action Plans**), surfacing 30/14/7-day alerts to `StaffTypeB/C/D`, `SchoolAdmin`, and `Principal`.
8. **Reusable Contextual `<EntityDocumentVault />` Embedded Across Academic & Back-Office Modules:**
   - Single drop-in Flutter M3 component (`EntityDocumentVault`) embedded directly inside **Student Profiles, Teaching & Non-Teaching Staff Profiles, `CashFlow` Expense & Vendor Entries (Invoice/Voucher attachments), `SchoolBus` & Driver Profiles, Leave & HR Requests (Medical/Supporting proofs), Admissions Enquiries, Candidate Job Applications (Resumes), Assignments, Exam Answer Grading, Fee Receipts/Concessions, and School/Club/Event Galleries**.
