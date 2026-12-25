import { describe, expect, test } from 'bun:test'

const RAW_BASE_URL = (process.env.AYA_API_BASE_URL ?? '').trim()
if (!RAW_BASE_URL) {
  throw new Error(
    'AYA_API_BASE_URL is required for spec/conformance/aya-v1-conformance.test.ts (example: AYA_API_BASE_URL=http://127.0.0.1:8080 bun test spec/conformance/)',
  )
}

const BASE_URL = RAW_BASE_URL.replace(/\/+$/, '')
const DEMO_PASSWORD = process.env.AYA_DEMO_PASSWORD ?? 'AyaDemo!2026'
// Fixed Monday date matching seeded `timetable_template` (`day_number = 1`) regardless of host wall-clock date
const TEST_DATE = '2026-12-21'

type ErrorBody = {
  error: {
    code: string
    message: string
    details?: Record<string, unknown>
  }
}

type JsonResult<T = Record<string, unknown>> = {
  status: number
  headers: Headers
  body: T
  rawText: string
}

async function api<T = Record<string, unknown>>(
  path: string,
  options: {
    method?: string
    token?: string
    body?: unknown
    headers?: Record<string, string>
  } = {},
): Promise<JsonResult<T>> {
  const headers: Record<string, string> = {
    Accept: 'application/json',
    ...(options.headers ?? {}),
  }
  if (options.token) {
    headers.Authorization = `Bearer ${options.token}`
  }
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }

  const res = await fetch(`${BASE_URL}${path}`, {
    method: options.method ?? 'GET',
    headers,
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
  })
  const rawText = await res.text()
  let parsed = {} as T
  if (rawText.length > 0) {
    parsed = JSON.parse(rawText) as T
  }
  return {
    status: res.status,
    headers: res.headers,
    body: parsed,
    rawText,
  }
}

async function login(identifier: string, password = DEMO_PASSWORD): Promise<{
  access_token: string
  user: Record<string, unknown>
  active_context: Record<string, unknown>
  memberships: Array<Record<string, unknown>>
}> {
  const res = await api<{
    access_token: string
    token_type: string
    expires_at: string
    user: Record<string, unknown>
    active_context: Record<string, unknown>
    memberships: Array<Record<string, unknown>>
  }>('/api/v1/auth/login', {
    method: 'POST',
    body: { identifier, password },
  })
  expect(res.status).toBe(200)
  expect(res.body.token_type).toBe('Bearer')
  expect(typeof res.body.access_token).toBe('string')
  expect(res.body.access_token.length).toBeGreaterThanOrEqual(24)
  return res.body
}

function expectErrorEnvelope(res: JsonResult<ErrorBody>, expectedStatus: number, allowedCodes?: string[]) {
  expect(res.status).toBe(expectedStatus)
  expect(res.headers.get('content-type') ?? '').toContain('application/json')
  expect(res.body).toHaveProperty('error')
  expect(typeof res.body.error.code).toBe('string')
  expect(typeof res.body.error.message).toBe('string')
  expect(res.body.error.message).not.toMatch(/SQLSTATE|mysqli|PDOException|Stack trace/i)
  if (allowedCodes && allowedCodes.length > 0) {
    expect(allowedCodes).toContain(res.body.error.code)
  }
}

describe('Aya v1 Black-Box HTTP Conformance', () => {
  test('GET /api/v1/health returns JSON ok + db ok + discovery metadata', async () => {
    const res = await api<{
      status: string
      service: string
      db: string
      api_protocol_version?: number
      server_name?: string
      school_display_name?: string | null
      pairing_enabled?: boolean
      oidc_enabled?: boolean
      push_enabled?: boolean
      public_base_url?: unknown
    }>('/api/v1/health')
    expect(res.status).toBe(200)
    expect(res.headers.get('content-type') ?? '').toContain('application/json')
    expect(res.body.status).toBe('ok')
    expect(res.body.db).toBe('ok')
    expect(res.body.api_protocol_version).toBe(1)
    expect(typeof res.body.server_name).toBe('string')
    expect(res.body.server_name?.length).toBeGreaterThan(0)
    expect(typeof res.body.pairing_enabled).toBe('boolean')
    expect(typeof res.body.oidc_enabled).toBe('boolean')
    expect(typeof res.body.push_enabled).toBe('boolean')
    expect(res.body.public_base_url).toBeUndefined()
  })

  test('CORS allows exact production origin and rejects untrusted origin', async () => {
    const allowedOrigin = 'https://app.aya.shamik.app'
    const preflight = await fetch(`${BASE_URL}/api/v1/health`, {
      method: 'OPTIONS',
      headers: {
        Origin: allowedOrigin,
        'Access-Control-Request-Method': 'POST',
        'Access-Control-Request-Headers': 'Authorization, Content-Type',
      },
    })
    expect(preflight.status).toBe(204)
    expect(preflight.headers.get('access-control-allow-origin')).toBe(allowedOrigin)
    expect((preflight.headers.get('vary') ?? '').toLowerCase()).toContain('origin')

    const denied = await fetch(`${BASE_URL}/api/v1/health`, {
      method: 'GET',
      headers: { Origin: 'https://untrusted.example.test' },
    })
    expect(denied.headers.get('access-control-allow-origin')).toBeNull()
  })

  test('retired legacy endpoints and unregistered paths fail closed with 404 JSON error envelope', async () => {
    for (const legacyPath of [
      '/hello/aya',
      '/api/registration/generateTestApiToken',
      '/api/fileUpload.php',
      '/api/v1/does-not-exist',
    ]) {
      const res = await api<ErrorBody>(legacyPath)
      expectErrorEnvelope(res, 404, ['not_found'])
    }
  })

  test('authentication rejects invalid credentials and unauthenticated requests', async () => {
    const badArrayBody = await api<ErrorBody>('/api/v1/auth/login', {
      method: 'POST',
      body: [],
    })
    expectErrorEnvelope(badArrayBody, 400, ['bad_request'])

    const badLogin = await api<ErrorBody>('/api/v1/auth/login', {
      method: 'POST',
      body: { identifier: 'teacher.kabir@aya.example.test', password: 'WrongPassword!123' },
    })
    expectErrorEnvelope(badLogin, 401, ['invalid_credentials'])

    const unauth = await api<ErrorBody>('/api/v1/auth/me')
    expectErrorEnvelope(unauth, 401, ['unauthenticated'])
  })

  test('school admin switches between School 1 and School 2 and rejects unauthorized school', async () => {
    const admin = await login('admin.dev@aya.example.test')
    const switchS2 = await api<{ active_context: { school_id: number; role: string } }>(
      '/api/v1/context/switch',
      {
        method: 'POST',
        token: admin.access_token,
        body: { school_id: 2, role: 'school_admin' },
      },
    )
    expect(switchS2.status).toBe(200)
    expect(switchS2.body.active_context.school_id).toBe(2)
    expect(switchS2.body.active_context.role).toBe('school_admin')

    const switchS1 = await api<{ active_context: { school_id: number; role: string } }>(
      '/api/v1/context/switch',
      {
        method: 'POST',
        token: admin.access_token,
        body: { school_id: 1, role: 'school_admin' },
      },
    )
    expect(switchS1.status).toBe(200)
    expect(switchS1.body.active_context.school_id).toBe(1)

    const badSchool = await api<ErrorBody>('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 99999, role: 'school_admin' },
    })
    expectErrorEnvelope(badSchool, 403, ['forbidden_school_access'])
  })

  test('teacher marks attendance idempotently and guardian switches children to verify updates', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const classes = await api<{ school_id: number; classes: Array<Record<string, unknown>> }>(
      '/api/v1/schools/1/classes',
      { token: teacher.access_token },
    )
    expect(classes.status).toBe(200)
    expect(classes.body.school_id).toBe(1)
    expect(classes.body.classes.length).toBeGreaterThanOrEqual(1)

    const firstMark = await api<{
      attendance_id: number
      school_id: number
      school_div_id: number
      total: number
      present: number
      absent: number
    }>('/api/v1/attendance', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        mode: 'daily',
        date: TEST_DATE,
        school_div_id: 1,
        timetable_id: 1,
        entries: [
          { student_id: 1001, status: 'present' },
          { student_id: 1002, status: 'absent' },
        ],
      },
    })
    expect([200, 201]).toContain(firstMark.status)
    expect(firstMark.body.school_id).toBe(1)
    expect(firstMark.body.school_div_id).toBe(1)
    expect(firstMark.body.total).toBe(2)

    const replayUpdate = await api<{
      attendance_id: number
      total: number
      present: number
      absent: number
    }>('/api/v1/attendance', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        mode: 'daily',
        date: TEST_DATE,
        school_div_id: 1,
        timetable_id: 1,
        entries: [
          { student_id: 1001, status: 'late' },
          { student_id: 1002, status: 'absent' },
        ],
      },
    })
    expect([200, 201]).toContain(replayUpdate.status)
    expect(replayUpdate.body.attendance_id).toBe(firstMark.body.attendance_id)
    expect(replayUpdate.body.total).toBe(2)

    const guardian = await login('guardian.meera@aya.example.test')
    const me = await api<{ linked_children: Array<{ student_id: number }> }>('/api/v1/auth/me', {
      token: guardian.access_token,
    })
    expect(me.status).toBe(200)
    const childIds = me.body.linked_children.map((c) => c.student_id)
    expect(childIds).toContain(1001)
    expect(childIds).toContain(1002)

    const swA = await api<{ active_context: { student_id: number } }>('/api/v1/context/switch', {
      method: 'POST',
      token: guardian.access_token,
      body: { school_id: 1, role: 'guardian', student_id: 1001 },
    })
    expect(swA.status).toBe(200)
    expect(swA.body.active_context.student_id).toBe(1001)

    const attA = await api<{ records: Array<{ student_id: number; status: string }> }>(
      `/api/v1/attendance?mode=daily&date=${TEST_DATE}`,
      { token: guardian.access_token },
    )
    expect(attA.status).toBe(200)
    expect(attA.body.records.some((r) => r.student_id === 1001 && r.status === 'late')).toBe(true)

    const swB = await api<{ active_context: { student_id: number } }>('/api/v1/context/switch', {
      method: 'POST',
      token: guardian.access_token,
      body: { school_id: 1, role: 'guardian', student_id: 1002 },
    })
    expect(swB.status).toBe(200)
    expect(swB.body.active_context.student_id).toBe(1002)

    const attB = await api<{ records: Array<{ student_id: number; status: string }> }>(
      `/api/v1/attendance?mode=daily&date=${TEST_DATE}`,
      { token: guardian.access_token },
    )
    expect(attB.status).toBe(200)
    expect(attB.body.records.some((r) => r.student_id === 1002 && r.status === 'absent')).toBe(true)
  })

  test('student and guardian are denied write actions on attendance and notices', async () => {
    const student = await login('student.asha@aya.example.test')
    const writeAtt = await api<ErrorBody>('/api/v1/attendance', {
      method: 'POST',
      token: student.access_token,
      body: {
        mode: 'daily',
        date: TEST_DATE,
        school_div_id: 1,
        entries: [{ student_id: 1001, status: 'present' }],
      },
    })
    expectErrorEnvelope(writeAtt, 403, ['forbidden_role'])

    const guardian = await login('guardian.meera@aya.example.test')
    const writeNotice = await api<ErrorBody>('/api/v1/notices', {
      method: 'POST',
      token: guardian.access_token,
      body: {
        target_type: 'school',
        title: 'Unauthorized',
        description: 'Should be rejected',
        expires_at: '2027-01-01T00:00:00Z',
      },
    })
    expectErrorEnvelope(writeNotice, 403, ['forbidden_role'])
  })

  test('teacher creates notice and reads timetable; guardian reads notice and timetable', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const created = await api<{ notice: { notify_id: number; title: string } }>('/api/v1/notices', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        target_type: 'school',
        title: 'Conformance Notice',
        description: 'Wave 1 integration notice verification',
        expires_at: '2027-12-31T23:59:59Z',
      },
    })
    expect(created.status).toBe(201)
    expect(created.body.notice.title).toBe('Conformance Notice')
    const noticeId = created.body.notice.notify_id

    const guardian = await login('guardian.meera@aya.example.test')
    const noticesList = await api<{ school_id: number; notices: Array<{ notify_id: number }> }>(
      '/api/v1/notices',
      { token: guardian.access_token },
    )
    expect(noticesList.status).toBe(200)
    expect(noticesList.body.notices.some((n) => n.notify_id === noticeId)).toBe(true)

    const noticeDetail = await api<{ notice: { notify_id: number; title: string } }>(
      `/api/v1/notices/${noticeId}`,
      { token: guardian.access_token },
    )
    expect(noticeDetail.status).toBe(200)
    expect(noticeDetail.body.notice.notify_id).toBe(noticeId)

    const timetable = await api<{ school_id: number; school_div_id: number; periods: Array<Record<string, unknown>> }>(
      `/api/v1/timetable?date=${TEST_DATE}`,
      { token: guardian.access_token },
    )
    expect(timetable.status).toBe(200)
    expect(timetable.body.school_id).toBe(1)
    expect(timetable.body.periods.length).toBeGreaterThanOrEqual(1)
  })

  test('cross-tenant isolation denies School 2 user reading or writing School 1 data', async () => {
    const s2Teacher = await login('teacher.s2@aya.example.test')

    const s1Classes = await api<ErrorBody>('/api/v1/schools/1/classes', {
      token: s2Teacher.access_token,
    })
    expectErrorEnvelope(s1Classes, 403, ['forbidden_school_access'])

    const s1AttRead = await api<ErrorBody>(`/api/v1/attendance?mode=daily&date=${TEST_DATE}&school_div_id=1`, {
      token: s2Teacher.access_token,
    })
    expectErrorEnvelope(s1AttRead, 403, ['forbidden_school_access'])

    const s1AttWrite = await api<ErrorBody>('/api/v1/attendance', {
      method: 'POST',
      token: s2Teacher.access_token,
      body: {
        mode: 'daily',
        date: TEST_DATE,
        school_div_id: 1,
        entries: [{ student_id: 1001, status: 'absent' }],
      },
    })
    expectErrorEnvelope(s1AttWrite, 403, ['forbidden_school_access'])

    const s1Timetable = await api<ErrorBody>(`/api/v1/timetable?date=${TEST_DATE}&school_div_id=1`, {
      token: s2Teacher.access_token,
    })
    expectErrorEnvelope(s1Timetable, 403, ['forbidden_school_access'])

    const s1Notice = await api<ErrorBody>('/api/v1/notices/1', {
      token: s2Teacher.access_token,
    })
    expect(s1Notice.status === 403 || s1Notice.status === 404).toBe(true)
  })

  test('logout revokes session token immediately', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const out = await api<{ logged_out: boolean }>('/api/v1/auth/logout', {
      method: 'POST',
      token: teacher.access_token,
    })
    expect(out.status).toBe(200)
    expect(out.body.logged_out).toBe(true)

    const afterLogout = await api<ErrorBody>('/api/v1/auth/me', {
      token: teacher.access_token,
    })
    expectErrorEnvelope(afterLogout, 401, ['session_revoked', 'unauthenticated'])
  })

  test('DMS folders, multipart upload, MIME validation, versioning, download headers, links & RBAC', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const guardian = await login('guardian.meera@aya.example.test')
    const student = await login('student.asha@aya.example.test')
    const s2Teacher = await login('teacher.s2@aya.example.test')

    // Guardian denied folder creation
    const gFolder = await api<ErrorBody>('/api/v1/dms/folders', {
      method: 'POST',
      token: guardian.access_token,
      body: { name: 'Blocked Folder' },
    })
    expectErrorEnvelope(gFolder, 403, ['forbidden_role'])

    // Teacher creates division folder
    const folderRes = await api<{ folder: { folder_id: number } }>('/api/v1/dms/folders', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        name: 'Conformance Worksheets',
        category: 'worksheet',
        visibility_scope: 'division',
        school_div_id: 1,
      },
    })
    expect(folderRes.status).toBe(201)
    const folderId = folderRes.body.folder.folder_id

    const foldersList = await api<{ folders: Array<{ folder_id: number }> }>('/api/v1/dms/folders', {
      token: teacher.access_token,
    })
    expect(foldersList.status).toBe(200)
    expect(foldersList.body.folders.some((f) => f.folder_id === folderId)).toBe(true)

    // Reject spoofed HTML payload claiming application/pdf
    const badForm = new FormData()
    badForm.set('title', 'Spoofed HTML')
    badForm.set('file', new Blob(['<!DOCTYPE html><html></html>'], { type: 'application/pdf' }), 'bad.pdf')
    const badUpload = await fetch(`${BASE_URL}/api/v1/dms/documents`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${teacher.access_token}` },
      body: badForm,
    })
    expect(badUpload.status).toBe(422)

    // Upload valid PDF v1
    const pdfBytes = '%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\n%%EOF\n'
    const upForm = new FormData()
    upForm.set('title', 'Conformance Fractions Sheet')
    upForm.set('category', 'worksheet')
    upForm.set('visibility_scope', 'division')
    upForm.set('folder_id', String(folderId))
    upForm.set('entity_type', 'division')
    upForm.set('entity_id', '1')
    upForm.set('file', new Blob([pdfBytes], { type: 'application/pdf' }), 'fractions.pdf')

    const upRes = await fetch(`${BASE_URL}/api/v1/dms/documents`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${teacher.access_token}` },
      body: upForm,
    })
    expect(upRes.status).toBe(201)
    const upBody = (await upRes.json()) as {
      document: { document_id: number; version_count: number; current_version: { version_id: number } }
    }
    const docId = upBody.document.document_id
    expect(upBody.document.version_count).toBe(1)

    // Upload v2
    const v2Form = new FormData()
    v2Form.set('file', new Blob(['Revision 2 notes\n'], { type: 'text/plain' }), 'notes-v2.txt')
    const v2Res = await fetch(`${BASE_URL}/api/v1/dms/documents/${docId}/versions`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${teacher.access_token}` },
      body: v2Form,
    })
    expect(v2Res.status).toBe(201)

    // Download v2 with security + CORS expose headers
    const dlRes = await fetch(`${BASE_URL}/api/v1/dms/documents/${docId}/download`, {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${guardian.access_token}`,
        Origin: 'https://app.aya.shamik.app',
      },
    })
    expect(dlRes.status).toBe(200)
    expect(dlRes.headers.get('x-content-type-options')).toBe('nosniff')
    expect(dlRes.headers.get('content-disposition') ?? '').toContain('attachment; filename="notes-v2.txt"')
    expect(dlRes.headers.get('etag')).toBeTruthy()
    expect((dlRes.headers.get('access-control-expose-headers') ?? '').toLowerCase()).toContain('content-disposition')

    // PATCH metadata + link to student 1001 + unlink
    const patchRes = await api<{ document: { title: string } }>(`/api/v1/dms/documents/${docId}`, {
      method: 'PATCH',
      token: teacher.access_token,
      body: { title: 'Conformance Fractions Sheet Rev 2' },
    })
    expect(patchRes.status).toBe(200)
    expect(patchRes.body.document.title).toBe('Conformance Fractions Sheet Rev 2')

    const linkRes = await api<{ link: { link_id: number } }>(`/api/v1/dms/documents/${docId}/links`, {
      method: 'POST',
      token: teacher.access_token,
      body: { entity_type: 'student', entity_id: 1001 },
    })
    expect(linkRes.status).toBe(201)
    const linkId = linkRes.body.link.link_id

    const unlinkRes = await api<{ deleted: boolean }>(`/api/v1/dms/documents/${docId}/links/${linkId}`, {
      method: 'DELETE',
      token: teacher.access_token,
    })
    expect(unlinkRes.status).toBe(200)
    expect(unlinkRes.body.deleted).toBe(true)

    // Cross-tenant isolation on DMS document
    const s2Doc = await api<ErrorBody>(`/api/v1/dms/documents/${docId}`, {
      token: s2Teacher.access_token,
    })
    expectErrorEnvelope(s2Doc, 403, ['forbidden_school_access'])

    // Student legacy compatibility (?include_legacy=true)
    const legacyList = await api<{ documents: Array<{ source: string; read_only: boolean }> }>(
      '/api/v1/dms/documents?include_legacy=true',
      { token: student.access_token },
    )
    expect(legacyList.status).toBe(200)
    expect(legacyList.body.documents.some((d) => d.source === 'legacy_student_document' && d.read_only)).toBe(true)

    // Soft-delete DMS document
    const delRes = await api<{ deleted: boolean }>(`/api/v1/dms/documents/${docId}`, {
      method: 'DELETE',
      token: teacher.access_token,
    })
    expect(delRes.status).toBe(200)
    expect(delRes.body.deleted).toBe(true)
  })

  test('Wave B public discovery, dashboard, ops, fees/cashflow, exams, feedback override, learning & settings', async () => {
    // Public non-PII endpoints
    const guestSchools = await api<{ guest_schools: Array<{ guest_school_id: number; title: string }> }>(
      '/api/v1/guest-schools',
    )
    expect(guestSchools.status).toBe(200)
    expect(guestSchools.body.guest_schools.length).toBeGreaterThanOrEqual(2)

    const guestResults = await api<{ results: Array<{ overall_percentage_average: number }> }>(
      '/api/v1/guest-schools/1/results',
    )
    expect(guestResults.status).toBe(200)
    expect(guestResults.body.results.length).toBeGreaterThanOrEqual(1)

    const admin = await login('admin.dev@aya.example.test')
    const adminSwitch = await api('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    expect(adminSwitch.status).toBe(200)
    const teacher = await login('teacher.kabir@aya.example.test')
    const guardian = await login('guardian.meera@aya.example.test')
    const student = await login('student.asha@aya.example.test')
    const principal = await login('principal.nair@aya.example.test')
    const s2Teacher = await login('teacher.s2@aya.example.test')

    // Dashboard & School Ops
    const dash = await api<{ school_id: number; kpis: Record<string, number> }>('/api/v1/dashboard', {
      token: teacher.access_token,
    })
    expect(dash.status).toBe(200)
    expect(dash.body.school_id).toBe(1)

    expect((await api('/api/v1/attendance/defaulters', { token: teacher.access_token })).status).toBe(200)
    expect((await api('/api/v1/attendance/employees', { token: teacher.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/attendance/employees', {
          method: 'POST',
          token: admin.access_token,
          body: { date: TEST_DATE, present: 2, absent: 0 },
        })
      ).status,
    ).toBeOneOf([200, 201])
    expect((await api('/api/v1/schools/1/structure', { token: teacher.access_token })).status).toBe(200)
    expect((await api('/api/v1/schools/1/users', { token: teacher.access_token })).status).toBe(200)
    expectErrorEnvelope(
      await api<ErrorBody>('/api/v1/schools/1/structure', { token: s2Teacher.access_token }),
      403,
      ['forbidden_school_access'],
    )

    // Fees, Cashflow, Salaries & Exams
    expect((await api('/api/v1/fees', { token: guardian.access_token })).status).toBe(200)
    expect((await api('/api/v1/fees/students', { token: guardian.access_token })).status).toBe(200)
    expectErrorEnvelope(
      await api<ErrorBody>('/api/v1/finances/cashflow', { token: guardian.access_token }),
      403,
      ['forbidden_role'],
    )
    const collect = await api<{ fee_student: { is_paid: boolean } }>('/api/v1/fees/collect', {
      method: 'POST',
      token: admin.access_token,
      body: { fee_student_id: 2, collected_method: 'upi', amount_paid: 6000, details: 'Conformance receipt' },
    })
    expect(collect.status).toBe(200)
    expect(collect.body.fee_student.is_paid).toBe(true)

    const cashflow = await api<{ summary: { total_income: number } }>('/api/v1/finances/cashflow', {
      token: admin.access_token,
    })
    expect(cashflow.status).toBe(200)
    expect(cashflow.body.summary.total_income).toBeGreaterThanOrEqual(12000)

    expect((await api('/api/v1/salaries', { token: teacher.access_token })).status).toBe(200)
    expect((await api('/api/v1/exams', { token: guardian.access_token })).status).toBe(200)
    expect((await api('/api/v1/exams/1/results', { token: guardian.access_token })).status).toBe(200)
    expectErrorEnvelope(
      await api<ErrorBody>('/api/v1/exams/1/results', { token: s2Teacher.access_token }),
      403,
      ['forbidden_school_access'],
    )
    expect((await api('/api/v1/exam-coach/goals', { token: guardian.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/exam-coach/goals', {
          method: 'POST',
          token: guardian.access_token,
          body: { subject_id: 1, target: 96, date_goal: '2027-03-01' },
        })
      ).status,
    ).toBe(201)

    // Feedback (guardian overrides student truth table) & Doubts
    expect((await api('/api/v1/feedback', { token: student.access_token })).status).toBe(200)
    const sFeedback = await api<{ vote_charac: string; effective_outcome: string }>('/api/v1/feedback', {
      method: 'POST',
      token: student.access_token,
      body: { feedback_id: 1, understood: true },
    })
    expect(sFeedback.status).toBe(201)
    expect(sFeedback.body.vote_charac).toBe('ca')
    expect(sFeedback.body.effective_outcome).toBe('yes')

    const gFeedback = await api<{ vote_charac: string; effective_outcome: string }>('/api/v1/feedback', {
      method: 'POST',
      token: guardian.access_token,
      body: { feedback_id: 1, understood: false, student_id: 1001 },
    })
    expect(gFeedback.status).toBe(201)
    expect(gFeedback.body.vote_charac).toBe('cb')
    expect(gFeedback.body.effective_outcome).toBe('no')

    expect((await api('/api/v1/feedback/1/doubts', { token: teacher.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/feedback/1/doubts', {
          method: 'POST',
          token: student.access_token,
          body: { title: 'Conformance Doubt', description: 'Quick check on fraction LCD.' },
        })
      ).status,
    ).toBe(201)

    // Learning endpoints
    const newAssign = await api<{ assignment: { assignment_id: number } }>('/api/v1/assignments', {
      method: 'POST',
      token: teacher.access_token,
      body: { school_div_id: 1, subject_id: 1, title: 'Conformance Set', description: 'Practice 1-5.' },
    })
    expect(newAssign.status).toBe(201)
    expect(
      (
        await api(`/api/v1/assignments/${newAssign.body.assignment.assignment_id}/submit`, {
          method: 'POST',
          token: student.access_token,
          body: { submission_link: 'https://aya.example.test/sub/1' },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/assignments', { token: student.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/sessions', {
          method: 'POST',
          token: teacher.access_token,
          body: { school_div_id: 1, subject_id: 1, title: 'Conformance Session', session_date: TEST_DATE },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/sessions', { token: student.access_token })).status).toBe(200)
    expect((await api('/api/v1/library', { token: student.access_token })).status).toBe(200)
    expect((await api('/api/v1/quizzes', { token: student.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/quizzes/1/attempt', {
          method: 'POST',
          token: student.access_token,
          body: { selected_option: 'a' },
        })
      ).status,
    ).toBe(200)
    expect(
      (
        await api('/api/v1/conversations', {
          method: 'POST',
          token: teacher.access_token,
          body: { title: 'Conformance Word Round' },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/conversations', { token: student.access_token })).status).toBe(200)
    expect((await api('/api/v1/review/flashcards', { token: student.access_token })).status).toBe(200)
    expect((await api('/api/v1/lesson-plans', { token: teacher.access_token })).status).toBe(200)
    expect((await api('/api/v1/achievements', { token: student.access_token })).status).toBe(200)

    // Campus Ops
    expect(
      (
        await api('/api/v1/holidays', {
          method: 'POST',
          token: principal.access_token,
          body: { title: 'Conformance Holiday', from_date: '2027-03-10', holiday_type: 'school' },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/holidays', { token: student.access_token })).status).toBe(200)

    const reqRes = await api<{ request: { request_principal_id: number } }>('/api/v1/requests', {
      method: 'POST',
      token: teacher.access_token,
      body: { title: 'Conformance Request', description: 'Approve lab materials.' },
    })
    expect(reqRes.status).toBe(201)
    const reqId = reqRes.body.request.request_principal_id
    expectErrorEnvelope(
      await api<ErrorBody>(`/api/v1/requests/${reqId}/decide`, {
        method: 'POST',
        token: s2Teacher.access_token,
        body: { approved: false },
      }),
      403,
      ['forbidden_role', 'forbidden_school_access'],
    )
    expect(
      (
        await api(`/api/v1/requests/${reqId}/decide`, {
          method: 'POST',
          token: principal.access_token,
          body: { approved: true },
        })
      ).status,
    ).toBe(200)
    expect((await api('/api/v1/requests', { token: teacher.access_token })).status).toBe(200)

    expect(
      (
        await api('/api/v1/leaves', {
          method: 'POST',
          token: guardian.access_token,
          body: { title: 'Family Travel', description: 'Two days leave.', start_date: '2027-02-01', end_date: '2027-02-02' },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/leaves', { token: guardian.access_token })).status).toBe(200)

    expect(
      (
        await api('/api/v1/enquiries', {
          method: 'POST',
          token: guardian.access_token,
          body: { title: 'Transport Timing', description: 'Morning pickup check.' },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/enquiries', { token: guardian.access_token })).status).toBe(200)

    expect((await api('/api/v1/medical-emergencies', { token: guardian.access_token })).status).toBe(200)
    expectErrorEnvelope(
      await api<ErrorBody>('/api/v1/medical-emergencies?student_id=99999', { token: guardian.access_token }),
      403,
      ['forbidden_child_link'],
    )

    expect(
      (
        await api('/api/v1/support-tickets', {
          method: 'POST',
          token: teacher.access_token,
          body: { title: 'Portal Question', description: 'Testing support ticket flow.' },
        })
      ).status,
    ).toBe(201)
    expect((await api('/api/v1/support-tickets', { token: teacher.access_token })).status).toBe(200)

    // Settings & Subscription
    expect((await api('/api/v1/settings', { token: guardian.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/settings', {
          method: 'PATCH',
          token: guardian.access_token,
          body: { setting_id: 1, is_on: false },
        })
      ).status,
    ).toBe(200)
    expectErrorEnvelope(
      await api<ErrorBody>('/api/v1/subscription', { token: student.access_token }),
      403,
      ['forbidden_role'],
    )
    expect((await api('/api/v1/subscription', { token: principal.access_token })).status).toBe(200)
  })

  test('Concurrency regression: parallel DMS links and employee attendance remain idempotent without 500 or duplicate rows', async () => {
    const admin = await login('admin.dev@aya.example.test')
    const adminSwitch = await api('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    expect(adminSwitch.status).toBe(200)
    const teacher = await login('teacher.kabir@aya.example.test')

    // 1. Parallel POST /api/v1/dms/documents/{id}/links must not raise 500 on duplicate key
    const fd = new FormData()
    fd.append('title', 'Concurrent Link Regression Probe')
    fd.append('file', new Blob(['Concurrent link regression text.\n'], { type: 'text/plain' }), 'conc-link.txt')
    const upRes = await fetch(`${BASE_URL}/api/v1/dms/documents`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${teacher.access_token}` },
      body: fd,
    })
    expect(upRes.status).toBe(201)
    const upJson = (await upRes.json()) as { document: { document_id: number } }
    const docId = upJson.document.document_id

    const linkResults = await Promise.all(
      Array.from({ length: 5 }, () =>
        api(`/api/v1/dms/documents/${docId}/links`, {
          method: 'POST',
          token: teacher.access_token,
          body: { entity_type: 'student', entity_id: 1001 },
        }),
      ),
    )
    expect(linkResults.every((r) => r.status === 200 || r.status === 201)).toBe(true)
    const docDetail = await api<{ document: { entity_links: Array<unknown> } }>(`/api/v1/dms/documents/${docId}`, {
      token: teacher.access_token,
    })
    expect(docDetail.status).toBe(200)
    expect(docDetail.body.document.entity_links.length).toBe(1)

    await api(`/api/v1/dms/documents/${docId}`, { method: 'DELETE', token: teacher.access_token })

    // 2. Parallel POST /api/v1/attendance/employees for same date must produce exactly 1 record
    const empDate = '2026-12-24'
    const empResults = await Promise.all(
      Array.from({ length: 5 }, () =>
        api('/api/v1/attendance/employees', {
          method: 'POST',
          token: admin.access_token,
          body: { date: empDate, present: 2, absent: 0 },
        }),
      ),
    )
    expect(empResults.every((r) => r.status === 200 || r.status === 201)).toBe(true)
    const empList = await api<{ records: Array<{ date: string }> }>(
      `/api/v1/attendance/employees?date=${empDate}`,
      { token: admin.access_token },
    )
    expect(empList.status).toBe(200)
    expect(empList.body.records.length).toBe(1)
  })

  test('Stage 1: All 11 role logins, sub_role & department_scope context switches, and OIDC sign-in', async () => {
    const roleAccounts: Array<[string, string, string, string | null]> = [
      ['junior.aarav@aya.example.test', 'junior_kids', 'junior_kids', null],
      ['student.asha@aya.example.test', 'student', 'student', null],
      ['guardian.meera@aya.example.test', 'guardian', 'guardian_type_a', null],
      ['teacher.kabir@aya.example.test', 'teacher', 'teacher_type_a', null],
      ['teacher.subject@aya.example.test', 'teacher', 'teacher_type_b', null],
      ['staff.registrar@aya.example.test', 'staff', 'staff_type_a', 'admissions_office'],
      ['staff.hr@aya.example.test', 'staff', 'staff_type_b', 'hr_confidential'],
      ['staff.accounts@aya.example.test', 'staff', 'staff_type_c', 'accounts_finance'],
      ['staff.transport@aya.example.test', 'staff', 'staff_type_d', 'operations_compliance'],
      ['principal.nair@aya.example.test', 'principal', 'principal', 'all'],
      ['trustee.kulkarni@aya.example.test', 'trustee', 'trustee', 'all'],
      ['alumni.sana@aya.example.test', 'ex_student', 'ex_student', null],
      ['guest.visitor@aya.example.test', 'guest', 'guest', null],
      ['founder.main@aya.example.test', 'main_admin', 'main_admin', 'all'],
    ]

    for (const [email, expectedRole, expectedSubRole, expectedDept] of roleAccounts) {
      const auth = await login(email)
      expect(auth.active_context.role).toBe(expectedRole)
      expect(auth.active_context.sub_role).toBe(expectedSubRole)
      expect(auth.active_context.department_scope).toBe(expectedDept)
    }

    const multiAdmin = await login('admin.dev@aya.example.test')
    expect(multiAdmin.active_context.role).toBeNull()
    const adminSw = await api<{
      active_context: { role: string; sub_role: string; department_scope: string }
    }>('/api/v1/context/switch', {
      method: 'POST',
      token: multiAdmin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    expect(adminSw.status).toBe(200)
    expect(adminSw.body.active_context.role).toBe('school_admin')
    expect(adminSw.body.active_context.sub_role).toBe('school_admin')
    expect(adminSw.body.active_context.department_scope).toBe('all')

    const mainAdmin = await login('founder.main@aya.example.test')
    const adminOverview = await api<{ schools: Array<Record<string, unknown>> }>('/api/v1/admin/schools', {
      token: mainAdmin.access_token,
    })
    expect(adminOverview.status).toBe(200)
    expect(adminOverview.body.schools.length).toBeGreaterThanOrEqual(2)

    const oidcRes = await api<{ active_context: { role: string } }>('/api/v1/auth/oidc', {
      method: 'POST',
      body: { id_token: 'aya_test_oidc:principal.nair@aya.example.test' },
    })
    expect(oidcRes.status).toBe(200)
    expect(oidcRes.body.active_context.role).toBe('principal')
  })

  test('Stage 1: 4-stage self-registration -> OTP (246810) -> Admin Approval Queue -> login', async () => {
    const regEmail = `conformance.reg.${Date.now()}@aya.example.test`
    const stage1 = await api<{
      registration_id: number
      challenge_id: number
      stage: string
    }>('/api/v1/auth/register', {
      method: 'POST',
      body: {
        name: 'Conformance Applicant',
        email: regEmail,
        password: DEMO_PASSWORD,
      },
    })
    expect(stage1.status).toBe(201)
    expect(stage1.body.stage).toBe('account_created')

    const stage2 = await api<{
      verified: boolean
      onboarding_token: string
      stage: string
    }>('/api/v1/auth/otp/verify', {
      method: 'POST',
      body: {
        registration_id: stage1.body.registration_id,
        challenge_id: stage1.body.challenge_id,
        otp: '246810',
      },
    })
    expect(stage2.status).toBe(200)
    expect(stage2.body.verified).toBe(true)

    const stage3 = await api<{ stage: string }>('/api/v1/auth/register/complete', {
      method: 'POST',
      body: {
        registration_id: stage1.body.registration_id,
        onboarding_token: stage2.body.onboarding_token,
        school_id: 1,
        requested_role: 'staff',
        requested_sub_role: 'staff_type_a',
      },
    })
    expect(stage3.status).toBe(200)
    expect(stage3.body.stage).toBe('school_role_selected')

    // Blocked until approved
    const premature = await api<ErrorBody>('/api/v1/auth/login', {
      method: 'POST',
      body: { identifier: regEmail, password: DEMO_PASSWORD },
    })
    expectErrorEnvelope(premature, 403, ['registration_pending_approval'])

    const principal = await login('principal.nair@aya.example.test')
    const queue = await api<{ registrations: Array<{ registration_id: number }> }>(
      '/api/v1/registrations?stage=school_role_selected',
      { token: principal.access_token },
    )
    expect(queue.status).toBe(200)
    expect(queue.body.registrations.some((r) => r.registration_id === stage1.body.registration_id)).toBe(true)

    const approve = await api<{ registration: { stage: string } }>(
      `/api/v1/registrations/${stage1.body.registration_id}/decide`,
      {
        method: 'POST',
        token: principal.access_token,
        body: { decision: 'approve', reviewer_notes: 'Approved in conformance suite' },
      },
    )
    expect(approve.status).toBe(200)
    expect(approve.body.registration.stage).toBe('approved')

    const onboarded = await login(regEmail)
    expect(onboarded.active_context.role).toBe('staff')
    expect(onboarded.active_context.sub_role).toBe('staff_type_a')
    expect(onboarded.active_context.department_scope).toBe('admissions_office')
  })

  test('Stage 1: DMS 2.0 department RBAC, trustee audit, custody, Dak dispatch, 1-click TC PDF (ORIGINAL -> DUPLICATE COPY), public QR verify & expiry radar', async () => {
    const staffA = await login('staff.registrar@aya.example.test')
    const staffB = await login('staff.hr@aya.example.test')
    const staffD = await login('staff.transport@aya.example.test')
    const trustee = await login('trustee.kulkarni@aya.example.test')
    const principal = await login('principal.nair@aya.example.test')

    // 1. Department RBAC isolation
    const staffADeniedHr = await api<ErrorBody>('/api/v1/dms/folders', {
      method: 'POST',
      token: staffA.access_token,
      body: { name: 'Forbidden HR Folder', visibility_scope: 'hr_confidential' },
    })
    expectErrorEnvelope(staffADeniedHr, 403, ['forbidden_department_scope'])

    const staffADeniedFin = await api<ErrorBody>('/api/v1/dms/folders', {
      method: 'POST',
      token: staffA.access_token,
      body: { name: 'Forbidden Finance Folder', visibility_scope: 'accounts_finance' },
    })
    expectErrorEnvelope(staffADeniedFin, 403, ['forbidden_department_scope'])

    const staffBDeniedFin = await api<ErrorBody>('/api/v1/dms/folders', {
      method: 'POST',
      token: staffB.access_token,
      body: { name: 'Forbidden Finance Folder', visibility_scope: 'accounts_finance' },
    })
    expectErrorEnvelope(staffBDeniedFin, 403, ['forbidden_department_scope'])

    // Staff B uploads an HR confidential file
    const pdfBytes = '%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\ntrailer\n<<>>\n%%EOF\n'
    const hrForm = new FormData()
    hrForm.append('title', 'Conformance HR Confidential Dossier')
    hrForm.append('visibility_scope', 'hr_confidential')
    hrForm.append('folder_id', '12')
    hrForm.append('file', new Blob([pdfBytes], { type: 'application/pdf' }), 'hr-dossier.pdf')
    const hrUp = await fetch(`${BASE_URL}/api/v1/dms/documents`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${staffB.access_token}` },
      body: hrForm,
    })
    expect(hrUp.status).toBe(201)
    const hrDocId = ((await hrUp.json()) as { document: { document_id: number } }).document.document_id

    expectErrorEnvelope(
      await api<ErrorBody>(`/api/v1/dms/documents/${hrDocId}`, { token: staffA.access_token }),
      403,
      ['forbidden_department_scope'],
    )

    // Trustee read-audit allowed and recorded in audit_logs; destructive delete denied
    const trusteeView = await api<{
      document: { audit_logs: Array<{ actor_role: string; action: string }> }
    }>(`/api/v1/dms/documents/${hrDocId}`, { token: trustee.access_token })
    expect(trusteeView.status).toBe(200)
    expect(
      trusteeView.body.document.audit_logs.some((l) => l.actor_role === 'trustee' && l.action === 'view'),
    ).toBe(true)

    expectErrorEnvelope(
      await api<ErrorBody>(`/api/v1/dms/documents/${hrDocId}`, {
        method: 'DELETE',
        token: trustee.access_token,
      }),
      403,
      ['forbidden_role'],
    )

    // 2. Physical Custody & Sequential Dak Dispatch Register
    const custody = await api<{ custody: { custody_id: number; vault_rack_code: string } }>('/api/v1/dms/custody', {
      method: 'POST',
      token: staffA.access_token,
      body: {
        owner_entity_type: 'student',
        owner_entity_id: 1001,
        item_title: 'Original Migration Certificate',
        vault_rack_code: 'ADM-R1-B9',
      },
    })
    expect(custody.status).toBe(201)
    const custodyReturn = await api<{ custody: { custody_status: string } }>(
      `/api/v1/dms/custody/${custody.body.custody.custody_id}`,
      {
        method: 'PATCH',
        token: staffA.access_token,
        body: { custody_status: 'returned', returned_to_name: 'Meera Patel' },
      },
    )
    expect(custodyReturn.status).toBe(200)
    expect(custodyReturn.body.custody.custody_status).toBe('returned')

    const dakIn = await api<{ dispatch: { serial_code: string } }>('/api/v1/dms/dispatch', {
      method: 'POST',
      token: staffA.access_token,
      body: {
        direction: 'inward',
        academic_year: '2026-27',
        category: 'board_circular',
        subject: 'Board Exam Schedule Circular',
        counterparty_name: 'State Education Board',
      },
    })
    expect(dakIn.status).toBe(201)
    expect(dakIn.body.dispatch.serial_code.startsWith('AYA/2026-27/IN/')).toBe(true)

    // 3. 1-Click Transfer Certificate PDF Generation (1st = ORIGINAL, 2nd = DUPLICATE COPY #2) + Public QR Verify
    const tc1 = await api<{
      generated_record: {
        issuance_number: number
        is_duplicate_copy: boolean
        copy_label: string
        verification_token: string
        document_id: number
      }
    }>('/api/v1/dms/generate', {
      method: 'POST',
      token: principal.access_token,
      body: {
        template_type: 'transfer_certificate',
        target_entity_type: 'student',
        target_entity_id: 1002,
        academic_year: '2026-27',
      },
    })
    expect(tc1.status).toBe(201)
    expect(tc1.body.generated_record.issuance_number).toBe(1)
    expect(tc1.body.generated_record.is_duplicate_copy).toBe(false)
    expect(tc1.body.generated_record.copy_label).toBe('ORIGINAL')

    const tc1PdfRes = await fetch(
      `${BASE_URL}/api/v1/dms/documents/${tc1.body.generated_record.document_id}/preview`,
      { headers: { Authorization: `Bearer ${principal.access_token}` } },
    )
    expect(tc1PdfRes.status).toBe(200)
    expect(tc1PdfRes.headers.get('content-disposition') ?? '').toContain('inline')
    const tc1PdfText = await tc1PdfRes.text()
    expect(tc1PdfText.startsWith('%PDF-1.4')).toBe(true)
    expect(tc1PdfText).toContain('ORIGINAL')

    const tc2 = await api<{
      generated_record: {
        issuance_number: number
        is_duplicate_copy: boolean
        copy_label: string
        verification_token: string
        document_id: number
      }
    }>('/api/v1/dms/generate', {
      method: 'POST',
      token: principal.access_token,
      body: {
        template_type: 'transfer_certificate',
        target_entity_type: 'student',
        target_entity_id: 1002,
        academic_year: '2026-27',
      },
    })
    expect(tc2.status).toBe(201)
    expect(tc2.body.generated_record.issuance_number).toBe(2)
    expect(tc2.body.generated_record.is_duplicate_copy).toBe(true)
    expect(tc2.body.generated_record.copy_label).toBe('DUPLICATE COPY #2')

    const pubVerify = await api<{
      valid: boolean
      is_duplicate_copy: boolean
      copy_status: string
      template_type: string
    }>(`/api/v1/dms/verify/${tc2.body.generated_record.verification_token}`)
    expect(pubVerify.status).toBe(200)
    expect(pubVerify.body.valid).toBe(true)
    expect(pubVerify.body.template_type).toBe('transfer_certificate')
    expect(pubVerify.body.is_duplicate_copy).toBe(true)
    expect(pubVerify.body.copy_status).toBe('DUPLICATE COPY #2')

    // 4. Compliance Expiry Radar (30/14/7-day buckets)
    const radar = await api<{
      counts: { critical_7d: number; warning_14d: number; upcoming_30d: number }
      documents: Array<{ visibility_scope: string }>
    }>('/api/v1/dms/expiring?within_days=30', { token: principal.access_token })
    expect(radar.status).toBe(200)
    expect(radar.body.counts.critical_7d).toBeGreaterThanOrEqual(1)
    expect(radar.body.counts.warning_14d).toBeGreaterThanOrEqual(1)
    expect(radar.body.counts.upcoming_30d).toBeGreaterThanOrEqual(2)

    const radarTransport = await api<{ documents: Array<{ visibility_scope: string }> }>(
      '/api/v1/dms/expiring?within_days=30',
      { token: staffD.access_token },
    )
    expect(radarTransport.status).toBe(200)
    expect(radarTransport.body.documents.every((d) => d.visibility_scope !== 'hr_confidential')).toBe(true)

    // Clean up temporary HR document
    await api(`/api/v1/dms/documents/${hrDocId}`, { method: 'DELETE', token: principal.access_token })
  })

  test('Stage 1: Curriculum 7-level CRUD, School Structure CRUD, Users CRUD, Timetable CRUD & 6-mode Attendance', async () => {
    const admin = await login('admin.dev@aya.example.test')
    await api('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    const teacher = await login('teacher.kabir@aya.example.test')

    // Curriculum 7-level tree & CRUD
    const tree = await api<{ streams: Array<Record<string, unknown>> }>('/api/v1/curriculum/tree', {
      token: admin.access_token,
    })
    expect(tree.status).toBe(200)
    expect(tree.body.streams.length).toBeGreaterThanOrEqual(1)

    const createdChap = await api<{ item: { id: number } }>('/api/v1/curriculum/chapters', {
      method: 'POST',
      token: teacher.access_token,
      body: { subject_id: 1, title: 'Conformance Geometry Chapter', position: 4 },
    })
    expect(createdChap.status).toBe(201)
    const chapId = createdChap.body.item.id
    expect(
      (
        await api(`/api/v1/curriculum/chapters/${chapId}`, {
          method: 'PATCH',
          token: teacher.access_token,
          body: { title: 'Conformance Geometry Updated' },
        })
      ).status,
    ).toBe(200)
    expect(
      (await api(`/api/v1/curriculum/chapters/${chapId}`, { method: 'DELETE', token: admin.access_token })).status,
    ).toBe(200)

    // School Structure CRUD
    const cls = await api<{ class: { school_class_id: number } }>('/api/v1/schools/1/classes', {
      method: 'POST',
      token: admin.access_token,
      body: { course_year_id: 1, title: 'Conformance Class 8', abbreviation: 'C8' },
    })
    expect(cls.status).toBe(201)
    const clsId = cls.body.class.school_class_id

    const div = await api<{ division: { school_div_id: number } }>('/api/v1/schools/1/divisions', {
      method: 'POST',
      token: admin.access_token,
      body: { school_class_id: clsId, title: '8-A', abbreviation: 'A' },
    })
    expect(div.status).toBe(201)
    const divId = div.body.division.school_div_id

    const room = await api<{ classroom: { class_room_location_id: number } }>('/api/v1/schools/1/classrooms', {
      method: 'POST',
      token: admin.access_token,
      body: { title: 'Room 404', abbreviation: 'R404', school_div_id: divId },
    })
    expect(room.status).toBe(201)

    const alloc = await api<{ allocation: { allocation_id: number } }>('/api/v1/schools/1/allocations', {
      method: 'POST',
      token: admin.access_token,
      body: { allocation_type: 'subject', teacher_id: 3001, subject_id: 1, school_div_id: divId },
    })
    expect(alloc.status).toBe(201)

    await api(`/api/v1/schools/1/allocations/${alloc.body.allocation.allocation_id}?allocation_type=subject`, {
      method: 'DELETE',
      token: admin.access_token,
    })
    await api(`/api/v1/schools/1/classrooms/${room.body.classroom.class_room_location_id}`, {
      method: 'DELETE',
      token: admin.access_token,
    })
    await api(`/api/v1/schools/1/divisions/${divId}`, { method: 'DELETE', token: admin.access_token })
    await api(`/api/v1/schools/1/classes/${clsId}`, { method: 'DELETE', token: admin.access_token })

    // Users CRUD + Block/Unblock
    const staffUser = await api<{ user: { prime_id: number } }>('/api/v1/schools/1/users', {
      method: 'POST',
      token: admin.access_token,
      body: {
        name: 'Conformance Staff User',
        email: `conf.staff.${Date.now()}@aya.example.test`,
        password: DEMO_PASSWORD,
        role: 'staff',
        sub_role: 'staff_type_d',
      },
    })
    expect(staffUser.status).toBe(201)
    expect(
      (
        await api(`/api/v1/schools/1/users/${staffUser.body.user.prime_id}`, {
          method: 'PATCH',
          token: admin.access_token,
          body: { user_blocked: true },
        })
      ).status,
    ).toBe(200)

    // Timetable Daily + Template CRUD
    const tpl = await api<{ template: { timetable_template_id: number } }>('/api/v1/timetable/templates', {
      method: 'POST',
      token: admin.access_token,
      body: {
        school_div_id: 1,
        day_number: 6,
        start_time: '09:00:00',
        end_time: '09:45:00',
        subject_id: 1,
        teacher_id: 3001,
      },
    })
    expect(tpl.status).toBe(201)
    expect(
      (
        await api(`/api/v1/timetable/templates/${tpl.body.template.timetable_template_id}`, {
          method: 'DELETE',
          token: admin.access_token,
        })
      ).status,
    ).toBe(200)

    const dailySlot = await api<{ period: { timetable_daily_id: number } }>('/api/v1/timetable', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        school_div_id: 1,
        date: '2026-12-30',
        period_number: 5,
        start_time: '14:00:00',
        end_time: '14:45:00',
        subject_id: 1,
        teacher_id: 3001,
      },
    })
    expect(dailySlot.status).toBe(201)
    expect(
      (
        await api(`/api/v1/timetable/${dailySlot.body.period.timetable_daily_id}`, {
          method: 'DELETE',
          token: teacher.access_token,
        })
      ).status,
    ).toBe(200)

    // 6-Mode Attendance (quick_fill wand + absentees + hourly employee attendance)
    const wand = await api<{ present: number; absent: number }>('/api/v1/attendance', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        mode: 'daily',
        date: '2026-12-30',
        school_div_id: 1,
        quick_fill: 'all_present',
        exception_student_ids: [1002],
      },
    })
    expect([200, 201]).toContain(wand.status)
    expect(wand.body.absent).toBe(1)

    const absMode = await api<{ records: Array<{ student_id: number }> }>(
      '/api/v1/attendance?mode=absentees&date=2026-12-30&school_div_id=1',
      { token: teacher.access_token },
    )
    expect(absMode.status).toBe(200)
    expect(absMode.body.records.map((r) => r.student_id)).toEqual([1002])

    const empHourly = await api('/api/v1/attendance/employees', {
      method: 'POST',
      token: admin.access_token,
      body: { mode: 'hourly', date: '2026-12-30', quick_fill: 'all_present' },
    })
    expect([200, 201]).toContain(empHourly.status)
  })
})

describe('Stage 2 Interactive Learning, LiveKit Classrooms, 3-Tier Exams, PDF Paper Builder, Red-Pen Grader & 360 Evaluations (S2.1..S2.10)', () => {
  test('S2.1..S2.5: Quiz deck gameplay (hidden answers before attempt + leaderboard), Video Lecture Pop-Quizzes, Flashcard favorites, Conversation Game turns, and Junior Kids Library CMS', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const student = await login('student.asha@aya.example.test')
    const junior = await login('junior.aarav@aya.example.test')

    // S2.1 Quiz Deck CRUD + hidden answers before attempt + attempt breakdown + leaderboard
    const createdQuiz = await api<{
      quiz: {
        quiz_id: number
        questions: Array<{ quiz_question_id: number; correct_choice?: string }>
      }
    }>('/api/v1/quizzes', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        subject_id: 1,
        chapter_id: 1,
        school_div_id: 1,
        title: 'Conformance Stage 2 Fractions Quiz',
        time_limit_seconds: 90,
        questions: [
          {
            question: 'What is 2/3 + 1/6?',
            time_limit_seconds: 30,
            points: 10,
            options: { a: '3/9', b: '5/6', c: '3/6', d: '1/2' },
            correct_choice: 'b',
            explanation: '2/3 = 4/6, and 4/6 + 1/6 = 5/6.',
          },
          {
            question: 'Simplify 12/16.',
            time_limit_seconds: 30,
            points: 10,
            options: { a: '3/4', b: '2/3', c: '6/8', d: '4/5' },
            correct_choice: 'a',
            explanation: 'Divide numerator and denominator by 4 to get 3/4.',
          },
        ],
      },
    })
    expect(createdQuiz.status).toBe(201)
    const quizId = createdQuiz.body.quiz.quiz_id

    const studentPlayable = await api<{
      quiz: {
        questions: Array<{ quiz_question_id: number; correct_choice?: string; explanation?: string }>
      }
    }>(`/api/v1/quizzes/${quizId}`, { token: student.access_token })
    expect(studentPlayable.status).toBe(200)
    expect(studentPlayable.body.quiz.questions).toHaveLength(2)
    for (const q of studentPlayable.body.quiz.questions) {
      expect(q.correct_choice).toBeUndefined()
      expect(q.explanation).toBeUndefined()
    }

    const q1 = studentPlayable.body.quiz.questions[0].quiz_question_id
    const q2 = studentPlayable.body.quiz.questions[1].quiz_question_id

    const attempt = await api<{
      score_points: number
      max_points: number
      correct_count: number
      percentage: number
      breakdown: Array<{ is_correct: boolean; correct_choice: string; explanation: string }>
    }>(`/api/v1/quizzes/${quizId}/attempt`, {
      method: 'POST',
      token: student.access_token,
      body: {
        duration_seconds: 22,
        answers: [
          { question_id: q1, selected_choice: 'b' },
          { question_id: q2, selected_choice: 'a' },
        ],
      },
    })
    expect(attempt.status).toBe(200)
    expect(attempt.body.score_points).toBe(20)
    expect(attempt.body.max_points).toBe(20)
    expect(attempt.body.percentage).toBe(100)
    expect(attempt.body.breakdown[0].correct_choice).toBe('b')
    expect(attempt.body.breakdown[0].explanation).toContain('5/6')

    const quizLb = await api<{ leaderboard: Array<{ prime_id: number; points: number }> }>(
      '/api/v1/quizzes/leaderboard?subject_id=1',
      { token: student.access_token },
    )
    expect(quizLb.status).toBe(200)
    expect(quizLb.body.leaderboard.some((e) => e.prime_id === 101 && e.points >= 20)).toBe(true)

    expect(
      (await api(`/api/v1/quizzes/${quizId}`, { method: 'DELETE', token: teacher.access_token })).status,
    ).toBe(200)

    // S2.2 Video Lecture + Timestamped Pop-Quiz Checkpoint & Leaderboard
    const vlCreated = await api<{
      video_lecture: {
        video_lecture_id: number
        pop_quizzes: Array<{ pop_quiz_id: number; checkpoint_seconds: number }>
      }
    }>('/api/v1/video-lectures', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        subject_id: 1,
        chapter_id: 1,
        school_div_id: 1,
        title: 'Conformance Video Lecture — Comparing Fractions',
        youtube_video_id: 'M7lc1UVf-VE',
        duration_seconds: 360,
        pop_quizzes: [
          {
            checkpoint_seconds: 120,
            question: 'Which is greater: 3/4 or 2/3?',
            options: { a: '3/4', b: '2/3', c: 'Equal', d: 'Cannot compare' },
            correct_option: 'a',
            points: 10,
          },
        ],
      },
    })
    expect(vlCreated.status).toBe(201)
    const vlId = vlCreated.body.video_lecture.video_lecture_id
    const popId = vlCreated.body.video_lecture.pop_quizzes[0].pop_quiz_id

    const stuLecture = await api<{
      video_lecture: { pop_quizzes: Array<{ correct_option?: string }> }
    }>(`/api/v1/video-lectures/${vlId}`, { token: student.access_token })
    expect(stuLecture.status).toBe(200)
    expect(stuLecture.body.video_lecture.pop_quizzes[0].correct_option).toBeUndefined()

    const popAttempt = await api<{ is_correct: boolean; points_awarded: number }>(
      `/api/v1/video-lectures/${vlId}/pop-quiz-attempt`,
      {
        method: 'POST',
        token: student.access_token,
        body: { pop_quiz_id: popId, selected_option: 'a' },
      },
    )
    expect(popAttempt.status).toBe(200)
    expect(popAttempt.body.is_correct).toBe(true)
    expect(popAttempt.body.points_awarded).toBe(10)

    const vlLb = await api<{ leaderboard: Array<Record<string, unknown>> }>(
      `/api/v1/video-lectures/leaderboard?video_lecture_id=${vlId}`,
      { token: student.access_token },
    )
    expect(vlLb.status).toBe(200)
    expect(vlLb.body.leaderboard.length).toBeGreaterThan(0)

    expect(
      (await api(`/api/v1/video-lectures/${vlId}`, { method: 'DELETE', token: teacher.access_token })).status,
    ).toBe(200)

    // S2.3 Flashcard CRUD & Favorite Toggle
    const fc = await api<{ flashcard: { review_id: number } }>('/api/v1/review/flashcards', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        subject_id: 1,
        chapter_id: 1,
        front_text: 'Define Improper Fraction',
        back_text: 'A fraction whose numerator is greater than or equal to its denominator.',
        hint: 'Example: 7/4',
      },
    })
    expect(fc.status).toBe(201)
    const reviewId = fc.body.flashcard.review_id

    const fav = await api<{ is_favorite: boolean }>(`/api/v1/review/flashcards/${reviewId}/favorite`, {
      method: 'POST',
      token: student.access_token,
      body: {},
    })
    expect(fav.status).toBe(200)
    expect(fav.body.is_favorite).toBe(true)

    const favOnly = await api<{ flashcards: Array<{ review_id: number }> }>(
      '/api/v1/review/flashcards?favorites_only=true',
      { token: student.access_token },
    )
    expect(favOnly.status).toBe(200)
    expect(favOnly.body.flashcards.some((c) => c.review_id === reviewId)).toBe(true)

    expect(
      (await api(`/api/v1/review/flashcards/${reviewId}`, { method: 'DELETE', token: teacher.access_token })).status,
    ).toBe(200)

    // S2.4 Conversation Game Prompt Bank, Turn Play & Leaderboard
    const cq = await api('/api/v1/conversations/questions', {
      method: 'POST',
      token: teacher.access_token,
      body: { word: 'Equivalence', hint: 'Equal in value or meaning', subject_id: 1, chapter_id: 1 },
    })
    expect(cq.status).toBe(201)

    const game = await api<{ game: { active_turn: { word: string } } }>('/api/v1/conversations/1', {
      token: student.access_token,
    })
    expect(game.status).toBe(200)
    const activeWord = game.body.game.active_turn.word

    const played = await api<{ turn_result: { points_awarded: number } }>('/api/v1/conversations/1/turn', {
      method: 'POST',
      token: student.access_token,
      body: { response_text: `Our group demonstrated ${activeWord} on the fraction wall.` },
    })
    expect(played.status).toBe(200)
    expect(played.body.turn_result.points_awarded).toBe(15)

    const convLb = await api<{ leaderboard: Array<Record<string, unknown>> }>('/api/v1/conversations/leaderboard', {
      token: student.access_token,
    })
    expect(convLb.status).toBe(200)
    expect(convLb.body.leaderboard.length).toBeGreaterThan(0)

    // S2.5 4-Tab Digital Library CMS + Junior Kids OS kid_friendly filter
    const libSenior = await api<{ item: { item_id: number } }>('/api/v1/library', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        type: 'book',
        title: 'Advanced Olympiad Combinatorics',
        url: 'https://aya.example.test/books/combinatorics.pdf',
        kid_friendly: false,
      },
    })
    expect(libSenior.status).toBe(201)

    const juniorLib = await api<{ items: Array<{ kid_friendly: boolean }> }>('/api/v1/library?kid_friendly=false', {
      token: junior.access_token,
    })
    expect(juniorLib.status).toBe(200)
    expect(juniorLib.body.items.every((i) => i.kid_friendly === true)).toBe(true)

    expect(
      (
        await api(`/api/v1/library/${libSenior.body.item.item_id}?type=book`, {
          method: 'DELETE',
          token: teacher.access_token,
        })
      ).status,
    ).toBe(200)
  })

  test('S2.6..S2.10: LiveKit HS256 JWT + session chat child-safety, Multi-page Lesson Plans, 3-Tier Exams, Question/Solution `%PDF-1.4` export, Red-Pen Answer-Sheet Grader, Assignment/Smile Feedback, and 360 Evaluations', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const student = await login('student.asha@aya.example.test')
    const guardian = await login('guardian.meera@aya.example.test')
    const principal = await login('principal.nair@aya.example.test')
    const hr = await login('staff.hr@aya.example.test')

    // S2.6 LiveKit HS256 JWT (teacher roomAdmin=true vs student roomAdmin=false)
    const teacherLk = await api<{
      token: string
      grants: { roomJoin: boolean; roomAdmin: boolean }
    }>('/api/v1/sessions/1/livekit-token', { method: 'POST', token: teacher.access_token })
    expect(teacherLk.status).toBe(200)
    expect(teacherLk.body.token.split('.')).toHaveLength(3)
    expect(teacherLk.body.grants.roomJoin).toBe(true)
    expect(teacherLk.body.grants.roomAdmin).toBe(true)

    const studentLk = await api<{ grants: { roomAdmin: boolean } }>('/api/v1/sessions/1/livekit-token', {
      method: 'POST',
      token: student.access_token,
    })
    expect(studentLk.status).toBe(200)
    expect(studentLk.body.grants.roomAdmin).toBe(false)

    // Session chat child-safety toggle
    await api('/api/v1/sessions/3', {
      method: 'PATCH',
      token: teacher.access_token,
      body: { chat_active: false },
    })
    const chatDenied = await api<ErrorBody>('/api/v1/sessions/3/messages', {
      method: 'POST',
      token: student.access_token,
      body: { message: 'Testing disabled chat guard' },
    })
    expect(chatDenied.status).toBe(403)
    expect(chatDenied.body.error.code).toBe('session_chat_disabled')

    await api('/api/v1/sessions/3', {
      method: 'PATCH',
      token: teacher.access_token,
      body: { chat_active: true, is_live: true },
    })
    const chatAllowed = await api('/api/v1/sessions/3/messages', {
      method: 'POST',
      token: student.access_token,
      body: { message: 'Hello live classroom!' },
    })
    expect(chatAllowed.status).toBe(201)

    // Multi-Page Lesson Planner CRUD
    const lp = await api<{ lesson_plan: { lesson_plan_id: number } }>('/api/v1/lesson-plans', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        subject_id: 1,
        chapter_id: 1,
        title: 'Conformance Multi-Page Lesson Plan',
        pages: [{ page_number: 1, page_title: 'Warmup', text: 'Number-line estimation.' }],
      },
    })
    expect(lp.status).toBe(201)
    const lpId = lp.body.lesson_plan.lesson_plan_id
    const lpPage2 = await api<{ lesson_plan: { pages: Array<{ lesson_plan_page_id: number }> } }>(
      `/api/v1/lesson-plans/${lpId}/pages`,
      {
        method: 'POST',
        token: teacher.access_token,
        body: { page_number: 2, page_title: 'Exit Ticket', text: 'Solve 2 word problems.' },
      },
    )
    expect(lpPage2.status).toBe(201)
    expect(lpPage2.body.lesson_plan.pages).toHaveLength(2)
    expect(
      (await api(`/api/v1/lesson-plans/${lpId}`, { method: 'DELETE', token: teacher.access_token })).status,
    ).toBe(200)

    // S2.7 3-Tier Exam CRUD + Question Bank + Question Paper `%PDF-1.4` Export into DMS
    const unitExam = await api<{ exam: { exam_id: number } }>('/api/v1/exams', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        tier: 'unit',
        school_div_id: 1,
        subject_id: 1,
        title: 'Conformance Unit Test — Ratios',
        max_score: 40,
        passing_score: 16,
      },
    })
    expect(unitExam.status).toBe(201)
    const unitExamId = unitExam.body.exam.exam_id

    const termExam = await api<{ exam_main: { exam_main_id: number } }>('/api/v1/exams', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        tier: 'term',
        school_div_id: 1,
        title: 'Conformance Term 2 Assessment',
        max_score: 100,
        passing_score: 40,
        linked_exam_ids: [unitExamId],
      },
    })
    expect(termExam.status).toBe(201)

    const pracExam = await api<{ exam_practice: { exam_practice_id: number } }>('/api/v1/exams', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        tier: 'practice',
        school_div_id: 1,
        subject_id: 1,
        title: 'Conformance Practice Paper',
        max_marks: 20,
        passing_marks: 8,
        chapter_ids: [1],
      },
    })
    expect(pracExam.status).toBe(201)

    const qbItem = await api<{ question: { question_bank_id: number } }>('/api/v1/question-bank', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        subject_id: 1,
        chapter_id: 1,
        is_multiple_choice: true,
        difficulty: 2,
        marks: 4,
        question_text: 'Express 0.75 as a simplified fraction.',
        options: { a: '7/5', b: '3/4', c: '75/10', d: '1/4' },
        correct_choice: 'b',
        answer_text: '0.75 = 75/100 = 3/4.',
      },
    })
    expect(qbItem.status).toBe(201)

    const paper = await api<{ question_paper: { question_paper_id: number } }>('/api/v1/question-papers', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        exam_id: unitExamId,
        subject_id: 1,
        title: 'Conformance Ratios Paper',
        duration_minutes: 40,
        sections: [
          {
            number: 1,
            title: 'Section A',
            has_multiple_choice: true,
            questions: [{ question_bank_id: qbItem.body.question.question_bank_id, marks: 4 }],
          },
        ],
      },
    })
    expect(paper.status).toBe(201)
    const paperId = paper.body.question_paper.question_paper_id

    const exportedPdf = await api<{
      question_paper_document: { document_id: number; visibility_scope: string }
      solution_paper_document: { document_id: number; visibility_scope: string }
    }>(`/api/v1/question-papers/${paperId}/export-pdf`, {
      method: 'POST',
      token: teacher.access_token,
      body: {},
    })
    expect(exportedPdf.status).toBe(201)
    expect(exportedPdf.body.question_paper_document.visibility_scope).toBe('class')
    expect(exportedPdf.body.solution_paper_document.visibility_scope).toBe('exam_confidential')

    // Verify raw `%PDF-1.4` bytes & DMS confidentiality RBAC
    const stuQPdfRes = await fetch(
      `${BASE_URL}/api/v1/dms/documents/${exportedPdf.body.question_paper_document.document_id}/preview`,
      { headers: { Authorization: `Bearer ${student.access_token}` } },
    )
    expect(stuQPdfRes.status).toBe(200)
    expect((await stuQPdfRes.text()).startsWith('%PDF-1.4')).toBe(true)

    const stuSolPdfRes = await fetch(
      `${BASE_URL}/api/v1/dms/documents/${exportedPdf.body.solution_paper_document.document_id}/preview`,
      { headers: { Authorization: `Bearer ${student.access_token}` } },
    )
    expect(stuSolPdfRes.status).toBe(403)

    // S2.8 Handwritten Answer-Sheet Submission & Red-Pen Canvas Grader
    const submittedSheet = await api<{ submission: { submission_id: number } }>(
      `/api/v1/exams/${unitExamId}/submissions`,
      {
        method: 'POST',
        token: student.access_token,
        body: { document_ids: [20] },
      },
    )
    expect(submittedSheet.status).toBe(201)

    const redPenPng =
      'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=='
    const gradedSheet = await api<{
      submission: { status: string; annotated_document_id: number; marks_obtained: number }
      exam_result: { obtained_score: number }
    }>(`/api/v1/exams/${unitExamId}/submissions/${submittedSheet.body.submission.submission_id}/grade`, {
      method: 'POST',
      token: teacher.access_token,
      body: {
        marks_obtained: 38,
        max_marks: 40,
        teacher_remarks: 'Excellent working shown!',
        annotations_json: {
          strokes: [{ tool: 'red_pen', color: '#D32F2F', width: 3, points: [[12, 20], [50, 60]] }],
          stamps: [{ text: '+4 Correct', x: 75, y: 40 }],
        },
        annotated_png_base64: redPenPng,
      },
    })
    expect(gradedSheet.status).toBe(200)
    expect(gradedSheet.body.submission.status).toBe('graded')
    expect(gradedSheet.body.submission.annotated_document_id).toBeGreaterThan(0)
    expect(gradedSheet.body.exam_result.obtained_score).toBe(38)

    const examResCheck = await api<{ results: Array<{ student_id: number; obtained_score: number }> }>(
      `/api/v1/exams/${unitExamId}/results`,
      { token: student.access_token },
    )
    expect(examResCheck.status).toBe(200)
    expect(examResCheck.body.results[0].obtained_score).toBe(38)

    // S2.9 Assignment Grading + 5-Level Smile-Rating Feedback + Doubt Resolution
    const gradedAsg = await api<{ submission: { grade: number; grade_label: string; checked_by_teacher: boolean } }>(
      '/api/v1/assignments/1/submissions/2/grade',
      {
        method: 'POST',
        token: teacher.access_token,
        body: { marks_obtained: 90, max_marks: 100, grade_label: 'A+', teacher_feedback: 'Clean fraction models.' },
      },
    )
    expect(gradedAsg.status).toBe(200)
    expect(gradedAsg.body.submission.grade).toBe(90)
    expect(gradedAsg.body.submission.checked_by_teacher).toBe(true)

    const smileVote = await api<{
      smile_rating: number
      effective_outcome: string
      results: { avg_smile_rating: number }
    }>('/api/v1/feedback', {
      method: 'POST',
      token: guardian.access_token,
      body: { feedback_id: 3, smile_rating: 4, student_id: 1001 },
    })
    expect(smileVote.status).toBe(201)
    expect(smileVote.body.smile_rating).toBe(4)
    expect(smileVote.body.effective_outcome).toBe('yes')
    expect(smileVote.body.results.avg_smile_rating).toBeGreaterThanOrEqual(4)

    const doubt = await api<{ doubt: { feedback_doubt_chat_id: number } }>('/api/v1/feedback/3/doubts', {
      method: 'POST',
      token: student.access_token,
      body: { title: 'Vocabulary doubt', description: 'Meaning of stanza 3?' },
    })
    expect(doubt.status).toBe(201)
    const subjectTeacher = await login('teacher.subject@aya.example.test')
    const deniedDoubt = await api(`/api/v1/feedback/3/doubts/${doubt.body.doubt.feedback_doubt_chat_id}`, {
      method: 'PATCH',
      token: teacher.access_token,
      body: { is_resolved: true, teacher_reply: 'Unauthorized teacher attempt' },
    })
    expect(deniedDoubt.status).toBe(403)

    const resolvedDoubt = await api<{ is_resolved: boolean }>(
      `/api/v1/feedback/3/doubts/${doubt.body.doubt.feedback_doubt_chat_id}`,
      {
        method: 'PATCH',
        token: subjectTeacher.access_token,
        body: { is_resolved: true, teacher_reply: 'Explained with class examples!' },
      },
    )
    expect(resolvedDoubt.status).toBe(200)
    expect(resolvedDoubt.body.is_resolved).toBe(true)

    // S2.10 360-Degree 5-Dimension Evaluations & Supervisor Hierarchy
    const stuEval = await api<{ evaluation: { overall_score: number; overall_percentage: number } }>(
      '/api/v1/evaluations',
      {
        method: 'POST',
        token: teacher.access_token,
        body: {
          target_type: 'student',
          target_id: 1001,
          subject_id: 1,
          evaluation_month: '2026-12',
          academics_mastery: 5,
          discipline_punctuality: 5,
          participation_teamwork: 4,
          communication: 5,
          initiative_growth: 5,
          strengths_note: 'Strong problem-solving focus.',
        },
      },
    )
    expect(stuEval.status).toBe(201)
    expect(stuEval.body.evaluation.overall_score).toBe(4.8)

    const staffEval = await api<{ evaluation: { overall_score: number } }>('/api/v1/evaluations', {
      method: 'POST',
      token: hr.access_token,
      body: {
        target_type: 'staff',
        target_id: 6001,
        evaluation_month: '2026-12',
        academics_mastery: 5,
        discipline_punctuality: 5,
        participation_teamwork: 5,
        communication: 4,
        initiative_growth: 5,
      },
    })
    expect(staffEval.status).toBe(201)

    const hierarchy = await api<{
      reporting_tree: Array<Record<string, unknown>>
      supervisor_links: Array<Record<string, unknown>>
      summary_by_target_type: Record<string, { evaluation_count: number }>
    }>('/api/v1/evaluations/hierarchy', { token: principal.access_token })
    expect(hierarchy.status).toBe(200)
    expect(hierarchy.body.reporting_tree.length).toBeGreaterThan(0)
    expect(hierarchy.body.supervisor_links.length).toBeGreaterThan(0)
    expect(hierarchy.body.summary_by_target_type.student.evaluation_count).toBeGreaterThan(0)
    expect(hierarchy.body.summary_by_target_type.teacher.evaluation_count).toBeGreaterThan(0)
    expect(hierarchy.body.summary_by_target_type.staff.evaluation_count).toBeGreaterThan(0)
  })

  test('S3.1..S3.3: 6-Tab Fees + Direct School UPI Intent + 12-Digit UTR + Idempotent DMS `%PDF-1.4` Fee Receipt + Webhook Gate, Monthly CashFlow + 4-Tab Staff Payroll + Confidential Payslips, and SaaS Subscriptions + Main Admin Client Notes', async () => {
    const accounts = await login('staff.accounts@aya.example.test')
    const guardian = await login('guardian.meera@aya.example.test')
    const student = await login('student.asha@aya.example.test')
    const trustee = await login('trustee.kulkarni@aya.example.test')
    const teacherSubject = await login('teacher.subject@aya.example.test')
    const teacherKabir = await login('teacher.kabir@aya.example.test')
    const rawSchoolAdmin = await login('admin.dev@aya.example.test')
    const switchedSchoolAdmin = await api<{ access_token?: string }>('/api/v1/context/switch', {
      method: 'POST',
      token: rawSchoolAdmin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    expect(switchedSchoolAdmin.status).toBe(200)
    const schoolAdminToken = switchedSchoolAdmin.body.access_token ?? rawSchoolAdmin.access_token
    const mainAdmin = await login('founder.main@aya.example.test')

    // S3.1 — School UPI/GST Settings + Fee Plans + Fee Structures + Direct UPI Intent + 12-Digit UTR + Idempotent Reconciliation
    const settingsPatch = await api<{
      settings: { receiver_upi_id: string; merchant_name: string; gstin: string | null }
    }>('/api/v1/fees/settings', {
      method: 'PATCH',
      token: accounts.access_token,
      body: {
        receiver_upi_id: 'ayacampus@sbi',
        merchant_name: 'Aya Demo High School Trust',
        gstin: '27AAACA2026H1Z9',
        late_fee_grace_days: 7,
        late_fee_flat_amount: 250,
      },
    })
    expect(settingsPatch.status).toBe(200)
    expect(settingsPatch.body.settings.receiver_upi_id).toBe('ayacampus@sbi')

    const feePlan = await api<{ fee_plan: { fee_plan_id: number; total_post_tax: number } }>('/api/v1/fees/plans', {
      method: 'POST',
      token: accounts.access_token,
      body: {
        plan_title: 'Conformance Annual Science Lab Plan',
        has_installments: true,
        number_of_installments: 2,
        total_pre_tax_cost: 5000,
        tax_rate: 18,
      },
    })
    expect(feePlan.status).toBe(201)
    expect(feePlan.body.fee_plan.total_post_tax).toBe(5900)
    const feePlanId = feePlan.body.fee_plan.fee_plan_id

    const createdFee = await api<{ fee: { fee_id: number }; assigned_student_count: number }>('/api/v1/fees', {
      method: 'POST',
      token: accounts.access_token,
      body: {
        fee_plan_id: feePlanId,
        fee_type: 'division',
        school_div_id: 1,
        title: 'Conformance Stage 3 Olympiad Fee',
        line_items: [
          { title: 'Registration & Workbook', amount: 1500 },
          { title: 'Mock Test Lab', amount: 500 },
        ],
        tax_rate: 18,
        has_late_fee: true,
        late_fee: 100,
        is_over_due: true,
        date_expiry: '2026-10-15',
        student_ids: [1001, 1002],
      },
    })
    expect(createdFee.status).toBe(201)
    expect(createdFee.body.assigned_student_count).toBe(2)
    const createdFeeId = createdFee.body.fee.fee_id

    const pendingDues = await api<{
      fee_students: Array<{ fee_student_id: number; fee_id: number; student_id: number }>
    }>('/api/v1/fees/students?status=pending', { token: accounts.access_token })
    expect(pendingDues.status).toBe(200)
    const fs1 = pendingDues.body.fee_students.find((r) => r.fee_id === createdFeeId && r.student_id === 1001)!
    const fs2 = pendingDues.body.fee_students.find((r) => r.fee_id === createdFeeId && r.student_id === 1002)!
    expect(fs1).toBeDefined()
    expect(fs2).toBeDefined()

    // Direct School UPI Intent (`upi://pay?...`): 2000 + 360 (18% GST) + 100 late fee = 2460.00
    const upiIntent = await api<{
      base_amount: number
      tax_rate: number
      tax_amount: number
      late_fee_applied: boolean
      total_payable: number
      upi_uri: string
    }>(`/api/v1/fees/students/${fs1.fee_student_id}/upi-intent`, {
      method: 'POST',
      token: guardian.access_token,
    })
    expect(upiIntent.status).toBe(200)
    expect(upiIntent.body.base_amount).toBe(2000)
    expect(upiIntent.body.tax_amount).toBe(360)
    expect(upiIntent.body.late_fee_applied).toBe(true)
    expect(upiIntent.body.total_payable).toBe(2460)
    expect(upiIntent.body.upi_uri.startsWith('upi://pay?pa=ayacampus@sbi&pn=')).toBe(true)
    expect(upiIntent.body.upi_uri).toContain('&am=2460.00&cu=INR&tn=')

    // 12-Digit UTR validation & duplicate UTR 409 rejection
    expect(
      (
        await api(`/api/v1/fees/students/${fs1.fee_student_id}/submit-utr`, {
          method: 'POST',
          token: guardian.access_token,
          body: { utr_number: '99999' },
        })
      ).status,
    ).toBe(422)

    const utrCode = '629183746509'
    const submittedUtr = await api<{
      idempotent_replay: boolean
      fee_student: { payment_status: string; utr_number: string }
    }>(`/api/v1/fees/students/${fs1.fee_student_id}/submit-utr`, {
      method: 'POST',
      token: guardian.access_token,
      body: { utr_number: utrCode },
    })
    expect(submittedUtr.status).toBe(200)
    expect(submittedUtr.body.fee_student.payment_status).toBe('pending_verification')

    const duplicateUtr = await api<ErrorBody>(`/api/v1/fees/students/${fs2.fee_student_id}/submit-utr`, {
      method: 'POST',
      token: guardian.access_token,
      body: { utr_number: utrCode },
    })
    expect(duplicateUtr.status).toBe(409)
    expect(duplicateUtr.body.error.code).toBe('duplicate_utr')

    // Idempotent 1-Click Accounts Reconciliation -> DMS `%PDF-1.4` Fee Receipt + Single Cashflow Row
    const cashflowBefore = await api<{ entries: Array<{ cash_flow_id: number }> }>('/api/v1/finances/cashflow', {
      token: accounts.access_token,
    })
    const countBefore = cashflowBefore.body.entries.length

    const recFirst = await api<{
      idempotent_replay: boolean
      receipt_document_id: number
      cash_flow_id: number
      fee_student: { is_paid: boolean; payment_status: string }
    }>(`/api/v1/fees/students/${fs1.fee_student_id}/reconcile`, {
      method: 'POST',
      token: accounts.access_token,
      body: { decision: 'approve', note: 'Verified bank credit' },
    })
    expect(recFirst.status).toBe(200)
    expect(recFirst.body.idempotent_replay).toBe(false)
    expect(recFirst.body.fee_student.is_paid).toBe(true)
    expect(recFirst.body.fee_student.payment_status).toBe('paid')
    expect(recFirst.body.receipt_document_id).toBeGreaterThan(0)

    const recRetry = await api<{
      idempotent_replay: boolean
      receipt_document_id: number
      cash_flow_id: number
    }>(`/api/v1/fees/students/${fs1.fee_student_id}/reconcile`, {
      method: 'POST',
      token: accounts.access_token,
      body: { decision: 'approve' },
    })
    expect(recRetry.status).toBe(200)
    expect(recRetry.body.idempotent_replay).toBe(true)
    expect(recRetry.body.receipt_document_id).toBe(recFirst.body.receipt_document_id)
    expect(recRetry.body.cash_flow_id).toBe(recFirst.body.cash_flow_id)

    const cashflowAfter = await api<{ entries: Array<{ cash_flow_id: number }> }>('/api/v1/finances/cashflow', {
      token: accounts.access_token,
    })
    expect(cashflowAfter.body.entries.length).toBe(countBefore + 1)

    // Guardian & Student can preview the generated `%PDF-1.4` Fee Receipt in DMS
    for (const tok of [guardian.access_token, student.access_token, accounts.access_token]) {
      const pdfRes = await fetch(
        `${BASE_URL}/api/v1/dms/documents/${recFirst.body.receipt_document_id}/preview`,
        { headers: { Authorization: `Bearer ${tok}` } },
      )
      expect(pdfRes.status).toBe(200)
      expect((await pdfRes.text()).startsWith('%PDF-1.4')).toBe(true)
    }

    // Payment Webhook fail-closed verification (503 when AYA_PAYMENT_WEBHOOK_SECRET is unset, 401 on bad HMAC if set)
    const webhookProbe = await fetch(`${BASE_URL}/api/v1/webhooks/payments`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Aya-Webhook-Signature': 'sha256=invalidprobe0000',
      },
      body: JSON.stringify({ event_id: 'evt_conformance_probe', fee_student_id: fs2.fee_student_id }),
    })
    expect([401, 503]).toContain(webhookProbe.status)
    const webhookErr = (await webhookProbe.json()) as ErrorBody
    expect(['webhook_not_configured', 'invalid_webhook_signature']).toContain(webhookErr.error.code)

    expect(
      (await api(`/api/v1/fees/plans/${feePlanId}`, { method: 'DELETE', token: accounts.access_token })).status,
    ).toBe(200)

    // S3.2 — Monthly CashFlow CRUD + 4-Tab Staff Payroll + `hr_confidential` `%PDF-1.4` Payslip + My Payslips RBAC
    const cfCreated = await api<{ entry: { cash_flow_id: number; document_id: number | null } }>(
      '/api/v1/finances/cashflow',
      {
        method: 'POST',
        token: accounts.access_token,
        body: {
          month: '2026-12',
          is_income: false,
          title: 'Conformance Campus Solar Inverter Maintenance',
          type: 'utilities',
          vendor_name: 'Goa Solar Grid Services',
          amount: 14500,
          document_id: 30,
        },
      },
    )
    expect(cfCreated.status).toBe(201)
    expect(cfCreated.body.entry.document_id).toBe(30)

    // Trustee read-audit = 200, write = 403
    expect((await api('/api/v1/finances/cashflow?month=2026-12', { token: trustee.access_token })).status).toBe(200)
    expect(
      (
        await api('/api/v1/finances/cashflow', {
          method: 'POST',
          token: trustee.access_token,
          body: { month: '2026-12', is_income: false, title: 'Blocked', type: 'petty_cash', amount: 50 },
        })
      ).status,
    ).toBe(403)

    expect(
      (
        await api(`/api/v1/finances/cashflow/${cfCreated.body.entry.cash_flow_id}`, {
          method: 'DELETE',
          token: accounts.access_token,
        })
      ).status,
    ).toBe(200)

    const pkgCreated = await api<{ package: { package_id: number; net_salary: number } }>('/api/v1/salaries/packages', {
      method: 'POST',
      token: accounts.access_token,
      body: {
        title: 'Conformance Senior Faculty Package',
        role_band: 'teacher',
        base_salary: 45000,
        earnings: [
          { code: 'HRA', label: 'HRA', amount: 9000 },
          { code: 'TRN', label: 'Transport', amount: 2000 },
        ],
        deductions: [
          { code: 'PF', label: 'PF', amount: 1800 },
          { code: 'PT', label: 'Professional Tax', amount: 200 },
        ],
      },
    })
    expect(pkgCreated.status).toBe(201)
    expect(pkgCreated.body.package.net_salary).toBe(54000)

    const payrollRun = await api<{ run: { salary_month_id: number; month: string }; generated_count: number }>(
      '/api/v1/salaries/runs',
      {
        method: 'POST',
        token: accounts.access_token,
        body: { month: '2027-01' },
      },
    )
    expect(payrollRun.status).toBe(201)
    expect(payrollRun.body.run.month).toBe('2027-01')
    expect(payrollRun.body.generated_count).toBeGreaterThan(0)

    const empSals = await api<{
      employee_salaries: Array<{ employee_salary_id: number; employee_prime_id: number }>
    }>('/api/v1/salaries/employees?month=2027-01', { token: accounts.access_token })
    expect(empSals.status).toBe(200)
    const subjectTeacherSal = empSals.body.employee_salaries.find((s) => s.employee_prime_id === 111)!
    expect(subjectTeacherSal).toBeDefined()

    const paidSal = await api<{ receipt_document_id: number; cash_flow_id: number }>(
      `/api/v1/salaries/employees/${subjectTeacherSal.employee_salary_id}/pay`,
      {
        method: 'POST',
        token: accounts.access_token,
        body: { payment_mode: 'bank_transfer', utr_or_ref: 'NEFT202701111999' },
      },
    )
    expect(paidSal.status).toBe(200)
    expect(paidSal.body.receipt_document_id).toBeGreaterThan(0)
    expect(paidSal.body.cash_flow_id).toBeGreaterThan(0)

    // My Payslips RBAC isolation: teacher gets 403 on /salaries/employees, sees only own payslips, and other teachers get 403 on DMS PDF!
    expect((await api('/api/v1/salaries/employees?month=2027-01', { token: teacherSubject.access_token })).status).toBe(
      403,
    )
    const mySlips = await api<{ payslips: Array<{ employee_prime_id: number }> }>('/api/v1/salaries/my-payslips', {
      token: teacherSubject.access_token,
    })
    expect(mySlips.status).toBe(200)
    expect(mySlips.body.payslips.length).toBeGreaterThan(0)
    expect(mySlips.body.payslips.every((p) => p.employee_prime_id === 111)).toBe(true)

    const ownPayslipPdf = await fetch(
      `${BASE_URL}/api/v1/dms/documents/${paidSal.body.receipt_document_id}/preview`,
      { headers: { Authorization: `Bearer ${teacherSubject.access_token}` } },
    )
    expect(ownPayslipPdf.status).toBe(200)
    expect((await ownPayslipPdf.text()).startsWith('%PDF-1.4')).toBe(true)

    const otherPayslipPdf = await fetch(
      `${BASE_URL}/api/v1/dms/documents/${paidSal.body.receipt_document_id}/preview`,
      { headers: { Authorization: `Bearer ${teacherKabir.access_token}` } },
    )
    expect(otherPayslipPdf.status).toBe(403)

    expect(
      (
        await api(`/api/v1/salaries/packages/${pkgCreated.body.package.package_id}`, {
          method: 'DELETE',
          token: accounts.access_token,
        })
      ).status,
    ).toBe(200)

    // S3.3 — SaaS Subscriptions + Bill UPI/UTR Settlement + Main Super-Admin Plans & Client Notes
    const subOverview = await api<{
      platform_upi_id: string
      platform_gstin: string
      current_plan: { plan_title: string }
      usage_counters: { active_students: number }
      bills: Array<{ subscription_bill_id: number }>
    }>('/api/v1/subscription', { token: schoolAdminToken })
    expect(subOverview.status).toBe(200)
    expect(subOverview.body.platform_upi_id).toBe('ayaplatform@icici')
    expect(subOverview.body.usage_counters.active_students).toBeGreaterThan(0)

    const adminPlan = await api<{
      plan: { subscription_plan_id: number }
      generated_bill: { subscription_bill_id: number }
    }>('/api/v1/admin/subscription-plans', {
      method: 'POST',
      token: mainAdmin.access_token,
      body: {
        plan_title: 'Aya Conformance Growth 2027',
        charge_per_student: 100,
        tax_rate: 18,
        generate_for_school_id: 1,
        student_count: 60,
      },
    })
    expect(adminPlan.status).toBe(201)
    const saasBillId = adminPlan.body.generated_bill.subscription_bill_id

    const saasUpi = await api<{ upi_uri: string }>(`/api/v1/subscription/bills/${saasBillId}/upi-intent`, {
      method: 'POST',
      token: schoolAdminToken,
    })
    expect(saasUpi.status).toBe(200)
    expect(saasUpi.body.upi_uri.startsWith('upi://pay?pa=ayaplatform@icici&pn=')).toBe(true)

    const saasPending = await api<{ status?: string; receipt_document_id: number | null; bill: { is_paid: boolean } }>(
      `/api/v1/subscription/bills/${saasBillId}/pay`,
      {
        method: 'POST',
        token: schoolAdminToken,
        body: { payment_method: 'upi_utr', utr_number: '938271645508' },
      },
    )
    expect(saasPending.status).toBe(200)
    expect(saasPending.body.status).toBe('pending_verification')
    expect(saasPending.body.bill.is_paid).toBe(false)

    const saasPaid = await api<{ receipt_document_id: number; bill: { is_paid: boolean } }>(
      `/api/v1/subscription/bills/${saasBillId}/pay`,
      {
        method: 'POST',
        token: mainAdmin.access_token,
        body: { payment_method: 'upi_utr', utr_number: '938271645508' },
      },
    )
    expect(saasPaid.status).toBe(200)
    expect(saasPaid.body.bill.is_paid).toBe(true)
    expect(saasPaid.body.receipt_document_id).toBeGreaterThan(0)

    const noteCreated = await api<{ client_note: { client_note_id: number } }>('/api/v1/admin/client-notes', {
      method: 'POST',
      token: mainAdmin.access_token,
      body: {
        school_id: 1,
        title: 'Conformance Renewal Check-In',
        description: 'Confirm Term 2 attendance hardware readiness.',
        reminder_date: '2027-02-01T09:00:00Z',
        follow_up_status: 'in_progress',
      },
    })
    expect(noteCreated.status).toBe(201)
    expect(
      (
        await api(`/api/v1/admin/client-notes/${noteCreated.body.client_note.client_note_id}`, {
          method: 'DELETE',
          token: mainAdmin.access_token,
        })
      ).status,
    ).toBe(200)
  })

  test('S3.4..S3.6: Staff Assign & Plan Workflows + Unassigned Staff, 6-Tab Vacancies & 5-Tab Candidate DMS Resume Portal, and Alumni Batches/Approvals/Directory', async () => {
    const principal = await login('principal.nair@aya.example.test')
    const registrar = await login('staff.registrar@aya.example.test')
    const hr = await login('staff.hr@aya.example.test')
    const applicantRiya = await login('applicant.riya@aya.example.test')

    // S3.4 — Unassigned Staff Roster + Multi-Step Assign & Plan Progress %
    const workload = await api<{
      unassigned_staff: Array<{ prime_id: number; active_tasks: number; is_unassigned: boolean }>
    }>('/api/v1/workflows/staff-workload', { token: principal.access_token })
    expect(workload.status).toBe(200)
    expect(workload.body.unassigned_staff.some((s) => s.prime_id === 115 && s.active_tasks === 0)).toBe(true)

    const createdTask = await api<{
      assignment: { task_id: number; progress_percent: number; steps: Array<{ step_id: number }> }
    }>('/api/v1/workflows/assignments', {
      method: 'POST',
      token: principal.access_token,
      body: {
        title: 'Conformance Board Exam Seating Verification',
        priority: 'urgent',
        assignee_prime_ids: [112],
        steps: ['Print hall tickets', 'Label desk numbers'],
      },
    })
    expect(createdTask.status).toBe(201)
    expect(createdTask.body.assignment.progress_percent).toBe(0)
    const taskId = createdTask.body.assignment.task_id
    const firstStepId = createdTask.body.assignment.steps[0].step_id

    const toggledTaskStep = await api<{ progress_percent: number }>(
      `/api/v1/workflows/assignments/${taskId}/steps/${firstStepId}`,
      {
        method: 'PATCH',
        token: registrar.access_token,
        body: { is_completed: true },
      },
    )
    expect(toggledTaskStep.status).toBe(200)
    expect(toggledTaskStep.body.progress_percent).toBe(50)

    const createdPlan = await api<{
      plan: { plan_id: number; progress_percent: number; steps: Array<{ step_id: number }> }
    }>('/api/v1/workflows/plans', {
      method: 'POST',
      token: principal.access_token,
      body: {
        title: 'Conformance Library Digitization Plan',
        priority: 'medium',
        assignee_prime_ids: [113],
        steps: ['Catalog science reference shelf', 'Attach QR barcode labels'],
      },
    })
    expect(createdPlan.status).toBe(201)
    const planId = createdPlan.body.plan.plan_id
    const planStepId = createdPlan.body.plan.steps[0].step_id

    const toggledPlanStep = await api<{ progress_percent: number }>(
      `/api/v1/workflows/plans/${planId}/steps/${planStepId}`,
      {
        method: 'PATCH',
        token: hr.access_token,
        body: { is_completed: true },
      },
    )
    expect(toggledPlanStep.status).toBe(200)
    expect(toggledPlanStep.body.progress_percent).toBe(50)

    expect(
      (await api(`/api/v1/workflows/assignments/${taskId}`, { method: 'DELETE', token: principal.access_token }))
        .status,
    ).toBe(200)
    expect(
      (await api(`/api/v1/workflows/plans/${planId}`, { method: 'DELETE', token: principal.access_token })).status,
    ).toBe(200)

    // S3.5 — 6-Tab Vacancies + 5-Tab Candidate Application Portal + DMS Resume + Shortlist + Message + Review
    const vacancy = await api<{ vacancy: { vacancy_id: number } }>('/api/v1/vacancies', {
      method: 'POST',
      token: hr.access_token,
      body: {
        title: 'Conformance Mathematics Visiting Tutor',
        role_type: 'tutor',
        subject_id: 1,
        employment_type: 'part_time',
        experience_years: 2,
        salary_range: 'INR 800 / lecture',
        description: 'After-school Olympiad coaching batch.',
        is_open: true,
      },
    })
    expect(vacancy.status).toBe(201)
    const vacId = vacancy.body.vacancy.vacancy_id

    const upsertedProfile = await api<{
      profile: { resume_document_id: number; subject_ids: number[] }
    }>('/api/v1/applications/profile', {
      method: 'PUT',
      token: applicantRiya.access_token,
      body: {
        bio: 'Mathematics & Science educator passionate about problem solving.',
        highest_qualification: 'M.Sc. Mathematics, B.Ed.',
        experience_years: 3,
        preferred_role_type: 'tutor',
        resume_document_id: 32,
        subject_ids: [1, 2],
      },
    })
    expect(upsertedProfile.status).toBe(200)
    expect(upsertedProfile.body.profile.resume_document_id).toBe(32)

    const applied = await api<{ reply: { vacancy_reply_id: number; status: string } }>(
      `/api/v1/vacancies/${vacId}/apply`,
      {
        method: 'POST',
        token: applicantRiya.access_token,
        body: {
          cover_note: 'Available Mon/Wed/Fri afternoons for Olympiad coaching.',
          resume_document_id: 32,
        },
      },
    )
    expect(applied.status).toBe(201)
    const replyId = applied.body.reply.vacancy_reply_id

    const shortlisted = await api<{ reply: { status: string; interview_date: string } }>(
      `/api/v1/vacancies/replies/${replyId}/shortlist`,
      {
        method: 'POST',
        token: hr.access_token,
        body: { status: 'interview', interview_date: '2027-01-24', interview_notes: 'Demo lecture scheduled.' },
      },
    )
    expect(shortlisted.status).toBe(200)
    expect(shortlisted.body.reply.status).toBe('interview')

    expect(
      (
        await api(`/api/v1/vacancies/${vacId}/messages`, {
          method: 'POST',
          token: hr.access_token,
          body: { message: 'Welcome! Demo topic is Quadratic Equations.', vacancy_reply_id: replyId },
        })
      ).status,
    ).toBe(201)

    expect(
      (
        await api('/api/v1/vacancies/reviews', {
          method: 'POST',
          token: principal.access_token,
          body: {
            vacancy_id: vacId,
            candidate_user_id: 132,
            subject_id: 1,
            rating: 5,
            title: 'Strong problem-solving pedagogy',
            description: 'Clear step-by-step board work.',
          },
        })
      ).status,
    ).toBe(201)

    const profileCheck = await api<{
      applied_posts: Array<{ vacancy_id: number; status: string }>
      reviews: Array<{ rating: number }>
    }>('/api/v1/applications/profile', { token: applicantRiya.access_token })
    expect(profileCheck.status).toBe(200)
    expect(profileCheck.body.applied_posts.some((p) => p.vacancy_id === vacId && p.status === 'interview')).toBe(true)
    expect(profileCheck.body.reviews.length).toBeGreaterThan(0)

    // S3.6 — Alumni Batch Creation, Ex-Student Application Approval & Directory Search
    const alumniBatch = await api<{ batch: { batch_id: number; graduation_year: number } }>('/api/v1/alumni/batches', {
      method: 'POST',
      token: registrar.access_token,
      body: {
        graduation_year: 2022,
        class_name: 'Class 10 SSC Batch 2022',
        description: 'Conformance Verified Alumni Cohort 2022',
      },
    })
    expect(alumniBatch.status).toBe(201)
    expect(alumniBatch.body.batch.graduation_year).toBe(2022)

    const submittedAlumniApp = await api<{ application: { application_id: number; status: string } }>(
      '/api/v1/alumni/applications',
      {
        method: 'POST',
        token: applicantRiya.access_token,
        body: {
          school_id: 1,
          graduation_year: 2022,
          ex_student_class_id: alumniBatch.body.batch.batch_id,
          note: 'Completed Class 10 SSC in March 2022, House Captain.',
          current_occupation: 'Biomedical Data Analyst',
        },
      },
    )
    expect(submittedAlumniApp.status).toBe(201)
    expect(submittedAlumniApp.body.application.status).toBe('pending')

    const approvedAlumni = await api<{ decision: string; ex_student_id: number }>(
      `/api/v1/alumni/applications/${submittedAlumniApp.body.application.application_id}/decide`,
      {
        method: 'POST',
        token: registrar.access_token,
        body: { decision: 'approve', higher_education: 'M.Sc. Biostatistics' },
      },
    )
    expect(approvedAlumni.status).toBe(200)
    expect(approvedAlumni.body.ex_student_id).toBeGreaterThan(0)

    const alumniDir = await api<{ alumni: Array<{ ex_student_id: number; current_occupation: string }> }>(
      '/api/v1/alumni/directory?graduation_year=2022&q=Biomedical',
      { token: registrar.access_token },
    )
    expect(alumniDir.status).toBe(200)
    expect(alumniDir.body.alumni.some((a) => a.ex_student_id === approvedAlumni.body.ex_student_id)).toBe(true)
  })

  test('Stage 4 (S4.1–S4.6): 12-context threads, clubs/events, polls/flip-news, 14-tab microsite, opt-in locate my child & ops diagnostics', async () => {
    const principal = await login('principal.nair@aya.example.test')
    const teacher = await login('teacher.kabir@aya.example.test')
    const studentAsha = await login('student.asha@aya.example.test')
    const studentRohan = await login('student.rohan@aya.example.test')
    const guardianMeera = await login('guardian.meera@aya.example.test')
    const transport = await login('staff.transport@aya.example.test')
    const hr = await login('staff.hr@aya.example.test')
    const mainFounder = await login('founder.main@aya.example.test')
    const school2Teacher = await login('teacher.s2@aya.example.test')

    // S4.1 — Unified 12-Context Thread Engine, delta-sync & child-safety `403 thread_chat_disabled`
    const allThreads = await api<{
      threads: Array<{ thread_id: number; context_type: string; context_id: number }>
    }>('/api/v1/threads', { token: principal.access_token })
    expect(allThreads.status).toBe(200)
    const expected12Contexts = [
      'direct_group',
      'lecture_doubt',
      'live_session',
      'enquiry',
      'club',
      'event',
      'news',
      'discuss',
      'assign_task',
      'project_plan',
      'vacancy',
      'support_founder',
    ]
    const seededContexts = new Set(allThreads.body.threads.map((t) => t.context_type))
    for (const ctx of expected12Contexts) {
      expect(seededContexts.has(ctx)).toBe(true)
    }

    const createdThread = await api<{
      thread: { thread_id: number; context_type: string; context_id: number; chat_active: boolean }
    }>('/api/v1/threads', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        context_type: 'direct_group',
        title: 'Conformance Grade 5 Robotics Circle',
        participant_prime_ids: [studentAsha.active_context.prime_id],
        initial_message: 'Bring jumper wires tomorrow!',
      },
    })
    expect(createdThread.status).toBe(201)
    const ctxId = createdThread.body.thread.context_id

    const initialFeed = await api<{
      messages: Array<{ message_id: number; body: string }>
      latest_id: number
    }>(`/api/v1/threads/direct_group/${ctxId}/messages?after_id=0`, { token: studentAsha.access_token })
    expect(initialFeed.status).toBe(200)
    expect(initialFeed.body.messages.length).toBe(1)
    const firstCursor = initialFeed.body.latest_id

    const postedMsg = await api<{ latest_id: number }>(`/api/v1/threads/direct_group/${ctxId}/messages`, {
      method: 'POST',
      token: studentAsha.access_token,
      body: { body: 'Will bring ultrasonic sensor too!', attachment_document_id: 40 },
    })
    expect(postedMsg.status).toBe(201)

    const deltaFeed = await api<{
      messages: Array<{ message_id: number; attachment_document_id: number | null }>
      latest_id: number
    }>(`/api/v1/threads/direct_group/${ctxId}/messages?after_id=${firstCursor}`, {
      token: teacher.access_token,
    })
    expect(deltaFeed.status).toBe(200)
    expect(deltaFeed.body.messages.length).toBe(1)
    expect(deltaFeed.body.messages[0]?.attachment_document_id).toBe(40)

    // Teacher mutes thread -> student posting returns `403 thread_chat_disabled`
    const muted = await api<{ thread: { chat_active: boolean } }>(
      `/api/v1/threads/direct_group/${ctxId}/moderation`,
      {
        method: 'PATCH',
        token: teacher.access_token,
        body: { chat_active: false },
      },
    )
    expect(muted.status).toBe(200)
    expect(muted.body.thread.chat_active).toBe(false)

    const disabledPost = await api<ErrorBody>(`/api/v1/threads/direct_group/${ctxId}/messages`, {
      method: 'POST',
      token: studentAsha.access_token,
      body: { body: 'Message while chat_active is false' },
    })
    expect(disabledPost.status).toBe(403)
    expect(disabledPost.body.error.code).toBe('thread_chat_disabled')

    // S4.2 — Clubs join & Events RSVP + Itinerary CRUD
    const clubJoin = await api<{ club_id: number; number_of_members: number }>('/api/v1/clubs/2/join', {
      method: 'POST',
      token: studentRohan.access_token,
      body: {},
    })
    expect(clubJoin.status).toBe(200)
    expect(clubJoin.body.number_of_members).toBeGreaterThanOrEqual(3)

    const clubDetail = await api<{
      club: {
        about: Record<string, unknown>
        members: unknown[]
        linked_events: unknown[]
        gallery_documents: unknown[]
        thread_summary: { context_type: string }
      }
    }>('/api/v1/clubs/1', { token: studentAsha.access_token })
    expect(clubDetail.status).toBe(200)
    expect(clubDetail.body.club.thread_summary.context_type).toBe('club')
    expect(clubDetail.body.club.gallery_documents.length).toBeGreaterThan(0)

    const rsvpRes = await api<{ rsvp_status: string; attendees_count: number }>('/api/v1/events/1/rsvp', {
      method: 'POST',
      token: guardianMeera.access_token,
      body: { status: 'going' },
    })
    expect(rsvpRes.status).toBe(200)
    expect(rsvpRes.body.rsvp_status).toBe('going')

    const newItinerary = await api<{ itinerary: { itinerary_id: number; title: string } }>(
      '/api/v1/events/1/itineraries',
      {
        method: 'POST',
        token: teacher.access_token,
        body: {
          title: 'Conformance Clean-Energy Quiz Finale',
          location: 'Auditorium Stage',
          sort_order: 4,
        },
      },
    )
    expect(newItinerary.status).toBe(201)
    const itinId = newItinerary.body.itinerary.itinerary_id

    expect(
      (
        await api(`/api/v1/events/1/itineraries/${itinId}`, {
          method: 'PATCH',
          token: teacher.access_token,
          body: { title: 'Conformance Clean-Energy Rapid Finale' },
        })
      ).status,
    ).toBe(200)
    expect(
      (await api(`/api/v1/events/1/itineraries/${itinId}`, { method: 'DELETE', token: teacher.access_token })).status,
    ).toBe(200)

    // S4.3 — Discussion Poll voting/re-voting + Flagged `ReviewDiscuss` moderation + Flip-News student -> teacher publish
    const pollCreated = await api<{
      discuss: { discuss_id: number; options: Array<{ option_id: number; vote_count: number }> }
    }>('/api/v1/discuss', {
      method: 'POST',
      token: teacher.access_token,
      body: {
        title: 'Conformance Poll: Preferred Library Reading Theme?',
        message: 'Vote for next month curated shelf.',
        category: 'library',
        options: ['Space Exploration', 'Ocean Biology'],
      },
    })
    expect(pollCreated.status).toBe(201)
    const discId = pollCreated.body.discuss.discuss_id
    const optA = pollCreated.body.discuss.options[0]!.option_id
    const optB = pollCreated.body.discuss.options[1]!.option_id

    await api(`/api/v1/discuss/${discId}/vote`, {
      method: 'POST',
      token: studentAsha.access_token,
      body: { option_id: optA },
    })
    const reVoted = await api<{
      discuss: { total_vote_count: number; options: Array<{ option_id: number; vote_count: number }> }
    }>(`/api/v1/discuss/${discId}/vote`, {
      method: 'POST',
      token: studentAsha.access_token,
      body: { option_id: optB },
    })
    expect(reVoted.status).toBe(200)
    expect(reVoted.body.discuss.total_vote_count).toBe(1)
    expect(reVoted.body.discuss.options.find((o) => o.option_id === optB)?.vote_count).toBe(1)

    const flaggedQueue = await api<{ discussions: Array<{ discuss_id: number }> }>('/api/v1/discuss/flagged', {
      token: teacher.access_token,
    })
    expect(flaggedQueue.status).toBe(200)
    expect(flaggedQueue.body.discussions.some((d) => d.discuss_id === 2)).toBe(true)

    const moderatedFlag = await api<{ discuss: { moderation_status: string } }>('/api/v1/discuss/2/moderate', {
      method: 'POST',
      token: teacher.access_token,
      body: { action: 'hide_remove', note: 'Removed spam chain post in ReviewDiscuss' },
    })
    expect(moderatedFlag.status).toBe(200)
    expect(moderatedFlag.body.discuss.moderation_status).toBe('hidden_removed')

    const studentArticle = await api<{ article: { news_id: number; status: string; pages: unknown[] } }>(
      '/api/v1/news',
      {
        method: 'POST',
        token: studentAsha.access_token,
        body: {
          headline: 'Conformance Campus Buzz: Kitchen Garden Harvest',
          edition: 'campus_buzz',
          pages: [
            { page_number: 1, headline: 'Spinach & Herb Beds', body: 'Eco club harvested 8 kg of organic greens.' },
            { page_number: 2, headline: 'Compost Soil Metrics', body: 'Moisture and pH logged by Grade 5.' },
          ],
        },
      },
    )
    expect(studentArticle.status).toBe(201)
    expect(studentArticle.body.article.status).toBe('pending_review')
    const newsId = studentArticle.body.article.news_id

    const publishedNews = await api<{ article: { status: string } }>(`/api/v1/news/${newsId}/moderate`, {
      method: 'POST',
      token: teacher.access_token,
      body: { decision: 'publish', editor_note: 'Approved for Campus Buzz flip edition!' },
    })
    expect(publishedNews.status).toBe(200)
    expect(publishedNews.body.article.status).toBe('published')

    // S4.4 — Public 14-Tab Guest School Microsite + 10 CMS section update + `Main` Google Schools lead CRUD
    const microsite = await api<{
      guest_school_id: number
      tabs: Record<string, unknown>
      location_map: { lat: number; lng: number }
    }>('/api/v1/guest-schools/1/microsite')
    expect(microsite.status).toBe(200)
    for (const tab of [
      'home',
      'founders',
      'principal',
      'teachers',
      'staff',
      'alumni',
      'courses_and_fees',
      'results',
      'gallery',
      'reviews',
      'vacancies',
      'location_map',
      'contact',
      'enquire_config',
    ]) {
      expect(tab in microsite.body.tabs).toBe(true)
    }
    expect(microsite.rawText.includes('student.asha@aya.example.test')).toBe(false)

    expect(
      (
        await api('/api/v1/guest-schools/1/enquiries', {
          method: 'POST',
          body: {
            inquirer_name: 'Conformance Parent Lead',
            inquirer_phone: '+910000000777',
            target_grade: 'Grade 5',
            description: 'Interested in 2027-28 STEM admissions.',
          },
        })
      ).status,
    ).toBe(201)

    const cmsUpdated = await api<{ section: string }>('/api/v1/schools/1/microsite/home', {
      method: 'PUT',
      token: principal.access_token,
      body: {
        description: 'Mumbai Powai K-12 STEM & Humanities Campus',
        items: [
          {
            title: 'Teach. Learn. Manage. — Admissions Open 2027-28',
            description: 'Solar-powered makerspaces and transparent parent communication.',
            document_id: 41,
          },
        ],
      },
    })
    expect(cmsUpdated.status).toBe(200)
    expect(cmsUpdated.body.section).toBe('home')

    const googleLead = await api<{ lead: { lead_id: number; lead_status: string } }>(
      '/api/v1/admin/google-schools',
      {
        method: 'POST',
        token: mainFounder.access_token,
        body: {
          school_name: 'Conformance Malabar Hill High School',
          city: 'Mumbai',
          lat: 18.9548,
          lng: 72.7985,
          lead_status: 'discovered',
        },
      },
    )
    expect(googleLead.status).toBe(201)
    expect(
      (
        await api(`/api/v1/admin/google-schools/${googleLead.body.lead.lead_id}`, {
          method: 'PATCH',
          token: mainFounder.access_token,
          body: { lead_status: 'contacted', converted_guest_school_id: 1 },
        })
      ).status,
    ).toBe(200)

    // S4.5 — Public Map of Schools, Bus Fleet CRUD & Strict Locate My Child Privacy Invariants
    const schoolMap = await api<{ pins: Array<{ guest_school_id: number; city: string; lat: number; lng: number }> }>(
      '/api/v1/guest-schools/map?city=Mumbai',
    )
    expect(schoolMap.status).toBe(200)
    expect(schoolMap.body.pins.some((p) => p.guest_school_id === 1)).toBe(true)

    const busesRes = await api<{ buses: Array<{ bus_id: number; stops: unknown[] }> }>('/api/v1/transit/buses', {
      token: transport.access_token,
    })
    expect(busesRes.status).toBe(200)
    expect(busesRes.body.buses.length).toBeGreaterThanOrEqual(2)

    // Privacy invariant 1: Default `403 location_tracking_not_opted_in`
    const locateBeforeOptIn = await api<ErrorBody>('/api/v1/transit/locate/1001', {
      token: guardianMeera.access_token,
    })
    expect(locateBeforeOptIn.status).toBe(403)
    expect(locateBeforeOptIn.body.error.code).toBe('location_tracking_not_opted_in')

    // Privacy invariant 2: Linked Guardian opts IN -> student ping & locate succeed (`200`)
    const optedIn = await api<{ opt_in: boolean }>('/api/v1/transit/students/1001/location-consent', {
      method: 'PATCH',
      token: guardianMeera.access_token,
      body: { opt_in: true },
    })
    expect(optedIn.status).toBe(200)
    expect(optedIn.body.opt_in).toBe(true)

    const pingOk = await api<{ ping: { lat: number; lng: number } }>('/api/v1/transit/students/1001/ping', {
      method: 'POST',
      token: transport.access_token,
      body: { lat: 19.0825, lng: 72.8812, speed_kmh: 21.5, route_status: 'on_route' },
    })
    expect(pingOk.status).toBe(200)

    const located = await api<{
      opt_in: boolean
      student_location: { lat: number; lng: number }
      assigned_bus: { bus_id: number; stops: unknown[] }
    }>('/api/v1/transit/locate/1001', { token: guardianMeera.access_token })
    expect(located.status).toBe(200)
    expect(located.body.opt_in).toBe(true)
    expect(located.body.assigned_bus.stops.length).toBeGreaterThan(0)

    // Privacy invariant 3: Unlinked child (1010) & cross-school user (`teacher.s2`) get `403`
    expect((await api('/api/v1/transit/locate/1010', { token: guardianMeera.access_token })).status).toBe(403)
    expect((await api('/api/v1/transit/locate/1001', { token: school2Teacher.access_token })).status).toBe(403)

    // Privacy invariant 4: Guardian opts OUT -> `403 location_tracking_not_opted_in` immediately!
    await api('/api/v1/transit/students/1001/location-consent', {
      method: 'PATCH',
      token: guardianMeera.access_token,
      body: { opt_in: false },
    })
    const locateAfterOptOut = await api<ErrorBody>('/api/v1/transit/locate/1001', {
      token: guardianMeera.access_token,
    })
    expect(locateAfterOptOut.status).toBe(403)
    expect(locateAfterOptOut.body.error.code).toBe('location_tracking_not_opted_in')

    // S4.6 — Detailed Medical Emergency upsert, Multi-Tier Approval decision, Support Desk thread & Diagnostics
    const medUpsert = await api<{ profile: { blood_group: string; primary_contact_phone: string } }>(
      '/api/v1/medical-emergencies/student/1001',
      {
        method: 'PATCH',
        token: guardianMeera.access_token,
        body: {
          blood_group: 'O+',
          emergency_instructions: 'Contact Guardian Meera Patel immediately.',
          primary_contact_name: 'Meera Patel',
          primary_contact_phone: '+910000000003',
        },
      },
    )
    expect(medUpsert.status).toBe(200)
    expect(medUpsert.body.profile.blood_group).toBe('O+')

    const approvalDecision = await api<{ item: { status: string } }>('/api/v1/approvals/hr/1/decide', {
      method: 'POST',
      token: hr.access_token,
      body: { decision: 'approve', note: 'Employment certificate issued via DMS 2.0.' },
    })
    expect(approvalDecision.status).toBe(200)
    expect(approvalDecision.body.item.status).toBe('approved')

    const supportTicket = await api<{
      ticket: { ticket_id: number; thread_summary: { context_type: string } }
    }>('/api/v1/support-desk', {
      method: 'POST',
      token: principal.access_token,
      body: {
        title: 'Conformance ClientShamik Founder Check',
        description: 'Confirming Stage 4 microsite and transit readiness.',
        urgency_level: 2,
      },
    })
    expect(supportTicket.status).toBe(201)
    expect(supportTicket.body.ticket.thread_summary.context_type).toBe('support_founder')

    const diagnostics = await api<{
      status: string
      db: { connected: boolean; table_count: number }
      schema_migrations: string[]
    }>('/api/v1/diagnostics', { token: principal.access_token })
    expect(diagnostics.status).toBe(200)
    expect(diagnostics.body.status).toBe('ok')
    expect(diagnostics.body.db.connected).toBe(true)
    expect(diagnostics.body.schema_migrations.includes('007_aya_stage4_messaging_social_microsites_maps')).toBe(true)
    expect(diagnostics.body.schema_migrations.includes('008_aya_200pct_csv_udise_nep_hpc')).toBe(true)
  })

  test('200% upgrades: bank CSV dry-run, NEP 2020 HPC PDF, APAAR CSV export, UDISE+ dry-run', async () => {
    const principal = await login('principal.nair@aya.example.test')
    const accounts = await login('staff.accounts@aya.example.test')

    // Upgrade A: Bank Statement CSV Auto-Matcher dry-run
    const bankDry = await api<{
      dry_run: boolean
      rows_parsed: number
      batch_id: number | null
    }>('/api/v1/fees/bank-statement/reconcile', {
      method: 'POST',
      token: accounts.access_token,
      body: {
        dry_run: true,
        filename: 'conformance-hdfc.csv',
        csv_text: 'Date,Narration,Credit Amount\n2026-12-20,UPI/411122223333/UNKNOWN,500.00\n',
      },
    })
    expect(bankDry.status).toBe(200)
    expect(bankDry.body.dry_run).toBe(true)
    expect(bankDry.body.batch_id).toBeNull()
    expect(bankDry.body.rows_parsed).toBe(1)

    // Upgrade B: NEP 2020 360 Holistic Progress Card (%PDF-1.4)
    const hpc = await api<{
      generated_record: { template_type: string; document_id: number }
      hpc_summary: { identity: { apaar_id: string | null; udise_pen: string | null } }
    }>('/api/v1/dms/generate', {
      method: 'POST',
      token: principal.access_token,
      body: {
        template_type: 'nep_holistic_progress_card',
        target_entity_type: 'student',
        target_entity_id: 1001,
        academic_year: '2026-27',
      },
    })
    expect(hpc.status).toBe(201)
    expect(hpc.body.generated_record.template_type).toBe('nep_holistic_progress_card')
    expect(hpc.body.hpc_summary.identity.apaar_id).toBe('910000001001')
    expect(hpc.body.hpc_summary.identity.udise_pen).toBe('20260001001')

    // Upgrade B: APAAR / UDISE+ CSV export
    const apaar = await api<{
      csv: string
      apaar_populated_count: number
    }>('/api/v1/schools/1/apaar-export', {
      token: principal.access_token,
    })
    expect(apaar.status).toBe(200)
    expect(apaar.body.apaar_populated_count).toBeGreaterThanOrEqual(3)
    expect(apaar.body.csv.includes('910000001001')).toBe(true)

    // Upgrade C: UDISE+ onboarding dry-run + cross-tenant 403
    const udiseDry = await api<{
      dry_run: boolean
      students_to_upsert: number
    }>('/api/v1/schools/1/imports/udise', {
      method: 'POST',
      token: principal.access_token,
      body: {
        dry_run: true,
        csv_text: 'Student Name,Class,Division,UDISE PEN,APAAR ID\nConformance Pupil,Grade 8,A,20269990001,910099900001\n',
      },
    })
    expect(udiseDry.status).toBe(200)
    expect(udiseDry.body.dry_run).toBe(true)
    expect(udiseDry.body.students_to_upsert).toBe(1)

    const udiseCross = await api('/api/v1/schools/2/imports/udise', {
      method: 'POST',
      token: principal.access_token,
      body: {
        dry_run: true,
        csv_text: 'Student Name,Class,Division\nBlocked Pupil,Grade 8,A\n',
      },
    })
    expect(udiseCross.status).toBe(403)
  })

  test('Wave 1.5: X-Request-Id, ERP Masters (ETag/304, override/revert), Academic Years, Fee Heads & Pagination meta', async () => {
    const admin = await login('admin.dev@aya.example.test', 'AyaDemo!2026')
    const switched = await api('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    expect(switched.status).toBe(200)
    const teacher = await login('teacher.kabir@aya.example.test', 'AyaDemo!2026')

    // 1. X-Request-Id propagation on 200 and 404
    const healthRes = await fetch(`${BASE_URL}/api/v1/health`, {
      headers: { 'X-Request-Id': 'w15-conf-health-1' },
    })
    expect(healthRes.status).toBe(200)
    expect(healthRes.headers.get('x-request-id')).toBe('w15-conf-health-1')

    const errRes = await fetch(`${BASE_URL}/api/v1/nonexistent-wave15`, {
      headers: { 'X-Request-Id': 'w15-conf-404-2' },
    })
    expect(errRes.status).toBe(404)
    expect(errRes.headers.get('x-request-id')).toBe('w15-conf-404-2')
    const errJson = (await errRes.json()) as { error: { request_id?: string } }
    expect(errJson.error.request_id).toBe('w15-conf-404-2')

    // 2. Masters ETag + 304 + RBAC + override/revert
    const mRes = await fetch(`${BASE_URL}/api/v1/masters?categories=leave_type,payment_mode`, {
      headers: { Authorization: `Bearer ${admin.access_token}` },
    })
    expect(mRes.status).toBe(200)
    const etag = mRes.headers.get('etag')
    expect(Boolean(etag)).toBe(true)

    const mNotMod = await fetch(`${BASE_URL}/api/v1/masters?categories=leave_type,payment_mode`, {
      headers: {
        Authorization: `Bearer ${admin.access_token}`,
        'If-None-Match': etag ?? '',
      },
    })
    expect(mNotMod.status).toBe(304)

    const teacherDenied = await api('/api/v1/masters/leave_type', {
      method: 'POST',
      token: teacher.access_token,
      body: { code: 'w15_denied', label: 'Denied' },
    })
    expect(teacherDenied.status).toBe(403)

    const override = await api<{ master_value: { id: number; label: string } }>('/api/v1/masters/leave_type', {
      method: 'POST',
      token: admin.access_token,
      body: { code: 'sick', label: 'Medical Leave (Override)' },
    })
    expect(override.status).toBe(201)
    expect(override.body.master_value.label).toBe('Medical Leave (Override)')

    const reverted = await api<{ action: string }>(`/api/v1/masters/leave_type/${override.body.master_value.id}`, {
      method: 'DELETE',
      token: admin.access_token,
    })
    expect(reverted.status).toBe(200)
    expect(reverted.body.action).toBe('reverted_to_global')

    // 3. Academic Years CRUD + activate + restore 2026-27
    const ayList = await api<{ academic_years: Array<{ academic_year_id: number; code: string; is_current: boolean }> }>(
      '/api/v1/academic-years',
      { token: admin.access_token },
    )
    expect(ayList.status).toBe(200)
    const current2627 = ayList.body.academic_years.find((y) => y.code === '2026-27')
    expect(current2627?.is_current).toBe(true)

    const ayCreate = await api<{ academic_year: { academic_year_id: number } }>('/api/v1/academic-years', {
      method: 'POST',
      token: admin.access_token,
      body: { code: '2028-29', label: 'Academic Year 2028-29', start_date: '2028-06-01', end_date: '2029-04-30' },
    })
    expect(ayCreate.status).toBe(201)
    const ayActivate = await api<{ academic_year: { is_current: boolean } }>(
      `/api/v1/academic-years/${ayCreate.body.academic_year.academic_year_id}/activate`,
      { method: 'POST', token: admin.access_token },
    )
    expect(ayActivate.status).toBe(200)
    expect(ayActivate.body.academic_year.is_current).toBe(true)
    if (current2627) {
      await api(`/api/v1/academic-years/${current2627.academic_year_id}/activate`, {
        method: 'POST',
        token: admin.access_token,
      })
    }

    // 4. Fee Heads CRUD
    const fhCreate = await api<{ fee_head: { fee_head_id: number; default_amount: number } }>('/api/v1/fee-heads', {
      method: 'POST',
      token: admin.access_token,
      body: { code: 'conf_sports', name: 'Sports Fee', default_amount: 450.5, frequency: 'term', is_optional: true },
    })
    expect(fhCreate.status).toBe(201)
    const fhPatch = await api<{ fee_head: { default_amount: number } }>(
      `/api/v1/fee-heads/${fhCreate.body.fee_head.fee_head_id}`,
      { method: 'PATCH', token: admin.access_token, body: { default_amount: 500 } },
    )
    expect(fhPatch.status).toBe(200)
    expect(fhPatch.body.fee_head.default_amount).toBe(500)

    // 5. Additive pagination meta on notices
    const pagedNotices = await api<{ notices: unknown[]; meta: { limit: number; count: number; has_more: boolean } }>(
      '/api/v1/notices?limit=1',
      { token: admin.access_token },
    )
    expect(pagedNotices.status).toBe(200)
    expect(pagedNotices.body.meta.limit).toBe(1)
    expect(pagedNotices.body.notices.length).toBeLessThanOrEqual(1)
  })
})

describe('Self-Host API Connect & QR Pairing', () => {
  test('Self-host QR pairing: single-use, concurrent replay race, context preservation, RBAC & TOCTOU', async () => {
    const teacher = await login('teacher.kabir@aya.example.test')
    const principal = await login('principal.nair@aya.example.test')
    const admin = await login('admin.dev@aya.example.test')
    const guardian = await login('guardian.meera@aya.example.test')

    // 1. Short/malformed token rejected with 401 pairing_token_invalid
    const shortExchange = await api<ErrorBody>('/api/v1/auth/pair/exchange', {
      method: 'POST',
      body: { pairing_token: 'short-token' },
    })
    expectErrorEnvelope(shortExchange, 401, ['pairing_token_invalid'])

    // 2. self_device create -> exchange succeeds once -> second exchange fails 401
    const selfPair = await api<{
      pairing_id: number
      pairing_token: string
      purpose: string
      expires_at: string
      server_url: string
    }>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: teacher.access_token,
      body: { purpose: 'self_device' },
    })
    expect(selfPair.status).toBe(201)
    expect(selfPair.body.purpose).toBe('self_device')
    expect(selfPair.body.pairing_token.length).toBeGreaterThanOrEqual(32)
    expect(typeof selfPair.body.server_url).toBe('string')

    const exchanged = await api<{
      access_token: string
      user: { user_id: number }
      active_context: { school_id: number; role: string }
    }>('/api/v1/auth/pair/exchange', {
      method: 'POST',
      body: { pairing_token: selfPair.body.pairing_token },
    })
    expect(exchanged.status).toBe(200)
    expect(exchanged.body.user.user_id).toBe(104)
    expect(exchanged.body.active_context.school_id).toBe(1)
    expect(exchanged.body.active_context.role).toBe('teacher')
    expect(exchanged.body.access_token).not.toBe(teacher.access_token)

    const replay = await api<ErrorBody>('/api/v1/auth/pair/exchange', {
      method: 'POST',
      body: { pairing_token: selfPair.body.pairing_token },
    })
    expectErrorEnvelope(replay, 401, ['pairing_token_invalid'])

    // 3. Revoked token returns 401; non-issuer/non-target user cannot revoke (403)
    const toRevoke = await api<{ pairing_id: number; pairing_token: string }>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: teacher.access_token,
      body: { purpose: 'self_device' },
    })
    expect(toRevoke.status).toBe(201)

    const crossRevoke = await api<ErrorBody>(`/api/v1/auth/pair/${toRevoke.body.pairing_id}/revoke`, {
      method: 'POST',
      token: principal.access_token,
    })
    expectErrorEnvelope(crossRevoke, 403, ['forbidden_role'])

    const revoked = await api<{ pairing_id: number; revoked: boolean }>(
      `/api/v1/auth/pair/${toRevoke.body.pairing_id}/revoke`,
      {
        method: 'POST',
        token: teacher.access_token,
      },
    )
    expect(revoked.status).toBe(200)
    expect(revoked.body.revoked).toBe(true)

    const exchangeRevoked = await api<ErrorBody>('/api/v1/auth/pair/exchange', {
      method: 'POST',
      body: { pairing_token: toRevoke.body.pairing_token },
    })
    expectErrorEnvelope(exchangeRevoked, 401, ['pairing_token_invalid'])

    // 4. Concurrent replay race: exactly one 200 and one 401
    const racePair = await api<{ pairing_token: string }>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: teacher.access_token,
      body: { purpose: 'self_device' },
    })
    expect(racePair.status).toBe(201)
    const [raceA, raceB] = await Promise.all([
      api('/api/v1/auth/pair/exchange', {
        method: 'POST',
        body: { pairing_token: racePair.body.pairing_token },
      }),
      api('/api/v1/auth/pair/exchange', {
        method: 'POST',
        body: { pairing_token: racePair.body.pairing_token },
      }),
    ])
    const raceStatuses = [raceA.status, raceB.status].sort((a, b) => a - b)
    expect(raceStatuses).toEqual([200, 401])

    // 5. Multi-school self_device preserves active School 2 context
    const swS2 = await api('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 2, role: 'school_admin' },
    })
    expect(swS2.status).toBe(200)
    const adminS2Pair = await api<{ pairing_token: string }>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: admin.access_token,
      body: { purpose: 'self_device' },
    })
    expect(adminS2Pair.status).toBe(201)
    const adminS2Ex = await api<{ active_context: { school_id: number; role: string } }>('/api/v1/auth/pair/exchange', {
      method: 'POST',
      body: { pairing_token: adminS2Pair.body.pairing_token },
    })
    expect(adminS2Ex.status).toBe(200)
    expect(adminS2Ex.body.active_context.school_id).toBe(2)
    expect(adminS2Ex.body.active_context.role).toBe('school_admin')

    // 6. Guardian self_device preserves active child (student_id 1002)
    const swChild = await api('/api/v1/context/switch', {
      method: 'POST',
      token: guardian.access_token,
      body: { school_id: 1, role: 'guardian', student_id: 1002 },
    })
    expect(swChild.status).toBe(200)
    const guardianPair = await api<{ pairing_token: string }>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: guardian.access_token,
      body: { purpose: 'self_device' },
    })
    expect(guardianPair.status).toBe(201)
    const guardianEx = await api<{ active_context: { student_id: number; role: string } }>(
      '/api/v1/auth/pair/exchange',
      {
        method: 'POST',
        body: { pairing_token: guardianPair.body.pairing_token },
      },
    )
    expect(guardianEx.status).toBe(200)
    expect(guardianEx.body.active_context.role).toBe('guardian')
    expect(guardianEx.body.active_context.student_id).toBe(1002)

    // 7. Multi-school onboarding & vertical escalation blocked with 403
    const multiSchoolBlocked = await api<ErrorBody>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: principal.access_token,
      body: { purpose: 'onboarding', target_prime_id: 106 },
    })
    expectErrorEnvelope(multiSchoolBlocked, 403, ['multi_school_onboarding_forbidden', 'forbidden_role'])

    const mainAdminBlocked = await api<ErrorBody>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: principal.access_token,
      body: { purpose: 'onboarding', target_prime_id: 118 },
    })
    expectErrorEnvelope(mainAdminBlocked, 403, ['forbidden_role'])

    const swS1 = await api('/api/v1/context/switch', {
      method: 'POST',
      token: admin.access_token,
      body: { school_id: 1, role: 'school_admin' },
    })
    expect(swS1.status).toBe(200)

    const adminEscBlocked = await api<ErrorBody>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: admin.access_token,
      body: { purpose: 'onboarding', target_prime_id: 118 },
    })
    expectErrorEnvelope(adminEscBlocked, 403, ['forbidden_role'])

    const principalEscBlocked = await api<ErrorBody>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: principal.access_token,
      body: { purpose: 'onboarding', target_prime_id: 116 },
    })
    expectErrorEnvelope(principalEscBlocked, 403, ['forbidden_role'])

    // 8. TOCTOU block: admin creates onboarding token for single-school user (prime 117),
    //    then blocks user 117 -> exchange returns 403 user_blocked and burns token (401 on retry)
    const onboardPair = await api<{ pairing_id: number; pairing_token: string }>('/api/v1/auth/pair/create', {
      method: 'POST',
      token: admin.access_token,
      body: { purpose: 'onboarding', target_prime_id: 117 },
    })
    expect(onboardPair.status).toBe(201)

    try {
      const blockRes = await api('/api/v1/schools/1/users/117', {
        method: 'PATCH',
        token: admin.access_token,
        body: { user_blocked: true, user_blocked_message: 'Suspended during pairing check' },
      })
      expect(blockRes.status).toBe(200)

      const blockedExchange = await api<ErrorBody>('/api/v1/auth/pair/exchange', {
        method: 'POST',
        body: { pairing_token: onboardPair.body.pairing_token },
      })
      expectErrorEnvelope(blockedExchange, 403, ['user_blocked'])

      const retryAfterBurn = await api<ErrorBody>('/api/v1/auth/pair/exchange', {
        method: 'POST',
        body: { pairing_token: onboardPair.body.pairing_token },
      })
      expectErrorEnvelope(retryAfterBurn, 401, ['pairing_token_invalid'])
    } finally {
      await api('/api/v1/schools/1/users/117', {
        method: 'PATCH',
        token: admin.access_token,
        body: { user_blocked: false },
      })
    }
  })
})
