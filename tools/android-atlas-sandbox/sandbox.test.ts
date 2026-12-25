import { afterAll, beforeAll, describe, expect, test } from "bun:test";
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import path from "node:path";
import { deflateSync, inflateSync } from "node:zlib";
import {
  type CatalogField,
  type ContractCatalog,
  generateSyntheticPng,
} from "./fixtures/sunrise-school";
import { inspectPng, inspectUix } from "./qa-check";
import { createSandboxHandler } from "./server";

const SANDBOX_DIR = import.meta.dir;
const CATALOG_PATH = path.join(SANDBOX_DIR, "contract-catalog.json");
const UI_INVENTORY_PATH = path.join(SANDBOX_DIR, "ui-inventory.json");
const FIXTURE_PATH = path.join(SANDBOX_DIR, "fixtures/sunrise-school.ts");

interface UiInventory {
  stats: {
    totalActivities: number;
    manifestDeclaredActivities: number;
    totalFragments: number;
    totalCreateEditViewFiles: number;
    totalViewPagerAdapters: number;
  };
  activities: Array<{ simpleName: string; fqcn: string; isCreateEditView: boolean }>;
  fragments: Array<{ simpleName: string; fqcn: string }>;
  createEditViewFiles: string[];
  viewPagerAdapters: Array<{ simpleName: string; fqcn: string }>;
}

const catalog = JSON.parse(readFileSync(CATALOG_PATH, "utf8")) as ContractCatalog;
const uiInventory = JSON.parse(readFileSync(UI_INVENTORY_PATH, "utf8")) as UiInventory;
const usedRoutes = catalog.routes.filter((r) => r.usedInApp);

function collectModelFields(
  modelName: string,
  visited = new Set<string>()
): CatalogField[] {
  const model = catalog.models[modelName];
  if (!model || visited.has(modelName)) return [];
  visited.add(modelName);
  const parentFields = model.superClass
    ? collectModelFields(model.superClass, visited)
    : [];
  return [...parentFields, ...model.fields];
}

function assertMatchesModelTree(
  payload: unknown,
  modelName: string,
  context: string,
  depth = 0,
  seen = new Set<string>()
): void {
  if (depth > 5 || seen.has(modelName)) return;
  const fields = collectModelFields(modelName);
  if (fields.length === 0) return;

  expect(payload, `${context} (${modelName}) should be an object`).toBeTypeOf("object");
  expect(payload, `${context} (${modelName}) should not be null`).not.toBeNull();
  const record = payload as Record<string, unknown>;
  const nextSeen = new Set(seen);
  nextSeen.add(modelName);

  for (const field of fields) {
    const key = field.serializedName || field.javaName;
    expect(
      Object.prototype.hasOwnProperty.call(record, key),
      `${context} (${modelName}) missing @SerializedName key "${key}" (java: ${field.javaName})`
    ).toBe(true);

    const val = record[key];
    if (field.isList) {
      expect(
        Array.isArray(val),
        `${context} (${modelName}).${key} should be a non-empty array`
      ).toBe(true);
      const arr = val as unknown[];
      expect(
        arr.length,
        `${context} (${modelName}).${key} array should be non-empty`
      ).toBeGreaterThan(0);

      if (field.elementType && catalog.models[field.elementType]) {
        assertMatchesModelTree(arr[0], field.elementType, `${context}.${key}[0]`, depth + 1, nextSeen);
      }
    } else if (catalog.models[field.javaType]) {
      assertMatchesModelTree(val, field.javaType, `${context}.${key}`, depth + 1, nextSeen);
    }
  }
}

function crc32(buf: Uint8Array): number {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c ^= buf[i];
    for (let k = 0; k < 8; k++) {
      c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    }
  }
  return (c ^ 0xffffffff) >>> 0;
}

function buildSolidColorPng(width: number, height: number, r = 255, g = 255, b = 255): Uint8Array {
  const stride = 1 + width * 3;
  const raw = new Uint8Array(height * stride);
  for (let y = 0; y < height; y++) {
    const rowOff = y * stride;
    raw[rowOff] = 0;
    for (let x = 0; x < width; x++) {
      const px = rowOff + 1 + x * 3;
      raw[px] = r;
      raw[px + 1] = g;
      raw[px + 2] = b;
    }
  }

  const chunk = (type: string, data: Uint8Array): Uint8Array => {
    const out = new Uint8Array(12 + data.length);
    const dv = new DataView(out.buffer);
    dv.setUint32(0, data.length);
    out[4] = type.charCodeAt(0);
    out[5] = type.charCodeAt(1);
    out[6] = type.charCodeAt(2);
    out[7] = type.charCodeAt(3);
    out.set(data, 8);
    dv.setUint32(8 + data.length, crc32(out.subarray(4, 8 + data.length)));
    return out;
  };

  const ihdr = new Uint8Array(13);
  const dv = new DataView(ihdr.buffer);
  dv.setUint32(0, width);
  dv.setUint32(4, height);
  ihdr[8] = 8;
  ihdr[9] = 2;

  const sig = new Uint8Array([137, 80, 78, 71, 13, 10, 26, 10]);
  const c1 = chunk("IHDR", ihdr);
  const c2 = chunk("IDAT", deflateSync(raw));
  const c3 = chunk("IEND", new Uint8Array(0));
  const out = new Uint8Array(sig.length + c1.length + c2.length + c3.length);
  let off = 0;
  for (const part of [sig, c1, c2, c3]) {
    out.set(part, off);
    off += part.length;
  }
  return out;
}

describe("Android Atlas Sandbox", () => {
  let tempDir = "";
  let server: ReturnType<typeof Bun.serve>;
  let baseUrl = "";

  beforeAll(() => {
    tempDir = mkdtempSync(path.join(tmpdir(), "atlas-sandbox-test-"));
    const handler = createSandboxHandler({
      catalogPath: CATALOG_PATH,
      logDir: path.join(tempDir, "logs"),
    });
    server = Bun.serve({
      hostname: "127.0.0.1",
      port: 0,
      fetch: handler,
    });
    baseUrl = `http://127.0.0.1:${server.port}`;
  });

  afterAll(() => {
    server?.stop(true);
    if (tempDir) {
      rmSync(tempDir, { recursive: true, force: true });
    }
  });

  describe("1. Contract Catalog & UI Inventory Integrity", () => {
    test("covers exact reconciled AppConstants routes, models, Activities, Fragments, forms, and ViewPagers", () => {
      expect(catalog.routes.length).toBe(762);
      expect(catalog.stats.totalAppConstantsRoutes).toBe(762);
      expect(usedRoutes.length).toBe(601);
      expect(catalog.stats.usedAppConstantsRoutes).toBe(601);
      expect(Object.keys(catalog.models).length).toBe(721);
      expect(catalog.stats.totalModelClasses).toBe(721);

      expect(uiInventory.activities.length).toBe(276);
      expect(uiInventory.stats.totalActivities).toBe(276);
      expect(uiInventory.fragments.length).toBe(206);
      expect(uiInventory.stats.totalFragments).toBe(206);
      expect(uiInventory.createEditViewFiles.length).toBe(108);
      expect(uiInventory.stats.totalCreateEditViewFiles).toBe(108);
      expect(uiInventory.viewPagerAdapters.length).toBe(41);
      expect(uiInventory.stats.totalViewPagerAdapters).toBe(41);
    });

    test("contains zero raw PII domains (@gmail.com, @aayaa.in) in fixtures and contract catalog", () => {
      const fixtureText = readFileSync(FIXTURE_PATH, "utf8");
      const catalogText = readFileSync(CATALOG_PATH, "utf8");
      const piiPattern = /@(?:gmail\.com|aayaa\.in)\b/i;

      expect(piiPattern.test(fixtureText)).toBe(false);
      expect(piiPattern.test(catalogText)).toBe(false);
    });
  });

  describe("2. Synthetic API Server HTTP/1.1 Contract & SLA", () => {
    test("GET /__atlas/health returns 200 in <50 ms with catalog counts", async () => {
      const t0 = performance.now();
      const res = await fetch(`${baseUrl}/__atlas/health`);
      const elapsed = performance.now() - t0;

      expect(res.status).toBe(200);
      expect(elapsed).toBeLessThan(50);
      const body = (await res.json()) as Record<string, unknown>;
      expect(body.ok).toBe(true);
      expect(body.routesLoaded).toBe(762);
      expect(body.modelsLoaded).toBe(721);
    });

    test("all 601 usedAppConstantsRoutes respond 200 in <50 ms with valid contract payloads", async () => {
      const baseForm = new URLSearchParams({
        user_id: "101",
        user_prime_id: "101",
        user_account_id: "101",
        user_sub_account_type: "Principal",
        public_api_token: "atlas-test-token",
        is_prime: "1",
        is_compressed: "0",
        school_id: "1",
        school_class_id: "10",
        school_div_id: "1",
      }).toString();

      for (const entry of usedRoutes) {
        const t0 = performance.now();
        const res = await fetch(`${baseUrl}/api/${entry.route}`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
          body: baseForm,
        });
        const elapsed = performance.now() - t0;

        expect(res.status, `route ${entry.route} status`).toBe(200);
        expect(elapsed, `route ${entry.route} latency ${elapsed.toFixed(2)}ms`).toBeLessThan(50);

        if (entry.route === "attendance/downloadDefaulterStudentsList") {
          expect(res.headers.get("content-type") ?? "").toContain("text/csv");
          const csv = await res.text();
          expect(csv).toContain("student_id");
          continue;
        }

        if (entry.route === "vacancy/getIndividualGuestTeacherSubject") {
          const rawBytes = Buffer.from(await res.arrayBuffer());
          const inflated = inflateSync(rawBytes).toString("utf8");
          const parsed = JSON.parse(inflated) as Record<string, unknown>;
          expect(parsed.error).toBe(false);
          continue;
        }

        const parsed = (await res.json()) as Record<string, unknown>;
        expect(parsed.error, `route ${entry.route} error field`).toBe(false);
      }
    });

    test("vacancy/getIndividualGuestTeacherSubject inverts compression on is_compressed=0 vs is_compressed=1", async () => {
      const resDeflated = await fetch(`${baseUrl}/api/vacancy/getIndividualGuestTeacherSubject`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
        body: "user_id=101&school_id=1&is_compressed=0",
      });
      expect(resDeflated.status).toBe(200);
      expect(resDeflated.headers.get("x-atlas-compressed")).toBe("zlib-deflate");
      const inflatedJson = JSON.parse(
        inflateSync(Buffer.from(await resDeflated.arrayBuffer())).toString("utf8")
      ) as Record<string, unknown>;
      expect(inflatedJson.error).toBe(false);
      assertMatchesModelTree(inflatedJson, "IndividualGuestTeacherSubjectObjectModel", "vacancy/compressed=0");

      const resPlain = await fetch(`${baseUrl}/api/vacancy/getIndividualGuestTeacherSubject`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
        body: "user_id=101&school_id=1&is_compressed=1",
      });
      expect(resPlain.status).toBe(200);
      expect(resPlain.headers.get("content-type") ?? "").toContain("application/json");
      const plainJson = (await resPlain.json()) as Record<string, unknown>;
      expect(plainJson.error).toBe(false);
      assertMatchesModelTree(plainJson, "IndividualGuestTeacherSubjectObjectModel", "vacancy/compressed=1");
    });

    test("curated domain payloads match root @SerializedName trees with non-empty arrays", async () => {
      const domainCases: Array<{
        label: string;
        route: string;
        params?: Record<string, string>;
        expectedModel: string;
        extraAssert?: (json: Record<string, unknown>) => void;
      }> = [
        {
          label: "holidays (keys 1..f)",
          route: "holiday/listOfHolidays",
          expectedModel: "HolidaysObjectModel",
          extraAssert: (json) => {
            const items = json.holidays as Array<Record<string, unknown>>;
            for (const key of ["1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"]) {
              expect(Object.prototype.hasOwnProperty.call(items[0], key)).toBe(true);
            }
          },
        },
        {
          label: "attendance (student daily)",
          route: "attendance/listOfDailyAttendance",
          params: { type: "student" },
          expectedModel: "AttendanceStudentDailyMainObjectModel",
        },
        {
          label: "attendance (employee hourly)",
          route: "attendance/listOfPeriodHourlyAttendance",
          params: { type: "employee" },
          expectedModel: "AttendanceEmployeeHourlyMainObjectModel",
        },
        {
          label: "timetable (school upcoming)",
          route: "timetable/listOfUpcomingTimetable",
          params: { type: "school" },
          expectedModel: "TimetableSchoolUpcomingMainObjectModel",
        },
        {
          label: "notices (sent)",
          route: "notify/listOfNotices",
          expectedModel: "NoticeSentObjectModel",
        },
        {
          label: "notifications hub",
          route: "notification/listOfNotifications",
          expectedModel: "NotificationsObjectModel",
        },
        {
          label: "school admin overview",
          route: "subscription/overview",
          expectedModel: "SchoolAdminOverviewObjectModel",
        },
        {
          label: "school admin dashboard",
          route: "subscription/dashboard",
          expectedModel: "DashboardObjectModel",
        },
        {
          label: "student timetable & attendance",
          route: "student/timetableAndAttendanceStudent",
          expectedModel: "TandAObjectModel",
        },
        {
          label: "desk / sessions (lectures)",
          route: "session/listOfSessions",
          expectedModel: "LecturesMyMainObjectModel",
        },
        {
          label: "desk / previous sessions",
          route: "session/listOfPreviousSessions",
          expectedModel: "SessionsMyObjectModel",
        },
        {
          label: "quizzes (categories & leaderboard)",
          route: "quiz/listOfQuizCategory",
          expectedModel: "QuizMainObjectModel",
        },
        {
          label: "flashcards (review subjects)",
          route: "review/listOfReviewSubjects",
          expectedModel: "ReviewMainObjectModel",
        },
        {
          label: "conversation games",
          route: "conversations/listOfMyGames",
          expectedModel: "ConversationMyGamesObjectModel",
        },
        {
          label: "question bank",
          route: "exams/listOfQuestionBanks",
          expectedModel: "QuestionBankQuestionsObjectModel",
        },
        {
          label: "question paper sections",
          route: "exams/listOfQuestionPaperSections",
          expectedModel: "QuestionPaperSectionsObjectModel",
        },
        {
          label: "fees + Direct UPI sunrise.fees@okicici",
          route: "fees/listOfMyPendingFees",
          params: { user_sub_account_type: "GuardianTypeA" },
          expectedModel: "FeesPendingObjectModel",
          extraAssert: (json) => {
            const list = json.pending_fees as Array<Record<string, unknown>>;
            expect(list[0].s).toBe("sunrise.fees@okicici");
          },
        },
        {
          label: "salaries",
          route: "salary/listOfSalaries",
          expectedModel: "SalaryObjectModel",
        },
        {
          label: "cashflow (monthly entries)",
          route: "cashFlow/listOfCashFlow",
          params: { cash_flow_month: "December 2026" },
          expectedModel: "CashFlowObjectModel",
        },
        {
          label: "documents",
          route: "document/listOfDocuments",
          expectedModel: "DocumentsObjectModel",
        },
        {
          label: "clubs",
          route: "club/listOfClubs",
          expectedModel: "ClubMainObjectModel",
        },
        {
          label: "events",
          route: "events/listOfEvents",
          expectedModel: "EventUserObjectModel",
        },
        {
          label: "news",
          route: "news/listOfNewsArticles",
          expectedModel: "NewsViewObjectModel",
        },
        {
          label: "discuss polls",
          route: "discuss/listOfDiscuss",
          expectedModel: "DiscussObjectModel",
        },
        {
          label: "staff assign",
          route: "assign/listOfAssign",
          expectedModel: "WorkflowAssignObjectModel",
        },
        {
          label: "staff plan",
          route: "plan/listOfPlans",
          expectedModel: "WorkflowPlansObjectModel",
        },
        {
          label: "vacancies (near me)",
          route: "vacancy/listOfVacancies",
          params: { type: "near", user_sub_account_type: "Guest" },
          expectedModel: "VacanciesNearMeObjectModel",
        },
        {
          label: "alumni",
          route: "exStudent/listOfExStudents",
          params: { user_sub_account_type: "Principal" },
          expectedModel: "ManageUsersPrimeExStudentsObjectModel",
        },
        {
          label: "school buses",
          route: "schoolBus/listOfSchoolBuses",
          expectedModel: "SchoolStructureSchoolBusesObjectModel",
        },
        // 17-tab Guest School Microsite coverage (13 guestSchool tabs + 4 shared tabs)
        { label: "guest microsite list", route: "school/listOfSchools", expectedModel: "GuestListOfSchoolsObjectModel" },
        { label: "guest microsite tab 1: home", route: "school/homeOfSchool", expectedModel: "GuestSchoolHomeObjectModel" },
        { label: "guest microsite tab 2: founders", route: "school/foundersOfSchool", expectedModel: "GuestSchoolFoundersObjectModel" },
        { label: "guest microsite tab 3: principals", route: "school/principalsOfSchool", expectedModel: "GuestSchoolPrincipalObjectModel" },
        { label: "guest microsite tab 4: teachers", route: "school/teachersOfSchool", expectedModel: "GuestSchoolTeacherObjectModel" },
        { label: "guest microsite tab 5: staff", route: "school/staffOfSchool", expectedModel: "GuestSchoolStaffObjectModel" },
        { label: "guest microsite tab 6: alumni", route: "school/alumniOfSchool", expectedModel: "GuestSchoolAlumniObjectModel" },
        { label: "guest microsite tab 7: courses", route: "school/courseAndFeesOfSchool", expectedModel: "GuestSchoolCoursesAndFeesMainObjectModel" },
        { label: "guest microsite tab 8: results", route: "result/listOfGuestSchoolResults", expectedModel: "GuestSchoolResultsMainObjectModel" },
        { label: "guest microsite tab 9: gallery", route: "school/galleryOfSchool", expectedModel: "GuestSchoolGalleryObjectModel" },
        { label: "guest microsite tab 10: reviews", route: "school/reviewsOfSchool", expectedModel: "GuestSchoolReviewsObjectModel" },
        { label: "guest microsite tab 11: location", route: "school/locationOfSchool", expectedModel: "GuestSchoolLocationObjectModel" },
        { label: "guest microsite tab 12: contact", route: "school/contactsOfSchool", expectedModel: "GuestSchoolContactObjectModel" },
        { label: "guest microsite shared tab: notices", route: "notify/listOfMyNotices", expectedModel: "NoticeMyObjectModel" },
        { label: "guest microsite shared tab: enquiries", route: "enquiries/listOfEnquiries", expectedModel: "EnquiriesObjectModel" },
      ];

      for (const tc of domainCases) {
        const body = new URLSearchParams({
          user_id: "101",
          school_id: "1",
          is_compressed: "0",
          ...(tc.params ?? {}),
        }).toString();

        const res = await fetch(`${baseUrl}/api/${tc.route}`, {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
          body,
        });
        expect(res.status, tc.label).toBe(200);
        const json = (await res.json()) as Record<string, unknown>;
        expect(json.error, tc.label).toBe(false);
        assertMatchesModelTree(json, tc.expectedModel, tc.label);
        tc.extraAssert?.(json);
      }
    });

    test("serves valid PNG at /files/avatar-1.png and 200 CSV/PDF downloads", async () => {
      const pngRes = await fetch(`${baseUrl}/files/avatar-1.png`);
      expect(pngRes.status).toBe(200);
      expect(pngRes.headers.get("content-type")).toBe("image/png");
      const pngBytes = new Uint8Array(await pngRes.arrayBuffer());
      expect(Array.from(pngBytes.slice(0, 4))).toEqual([0x89, 0x50, 0x4e, 0x47]);

      const pdfRes = await fetch(`${baseUrl}/files/sample-document.pdf`);
      expect(pdfRes.status).toBe(200);
      expect(pdfRes.headers.get("content-type")).toBe("application/pdf");
      expect((await pdfRes.text()).startsWith("%PDF-")).toBe(true);

      const studentsCsvRes = await fetch(`${baseUrl}/api/student/downloadListOfStudents`);
      expect(studentsCsvRes.status).toBe(200);
      expect(studentsCsvRes.headers.get("content-type") ?? "").toContain("text/csv");
      expect(await studentsCsvRes.text()).toContain("student_id,reg_id");

      const defaultersCsvRes = await fetch(`${baseUrl}/api/attendance/downloadDefaulterStudentsList`);
      expect(defaultersCsvRes.status).toBe(200);
      expect(defaultersCsvRes.headers.get("content-type") ?? "").toContain("text/csv");
      expect(await defaultersCsvRes.text()).toContain("attendance_pct");
    });

    test("GET /__atlas/unhandled reports 0 unhandled hits after known routes", async () => {
      const res = await fetch(`${baseUrl}/__atlas/unhandled`);
      expect(res.status).toBe(200);
      const data = (await res.json()) as { count: number; routes: string[] };
      expect(data.count).toBe(0);
      expect(data.routes).toEqual([]);
    });
  });

  describe("3. QA Check Unit Verification (PNG & UIX)", () => {
    test("rejects flat single-color blank PNG and accepts non-blank 720x1280 PNG", () => {
      const blankPath = path.join(tempDir, "blank.png");
      writeFileSync(blankPath, buildSolidColorPng(720, 1280, 255, 255, 255));
      const blankRes = inspectPng(blankPath, true);
      expect(blankRes.ok).toBe(false);
      expect(blankRes.reason).toContain("blank_or_flat_frame_colors");

      const validPath = path.join(tempDir, "valid.png");
      writeFileSync(validPath, generateSyntheticPng("sunrise-screen", 720, 1280));
      const validRes = inspectPng(validPath, true);
      expect(validRes.ok).toBe(true);
      expect(validRes.width).toBe(720);
      expect(validRes.height).toBe(1280);
      expect(validRes.uniqueSampleColors).toBeGreaterThanOrEqual(4);
    });

    test("rejects .uix with server communication error or com.android.systemui overlay, accepts clean .uix", () => {
      const errUixPath = path.join(tempDir, "server-error.uix");
      writeFileSync(
        errUixPath,
        `<?xml version="1.0" encoding="UTF-8"?>
        <hierarchy rotation="0">
          <node index="0" text="There was a problem communicating with Aya's server" package="in.thinktek.aayaa" />
        </hierarchy>`
      );
      const errRes = inspectUix(errUixPath);
      expect(errRes.ok).toBe(false);
      expect(errRes.matchedErrors).toContain("There was a problem communicating");

      const sysUiPath = path.join(tempDir, "systemui-overlay.uix");
      writeFileSync(
        sysUiPath,
        `<?xml version="1.0" encoding="UTF-8"?>
        <hierarchy rotation="0">
          <node index="0" package="com.android.systemui" text="Viewing full screen" />
          <node index="1" package="com.android.systemui" text="Got it" />
        </hierarchy>`
      );
      const sysUiRes = inspectUix(sysUiPath);
      expect(sysUiRes.ok).toBe(false);
      expect(sysUiRes.hasSystemUiOverlay).toBe(true);

      const cleanUixPath = path.join(tempDir, "clean.uix");
      writeFileSync(
        cleanUixPath,
        `<?xml version="1.0" encoding="UTF-8"?>
        <hierarchy rotation="0">
          <node index="0" package="com.android.systemui" text="12:30" />
          <node index="1" package="in.thinktek.aayaa" text="Sunrise Public School" />
        </hierarchy>`
      );
      const cleanRes = inspectUix(cleanUixPath);
      expect(cleanRes.ok).toBe(true);
      expect(cleanRes.matchedErrors).toEqual([]);
      expect(cleanRes.hasSystemUiOverlay).toBe(false);
    });
  });
});
