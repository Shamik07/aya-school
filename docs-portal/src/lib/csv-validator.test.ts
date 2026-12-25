import { describe, expect, test } from 'bun:test';
import {
  buildCleanCsv,
  normalizeDate,
  parseCsv,
  SAMPLE_CSV,
  validateCsv,
  validatePhone,
} from './csv-validator';

describe('csv-validator', () => {
  test('parses BOM, CRLF, quoted commas, and escaped quotes', () => {
    const rows = parseCsv('\uFEFFname,class,note\r\n"Patel, Asha",Grade 5,"Reads ""good"" books"\r\n');
    expect(rows).toEqual([
      ['name', 'class', 'note'],
      ['Patel, Asha', 'Grade 5', 'Reads "good" books'],
    ]);
  });

  test('normalizes ISO and Indian DD/MM/YYYY dates and rejects invalid ones', () => {
    expect(normalizeDate('2016-04-12')).toEqual({ value: '2016-04-12', valid: true });
    expect(normalizeDate('14/08/2016')).toEqual({ value: '2016-08-14', valid: true });
    expect(normalizeDate('32/13/2016').valid).toBe(false);
  });

  test('normalizes valid Indian mobile numbers and flags bad ones', () => {
    expect(validatePhone('+91 98201 00002')).toEqual({ normalized: '9820100002', valid: true });
    expect(validatePhone('09820100003')).toEqual({ normalized: '9820100003', valid: true });
    expect(validatePhone('98765').valid).toBe(false);
  });

  test('validates SAMPLE_CSV with exact error, warning, and duplicate roll counts', () => {
    const result = validateCsv(SAMPLE_CSV);
    expect(result.summaryErrors).toEqual([]);
    expect(result.totalRows).toBe(5);
    expect(result.readyCount).toBe(2);
    expect(result.errorCount).toBe(1);
    expect(result.warningCount).toBe(2);
    expect(result.rows[2].issues.some((i) => i.message.includes('Duplicate roll number 2'))).toBe(true);
    expect(result.rows[4].normalized.div_name).toBe('A');
    expect(result.rows[4].issues.length).toBeGreaterThanOrEqual(4);
  });

  test('exports clean CSV excluding error rows with canonical headers', () => {
    const result = validateCsv(SAMPLE_CSV);
    const out = buildCleanCsv(result.rows);
    const lines = out.trim().split('\n');
    expect(lines[0]).toBe(
      'student_name,class_name,div_name,roll_number,date_of_birth,sex,udise_pen,apaar_id,guardian_name,guardian_phone,guardian_email',
    );
    expect(lines.length).toBe(5); // header + 4 non-error rows
    expect(out).toContain('9820100002');
    expect(out).toContain('2016-08-14');
  });

  test('reports missing required header columns clearly', () => {
    const result = validateCsv('foo,bar\n1,2\n');
    expect(result.missingRequiredHeaders).toEqual(['student_name', 'class_name']);
    expect(result.summaryErrors.length).toBe(1);
  });
});
