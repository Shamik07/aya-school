#!/usr/bin/env bun
import { existsSync, mkdirSync, readdirSync, readFileSync, statSync, writeFileSync } from "node:fs";
import path from "node:path";

const REPO_ROOT = path.resolve(import.meta.dir, "../..");
const ANDROID_ROOT = path.join(REPO_ROOT, "stacks/mobile/android-native");
const JAVA_PKG_ROOT = path.join(ANDROID_ROOT, "app/src/main/java/in/thinktek/aayaa");
const MANIFEST_PATH = path.join(ANDROID_ROOT, "app/src/main/AndroidManifest.xml");
const APP_CONSTANTS_PATH = path.join(JAVA_PKG_ROOT, "tools/AppConstants.java");
const PHP_API_DIR = path.join(REPO_ROOT, "stacks/backend/php/app/api");
const MYSQL_SCHEMA_PATH = path.join(REPO_ROOT, "stacks/db/mysql/schema/00_baseline_structure.sql");

const OUT_CATALOG = path.join(import.meta.dir, "contract-catalog.json");
const OUT_UI_INVENTORY = path.join(import.meta.dir, "ui-inventory.json");

function walkFiles(dir: string, ext?: string, out: string[] = []): string[] {
  if (!existsSync(dir)) return out;
  for (const entry of readdirSync(dir)) {
    const full = path.join(dir, entry);
    const st = statSync(full);
    if (st.isDirectory()) {
      walkFiles(full, ext, out);
    } else if (!ext || full.endsWith(ext)) {
      out.push(full);
    }
  }
  return out.sort();
}

function toPosix(p: string): string {
  return p.split(path.sep).join("/");
}

function stripJavaComments(src: string): string {
  // Remove /* ... */ and // ... comments while preserving strings
  let out = "";
  let i = 0;
  let inStr: string | null = null;
  while (i < src.length) {
    const ch = src[i];
    if (inStr) {
      out += ch;
      if (ch === "\\" && i + 1 < src.length) {
        out += src[i + 1];
        i += 2;
        continue;
      }
      if (ch === inStr) inStr = null;
      i++;
      continue;
    }
    if (ch === '"' || ch === "'") {
      inStr = ch;
      out += ch;
      i++;
      continue;
    }
    if (ch === "/" && src[i + 1] === "*") {
      const end = src.indexOf("*/", i + 2);
      if (end === -1) break;
      const block = src.slice(i, end + 2);
      out += block.replace(/[^\n]/g, " ");
      i = end + 2;
      continue;
    }
    if (ch === "/" && src[i + 1] === "/") {
      const nl = src.indexOf("\n", i);
      if (nl === -1) break;
      i = nl;
      continue;
    }
    out += ch;
    i++;
  }
  return out;
}

export interface RouteEntry {
  constantName: string;
  route: string;
  module: string;
  action: string;
  line: number;
  usedInApp: boolean;
  callerFiles: string[];
  requestParams: string[];
  requestTypes: string[]; // StringRequest | GZipRequest | InputStreamVolleyRequest
  responseRootModels: string[];
  phpImplemented: boolean;
  phpFiles: string[];
  candidateTables: string[];
}

export interface ModelField {
  javaName: string;
  serializedName: string;
  javaType: string;
  isList: boolean;
  elementType: string | null;
}

export interface ModelDef {
  className: string;
  fqcn: string;
  relativePath: string;
  superClass: string | null;
  implementsInterfaces: string[];
  fields: ModelField[];
  hasSerializedAnnotations: boolean;
}

export interface ActivityInfo {
  simpleName: string;
  fqcn: string;
  relativePath: string;
  superClass: string;
  isCreateEditView: boolean;
  manifestDeclared: boolean;
  incomingJavaRefs: number;
  incomingRefFiles: string[];
  intentExtras: Array<{ key: string; type: string }>;
  layoutXml: string | null;
  viewPagerAdapters: string[];
  routesReferenced: string[];
}

export interface FragmentInfo {
  simpleName: string;
  fqcn: string;
  relativePath: string;
  superClass: string;
  bundleArgs: Array<{ key: string; type: string }>;
  layoutXml: string | null;
  usedInViewPagers: string[];
  routesReferenced: string[];
}

export interface ViewPagerAdapterInfo {
  simpleName: string;
  fqcn: string;
  relativePath: string;
  fragments: string[];
  tabTitleHint: string[];
}

export interface TableInfo {
  name: string;
  columns: string[];
}

// 1. Parse AppConstants.java routes
function parseAppConstantsRoutes(): Array<{ constantName: string; route: string; line: number }> {
  const raw = readFileSync(APP_CONSTANTS_PATH, "utf8");
  const lines = raw.split("\n");
  const routes: Array<{ constantName: string; route: string; line: number }> = [];
  const seenConst = new Set<string>();

  for (let i = 0; i < lines.length; i++) {
    const line = stripJavaComments(lines[i]).trim();
    const m = line.match(/^public\s+static\s+final\s+String\s+([A-Z0-9_]+)\s*=\s*"([^"]+)"\s*;/);
    if (!m) continue;
    const [, constName, value] = m;
    if (value.startsWith("http") || value.includes("fonts/") || value.includes("/files/")) continue;
    if (value.includes("/") || value === "updateToken") {
      if (!seenConst.has(constName)) {
        seenConst.add(constName);
        routes.push({ constantName: constName, route: value, line: i + 1 });
      }
    }
  }
  return routes;
}

// 2. Parse all model/**/*.java POJOs
function parseModels(): Record<string, ModelDef> {
  const modelFiles = walkFiles(path.join(JAVA_PKG_ROOT, "model"), ".java");
  const models: Record<string, ModelDef> = {};

  for (const file of modelFiles) {
    const raw = readFileSync(file, "utf8");
    const clean = stripJavaComments(raw);
    const rel = toPosix(path.relative(JAVA_PKG_ROOT, file));
    const pkgMatch = clean.match(/^\s*package\s+([\w.]+)\s*;/m);
    const pkg = pkgMatch ? pkgMatch[1] : "in.thinktek.aayaa.model";
    const clsMatch = clean.match(/\bpublic\s+(?:abstract\s+|final\s+)?class\s+(\w+)(?:\s+extends\s+(\w+))?(?:\s+implements\s+([\w\s,<>]+))?/);
    if (!clsMatch) continue;

    const className = clsMatch[1];
    const superClass = clsMatch[2] ?? null;
    const implementsInterfaces = clsMatch[3]
      ? clsMatch[3].split(",").map((s) => s.trim()).filter(Boolean)
      : [];

    const fields: ModelField[] = [];
    // Match optional @SerializedName("...") followed by field declaration (including comma-separated names)
    const fieldRe = /(?:@SerializedName\s*\(\s*(?:value\s*=\s*)?"([^"]+)"[^)]*\)\s*)?(?:private|public|protected)\s+(?:final\s+)?([\w.<>\[\]?]+)\s+([^;{}()]+?)\s*;/g;
    let hasSerializedAnnotations = false;

    for (const m of clean.matchAll(fieldRe)) {
      const serialized = m[1];
      let javaType = m[2].replace(/\s+/g, " ").trim();
      const declPart = m[3].trim();
      if (/\bstatic\b/.test(javaType) && !serialized) continue;
      if (javaType === "class" || javaType === "interface" || javaType === "enum") continue;
      javaType = javaType.replace(/\bstatic\b\s*/g, "").trim();

      const names = declPart.split(",").map((seg) => seg.split("=")[0].trim()).filter((n) => /^\w+$/.test(n));
      if (names.length === 0) continue;

      if (serialized) hasSerializedAnnotations = true;

      let isList = false;
      let elementType: string | null = null;
      const listMatch = javaType.match(/^(?:List|ArrayList|Collection)<([\w.]+)>$/);
      if (listMatch) {
        isList = true;
        elementType = listMatch[1].split(".").pop() ?? listMatch[1];
      } else if (javaType.endsWith("[]")) {
        isList = true;
        elementType = javaType.slice(0, -2).trim();
      }

      for (const javaName of names) {
        if (!serialized && javaName === "serialVersionUID") continue;
        fields.push({
          javaName,
          serializedName: serialized ?? javaName,
          javaType,
          isList,
          elementType,
        });
      }
    }

    const fqcn = `${pkg}.${className}`;
    // Prefer unique key by className (check collision)
    const key = models[className] ? fqcn : className;
    models[key] = {
      className,
      fqcn,
      relativePath: rel,
      superClass,
      implementsInterfaces,
      fields,
      hasSerializedAnnotations,
    };
  }

  return models;
}

// 3. Parse PHP API files for implemented route strings
function parsePhpRoutes(): Map<string, Set<string>> {
  const phpFiles = walkFiles(PHP_API_DIR, ".php");
  const routeToFiles = new Map<string, Set<string>>();

  for (const file of phpFiles) {
    const src = readFileSync(file, "utf8");
    const rel = toPosix(path.relative(REPO_ROOT, file));
    // Slim routes are registered as '/api/module/action' or '/api/updateToken' (and occasionally '/module/action')
    const re = /['"]\/?(?:api\/)?([a-zA-Z0-9_]+\/[a-zA-Z0-9_]+|updateToken)['"]/g;
    for (const m of src.matchAll(re)) {
      const r = m[1];
      if (!routeToFiles.has(r)) routeToFiles.set(r, new Set());
      routeToFiles.get(r)!.add(rel);
    }
  }
  return routeToFiles;
}

// 4. Parse MySQL baseline structure tables
function parseMysqlTables(): Record<string, TableInfo> {
  const sql = readFileSync(MYSQL_SCHEMA_PATH, "utf8");
  const tables: Record<string, TableInfo> = {};
  const createRe = /CREATE TABLE(?:\s+IF NOT EXISTS)?\s+`([^`]+)`\s*\(([\s\S]*?)\)\s*ENGINE=/gi;
  for (const m of sql.matchAll(createRe)) {
    const tableName = m[1];
    const body = m[2];
    const cols: string[] = [];
    for (const line of body.split("\n")) {
      const colMatch = line.trim().match(/^`([^`]+)`\s+/);
      if (colMatch) cols.push(colMatch[1]);
    }
    tables[tableName] = { name: tableName, columns: cols };
  }
  return tables;
}

// 5. Parse AndroidManifest.xml declared activities
function parseManifestActivities(): Set<string> {
  const xml = readFileSync(MANIFEST_PATH, "utf8");
  const declared = new Set<string>();
  const re = /<activity\b[^>]*android:name="([^"]+)"/g;
  for (const m of xml.matchAll(re)) {
    let name = m[1];
    if (name.startsWith(".")) name = "in.thinktek.aayaa" + name;
    declared.add(name);
  }
  return declared;
}

// 6. Scan all Java files for callers, Activities, Fragments, ViewPagerAdapters
function analyzeCodebase(
  routes: Array<{ constantName: string; route: string; line: number }>,
  models: Record<string, ModelDef>,
  phpRoutes: Map<string, Set<string>>,
  mysqlTables: Record<string, TableInfo>
) {
  const allJavaFiles = walkFiles(JAVA_PKG_ROOT, ".java");
  const manifestDeclared = parseManifestActivities();

  const fileContents = new Map<string, { raw: string; clean: string; rel: string }>();
  for (const f of allJavaFiles) {
    const raw = readFileSync(f, "utf8");
    fileContents.set(f, {
      raw,
      clean: stripJavaComments(raw),
      rel: toPosix(path.relative(JAVA_PKG_ROOT, f)),
    });
  }

  // Build constantName -> route entry map
  const routeByConst = new Map<string, RouteEntry>();
  const routeEntries: RouteEntry[] = [];
  const tableNames = Object.keys(mysqlTables);

  for (const r of routes) {
    const [mod, act] = r.route.includes("/") ? r.route.split("/", 2) : [r.route, r.route];
    const phpFiles = Array.from(phpRoutes.get(r.route) ?? []);
    // Heuristic candidate tables from module name
    const modSnake = mod.replace(/([a-z])([A-Z])/g, "$1_$2").toLowerCase();
    const candidates = tableNames.filter(
      (t) =>
        t === modSnake ||
        t.startsWith(modSnake + "_") ||
        t.includes("_" + modSnake) ||
        (modSnake.endsWith("s") && t.startsWith(modSnake.slice(0, -1)))
    );

    const entry: RouteEntry = {
      constantName: r.constantName,
      route: r.route,
      module: mod,
      action: act,
      line: r.line,
      usedInApp: false,
      callerFiles: [],
      requestParams: [],
      requestTypes: [],
      responseRootModels: [],
      phpImplemented: phpFiles.length > 0,
      phpFiles,
      candidateTables: candidates.slice(0, 12),
    };
    routeByConst.set(r.constantName, entry);
    routeEntries.push(entry);
  }

  // Scan all non-AppConstants Java files for route usages + params + fromJson models
  const modelNames = new Set(Object.keys(models));

  for (const [file, info] of fileContents.entries()) {
    if (file === APP_CONSTANTS_PATH) continue;
    const { clean, rel } = info;

    // Find which route constants appear in this file
    const matchedConsts: string[] = [];
    for (const r of routeEntries) {
      // Word boundary match for constant name
      if (clean.includes(r.constantName)) {
        const re = new RegExp(`\\b${r.constantName}\\b`);
        if (re.test(clean)) matchedConsts.push(r.constantName);
      }
    }

    if (matchedConsts.length === 0) continue;

    // Extract all fromJson(..., X.class) in this file
    const fileModels = new Set<string>();
    for (const m of clean.matchAll(/fromJson\s*\([^;]*?,\s*([\w.]+)\.class\s*\)/g)) {
      const cls = m[1].split(".").pop()!;
      if (cls) fileModels.add(cls);
    }

    // Extract all params.put("key", ...) in this file
    const fileParams = new Set<string>();
    for (const m of clean.matchAll(/params\.put\s*\(\s*"([^"]+)"/g)) {
      fileParams.add(m[1]);
    }
    // Also check HashMap / map.put("key"
    for (const m of clean.matchAll(/\bmap\.put\s*\(\s*"([^"]+)"/g)) {
      fileParams.add(m[1]);
    }

    // Request types
    const reqTypes = new Set<string>();
    if (/\bStringRequest\b/.test(clean)) reqTypes.add("StringRequest");
    if (/\bGZipRequest\b/.test(clean)) reqTypes.add("GZipRequest");
    if (/\bInputStreamVolleyRequest\b/.test(clean)) reqTypes.add("InputStreamVolleyRequest");

    // If a file uses multiple constants, try to narrow params and models by local window around each constant usage
    for (const cName of matchedConsts) {
      const entry = routeByConst.get(cName)!;
      entry.usedInApp = true;
      if (!entry.callerFiles.includes(rel)) entry.callerFiles.push(rel);

      for (const rt of reqTypes) {
        if (!entry.requestTypes.includes(rt)) entry.requestTypes.push(rt);
      }

      if (matchedConsts.length === 1) {
        for (const p of fileParams) {
          if (!entry.requestParams.includes(p)) entry.requestParams.push(p);
        }
        for (const modName of fileModels) {
          if (!entry.responseRootModels.includes(modName)) entry.responseRootModels.push(modName);
        }
      } else {
        // Multi-route file: look within +/- 180 lines of the route usage and fallback to fileModels if none found nearby
        const lines = clean.split("\n");
        const localParams = new Set<string>();
        const localModels = new Set<string>();
        const re = new RegExp(`\\b${cName}\\b`);
        for (let idx = 0; idx < lines.length; idx++) {
          if (/^\s*import\b/.test(lines[idx])) continue;
          if (!re.test(lines[idx])) continue;
          const start = Math.max(0, idx - 10);
          const end = Math.min(lines.length, idx + 150);
          const slice = lines.slice(start, end).join("\n");
          for (const m of slice.matchAll(/(?:params|map)\.put\s*\(\s*"([^"]+)"/g)) {
            localParams.add(m[1]);
          }
          for (const m of slice.matchAll(/fromJson\s*\([^;]*?,\s*([\w.]+)\.class\s*\)/g)) {
            localModels.add(m[1].split(".").pop()!);
          }
          // Also check if performOn...Response(response...) is called nearby and scan that helper method!
          for (const m of slice.matchAll(/\b(perform\w+|parse\w+|handle\w+)\s*\(\s*response\b/g)) {
            const helperName = m[1];
            const helperRe = new RegExp(`void\\s+${helperName}\\s*\\([^{]*\\{([\\s\\S]{0,4000})`);
            const hm = clean.match(helperRe);
            if (hm) {
              for (const fm of hm[1].matchAll(/fromJson\s*\([^;]*?,\s*([\w.]+)\.class\s*\)/g)) {
                localModels.add(fm[1].split(".").pop()!);
              }
            }
          }
        }
        const chosenParams = localParams.size > 0 ? localParams : fileParams;
        const chosenModels = localModels.size > 0 ? localModels : fileModels;
        for (const p of chosenParams) {
          if (!entry.requestParams.includes(p)) entry.requestParams.push(p);
        }
        for (const modName of chosenModels) {
          if (!entry.responseRootModels.includes(modName)) entry.responseRootModels.push(modName);
        }
      }
    }
  }

  // Also capture literal "updateToken" or AppConstants.URL_API + "..." usages if any
  for (const [file, info] of fileContents.entries()) {
    if (file === APP_CONSTANTS_PATH) continue;
    for (const m of info.clean.matchAll(/URL_API\s*\+\s*"([^"]+)"/g)) {
      const literalRoute = m[1];
      const matchEntry = routeEntries.find((r) => r.route === literalRoute);
      if (matchEntry) {
        matchEntry.usedInApp = true;
        if (!matchEntry.callerFiles.includes(info.rel)) matchEntry.callerFiles.push(info.rel);
      }
    }
  }

  // UI Inventory: Activities, Fragments, ViewPagerAdapters, CreateEditView forms
  const activities: ActivityInfo[] = [];
  const fragments: FragmentInfo[] = [];
  const viewPagerAdapters: ViewPagerAdapterInfo[] = [];
  const createEditForms: string[] = [];

  // First pass: collect Activity, Fragment, ViewPagerAdapter definitions
  for (const [file, info] of fileContents.entries()) {
    const { clean, rel } = info;
    const pkgMatch = clean.match(/^\s*package\s+([\w.]+)\s*;/m);
    const pkg = pkgMatch ? pkgMatch[1] : "in.thinktek.aayaa";

    // Activity class?
    const actMatch = clean.match(/\bpublic\s+(?:abstract\s+)?class\s+(\w+)\s+extends\s+(\w*Activity)\b/);
    if (actMatch) {
      const simpleName = actMatch[1];
      const superClass = actMatch[2];
      const fqcn = `${pkg}.${simpleName}`;
      const isCreateEditView = rel.startsWith("ui/activity/createEditView/");
      if (isCreateEditView) createEditForms.push(fqcn);

      const extras: Array<{ key: string; type: string }> = [];
      const seenExtras = new Set<string>();
      for (const m of clean.matchAll(/getIntent\(\)\s*(?:\.\s*getExtras\(\))?\s*\.\s*get(\w+?)(?:Extra)?\s*\(\s*"([^"]+)"/g)) {
        const key = `${m[2]}:${m[1]}`;
        if (!seenExtras.has(key)) {
          seenExtras.add(key);
          extras.push({ key: m[2], type: m[1] });
        }
      }
      for (const m of clean.matchAll(/\bextras\s*\.\s*get(\w+?)\s*\(\s*"([^"]+)"/g)) {
        const key = `${m[2]}:${m[1]}`;
        if (!seenExtras.has(key)) {
          seenExtras.add(key);
          extras.push({ key: m[2], type: m[1] });
        }
      }

      const layoutMatch = clean.match(/setContentView\s*\(\s*R\.layout\.(\w+)\s*\)/);
      const vpAdapters = Array.from(new Set(Array.from(clean.matchAll(/\b(ViewPager\w+Adapter)\b/g)).map((m) => m[1])));
      const routesRef = routeEntries
        .filter((r) => new RegExp(`\\b${r.constantName}\\b`).test(clean))
        .map((r) => r.route);

      activities.push({
        simpleName,
        fqcn,
        relativePath: rel,
        superClass,
        isCreateEditView,
        manifestDeclared: manifestDeclared.has(fqcn),
        incomingJavaRefs: 0,
        incomingRefFiles: [],
        intentExtras: extras,
        layoutXml: layoutMatch ? layoutMatch[1] : null,
        viewPagerAdapters: vpAdapters,
        routesReferenced: routesRef,
      });
    }

    // Fragment class?
    const fragMatch = clean.match(/\bpublic\s+(?:abstract\s+)?class\s+(\w+)\s+extends\s+(\w*Fragment)\b/);
    if (fragMatch) {
      const simpleName = fragMatch[1];
      const superClass = fragMatch[2];
      const fqcn = `${pkg}.${simpleName}`;
      const args: Array<{ key: string; type: string }> = [];
      const seenArgs = new Set<string>();
      for (const m of clean.matchAll(/(?:getArguments\(\)|bundle|args)\s*\.\s*get(\w+)\s*\(\s*"([^"]+)"/g)) {
        const key = `${m[2]}:${m[1]}`;
        if (!seenArgs.has(key)) {
          seenArgs.add(key);
          args.push({ key: m[2], type: m[1] });
        }
      }
      const layoutMatch = clean.match(/inflate\s*\(\s*R\.layout\.(\w+)/);
      const routesRef = routeEntries
        .filter((r) => new RegExp(`\\b${r.constantName}\\b`).test(clean))
        .map((r) => r.route);

      fragments.push({
        simpleName,
        fqcn,
        relativePath: rel,
        superClass,
        bundleArgs: args,
        layoutXml: layoutMatch ? layoutMatch[1] : null,
        usedInViewPagers: [],
        routesReferenced: routesRef,
      });
    }

    // ViewPagerAdapter class?
    if (rel.startsWith("adapter/viewPagerAdapter/")) {
      const vpMatch = clean.match(/\bpublic\s+class\s+(\w+)\s+extends\s+\w*Fragment(?:State)?PagerAdapter\b/);
      if (vpMatch) {
        const simpleName = vpMatch[1];
        const fqcn = `${pkg}.${simpleName}`;
        const fragSet = new Set<string>();
        for (const m of clean.matchAll(/\bnew\s+(?:[\w.]+\.)?(\w+Fragment)\s*\(/g)) {
          fragSet.add(m[1]);
        }
        for (const m of clean.matchAll(/\b(\w+Fragment)\.newInstance\s*\(/g)) {
          fragSet.add(m[1]);
        }
        const titles: string[] = [];
        for (const m of clean.matchAll(/return\s+"([^"]+)"/g)) {
          titles.push(m[1]);
        }
        viewPagerAdapters.push({
          simpleName,
          fqcn,
          relativePath: rel,
          fragments: Array.from(fragSet),
          tabTitleHint: titles,
        });
      }
    }
  }

  // Cross-link incoming refs for Activities and ViewPager usages for Fragments
  const vpFragMap = new Map<string, Set<string>>();
  for (const vp of viewPagerAdapters) {
    for (const f of vp.fragments) {
      if (!vpFragMap.has(f)) vpFragMap.set(f, new Set());
      vpFragMap.get(f)!.add(vp.simpleName);
    }
  }
  for (const frag of fragments) {
    frag.usedInViewPagers = Array.from(vpFragMap.get(frag.simpleName) ?? []);
  }

  for (const act of activities) {
    const refRe = new RegExp(`\\b${act.simpleName}\\b`);
    for (const [file, info] of fileContents.entries()) {
      if (info.rel === act.relativePath) continue;
      if (refRe.test(info.clean)) {
        act.incomingJavaRefs++;
        if (act.incomingRefFiles.length < 15) {
          act.incomingRefFiles.push(info.rel);
        }
      }
    }
  }

  // Also include any files under createEditView/ even if class name doesn't end with Activity (just in case)
  const createEditFiles = walkFiles(path.join(JAVA_PKG_ROOT, "ui/activity/createEditView"), ".java").map((f) =>
    toPosix(path.relative(JAVA_PKG_ROOT, f))
  );

  // Distinct root classes passed to fromJson across the codebase
  const allFromJsonRoots = new Set<string>();
  for (const [, info] of fileContents.entries()) {
    for (const m of info.clean.matchAll(/fromJson\s*\([^;]*?,\s*([\w.]+)\.class\s*\)/g)) {
      allFromJsonRoots.add(m[1].split(".").pop()!);
    }
  }

  const serviceFiles = walkFiles(path.join(JAVA_PKG_ROOT, "service"), ".java").map((f) =>
    toPosix(path.relative(JAVA_PKG_ROOT, f))
  );

  return {
    routeEntries,
    activities,
    fragments,
    viewPagerAdapters,
    createEditFiles,
    allFromJsonRoots: Array.from(allFromJsonRoots).sort(),
    serviceFiles,
    modelCount: modelNames.size,
  };
}

function main() {
  const routes = parseAppConstantsRoutes();
  const models = parseModels();
  const phpRoutes = parsePhpRoutes();
  const mysqlTables = parseMysqlTables();

  const analyzed = analyzeCodebase(routes, models, phpRoutes, mysqlTables);

  const stats = {
    generatedAt: new Date().toISOString(),
    totalAppConstantsRoutes: analyzed.routeEntries.length,
    usedAppConstantsRoutes: analyzed.routeEntries.filter((r) => r.usedInApp).length,
    unusedAppConstantsRoutes: analyzed.routeEntries.filter((r) => !r.usedInApp).length,
    routesWithFromJsonModel: analyzed.routeEntries.filter((r) => r.responseRootModels.length > 0).length,
    routesImplementedInPhp: analyzed.routeEntries.filter((r) => r.phpImplemented).length,
    totalServiceFiles: analyzed.serviceFiles.length,
    totalModelClasses: Object.keys(models).length,
    distinctFromJsonRootClasses: analyzed.allFromJsonRoots.length,
    totalMysqlTables: Object.keys(mysqlTables).length,
    totalActivities: analyzed.activities.length,
    manifestDeclaredActivities: analyzed.activities.filter((a) => a.manifestDeclared).length,
    totalFragments: analyzed.fragments.length,
    totalCreateEditViewFiles: analyzed.createEditFiles.length,
    totalViewPagerAdapters: analyzed.viewPagerAdapters.length,
  };

  const catalog = {
    stats,
    routes: analyzed.routeEntries,
    models,
    mysqlTables,
    fromJsonRootClasses: analyzed.allFromJsonRoots,
    uiInventory: {
      activities: analyzed.activities,
      fragments: analyzed.fragments,
      createEditViewFiles: analyzed.createEditFiles,
      viewPagerAdapters: analyzed.viewPagerAdapters,
    },
  };

  const uiInventory = {
    stats: {
      totalActivities: stats.totalActivities,
      manifestDeclaredActivities: stats.manifestDeclaredActivities,
      totalFragments: stats.totalFragments,
      totalCreateEditViewFiles: stats.totalCreateEditViewFiles,
      totalViewPagerAdapters: stats.totalViewPagerAdapters,
    },
    activities: analyzed.activities,
    fragments: analyzed.fragments,
    createEditViewFiles: analyzed.createEditFiles,
    viewPagerAdapters: analyzed.viewPagerAdapters,
  };

  mkdirSync(import.meta.dir, { recursive: true });
  writeFileSync(OUT_CATALOG, JSON.stringify(catalog, null, 2) + "\n", "utf8");
  writeFileSync(OUT_UI_INVENTORY, JSON.stringify(uiInventory, null, 2) + "\n", "utf8");

  console.log("Extracted contract catalog:", JSON.stringify(stats, null, 2));
}

main();
