#!/usr/bin/env bun
import { existsSync, readdirSync, readFileSync, statSync } from "node:fs";
import path from "node:path";
import { inflateSync } from "node:zlib";

const REPO_ROOT = path.resolve(import.meta.dir, "../..");
const DEFAULT_SCREENSHOTS_DIR = path.join(REPO_ROOT, "marketing/screenshots/android-atlas");
const DEFAULT_INDEX_PATH = path.join(REPO_ROOT, "docs/android-atlas/INDEX.md");
const DEFAULT_UI_INVENTORY = path.join(import.meta.dir, "ui-inventory.json");

const BANNED_UIX_PHRASES = [
  "There was a problem communicating",
  "Could not reach",
  "Please check your internet connection",
  "Api token invalid",
  "has stopped",
  "isn't responding",
];

const ALLOWED_DIMENSIONS = new Set(["720x1280", "1280x720"]);

export interface PngCheckResult {
  file: string;
  ok: boolean;
  width: number;
  height: number;
  uniqueSampleColors: number;
  reason?: string;
}

export interface UixCheckResult {
  file: string;
  ok: boolean;
  matchedErrors: string[];
  hasSystemUiOverlay: boolean;
  reason?: string;
}

function walkFiles(dir: string, ext: string, out: string[] = []): string[] {
  if (!existsSync(dir)) return out;
  for (const entry of readdirSync(dir)) {
    const full = path.join(dir, entry);
    const st = statSync(full);
    if (st.isDirectory()) walkFiles(full, ext, out);
    else if (full.endsWith(ext)) out.push(full);
  }
  return out.sort();
}

export function inspectPng(filePath: string, enforceDimensions = true): PngCheckResult {
  if (!existsSync(filePath)) {
    return { file: filePath, ok: false, width: 0, height: 0, uniqueSampleColors: 0, reason: "file_missing" };
  }
  const buf = readFileSync(filePath);
  const sig = [137, 80, 78, 71, 13, 10, 26, 10];
  if (buf.length < 33 || !sig.every((b, i) => buf[i] === b)) {
    return { file: filePath, ok: false, width: 0, height: 0, uniqueSampleColors: 0, reason: "invalid_png_signature" };
  }

  // Parse chunks: IHDR first, collect IDAT payloads
  let offset = 8;
  let width = 0;
  let height = 0;
  let bitDepth = 8;
  let colorType = 6;
  const idatParts: Buffer[] = [];

  while (offset + 8 <= buf.length) {
    const len = buf.readUInt32BE(offset);
    const type = buf.subarray(offset + 4, offset + 8).toString("ascii");
    const dataStart = offset + 8;
    const dataEnd = dataStart + len;
    if (dataEnd > buf.length) break;

    if (type === "IHDR" && len >= 13) {
      width = buf.readUInt32BE(dataStart);
      height = buf.readUInt32BE(dataStart + 4);
      bitDepth = buf[dataStart + 8];
      colorType = buf[dataStart + 9];
    } else if (type === "IDAT") {
      idatParts.push(buf.subarray(dataStart, dataEnd));
    } else if (type === "IEND") {
      break;
    }
    offset = dataEnd + 4; // skip CRC
  }

  if (width === 0 || height === 0 || idatParts.length === 0) {
    return { file: filePath, ok: false, width, height, uniqueSampleColors: 0, reason: "missing_ihdr_or_idat" };
  }

  if (enforceDimensions && !ALLOWED_DIMENSIONS.has(`${width}x${height}`)) {
    return {
      file: filePath,
      ok: false,
      width,
      height,
      uniqueSampleColors: 0,
      reason: `unexpected_dimensions_${width}x${height}`,
    };
  }

  // Decompress IDAT and sample pixels across rows to detect flat/blank frames
  let raw: Buffer;
  try {
    raw = inflateSync(Buffer.concat(idatParts));
  } catch {
    return { file: filePath, ok: false, width, height, uniqueSampleColors: 0, reason: "idat_inflate_failed" };
  }

  const bpp = colorType === 6 ? 4 : colorType === 2 ? 3 : colorType === 4 ? 2 : 1;
  const scanlineBytes = Math.ceil((width * bpp * bitDepth) / 8);
  const stride = 1 + scanlineBytes;
  const sampleSet = new Set<string>();

  // Unfilter PNG scanlines accurately (filters 0=None, 1=Sub, 2=Up, 3=Avg, 4=Paeth)
  const prevRow = new Uint8Array(scanlineBytes);
  const currRow = new Uint8Array(scanlineBytes);
  const rowStep = Math.max(1, Math.floor(height / 40));
  const colStep = Math.max(1, Math.floor(width / 30));

  for (let y = 0; y < height; y++) {
    const rowOff = y * stride;
    if (rowOff + stride > raw.length) break;
    const filter = raw[rowOff];
    for (let i = 0; i < scanlineBytes; i++) {
      const xByte = raw[rowOff + 1 + i];
      const a = i >= bpp ? currRow[i - bpp] : 0;
      const b = prevRow[i];
      const c = i >= bpp ? prevRow[i - bpp] : 0;
      let val = xByte;
      if (filter === 1) val = (xByte + a) & 0xff;
      else if (filter === 2) val = (xByte + b) & 0xff;
      else if (filter === 3) val = (xByte + ((a + b) >> 1)) & 0xff;
      else if (filter === 4) {
        const p = a + b - c;
        const pa = Math.abs(p - a);
        const pb = Math.abs(p - b);
        const pc = Math.abs(p - c);
        const pr = pa <= pb && pa <= pc ? a : pb <= pc ? b : c;
        val = (xByte + pr) & 0xff;
      }
      currRow[i] = val;
    }

    if (y % rowStep === 0) {
      for (let x = 0; x < width; x += colStep) {
        const px = x * bpp;
        if (px + 2 < scanlineBytes) {
          sampleSet.add(`${currRow[px]},${currRow[px + 1]},${currRow[px + 2]}`);
        } else if (px < scanlineBytes) {
          sampleSet.add(`${currRow[px]}`);
        }
        if (sampleSet.size > 64) break;
      }
      if (sampleSet.size > 64) break;
    }
    prevRow.set(currRow);
  }

  if (sampleSet.size < 4) {
    return {
      file: filePath,
      ok: false,
      width,
      height,
      uniqueSampleColors: sampleSet.size,
      reason: `blank_or_flat_frame_colors=${sampleSet.size}`,
    };
  }

  return { file: filePath, ok: true, width, height, uniqueSampleColors: sampleSet.size };
}

export function inspectUix(xmlPath: string): UixCheckResult {
  if (!existsSync(xmlPath)) {
    return { file: xmlPath, ok: false, matchedErrors: ["file_missing"], hasSystemUiOverlay: false, reason: "file_missing" };
  }
  const xml = readFileSync(xmlPath, "utf8");
  const lower = xml.toLowerCase();
  const matchedErrors = BANNED_UIX_PHRASES.filter((p) => lower.includes(p.toLowerCase()));

  // Detect SystemUI modal/immersive overlay (ignore normal top statusbar / bottom navbar nodes)
  const hasSystemUiOverlay =
    /package="com\.android\.systemui"[^>]+(?:Viewing full screen|Got it|immersive|Allow\s+Aya\s+to)/i.test(xml) ||
    /text="(?:Viewing full screen|Got it)"/i.test(xml);

  const ok = matchedErrors.length === 0 && !hasSystemUiOverlay && xml.includes("<hierarchy");
  const reasons: string[] = [];
  if (!xml.includes("<hierarchy")) reasons.push("invalid_uix_xml");
  if (matchedErrors.length > 0) reasons.push(`banned_phrases:${matchedErrors.join("|")}`);
  if (hasSystemUiOverlay) reasons.push("systemui_blocking_overlay");

  return {
    file: xmlPath,
    ok,
    matchedErrors,
    hasSystemUiOverlay,
    reason: reasons.length ? reasons.join("; ") : undefined,
  };
}

export function verifyCoverageAgainstIndex(
  indexPath = DEFAULT_INDEX_PATH,
  uiInventoryPath = DEFAULT_UI_INVENTORY
): { ok: boolean; errors: string[]; summary: Record<string, number> } {
  const errors: string[] = [];
  if (!existsSync(uiInventoryPath)) {
    return { ok: false, errors: [`Missing ${uiInventoryPath}`], summary: {} };
  }
  if (!existsSync(indexPath)) {
    return { ok: false, errors: [`Missing ${indexPath}`], summary: {} };
  }

  const inv = JSON.parse(readFileSync(uiInventoryPath, "utf8")) as {
    activities: Array<{ simpleName: string; fqcn: string; isCreateEditView: boolean }>;
    fragments: Array<{ simpleName: string; fqcn: string }>;
    createEditViewFiles: string[];
    viewPagerAdapters?: Array<{ simpleName: string; fqcn: string }>;
  };
  const indexText = readFileSync(indexPath, "utf8");

  let missingActivities = 0;
  for (const act of inv.activities) {
    if (!indexText.includes(act.simpleName)) {
      missingActivities++;
      if (missingActivities <= 20) errors.push(`INDEX.md missing Activity: ${act.fqcn}`);
    }
  }

  let missingFragments = 0;
  for (const frag of inv.fragments) {
    if (!indexText.includes(frag.simpleName)) {
      missingFragments++;
      if (missingFragments <= 20) errors.push(`INDEX.md missing Fragment: ${frag.fqcn}`);
    }
  }

  let missingForms = 0;
  for (const rel of inv.createEditViewFiles) {
    const simple = path.basename(rel, ".java");
    if (!indexText.includes(simple)) {
      missingForms++;
      if (missingForms <= 20) errors.push(`INDEX.md missing createEditView form: ${rel}`);
    }
  }

  let missingAdapters = 0;
  for (const vp of inv.viewPagerAdapters ?? []) {
    if (!indexText.includes(vp.simpleName)) {
      missingAdapters++;
      if (missingAdapters <= 20) errors.push(`INDEX.md missing ViewPagerAdapter: ${vp.fqcn}`);
    }
  }

  // Verify every screenshot path referenced in INDEX.md exists on disk
  const referencedPaths = new Set<string>();
  for (const m of indexText.matchAll(/marketing\/screenshots\/android-atlas\/[a-zA-Z0-9_/-]+\.png/g)) {
    referencedPaths.add(m[0]);
  }
  let missingScreenshotsOnDisk = 0;
  for (const relPng of referencedPaths) {
    if (!existsSync(path.join(REPO_ROOT, relPng))) {
      missingScreenshotsOnDisk++;
      if (missingScreenshotsOnDisk <= 20) errors.push(`INDEX.md references missing PNG on disk: ${relPng}`);
    }
  }

  // Verify every PNG on disk is referenced in INDEX.md, and zero stray non-PNG/non-MD files exist
  const diskPngs = walkFiles(DEFAULT_SCREENSHOTS_DIR, ".png").map((abs) =>
    path.relative(REPO_ROOT, abs).split(path.sep).join("/")
  );
  let unreferencedOnDisk = 0;
  for (const relPng of diskPngs) {
    if (!referencedPaths.has(relPng)) {
      unreferencedOnDisk++;
      if (unreferencedOnDisk <= 20) errors.push(`PNG on disk not referenced in INDEX.md: ${relPng}`);
    }
  }

  const walkAll = (dir: string, out: string[] = []): string[] => {
    if (!existsSync(dir)) return out;
    for (const entry of readdirSync(dir)) {
      const full = path.join(dir, entry);
      if (statSync(full).isDirectory()) walkAll(full, out);
      else out.push(full);
    }
    return out;
  };
  const strayScreenshots = walkAll(DEFAULT_SCREENSHOTS_DIR).filter((f) => !f.endsWith(".png"));
  for (const f of strayScreenshots.slice(0, 20)) {
    errors.push(`Stray non-PNG file in screenshots dir: ${path.relative(REPO_ROOT, f)}`);
  }
  const strayDocs = walkAll(path.dirname(indexPath)).filter((f) => !f.endsWith(".md"));
  for (const f of strayDocs.slice(0, 20)) {
    errors.push(`Stray non-MD file in docs/android-atlas: ${path.relative(REPO_ROOT, f)}`);
  }

  return {
    ok: errors.length === 0,
    errors,
    summary: {
      totalActivities: inv.activities.length,
      missingActivities,
      totalFragments: inv.fragments.length,
      missingFragments,
      totalForms: inv.createEditViewFiles.length,
      missingForms,
      totalAdapters: (inv.viewPagerAdapters ?? []).length,
      missingAdapters,
      referencedScreenshots: referencedPaths.size,
      diskScreenshots: diskPngs.length,
      missingScreenshotsOnDisk,
      unreferencedOnDisk,
      strayScreenshots: strayScreenshots.length,
      strayDocs: strayDocs.length,
    },
  };
}

function main() {
  const args = process.argv.slice(2);
  const verifyAll = args.includes("--verify-all");
  const dirFlagIdx = args.indexOf("--dir");
  const uixFlagIdx = args.indexOf("--uix-dir");
  const logFlagIdx = args.indexOf("--log");
  const screenshotsDir = dirFlagIdx >= 0 && args[dirFlagIdx + 1] ? path.resolve(args[dirFlagIdx + 1]) : DEFAULT_SCREENSHOTS_DIR;
  const uixDir = uixFlagIdx >= 0 && args[uixFlagIdx + 1] ? path.resolve(args[uixFlagIdx + 1]) : null;
  const logFile = logFlagIdx >= 0 && args[logFlagIdx + 1] ? path.resolve(args[logFlagIdx + 1]) : null;

  const pngFiles = walkFiles(screenshotsDir, ".png");
  const pngFailures: PngCheckResult[] = [];
  for (const f of pngFiles) {
    const res = inspectPng(f, true);
    if (!res.ok) pngFailures.push(res);
  }

  const uixFailures: UixCheckResult[] = [];
  if (uixDir && existsSync(uixDir)) {
    for (const f of walkFiles(uixDir, ".xml")) {
      const res = inspectUix(f);
      if (!res.ok) uixFailures.push(res);
    }
    for (const f of walkFiles(uixDir, ".uix")) {
      const res = inspectUix(f);
      if (!res.ok) uixFailures.push(res);
    }
  }

  let logErrors: string[] = [];
  if (logFile && existsSync(logFile)) {
    const lines = readFileSync(logFile, "utf8").trim().split("\n").filter(Boolean);
    for (const line of lines) {
      try {
        const entry = JSON.parse(line) as { known?: boolean; status?: number; route?: string; path?: string };
        if (entry.known === false) logErrors.push(`unhandled_route:${entry.route || entry.path}`);
        if (typeof entry.status === "number" && entry.status >= 400) logErrors.push(`http_${entry.status}:${entry.route || entry.path}`);
      } catch {
        // ignore
      }
    }
    logErrors = Array.from(new Set(logErrors));
  }

  let covResult: { ok: boolean; errors: string[]; summary: Record<string, number> } | null = null;
  if (verifyAll) {
    covResult = verifyCoverageAgainstIndex();
  }

  console.log(
    JSON.stringify(
      {
        screenshotsChecked: pngFiles.length,
        pngFailures,
        uixFailures,
        logErrors,
        coverage: covResult,
      },
      null,
      2
    )
  );

  if (
    pngFailures.length > 0 ||
    uixFailures.length > 0 ||
    logErrors.length > 0 ||
    (verifyAll && pngFiles.length === 0) ||
    (covResult && !covResult.ok)
  ) {
    process.exit(1);
  }
}

if (import.meta.main) {
  main();
}
