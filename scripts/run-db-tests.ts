import { spawnSync } from 'node:child_process'
import { randomBytes } from 'node:crypto'
import { chmodSync, existsSync, mkdirSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import net from 'node:net'
import os from 'node:os'
import path from 'node:path'

const ROOT = path.resolve(import.meta.dir, '..')
const DEV_DIR = path.join(ROOT, '.dev')
const PG_DIR = path.join(DEV_DIR, 'postgres')
const PG_LOG = path.join(DEV_DIR, 'postgres.log')
const PG_PASS_FILE = path.join(DEV_DIR, 'pgpass')
const LOCAL_PG_PORT = 54329

function isTcpOpen(host: string, port: number): Promise<boolean> {
  return new Promise((resolve) => {
    const socket = net.createConnection({ host, port })
    socket.setTimeout(600)
    socket.once('connect', () => {
      socket.destroy()
      resolve(true)
    })
    const fail = () => {
      socket.destroy()
      resolve(false)
    }
    socket.once('error', fail)
    socket.once('timeout', fail)
  })
}

function getFreeLoopbackPort(): Promise<number> {
  return new Promise((resolve, reject) => {
    const server = net.createServer()
    server.unref()
    server.on('error', reject)
    server.listen(0, '127.0.0.1', () => {
      const address = server.address()
      if (!address || typeof address === 'string') {
        server.close()
        reject(new Error('Failed to allocate loopback port'))
        return
      }
      const { port } = address
      server.close(() => resolve(port))
    })
  })
}

export function isDisposableTestDbUrl(dbUrl: string): boolean {
  try {
    const parsed = new URL(dbUrl)
    const dbName = parsed.pathname.replace(/^\/+/, '')
    return /^aya_test_[a-z0-9_]+$/.test(dbName)
  } catch {
    return false
  }
}

function execOrThrow(cmd: string, args: string[], opts: Parameters<typeof spawnSync>[2] = {}): string {
  const res = spawnSync(cmd, args, { encoding: 'utf8', ...opts })
  if (res.status !== 0) {
    const stderr = typeof res.stderr === 'string' ? res.stderr.trim() : ''
    const stdout = typeof res.stdout === 'string' ? res.stdout.trim() : ''
    throw new Error(`${cmd} ${args.join(' ')} failed: ${stderr || stdout || `exit ${res.status}`}`)
  }
  return typeof res.stdout === 'string' ? res.stdout : ''
}

function runDockerMysqlFile(containerName: string, rootPass: string, dbName: string, sqlPath: string): void {
  const sql = readFileSync(sqlPath, 'utf8')
  const res = spawnSync(
    'docker',
    ['exec', '-i', containerName, 'mysql', '-uroot', `-p${rootPass}`, dbName],
    { input: sql, encoding: 'utf8' },
  )
  if (res.status !== 0) {
    throw new Error(`Failed applying ${path.relative(ROOT, sqlPath)}: ${res.stderr || res.stdout}`)
  }
}

async function runPhpMysqlConformance(): Promise<void> {
  if (process.env.AYA_API_BASE_URL) {
    console.log(`Running Wave 1 HTTP conformance suite against ${process.env.AYA_API_BASE_URL}...`)
    const res = spawnSync('bun', ['test', 'spec/conformance/aya-v1-conformance.test.ts'], {
      cwd: ROOT,
      env: process.env,
      stdio: 'inherit',
    })
    if (res.status !== 0) {
      throw new Error('Wave 1 HTTP conformance suite failed')
    }
    return
  }

  const dockerCheck = spawnSync('docker', ['info'], { stdio: 'ignore' })
  if (dockerCheck.status !== 0) {
    throw new Error('Docker daemon is not running; start Docker/OrbStack or pass AYA_API_BASE_URL')
  }

  const schemaFile = path.join(ROOT, 'stacks', 'db', 'mysql', 'schema', '00_baseline_structure.sql')
  const migrationsDir = path.join(ROOT, 'stacks', 'db', 'mysql', 'migrations')
  const seedsDir = path.join(ROOT, 'stacks', 'db', 'mysql', 'seeds')
  const seedFile = path.join(seedsDir, '01_demo_school.sql')
  const phpDir = path.join(ROOT, 'stacks', 'backend', 'php')
  const caddyfileSrc = path.join(ROOT, 'deploy', 'hosted-server', 'Caddyfile')

  for (const required of [schemaFile, seedFile, phpDir, caddyfileSrc]) {
    if (!existsSync(required)) {
      throw new Error(`Missing Wave 1 prerequisite for PHP+MySQL conformance: ${path.relative(ROOT, required)}`)
    }
  }

  const suffix = `${process.pid}_${randomBytes(3).toString('hex')}`
  const networkName = `aya_test_net_${suffix}`
  const mysqlName = `aya_test_mysql_${suffix}`
  const phpName = `aya_test_php_${suffix}`
  const gwName = `aya_test_gw_${suffix}`
  const phpImage = `aya-test-php:${suffix}`
  const dbName = `aya_test_v1_${suffix}`
  const dbUser = 'aya_test'
  const dbPass = randomBytes(16).toString('hex')
  const rootPass = randomBytes(16).toString('hex')
  const authSecret = randomBytes(32).toString('hex')
  const hostPort = await getFreeLoopbackPort()
  const tmpDir = path.join(os.tmpdir(), `aya-conformance-${suffix}`)
  mkdirSync(tmpDir, { recursive: true })

  const cleanup = () => {
    for (const c of [gwName, phpName, mysqlName]) {
      spawnSync('docker', ['rm', '-f', '-v', c], { stdio: 'ignore' })
    }
    spawnSync('docker', ['network', 'rm', networkName], { stdio: 'ignore' })
    spawnSync('docker', ['rmi', '-f', phpImage], { stdio: 'ignore' })
    rmSync(tmpDir, { recursive: true, force: true })
  }

  try {
    console.log(`Building PHP 8.4-FPM test image (${phpImage})...`)
    execOrThrow('docker', ['build', '-t', phpImage, phpDir], { stdio: 'inherit' })
    execOrThrow('docker', ['network', 'create', networkName])

    console.log(`Starting disposable MySQL 8.4 container (${mysqlName})...`)
    execOrThrow('docker', [
      'run',
      '-d',
      '--name',
      mysqlName,
      '--network',
      networkName,
      '--network-alias',
      'mysql',
      '-e',
      `MYSQL_ROOT_PASSWORD=${rootPass}`,
      '-e',
      `MYSQL_DATABASE=${dbName}`,
      '-e',
      `MYSQL_USER=${dbUser}`,
      '-e',
      `MYSQL_PASSWORD=${dbPass}`,
      'mysql:8.4',
      '--character-set-server=utf8mb4',
      '--collation-server=utf8mb4_0900_ai_ci',
      '--sql-mode=STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION',
    ])

    let mysqlReady = false
    for (let i = 0; i < 60; i += 1) {
      const ping = spawnSync(
        'docker',
        ['exec', mysqlName, 'mysqladmin', 'ping', '-h', '127.0.0.1', '-uroot', `-p${rootPass}`],
        { stdio: 'ignore' },
      )
      if (ping.status === 0) {
        mysqlReady = true
        break
      }
      await new Promise((r) => setTimeout(r, 1000))
    }
    if (!mysqlReady) {
      throw new Error('Disposable MySQL 8.4 container failed to become ready')
    }

    console.log(`Applying baseline schema, migrations, and idempotent seed replay to ${dbName}...`)
    runDockerMysqlFile(mysqlName, rootPass, dbName, schemaFile)
    if (existsSync(migrationsDir)) {
      const migrations = readdirSync(migrationsDir)
        .filter((f) => f.endsWith('.sql'))
        .sort()
      for (const file of migrations) {
        runDockerMysqlFile(mysqlName, rootPass, dbName, path.join(migrationsDir, file))
      }
    }
    // Replay all sorted seeds twice to verify idempotency.
    const seedFiles = readdirSync(seedsDir)
      .filter((f) => f.endsWith('.sql'))
      .sort()
    for (let pass = 0; pass < 2; pass += 1) {
      for (const file of seedFiles) {
        runDockerMysqlFile(mysqlName, rootPass, dbName, path.join(seedsDir, file))
      }
    }

    console.log(`Starting disposable PHP 8.4-FPM (${phpName}) and Caddy gateway (${gwName}) on 127.0.0.1:${hostPort}...`)
    execOrThrow('docker', [
      'run',
      '-d',
      '--name',
      phpName,
      '--network',
      networkName,
      '--network-alias',
      'php',
      '-e',
      'AYA_ENV=test',
      '-e',
      'AYA_DEBUG=false',
      '-e',
      'AYA_DB_HOST=mysql',
      '-e',
      'AYA_DB_PORT=3306',
      '-e',
      `AYA_DB_NAME=${dbName}`,
      '-e',
      `AYA_DB_USER=${dbUser}`,
      '-e',
      `AYA_DB_PASS=${dbPass}`,
      '-e',
      `AYA_AUTH_SECRET=${authSecret}`,
      '-e',
      'AYA_SESSION_TTL_SECONDS=86400',
      '-e',
      `AYA_ALLOWED_ORIGINS=https://aya.shamik.app,https://app.aya.shamik.app,http://127.0.0.1:${hostPort}`,
      '-e',
      'AYA_FCM_ENABLED=false',
      phpImage,
    ])

    execOrThrow('docker', [
      'run',
      '-d',
      '--name',
      gwName,
      '--network',
      networkName,
      '-p',
      `127.0.0.1:${hostPort}:80`,
      '-v',
      `${caddyfileSrc}:/etc/caddy/Caddyfile:ro`,
      '-v',
      `${path.join(phpDir, 'public')}:/var/www/html/public:ro`,
      'caddy:2-alpine',
    ])

    const baseUrl = `http://127.0.0.1:${hostPort}`
    let apiReady = false
    for (let i = 0; i < 30; i += 1) {
      try {
        const resp = await fetch(`${baseUrl}/api/v1/health`)
        if (resp.status === 200) {
          apiReady = true
          break
        }
      } catch {}
      await new Promise((r) => setTimeout(r, 500))
    }
    if (!apiReady) {
      throw new Error(`PHP + Caddy gateway failed health check at ${baseUrl}/api/v1/health`)
    }

    const testRes = spawnSync('bun', ['test', 'spec/conformance/aya-v1-conformance.test.ts'], {
      cwd: ROOT,
      env: { ...process.env, AYA_API_BASE_URL: baseUrl },
      stdio: 'inherit',
    })
    if (testRes.status !== 0) {
      throw new Error('Wave 1 PHP + MySQL conformance suite failed')
    }
  } finally {
    cleanup()
  }
}

async function ensureManagedCluster(): Promise<{
  password: string
  startedByUs: boolean
}> {
  mkdirSync(DEV_DIR, { recursive: true, mode: 0o700 })
  chmodSync(DEV_DIR, 0o700)

  let password = ''
  if (existsSync(PG_PASS_FILE)) {
    password = readFileSync(PG_PASS_FILE, 'utf8').trim()
  } else {
    password = randomBytes(18).toString('hex')
    writeFileSync(PG_PASS_FILE, password, { mode: 0o600 })
  }

  if (!existsSync(path.join(PG_DIR, 'PG_VERSION'))) {
    const pwTmp = path.join(DEV_DIR, '.initpw')
    writeFileSync(pwTmp, `${password}\n`, { mode: 0o600 })
    const init = spawnSync(
      'initdb',
      [
        '-D',
        PG_DIR,
        '-U',
        'aya',
        '--pwfile',
        pwTmp,
        '--auth-local=scram-sha-256',
        '--auth-host=scram-sha-256',
        '--encoding=UTF8',
      ],
      { stdio: 'inherit' },
    )
    rmSync(pwTmp, { force: true })
    if (init.status !== 0) {
      throw new Error('Failed to initialize managed .dev/postgres cluster')
    }
  }

  const running = await isTcpOpen('127.0.0.1', LOCAL_PG_PORT)
  if (!running) {
    const start = spawnSync(
      'pg_ctl',
      [
        '-D',
        PG_DIR,
        '-l',
        PG_LOG,
        '-o',
        `-h 127.0.0.1 -p ${LOCAL_PG_PORT} -k ${DEV_DIR}`,
        'start',
      ],
      { stdio: 'inherit' },
    )
    if (start.status !== 0) {
      throw new Error('Failed to start managed .dev/postgres cluster')
    }
  }

  return { password, startedByUs: !running }
}

function runPsql(password: string, database: string, sql: string): void {
  const res = spawnSync(
    'psql',
    [
      '-h',
      '127.0.0.1',
      '-p',
      String(LOCAL_PG_PORT),
      '-U',
      'aya',
      '-d',
      database,
      '-v',
      'ON_ERROR_STOP=1',
      '-c',
      sql,
    ],
    { env: { ...process.env, PGPASSWORD: password }, encoding: 'utf8' },
  )
  if (res.status !== 0) {
    throw new Error(`psql failed (${database}): ${res.stderr || res.stdout}`)
  }
}

async function runRustPostgresTests(): Promise<void> {
  const externalUrl = process.env.AYA_TEST_DATABASE_URL
  if (externalUrl && !isDisposableTestDbUrl(externalUrl)) {
    throw new Error(
      'Refusing to run DB integration tests against AYA_TEST_DATABASE_URL without a aya_test_* database name.',
    )
  }

  const suffix = `${process.pid}_${randomBytes(4).toString('hex')}`
  const rustDb = `aya_test_rust_${suffix}`
  const { password, startedByUs } = await ensureManagedCluster()

  const cleanup = () => {
    try {
      runPsql(password, 'postgres', `DROP DATABASE IF EXISTS "${rustDb}" WITH (FORCE)`)
    } catch {
      // Best-effort cleanup; cluster may already be stopping.
    }
    if (startedByUs) {
      spawnSync('pg_ctl', ['-D', PG_DIR, 'stop', '-m', 'fast'], { stdio: 'ignore' })
    }
  }

  try {
    const rustDir = path.join(ROOT, 'stacks', 'backend', 'rust')
    if (!existsSync(rustDir)) {
      throw new Error('No database test targets found under stacks/backend/rust')
    }
    runPsql(password, 'postgres', `CREATE DATABASE "${rustDb}"`)
    const rustUrl = `postgres://aya:${password}@127.0.0.1:${LOCAL_PG_PORT}/${rustDb}`
    console.log(`Running Rust workspace integration tests against disposable DB ${rustDb}...`)
    const rustRes = spawnSync(
      'cargo',
      ['test', '--locked', '--test', 'workspace_journey', '--', '--ignored'],
      {
        cwd: rustDir,
        env: {
          ...process.env,
          AYA_TEST_DATABASE_URL: rustUrl,
          CARGO_INCREMENTAL: '0',
          CARGO_PROFILE_DEV_DEBUG: '0',
          CARGO_PROFILE_TEST_DEBUG: '0',
        },
        stdio: 'inherit',
      },
    )
    if (rustRes.status !== 0) {
      throw new Error('Rust workspace integration tests failed')
    }
  } finally {
    cleanup()
  }
}

async function main() {
  if (process.argv.includes('--php-mysql') || process.env.AYA_CONFORMANCE_TARGET === 'php-mysql') {
    await runPhpMysqlConformance()
    return
  }
  await runRustPostgresTests()
}

if (import.meta.main) {
  main().catch((err: unknown) => {
    console.error(err instanceof Error ? err.message : String(err))
    process.exit(1)
  })
}
