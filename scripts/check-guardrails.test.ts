import { afterEach, describe, expect, test } from 'bun:test'
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { runGuardrailChecks } from './check-guardrails'
import { isSafeLoopbackDb } from './dev'

const tempDirs: string[] = []

function makeFixture(pitchMode = false): string {
  const dir = mkdtempSync(path.join(os.tmpdir(), 'aya-guardrails-'))
  tempDirs.push(dir)
  writeFileSync(
    path.join(dir, 'kankal.json'),
    JSON.stringify({ name: 'Aya', slug: 'aya', org: 'com.example', pitchMode }),
  )
  writeFileSync(path.join(dir, 'AGENTS.md'), '# Guide\n')
  writeFileSync(path.join(dir, 'CLAUDE.md'), 'See AGENTS.md\n')
  writeFileSync(path.join(dir, 'STYLE.md'), '# Style\n')
  mkdirSync(path.join(dir, '.github/workflows'), { recursive: true })
  mkdirSync(path.join(dir, 'stacks'), { recursive: true })
  writeFileSync(path.join(dir, 'stacks/AGENTS.md'), '# Stacks\n')

  const stacks = [
    { dir: 'stacks/web/react', wf: 'web.yml', ownAgents: true },
    { dir: 'stacks/flutter', wf: 'flutter.yml', ownAgents: true },
    { dir: 'stacks/backend/go', wf: 'go.yml', ownAgents: true },
    { dir: 'stacks/backend/rust', wf: 'rust.yml', ownAgents: true },
    { dir: 'stacks/backend/fastapi', wf: 'fastapi.yml', ownAgents: true },
    { dir: 'stacks/backend/php', wf: 'php.yml', ownAgents: false },
    { dir: 'stacks/db/mysql', wf: 'mysql.yml', ownAgents: false },
    { dir: 'stacks/mobile/android-native', wf: 'android.yml', ownAgents: false },
  ]
  for (const stack of stacks) {
    mkdirSync(path.join(dir, stack.dir), { recursive: true })
    if (stack.ownAgents) {
      writeFileSync(path.join(dir, stack.dir, 'AGENTS.md'), `# ${stack.dir}\n`)
    }
    writeFileSync(path.join(dir, '.github/workflows', stack.wf), 'name: ci\n')
  }
  return dir
}

afterEach(() => {
  while (tempDirs.length > 0) {
    const dir = tempDirs.pop()
    if (dir) rmSync(dir, { recursive: true, force: true })
  }
})

describe('check-guardrails', () => {
  test('fails closed when a required stack directory or workflow is missing', () => {
    const dir = makeFixture(false)
    rmSync(path.join(dir, 'stacks/web/react'), { recursive: true, force: true })
    rmSync(path.join(dir, '.github/workflows/php.yml'), { force: true })
    const errors = runGuardrailChecks(dir)
    expect(errors.some((e) => e.includes('stacks/web/react: expected stack directory is missing'))).toBe(true)
    expect(errors.some((e) => e.includes('.github/workflows/php.yml: missing workflow'))).toBe(true)
  })

  test('blocks relative import bypasses and raw console/palette drift in stacks/web/react', () => {
    const dir = makeFixture(false)
    mkdirSync(path.join(dir, 'stacks/web/react/src/components/common'), { recursive: true })
    mkdirSync(path.join(dir, 'stacks/web/react/src/features/items'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/web/react/src/components/common/card.tsx'),
      `import { x } from '../../features/items/page'\nexport const C = () => null\n`,
    )
    writeFileSync(
      path.join(dir, 'stacks/web/react/src/features/items/page.tsx'),
      `import { WorkspaceService } from '../../api/gen/workspace_pb'\nconsole.log('leak')\nexport const P = () => <div className="bg-blue-500">Hi</div>\n`,
    )
    const errors = runGuardrailChecks(dir)
    expect(errors.some((e) => e.includes('reusable component cannot import'))).toBe(true)
    expect(errors.some((e) => e.includes('cannot import transport/codegen'))).toBe(true)
    expect(errors.some((e) => e.includes('raw console.* is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('raw color/palette detected'))).toBe(true)
  })

  test('blocks agent self-exemption with pitch-mode header unless kankal.json enables pitchMode', () => {
    const lockedDir = makeFixture(false)
    mkdirSync(path.join(lockedDir, 'stacks/web/react/src/features/hero'), { recursive: true })
    writeFileSync(
      path.join(lockedDir, 'stacks/web/react/src/features/hero/hero.tsx'),
      `// pitch-mode: allow-custom-tokens\nexport const H = () => <div className="bg-emerald-500" />\n`,
    )
    const lockedErrors = runGuardrailChecks(lockedDir)
    expect(lockedErrors.some((e) => e.includes('requires "pitchMode": true'))).toBe(true)

    const unlockedDir = makeFixture(true)
    mkdirSync(path.join(unlockedDir, 'stacks/web/react/src/features/hero'), { recursive: true })
    writeFileSync(
      path.join(unlockedDir, 'stacks/web/react/src/features/hero/hero.tsx'),
      `// pitch-mode: allow-custom-tokens\nexport const H = () => <div className="bg-emerald-500" />\n`,
    )
    expect(runGuardrailChecks(unlockedDir)).toEqual([])
  })

  test('catches Flutter raw routes/colors, hardcoded URLs, AYA_API_URL drift, and Go leaks', () => {
    const dir = makeFixture(false)
    mkdirSync(path.join(dir, 'stacks/flutter/lib/features/items'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/flutter/lib/main.dart'),
      `const api = String.fromEnvironment('AYA_API_BASE_URL');\nconst old = String.fromEnvironment('AYA_API_URL');\n`,
    )
    writeFileSync(
      path.join(dir, 'stacks/flutter/lib/features/items/view.dart'),
      `import 'dart:developer';\nconst url = 'https://api.aya.shamik.app';\nvoid go(c) { Navigator.of(c).push(MaterialPageRoute(builder: (_) => c)); final x = Colors.red; }\n`,
    )
    mkdirSync(path.join(dir, 'stacks/backend/go/internal'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/backend/go/internal/srv.go'),
      `package internal\nfunc S() { r := gin.Default(); fmt.Println(r) }\n`,
    )
    const errors = runGuardrailChecks(dir)
    expect(errors.some((e) => e.includes('raw print/developer log banned'))).toBe(true)
    expect(errors.some((e) => e.includes('use AppRoutes named navigation'))).toBe(true)
    expect(errors.some((e) => e.includes('raw Color/Colors.* banned'))).toBe(true)
    expect(errors.some((e) => e.includes('hardcoded backend URL is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('legacy AYA_API_URL is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('gin.Default() banned'))).toBe(true)
  })

  test('isSafeLoopbackDb blocks remote host query overrides and multi-host URLs', () => {
    expect(isSafeLoopbackDb('postgres://aya:pass@127.0.0.1:54329/aya_workspace')).toBe(true)
    expect(isSafeLoopbackDb('postgres:///aya_workspace?host=/tmp/pgsock')).toBe(true)
    expect(isSafeLoopbackDb('postgres://127.0.0.1:5432/db?host=prod.db.example.com')).toBe(false)
    expect(isSafeLoopbackDb('postgres://127.0.0.1:5432/db?hostaddr=203.0.113.10')).toBe(false)
    expect(isSafeLoopbackDb('postgres://127.0.0.1,prod.db.example.com:5432/db')).toBe(false)
  })

  test('blocks string-comment bypasses, feature transport imports, package logs, and deprecated Gemini SDK', () => {
    const dir = makeFixture(false)
    mkdirSync(path.join(dir, 'stacks/web/react/src/features/auth'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/web/react/src/features/auth/leak.tsx'),
      `import { createWorkspaceApis } from '@/api/workspaceApis'\nconst s = '//'; console.log(s)\n`,
    )
    mkdirSync(path.join(dir, 'stacks/flutter/packages/aya_ui/lib'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/flutter/packages/aya_ui/lib/noisy.dart'),
      `void f() { final s = '//'; print(s); }\n`,
    )
    mkdirSync(path.join(dir, 'stacks/flutter/lib/features/items'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/flutter/lib/features/items/direct.dart'),
      `import 'package:http/http.dart' as http;\n`,
    )
    mkdirSync(path.join(dir, 'stacks/backend/fastapi/src/aya_ai'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/backend/fastapi/src/aya_ai/bad.py'),
      `import google.generativeai as genai\nx = '#'; print(x)\n`,
    )
    writeFileSync(
      path.join(dir, 'kankal.json'),
      JSON.stringify({ name: 'Test', slug: 'test', org: 'com.example', pitchMode: 'yes' }),
    )
    const errors = runGuardrailChecks(dir)
    expect(errors.some((e) => e.includes('"pitchMode" must be a boolean'))).toBe(true)
    expect(errors.some((e) => e.includes("cannot import transport/codegen '@/api/workspaceApis'"))).toBe(true)
    expect(errors.some((e) => e.includes('raw console.* is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('raw print/developer log banned in UI package'))).toBe(true)
    expect(errors.some((e) => e.includes("cannot import transport/locator 'package:http/http.dart'"))).toBe(true)
    expect(errors.some((e) => e.includes('deprecated google.generativeai import is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('print() banned in FastAPI service'))).toBe(true)
  })

  test('enforces Wave 1 MySQL, PHP, Android, and strict Flutter/OpenAPI guardrails', () => {
    const dir = makeFixture(false)

    // MySQL violations
    mkdirSync(path.join(dir, 'stacks/db/mysql/migrations'), { recursive: true })
    mkdirSync(path.join(dir, 'stacks/db/mysql/seeds'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/db/mysql/migrations/001_aya_v1_reconcile.sql'),
      `ALTER USER 'u' IDENTIFIED WITH mysql_native_password; CREATE DEFINER='root'@'localhost' VIEW v AS SELECT '0000-00-00';\n`,
    )
    writeFileSync(
      path.join(dir, 'stacks/db/mysql/seeds/01_demo_school.sql'),
      `INSERT INTO users (email) VALUES ('real.person@gmail.com');\n`,
    )

    // PHP violations
    mkdirSync(path.join(dir, 'stacks/backend/php/src'), { recursive: true })
    mkdirSync(path.join(dir, 'stacks/backend/php/app/api'), { recursive: true })
    mkdirSync(path.join(dir, 'stacks/backend/php/public'), { recursive: true })
    writeFileSync(
      path.join(dir, 'stacks/backend/php/src/HealthController.php'),
      `<?php\n$x = gzcompress('a'); header('Access-Control-Allow-Origin: *');\n`,
    )
    writeFileSync(
      path.join(dir, 'stacks/backend/php/app/api/dbconnect.php'),
      `<?php\n$pass = getenv('AYA_DB_PASS') ?: 'aya_dev_password';\n`,
    )
    writeFileSync(
      path.join(dir, 'stacks/backend/php/public/index.php'),
      `<?php\nrequire __DIR__ . '/../app/api/fileUpload.php';\n`,
    )

    // Android violations
    mkdirSync(path.join(dir, 'stacks/mobile/android-native/app/src/main/res/xml'), { recursive: true })
    mkdirSync(
      path.join(dir, 'stacks/mobile/android-native/app/src/main/java/in/thinktek/aayaa/custom/tensorflow'),
      { recursive: true },
    )
    writeFileSync(path.join(dir, 'stacks/mobile/android-native/app/google-services.json'), '{}')
    writeFileSync(
      path.join(dir, 'stacks/mobile/android-native/gradle.properties'),
      'org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m\n',
    )
    writeFileSync(
      path.join(dir, 'stacks/mobile/android-native/app/build.gradle'),
      `android {\n  compileSdk 35\n  defaultConfig { targetSdk 33 }\n}\ndependencies { implementation 'org.tensorflow:tensorflow-lite:1.12.0' }\n`,
    )
    writeFileSync(
      path.join(
        dir,
        'stacks/mobile/android-native/app/src/main/java/in/thinktek/aayaa/custom/tensorflow/DetectorActivity.java',
      ),
      'class DetectorActivity {}\n',
    )
    writeFileSync(
      path.join(dir, 'stacks/mobile/android-native/app/src/main/res/xml/network_security_config.xml'),
      '<network-security-config><base-config cleartextTrafficPermitted="true"/></network-security-config>\n',
    )
    writeFileSync(
      path.join(
        dir,
        'stacks/mobile/android-native/app/src/main/java/in/thinktek/aayaa/custom/tensorflow/LegacyLink.java',
      ),
      'class LegacyLink {\n  // String ignored = "http://www.aayaa.in";\n  String bad = "http://www.aayaa.in";\n}\n',
    )

    // Missing spec files in strict mode
    mkdirSync(path.join(dir, 'spec'), { recursive: true })
    writeFileSync(path.join(dir, 'spec/README.md'), '# Spec\n')

    const errors = runGuardrailChecks(dir, { strictWave1: true })
    expect(errors.some((e) => e.includes('mysql_native_password is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('DEFINER= clauses are banned'))).toBe(true)
    expect(errors.some((e) => e.includes('zero-date literals'))).toBe(true)
    expect(errors.some((e) => e.includes('personal/legacy email domain banned'))).toBe(true)
    expect(errors.some((e) => e.includes('gzcompress/gzencode is retired'))).toBe(true)
    expect(errors.some((e) => e.includes('wildcard CORS header is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('hardcoded aya_dev_password fallback is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('retired legacy/debug routes'))).toBe(true)
    expect(errors.some((e) => e.includes('forbidden credential/signing file committed'))).toBe(true)
    expect(errors.some((e) => e.includes('MaxPermSize is invalid on JDK 17'))).toBe(true)
    expect(errors.some((e) => e.includes('targetSdk 35 is required'))).toBe(true)
    expect(errors.some((e) => e.includes('tensorflow-lite biometric dependency is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('DetectorActivity.java child biometric'))).toBe(true)
    expect(errors.some((e) => e.includes('cleartextTrafficPermitted="true" is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('LegacyLink.java:3: legacy aayaa.in URL is banned'))).toBe(true)
    expect(errors.some((e) => e.includes('LegacyLink.java:2:'))).toBe(false)
    expect(errors.some((e) => e.includes('spec/openapi/aya-v1.yaml: missing frozen OpenAPI 3.1 contract'))).toBe(true)
  })
})
