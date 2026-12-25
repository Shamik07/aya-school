import {
  copyFileSync,
  existsSync,
  mkdirSync,
  readdirSync,
  readFileSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs'
import path from 'node:path'

const PORTAL_ROOT = path.resolve(import.meta.dir, '..')
const REPO_ROOT = path.resolve(PORTAL_ROOT, '..')
const PUBLIC_DIR = path.join(PORTAL_ROOT, 'public')
const DOCS_SRC_DIR = path.join(PORTAL_ROOT, 'src', 'content', 'docs')
const SITE_ORIGIN = 'https://docs.aya.shamik.app'

interface LiveCounts {
  openApiPaths: number
  openApiOps: number
  mysqlBaseTables: number
  mysqlNewMigrationTables: number
  mysqlTotalTables: number
  mysqlMigrationCount: number
  mysqlMigrationRange: string
  phpRoutes: number
}

interface DocPageEntry {
  relSource: string
  slug: string
  url: string
  rawUrl: string
  title: string
  description: string
  section: string
}

function ensureDir(dir: string): void {
  mkdirSync(dir, { recursive: true })
}

function resetDir(dir: string): void {
  if (existsSync(dir)) {
    rmSync(dir, { recursive: true, force: true })
  }
  mkdirSync(dir, { recursive: true })
}

function copyRequiredFile(src: string, dest: string): void {
  if (!existsSync(src)) {
    throw new Error(`Missing required source asset: ${path.relative(REPO_ROOT, src)}`)
  }
  ensureDir(path.dirname(dest))
  copyFileSync(src, dest)
}

function copyDirRecursive(srcDir: string, destDir: string): number {
  if (!existsSync(srcDir)) {
    throw new Error(`Missing required source directory: ${path.relative(REPO_ROOT, srcDir)}`)
  }
  resetDir(destDir)
  let count = 0
  for (const entry of readdirSync(srcDir)) {
    if (entry === '.DS_Store') continue
    const srcPath = path.join(srcDir, entry)
    const destPath = path.join(destDir, entry)
    const stat = statSync(srcPath)
    if (stat.isDirectory()) {
      count += copyDirRecursive(srcPath, destPath)
    } else {
      copyFileSync(srcPath, destPath)
      count += 1
    }
  }
  return count
}

function computeLiveCounts(): LiveCounts {
  // OpenAPI 3.1 paths & operations
  const openApiPath = path.join(REPO_ROOT, 'spec', 'openapi', 'aya-v1.yaml')
  const openApiRaw = readFileSync(openApiPath, 'utf8')
  const pathsSection = openApiRaw.split(/^paths:\s*$/m)[1]?.split(/^[a-zA-Z0-9_-]+:/m)[0] ?? ''
  const openApiPaths = [...pathsSection.matchAll(/^  (\/[^:\s]+):\s*$/gm)].length
  const openApiOps = [...pathsSection.matchAll(/^    (get|post|put|patch|delete|options|head):\s*$/gm)].length

  // MySQL baseline + migration tables
  const baseSqlPath = path.join(REPO_ROOT, 'stacks', 'db', 'mysql', 'schema', '00_baseline_structure.sql')
  const baseSql = readFileSync(baseSqlPath, 'utf8')
  const tableRe = /CREATE TABLE\s+(?:IF NOT EXISTS\s+)?`?([a-zA-Z0-9_]+)`?/gi
  const baseTables = new Set([...baseSql.matchAll(tableRe)].map((m) => m[1]))
  const migDir = path.join(REPO_ROOT, 'stacks', 'db', 'mysql', 'migrations')
  const migFiles = readdirSync(migDir)
    .filter((f) => f.endsWith('.sql'))
    .sort()
  const allTables = new Set(baseTables)
  const newMigTables = new Set<string>()
  for (const file of migFiles) {
    const sql = readFileSync(path.join(migDir, file), 'utf8')
    for (const match of sql.matchAll(tableRe)) {
      if (!baseTables.has(match[1])) {
        newMigTables.add(match[1])
      }
      allTables.add(match[1])
    }
  }
  const firstPrefix = migFiles[0]?.match(/^(\d+)/)?.[1] ?? '001'
  const lastPrefix = migFiles[migFiles.length - 1]?.match(/^(\d+)/)?.[1] ?? String(migFiles.length).padStart(3, '0')

  // PHP Slim 4 route handlers
  const phpPath = path.join(REPO_ROOT, 'stacks', 'backend', 'php', 'src', 'AppBootstrap.php')
  const phpRaw = readFileSync(phpPath, 'utf8')
  const phpRoutes = [...phpRaw.matchAll(/\$(?:app|group)->(?:get|post|put|patch|delete|map|any|options)\s*\(/g)].length

  return {
    openApiPaths,
    openApiOps,
    mysqlBaseTables: baseTables.size,
    mysqlNewMigrationTables: newMigTables.size,
    mysqlTotalTables: allTables.size,
    mysqlMigrationCount: migFiles.length,
    mysqlMigrationRange: `${firstPrefix}..${lastPrefix}`,
    phpRoutes,
  }
}

function unquoteYaml(value: string): string {
  const trimmed = value.trim()
  if (
    (trimmed.startsWith('"') && trimmed.endsWith('"')) ||
    (trimmed.startsWith("'") && trimmed.endsWith("'"))
  ) {
    return trimmed.slice(1, -1)
  }
  return trimmed
}

function parseFrontmatterAndStrip(raw: string): {
  title: string
  description: string
  isSplash: boolean
  body: string
} {
  const match = raw.match(/^---\r?\n([\s\S]*?)\r?\n---\r?\n?/)
  if (!match) {
    return { title: '', description: '', isSplash: false, body: raw.trim() }
  }
  const fm = match[1]
  const titleMatch = fm.match(/^title:\s*(.+)$/m)
  const descMatch = fm.match(/^description:\s*(.+)$/m)
  const isSplash = /^template:\s*splash\s*$/m.test(fm)
  const body = raw.slice(match[0].length).trim()
  return {
    title: titleMatch ? unquoteYaml(titleMatch[1]) : '',
    description: descMatch ? unquoteYaml(descMatch[1]) : '',
    isSplash,
    body,
  }
}

function walkDocs(dir: string, rootDir: string, out: string[] = []): string[] {
  for (const entry of readdirSync(dir)) {
    if (entry === '.DS_Store') continue
    const full = path.join(dir, entry)
    if (statSync(full).isDirectory()) {
      walkDocs(full, rootDir, out)
    } else if (entry.endsWith('.md') || entry.endsWith('.mdx')) {
      out.push(path.relative(rootDir, full).replaceAll(path.sep, '/'))
    }
  }
  return out.sort()
}

function syncRawMarkdown(): DocPageEntry[] {
  const rawDestDir = path.join(PUBLIC_DIR, 'raw')
  resetDir(rawDestDir)
  const relFiles = walkDocs(DOCS_SRC_DIR, DOCS_SRC_DIR)
  const entries: DocPageEntry[] = []

  for (const rel of relFiles) {
    if (rel === '404.md' || rel === 'index.mdx' || rel.startsWith('tools/')) continue
    const rawContent = readFileSync(path.join(DOCS_SRC_DIR, rel), 'utf8')
    const { title, description, isSplash, body } = parseFrontmatterAndStrip(rawContent)
    if (isSplash) continue

    const rawRel = rel.replace(/\.mdx?$/, '.md')
    const slug = rel.replace(/\.mdx?$/, '').replace(/\/index$/, '')
    const url = `/${slug}/`
    const rawUrl = `/raw/${rawRel}`
    const section = slug.split('/')[0] ?? 'docs'

    const destPath = path.join(rawDestDir, rawRel)
    ensureDir(path.dirname(destPath))
    const finalMd =
      title && !body.startsWith('# ') ? `# ${title}\n\n${body}\n` : `${body}\n`
    writeFileSync(destPath, finalMd, 'utf8')
    if (rel.endsWith('/index.md') || rel.endsWith('/index.mdx')) {
      writeFileSync(path.join(rawDestDir, `${slug}.md`), finalMd, 'utf8')
    }

    entries.push({
      relSource: rel,
      slug,
      url,
      rawUrl,
      title: title || slug,
      description,
      section,
    })
  }

  return entries
}

function generateLlmsTxt(entries: DocPageEntry[], pdfFiles: string[], counts: LiveCounts): void {
  const guideEntries = entries.filter((e) => e.section === 'guides')
  const refEntries = entries.filter((e) => e.section === 'reference')
  const otherEntries = entries.filter((e) => e.section !== 'guides' && e.section !== 'reference')

  const formatEntry = (e: DocPageEntry): string => {
    const desc = e.description ? `: ${e.description}` : ''
    return `- [${e.title}](${SITE_ORIGIN}${e.url}) ([Markdown](${SITE_ORIGIN}${e.rawUrl}))${desc}`
  }

  const pdfLabels: Record<string, string> = {
    'aya-7-day-school-onboarding.pdf': '7-Day School Onboarding Checklist PDF (A4 printable)',
    'aya-role-quick-start-guide.pdf': 'Role Quick-Start Guide PDF (Principals, Teachers, Parents, Students, Staff)',
    'aya-database-reference.pdf': `Database & Migrations Reference PDF (MySQL 8.4, ${counts.mysqlTotalTables} tables, ${counts.mysqlMigrationRange})`,
    'aya-developer-setup-guide.pdf': 'Developer Setup & First PR Guide PDF',
  }

  const lines: string[] = [
    '# Aya School Documentation',
    '',
    '> Official documentation, printable school guides, self-hosting handbooks, and interactive OpenAPI 3.1 reference for Aya School (Teach. Learn. Manage.).',
    '',
    '## Live Architecture Counts',
    '',
    `- OpenAPI 3.1 Contract (\`/openapi/aya-v1.yaml\`): ${counts.openApiPaths} paths, ${counts.openApiOps} operations`,
    `- MySQL 8.4 Schema: ${counts.mysqlTotalTables} total tables (${counts.mysqlBaseTables} baseline + ${counts.mysqlNewMigrationTables} across ${counts.mysqlMigrationCount} migrations ${counts.mysqlMigrationRange})`,
    `- PHP 8.4 Slim 4 Backend: ${counts.phpRoutes} registered route handlers`,
    '',
    '## AI Agent Quick Deploy (KISS)',
    '',
    'Deploy Aya School on one Ubuntu 24.04 VM (1–2 GB RAM, ports 22/80/443 only):',
    '1. `git clone --depth 1 https://github.com/Shamik07/aya-school.git /opt/aya && cd /opt/aya/deploy/self-host && sg docker -c \'./setup.sh --ghcr --domain <DOMAIN>\'`',
    '2. Pipe the admin password into `./bootstrap-school.sh --password-stdin` (creates first school + `school_admin` and prints School Connect QR).',
    '3. Verify `https://<DOMAIN>/api/v1/health` returns `"status":"ok"` and `https://<DOMAIN>/app/` returns HTTP `200`.',
    '',
    '- [Agent Deployment Runbook (DEPLOY_AGENT.md)](https://raw.githubusercontent.com/Shamik07/aya-school/main/deploy/self-host/DEPLOY_AGENT.md)',
    '- [Root LLM Index (aya.shamik.app/llms.txt)](https://aya.shamik.app/llms.txt)',
    '',
    '## School & Developer Guides',
    '',
    ...guideEntries.map(formatEntry),
    `- [CSV / UDISE+ Student List Checker](${SITE_ORIGIN}/tools/csv-validator/): Browser-local Excel CSV & UDISE+ validator (zero bytes uploaded, exports clean Aya-ready CSV)`,
    '',
    '## Reference & Operations',
    '',
    ...refEntries.map(formatEntry),
    ...(otherEntries.length ? otherEntries.map(formatEntry) : []),
    '',
    '## Printable PDFs',
    '',
    ...pdfFiles.map((file) => `- [${pdfLabels[file] ?? file}](${SITE_ORIGIN}/pdf/${file})`),
    '',
    '## Interactive API & Machine-Readable Specs',
    '',
    `- [OpenAPI 3.1 Interactive Explorer](${SITE_ORIGIN}/api-reference/): Self-hosted Scalar API explorer`,
    `- [OpenAPI 3.1 YAML Specification](${SITE_ORIGIN}/openapi/aya-v1.yaml): Raw contract file (${counts.openApiPaths} paths, ${counts.openApiOps} operations)`,
    `- [LLM Index (this file)](${SITE_ORIGIN}/llms.txt): Deterministic plain-text site index`,
    '',
    '## Official Links',
    '',
    '- [Aya School Website](https://aya.shamik.app/)',
    '- [Aya Web App (Demo & Live)](https://aya.shamik.app/app/)',
    '- [GitHub Repository](https://github.com/Shamik07/aya-school)',
    '',
  ]

  writeFileSync(path.join(PUBLIC_DIR, 'llms.txt'), lines.join('\n'), 'utf8')
}

function main(): void {
  // 1. Sync the 4 rebuilt guide PDFs
  const pdfFiles = [
    'aya-7-day-school-onboarding.pdf',
    'aya-role-quick-start-guide.pdf',
    'aya-database-reference.pdf',
    'aya-developer-setup-guide.pdf',
  ]
  const pdfDestDir = path.join(PUBLIC_DIR, 'pdf')
  resetDir(pdfDestDir)
  for (const file of pdfFiles) {
    copyRequiredFile(
      path.join(REPO_ROOT, 'docs', 'guides', 'pdf', file),
      path.join(pdfDestDir, file),
    )
  }

  // 2. Sync OpenAPI 3.1 contract
  const openApiDestDir = path.join(PUBLIC_DIR, 'openapi')
  resetDir(openApiDestDir)
  copyRequiredFile(
    path.join(REPO_ROOT, 'spec', 'openapi', 'aya-v1.yaml'),
    path.join(openApiDestDir, 'aya-v1.yaml'),
  )

  // 3. Sync self-hosted SIL OFL fonts
  const fontsCount = copyDirRecursive(
    path.join(REPO_ROOT, 'site', 'public', 'fonts'),
    path.join(PUBLIC_DIR, 'fonts'),
  )

  // 4. Sync brand SVGs, OG image & favicons
  const brandFiles = [
    'aya-kolam-display.svg',
    'aya-kolam-micro.svg',
    'aya-lockup-light.svg',
    'aya-lockup-dark.svg',
    'aya-school-og-1280x640.png',
  ]
  const brandDestDir = path.join(PUBLIC_DIR, 'brand')
  resetDir(brandDestDir)
  for (const file of brandFiles) {
    copyRequiredFile(
      path.join(REPO_ROOT, 'site', 'public', 'brand', file),
      path.join(brandDestDir, file),
    )
  }

  for (const icon of ['favicon.svg', 'favicon-32x32.png', 'apple-touch-icon.png']) {
    copyRequiredFile(
      path.join(REPO_ROOT, 'site', 'public', icon),
      path.join(PUBLIC_DIR, icon),
    )
  }

  // 5. Sync self-hosted Scalar browser bundle (zero CDN requests, no source maps)
  const scalarBrowserDir = path.join(
    PORTAL_ROOT,
    'node_modules',
    '@scalar',
    'api-reference',
    'dist',
    'browser',
  )
  const scalarDestDir = path.join(PUBLIC_DIR, 'vendor', 'scalar')
  resetDir(scalarDestDir)
  copyRequiredFile(
    path.join(scalarBrowserDir, 'standalone.js'),
    path.join(scalarDestDir, 'standalone.js'),
  )
  let scalarCount = 1
  for (const entry of readdirSync(scalarBrowserDir)) {
    if (entry.endsWith('.css')) {
      copyRequiredFile(path.join(scalarBrowserDir, entry), path.join(scalarDestDir, entry))
      scalarCount += 1
    }
  }

  // 6. Sync stripped-frontmatter Markdown copies for lossless "Copy page as Markdown"
  const docEntries = syncRawMarkdown()

  // 7. Generate deterministic llms.txt from live pages, PDFs, OpenAPI, and repo counts
  const counts = computeLiveCounts()
  generateLlmsTxt(docEntries, pdfFiles, counts)

  process.stdout.write(
    `Synced assets into docs-portal/public/: ${pdfFiles.length} PDFs, 1 OpenAPI YAML, ${fontsCount} font files, ${brandFiles.length} brand assets, ${scalarCount} Scalar bundle files, ${docEntries.length} raw Markdown pages, 1 llms.txt (${counts.openApiPaths} paths, ${counts.openApiOps} ops, ${counts.mysqlTotalTables} tables, ${counts.phpRoutes} PHP routes).\n`,
  )
}

main()
