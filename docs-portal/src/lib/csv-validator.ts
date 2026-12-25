/**
 * Browser-local CSV / UDISE+ validator matching stacks/backend/php/src/Service/UdiseImportService.php.
 * Runs 100% locally in memory: zero network requests, zero storage, zero PII uploaded.
 */

export const MAX_ROWS = 2000;
export const MAX_FILE_BYTES = 5 * 1024 * 1024;

export const CANONICAL_HEADERS = [
  'student_name',
  'class_name',
  'div_name',
  'roll_number',
  'date_of_birth',
  'sex',
  'udise_pen',
  'apaar_id',
  'guardian_name',
  'guardian_phone',
  'guardian_email',
] as const;

export type CanonicalField = (typeof CANONICAL_HEADERS)[number];

export const HEADER_ALIASES: Record<CanonicalField, readonly string[]> = {
  student_name: ['student_name', 'name', 'full_name', 'pupil_name', 'learner_name', 'name_of_student'],
  class_name: ['class_name', 'class', 'grade', 'std', 'standard', 'class_std'],
  div_name: ['div_name', 'division', 'div', 'section', 'sec'],
  roll_number: ['roll_number', 'roll_no', 'roll', 'sr_no', 'serial_no'],
  date_of_birth: ['date_of_birth', 'dob', 'birth_date', 'birthdate'],
  sex: ['sex', 'gender'],
  udise_pen: ['udise_pen', 'pen', 'student_pen', 'permanent_education_number', 'udise_student_id'],
  apaar_id: ['apaar_id', 'apaar', 'apaar_no', 'apaar_number', 'abc_id'],
  guardian_name: ['guardian_name', 'parent_name', 'father_name', 'mother_name', 'guardian'],
  guardian_phone: ['guardian_phone', 'parent_phone', 'mobile', 'mobile_no', 'phone', 'contact_no', 'parent_mobile'],
  guardian_email: ['guardian_email', 'parent_email', 'email', 'email_id'],
};

export interface RowIssue {
  severity: 'error' | 'warning';
  field: CanonicalField | 'row';
  message: string;
}

export interface ValidatedRow {
  rowNumber: number;
  status: 'ready' | 'warning' | 'error';
  normalized: Record<CanonicalField, string>;
  issues: RowIssue[];
}

export interface MappedColumn {
  sourceHeader: string;
  targetField: CanonicalField;
  columnIndex: number;
}

export interface ValidationResult {
  totalRows: number;
  readyCount: number;
  warningCount: number;
  errorCount: number;
  truncated: boolean;
  mappedColumns: MappedColumn[];
  unmappedHeaders: string[];
  missingRequiredHeaders: CanonicalField[];
  rows: ValidatedRow[];
  summaryErrors: string[];
}

export const SAMPLE_CSV = `Full Name,Class,Section,Roll No,DOB,Gender,PEN,APAAR ID,Parent Name,Mobile,Email
Aarav Deshmukh,Grade 5,A,1,2016-04-12,M,21456789012,123456789012,Sneha Deshmukh,9820100001,sneha.example@aya.example.test
Diya Nair,Grade 5,A,2,14/08/2016,F,21456789013,123456789013,Vikram Nair,+91 98201 00002,vikram.example@aya.example.test
Kabir Patel,Grade 5,A,2,2016-01-20,M,21456789014,,Meera Patel,9820100003,
,Grade 5,A,4,2016-09-05,F,,,Anil Joshi,9820100004,anil.example@aya.example.test
Rohan Kulkarni,Grade 5,,5,32/13/2016,Male,21456789016,,Priya Kulkarni,98765,bad-email
`;

export const BLANK_TEMPLATE_CSV = `${CANONICAL_HEADERS.join(',')}\nAsha Example,Grade 5,A,1,2016-05-15,F,,,Parent Example,9800000001,parent@aya.example.test\n`;

/** RFC 4180-compatible CSV parser handling UTF-8 BOM, CRLF, quoted commas, and escaped quotes. */
export function parseCsv(input: string): string[][] {
  const text = input.replace(/^\uFEFF/, '');
  const rows: string[][] = [];
  let row: string[] = [];
  let field = '';
  let inQuotes = false;

  for (let i = 0; i < text.length; i += 1) {
    const ch = text[i];
    const next = text[i + 1];

    if (inQuotes) {
      if (ch === '"' && next === '"') {
        field += '"';
        i += 1;
      } else if (ch === '"') {
        inQuotes = false;
      } else {
        field += ch;
      }
      continue;
    }

    if (ch === '"') {
      inQuotes = true;
    } else if (ch === ',') {
      row.push(field);
      field = '';
    } else if (ch === '\r' && next === '\n') {
      row.push(field);
      rows.push(row);
      row = [];
      field = '';
      i += 1;
    } else if (ch === '\n' || ch === '\r') {
      row.push(field);
      rows.push(row);
      row = [];
      field = '';
    } else {
      field += ch;
    }
  }

  if (field.length > 0 || row.length > 0) {
    row.push(field);
    rows.push(row);
  }

  return rows;
}

function normalizeHeaderToken(header: string): string {
  return header
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '_')
    .replace(/^_+|_+$/g, '');
}

export function mapHeaders(rawHeaders: string[]): {
  mappedColumns: MappedColumn[];
  unmappedHeaders: string[];
  headerIndex: Partial<Record<CanonicalField, number>>;
} {
  const headerIndex: Partial<Record<CanonicalField, number>> = {};
  const mappedColumns: MappedColumn[] = [];
  const unmappedHeaders: string[] = [];

  rawHeaders.forEach((raw, idx) => {
    const token = normalizeHeaderToken(raw);
    if (!token) return;
    let matched: CanonicalField | null = null;
    for (const field of CANONICAL_HEADERS) {
      if (HEADER_ALIASES[field].includes(token) && headerIndex[field] === undefined) {
        matched = field;
        break;
      }
    }
    if (matched) {
      headerIndex[matched] = idx;
      mappedColumns.push({ sourceHeader: raw.trim(), targetField: matched, columnIndex: idx });
    } else {
      unmappedHeaders.push(raw.trim());
    }
  });

  return { mappedColumns, unmappedHeaders, headerIndex };
}

export function normalizeDate(raw: string): { value: string; valid: boolean } {
  const v = raw.trim();
  if (!v) return { value: '', valid: true };

  // ISO YYYY-MM-DD
  let m = /^(\d{4})-(\d{1,2})-(\d{1,2})$/.exec(v);
  if (m) {
    const y = Number(m[1]);
    const mo = Number(m[2]);
    const d = Number(m[3]);
    if (isValidCalendarDate(y, mo, d)) {
      return { value: `${y}-${pad2(mo)}-${pad2(d)}`, valid: true };
    }
    return { value: v, valid: false };
  }

  // Indian DD/MM/YYYY or DD-MM-YYYY
  m = /^(\d{1,2})[/-](\d{1,2})[/-](\d{4})$/.exec(v);
  if (m) {
    const d = Number(m[1]);
    const mo = Number(m[2]);
    const y = Number(m[3]);
    if (isValidCalendarDate(y, mo, d)) {
      return { value: `${y}-${pad2(mo)}-${pad2(d)}`, valid: true };
    }
    return { value: v, valid: false };
  }

  return { value: v, valid: false };
}

function pad2(n: number): string {
  return String(n).padStart(2, '0');
}

function isValidCalendarDate(y: number, mo: number, d: number): boolean {
  if (y < 1990 || y > 2035 || mo < 1 || mo > 12 || d < 1 || d > 31) return false;
  const dt = new Date(Date.UTC(y, mo - 1, d));
  return dt.getUTCFullYear() === y && dt.getUTCMonth() === mo - 1 && dt.getUTCDate() === d;
}

export function normalizeSex(raw: string): string {
  const v = raw.trim().toLowerCase();
  if (!v) return '';
  if (v === 'm' || v === 'male' || v === 'boy') return 'Male';
  if (v === 'f' || v === 'female' || v === 'girl') return 'Female';
  if (v === 'o' || v === 'other' || v === 'transgender' || v === 'third gender') return 'Other';
  return raw.trim();
}

export function validatePhone(raw: string): { normalized: string; valid: boolean } {
  const trimmed = raw.trim();
  if (!trimmed) return { normalized: '', valid: true };
  const digits = trimmed.replace(/\D/g, '');
  if (digits.length === 10 && /^[6-9]/.test(digits)) {
    return { normalized: digits, valid: true };
  }
  if (digits.length === 12 && digits.startsWith('91') && /^[6-9]/.test(digits.slice(2))) {
    return { normalized: digits.slice(2), valid: true };
  }
  if (digits.length === 11 && digits.startsWith('0') && /^[6-9]/.test(digits.slice(1))) {
    return { normalized: digits.slice(1), valid: true };
  }
  return { normalized: trimmed, valid: false };
}

export function isValidEmail(raw: string): boolean {
  if (!raw) return true;
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(raw);
}

export function validateCsv(input: string): ValidationResult {
  const matrix = parseCsv(input);
  const summaryErrors: string[] = [];

  if (matrix.length < 2) {
    return {
      totalRows: 0,
      readyCount: 0,
      warningCount: 0,
      errorCount: 0,
      truncated: false,
      mappedColumns: [],
      unmappedHeaders: [],
      missingRequiredHeaders: ['student_name', 'class_name'],
      rows: [],
      summaryErrors: ['File must contain a header row and at least one student row.'],
    };
  }

  const { mappedColumns, unmappedHeaders, headerIndex } = mapHeaders(matrix[0]);
  const missingRequiredHeaders: CanonicalField[] = [];
  if (headerIndex.student_name === undefined) missingRequiredHeaders.push('student_name');
  if (headerIndex.class_name === undefined) missingRequiredHeaders.push('class_name');

  if (missingRequiredHeaders.length > 0) {
    summaryErrors.push(
      `Missing required column(s): ${missingRequiredHeaders.join(', ')}. Include at least student_name (or Name) and class_name (or Class).`,
    );
    return {
      totalRows: 0,
      readyCount: 0,
      warningCount: 0,
      errorCount: 0,
      truncated: false,
      mappedColumns,
      unmappedHeaders,
      missingRequiredHeaders,
      rows: [],
      summaryErrors,
    };
  }

  const rawDataRows = matrix.slice(1);
  const truncated = rawDataRows.length > MAX_ROWS;
  const sliced = rawDataRows.slice(0, MAX_ROWS);

  const seenRolls = new Map<string, number>();
  const seenPen = new Map<string, number>();
  const seenApaar = new Map<string, number>();
  const rows: ValidatedRow[] = [];

  sliced.forEach((cols, offset) => {
    const rowNumber = offset + 2;
    if (cols.every((c) => c.trim() === '')) return;

    const get = (field: CanonicalField): string => {
      const idx = headerIndex[field];
      return idx === undefined ? '' : (cols[idx] ?? '').trim();
    };

    const issues: RowIssue[] = [];
    const studentName = get('student_name');
    const className = get('class_name');
    const rawDiv = get('div_name');
    const divName = rawDiv || 'A';
    const rawRoll = get('roll_number');
    const dobCheck = normalizeDate(get('date_of_birth'));
    const sex = normalizeSex(get('sex'));
    const rawPen = get('udise_pen');
    const rawApaar = get('apaar_id');
    const guardianName = get('guardian_name');
    const phoneCheck = validatePhone(get('guardian_phone'));
    const guardianEmail = get('guardian_email').toLowerCase();

    if (!studentName) {
      issues.push({ severity: 'error', field: 'student_name', message: 'Student name is required.' });
    }
    if (!className) {
      issues.push({ severity: 'error', field: 'class_name', message: 'Class name is required.' });
    }
    if (!rawDiv && headerIndex.div_name !== undefined) {
      issues.push({ severity: 'warning', field: 'div_name', message: 'Blank section — defaults to "A".' });
    }

    let rollOut = '';
    if (rawRoll) {
      const parsed = Number(rawRoll);
      if (!Number.isFinite(parsed) || !Number.isInteger(parsed) || parsed < 1 || parsed > 999) {
        issues.push({
          severity: 'warning',
          field: 'roll_number',
          message: `Roll "${rawRoll}" is outside 1–999 or not a whole number.`,
        });
        rollOut = rawRoll;
      } else {
        rollOut = String(parsed);
        if (className) {
          const key = `${className.toLowerCase()}::${divName.toLowerCase()}::${parsed}`;
          const prev = seenRolls.get(key);
          if (prev !== undefined) {
            issues.push({
              severity: 'warning',
              field: 'roll_number',
              message: `Duplicate roll number ${parsed} in ${className}-${divName} (also row ${prev}).`,
            });
          } else {
            seenRolls.set(key, rowNumber);
          }
        }
      }
    }

    if (!dobCheck.valid) {
      issues.push({
        severity: 'warning',
        field: 'date_of_birth',
        message: `Date "${get('date_of_birth')}" not recognized (use YYYY-MM-DD or DD/MM/YYYY).`,
      });
    }

    let penOut = rawPen;
    if (rawPen.length > 32) {
      issues.push({ severity: 'warning', field: 'udise_pen', message: 'PEN exceeds 32 characters and will be trimmed.' });
      penOut = rawPen.slice(0, 32);
    }
    if (penOut) {
      const prev = seenPen.get(penOut.toLowerCase());
      if (prev !== undefined) {
        issues.push({ severity: 'warning', field: 'udise_pen', message: `Duplicate PEN (also row ${prev}).` });
      } else {
        seenPen.set(penOut.toLowerCase(), rowNumber);
      }
    }

    let apaarOut = rawApaar;
    if (rawApaar.length > 32) {
      issues.push({ severity: 'warning', field: 'apaar_id', message: 'APAAR ID exceeds 32 characters and will be trimmed.' });
      apaarOut = rawApaar.slice(0, 32);
    }
    if (apaarOut) {
      const prev = seenApaar.get(apaarOut.toLowerCase());
      if (prev !== undefined) {
        issues.push({ severity: 'warning', field: 'apaar_id', message: `Duplicate APAAR ID (also row ${prev}).` });
      } else {
        seenApaar.set(apaarOut.toLowerCase(), rowNumber);
      }
    }

    if (!phoneCheck.valid) {
      issues.push({
        severity: 'warning',
        field: 'guardian_phone',
        message: `Phone "${get('guardian_phone')}" does not look like a 10-digit Indian mobile number.`,
      });
    }

    if (guardianEmail && !isValidEmail(guardianEmail)) {
      issues.push({
        severity: 'warning',
        field: 'guardian_email',
        message: `Email "${guardianEmail}" looks invalid.`,
      });
    }

    const hasError = issues.some((i) => i.severity === 'error');
    const hasWarning = issues.some((i) => i.severity === 'warning');
    rows.push({
      rowNumber,
      status: hasError ? 'error' : hasWarning ? 'warning' : 'ready',
      normalized: {
        student_name: studentName,
        class_name: className,
        div_name: divName,
        roll_number: rollOut,
        date_of_birth: dobCheck.valid ? dobCheck.value : get('date_of_birth'),
        sex,
        udise_pen: penOut,
        apaar_id: apaarOut,
        guardian_name: guardianName,
        guardian_phone: phoneCheck.normalized,
        guardian_email: guardianEmail,
      },
      issues,
    });
  });

  if (rows.length === 0) {
    summaryErrors.push('No student rows found below the header.');
  }

  return {
    totalRows: rows.length,
    readyCount: rows.filter((r) => r.status === 'ready').length,
    warningCount: rows.filter((r) => r.status === 'warning').length,
    errorCount: rows.filter((r) => r.status === 'error').length,
    truncated,
    mappedColumns,
    unmappedHeaders,
    missingRequiredHeaders,
    rows,
    summaryErrors,
  };
}

function escapeCsvCell(value: string): string {
  if (/[",\r\n]/.test(value)) {
    return `"${value.replace(/"/g, '""')}"`;
  }
  return value;
}

export function buildCleanCsv(rows: ValidatedRow[]): string {
  const validRows = rows.filter((r) => r.status !== 'error');
  const lines = [CANONICAL_HEADERS.join(',')];
  for (const r of validRows) {
    lines.push(CANONICAL_HEADERS.map((field) => escapeCsvCell(r.normalized[field])).join(','));
  }
  return `${lines.join('\n')}\n`;
}
