#!/usr/bin/env bun
import { existsSync, mkdirSync, writeFileSync } from "node:fs";
import path from "node:path";

export const APP_PACKAGE = "in.thinktek.aayaa";
export const SPLASH_COMPONENT = `${APP_PACKAGE}/.ui.activity.start.SplashActivity`;
export const DEFAULT_ADB_TIMEOUT_MS = 25_000;

export interface UiNode {
  text: string;
  resourceId: string;
  className: string;
  pkg: string;
  contentDesc: string;
  clickable: boolean;
  bounds: string;
  x1: number;
  y1: number;
  x2: number;
  y2: number;
  centerX: number;
  centerY: number;
}

export interface AdbResult {
  code: number;
  stdout: Buffer;
  stderr: string;
}

export async function runAdb(
  serial: string,
  args: string[],
  timeoutMs = DEFAULT_ADB_TIMEOUT_MS
): Promise<AdbResult> {
  const proc = Bun.spawn(["adb", "-s", serial, ...args], {
    stdout: "pipe",
    stderr: "pipe",
  });

  let timedOut = false;
  const timer = setTimeout(() => {
    timedOut = true;
    try {
      proc.kill("SIGKILL");
    } catch {
      // ignore
    }
  }, timeoutMs);

  const [stdoutArr, stderrText, code] = await Promise.all([
    new Response(proc.stdout).arrayBuffer(),
    new Response(proc.stderr).text(),
    proc.exited,
  ]);
  clearTimeout(timer);

  if (timedOut) {
    throw new Error(`adb -s ${serial} ${args.join(" ")} timed out after ${timeoutMs}ms`);
  }

  return {
    code,
    stdout: Buffer.from(stdoutArr),
    stderr: stderrText.trim(),
  };
}

export function shellQuote(arg: string): string {
  if (/^[a-zA-Z0-9_./:=+-]+$/.test(arg)) return arg;
  return `'${arg.replace(/'/g, `'"'"'`)}'`;
}

export async function forceStop(serial: string, pkg = APP_PACKAGE): Promise<void> {
  await runAdb(serial, ["shell", "am", "force-stop", shellQuote(pkg)]);
}

export interface LaunchOptions {
  role: string;
  targetActivity?: string;
  targetType?: string;
  title?: string;
  openDrawer?: boolean;
  pagerPosition?: number;
  extras?: Record<string, string | number | boolean>;
  waitMs?: number;
}

export function buildSplashAmStartArgs(opts: LaunchOptions): string[] {
  // Never pass -W to `am start` on SplashActivity because SplashActivity finishes immediately!
  // Quote values for Android's `adb shell` sh -c word splitting (spaces/punctuation in titles/extras).
  const cmd = [
    "shell",
    "am",
    "start",
    "-n",
    SPLASH_COMPONENT,
    "--es",
    "demo_role",
    shellQuote(opts.role),
  ];

  if (opts.targetActivity) {
    cmd.push("--es", "demo_target_activity", shellQuote(opts.targetActivity));
  }
  if (opts.targetType) {
    cmd.push("--es", "demo_target_type", shellQuote(opts.targetType));
  }
  if (opts.title) {
    cmd.push("--es", "demo_activity_title", shellQuote(opts.title));
  }
  if (typeof opts.openDrawer === "boolean") {
    cmd.push("--ez", "open_drawer", String(opts.openDrawer));
  }
  if (typeof opts.pagerPosition === "number") {
    cmd.push("--ei", "pager_position", String(opts.pagerPosition));
  }
  if (opts.extras) {
    for (const [k, v] of Object.entries(opts.extras)) {
      const safeKey = shellQuote(k);
      if (typeof v === "boolean") {
        cmd.push("--ez", safeKey, String(v));
      } else if (typeof v === "number" && Number.isInteger(v)) {
        cmd.push("--ei", safeKey, String(v));
      } else {
        cmd.push("--es", safeKey, shellQuote(String(v)));
      }
    }
  }
  return cmd;
}

export async function launchSplash(serial: string, opts: LaunchOptions): Promise<void> {
  const cmd = buildSplashAmStartArgs(opts);
  const res = await runAdb(serial, cmd);
  if (res.code !== 0) {
    throw new Error(`am start failed on ${serial}: ${res.stderr}`);
  }
  await Bun.sleep(opts.waitMs ?? 2500);
}

function decodeXmlEntities(s: string): string {
  return s
    .replace(/&amp;/g, "&")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"')
    .replace(/&apos;/g, "'");
}

function extractAttr(attrs: string, name: string): string {
  const re = new RegExp(`\\b${name}="([^"]*)"`);
  const m = attrs.match(re);
  return m ? decodeXmlEntities(m[1]) : "";
}

export function parseUiNodes(xml: string): UiNode[] {
  const nodes: UiNode[] = [];
  const nodeRe = /<node\b([^>]*?)\/?\s*>/g;
  for (const m of xml.matchAll(nodeRe)) {
    const attrs = m[1];
    const bounds = extractAttr(attrs, "bounds");
    const bm = bounds.match(/\[(\d+),(\d+)\]\[(\d+),(\d+)\]/);
    if (!bm) continue;
    const x1 = Number(bm[1]);
    const y1 = Number(bm[2]);
    const x2 = Number(bm[3]);
    const y2 = Number(bm[4]);
    nodes.push({
      text: extractAttr(attrs, "text"),
      resourceId: extractAttr(attrs, "resource-id"),
      className: extractAttr(attrs, "class"),
      pkg: extractAttr(attrs, "package"),
      contentDesc: extractAttr(attrs, "content-desc"),
      clickable: extractAttr(attrs, "clickable") === "true",
      bounds,
      x1,
      y1,
      x2,
      y2,
      centerX: Math.round((x1 + x2) / 2),
      centerY: Math.round((y1 + y2) / 2),
    });
  }
  return nodes;
}

export async function dumpUiXml(serial: string, outPath?: string): Promise<string> {
  const remotePath = "/sdcard/atlas_ui_dump.xml";
  await runAdb(serial, ["shell", "uiautomator", "dump", remotePath]);
  const res = await runAdb(serial, ["exec-out", "cat", remotePath]);
  const xml = res.stdout.toString("utf8");
  if (outPath) {
    mkdirSync(path.dirname(outPath), { recursive: true });
    writeFileSync(outPath, xml, "utf8");
  }
  return xml;
}

export async function tapXY(serial: string, x: number, y: number, waitMs = 1500): Promise<void> {
  await runAdb(serial, ["shell", "input", "tap", String(Math.round(x)), String(Math.round(y))]);
  if (waitMs > 0) await Bun.sleep(waitMs);
}

export async function tapNode(serial: string, node: UiNode, waitMs = 1500): Promise<void> {
  await tapXY(serial, node.centerX, node.centerY, waitMs);
}

export async function tapByText(serial: string, xml: string, textSubstr: string, waitMs = 1500): Promise<boolean> {
  const nodes = parseUiNodes(xml);
  const lower = textSubstr.toLowerCase();
  const match =
    nodes.find((n) => n.text.toLowerCase() === lower || n.contentDesc.toLowerCase() === lower) ??
    nodes.find((n) => n.text.toLowerCase().includes(lower) || n.contentDesc.toLowerCase().includes(lower));
  if (!match) return false;
  await tapNode(serial, match, waitMs);
  return true;
}

export async function tapByResourceId(serial: string, xml: string, idSubstr: string, waitMs = 1500): Promise<boolean> {
  const nodes = parseUiNodes(xml);
  const match = nodes.find((n) => n.resourceId.includes(idSubstr));
  if (!match) return false;
  await tapNode(serial, match, waitMs);
  return true;
}

export async function swipe(
  serial: string,
  x1: number,
  y1: number,
  x2: number,
  y2: number,
  durationMs = 300,
  waitMs = 1000
): Promise<void> {
  await runAdb(serial, [
    "shell",
    "input",
    "swipe",
    String(Math.round(x1)),
    String(Math.round(y1)),
    String(Math.round(x2)),
    String(Math.round(y2)),
    String(durationMs),
  ]);
  if (waitMs > 0) await Bun.sleep(waitMs);
}

export async function pressBack(serial: string, waitMs = 1000): Promise<void> {
  await runAdb(serial, ["shell", "input", "keyevent", "4"]);
  if (waitMs > 0) await Bun.sleep(waitMs);
}

export async function captureScreen(
  serial: string,
  pngOutPath: string,
  uixOutPath?: string
): Promise<{ bytes: number; xmlLength: number }> {
  mkdirSync(path.dirname(pngOutPath), { recursive: true });
  const cap = await runAdb(serial, ["exec-out", "screencap", "-p"]);
  if (cap.code !== 0 || cap.stdout.length < 100) {
    throw new Error(`screencap failed on ${serial}: code=${cap.code} bytes=${cap.stdout.length} ${cap.stderr}`);
  }
  writeFileSync(pngOutPath, cap.stdout);
  let xmlLength = 0;
  if (uixOutPath) {
    const xml = await dumpUiXml(serial, uixOutPath);
    xmlLength = xml.length;
  }
  return { bytes: cap.stdout.length, xmlLength };
}

export async function getTabNodes(serial: string, xml?: string): Promise<UiNode[]> {
  const src = xml ?? (await dumpUiXml(serial));
  const nodes = parseUiNodes(src);
  return nodes.filter(
    (n) =>
      n.className.includes("TabLayout$TabView") ||
      n.className.includes("ActionBar$Tab") ||
      (n.clickable && n.y1 >= 100 && n.y2 <= 320 && n.text.length > 0)
  );
}

export async function getRecyclerRowNodes(serial: string, xml?: string): Promise<UiNode[]> {
  const src = xml ?? (await dumpUiXml(serial));
  const nodes = parseUiNodes(src);
  const rv = nodes.find((n) => n.className.includes("RecyclerView"));
  if (!rv) return [];
  return nodes.filter(
    (n) =>
      n.pkg === APP_PACKAGE &&
      n.y1 >= rv.y1 &&
      n.y2 <= rv.y2 &&
      n.x2 - n.x1 >= 300 &&
      n.y2 - n.y1 >= 60 &&
      n.clickable
  );
}

export async function setupEmulator(serial: string, apkPath?: string): Promise<void> {
  // Wait for sys.boot_completed == 1
  for (let i = 0; i < 60; i++) {
    try {
      const res = await runAdb(serial, ["shell", "getprop", "sys.boot_completed"], 10_000);
      if (res.stdout.toString("utf8").trim() === "1") break;
    } catch {
      // retry
    }
    await Bun.sleep(2000);
  }
  await runAdb(serial, ["shell", "settings", "put", "secure", "immersive_mode_confirmations", "confirmed"]);
  if (apkPath) {
    if (!existsSync(apkPath)) throw new Error(`APK not found: ${apkPath}`);
    const inst = await runAdb(serial, ["install", "-r", apkPath], 60_000);
    if (inst.code !== 0) {
      throw new Error(`APK install failed on ${serial}: ${inst.stderr}`);
    }
  }
}

async function main() {
  const [cmd, serial, ...rest] = process.argv.slice(2);
  if (!cmd || !serial) {
    console.log("Usage: bun driver.ts <setup|force-stop|launch|capture|dump|tap-text|tap-id|back> <emulator-serial> [args...]");
    process.exit(1);
  }
  switch (cmd) {
    case "setup":
      await setupEmulator(serial, rest[0]);
      console.log(`Setup complete for ${serial}`);
      break;
    case "force-stop":
      await forceStop(serial);
      break;
    case "launch": {
      const [role, targetActivity, targetType] = rest;
      await forceStop(serial);
      await launchSplash(serial, { role: role || "SchoolAdmin", targetActivity, targetType });
      console.log(`Launched ${role} on ${serial}`);
      break;
    }
    case "capture": {
      const [pngPath, uixPath] = rest;
      const out = await captureScreen(serial, pngPath, uixPath);
      console.log(JSON.stringify(out));
      break;
    }
    case "dump": {
      const xml = await dumpUiXml(serial, rest[0]);
      if (!rest[0]) console.log(xml);
      break;
    }
    case "tap-text": {
      const xml = await dumpUiXml(serial);
      const ok = await tapByText(serial, xml, rest[0] || "");
      console.log(ok ? "tapped" : "not_found");
      process.exit(ok ? 0 : 1);
    }
    case "tap-id": {
      const xml = await dumpUiXml(serial);
      const ok = await tapByResourceId(serial, xml, rest[0] || "");
      console.log(ok ? "tapped" : "not_found");
      process.exit(ok ? 0 : 1);
    }
    case "back":
      await pressBack(serial);
      break;
    default:
      console.error(`Unknown command: ${cmd}`);
      process.exit(1);
  }
}

if (import.meta.main) {
  main().catch((err) => {
    console.error(err);
    process.exit(1);
  });
}
