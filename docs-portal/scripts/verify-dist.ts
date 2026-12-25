import { createHash } from 'node:crypto'
import { existsSync, readdirSync, readFileSync, rmSync, mkdtempSync, statSync } from 'node:fs'
import os from 'node:os'
import path from 'node:path'

const PORTAL_ROOT = path.resolve(import.meta.dir, '..')
const REPO_ROOT = path.resolve(PORTAL_ROOT, '..')
const DIST_DIR = path.join(PORTAL_ROOT, 'dist')

const MIME_TYPES: Record<string, string> = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.woff2': 'font/woff2',
  '.pdf': 'application/pdf',
  '.yaml': 'application/yaml; charset=utf-8',
  '.yml': 'application/yaml; charset=utf-8',
  '.txt': 'text/plain; charset=utf-8',
  '.xml': 'application/xml; charset=utf-8',
  '.pf_meta': 'application/octet-stream',
  '.pf_fragment': 'application/octet-stream',
  '.pf_index': 'application/octet-stream',
  '.pagefind': 'application/octet-stream',
}

function sha256Buffer(buf: Uint8Array): string {
  return createHash('sha256').update(buf).digest('hex')
}

function walkFiles(dir: string, out: string[] = []): string[] {
  for (const entry of readdirSync(dir)) {
    const full = path.join(dir, entry)
    const stat = statSync(full)
    if (stat.isDirectory()) walkFiles(full, out)
    else out.push(full)
  }
  return out
}

function resolveDistPath(urlPath: string): string | null {
  const clean = decodeURIComponent(urlPath.split('#')[0].split('?')[0])
  const rel = clean.replace(/^\/+/, '')
  const direct = path.join(DIST_DIR, rel)
  if (existsSync(direct) && statSync(direct).isFile()) return direct
  const asIndex = path.join(DIST_DIR, rel, 'index.html')
  if (existsSync(asIndex) && statSync(asIndex).isFile()) return asIndex
  return null
}

type LiveCounts = {
  openapiPaths: number
  openapiOps: number
  openapiMethods: Record<string, number>
  mysqlBaselineTables: number
  mysqlMigrationCount: number
  mysqlNewTables: number
  mysqlTotalTables: number
  phpRouteHandlers: number
}

function computeLiveCounts(): LiveCounts {
  const specText = readFileSync(path.join(REPO_ROOT, 'spec', 'openapi', 'aya-v1.yaml'), 'utf8')
  const specLines = specText.split(/\r?\n/)
  const methods = new Set(['get', 'post', 'put', 'patch', 'delete', 'head', 'options', 'trace'])
  let inPaths = false
  let openapiPaths = 0
  let openapiOps = 0
  const openapiMethods: Record<string, number> = {}
  for (const line of specLines) {
    if (/^paths:\s*$/.test(line)) {
      inPaths = true
      continue
    }
    if (inPaths && /^\S/.test(line) && !line.startsWith('#')) {
      inPaths = false
      continue
    }
    if (!inPaths) continue
    if (/^  \/[^:\s]*:\s*$/.test(line) || /^  "\/[^"]*":\s*$/.test(line) || /^  '\/[^']*':\s*$/.test(line)) {
      openapiPaths += 1
    } else {
      const m = line.match(/^    ([a-z]+):\s*$/)
      if (m && methods.has(m[1])) {
        openapiOps += 1
        openapiMethods[m[1]] = (openapiMethods[m[1]] ?? 0) + 1
      }
    }
  }

  const createTableRe = /^\s*CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?`?([a-zA-Z0-9_]+)`?/gim
  const baselineSql = readFileSync(
    path.join(REPO_ROOT, 'stacks', 'db', 'mysql', 'schema', '00_baseline_structure.sql'),
    'utf8',
  )
  const baselineTables = new Set([...baselineSql.matchAll(createTableRe)].map((m) => m[1]))

  const migDir = path.join(REPO_ROOT, 'stacks', 'db', 'mysql', 'migrations')
  const migFiles = readdirSync(migDir)
    .filter((f) => f.endsWith('.sql'))
    .sort()

  const seenPrefixes = new Map<string, string>()
  for (const f of migFiles) {
    const prefixMatch = f.match(/^(\d+)_/)
    if (!prefixMatch) continue
    const prefix = prefixMatch[1]
    const prev = seenPrefixes.get(prefix)
    if (prev) {
      throw new Error(`MySQL migration prefix collision detected: "${prev}" and "${f}" both start with ${prefix}_`)
    }
    seenPrefixes.set(prefix, f)
  }

  const allTables = new Set(baselineTables)
  let mysqlNewTables = 0
  for (const f of migFiles) {
    const sql = readFileSync(path.join(migDir, f), 'utf8')
    for (const m of sql.matchAll(createTableRe)) {
      if (!allTables.has(m[1])) {
        allTables.add(m[1])
        mysqlNewTables += 1
      }
    }
  }

  const bootstrapPhp = readFileSync(
    path.join(REPO_ROOT, 'stacks', 'backend', 'php', 'src', 'AppBootstrap.php'),
    'utf8',
  )
  const routeCalls = [...bootstrapPhp.matchAll(/->\s*(get|post|put|patch|delete|any|map|options)\s*\(/gi)]

  if (openapiPaths <= 0 || openapiOps <= 0 || baselineTables.size <= 0 || routeCalls.length <= 0) {
    throw new Error('Failed to compute valid non-zero live counts from repository files')
  }

  return {
    openapiPaths,
    openapiOps,
    openapiMethods,
    mysqlBaselineTables: baselineTables.size,
    mysqlMigrationCount: migFiles.length,
    mysqlNewTables,
    mysqlTotalTables: allTables.size,
    phpRouteHandlers: routeCalls.length,
  }
}

function parseHeadersFile(headersPath: string): { globalCsp: string | null; sections: Map<string, Map<string, string>> } {
  const sections = new Map<string, Map<string, string>>()
  const text = readFileSync(headersPath, 'utf8')
  let currentPattern: string | null = null
  for (const rawLine of text.split(/\r?\n/)) {
    const trimmed = rawLine.trim()
    if (!trimmed || trimmed.startsWith('#')) continue
    if (!rawLine.startsWith(' ') && !rawLine.startsWith('\t')) {
      currentPattern = trimmed
      if (!sections.has(currentPattern)) sections.set(currentPattern, new Map())
      continue
    }
    if (!currentPattern) continue
    const sepIdx = trimmed.indexOf(':')
    if (sepIdx === -1) continue
    const name = trimmed.slice(0, sepIdx).trim().toLowerCase()
    const value = trimmed.slice(sepIdx + 1).trim()
    sections.get(currentPattern)!.set(name, value)
  }
  const globalCsp = sections.get('/*')?.get('content-security-policy') ?? null
  return { globalCsp, sections }
}

function assertHeadersFile(): { globalCsp: string; sections: Map<string, Map<string, string>> } {
  const headersPath = path.join(DIST_DIR, '_headers')
  if (!existsSync(headersPath)) {
    throw new Error('Missing built artifact: dist/_headers')
  }
  const parsed = parseHeadersFile(headersPath)
  if (!parsed.globalCsp) {
    throw new Error('dist/_headers is missing Content-Security-Policy on /*')
  }
  const pdfHeaders = parsed.sections.get('/pdf/*.pdf')
  const pdfCacheControl = pdfHeaders?.get('cache-control') ?? ''
  if (!pdfCacheControl.includes('max-age=86400')) {
    throw new Error(`dist/_headers /pdf/*.pdf must include Cache-Control max-age=86400 (got "${pdfCacheControl}")`)
  }
  process.stdout.write(`_headers check passed (CSP present on /*, /pdf/*.pdf Cache-Control="${pdfCacheControl}").\n`)
  return { globalCsp: parsed.globalCsp, sections: parsed.sections }
}

function assertCountParity(counts: LiveCounts): void {
  const llmsPath = path.join(DIST_DIR, 'llms.txt')
  if (!existsSync(llmsPath)) {
    throw new Error('Missing built artifact: dist/llms.txt')
  }
  const llmsText = readFileSync(llmsPath, 'utf8').trim()
  if (llmsText.length === 0) {
    throw new Error('dist/llms.txt is empty')
  }

  const stalePatterns: Array<{ label: string; regex: RegExp }> = [
    { label: 'stale 383 tables count', regex: /`?383`?\s+tables\b/i },
    { label: 'stale 228 OpenAPI paths count', regex: /`?228`?\s+(?:OpenAPI\s+)?paths\b/i },
    { label: 'stale 404 OpenAPI operations count', regex: /`?404`?\s+operations\b/i },
    { label: 'stale 415 PHP route handlers count', regex: /`?415`?\s+(?:Slim\s+4\s+|PHP\s+|live\s+)?(?:route\s+)?(?:handlers|registrations|routes)\b/i },
    { label: 'stale 001..011 migration range', regex: /`?001`?\.\.`?011\b/ },
    { label: 'stale 012_< collision text', regex: /012_</ },
  ]

  const srcTextExts = new Set(['.md', '.mdx', '.astro', '.ts', '.js', '.mjs', '.css'])
  const docsSrcFiles = walkFiles(path.join(PORTAL_ROOT, 'src')).filter((f) =>
    srcTextExts.has(path.extname(f).toLowerCase()),
  )
  const matrixPath = path.join(REPO_ROOT, 'docs', 'project', 'MATRIX.md')
  const routeInvPath = path.join(REPO_ROOT, 'stacks', 'backend', 'php', 'ROUTE_INVENTORY.md')

  const targets: Array<{ label: string; path: string; text: string }> = [
    ...docsSrcFiles.map((f) => ({
      label: path.relative(REPO_ROOT, f).split(path.sep).join('/'),
      path: f,
      text: readFileSync(f, 'utf8'),
    })),
    { label: 'docs-portal/dist/llms.txt', path: llmsPath, text: llmsText },
    { label: 'docs/project/MATRIX.md', path: matrixPath, text: readFileSync(matrixPath, 'utf8') },
    { label: 'stacks/backend/php/ROUTE_INVENTORY.md', path: routeInvPath, text: readFileSync(routeInvPath, 'utf8') },
  ]

  const errors: string[] = []
  for (const target of targets) {
    for (const pat of stalePatterns) {
      const m = target.text.match(pat.regex)
      if (m) {
        errors.push(`${target.label}: matched ${pat.label} ("${m[0]}")`)
      }
    }
  }

  const mustContain = (label: string, text: string, needed: Array<[string, string | number]>) => {
    for (const [desc, value] of needed) {
      const needle = String(value)
      if (!new RegExp(`\\b${needle}\\b`).test(text)) {
        errors.push(`${label}: missing live ${desc} (${needle})`)
      }
    }
  }

  mustContain('docs-portal/dist/llms.txt', llmsText, [
    ['OpenAPI paths', counts.openapiPaths],
    ['OpenAPI operations', counts.openapiOps],
    ['MySQL total tables', counts.mysqlTotalTables],
    ['MySQL migration count', counts.mysqlMigrationCount],
    ['PHP route handlers', counts.phpRouteHandlers],
  ])

  const matrixText = readFileSync(matrixPath, 'utf8')
  mustContain('docs/project/MATRIX.md', matrixText, [
    ['OpenAPI paths', counts.openapiPaths],
    ['OpenAPI operations', counts.openapiOps],
    ['MySQL total tables', counts.mysqlTotalTables],
    ['MySQL baseline tables', counts.mysqlBaselineTables],
    ['MySQL new migration tables', counts.mysqlNewTables],
    ['PHP route handlers', counts.phpRouteHandlers],
  ])

  const routeInvFull = readFileSync(routeInvPath, 'utf8')
  const historyIdx = routeInvFull.indexOf('## Historical Wave 1 Baseline Audit')
  const routeInvLive = historyIdx >= 0 ? routeInvFull.slice(0, historyIdx) : routeInvFull
  mustContain('stacks/backend/php/ROUTE_INVENTORY.md (live section)', routeInvLive, [
    ['OpenAPI paths', counts.openapiPaths],
    ['OpenAPI operations', counts.openapiOps],
    ['PHP route handlers', counts.phpRouteHandlers],
  ])

  const docsSrcCombined = docsSrcFiles.map((f) => readFileSync(f, 'utf8')).join('\n')
  mustContain('docs-portal/src/', docsSrcCombined, [
    ['OpenAPI paths', counts.openapiPaths],
    ['OpenAPI operations', counts.openapiOps],
    ['MySQL total tables', counts.mysqlTotalTables],
    ['MySQL baseline tables', counts.mysqlBaselineTables],
    ['MySQL new migration tables', counts.mysqlNewTables],
    ['PHP route handlers', counts.phpRouteHandlers],
  ])

  if (errors.length > 0) {
    throw new Error(`Count-parity check failed:\n  - ${errors.join('\n  - ')}`)
  }

  process.stdout.write(
    `Count-parity check passed: OpenAPI ${counts.openapiPaths} paths / ${counts.openapiOps} ops, MySQL ${counts.mysqlTotalTables} tables (${counts.mysqlBaselineTables} baseline + ${counts.mysqlNewTables} in ${counts.mysqlMigrationCount} migrations), PHP ${counts.phpRouteHandlers} handlers.\n`,
  )
}

function startStaticServer(cspHeader: string): ReturnType<typeof Bun.serve> {
  return Bun.serve({
    hostname: '127.0.0.1',
    port: 0,
    fetch(req) {
      const url = new URL(req.url)
      const filePath = resolveDistPath(url.pathname)
      if (!filePath) {
        return new Response('Not Found', { status: 404 })
      }
      const ext = path.extname(filePath).toLowerCase()
      const contentType = MIME_TYPES[ext] ?? 'application/octet-stream'
      return new Response(Bun.file(filePath), {
        status: 200,
        headers: {
          'Content-Type': contentType,
          'Content-Security-Policy': cspHeader,
        },
      })
    },
  })
}

function assertDistArtifacts(): void {
  const requiredFiles = [
    'index.html',
    'api-reference/index.html',
    'guides/index.html',
    'guides/school-onboarding/index.html',
    'guides/role-guides/index.html',
    'guides/developer-setup/index.html',
    'guides/database-reference/index.html',
    'reference/contract-and-env/index.html',
    'reference/self-hosting/index.html',
    'reference/services-and-privacy/index.html',
    'openapi/aya-v1.yaml',
    'vendor/scalar/standalone.js',
    'pagefind/pagefind.js',
    'pagefind/pagefind-entry.json',
    'fonts/SchibstedGrotesk-VF.woff2',
    'fonts/PlusJakartaSans-Regular.woff2',
    'fonts/Inter-Regular.woff2',
    'brand/aya-lockup-light.svg',
    'brand/aya-lockup-dark.svg',
    'brand/aya-kolam-display.svg',
    '_headers',
    'llms.txt',
    'pdf/aya-7-day-school-onboarding.pdf',
    'pdf/aya-role-quick-start-guide.pdf',
    'pdf/aya-database-reference.pdf',
    'pdf/aya-developer-setup-guide.pdf',
  ]
  for (const rel of requiredFiles) {
    const abs = path.join(DIST_DIR, rel)
    if (!existsSync(abs)) {
      throw new Error(`Missing built artifact: dist/${rel}`)
    }
  }
}

function assertNoCdnAndValidLinks(): void {
  const files = walkFiles(DIST_DIR)
  const bannedCdnPatterns = ['cdn.jsdelivr.net', 'fonts.googleapis.com', 'fonts.gstatic.com', 'unpkg.com']
  const brokenLinks: string[] = []
  let checkedLinks = 0

  for (const file of files) {
    const rel = path.relative(DIST_DIR, file).split(path.sep).join('/')
    const ext = path.extname(file).toLowerCase()
    if (!['.html', '.css', '.js', '.mjs'].includes(ext)) continue
    const text = readFileSync(file, 'utf8')

    for (const cdn of bannedCdnPatterns) {
      if (text.includes(cdn)) {
        throw new Error(`Banned third-party CDN URL "${cdn}" found in dist/${rel}`)
      }
    }

    if (rel !== 'vendor/scalar/standalone.js' && text.includes('proxy.scalar.com')) {
      throw new Error(`Unexpected proxy.scalar.com reference in dist/${rel}`)
    }

    if (ext === '.html') {
      const pageDir = path.posix.dirname('/' + rel)
      const attrRe = /\b(?:href|src)=["']([^"']+)["']/g
      for (const m of text.matchAll(attrRe)) {
        const rawTarget = m[1].trim()
        if (
          !rawTarget ||
          rawTarget.startsWith('#') ||
          rawTarget.startsWith('http://') ||
          rawTarget.startsWith('https://') ||
          rawTarget.startsWith('mailto:') ||
          rawTarget.startsWith('tel:') ||
          rawTarget.startsWith('data:') ||
          rawTarget.startsWith('javascript:')
        ) {
          continue
        }
        checkedLinks += 1
        const normalized = rawTarget.startsWith('/')
          ? rawTarget
          : path.posix.normalize(path.posix.join(pageDir, rawTarget))
        const resolved = resolveDistPath(normalized)
        if (!resolved) {
          brokenLinks.push(`dist/${rel} -> "${rawTarget}" (resolved "${normalized}")`)
        }
      }
    }
  }

  if (brokenLinks.length > 0) {
    throw new Error(`Broken internal links in dist/:\n  - ${brokenLinks.join('\n  - ')}`)
  }

  const apiRefHtml = readFileSync(path.join(DIST_DIR, 'api-reference/index.html'), 'utf8')
  for (const needle of ['telemetry: false', "proxyUrl: ''", 'disabled: true', "theme: 'none'"]) {
    if (!apiRefHtml.includes(needle)) {
      throw new Error(`api-reference/index.html missing required Scalar guardrail option: ${needle}`)
    }
  }

  process.stdout.write(`Static link & CDN check passed (${checkedLinks} local asset/route refs, 0 broken, 0 CDN URLs).\n`)
}

async function verifyHttpRoutesAndHashes(baseUrl: string): Promise<void> {
  const routes = [
    '/',
    '/guides/',
    '/guides/school-onboarding/',
    '/guides/role-guides/',
    '/guides/developer-setup/',
    '/guides/database-reference/',
    '/tools/csv-validator/',
    '/reference/contract-and-env/',
    '/reference/self-hosting/',
    '/reference/services-and-privacy/',
    '/api-reference/',
  ]

  for (const route of routes) {
    const res = await fetch(`${baseUrl}${route}`)
    if (res.status !== 200) {
      throw new Error(`HTTP ${res.status} on ${route}`)
    }
    const html = await res.text()
    if (!html.includes('<!doctype html') && !html.includes('<!DOCTYPE html')) {
      throw new Error(`Route ${route} did not return HTML`)
    }
  }

  const pdfNames = [
    'aya-7-day-school-onboarding.pdf',
    'aya-role-quick-start-guide.pdf',
    'aya-database-reference.pdf',
    'aya-developer-setup-guide.pdf',
  ]
  for (const name of pdfNames) {
    const res = await fetch(`${baseUrl}/pdf/${name}`)
    if (res.status !== 200) {
      throw new Error(`HTTP ${res.status} on /pdf/${name}`)
    }
    const ct = res.headers.get('content-type') ?? ''
    if (!ct.includes('application/pdf')) {
      throw new Error(`Unexpected Content-Type "${ct}" for /pdf/${name}`)
    }
    const bytes = new Uint8Array(await res.arrayBuffer())
    const header = new TextDecoder().decode(bytes.slice(0, 5))
    if (header !== '%PDF-') {
      throw new Error(`Invalid PDF magic bytes "${header}" on /pdf/${name}`)
    }
    const srcBytes = readFileSync(path.join(REPO_ROOT, 'docs', 'guides', 'pdf', name))
    if (sha256Buffer(bytes) !== sha256Buffer(srcBytes)) {
      throw new Error(`SHA-256 mismatch for /pdf/${name}`)
    }
  }

  const specRes = await fetch(`${baseUrl}/openapi/aya-v1.yaml`)
  if (specRes.status !== 200) {
    throw new Error(`HTTP ${specRes.status} on /openapi/aya-v1.yaml`)
  }
  const specBytes = new Uint8Array(await specRes.arrayBuffer())
  const srcSpecBytes = readFileSync(path.join(REPO_ROOT, 'spec', 'openapi', 'aya-v1.yaml'))
  if (sha256Buffer(specBytes) !== sha256Buffer(srcSpecBytes)) {
    throw new Error('SHA-256 mismatch for /openapi/aya-v1.yaml')
  }

  const llmsRes = await fetch(`${baseUrl}/llms.txt`)
  if (llmsRes.status !== 200) {
    throw new Error(`HTTP ${llmsRes.status} on /llms.txt`)
  }
  const llmsText = (await llmsRes.text()).trim()
  if (!llmsText) {
    throw new Error('/llms.txt returned empty response body')
  }

  const pfJsRes = await fetch(`${baseUrl}/pagefind/pagefind.js`)
  const pfEntryRes = await fetch(`${baseUrl}/pagefind/pagefind-entry.json`)
  if (pfJsRes.status !== 200 || pfEntryRes.status !== 200) {
    throw new Error('Pagefind assets missing from HTTP preview')
  }
  const pfEntry = (await pfEntryRes.json()) as { languages?: Record<string, { page_count?: number }> }
  const totalPages = Object.values(pfEntry.languages ?? {}).reduce(
    (sum, lang) => sum + (lang.page_count ?? 0),
    0,
  )
  if (totalPages < 8) {
    throw new Error(`Expected >= 8 indexed Pagefind pages, got ${totalPages}`)
  }

  process.stdout.write(
    `HTTP check passed: 10 routes HTTP 200, 4 PDFs (%PDF- + SHA-256 verified), OpenAPI SHA-256 verified, Pagefind indexed ${totalPages} pages.\n`,
  )
}

type CdpPending = {
  resolve: (value: unknown) => void
  reject: (err: Error) => void
}

async function runHeadlessChromeCheck(baseUrl: string): Promise<void> {
  const chromePath = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'
  if (!existsSync(chromePath)) {
    throw new Error(`Google Chrome binary not found at ${chromePath}`)
  }

  const userDataDir = mkdtempSync(path.join(os.tmpdir(), 'aya-docs-chrome-'))
  const debugPort = 39222 + Math.floor(Math.random() * 1000)
  const proc = Bun.spawn(
    [
      chromePath,
      '--headless=new',
      '--no-sandbox',
      '--disable-gpu',
      `--remote-debugging-port=${debugPort}`,
      `--user-data-dir=${userDataDir}`,
      'about:blank',
    ],
    { stdout: 'ignore', stderr: 'ignore' },
  )

  let ws: WebSocket | null = null
  try {
    let targetWsUrl = ''
    for (let attempt = 0; attempt < 40; attempt += 1) {
      await Bun.sleep(150)
      try {
        const targets = (await (await fetch(`http://127.0.0.1:${debugPort}/json/list`)).json()) as Array<{
          type: string
          webSocketDebuggerUrl?: string
        }>
        const page = targets.find((t) => t.type === 'page' && t.webSocketDebuggerUrl)
        if (page?.webSocketDebuggerUrl) {
          targetWsUrl = page.webSocketDebuggerUrl
          break
        }
      } catch {
        // Chrome still starting
      }
    }
    if (!targetWsUrl) {
      throw new Error('Timed out waiting for headless Chrome DevTools endpoint')
    }

    ws = new WebSocket(targetWsUrl)
    await new Promise<void>((resolve, reject) => {
      ws!.addEventListener('open', () => resolve())
      ws!.addEventListener('error', () => reject(new Error('Failed to open CDP WebSocket')))
    })

    let nextId = 1
    const pending = new Map<number, CdpPending>()
    const consoleErrors: string[] = []
    const pageErrors: string[] = []
    const cspViolations: string[] = []
    const externalUrls: string[] = []
    const failedLocalRequests: string[] = []
    const requestUrls = new Map<string, string>()

    ws.addEventListener('message', (event) => {
      const msg = JSON.parse(String(event.data)) as {
        id?: number
        result?: unknown
        error?: { message?: string }
        method?: string
        params?: Record<string, unknown>
      }
      if (typeof msg.id === 'number') {
        const entry = pending.get(msg.id)
        if (entry) {
          pending.delete(msg.id)
          if (msg.error) entry.reject(new Error(msg.error.message ?? 'CDP error'))
          else entry.resolve(msg.result)
        }
        return
      }
      if (msg.method === 'Runtime.consoleAPICalled') {
        const type = String(msg.params?.type ?? '')
        if (type === 'error') {
          const args = (msg.params?.args as Array<{ value?: unknown; description?: string }> | undefined) ?? []
          consoleErrors.push(args.map((a) => a.description ?? String(a.value ?? '')).join(' '))
        }
      } else if (msg.method === 'Log.entryAdded') {
        const entry = msg.params?.entry as { source?: string; level?: string; text?: string } | undefined
        if (entry?.source === 'security' || (entry?.text && /content security policy/i.test(entry.text))) {
          cspViolations.push(entry.text ?? 'Security/CSP violation')
        } else if (entry?.level === 'error') {
          consoleErrors.push(`[${entry.source ?? 'log'}] ${entry.text ?? ''}`)
        }
      } else if (msg.method === 'Runtime.exceptionThrown') {
        const details = msg.params?.exceptionDetails as { text?: string; exception?: { description?: string } }
        pageErrors.push(details?.exception?.description ?? details?.text ?? 'Unknown page exception')
      } else if (msg.method === 'Network.requestWillBeSent') {
        const reqId = String(msg.params?.requestId ?? '')
        const req = msg.params?.request as { url?: string } | undefined
        const reqUrl = req?.url ?? ''
        requestUrls.set(reqId, reqUrl)
        if (reqUrl.startsWith('http://') || reqUrl.startsWith('https://')) {
          if (!reqUrl.startsWith(baseUrl)) {
            externalUrls.push(reqUrl)
          }
        }
      } else if (msg.method === 'Network.loadingFailed') {
        const reqId = String(msg.params?.requestId ?? '')
        const reqUrl = requestUrls.get(reqId) ?? reqId
        const errText = String(msg.params?.errorText ?? 'failed')
        failedLocalRequests.push(`${reqUrl} (${errText})`)
      } else if (msg.method === 'Network.responseReceived') {
        const res = msg.params?.response as { url?: string; status?: number } | undefined
        if (res?.url?.startsWith(baseUrl) && (res.status ?? 0) >= 400) {
          failedLocalRequests.push(`${res.url} (HTTP ${res.status})`)
        }
      }
    })

    const cdp = (method: string, params: Record<string, unknown> = {}): Promise<unknown> => {
      const id = nextId++
      return new Promise((resolve, reject) => {
        pending.set(id, { resolve, reject })
        ws!.send(JSON.stringify({ id, method, params }))
      })
    }

    await cdp('Page.enable')
    await cdp('Runtime.enable')
    await cdp('Network.enable')
    await cdp('Log.enable')

    const evalJs = async <T>(expression: string): Promise<T> => {
      const out = (await cdp('Runtime.evaluate', {
        expression,
        returnByValue: true,
        awaitPromise: true,
      })) as { result?: { value?: T }; exceptionDetails?: { text?: string } }
      if (out.exceptionDetails) {
        throw new Error(`JS evaluation error: ${out.exceptionDetails.text ?? 'unknown'}`)
      }
      return out.result?.value as T
    }

    // 1. Check Starlight home & guides
    for (const route of ['/', '/guides/']) {
      await cdp('Page.navigate', { url: `${baseUrl}${route}` })
      await Bun.sleep(600)
      const info = await evalJs<{ title: string; bg: string; hasLogo: boolean }>(`(() => ({
        title: document.title,
        bg: getComputedStyle(document.body).backgroundColor,
        hasLogo: document.images.length > 0
      }))()`)
      if (!info.title.includes('Aya School')) {
        throw new Error(`Unexpected title on ${route}: ${info.title}`)
      }
    }

    // 2. Check /guides/school-onboarding/ renders "Copy page as Markdown" button visibly
    await cdp('Page.navigate', { url: `${baseUrl}/guides/school-onboarding/` })
    let copyBtnVisible = false
    for (let i = 0; i < 30; i += 1) {
      await Bun.sleep(150)
      copyBtnVisible = await evalJs<boolean>(`(() => {
        const buttons = Array.from(document.querySelectorAll('button'));
        const btn = buttons.find((b) => /copy page as markdown/i.test((b.textContent || '') + ' ' + (b.getAttribute('aria-label') || '')));
        if (!btn) return false;
        const rect = btn.getBoundingClientRect();
        const style = getComputedStyle(btn);
        return rect.width > 0 && rect.height > 0 && style.display !== 'none' && style.visibility !== 'hidden' && style.opacity !== '0';
      })()`)
      if (copyBtnVisible) break
    }
    if (!copyBtnVisible) {
      throw new Error('Headless Chrome did not find a visible "Copy page as Markdown" button on /guides/school-onboarding/')
    }

    // 2b. Check /tools/csv-validator/ loads sample file locally with exact counts
    await cdp('Page.navigate', { url: `${baseUrl}/tools/csv-validator/` })
    let csvReady = false
    for (let i = 0; i < 30; i += 1) {
      await Bun.sleep(150)
      csvReady = await evalJs<boolean>(`Boolean(document.getElementById('aya-csv-sample'))`)
      if (csvReady) break
    }
    if (!csvReady) {
      throw new Error('CSV validator sample button did not mount on /tools/csv-validator/')
    }
    const csvStats = await evalJs<{ total: string; ready: string; warn: string; err: string; hidden: boolean }>(`(() => {
      document.getElementById('aya-csv-sample')?.click();
      return {
        total: document.getElementById('stat-total')?.textContent || '',
        ready: document.getElementById('stat-ready')?.textContent || '',
        warn: document.getElementById('stat-warn')?.textContent || '',
        err: document.getElementById('stat-err')?.textContent || '',
        hidden: Boolean(document.getElementById('aya-csv-results')?.hasAttribute('hidden')),
      };
    })()`)
    if (csvStats.hidden || csvStats.total !== '5' || csvStats.ready !== '2' || csvStats.warn !== '2' || csvStats.err !== '1') {
      throw new Error(`CSV validator unexpected sample counts: ${JSON.stringify(csvStats)}`)
    }

    // 3. Check /api-reference/ Scalar rendering + theme toggle + zero external requests
    await cdp('Page.navigate', { url: `${baseUrl}/api-reference/` })
    let scalarReady = false
    for (let i = 0; i < 40; i += 1) {
      await Bun.sleep(200)
      const text = await evalJs<string>(
        `document.getElementById('scalar-root')?.innerText ?? ''`,
      )
      if (text.includes('Aya Unified Campus API') && text.includes('/api/v1/health')) {
        scalarReady = true
        break
      }
    }
    if (!scalarReady) {
      throw new Error('Scalar did not render "Aya Unified Campus API" and "/api/v1/health" in #scalar-root')
    }

    // Verify theme toggle updates data-theme & localStorage['starlight-theme']
    const themeToggleResult = await evalJs<{ before: string; after: string; stored: string | null }>(`(() => {
      const before = document.documentElement.dataset.theme || '';
      document.getElementById('aya-theme-toggle')?.click();
      return {
        before,
        after: document.documentElement.dataset.theme || '',
        stored: localStorage.getItem('starlight-theme'),
      };
    })()`)
    if (!themeToggleResult.before || themeToggleResult.before === themeToggleResult.after) {
      throw new Error(`Theme toggle on /api-reference/ did not flip theme: ${JSON.stringify(themeToggleResult)}`)
    }

    if (externalUrls.length > 0) {
      throw new Error(`Unexpected outbound third-party requests:\n  - ${externalUrls.join('\n  - ')}`)
    }
    if (failedLocalRequests.length > 0) {
      throw new Error(`Failed local requests:\n  - ${failedLocalRequests.join('\n  - ')}`)
    }
    if (cspViolations.length > 0) {
      throw new Error(`CSP violations in headless Chrome:\n  - ${cspViolations.join('\n  - ')}`)
    }
    if (consoleErrors.length > 0) {
      throw new Error(`Console errors in headless Chrome:\n  - ${consoleErrors.join('\n  - ')}`)
    }
    if (pageErrors.length > 0) {
      throw new Error(`Uncaught page errors in headless Chrome:\n  - ${pageErrors.join('\n  - ')}`)
    }

    process.stdout.write(
      `Headless Chrome verification passed: Copy-as-Markdown button visible on /guides/school-onboarding/, Scalar rendered "Aya Unified Campus API" + "/api/v1/health", theme toggled (${themeToggleResult.before} -> ${themeToggleResult.after}), 0 external requests, 0 CSP/console/page errors.\n`,
    )
  } finally {
    ws?.close()
    proc.kill()
    await proc.exited
    rmSync(userDataDir, { recursive: true, force: true })
  }
}

async function main(): Promise<void> {
  const counts = computeLiveCounts()
  assertDistArtifacts()
  const { globalCsp } = assertHeadersFile()
  assertCountParity(counts)
  assertNoCdnAndValidLinks()

  const server = startStaticServer(globalCsp)
  const baseUrl = `http://127.0.0.1:${server.port}`
  try {
    await verifyHttpRoutesAndHashes(baseUrl)
    await runHeadlessChromeCheck(baseUrl)
  } finally {
    server.stop(true)
  }

  process.stdout.write('ALL docs-portal verification checks passed.\n')
}

main().catch((err) => {
  process.stderr.write(`${err instanceof Error ? err.stack ?? err.message : String(err)}\n`)
  process.exit(1)
})
