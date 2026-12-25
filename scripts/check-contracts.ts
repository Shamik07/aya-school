import { existsSync, readFileSync } from 'node:fs'
import path from 'node:path'

export type ContractCheckResult = {
  errors: string[]
  warnings: string[]
  openApiValidated: boolean
}

const REQUIRED_SPEC_FILES = [
  'spec/README.md',
  'spec/CONTRACT_AND_ENV.md',
  'spec/ui-flows/wave1-core-slice.md',
  'spec/conformance/aya-v1-conformance.test.ts',
] as const

const REQUIRED_CONFORMANCE_PATHS = [
  '/api/v1/health',
  '/api/v1/auth/login',
  '/api/v1/auth/logout',
  '/api/v1/auth/me',
  '/api/v1/context/switch',
  '/api/v1/schools/',
  '/api/v1/attendance',
  '/api/v1/notices',
  '/api/v1/timetable',
] as const

const REQUIRED_OPENAPI_OPERATIONS: Array<{ path: string; methods: string[] }> = [
  { path: '/api/v1/health', methods: ['get'] },
  { path: '/api/v1/auth/login', methods: ['post'] },
  { path: '/api/v1/auth/logout', methods: ['post'] },
  { path: '/api/v1/auth/me', methods: ['get'] },
  { path: '/api/v1/context/switch', methods: ['post'] },
  { path: '/api/v1/schools/{school_id}/classes', methods: ['get'] },
  { path: '/api/v1/attendance', methods: ['get', 'post'] },
  { path: '/api/v1/notices', methods: ['get', 'post'] },
  { path: '/api/v1/notices/{notice_id}', methods: ['get'] },
  { path: '/api/v1/timetable', methods: ['get'] },
]

export function validateOpenApiDocument(rawYaml: string, sourceRel = 'spec/openapi/aya-v1.yaml'): string[] {
  const errors: string[] = []
  let doc: unknown
  try {
    doc = Bun.YAML.parse(rawYaml)
  } catch (err) {
    errors.push(`${sourceRel}: invalid YAML (${err instanceof Error ? err.message : String(err)})`)
    return errors
  }

  if (!doc || typeof doc !== 'object' || Array.isArray(doc)) {
    errors.push(`${sourceRel}: root OpenAPI document must be a YAML mapping`)
    return errors
  }

  const root = doc as Record<string, unknown>
  if (typeof root.openapi !== 'string' || !/^3\.1\.\d+$/.test(root.openapi)) {
    errors.push(`${sourceRel}: "openapi" must be 3.1.x (found ${String(root.openapi ?? 'missing')})`)
  }

  const info = root.info as Record<string, unknown> | undefined
  if (!info || typeof info.title !== 'string' || typeof info.version !== 'string') {
    errors.push(`${sourceRel}: "info.title" and "info.version" are required`)
  }

  const paths = root.paths as Record<string, unknown> | undefined
  if (!paths || typeof paths !== 'object') {
    errors.push(`${sourceRel}: missing "paths" object`)
  } else {
    for (const req of REQUIRED_OPENAPI_OPERATIONS) {
      const pathItem = paths[req.path] as Record<string, unknown> | undefined
      if (!pathItem || typeof pathItem !== 'object') {
        errors.push(`${sourceRel}: missing required path "${req.path}"`)
        continue
      }
      for (const method of req.methods) {
        if (!pathItem[method] || typeof pathItem[method] !== 'object') {
          errors.push(`${sourceRel}: missing method "${method.toUpperCase()} ${req.path}"`)
        }
      }
    }
  }

  const components = root.components as Record<string, unknown> | undefined
  const schemas = components?.schemas as Record<string, unknown> | undefined
  const securitySchemes = components?.securitySchemes as Record<string, unknown> | undefined
  const errorSchema = (schemas?.ErrorEnvelope ?? schemas?.ErrorResponse) as
    | Record<string, unknown>
    | undefined
  if (!errorSchema || typeof errorSchema !== 'object') {
    errors.push(`${sourceRel}: missing components.schemas.ErrorEnvelope (or ErrorResponse)`)
  } else {
    const errProps = (errorSchema.properties as Record<string, unknown> | undefined)?.error as
      | Record<string, unknown>
      | undefined
    const innerProps = errProps?.properties as Record<string, unknown> | undefined
    if (!innerProps || !innerProps.code || !innerProps.message || !innerProps.details) {
      errors.push(`${sourceRel}: error schema must define error.{code, message, details}`)
    }
  }
  const hasBearerScheme =
    securitySchemes !== undefined &&
    Object.values(securitySchemes).some((scheme) => {
      if (!scheme || typeof scheme !== 'object') return false
      const s = scheme as Record<string, unknown>
      return s.type === 'http' && s.scheme === 'bearer'
    })
  if (!hasBearerScheme) {
    errors.push(`${sourceRel}: missing HTTP bearer security scheme under components.securitySchemes`)
  }

  const hasLegacyCompressionField = (node: unknown): boolean => {
    if (!node || typeof node !== 'object') return false
    if (Array.isArray(node)) return node.some(hasLegacyCompressionField)
    const obj = node as Record<string, unknown>
    for (const [key, val] of Object.entries(obj)) {
      if (key === 'is_compressed' || key === 'gzcompress') {
        return true
      }
      if (key === 'name' && (val === 'is_compressed' || val === 'gzcompress')) {
        return true
      }
      if (hasLegacyCompressionField(val)) return true
    }
    return false
  }
  if (hasLegacyCompressionField(paths) || hasLegacyCompressionField(components)) {
    errors.push(`${sourceRel}: legacy is_compressed / gzcompress contract field must not appear in v1 OpenAPI`)
  }

  return errors
}

export function runContractChecks(
  repoRoot: string,
  options: { requireFrozen?: boolean } = {},
): ContractCheckResult {
  const errors: string[] = []
  const warnings: string[] = []

  for (const relFile of REQUIRED_SPEC_FILES) {
    const abs = path.join(repoRoot, relFile)
    if (!existsSync(abs) || readFileSync(abs, 'utf8').trim().length === 0) {
      errors.push(`${relFile}: required Wave 1 specification/conformance file is missing or empty`)
    }
  }

  const conformancePath = path.join(repoRoot, 'spec/conformance/aya-v1-conformance.test.ts')
  if (existsSync(conformancePath)) {
    const source = readFileSync(conformancePath, 'utf8')
    try {
      const transpiler = new Bun.Transpiler({ loader: 'ts' })
      transpiler.transformSync(source)
    } catch (err) {
      errors.push(
        `spec/conformance/aya-v1-conformance.test.ts: TypeScript syntax error (${err instanceof Error ? err.message : String(err)})`,
      )
    }
    for (const apiPath of REQUIRED_CONFORMANCE_PATHS) {
      if (!source.includes(apiPath)) {
        errors.push(`spec/conformance/aya-v1-conformance.test.ts: missing conformance coverage for "${apiPath}"`)
      }
    }
  }

  const openApiPath = path.join(repoRoot, 'spec/openapi/aya-v1.yaml')
  let openApiValidated = false
  if (!existsSync(openApiPath)) {
    if (options.requireFrozen) {
      errors.push('spec/openapi/aya-v1.yaml: missing frozen OpenAPI 3.1 contract required at Stage 1+ gate')
    } else {
      warnings.push(
        'Stage 0 pending: spec/openapi/aya-v1.yaml is not yet authored by Track 2 (run with --require-frozen once Stage 1 Contract Gate freezes it).',
      )
    }
  } else {
    const rawYaml = readFileSync(openApiPath, 'utf8')
    errors.push(...validateOpenApiDocument(rawYaml))
    openApiValidated = true
  }

  return { errors, warnings, openApiValidated }
}

if (import.meta.main) {
  const requireFrozen = process.argv.includes('--require-frozen')
  const root = path.resolve(import.meta.dir, '..')
  const result = runContractChecks(root, { requireFrozen })
  for (const warn of result.warnings) {
    console.warn(`WARN: ${warn}`)
  }
  if (result.errors.length > 0) {
    console.error(`Contract check failed (${result.errors.length} error${result.errors.length === 1 ? '' : 's'}):`)
    for (const err of result.errors) console.error(`  - ${err}`)
    process.exit(1)
  }
  console.log(
    result.openApiValidated
      ? 'Contract check passed: spec/openapi/aya-v1.yaml and spec/conformance/ are valid.'
      : 'Contract check passed (Stage 0 baseline): spec/CONTRACT_AND_ENV.md, spec/ui-flows/, and spec/conformance/ are valid; OpenAPI freeze pending Stage 1.',
  )
}
