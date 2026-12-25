import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs'
import path from 'node:path'
import { validateOpenApiDocument } from './check-contracts'

type Config = {
  name: string
  slug: string
  org: string
  pitchMode: boolean
}

export type GuardrailOptions = {
  strictWave1?: boolean
  warnings?: string[]
}

const STACK_PATHS = [
  {
    id: 'web',
    dir: 'stacks/web/react',
    workflow: 'web.yml',
    required: true,
    agentsFile: 'stacks/web/react/AGENTS.md',
  },
  {
    id: 'flutter',
    dir: 'stacks/flutter',
    workflow: 'flutter.yml',
    required: true,
    agentsFile: 'stacks/flutter/AGENTS.md',
  },
  {
    id: 'rust',
    dir: 'stacks/backend/rust',
    workflow: 'rust.yml',
    required: true,
    agentsFile: 'stacks/backend/rust/AGENTS.md',
  },
  {
    id: 'fastapi',
    dir: 'stacks/backend/fastapi',
    workflow: 'fastapi.yml',
    required: true,
    agentsFile: 'stacks/backend/fastapi/AGENTS.md',
  },
  {
    id: 'php',
    dir: 'stacks/backend/php',
    workflow: 'php.yml',
    required: true,
    agentsFile: 'stacks/AGENTS.md',
  },
  {
    id: 'mysql',
    dir: 'stacks/db/mysql',
    workflow: 'mysql.yml',
    required: true,
    agentsFile: 'stacks/AGENTS.md',
  },
  {
    id: 'android',
    dir: 'stacks/mobile/android-native',
    workflow: 'android.yml',
    required: true,
    agentsFile: 'stacks/AGENTS.md',
  },
  {
    id: 'go',
    dir: 'stacks/backend/go',
    workflow: 'go.yml',
    required: false,
    agentsFile: 'stacks/backend/go/AGENTS.md',
  },
] as const

const WEB_RAW_PALETTE =
  /(?:^|[\s"'`:])(?:bg|text|border|ring|outline|fill|stroke|from|via|to)-(?:slate|gray|zinc|neutral|stone|red|orange|amber|yellow|lime|green|emerald|teal|cyan|sky|blue|indigo|violet|purple|fuchsia|pink|rose|white|black)(?:-\d{2,3})?(?:\/[\d.]+)?(?=$|[\s"'`])/
const WEB_RAW_COLOR =
  /(?:bg|text|border|ring|outline|fill|stroke)-\[#|#[0-9a-fA-F]{3,8}\b|\b(?:rgba?|hsla?|oklch)\s*\(/
const WEB_INLINE_COLOR =
  /style=\{\{[^}]*\b(?:color|background|backgroundColor|borderColor)\s*:/
const HARDCODED_BACKEND_URL =
  /https?:\/\/(?:api\.aya\.shamik\.app|app\.aya\.shamik\.app|api\.aayaa\.in|130\.210\.11\.200)(?::\d+)?/i

function walk(dir: string, out: string[] = []): string[] {
  if (!existsSync(dir)) return out
  for (const entry of readdirSync(dir)) {
    if (
      entry === 'node_modules' ||
      entry === 'vendor' ||
      entry === 'target' ||
      entry === 'dist' ||
      entry === 'build' ||
      entry === '.dart_tool' ||
      entry === '.gradle' ||
      entry === '.venv' ||
      entry === '.git'
    ) {
      continue
    }
    const full = path.join(dir, entry)
    const stat = statSync(full)
    if (stat.isDirectory()) walk(full, out)
    else out.push(full)
  }
  return out
}

function toPosix(p: string): string {
  return p.split(path.sep).join('/')
}

function stripLineComments(line: string, hashComment = false): string {
  let quote: string | null = null
  let escaped = false
  for (let i = 0; i < line.length; i += 1) {
    const ch = line[i]
    if (quote) {
      if (escaped) {
        escaped = false
      } else if (ch === '\\') {
        escaped = true
      } else if (ch === quote) {
        quote = null
      }
      continue
    }
    if (ch === "'" || ch === '"' || ch === '`') {
      quote = ch
      continue
    }
    if (hashComment && ch === '#') {
      return line.slice(0, i)
    }
    if (!hashComment && ch === '/' && line[i + 1] === '/') {
      if (i > 0 && line[i - 1] === ':') continue
      return line.slice(0, i)
    }
  }
  return line
}

function extractJsSpecifiers(source: string): string[] {
  const specs: string[] = []
  const staticRe = /(?:import|export)\s+(?:[^'"]*?\s+from\s+)?['"]([^'"]+)['"]/g
  const dynamicRe = /\bimport\s*\(\s*['"]([^'"]+)['"]\s*\)/g
  for (const match of source.matchAll(staticRe)) specs.push(match[1])
  for (const match of source.matchAll(dynamicRe)) specs.push(match[1])
  return specs
}

function resolveWebImport(webPrefix: string, fileRel: string, spec: string): string {
  if (spec.startsWith('@/')) return `${webPrefix}/src/${spec.slice(2)}`
  if (spec.startsWith('./') || spec.startsWith('../')) {
    return path.posix.normalize(path.posix.join(path.posix.dirname(fileRel), spec))
  }
  return spec
}

function extractDartUris(source: string): string[] {
  const uris: string[] = []
  const re = /^\s*(?:import|export|part)\s+['"]([^'"]+)['"]/gm
  for (const match of source.matchAll(re)) uris.push(match[1])
  return uris
}

function hasPitchOptOut(source: string): boolean {
  const head = source.split('\n').slice(0, 6).join('\n')
  return head.includes('pitch-mode: allow-custom-tokens')
}

export function runGuardrailChecks(repoRoot: string, options: GuardrailOptions = {}): string[] {
  const errors: string[] = []
  const warnings = options.warnings ?? []
  const strictWave1 = options.strictWave1 ?? false
  const rel = (abs: string) => toPosix(path.relative(repoRoot, abs))

  const cfgPath = path.join(repoRoot, 'kankal.json')
  let config: Config = { name: 'Aya', slug: 'aya', org: 'com.example', pitchMode: false }
  if (!existsSync(cfgPath)) {
    errors.push('kankal.json: missing root guardrail configuration file')
  } else {
    const parsed = JSON.parse(readFileSync(cfgPath, 'utf8')) as Partial<Config>
    if (typeof parsed.pitchMode !== 'boolean') {
      errors.push('kankal.json: "pitchMode" must be a boolean')
    } else {
      config = parsed as Config
    }
  }

  for (const doc of ['AGENTS.md', 'CLAUDE.md', 'STYLE.md']) {
    if (!existsSync(path.join(repoRoot, doc))) {
      errors.push(`${doc}: required root documentation file is missing`)
    }
  }

  const checkClaudePointer = (claudeRel: string) => {
    const full = path.join(repoRoot, claudeRel)
    if (!existsSync(full)) return
    const text = readFileSync(full, 'utf8')
    const lineCount = text.trim().split('\n').length
    if (lineCount > 15 || !text.includes('AGENTS.md')) {
      errors.push(`${claudeRel}: must remain a short (<=15 lines) pointer to AGENTS.md`)
    }
    if (text.includes('locator<')) {
      errors.push(`${claudeRel}: contains stale get_it locator instructions`)
    }
  }
  checkClaudePointer('CLAUDE.md')
  for (const stack of STACK_PATHS) {
    checkClaudePointer(`${stack.dir}/CLAUDE.md`)
  }

  for (const stack of STACK_PATHS) {
    const stackDir = path.join(repoRoot, stack.dir)
    if (!existsSync(stackDir)) {
      if (stack.required) {
        errors.push(`${stack.dir}: expected stack directory is missing`)
      }
      continue
    }
    if (!existsSync(path.join(repoRoot, stack.agentsFile))) {
      errors.push(`${stack.agentsFile}: missing workspace rule file for '${stack.dir}'`)
    }
    if (!existsSync(path.join(repoRoot, '.github', 'workflows', stack.workflow))) {
      errors.push(`.github/workflows/${stack.workflow}: missing workflow for present stack '${stack.dir}'`)
    }
  }

  // 0. Wave 1 Spec & OpenAPI checks (spec/)
  const specDir = path.join(repoRoot, 'spec')
  if (existsSync(specDir)) {
    for (const reqSpec of [
      'spec/README.md',
      'spec/CONTRACT_AND_ENV.md',
      'spec/conformance/aya-v1-conformance.test.ts',
      'spec/ui-flows/wave1-core-slice.md',
    ]) {
      if (!existsSync(path.join(repoRoot, reqSpec))) {
        errors.push(`${reqSpec}: missing Wave 1 specification/conformance artifact`)
      }
    }
    const openApiFile = path.join(repoRoot, 'spec/openapi/aya-v1.yaml')
    if (existsSync(openApiFile)) {
      errors.push(...validateOpenApiDocument(readFileSync(openApiFile, 'utf8')))
    } else if (strictWave1) {
      errors.push('spec/openapi/aya-v1.yaml: missing frozen OpenAPI 3.1 contract')
    } else {
      warnings.push('spec/openapi/aya-v1.yaml not yet authored (pending Stage 1 Track 2 freeze)')
    }
  }

  // 1. Web checks (stacks/web/react and site)
  const webPrefix = 'stacks/web/react'
  for (const file of walk(path.join(repoRoot, webPrefix, 'src'))) {
    if (!file.endsWith('.ts') && !file.endsWith('.tsx')) continue
    const fileRel = rel(file)
    if (fileRel.startsWith(`${webPrefix}/src/api/gen/`)) continue
    const isTestOrStory =
      /\.(?:test|spec|stories)\.tsx?$/.test(fileRel) || fileRel.startsWith(`${webPrefix}/src/test/`)
    const source = readFileSync(file, 'utf8')

    if (!isTestOrStory) {
      const specs = extractJsSpecifiers(source)
      const isComponent =
        fileRel.startsWith(`${webPrefix}/src/components/`) &&
        !fileRel.startsWith(`${webPrefix}/src/components/showcase/`)
      const isFeature = fileRel.startsWith(`${webPrefix}/src/features/`)

      for (const spec of specs) {
        const resolved = resolveWebImport(webPrefix, fileRel, spec)
        if (isComponent) {
          if (
            resolved.startsWith(`${webPrefix}/src/features/`) ||
            resolved.startsWith(`${webPrefix}/src/app/`) ||
            resolved.startsWith(`${webPrefix}/src/api/`) ||
            spec.startsWith('@connectrpc/')
          ) {
            errors.push(`${fileRel}: reusable component cannot import '${spec}'`)
          }
        }
        if (isFeature) {
          if (
            resolved.startsWith(`${webPrefix}/src/api/gen/`) ||
            resolved === `${webPrefix}/src/api/workspaceApis` ||
            resolved === `${webPrefix}/src/api/workspaceApis.ts` ||
            resolved === `${webPrefix}/src/api/mockApis` ||
            resolved === `${webPrefix}/src/api/mockApis.ts` ||
            spec.startsWith('@connectrpc/')
          ) {
            errors.push(`${fileRel}: feature screen cannot import transport/codegen '${spec}' directly`)
          }
        }
      }

      if (fileRel !== `${webPrefix}/src/diagnostics/diagnostics.ts`) {
        const lines = source.split('\n')
        lines.forEach((rawLine, idx) => {
          const line = stripLineComments(rawLine)
          if (/\bconsole\.(?:log|debug|info|warn|error|trace)\b/.test(line)) {
            errors.push(`${fileRel}:${idx + 1}: raw console.* is banned; use diagnostics.ts`)
          }
        })
      }

      if (isFeature) {
        const optedOut = hasPitchOptOut(source)
        if (optedOut && !config.pitchMode) {
          errors.push(
            `${fileRel}:1: 'pitch-mode: allow-custom-tokens' requires "pitchMode": true in kankal.json`,
          )
        } else if (!optedOut) {
          source.split('\n').forEach((rawLine, idx) => {
            const line = stripLineComments(rawLine)
            if (
              WEB_RAW_PALETTE.test(line) ||
              WEB_RAW_COLOR.test(line) ||
              WEB_INLINE_COLOR.test(line)
            ) {
              errors.push(
                `${fileRel}:${idx + 1}: raw color/palette detected; use DESIGN.md semantic tokens`,
              )
            }
          })
        }
      }
    }
  }

  for (const file of walk(path.join(repoRoot, 'site', 'src'))) {
    if (!file.endsWith('.ts') && !file.endsWith('.tsx')) continue
    const fileRel = rel(file)
    if (/\.(?:test|spec|stories)\.tsx?$/.test(fileRel)) continue
    const source = readFileSync(file, 'utf8')
    source.split('\n').forEach((rawLine, idx) => {
      const line = stripLineComments(rawLine)
      if (/\bconsole\.(?:log|debug|info|warn|error|trace)\b/.test(line)) {
        errors.push(`${fileRel}:${idx + 1}: raw console.* is banned in site/`)
      }
    })
  }

  // 2. Flutter checks (stacks/flutter)
  const flutterPrefix = 'stacks/flutter'
  const appDartPkg = `flutter_${config.slug.replace(/-/g, '_')}`
  for (const file of walk(path.join(repoRoot, flutterPrefix, 'packages'))) {
    if (!file.endsWith('.dart')) continue
    const fileRel = rel(file)
    if (fileRel.includes('/example/') || fileRel.includes('/test/')) continue
    const source = readFileSync(file, 'utf8')
    for (const uri of extractDartUris(source)) {
      const resolved =
        uri.startsWith('./') || uri.startsWith('../')
          ? path.posix.normalize(path.posix.join(path.posix.dirname(fileRel), uri))
          : uri
      if (
        uri.startsWith('package:stacked/') ||
        uri.startsWith(`package:${appDartPkg}/`) ||
        resolved.startsWith(`${flutterPrefix}/lib/`)
      ) {
        errors.push(`${fileRel}: UI package cannot import application/Stacked URI '${uri}'`)
      }
    }
    source.split('\n').forEach((rawLine, idx) => {
      const line = stripLineComments(rawLine)
      if (
        /\b(?:print|debugPrint)\s*\(/.test(line) ||
        /['"]dart:developer['"]/.test(line) ||
        /\b(?:stdout|stderr)\.(?:write|writeln)\b/.test(line)
      ) {
        errors.push(`${fileRel}:${idx + 1}: raw print/developer log banned in UI package`)
      }
    })
  }

  const flutterLibFiles = walk(path.join(repoRoot, flutterPrefix, 'lib')).filter((f) => f.endsWith('.dart'))
  const flutterUsesBaseUrl = flutterLibFiles.some((f) =>
    readFileSync(f, 'utf8').includes('AYA_API_BASE_URL'),
  )
  const flutterHasLegacyWorkspace = existsSync(path.join(repoRoot, flutterPrefix, 'lib/core/workspace'))
  const enforceFlutterBaseUrl = strictWave1 || flutterUsesBaseUrl || !flutterHasLegacyWorkspace

  for (const file of flutterLibFiles) {
    const fileRel = rel(file)
    const source = readFileSync(file, 'utf8')
    const isDiagnostics = fileRel.startsWith(`${flutterPrefix}/lib/core/diagnostics/`)
    const isFeature = fileRel.startsWith(`${flutterPrefix}/lib/features/`)
    const isMain = fileRel === `${flutterPrefix}/lib/main.dart`

    source.split('\n').forEach((rawLine, idx) => {
      const line = stripLineComments(rawLine)
      if (HARDCODED_BACKEND_URL.test(line)) {
        errors.push(`${fileRel}:${idx + 1}: hardcoded backend URL is banned; read AYA_API_BASE_URL`)
      }
      if (line.includes('AYA_API_URL')) {
        if (!isMain || enforceFlutterBaseUrl) {
          errors.push(
            `${fileRel}:${idx + 1}: legacy AYA_API_URL is banned; use canonical AYA_API_BASE_URL`,
          )
        } else {
          warnings.push(
            `${fileRel}:${idx + 1}: pre-Stage-2 legacy AYA_API_URL pending Track 4 migration to AYA_API_BASE_URL`,
          )
        }
      }
    })

    if (!isDiagnostics) {
      source.split('\n').forEach((rawLine, idx) => {
        const line = stripLineComments(rawLine)
        if (
          /\b(?:print|debugPrint)\s*\(/.test(line) ||
          /['"]dart:developer['"]/.test(line) ||
          /\b(?:stdout|stderr)\.(?:write|writeln)\b/.test(line)
        ) {
          errors.push(`${fileRel}:${idx + 1}: raw print/developer log banned; use Diagnostics`)
        }
      })
    }

    if (isFeature) {
      for (const uri of extractDartUris(source)) {
        const resolved =
          uri.startsWith('./') || uri.startsWith('../')
            ? path.posix.normalize(path.posix.join(path.posix.dirname(fileRel), uri))
            : uri
        if (
          uri.startsWith('package:http/') ||
          uri.startsWith('package:get_it/') ||
          resolved.startsWith(`${flutterPrefix}/lib/core/workspace/`)
        ) {
          errors.push(`${fileRel}: feature screen cannot import transport/locator '${uri}' directly`)
        }
      }
      const optedOut = hasPitchOptOut(source)
      if (optedOut && !config.pitchMode) {
        errors.push(
          `${fileRel}:1: 'pitch-mode: allow-custom-tokens' requires "pitchMode": true in kankal.json`,
        )
      }
      source.split('\n').forEach((rawLine, idx) => {
        const line = stripLineComments(rawLine)
        if (
          /\b(?:MaterialPageRoute|CupertinoPageRoute|PageRouteBuilder)\b/.test(line) ||
          /\bNavigator(?:\.of\([^)]*\))?\.push\s*\(/.test(line)
        ) {
          errors.push(`${fileRel}:${idx + 1}: use AppRoutes named navigation (pushNamed), not raw Route push`)
        }
        if (!optedOut) {
          if (
            /\bColor\s*\(\s*0x/i.test(line) ||
            /\bColor\.from(?:ARGB|RGBO)\s*\(/.test(line) ||
            /\bColors\.(?!transparent\b)[a-zA-Z]+/.test(line)
          ) {
            errors.push(
              `${fileRel}:${idx + 1}: raw Color/Colors.* banned; use Theme.of(context).colorScheme`,
            )
          }
        }
      })
    }
  }

  if (enforceFlutterBaseUrl && flutterLibFiles.length > 0 && !flutterUsesBaseUrl) {
    errors.push(`${flutterPrefix}/lib/: AYA_API_BASE_URL configuration is required`)
  }

  // 3. Go checks (stacks/backend/go)
  for (const file of walk(path.join(repoRoot, 'stacks', 'backend', 'go'))) {
    if (!file.endsWith('.go') || file.endsWith('_test.go')) continue
    const fileRel = rel(file)
    const source = readFileSync(file, 'utf8')
    source.split('\n').forEach((rawLine, idx) => {
      const line = stripLineComments(rawLine)
      if (
        /\bfmt\.(?:Print|Println|Printf|Fprint|Fprintln|Fprintf)\b/.test(line) ||
        /\blog\.(?:Print|Println|Printf|Fatal|Fatalf|Fatalln|Panic|Panicf)\b/.test(line) ||
        /(?:^|[^\w.])(?:println|print)\s*\(/.test(line) ||
        /\bgin\.Default\s*\(/.test(line)
      ) {
        errors.push(
          `${fileRel}:${idx + 1}: raw print/log or gin.Default() banned; use gin.New() and slog fixed outcomes`,
        )
      }
    })
  }

  // 4. Rust checks (stacks/backend/rust)
  const rustPrefix = 'stacks/backend/rust'
  for (const file of walk(path.join(repoRoot, rustPrefix, 'src'))) {
    if (!file.endsWith('.rs')) continue
    const fileRel = rel(file)
    const isBin = fileRel.startsWith(`${rustPrefix}/src/bin/`)
    const isCliOrMain = fileRel === `${rustPrefix}/src/main.rs` || isBin
    const source = readFileSync(file, 'utf8')
    source.split('\n').forEach((rawLine, idx) => {
      const line = stripLineComments(rawLine)
      if (/\bdbg!\s*\(/.test(line) || (!isBin && /\b(?:println|print)!\s*\(/.test(line))) {
        errors.push(`${fileRel}:${idx + 1}: println!/print!/dbg! banned in service code; use tracing`)
      }
      if (!isCliOrMain && /\beprintln!\s*\(/.test(line)) {
        errors.push(`${fileRel}:${idx + 1}: eprintln! banned outside main/bin; use tracing`)
      }
    })
  }

  // 5. FastAPI checks (stacks/backend/fastapi)
  for (const file of walk(path.join(repoRoot, 'stacks', 'backend', 'fastapi', 'src'))) {
    if (!file.endsWith('.py')) continue
    const fileRel = rel(file)
    const source = readFileSync(file, 'utf8')
    source.split('\n').forEach((rawLine, idx) => {
      const line = stripLineComments(rawLine, true)
      if (/(?:^|[^\w.])print\s*\(/.test(line)) {
        errors.push(`${fileRel}:${idx + 1}: print() banned in FastAPI service; use structured telemetry`)
      }
      if (/\bgoogle\.generativeai\b/.test(line)) {
        errors.push(`${fileRel}:${idx + 1}: deprecated google.generativeai import is banned; use google.genai`)
      }
    })
  }

  // 6. MySQL 8.4 checks (stacks/db/mysql)
  const mysqlDir = path.join(repoRoot, 'stacks', 'db', 'mysql')
  if (existsSync(mysqlDir)) {
    const migrationsDir = path.join(mysqlDir, 'migrations')
    const seedsDir = path.join(mysqlDir, 'seeds')
    const hasMigrations = existsSync(migrationsDir)

    if (strictWave1) {
      if (!existsSync(path.join(migrationsDir, '001_aya_v1_reconcile.sql'))) {
        errors.push('stacks/db/mysql/migrations/001_aya_v1_reconcile.sql: missing required Wave 1 migration')
      }
      if (!existsSync(path.join(seedsDir, '01_demo_school.sql'))) {
        errors.push('stacks/db/mysql/seeds/01_demo_school.sql: missing required Wave 1 synthetic demo seed')
      }
    }

    for (const file of walk(migrationsDir)) {
      if (!file.endsWith('.sql')) continue
      const fileRel = rel(file)
      const sql = readFileSync(file, 'utf8')
      if (/\bmysql_native_password\b/i.test(sql)) {
        errors.push(`${fileRel}: mysql_native_password is banned; use caching_sha2_password`)
      }
      if (/\bDEFINER\s*=/i.test(sql)) {
        errors.push(`${fileRel}: DEFINER= clauses are banned in MySQL 8.4 migrations`)
      }
      if (/['"]0000-00-00/.test(sql)) {
        errors.push(`${fileRel}: zero-date literals violate MySQL 8.4 NO_ZERO_DATE strict mode`)
      }
    }

    for (const file of walk(seedsDir)) {
      if (!file.endsWith('.sql')) continue
      const fileRel = rel(file)
      const sql = readFileSync(file, 'utf8')
      if (/@(?:gmail|yahoo|hotmail|outlook)\.com\b/i.test(sql) || /@aayaa\.in\b/i.test(sql)) {
        errors.push(`${fileRel}: personal/legacy email domain banned in synthetic seeds; use @aya.example.test`)
      }
      if (/\bmysql_native_password\b/i.test(sql)) {
        errors.push(`${fileRel}: mysql_native_password is banned in seeds`)
      }
    }

    const baselineSql = path.join(mysqlDir, 'schema', '00_baseline_structure.sql')
    if (existsSync(baselineSql) && (strictWave1 || hasMigrations)) {
      const sql = readFileSync(baselineSql, 'utf8')
      if (/\bmysql_native_password\b/i.test(sql)) {
        errors.push('stacks/db/mysql/schema/00_baseline_structure.sql: mysql_native_password is banned')
      }
      if (/\bCHARSET=utf8\b(?!mb4)/i.test(sql)) {
        errors.push('stacks/db/mysql/schema/00_baseline_structure.sql: legacy CHARSET=utf8 must be upgraded to utf8mb4')
      }
    }
  }

  // 7. PHP 8.4 + Slim 4 checks (stacks/backend/php)
  const phpDir = path.join(repoRoot, 'stacks', 'backend', 'php')
  if (existsSync(phpDir)) {
    const phpSrcDir = path.join(phpDir, 'src')
    const hasPhpSrc = existsSync(phpSrcDir)
    const enforcePhpWave1 = strictWave1 || hasPhpSrc

    for (const file of walk(phpSrcDir)) {
      if (!file.endsWith('.php')) continue
      const fileRel = rel(file)
      const source = readFileSync(file, 'utf8')
      source.split('\n').forEach((rawLine, idx) => {
        const line = stripLineComments(rawLine)
        if (/\bgz(?:compress|encode)\s*\(/.test(line)) {
          errors.push(`${fileRel}:${idx + 1}: gzcompress/gzencode is retired in /api/v1/*`)
        }
        if (/Access-Control-Allow-Origin:\s*\*/.test(line)) {
          errors.push(`${fileRel}:${idx + 1}: wildcard CORS header is banned; match AYA_ALLOWED_ORIGINS`)
        }
        if (/\baya_dev_password\b/.test(line)) {
          errors.push(`${fileRel}:${idx + 1}: hardcoded fallback password 'aya_dev_password' is banned`)
        }
        if (/\b(?:die|exit)\s*\(/.test(line)) {
          errors.push(`${fileRel}:${idx + 1}: raw die()/exit() banned in PSR-7 Slim 4 code`)
        }
      })
    }

    const dbConnectPath = path.join(phpDir, 'app', 'api', 'dbconnect.php')
    if (existsSync(dbConnectPath)) {
      const dbSrc = readFileSync(dbConnectPath, 'utf8')
      if (/\baya_dev_password\b/.test(dbSrc)) {
        if (enforcePhpWave1) {
          errors.push('stacks/backend/php/app/api/dbconnect.php: hardcoded aya_dev_password fallback is banned; fail closed')
        } else {
          warnings.push('stacks/backend/php/app/api/dbconnect.php: pre-Stage-1 hardcoded fallback pending Track 2 fail-closed fix')
        }
      }
    }

    const indexPhpPath = path.join(phpDir, 'public', 'index.php')
    if (existsSync(indexPhpPath) && enforcePhpWave1) {
      const indexSrc = readFileSync(indexPhpPath, 'utf8')
      if (/Access-Control-Allow-Origin:\s*\*/.test(indexSrc)) {
        errors.push('stacks/backend/php/public/index.php: wildcard Access-Control-Allow-Origin: * is banned')
      }
      if (/generateTestApiToken|fileUpload\.php|updateToken\.php|tasks\.php/.test(indexSrc)) {
        errors.push('stacks/backend/php/public/index.php: retired legacy/debug routes must not be mounted')
      }
    }
  }

  // 8. Android Native SDK 35 checks (stacks/mobile/android-native)
  const androidDir = path.join(repoRoot, 'stacks', 'mobile', 'android-native')
  if (existsSync(androidDir)) {
    for (const secretRel of [
      'stacks/mobile/android-native/app/google-services.json',
      'stacks/mobile/android-native/keystore.properties',
    ]) {
      if (existsSync(path.join(repoRoot, secretRel))) {
        errors.push(`${secretRel}: forbidden credential/signing file committed in workspace`)
      }
    }

    const gradlePropsPath = path.join(androidDir, 'gradle.properties')
    if (existsSync(gradlePropsPath)) {
      readFileSync(gradlePropsPath, 'utf8')
        .split('\n')
        .forEach((rawLine, idx) => {
          const line = stripLineComments(rawLine, true)
          if (/\bMaxPermSize\b/.test(line)) {
            errors.push(`stacks/mobile/android-native/gradle.properties:${idx + 1}: MaxPermSize is invalid on JDK 17`)
          }
        })
    }

    const appGradlePath = path.join(androidDir, 'app', 'build.gradle')
    if (existsSync(appGradlePath)) {
      const appGradle = readFileSync(appGradlePath, 'utf8')
      const sdk35Active = /\bcompileSdk(?:Version)?\s*=?\s*35\b/.test(appGradle)
      if (strictWave1 || sdk35Active) {
        if (!sdk35Active) {
          errors.push('stacks/mobile/android-native/app/build.gradle: compileSdk 35 is required')
        }
        if (!/\btargetSdk(?:Version)?\s*=?\s*35\b/.test(appGradle)) {
          errors.push('stacks/mobile/android-native/app/build.gradle: targetSdk 35 is required')
        }
        if (/org\.tensorflow:tensorflow-lite/.test(appGradle)) {
          errors.push('stacks/mobile/android-native/app/build.gradle: tensorflow-lite biometric dependency is banned')
        }
        const detectorPath = path.join(
          androidDir,
          'app/src/main/java/in/thinktek/aayaa/custom/tensorflow/DetectorActivity.java',
        )
        if (existsSync(detectorPath)) {
          errors.push('stacks/mobile/android-native: DetectorActivity.java child biometric camera flow must be removed')
        }

        const netSecPath = path.join(androidDir, 'app/src/main/res/xml/network_security_config.xml')
        if (existsSync(netSecPath)) {
          const netSec = readFileSync(netSecPath, 'utf8')
          if (/base-config[^>]*cleartextTrafficPermitted="true"/.test(netSec)) {
            errors.push(
              'stacks/mobile/android-native/app/src/main/res/xml/network_security_config.xml: global base-config cleartextTrafficPermitted="true" is banned',
            )
          }
        }

        for (const file of walk(path.join(androidDir, 'app', 'src'))) {
          if (!file.endsWith('.java') && !file.endsWith('.kt') && !file.endsWith('.xml')) continue
          const fileRel = rel(file)
          const source = readFileSync(file, 'utf8')
          source.split('\n').forEach((rawLine, idx) => {
            const line = file.endsWith('.xml') ? rawLine : stripLineComments(rawLine)
            if (/https?:\/\/[^\s"'<>]*\baayaa\.in\b/i.test(line)) {
              errors.push(
                `${fileRel}:${idx + 1}: legacy aayaa.in URL is banned; use AppConstants.WEB_HOME_URL or SERVER_BASE`,
              )
            }
          })
        }
      }
    }
  }

  return errors
}

if (import.meta.main) {
  const strictWave1 = process.argv.includes('--strict-wave1')
  const root = path.resolve(import.meta.dir, '..')
  const warnings: string[] = []
  const errors = runGuardrailChecks(root, { strictWave1, warnings })
  for (const warn of warnings) {
    console.warn(`WARN: ${warn}`)
  }
  if (errors.length > 0) {
    console.error(`Guardrail check failed (${errors.length} violation${errors.length === 1 ? '' : 's'}):`)
    for (const err of errors) console.error(`  - ${err}`)
    process.exit(1)
  }
  console.log(
    strictWave1
      ? 'Guardrails passed (strict Wave 1): all architecture, contract, security, and parity invariants hold.'
      : 'Guardrails passed: all architecture, token, logging, and doc invariants hold.',
  )
}
