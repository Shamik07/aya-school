#!/usr/bin/env bun
/**
 * Single-source-of-truth version manager for Aya.
 *
 * Reads root `aya.version.json` and keeps client/backend manifests aligned:
 *   - stacks/flutter/pubspec.yaml          (`version: <semver>+<build>`)
 *   - site/package.json                    (`"version": "<semver>"`)
 *   - stacks/web/react/package.json        (`"version": "<semver>"`)
 *   - stacks/backend/php/src/Config/AppConfig.php (`$appVersion = '<semver>'`)
 *
 * Usage:
 *   bun scripts/version.ts status
 *   bun scripts/version.ts check
 *   bun scripts/version.ts sync
 *   bun scripts/version.ts bump <major|minor|patch>
 *   bun scripts/version.ts set <x.y.z>
 */

import { readFileSync, writeFileSync } from "node:fs";
import { resolve } from "node:path";

interface AyaVersion {
  version: string;
  build: number;
  apiProtocol: number;
}

const REPO_ROOT = resolve(import.meta.dir, "..");
const VERSION_FILE = resolve(REPO_ROOT, "aya.version.json");
const PUBSPEC_FILE = resolve(REPO_ROOT, "stacks/flutter/pubspec.yaml");
const SITE_PKG_FILE = resolve(REPO_ROOT, "site/package.json");
const WEB_REACT_PKG_FILE = resolve(REPO_ROOT, "stacks/web/react/package.json");
const PHP_CONFIG_FILE = resolve(REPO_ROOT, "stacks/backend/php/src/Config/AppConfig.php");

const SEMVER_RE = /^\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?$/;

function die(message: string): never {
  console.error(`[version] ERROR: ${message}`);
  process.exit(1);
}

function readVersionFile(): AyaVersion {
  const raw = JSON.parse(readFileSync(VERSION_FILE, "utf8")) as Partial<AyaVersion>;
  if (typeof raw.version !== "string" || !SEMVER_RE.test(raw.version)) {
    die(`Invalid "version" in aya.version.json: ${String(raw.version)}`);
  }
  if (typeof raw.build !== "number" || !Number.isInteger(raw.build) || raw.build < 1) {
    die(`Invalid monotonic "build" in aya.version.json: ${String(raw.build)}`);
  }
  if (typeof raw.apiProtocol !== "number" || !Number.isInteger(raw.apiProtocol) || raw.apiProtocol < 1) {
    die(`Invalid "apiProtocol" in aya.version.json: ${String(raw.apiProtocol)}`);
  }
  return { version: raw.version, build: raw.build, apiProtocol: raw.apiProtocol };
}

function writeVersionFile(v: AyaVersion): void {
  writeFileSync(VERSION_FILE, `${JSON.stringify(v, null, 2)}\n`, "utf8");
}

function bumpSemver(current: string, part: "major" | "minor" | "patch"): string {
  const core = current.split("-")[0] ?? current;
  const parts = core.split(".").map((n) => Number.parseInt(n, 10));
  if (parts.length !== 3 || parts.some((n) => Number.isNaN(n))) {
    die(`Cannot bump non-standard version "${current}"`);
  }
  let [major, minor, patch] = parts;
  if (part === "major") {
    major += 1;
    minor = 0;
    patch = 0;
  } else if (part === "minor") {
    minor += 1;
    patch = 0;
  } else {
    patch += 1;
  }
  return `${major}.${minor}.${patch}`;
}

interface TargetState {
  label: string;
  expected: string;
  actual: string | null;
  ok: boolean;
}

function inspectTargets(v: AyaVersion): TargetState[] {
  const expectedPubspec = `${v.version}+${v.build}`;
  const pubspecText = readFileSync(PUBSPEC_FILE, "utf8");
  const pubspecMatch = pubspecText.match(/^version:\s*(\S+)/m);
  const pubspecActual = pubspecMatch?.[1] ?? null;

  const sitePkg = JSON.parse(readFileSync(SITE_PKG_FILE, "utf8")) as { version?: string };
  const siteActual = typeof sitePkg.version === "string" ? sitePkg.version : null;

  const reactPkg = JSON.parse(readFileSync(WEB_REACT_PKG_FILE, "utf8")) as { version?: string };
  const reactActual = typeof reactPkg.version === "string" ? reactPkg.version : null;

  const phpText = readFileSync(PHP_CONFIG_FILE, "utf8");
  const phpMatch = phpText.match(/\$appVersion\s*=\s*'([^']+)'/);
  const phpActual = phpMatch?.[1] ?? null;

  return [
    {
      label: "stacks/flutter/pubspec.yaml",
      expected: expectedPubspec,
      actual: pubspecActual,
      ok: pubspecActual === expectedPubspec,
    },
    {
      label: "site/package.json",
      expected: v.version,
      actual: siteActual,
      ok: siteActual === v.version,
    },
    {
      label: "stacks/web/react/package.json",
      expected: v.version,
      actual: reactActual,
      ok: reactActual === v.version,
    },
    {
      label: "stacks/backend/php/src/Config/AppConfig.php",
      expected: v.version,
      actual: phpActual,
      ok: phpActual === v.version,
    },
  ];
}

function syncJsonVersion(filePath: string, version: string): void {
  const raw = readFileSync(filePath, "utf8");
  const updated = raw.replace(/"version":\s*"[^"]+"/, `"version": "${version}"`);
  if (updated === raw && !raw.includes(`"version": "${version}"`)) {
    die(`Could not find "version" field in ${filePath}`);
  }
  if (updated !== raw) {
    writeFileSync(filePath, updated, "utf8");
  }
}

function syncTargets(v: AyaVersion): void {
  const pubspecRaw = readFileSync(PUBSPEC_FILE, "utf8");
  const pubspecTarget = `version: ${v.version}+${v.build}`;
  const pubspecNext = pubspecRaw.replace(/^version:\s*\S+/m, pubspecTarget);
  if (pubspecNext === pubspecRaw && !pubspecRaw.includes(pubspecTarget)) {
    die(`Could not find version line in ${PUBSPEC_FILE}`);
  }
  if (pubspecNext !== pubspecRaw) {
    writeFileSync(PUBSPEC_FILE, pubspecNext, "utf8");
  }

  syncJsonVersion(SITE_PKG_FILE, v.version);
  syncJsonVersion(WEB_REACT_PKG_FILE, v.version);

  const phpRaw = readFileSync(PHP_CONFIG_FILE, "utf8");
  const phpNext = phpRaw.replace(
    /(\$appVersion\s*=\s*')([^']+)(')/,
    `$1${v.version}$3`,
  );
  if (phpNext === phpRaw && !phpRaw.includes(`$appVersion = '${v.version}'`)) {
    die(`Could not find $appVersion default in ${PHP_CONFIG_FILE}`);
  }
  if (phpNext !== phpRaw) {
    writeFileSync(PHP_CONFIG_FILE, phpNext, "utf8");
  }
}

function printStatus(v: AyaVersion, states: TargetState[]): void {
  console.log(`aya.version.json: version=${v.version} build=${v.build} apiProtocol=${v.apiProtocol}`);
  for (const s of states) {
    const mark = s.ok ? "OK" : "DRIFT";
    console.log(`  [${mark}] ${s.label}: ${s.actual ?? "(missing)"} (expected ${s.expected})`);
  }
}

const [cmd = "status", arg] = process.argv.slice(2);

switch (cmd) {
  case "status": {
    const v = readVersionFile();
    printStatus(v, inspectTargets(v));
    break;
  }
  case "check": {
    const v = readVersionFile();
    const states = inspectTargets(v);
    printStatus(v, states);
    const drifted = states.filter((s) => !s.ok);
    if (drifted.length > 0) {
      die(`Version drift detected in ${drifted.length} file(s). Run: bun scripts/version.ts sync`);
    }
    console.log("[version] All manifests aligned.");
    break;
  }
  case "sync": {
    const v = readVersionFile();
    syncTargets(v);
    printStatus(v, inspectTargets(v));
    console.log("[version] Synced all manifests.");
    break;
  }
  case "bump": {
    if (arg !== "major" && arg !== "minor" && arg !== "patch") {
      die("Usage: bun scripts/version.ts bump <major|minor|patch>");
    }
    const v = readVersionFile();
    const next: AyaVersion = {
      version: bumpSemver(v.version, arg),
      build: v.build + 1,
      apiProtocol: v.apiProtocol,
    };
    writeVersionFile(next);
    syncTargets(next);
    printStatus(next, inspectTargets(next));
    console.log(`[version] Bumped (${arg}) to ${next.version}+${next.build}.`);
    break;
  }
  case "set": {
    if (!arg || !SEMVER_RE.test(arg)) {
      die("Usage: bun scripts/version.ts set <x.y.z>");
    }
    const v = readVersionFile();
    const next: AyaVersion = {
      version: arg,
      build: v.build + 1,
      apiProtocol: v.apiProtocol,
    };
    writeVersionFile(next);
    syncTargets(next);
    printStatus(next, inspectTargets(next));
    console.log(`[version] Set to ${next.version}+${next.build}.`);
    break;
  }
  default:
    die(`Unknown command "${cmd}". Expected: status | check | sync | bump | set`);
}
