import { afterEach, describe, expect, test } from 'bun:test'
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { runContractChecks, validateOpenApiDocument } from './check-contracts'

const tempDirs: string[] = []

function makeSpecFixture(withOpenApi = false): string {
  const dir = mkdtempSync(path.join(os.tmpdir(), 'aya-contracts-'))
  tempDirs.push(dir)
  mkdirSync(path.join(dir, 'spec/ui-flows'), { recursive: true })
  mkdirSync(path.join(dir, 'spec/conformance'), { recursive: true })
  writeFileSync(path.join(dir, 'spec/README.md'), '# Spec\n')
  writeFileSync(path.join(dir, 'spec/CONTRACT_AND_ENV.md'), '# Contract\n')
  writeFileSync(path.join(dir, 'spec/ui-flows/wave1-core-slice.md'), '# Flows\n')
  writeFileSync(
    path.join(dir, 'spec/conformance/aya-v1-conformance.test.ts'),
    `
const endpoints = [
  '/api/v1/health',
  '/api/v1/auth/login',
  '/api/v1/auth/logout',
  '/api/v1/auth/me',
  '/api/v1/context/switch',
  '/api/v1/schools/1/classes',
  '/api/v1/attendance',
  '/api/v1/notices',
  '/api/v1/timetable',
];
export { endpoints };
`,
  )
  if (withOpenApi) {
    mkdirSync(path.join(dir, 'spec/openapi'), { recursive: true })
    writeFileSync(
      path.join(dir, 'spec/openapi/aya-v1.yaml'),
      `openapi: 3.1.0
info:
  title: Aya API v1
  version: 1.0.0
  description: Application-level gzcompress() and is_compressed are retired.
paths:
  /api/v1/health:
    get: {}
  /api/v1/auth/login:
    post: {}
  /api/v1/auth/logout:
    post: {}
  /api/v1/auth/me:
    get: {}
  /api/v1/context/switch:
    post: {}
  /api/v1/schools/{school_id}/classes:
    get: {}
  /api/v1/attendance:
    get: {}
    post: {}
  /api/v1/notices:
    get: {}
    post: {}
  /api/v1/notices/{notice_id}:
    get: {}
  /api/v1/timetable:
    get: {}
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
  schemas:
    ErrorEnvelope:
      type: object
      properties:
        error:
          type: object
          properties:
            code:
              type: string
            message:
              type: string
            details:
              type: object
`,
    )
  }
  return dir
}

afterEach(() => {
  while (tempDirs.length > 0) {
    const dir = tempDirs.pop()
    if (dir) rmSync(dir, { recursive: true, force: true })
  }
})

describe('check-contracts', () => {
  test('reports pending warning before freeze and fails closed when --require-frozen is set', () => {
    const dir = makeSpecFixture(false)
    const stage0 = runContractChecks(dir, { requireFrozen: false })
    expect(stage0.errors).toEqual([])
    expect(stage0.warnings.length).toBe(1)
    expect(stage0.openApiValidated).toBe(false)

    const frozen = runContractChecks(dir, { requireFrozen: true })
    expect(frozen.errors.some((e) => e.includes('missing frozen OpenAPI 3.1 contract'))).toBe(true)
  })

  test('passes when complete OpenAPI 3.1 spec and conformance suite are present', () => {
    const dir = makeSpecFixture(true)
    const res = runContractChecks(dir, { requireFrozen: true })
    expect(res.errors).toEqual([])
    expect(res.warnings).toEqual([])
    expect(res.openApiValidated).toBe(true)
  })

  test('rejects invalid OpenAPI version, missing paths, missing ErrorResponse, and gzcompress fields', () => {
    const errs = validateOpenApiDocument(`
openapi: 3.0.1
info:
  title: Aya
  version: 1.0.0
paths:
  /api/v1/health:
    get: {}
components:
  schemas:
    is_compressed:
      type: boolean
`)
    expect(errs.some((e) => e.includes('"openapi" must be 3.1.x'))).toBe(true)
    expect(errs.some((e) => e.includes('missing required path "/api/v1/attendance"'))).toBe(true)
    expect(errs.some((e) => e.includes('missing components.schemas.ErrorEnvelope'))).toBe(true)
    expect(errs.some((e) => e.includes('missing HTTP bearer security scheme'))).toBe(true)
    expect(errs.some((e) => e.includes('is_compressed / gzcompress'))).toBe(true)
  })
})
