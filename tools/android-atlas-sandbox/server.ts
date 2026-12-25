#!/usr/bin/env bun
import { existsSync, mkdirSync, readFileSync } from "node:fs";
import { appendFile } from "node:fs/promises";
import path from "node:path";
import { deflateSync } from "node:zlib";
import {
  type CatalogRoute,
  type ContractCatalog,
  generateSyntheticCsv,
  generateSyntheticPdf,
  generateSyntheticPng,
  resolveRoutePayload,
} from "./fixtures/sunrise-school";

const CATALOG_PATH = path.join(import.meta.dir, "contract-catalog.json");
const DEFAULT_LOG_DIR = process.env.ATLAS_LOG_DIR || "/tmp/android-atlas-sandbox-logs";

export interface SandboxStats {
  startedAt: string;
  totalRequests: number;
  routesLoaded: number;
  modelsLoaded: number;
  unhandledCount: number;
  unhandledRoutes: string[];
  byRoute: Record<string, number>;
  avgLatencyMs: number;
}

export function loadCatalog(catalogPath = CATALOG_PATH): {
  catalog: ContractCatalog;
  routeMap: Map<string, CatalogRoute>;
} {
  const catalog = JSON.parse(readFileSync(catalogPath, "utf8")) as ContractCatalog;
  const routeMap = new Map<string, CatalogRoute>();
  for (const r of catalog.routes) {
    routeMap.set(r.route, r);
  }
  return { catalog, routeMap };
}

async function parseRequestParams(req: Request, url: URL): Promise<Record<string, string>> {
  const params: Record<string, string> = {};
  for (const [k, v] of url.searchParams.entries()) {
    params[k] = v;
  }

  if (req.method === "POST" || req.method === "PUT" || req.method === "PATCH") {
    const ct = (req.headers.get("content-type") || "").toLowerCase();
    try {
      if (ct.includes("application/json")) {
        const text = await req.text();
        if (text.trim()) {
          const parsed = JSON.parse(text) as Record<string, unknown>;
          for (const [k, v] of Object.entries(parsed)) {
            params[k] = v == null ? "" : String(v);
          }
        }
      } else if (ct.includes("multipart/form-data")) {
        const form = await req.formData();
        for (const [k, v] of form.entries()) {
          if (typeof v === "string") params[k] = v;
          else params[k] = v.name || "uploaded_file";
        }
      } else {
        const text = await req.text();
        if (text.trim()) {
          const sp = new URLSearchParams(text);
          for (const [k, v] of sp.entries()) {
            params[k] = v;
          }
        }
      }
    } catch {
      // Ignore malformed body in synthetic harness; return 200 with defaults
    }
  }
  return params;
}

export function createSandboxHandler(options?: { logDir?: string; catalogPath?: string }) {
  const { catalog, routeMap } = loadCatalog(options?.catalogPath ?? CATALOG_PATH);
  const logDir = options?.logDir ?? DEFAULT_LOG_DIR;
  let logReady = false;
  const logFile = path.join(logDir, "requests.jsonl");

  const ensureLogDir = () => {
    if (logReady) return;
    if (!existsSync(logDir)) {
      mkdirSync(logDir, { recursive: true });
    }
    logReady = true;
  };

  const startedAt = new Date().toISOString();
  const startedMs = Date.now();
  let totalRequests = 0;
  let totalLatencyMs = 0;
  const byRoute: Record<string, number> = {};
  const unhandledSet = new Set<string>();
  const pngCache = new Map<string, Uint8Array>();

  const getCachedPng = (key: string): Uint8Array => {
    let hit = pngCache.get(key);
    if (!hit) {
      if (pngCache.size > 64) pngCache.clear();
      hit = generateSyntheticPng(key, 128, 128);
      pngCache.set(key, hit);
    }
    return hit;
  };

  let pendingLogLines: string[] = [];
  let flushScheduled = false;

  const flushLogs = () => {
    flushScheduled = false;
    if (pendingLogLines.length === 0) return;
    const chunk = pendingLogLines.join("");
    pendingLogLines = [];
    try {
      ensureLogDir();
      void appendFile(logFile, chunk, "utf8").catch(() => {});
    } catch {
      // Never block response if logging fails
    }
  };

  const logRequest = (entry: Record<string, unknown>) => {
    if (pendingLogLines.length >= 2000) pendingLogLines.shift();
    pendingLogLines.push(JSON.stringify(entry) + "\n");
    if (!flushScheduled) {
      flushScheduled = true;
      setTimeout(flushLogs, 25);
    }
  };

  return async function handleRequest(req: Request): Promise<Response> {
    const t0 = performance.now();
    const url = new URL(req.url);
    const pathname = url.pathname;

    // 1. Atlas telemetry routes
    if (pathname === "/__atlas/health") {
      return Response.json({
        ok: true,
        service: "android-atlas-sandbox",
        uptimeMs: Date.now() - startedMs,
        routesLoaded: catalog.routes.length,
        modelsLoaded: Object.keys(catalog.models).length,
        totalRequests,
        unhandledCount: unhandledSet.size,
      });
    }

    if (pathname === "/__atlas/stats") {
      const stats: SandboxStats = {
        startedAt,
        totalRequests,
        routesLoaded: catalog.routes.length,
        modelsLoaded: Object.keys(catalog.models).length,
        unhandledCount: unhandledSet.size,
        unhandledRoutes: Array.from(unhandledSet),
        byRoute,
        avgLatencyMs: totalRequests > 0 ? Number((totalLatencyMs / totalRequests).toFixed(2)) : 0,
      };
      return Response.json(stats);
    }

    if (pathname === "/__atlas/unhandled") {
      return Response.json({
        count: unhandledSet.size,
        routes: Array.from(unhandledSet),
      });
    }

    totalRequests++;

    // 2. Static / synthetic media & document routes (/files/* or extension downloads)
    if (pathname.startsWith("/files/") || /\.(png|jpe?g|webp|gif|pdf|csv)$/i.test(pathname)) {
      const lower = pathname.toLowerCase();
      let res: Response;
      if (lower.endsWith(".pdf")) {
        const pdf = generateSyntheticPdf(`Sunrise Public School - ${path.basename(pathname)}`);
        res = new Response(pdf, {
          status: 200,
          headers: { "Content-Type": "application/pdf", "Cache-Control": "public, max-age=300" },
        });
      } else if (lower.endsWith(".csv")) {
        const csv = generateSyntheticCsv(lower);
        res = new Response(csv, {
          status: 200,
          headers: {
            "Content-Type": "text/csv; charset=utf-8",
            "Content-Disposition": `attachment; filename="${path.basename(pathname)}"`,
          },
        });
      } else {
        const png = getCachedPng(pathname);
        res = new Response(png, {
          status: 200,
          headers: { "Content-Type": "image/png", "Cache-Control": "public, max-age=300" },
        });
      }
      const latency = performance.now() - t0;
      totalLatencyMs += latency;
      byRoute[pathname] = (byRoute[pathname] ?? 0) + 1;
      logRequest({ ts: new Date().toISOString(), method: req.method, path: pathname, status: 200, latencyMs: Number(latency.toFixed(2)) });
      return res;
    }

    // 3. API routes (/api/<module>/<action> or /api/updateToken)
    if (pathname.startsWith("/api/")) {
      const route = pathname.slice("/api/".length).replace(/\/+$/, "");
      const params = await parseRequestParams(req, url);

      // Download endpoints returning CSV/PDF bytes directly
      if (route === "student/downloadListOfStudents" || route === "attendance/downloadDefaulterStudentsList") {
        const csv = generateSyntheticCsv(route.toLowerCase());
        const latency = performance.now() - t0;
        totalLatencyMs += latency;
        byRoute[route] = (byRoute[route] ?? 0) + 1;
        logRequest({ ts: new Date().toISOString(), method: req.method, route, status: 200, kind: "csv", latencyMs: Number(latency.toFixed(2)) });
        return new Response(csv, {
          status: 200,
          headers: {
            "Content-Type": "text/csv; charset=utf-8",
            "Content-Disposition": `attachment; filename="${route.replace("/", "_")}.csv"`,
          },
        });
      }

      const known = routeMap.has(route);
      if (!known) {
        unhandledSet.add(route);
      }

      const payload = resolveRoutePayload(route, params, catalog, routeMap);
      const jsonText = JSON.stringify(payload);
      const isCompressedParam = (params.is_compressed ?? "0").trim() === "1";

      // Critical exception in CreateEditApplicationSubject.java:1155-1266:
      // `if (IS_COMPRESSED > 0) StringRequest else GZipRequest` (inverted!).
      // When IS_COMPRESSED=0 (is_compressed=0 or omitted), it executes GZipRequest (InflaterInputStream).
      const shouldDeflate =
        route === "vacancy/getIndividualGuestTeacherSubject"
          ? !isCompressedParam
          : isCompressedParam;

      const latency = performance.now() - t0;
      totalLatencyMs += latency;
      byRoute[route] = (byRoute[route] ?? 0) + 1;

      logRequest({
        ts: new Date().toISOString(),
        method: req.method,
        route,
        known,
        compressed: shouldDeflate,
        role: params.user_sub_account_type || "",
        type: params.type || "",
        status: 200,
        latencyMs: Number(latency.toFixed(2)),
      });

      if (shouldDeflate) {
        const deflated = deflateSync(Buffer.from(jsonText, "utf8"));
        return new Response(deflated, {
          status: 200,
          headers: {
            "Content-Type": "application/octet-stream",
            "X-Atlas-Compressed": "zlib-deflate",
          },
        });
      }

      return new Response(jsonText, {
        status: 200,
        headers: {
          "Content-Type": "application/json; charset=utf-8",
        },
      });
    }

    // Fallback 200 for unexpected root probes
    const latency = performance.now() - t0;
    totalLatencyMs += latency;
    unhandledSet.add(pathname);
    logRequest({ ts: new Date().toISOString(), method: req.method, path: pathname, known: false, status: 200, latencyMs: Number(latency.toFixed(2)) });
    return Response.json({ error: false, error_message: "None", response: true, path: pathname });
  };
}

if (import.meta.main) {
  const host = process.env.HOST || "127.0.0.1";
  const port = Number(process.env.PORT || 8089);
  const handler = createSandboxHandler();
  const server = Bun.serve({
    hostname: host,
    port,
    fetch: handler,
  });
  console.log(`Aya Android Atlas Sandbox listening on http://${server.hostname}:${server.port}/`);
}
