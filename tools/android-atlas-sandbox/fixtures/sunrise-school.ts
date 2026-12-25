import { deflateSync } from "node:zlib";

export interface CatalogField {
  javaName: string;
  serializedName: string;
  javaType: string;
  isList: boolean;
  elementType: string | null;
}

export interface CatalogModel {
  className: string;
  fqcn: string;
  relativePath: string;
  superClass: string | null;
  implementsInterfaces: string[];
  fields: CatalogField[];
  hasSerializedAnnotations: boolean;
}

export interface CatalogRoute {
  constantName: string;
  route: string;
  module: string;
  action: string;
  line: number;
  usedInApp: boolean;
  callerFiles: string[];
  requestParams: string[];
  requestTypes: string[];
  responseRootModels: string[];
  phpImplemented: boolean;
  phpFiles: string[];
  candidateTables: string[];
}

export interface ContractCatalog {
  stats: Record<string, unknown>;
  routes: CatalogRoute[];
  models: Record<string, CatalogModel>;
}

export const SUNRISE_META = {
  schoolId: 1,
  schoolName: "Sunrise Public School",
  schoolAbb: "SPS",
  school2Id: 2,
  school2Name: "Riverbend Test School",
  school2Abb: "RTS",
  upiId: "sunrise.fees@okicici",
  gstin: "27AABCS1429B1Z5",
  emailDomain: "aya.example.test",
  phonePrefix: "+9100000000",
  baseFilesUrl: "http://10.0.2.2:8089/files",
  address: "100 Sunrise Campus Road, Academic Park, Pune 411001",
  website: "https://aya.example.test/sunrise",
  lat: "18.5204",
  lan: "73.8567",
};

const STUDENTS = [
  { id: 101, roll: "14", first: "Rohan", last: "Deshmukh", abb: "RD", cls: "Grade 10", div: "A", email: "student.rohan@aya.example.test", phone: "+910000000011", sex: "male", isJr: 0 },
  { id: 102, roll: "07", first: "Asha", last: "Patel", abb: "AP", cls: "Grade 10", div: "A", email: "student.asha@aya.example.test", phone: "+910000000012", sex: "female", isJr: 0 },
  { id: 103, roll: "03", first: "Aarav", last: "Verma", abb: "AV", cls: "KG-2", div: "A", email: "student.aarav@aya.example.test", phone: "+910000000013", sex: "male", isJr: 1 },
  { id: 104, roll: "21", first: "Diya", last: "Kulkarni", abb: "DK", cls: "Grade 10", div: "B", email: "student.diya@aya.example.test", phone: "+910000000014", sex: "female", isJr: 0 },
  { id: 105, roll: "19", first: "Kabir", last: "Joshi", abb: "KJ", cls: "Grade 9", div: "A", email: "student.kabir@aya.example.test", phone: "+910000000015", sex: "male", isJr: 0 },
];

const TEACHERS = [
  { id: 101, empId: 101, first: "Meera", last: "Kulkarni", abb: "MK", title: "Senior Mathematics Teacher", subject: "Mathematics", email: "teacher.meera@aya.example.test", phone: "+910000000021" },
  { id: 102, empId: 102, first: "Kabir", last: "Sharma", abb: "KS", title: "Physics & Lab Coordinator", subject: "Physics", email: "teacher.kabir@aya.example.test", phone: "+910000000022" },
  { id: 103, empId: 103, first: "Ananya", last: "Rao", abb: "AR", title: "English Literature Lead", subject: "English", email: "teacher.ananya@aya.example.test", phone: "+910000000023" },
  { id: 104, empId: 104, first: "Siddharth", last: "Iyer", abb: "SI", title: "Computer Science Educator", subject: "Computer Science", email: "teacher.siddharth@aya.example.test", phone: "+910000000024" },
];

const STAFF = [
  { id: 101, empId: 201, first: "Suresh", last: "Nair", abb: "SN", title: "HR & Operations Manager", subType: "StaffTypeD", email: "staff.suresh@aya.example.test", phone: "+910000000031" },
  { id: 102, empId: 202, first: "Kavita", last: "Desai", abb: "KD", title: "Front-Desk Registrar", subType: "StaffTypeA", email: "staff.kavita@aya.example.test", phone: "+910000000032" },
  { id: 103, empId: 203, first: "Manoj", last: "Bhatt", abb: "MB", title: "Accounts & Fee Officer", subType: "StaffTypeC", email: "staff.manoj@aya.example.test", phone: "+910000000033" },
  { id: 104, empId: 204, first: "Neha", last: "Gokhale", abb: "NG", title: "Transport & Estate Supervisor", subType: "StaffTypeB", email: "staff.neha@aya.example.test", phone: "+910000000034" },
];

const SUBJECTS = [
  { id: 1, title: "Mathematics", abb: "MTH", desc: "Algebra, Geometry & Trigonometry" },
  { id: 2, title: "Science", abb: "SCI", desc: "Physics, Chemistry & Biology Lab" },
  { id: 3, title: "English Literature", abb: "ENG", desc: "Grammar, Composition & Rhetoric" },
  { id: 4, title: "Social Studies", abb: "SST", desc: "History, Civics & Geography" },
  { id: 5, title: "Computer Science", abb: "CSC", desc: "Algorithms & Python Foundations" },
];

const HOLIDAYS = [
  { id: 1, title: "Winter Break", desc: "Annual winter vacation for Grades KG-1 to 12 at Sunrise Public School.", from: "2026-12-24", to: "2027-01-02", done: 0, days: "10", daysTo: "3", sentTo: "All School" },
  { id: 2, title: "Republic Day Celebration", desc: "Morning flag hoisting and cultural assembly at Main Ground.", from: "2027-01-26", to: "2027-01-26", done: 0, days: "1", daysTo: "36", sentTo: "All School" },
  { id: 3, title: "Science Exhibition Prep Day", desc: "Class 10-A project setup holiday.", from: "2027-02-10", to: "2027-02-10", done: 0, days: "1", daysTo: "51", sentTo: "Grade 10-A" },
  { id: 4, title: "Diwali Mid-Term Break", desc: "Completed autumn term festival holiday.", from: "2026-11-01", to: "2026-11-07", done: 1, days: "7", daysTo: "0", sentTo: "All School" },
  { id: 5, title: "Teachers Orientation Day", desc: "Completed faculty training recess.", from: "2026-09-05", to: "2026-09-05", done: 1, days: "1", daysTo: "0", sentTo: "All School" },
];

const NOTICES = [
  { id: 1, title: "Term 2 Examination Schedule Published", desc: "Unit & Term 2 exam timetable for Grade 10-A is now available in Exam Section.", type: "school", date: "2026-12-20 09:00:00", expiry: "2027-01-15 18:00:00" },
  { id: 2, title: "Annual Science & Robotics Fair 2027", desc: "Submit team abstracts to Meera Kulkarni by Friday 4:00 PM.", type: "class", date: "2026-12-19 10:30:00", expiry: "2027-01-10 18:00:00" },
  { id: 3, title: "Fee Term 3 UPI Payment Window Open", desc: "Pay tuition via Direct UPI (sunrise.fees@okicici) before Jan 5 to avoid late surcharge.", type: "school", date: "2026-12-18 08:15:00", expiry: "2027-01-05 23:59:00" },
  { id: 4, title: "School Bus Route B2 Winter Timing", desc: "Morning pickup shifted 10 minutes earlier starting Monday.", type: "division", date: "2026-12-17 15:00:00", expiry: "2027-01-20 18:00:00" },
];

function collectAllFields(modelName: string, catalog: ContractCatalog, visited = new Set<string>()): CatalogField[] {
  const model = catalog.models[modelName];
  if (!model || visited.has(modelName)) return [];
  visited.add(modelName);
  const parentFields = model.superClass ? collectAllFields(model.superClass, catalog, visited) : [];
  return [...parentFields, ...model.fields];
}

function defaultStringForField(javaName: string, serializedName: string, itemIdx: number, routeHint: string): string {
  const n = (javaName + " " + serializedName).toLowerCase();
  const s = STUDENTS[itemIdx % STUDENTS.length];
  const t = TEACHERS[itemIdx % TEACHERS.length];
  const sub = SUBJECTS[itemIdx % SUBJECTS.length];

  if (serializedName === "error_message" || n.includes("errormessage")) return "None";
  if (n.includes("abb") || n.includes("abbreviation")) {
    if (n.includes("school")) return SUNRISE_META.schoolAbb;
    if (n.includes("subject")) return sub.abb;
    if (n.includes("class")) return "G10";
    if (n.includes("div")) return "A";
    return s.abb;
  }
  if (n.includes("imagelink") || n.includes("image_link") || n.includes("accountpic") || n.includes("profilepic") || n.includes("avatar")) {
    return `${SUNRISE_META.baseFilesUrl}/avatar-${(itemIdx % 4) + 1}.png`;
  }
  if (n.includes("resumelink") || n.includes("pdflink") || n.includes("questionpaperlink") || n.includes("solutionpaperlink") || n.includes("documentlink") || n.includes("filelink") || n.includes("link")) {
    if (n.includes("video") || n.includes("youtube")) return "https://aya.example.test/videos/lesson-1";
    return `${SUNRISE_META.baseFilesUrl}/sample-document.pdf`;
  }
  if (n.includes("website")) return SUNRISE_META.website;
  if (n.includes("email")) return itemIdx % 2 === 0 ? s.email : t.email;
  if (n.includes("phone") || n.includes("mobile") || n.includes("contactnumber")) return `${SUNRISE_META.phonePrefix}${10 + (itemIdx % 80)}`;
  if (n.includes("upi")) return SUNRISE_META.upiId;
  if (n.includes("gstin")) return SUNRISE_META.gstin;
  if (n.includes("taxtitle")) return "GST 18%";
  if (n.includes("taxrate")) return "18";
  if (n.includes("taxamount")) return "2160.00";
  if (n.includes("totalpretax") || n.includes("baseamount")) return "12000.00";
  if (n.includes("totalposttax") || n.includes("totalamount")) return "14160.00";
  if (n.includes("latefee")) return "0.00";
  if (n.includes("address") || n.includes("location")) return SUNRISE_META.address;
  if (n.includes("latitude") || n === "lat" || n.endsWith("lat")) return (18.5204 + itemIdx * 0.005).toFixed(4);
  if (n.includes("longitude") || n === "lan" || n === "lon" || n.endsWith("lan")) return (73.8567 + itemIdx * 0.005).toFixed(4);
  if (n.includes("schoolname") || n.includes("schooltitle")) return itemIdx === 1 ? SUNRISE_META.school2Name : SUNRISE_META.schoolName;
  if (n.includes("classname")) return s.cls;
  if (n.includes("divname") || n.includes("divisionname")) return `Grade 10 - ${["A", "B", "C", "D"][itemIdx % 4]}`;
  if (n.includes("subjecttitle") || n.includes("subjectname")) return sub.title;
  if (n.includes("teachername") || n.includes("classteachername")) return `${t.first} ${t.last}`;
  if (n.includes("studentname")) return `${s.first} ${s.last}`;
  if (n.includes("firstname")) return itemIdx % 2 === 0 ? s.first : t.first;
  if (n.includes("middlename")) return "";
  if (n.includes("lastname")) return itemIdx % 2 === 0 ? s.last : t.last;
  if (n.includes("jobtitle")) return t.title;
  if (n.includes("rollnumber") || n.includes("roll_number")) return s.roll;
  if (n.includes("regid") || n.includes("reg_id")) return `SPS-2026-10${itemIdx + 1}`;
  if (n.includes("subaccounttype")) return "Student";
  if (n.includes("accounttype")) return "student";
  if (n.includes("moveto") || n.includes("move_to")) return "one";
  if (n.includes("status")) return itemIdx % 3 === 0 ? "Active" : itemIdx % 3 === 1 ? "Completed" : "Pending";
  if (n.includes("month")) return ["December 2026", "November 2026", "October 2026", "September 2026"][itemIdx % 4];
  if (n.includes("day") && !n.includes("today") && !n.includes("holiday") && !n.includes("days")) {
    return ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday"][itemIdx % 5];
  }
  if (n.includes("starttime") || n.includes("start_time")) return "2026-12-21 09:00:00";
  if (n.includes("endtime") || n.includes("end_time")) return "2026-12-21 09:45:00";
  if (n.includes("expiry")) return "2027-01-15 18:00:00";
  if (n.includes("date") || n.includes("timestamp") || n.includes("created") || n.includes("modified") || n.includes("time")) {
    if (n.includes("fromdate") || n.includes("todate") || n.includes("dob") || n.includes("birth")) {
      return `2026-12-${String(20 + itemIdx).padStart(2, "0")}`;
    }
    return `2026-12-${String(18 + (itemIdx % 10)).padStart(2, "0")} 09:${String(15 * (itemIdx % 4)).padStart(2, "0")}:00`;
  }
  if (n.includes("amount") || n.includes("fee") || n.includes("salary") || n.includes("price") || n.includes("cost") || n.includes("bill") || n.includes("balance") || n.includes("total") || n.includes("score") || n.includes("marks") || n.includes("percentage") || n.includes("count") || n.includes("numberof") || n.includes("votes") || n.includes("validyes") || n.includes("validno") || n.includes("unread") || n.includes("tax") || n.includes("passing") || n.includes("maximum") || n.includes("minimum") || n.includes("obtained") || n.includes("points") || n.includes("days") || n.includes("hours") || n.includes("minutes") || n.includes("duration") || n.includes("rating") || n.includes("rank") || n.includes("quantity")) {
    if (n.includes("percentage") || n.includes("passing")) return String(40 + itemIdx * 2);
    if (n.includes("maximum") || n.includes("maxvalid")) return "100";
    if (n.includes("validyes") || n.includes("obtained")) return String(82 + itemIdx * 3);
    if (n.includes("score") || n.includes("marks")) return String(84 + itemIdx * 3);
    if (n.includes("latefee") || n.includes("tax")) return "250";
    if (n.includes("amount") || n.includes("fee") || n.includes("salary") || n.includes("bill") || n.includes("totalposttax") || n.includes("price") || n.includes("cost")) return String(12500 + itemIdx * 1500);
    if (n.includes("unread") || n.includes("count") || n.includes("days") || n.includes("hours")) return String(2 + itemIdx);
    return String(12 + itemIdx * 3);
  }
  if (n.includes("correctoption") || n.includes("answer")) return "A";
  if (n.includes("optiona") || n.includes("option1")) return "Quadratic Formula & Discriminant";
  if (n.includes("optionb") || n.includes("option2")) return "Pythagorean Theorem";
  if (n.includes("optionc") || n.includes("option3")) return "Binomial Expansion";
  if (n.includes("optiond") || n.includes("option4")) return "Arithmetic Progression";
  if (n.includes("question")) return `Sample ${sub.title} Question #${itemIdx + 1}: Evaluate the expression for x = ${itemIdx + 2}?`;
  if (n.includes("description") || n.includes("message") || n.includes("comment") || n.includes("note") || n.includes("summary") || n.includes("bio") || n.includes("details")) {
    return `${sub.title} module activity #${itemIdx + 1} at ${SUNRISE_META.schoolName} (Term 2 synthetic record).`;
  }
  if (n.includes("title") || n.includes("name") || n.includes("heading") || n.includes("label")) {
    const cleanMod = routeHint.split("/")[0] || "Academic";
    return `${sub.title} ${cleanMod.charAt(0).toUpperCase() + cleanMod.slice(1)} #${itemIdx + 1}`;
  }
  if (n.includes("type")) return "school";
  if (n.includes("color")) return "#1565C0";
  if (n.includes("id")) return String(101 + itemIdx);
  return `${javaName || "item"}_${itemIdx + 1}`;
}

function defaultIntForField(javaName: string, serializedName: string, itemIdx: number): number {
  const n = (javaName + " " + serializedName).toLowerCase();
  if (n.includes("isdeleted") || n.includes("is_deleted")) return 0;
  if (n.includes("isexpired") || n.includes("is_expired")) return 0;
  if (n.includes("isblocked") || n.includes("is_blocked")) return 0;
  if (n.includes("isholiday") || n.includes("is_holiday") || n.includes("isaholiday")) return 0;
  if (n.includes("isbreak") || n.includes("is_break")) return 0;
  if (n.includes("hasimage") || n.includes("has_image") || n.includes("picset")) return 0;
  if (n.includes("schoolid") || n.includes("school_id") || n.includes("guestschoolid")) return 1;
  if (n.includes("schooldivid") || n.includes("school_div_id") || n.includes("classteacherid")) return 1;
  if (n.includes("schoolclassid") || n.includes("school_class_id")) return 10;
  if (n.includes("userprimeid") || n.includes("userid") || n.includes("useraccountid") || n.includes("studentid")) return 101 + itemIdx;
  if (n.includes("employeeid") || n.includes("teacherid") || n.includes("staffid")) return 101 + itemIdx;
  if (n.includes("subjectid")) return SUBJECTS[itemIdx % SUBJECTS.length].id;
  if (n.includes("ispresent") || n.includes("isactive") || n.includes("isvalid") || n.includes("isverified") || n.includes("ispending") || n.includes("ispaid")) return 1;
  if (n.includes("absent") || n.includes("overdue")) return itemIdx % 2;
  if (n.includes("numberofoptions")) return 4;
  if (n.includes("feestate")) return itemIdx % 2;
  if (n.includes("present") || n.includes("total") || n.includes("count") || n.includes("numberof")) return 28 + itemIdx;
  if (n.includes("marks") || n.includes("score") || n.includes("points")) return 85 + itemIdx * 3;
  if (n.includes("amount") || n.includes("fee") || n.includes("salary") || n.includes("price")) return 12500 + itemIdx * 1000;
  if (n.includes("done") || n.includes("completed")) return itemIdx >= 2 ? 1 : 0;
  if (n.includes("id")) return 101 + itemIdx;
  return itemIdx + 1;
}

export function synthesizeFromModel(
  modelName: string,
  catalog: ContractCatalog,
  itemIdx = 0,
  routeHint = "",
  depth = 0,
  seenStack = new Set<string>()
): Record<string, unknown> {
  if (depth > 5 || seenStack.has(modelName)) {
    return { error: false, error_message: "None", response: true };
  }
  const fields = collectAllFields(modelName, catalog);
  if (fields.length === 0) {
    return { error: false, error_message: "None", response: true };
  }

  const nextStack = new Set(seenStack);
  nextStack.add(modelName);
  const obj: Record<string, unknown> = {};

  for (const f of fields) {
    const key = f.serializedName || f.javaName;
    if (key === "error" || f.javaName === "error") {
      obj[key] = false;
      continue;
    }
    if (key === "error_message" || f.javaName === "errorMessage") {
      obj[key] = "None";
      continue;
    }
    if (key === "response" && (f.javaType === "boolean" || f.javaType === "Boolean")) {
      obj[key] = true;
      continue;
    }
    if (key === "limit_reached") {
      obj[key] = false;
      continue;
    }

    if (f.isList) {
      if (f.elementType && catalog.models[f.elementType]) {
        const count = depth === 0 ? 4 : 3;
        const arr: unknown[] = [];
        for (let i = 0; i < count; i++) {
          arr.push(synthesizeFromModel(f.elementType, catalog, i, routeHint, depth + 1, nextStack));
        }
        obj[key] = arr;
      } else {
        obj[key] = [
          defaultStringForField(f.javaName, key, 0, routeHint),
          defaultStringForField(f.javaName, key, 1, routeHint),
          defaultStringForField(f.javaName, key, 2, routeHint),
        ];
      }
      continue;
    }

    if (catalog.models[f.javaType]) {
      obj[key] = synthesizeFromModel(f.javaType, catalog, itemIdx, routeHint, depth + 1, nextStack);
      continue;
    }

    switch (f.javaType) {
      case "int":
      case "long":
      case "Integer":
      case "Long":
        obj[key] = defaultIntForField(f.javaName, key, itemIdx);
        break;
      case "double":
      case "float":
      case "Double":
      case "Float":
        if (key.toLowerCase().includes("lat")) obj[key] = 18.5204 + itemIdx * 0.004;
        else if (key.toLowerCase().includes("lan") || key.toLowerCase().includes("lon")) obj[key] = 73.8567 + itemIdx * 0.004;
        else obj[key] = 88.5 + itemIdx;
        break;
      case "boolean":
      case "Boolean":
        obj[key] = !key.toLowerCase().includes("delete") && !key.toLowerCase().includes("block") && !key.toLowerCase().includes("error");
        break;
      case "String":
      default:
        obj[key] = defaultStringForField(f.javaName, key, itemIdx, routeHint);
        break;
    }
  }

  return obj;
}

function chooseModelForRoute(
  routeEntry: CatalogRoute | undefined,
  params: Record<string, string>,
  catalog: ContractCatalog
): string {
  if (!routeEntry || routeEntry.responseRootModels.length === 0) {
    return "ResponseObjectModel";
  }

  const candidates = routeEntry.responseRootModels;
  if (candidates.length === 1) return candidates[0];

  const route = routeEntry.route;
  const typeParam = (params.type || params.notice_type || params.attendance_type || "").toLowerCase();
  const subType = (params.user_sub_account_type || "").toLowerCase();
  const actionLower = routeEntry.action.toLowerCase();

  // Mutation routes always prefer ResponseWithIdObjectModel / ResponseObjectModel when present
  const isMutation = /^(create|update|delete|close|complete|undo|approve|decline|reject|shortlist|interview|apply|cancel|mute|block|leave|award|assign|set|change|send|notify|submit|take|verify|collect|activate|deactivate|pull|add|remove|iamin|message|chat)/.test(actionLower);
  if (isMutation) {
    if (candidates.includes("ResponseWithIdObjectModel")) return "ResponseWithIdObjectModel";
    if (candidates.includes("ResponseObjectModel")) return "ResponseObjectModel";
  }

  // ManageUsers* vs SchoolUsers* polymorphic list routes
  if (route === "student/listOfPrimeStudents") {
    return typeParam && typeParam !== "all" ? "SchoolUsersStudentsMainObjectModel" : "ManageUsersPrimeStudentsObjectModel";
  }
  if (route === "teacher/listOfTeachers") {
    return typeParam && typeParam !== "all" ? "SchoolUsersTeachersObjectModel" : "ManageUsersPrimeTeachersObjectModel";
  }
  if (route === "staff/listOfStaff") {
    return typeParam && typeParam !== "all" ? "SchoolUsersStaffObjectModel" : "ManageUsersPrimeStaffObjectModel";
  }
  if (route === "guardian/listOfPrimeGuardians") {
    return typeParam && typeParam !== "all" ? "SchoolUsersGuardiansMainObjectModel" : "ManageUsersPrimeGuardiansObjectModel";
  }
  if (route === "principal/listOfPrincipals") {
    return typeParam && typeParam !== "all" ? "SchoolUsersPrincipalsObjectModel" : "ManageUsersPrimePrincipalsObjectModel";
  }
  if (route === "schoolAdmin/listOfSchoolAdmins") {
    return typeParam && typeParam !== "all" ? "SchoolUsersSchoolAdminsObjectModel" : "ManageUsersPrimeSchoolAdminsObjectModel";
  }
  if (route === "trustee/listOfTrustees") {
    return typeParam && typeParam !== "all" ? "SchoolUsersTrusteesObjectModel" : "ManageUsersPrimeTrusteesObjectModel";
  }
  if (route === "exStudent/listOfExStudents") {
    return typeParam && typeParam !== "all" ? "SchoolUsersExStudentsMainObjectModel" : "ManageUsersPrimeExStudentsObjectModel";
  }

  // Specific polymorphic dispatches
  if (route === "attendance/listOfDailyAttendance") {
    return typeParam.includes("employee") ? "AttendanceEmployeeDailyMainObjectModel" : "AttendanceStudentDailyMainObjectModel";
  }
  if (route === "attendance/listOfPeriodHourlyAttendance") {
    return typeParam.includes("employee") ? "AttendanceEmployeeHourlyMainObjectModel" : "AttendanceStudentLectureMainObjectModel";
  }
  if (route === "attendance/studentAttendance") {
    if (params.student_id) return "AttendanceMyStudentMainObjectModel";
    return params.employee_user_account_id ||
      params.employee_user_sub_account_type ||
      subType.includes("teacher") ||
      subType.includes("staff") ||
      typeParam.includes("employee")
      ? "AttendanceMyEmployeeMainObjectModel"
      : "AttendanceMyStudentMainObjectModel";
  }
  if (route === "assignment/listOfAssignments") {
    return subType.includes("student") || subType.includes("guardian") || typeParam === "student"
      ? "AssignmentReceiveObject"
      : "AssignmentGiveObjectModel";
  }
  if (route === "achievement/listOfAchievements") {
    return subType.includes("jr") ? "KidsAchievementsObjectModel" : "AchievementsMyMainObjectModel";
  }
  if (route === "cashFlow/listOfCashFlow") {
    return params.cash_flow_monthly_id || params.cash_flow_month || params.month || typeParam === "month"
      ? "CashFlowObjectModel"
      : "CashFlowMonthsObjectModel";
  }
  if (route === "timetable/listOfUpcomingTimetable" || route === "timetable/listOfTemplateTimetable") {
    if (typeParam === "school") return "TimetableSchoolUpcomingMainObjectModel";
    if (typeParam === "template") return "TimetableTemplateObjectModel";
    if (typeParam === "my" || subType.includes("teacher")) return "TimetableMyTimetableUpcomingObjectModel";
    return "TimetableUpcomingMainObjectModel";
  }
  if (route === "school/listOfSchools") {
    return typeParam.includes("map") ? "GuestMapOfSchoolsObjectModel" : "GuestListOfSchoolsObjectModel";
  }
  if (route === "vacancy/listOfVacancies") {
    return "user_lat" in params ||
      "user_long" in params ||
      "guest_school_id" in params ||
      typeParam.includes("near") ||
      subType === "guest"
      ? "VacanciesNearMeObjectModel"
      : "VacanciesManageObjectModel";
  }
  if (route === "feedback/listOfFeedback") {
    return subType.includes("teacher") || subType.includes("principal") ? "FeedbackResultsObjectModel" : "FeedbackGiveMainObjectModel";
  }
  if (route === "feedback/evaluateFeedback") {
    if (typeParam === "student") return "StudentFeedbackEvaluationMainObjectModel";
    if (["teacher", "class", "division", "subject"].includes(typeParam)) return "TeacherFeedbackEvaluationObjectModel";
    return subType.includes("student") || subType.includes("guardian")
      ? "StudentFeedbackEvaluationMainObjectModel"
      : "TeacherFeedbackEvaluationObjectModel";
  }
  if (route === "result/listOfResults") {
    return typeParam === "student" ||
      typeParam === "my" ||
      Boolean(params.select_id) ||
      subType.includes("student") ||
      subType.includes("guardian") ||
      subType.includes("exstudent")
      ? "ResultsStudentObjectModel"
      : "ExamSectionResultsObjectModel";
  }
  if (route === "result/listOfMainExamResults") {
    return typeParam === "student" ||
      typeParam === "my" ||
      Boolean(params.select_id) ||
      subType.includes("student") ||
      subType.includes("guardian")
      ? "ResultsStudentObjectModel"
      : "ExamSectionMainExamResultsObjectModel";
  }
  if (route === "result/listOfStudentsResults") {
    return typeParam.includes("main") || Boolean(params.exam_main_id)
      ? "ResultMainExamStudentsListMainObjectModel"
      : "ResultExamStudentsListMainObjectModel";
  }
  if (route === "fees/listOfMyPaidFees") {
    return subType.includes("student") ? "FeesPaidStudentObjectModel" : "FeesPaidObjectModel";
  }
  if (route === "fees/listOfMyPendingFees") {
    return subType.includes("student") ? "FeesPendingStudentObjectModel" : "FeesPendingObjectModel";
  }
  if (route === "medicalEmergency/detailsMedicalEmergency") {
    const emergencySub = (params.emergency_user_sub_account_type || "").toLowerCase();
    return emergencySub.includes("teacher") ||
      emergencySub.includes("staff") ||
      emergencySub.includes("principal") ||
      emergencySub.includes("employee") ||
      typeParam.includes("employee")
      ? "IndividualEmployeeMedicalEmergencyObjectModel"
      : "IndividualStudentMedicalEmergencyObjectModel";
  }

  // Fallback: pick candidate whose name best matches actionLower, preferring non-ResponseObjectModel for get/list
  const nonResponse = candidates.filter((m) => m !== "ResponseObjectModel" && m !== "ListOfGifsObjectModel");
  const pool = nonResponse.length > 0 ? nonResponse : candidates;
  const exact = pool.find((m) => m.toLowerCase().includes(actionLower.replace(/^get|^listof/, "")));
  return exact ?? pool[0];
}

export function resolveRoutePayload(
  route: string,
  params: Record<string, string>,
  catalog: ContractCatalog,
  routeMap: Map<string, CatalogRoute>
): unknown {
  // 1. Curated high-craft Sunrise Public School payloads for core hubs & tricky models
  switch (route) {
    case "holiday/listOfHolidays": {
      return {
        error: false,
        error_message: "None",
        holidays: HOLIDAYS.map((h) => ({
          "1": h.id,
          "2": h.title,
          "3": h.desc,
          "4": 0,
          "5": "",
          "6": h.from,
          "7": h.to,
          "8": h.sentTo,
          "9": "Principal",
          "a": 0,
          "b": "",
          "c": "AR",
          "d": h.done,
          "e": h.days,
          "f": h.daysTo,
        })),
      };
    }

    case "notify/listOfNotices": {
      return {
        error: false,
        error_message: "None",
        notice: NOTICES.map((n, i) => ({
          "1": n.id,
          "2": n.title,
          "3": n.desc,
          "4": 0,
          "5": "",
          "6": n.date,
          "7": "Grade 10-A & Staff",
          "8": "Principal",
          "9": "AR",
          "a": 0,
          "b": "",
          "c": 1,
          "d": 1,
          "e": i % 2 === 0 ? 1 : 0,
          "f": 0,
          "g": n.date,
        })),
      };
    }

    case "notify/listOfMyNotices": {
      const base = synthesizeFromModel("NoticeMyObjectModel", catalog, 0, route) as Record<string, unknown>;
      const items = (base.notice as Array<Record<string, unknown>>) || [];
      items.forEach((item, idx) => {
        const n = NOTICES[idx % NOTICES.length];
        item["1"] = n.id;
        item["2"] = n.title;
        item["3"] = n.desc;
        item["4"] = 0;
        item["5"] = "";
        item["6"] = n.date;
        item["7"] = "Dr. Ananya Rao";
        item["8"] = "Principal";
        item["9"] = "AR";
        item["a"] = 0;
        item["b"] = "";
        item["c"] = n.type;
      });
      return { error: false, error_message: "None", notice: items };
    }

    case "notification/listOfNotifications": {
      return {
        error: false,
        error_message: "None",
        list_of_notifications: {
          headers: [{ "1": "Today at Sunrise Public School" }, { "1": "Earlier This Week" }],
          notifications: [
            { "1": 1, "2": "assignment", "3": "Term 2 Math Assignment Graded", "4": "Meera Kulkarni posted remarks for Trigonometry Sheet #4.", "5": "101", "6": "1", "7": "Grade 10-A", "8": "school", "9": 1, "10": 0, "11": "", "12": "MK", "13": "2026-12-20 09:30:00" },
            { "1": 2, "2": "attendance", "3": "Morning Attendance Marked Present", "4": "Grade 10-A daily roll completed at 08:35 AM.", "5": "1", "6": "1", "7": "Grade 10-A", "8": "school", "9": 1, "10": 0, "11": "", "12": "SPS", "13": "2026-12-20 08:35:00" },
            { "1": 3, "2": "result", "3": "Unit Test 2 Results Published", "4": "Mathematics: 94/100, Science: 91/100.", "5": "1", "6": "1", "7": "Exam Cell", "8": "school", "9": 0, "10": 0, "11": "", "12": "EC", "13": "2026-12-19 16:00:00" },
            { "1": 4, "2": "fees", "3": "Fee Term 3 Invoice Ready", "4": "Pay Rs. 14,500 via Direct UPI (sunrise.fees@okicici).", "5": "1", "6": "1", "7": "Accounts Office", "8": "school", "9": 0, "10": 0, "11": "", "12": "AO", "13": "2026-12-18 11:00:00" },
          ],
        },
      };
    }

    case "subscription/overview": {
      const base = synthesizeFromModel("SchoolAdminOverviewObjectModel", catalog, 0, route) as {
        overview: Record<string, unknown>;
      };
      const ov = base.overview || {};
      const overrides: Record<string, unknown> = {
        "1": "2",
        "2": "1",
        "3": "0",
        "4": "1",
        "5": "0",
        "6": "0",
        "7": "3",
        "8": "4",
        "9": "6",
        "a": "1",
        "b": "5",
        "c": "18",
        "d": "2",
        "e": "47",
        "f": "9",
        "d7": "Activated Jan 2026",
        "d8": "Sunrise Public School",
      };
      for (const [k, v] of Object.entries(overrides)) {
        if (k in ov) ov[k] = v;
      }
      return { error: false, error_message: "None", overview: ov };
    }

    case "subscription/dashboard": {
      return {
        error: false,
        error_message: "None",
        dashboard: {
          "0": 420, "1": 890, "2": 65, "3": 38, "4": 18, "5": 1, "6": 4, "7": 2, "8": 342,
          "9": 430, "a": 72, "b": 40, "c": 20, "d": 1, "e": 4, "f": 2, "g": 350,
          "h": 412, "i": 18, "j": 37, "k": 17, "l": 14, "m": 10, "n": 4, "o": 2, "p": 3,
          "q": 12, "r": 24, "s": 6, "t": 18, "u": 45, "v": 15, "w": 8, "x": 11, "y": 5, "z": 3,
        },
      };
    }

    case "student/timetableAndAttendanceStudent":
    case "teacher/timetableAndAttendanceTeacher": {
      const base = synthesizeFromModel("TandAObjectModel", catalog, 0, route) as { t_and_a: Record<string, unknown> };
      const ta = base.t_and_a || {};
      const tt = (ta["1"] as Record<string, unknown>) || {};
      tt["1"] = 4;
      tt["2"] = 0; // NOT a holiday!
      tt["3"] = "";
      tt["7"] = 0;
      tt["8"] = "";
      tt["9"] = 1;
      tt["d"] = 1;
      tt["e"] = 1;
      // TandATimetableLecturesModel: "1"=String lectureNumber, "2"=int lectureSessionId, "3"=String subjectAbb,
      // "4"=int lectureState, "5"=int teacherHasImage, "6"=String teacherImageLink, "7"=String teacherAbb,
      // "8"=int teacherContactId, "9"=int isBreak, "a"=String teacherDivisionTag
      tt["c"] = [0, 1, 2, 3].map((idx) => {
        const sub = SUBJECTS[idx % SUBJECTS.length];
        const t = TEACHERS[idx % TEACHERS.length];
        return {
          "1": `P${idx + 1}`,
          "2": 101 + idx,
          "3": sub.abb,
          "4": idx === 0 ? 1 : 0,
          "5": 0,
          "6": "",
          "7": t.abb,
          "8": t.id,
          "9": 0,
          "a": "Grade 10 - A",
        };
      });
      const att = (ta["2"] as Record<string, unknown>) || {};
      att["1"] = 4;
      att["2"] = [0, 1, 2, 3].map((idx) => ({
        "1": `P${idx + 1}`,
        "2": 1,
        "3": idx === 0 ? 1 : 0,
      }));
      att["3"] = 1;
      att["4"] = "teacher";
      att["5"] = 1;
      att["6"] = "Sunrise Public School check-in verified";
      // TandAWeeksAttendanceSubItem.java:89-95 unconditionally indexes .get(0)..get(6) (7 days)
      ta["3"] = {
        "1": [15, 16, 17, 18, 19, 20, 21].map((dayNum, idx) => ({
          "1": dayNum,
          "2": idx === 6 ? 2 : 1,
          "3": idx === 6 ? 0 : 1,
        })),
      };
      const hol = (ta["4"] as Record<string, unknown>) || {};
      hol["1"] = 1;
      hol["2"] = HOLIDAYS[0].id;
      hol["3"] = HOLIDAYS[0].title;
      hol["4"] = HOLIDAYS[0].desc;
      hol["5"] = HOLIDAYS[0].from;
      hol["6"] = HOLIDAYS[0].to;
      hol["7"] = 0;
      hol["8"] = "";
      hol["9"] = "school";
      hol["a"] = Number(HOLIDAYS[0].days);
      hol["b"] = 0;
      hol["c"] = "";
      hol["d"] = "SPS";
      hol["e"] = Number(HOLIDAYS[0].daysTo);
      const ex = (ta["5"] as Record<string, unknown>) || {};
      ex["z"] = 1;
      ex["1"] = 101;
      ex["2"] = SUBJECTS[0].title;
      ex["3"] = SUBJECTS[0].abb;
      ex["f"] = "Unit Test 2 - Mathematics";
      ex["g"] = "Grade 10-A Term 2 Unit Assessment";
      ex["j"] = "Meera Kulkarni";
      ex["k"] = "MK";
      ta["7"] = 0; // not holiday
      ta["8"] = "This Week Attendance (Grade 10-A)";
      return { error: false, error_message: "None", t_and_a: ta };
    }

    case "attendance/studentAttendance": {
      const modelName = chooseModelForRoute(routeMap.get(route), params, catalog);
      if (modelName === "AttendanceMyEmployeeMainObjectModel") {
        const base = synthesizeFromModel("AttendanceMyEmployeeMainObjectModel", catalog, 0, route) as {
          attendance: Record<string, unknown>;
        };
        const att = base.attendance || {};
        att["1"] = 1; // hasHourlyAttendance
        att["4"] = [
          { "1": "2026-12-20", "2": 1 },
          { "1": "2026-12-19", "2": 1 },
        ];
        // Critical: DatabaseAttendanceEmployeeService.java:761 & :794 dereference null
        // `attendanceEmployeeHourlyExpandableHeaderItem` when isToday == 2 or 1! Keep "a" = 0.
        att["2"] = [0, 1, 2, 3].map((idx) => ({
          "2": `${SUBJECTS[idx % SUBJECTS.length].title} Lecture ${idx + 1}`,
          "3": 1,
          "4": "2026-12-20 09:00:00",
          "5": "2026-12-20 09:45:00",
          "6": 38,
          "7": 36,
          "8": 2,
          "9": idx + 1,
          "a": 0,
          "b": idx < 2 ? "2026-12-20" : "2026-12-19",
          "c": 1,
          "d": "0 min",
        }));
        if (Array.isArray(att["3"])) {
          att["3"] = (att["3"] as Array<Record<string, unknown>>).map((d, idx) => ({
            ...d,
            "a": idx === 0 ? 1 : 0,
          }));
        }
        return { error: false, error_message: "None", attendance: att };
      }

      const base = synthesizeFromModel("AttendanceMyStudentMainObjectModel", catalog, 0, route) as {
        attendance: Record<string, unknown>;
      };
      const att = base.attendance || {};
      att["4"] = [
        { "1": "2026-12-20", "2": 1 },
        { "1": "2026-12-19", "2": 1 },
      ];
      if (Array.isArray(att["2"])) {
        att["2"] = (att["2"] as Array<Record<string, unknown>>).map((lec, idx) => ({
          ...lec,
          "d": idx < 2 ? 1 : 0,
          "m": idx < 2 ? "2026-12-20" : "2026-12-19",
        }));
      }
      return { error: false, error_message: "None", attendance: att };
    }

    case "exams/examsAndResults": {
      const base = synthesizeFromModel("EandRTeacherPrincipalMainObjectModel", catalog, 0, route) as {
        e_and_r: Record<string, unknown>;
      };
      const er = base.e_and_r || {};
      // Critical: DatabaseEandRTeacherPrincipalService.java:731 dereferences
      // examSectionExamsExpandableHeaderItem (instantiated in case 2) during case 1 if e_and_r["1"] is non-empty!
      er["1"] = [];
      return { error: false, error_message: "None", e_and_r: er };
    }

    case "student/examsAndResultsStudent": {
      const base = synthesizeFromModel("EandRStudentMainObjectModel", catalog, 0, route) as {
        e_and_r: Record<string, unknown>;
      };
      const er = base.e_and_r || {};
      // Critical: EandRUpcomingMainExamsStudentExpandableHeaderItem and
      // EandRUpcomingExamsStudentExpandableHeaderItem share layout without distinct itemViewType -> ClassCastException if both non-empty!
      er["1"] = [];
      return { error: false, error_message: "None", e_and_r: er };
    }

    case "student/listOfPrimeStudents": {
      const modelName = chooseModelForRoute(routeMap.get(route), params, catalog);
      if (modelName === "SchoolUsersStudentsMainObjectModel") {
        return {
          error: false,
          error_message: "None",
          school_students: {
            headers: [{ "1": "Grade 10 - A" }, { "1": "Grade 10 - B" }],
            students: STUDENTS.slice(0, 4).map((s, idx) => ({
              "1": s.id,
              "2": idx < 2 ? "Grade 10 - A" : "Grade 10 - B",
              "3": `${s.first} ${s.last}`,
              "4": 0,
              "5": "",
              "6": s.abb,
              "7": Number(s.roll),
              "8": s.sex === "female" ? "FemaleStudentSr" : "MaleStudentSr",
              "9": s.phone,
              "a": s.cls,
              "b": s.div,
              "c": `${s.cls}-${s.div}`,
              "d": 4 + (idx % 2),
              "e": 86 + idx * 2,
              "f": 0,
            })),
          },
        };
      }
      return {
        error: false,
        error_message: "None",
        school_students: STUDENTS.slice(0, 4).map((s, idx) => ({
          "1": s.id,
          "2": s.sex === "female" ? "FemaleStudentSr" : "MaleStudentSr",
          "3": 1,
          "4": SUNRISE_META.schoolName,
          "5": s.cls,
          "6": `${s.first} ${s.last}`,
          "7": s.abb,
          "8": 0,
          "9": "",
          "a": 1,
          "b": 1,
          "c": `2026-04-0${idx + 1}`,
        })),
      };
    }

    case "result/getIndividualMainExamResult": {
      const base = synthesizeFromModel("IndividualMainExamResultMainObjectModel", catalog, 0, route) as {
        individual_main_exam_result: Record<string, unknown>;
      };
      const imer = base.individual_main_exam_result || {};
      const subjectsList = (Array.isArray(imer["0"]) ? imer["0"] : []).slice(0, 3) as Array<Record<string, unknown>>;
      subjectsList.forEach((subj, idx) => {
        const sub = SUBJECTS[idx % SUBJECTS.length];
        const t = TEACHERS[idx % TEACHERS.length];
        subj["2"] = "Term 2 Main Assessment";
        subj["3"] = `${t.first} ${t.last}`;
        subj["6"] = t.abb;
        subj["7"] = sub.title;
        subj["8"] = 1;
      });
      imer["0"] = subjectsList;
      imer["n"] = subjectsList.length; // Exact length required by IndividualMainExamResultActivity:2447
      imer["k"] = "Rohan";
      imer["l"] = "Deshmukh";
      imer["j"] = "RD";
      imer["g"] = "14";
      imer["o"] = "1";
      return { error: false, error_message: "None", individual_main_exam_result: imer };
    }

    case "quiz/getChapterQuiz": {
      const questions = [
        {
          q: "If 2x + 6 = 18, what is the value of x?",
          a: "6",
          b: "4",
          c: "8",
          d: "12",
        },
        {
          q: "Which organelle is known as the powerhouse of the cell?",
          a: "Mitochondria",
          b: "Nucleus",
          c: "Ribosome",
          d: "Golgi Body",
        },
        {
          q: "What is the SI unit of electrical resistance?",
          a: "Ohm",
          b: "Volt",
          c: "Ampere",
          d: "Watt",
        },
        {
          q: "In Python, which keyword defines a function?",
          a: "def",
          b: "func",
          c: "lambda",
          d: "define",
        },
      ];
      return {
        error: false,
        error_message: "None",
        quiz: {
          "2": 2,
          "1": questions.map((item, idx) => ({
            "1": 201 + idx,
            "2": 1,
            "3": item.q,
            "4": 0,
            "5": "",
            "6": 4, // Exact MCQ count (2..4) required by QuizActivity
            "7": item.a,
            "8": item.b,
            "9": item.c,
            "a": item.d,
            "b": 1,
            "c": 0,
            "d": 0,
            "e": 0,
          })),
        },
      };
    }

    case "fees/listOfMyPendingFees": {
      const modelName = chooseModelForRoute(routeMap.get(route), params, catalog);
      const feeTitles = ["Term 3 Tuition Fee", "Science Lab & Robotics Fee", "Annual Transport Fee (Bus B2)", "Board Exam Registration Fee"];
      if (modelName === "FeesPendingStudentObjectModel") {
        return {
          error: false,
          error_message: "None",
          pending_fees: feeTitles.map((title, idx) => ({
            "1": title,
            "2": `${title} for Grade 10-A at ${SUNRISE_META.schoolName}`,
            "3": "12000.00",
            "4": idx % 2,
            "5": idx % 2 === 1 ? "250.00" : "0.00",
            "6": "GST 18%",
            "7": "18",
            "8": "2160.00",
            "9": idx % 2 === 1 ? "14410.00" : "14160.00",
            "a": 1,
            "b": "tuition",
            "c": idx % 2, // 0 = Due, 1 = Overdue
            "d": idx % 2 === 1 ? "Overdue by 3 days" : "Due Jan 05, 2027",
            "e": "Manoj Bhatt",
            "f": "StaffTypeC",
            "g": "MB",
            "h": 0,
            "i": "",
            "j": "2027-01-05 23:59:00",
            "k": "2026-12-01 09:00:00",
            "l": "Issued Dec 01, 2026",
            "m": 101 + idx,
            "n": "15",
            "o": SUNRISE_META.upiId,
            "p": SUNRISE_META.gstin,
          })),
        };
      }
      return {
        error: false,
        error_message: "None",
        pending_fees: feeTitles.map((title, idx) => {
          const s = STUDENTS[idx % STUDENTS.length];
          return {
            "1": title,
            "2": `${title} for ${s.first} ${s.last} (${s.cls}-${s.div})`,
            "3": "12000.00",
            "4": idx % 2,
            "5": idx % 2 === 1 ? "250.00" : "0.00",
            "6": "GST 18%",
            "7": "18",
            "8": "2160.00",
            "9": idx % 2 === 1 ? "14410.00" : "14160.00",
            "a": 1,
            "b": "tuition",
            "c": idx % 2, // 0 = Due, 1 = Overdue
            "d": idx % 2 === 1 ? "Overdue by 3 days" : "Due Jan 05, 2027",
            "e": "Manoj Bhatt",
            "f": "StaffTypeC",
            "g": "MB",
            "h": 0,
            "i": "",
            "j": "2027-01-05 23:59:00",
            "k": "2026-12-01 09:00:00",
            "l": "Issued Dec 01, 2026",
            "m": `${s.first} ${s.last}`,
            "n": s.abb,
            "o": s.sex === "female" ? "FemaleStudentSr" : "MaleStudentSr",
            "p": 0,
            "q": "",
            "r": 101 + idx,
            "s": SUNRISE_META.upiId,
            "t": SUNRISE_META.gstin,
          };
        }),
      };
    }

    case "fees/listOfMyPaidFees": {
      const modelName = chooseModelForRoute(routeMap.get(route), params, catalog);
      const paidTitles = ["Term 2 Tuition Fee", "Term 1 Tuition Fee", "Sports & Activity Kit Fee"];
      if (modelName === "FeesPaidStudentObjectModel") {
        return {
          error: false,
          error_message: "None",
          paid_fees: paidTitles.map((title, idx) => ({
            "1": 301 + idx,
            "2": title,
            "3": "14160.00",
            "4": "12000.00",
            "5": "GST 18%",
            "6": "2160.00",
            "7": "2026-10-15 23:59:00",
            "8": "2026-10-10 11:30:00",
            "9": 1,
            "a": "Vikram Deshmukh",
            "b": "UPI (sunrise.fees@okicici)",
            "c": `${title} settled via Direct UPI`,
            "d": 0,
            "e": "",
            "f": "VD",
            "g": "GuardianTypeA",
            "h": "2026-10-10 11:30:00",
            "i": "18",
            "j": 0,
            "k": "0.00",
          })),
        };
      }
      return {
        error: false,
        error_message: "None",
        paid_fees: paidTitles.map((title, idx) => {
          const s = STUDENTS[idx % STUDENTS.length];
          return {
            "1": title,
            "2": `${title} paid for ${s.first} ${s.last}`,
            "3": "12000.00",
            "4": 0,
            "5": "0.00",
            "6": "GST 18%",
            "7": "18",
            "8": "2160.00",
            "9": "14160.00",
            "a": 1,
            "b": "tuition",
            "c": "2026-10-10 11:30:00",
            "d": "2026-10-10",
            "e": "Manoj Bhatt",
            "f": "StaffTypeC",
            "g": "MB",
            "h": 0,
            "i": "",
            "j": "2026-10-15",
            "k": "GuardianTypeA",
            "l": 0,
            "m": "",
            "n": "Vikram Deshmukh",
            "o": "VD",
            "p": "UPI",
            "q": "UTR 634819204112 (sunrise.fees@okicici)",
            "r": `${s.first} ${s.last}`,
            "s": s.abb,
            "t": s.sex === "female" ? "FemaleStudentSr" : "MaleStudentSr",
            "u": 0,
            "v": "",
            "w": String(101 + idx),
          };
        }),
      };
    }

    case "school/listOfSchools": {
      const modelName = chooseModelForRoute(routeMap.get(route), params, catalog);
      const schoolNames = [
        { id: 1, name: "Sunrise Public School", abb: "SPS", addr: SUNRISE_META.address, lat: "18.5204", lan: "73.8567", course: "CBSE K-12" },
        { id: 2, name: "Riverbend Test School", abb: "RTS", addr: "200 Riverbend Way, Pune 411004", lat: "18.5310", lan: "73.8446", course: "ICSE K-12" },
        { id: 3, name: "Horizon STEM Academy", abb: "HSA", addr: "42 Innovation Ave, Pune 411014", lat: "18.5522", lan: "73.9012", course: "STEM High" },
        { id: 4, name: "Meadowbrook Junior School", abb: "MJS", addr: "18 Garden Lane, Pune 411007", lat: "18.5601", lan: "73.8075", course: "Pre-Primary" },
      ];
      if (modelName === "GuestMapOfSchoolsObjectModel") {
        return {
          error: false,
          error_message: "None",
          list_of_schools: schoolNames.map((s, idx) => ({
            "1": s.id,
            "2": idx + 1,
            "3": 1,
            "4": s.addr,
            "5": 0,
            "6": s.name,
            "7": Number(s.lat),
            "8": Number(s.lan),
            "9": `${SUNRISE_META.baseFilesUrl}/school-${s.id}.png`,
          })),
        };
      }
      return {
        error: false,
        error_message: "None",
        list_of_schools: schoolNames.map((s, idx) => ({
          "1": s.id,
          "2": 0,
          "3": `${SUNRISE_META.baseFilesUrl}/school-${s.id}.png`,
          "4": s.abb,
          "5": idx + 1,
          "6": 1,
          "7": s.addr,
          "8": 0,
          "9": s.name,
          "a": `${1.2 + idx * 0.8} km`,
          "b": s.course,
          "c": s.lat,
          "d": s.lan,
        })),
      };
    }

    case "registration/stage1": {
      return synthesizeFromModel("RegistrationBasicModel", catalog, 0, route);
    }

    case "registration/stage2": {
      const res = synthesizeFromModel("AccountSchoolSelectionListObjectModel", catalog, 0, route) as {
        schools: Array<Record<string, unknown>>;
      };
      if (Array.isArray(res.schools) && res.schools[0]) {
        res.schools[0].school_id = 1;
        res.schools[0].guest_school_id = 1;
        res.schools[0].school_title = SUNRISE_META.schoolName;
        res.schools[0].school_abb = SUNRISE_META.schoolAbb;
      }
      return res;
    }

    case "updateToken":
    case "users/setResetUserOnline":
    case "help/helpClickCount":
    case "library/itemClickCountLibrary": {
      return { error: false, error_message: "None", response: true };
    }

    default: {
      const routeEntry = routeMap.get(route);
      const modelName = chooseModelForRoute(routeEntry, params, catalog);
      const synthesized = synthesizeFromModel(modelName, catalog, 0, route);
      // Ensure standard envelope keys are always present
      if (synthesized && typeof synthesized === "object") {
        if (!("error" in synthesized)) synthesized.error = false;
        if (!("error_message" in synthesized)) synthesized.error_message = "None";
      }
      return synthesized;
    }
  }
}

// CRC32 + PNG generator for /files/* images (100% pure JS, zero native deps)
const CRC_TABLE = (() => {
  const t = new Uint32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) {
      c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    }
    t[n] = c >>> 0;
  }
  return t;
})();

function crc32(buf: Uint8Array): number {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c = CRC_TABLE[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

function pngChunk(type: string, data: Uint8Array): Uint8Array {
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
}

export function generateSyntheticPng(seed = "aya", width = 128, height = 128): Uint8Array {
  let hash = 0;
  for (let i = 0; i < seed.length; i++) hash = (hash * 31 + seed.charCodeAt(i)) >>> 0;
  const rBase = 40 + (hash % 150);
  const gBase = 90 + ((hash >> 4) % 120);
  const bBase = 140 + ((hash >> 8) % 100);

  const raw = new Uint8Array(height * (1 + width * 3));
  for (let y = 0; y < height; y++) {
    const rowStart = y * (1 + width * 3);
    raw[rowStart] = 0; // filter type 0
    for (let x = 0; x < width; x++) {
      const idx = rowStart + 1 + x * 3;
      const border = x < 8 || y < 8 || x >= width - 8 || y >= height - 8;
      raw[idx] = border ? 255 : Math.min(255, rBase + ((x * 40) / width) | 0);
      raw[idx + 1] = border ? 255 : Math.min(255, gBase + ((y * 40) / height) | 0);
      raw[idx + 2] = border ? 255 : bBase;
    }
  }

  const ihdr = new Uint8Array(13);
  const ihdrView = new DataView(ihdr.buffer);
  ihdrView.setUint32(0, width);
  ihdrView.setUint32(4, height);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 2; // RGB
  ihdr[10] = 0;
  ihdr[11] = 0;
  ihdr[12] = 0;

  const idat = deflateSync(raw);
  const sig = new Uint8Array([137, 80, 78, 71, 13, 10, 26, 10]);
  const c1 = pngChunk("IHDR", ihdr);
  const c2 = pngChunk("IDAT", idat);
  const c3 = pngChunk("IEND", new Uint8Array(0));

  const out = new Uint8Array(sig.length + c1.length + c2.length + c3.length);
  let off = 0;
  out.set(sig, off); off += sig.length;
  out.set(c1, off); off += c1.length;
  out.set(c2, off); off += c2.length;
  out.set(c3, off);
  return out;
}

export function generateSyntheticPdf(title = "Sunrise Public School Synthetic Document"): Uint8Array {
  const safeTitle = title.replace(/[()\\]/g, "");
  const stream = `BT /F1 14 Tf 50 740 Td (${safeTitle}) Tj ET`;
  const pdf = `%PDF-1.4
1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj
2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj
3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj
4 0 obj << /Length ${stream.length} >> stream
${stream}
endstream endobj
5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj
xref
0 6
0000000000 65535 f 
0000000010 00000 n 
0000000060 00000 n 
0000000117 00000 n 
0000000245 00000 n 
0000000360 00000 n 
trailer << /Size 6 /Root 1 0 R >>
startxref
430
%%EOF
`;
  return new TextEncoder().encode(pdf);
}

export function generateSyntheticCsv(kind = "students"): string {
  if (kind.includes("defaulter")) {
    return [
      "student_id,roll_number,student_name,class_name,division,attendance_pct,guardian_phone",
      "101,14,Rohan Deshmukh,Grade 10,A,72.5,+910000000011",
      "104,21,Diya Kulkarni,Grade 10,B,68.0,+910000000014",
      "105,19,Kabir Joshi,Grade 9,A,71.0,+910000000015",
    ].join("\n") + "\n";
  }
  return [
    "student_id,reg_id,roll_number,first_name,last_name,class,division,email,phone",
    "101,SPS-2026-101,14,Rohan,Deshmukh,Grade 10,A,student.rohan@aya.example.test,+910000000011",
    "102,SPS-2026-102,07,Asha,Patel,Grade 10,A,student.asha@aya.example.test,+910000000012",
    "103,SPS-2026-103,03,Aarav,Verma,KG-2,A,student.aarav@aya.example.test,+910000000013",
    "104,SPS-2026-104,21,Diya,Kulkarni,Grade 10,B,student.diya@aya.example.test,+910000000014",
  ].join("\n") + "\n";
}
