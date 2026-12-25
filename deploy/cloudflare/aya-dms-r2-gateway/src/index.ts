// AIDEV-NOTE: SigV4-authenticated streaming R2 gateway for S3CompatibleStorageAdapter; secrets live in Wrangler secrets only.

const enc = new TextEncoder();
const MAX_CLOCK_SKEW_MS = 15 * 60 * 1000;

async function sha256Bytes(data: string | Uint8Array): Promise<ArrayBuffer> {
  const bytes = typeof data === "string" ? enc.encode(data) : data;
  return crypto.subtle.digest("SHA-256", bytes);
}

async function sha256Hex(data: string): Promise<string> {
  return bufToHex(await sha256Bytes(data));
}

async function hmacSha256(key: ArrayBuffer | Uint8Array, message: string): Promise<ArrayBuffer> {
  const cryptoKey = await crypto.subtle.importKey(
    "raw",
    key,
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"],
  );
  return crypto.subtle.sign("HMAC", cryptoKey, enc.encode(message));
}

function bufToHex(buf: ArrayBuffer): string {
  const arr = new Uint8Array(buf);
  let out = "";
  for (let i = 0; i < arr.length; i++) {
    out += arr[i].toString(16).padStart(2, "0");
  }
  return out;
}

function hexToBytes(hex: string): Uint8Array | null {
  if (hex.length % 2 !== 0 || !/^[0-9a-fA-F]+$/.test(hex)) {
    return null;
  }
  const out = new Uint8Array(hex.length / 2);
  for (let i = 0; i < out.length; i++) {
    out[i] = parseInt(hex.slice(i * 2, i * 2 + 2), 16);
  }
  return out;
}

async function constantTimeStringEqual(a: string, b: string): Promise<boolean> {
  const [ha, hb] = await Promise.all([sha256Bytes(a), sha256Bytes(b)]);
  return crypto.subtle.timingSafeEqual(ha, hb);
}

function parseAmzDateMs(amzDate: string): number | null {
  const m = /^(\d{4})(\d{2})(\d{2})T(\d{2})(\d{2})(\d{2})Z$/.exec(amzDate);
  if (!m) return null;
  return Date.UTC(
    Number(m[1]),
    Number(m[2]) - 1,
    Number(m[3]),
    Number(m[4]),
    Number(m[5]),
    Number(m[6]),
  );
}

interface AuthParse {
  accessKey: string;
  dateStamp: string;
  region: string;
  service: string;
  signedHeaders: string[];
  signatureHex: string;
}

function parseAuthHeader(header: string | null): AuthParse | null {
  if (!header || !header.startsWith("AWS4-HMAC-SHA256 ")) {
    return null;
  }
  const m =
    /^AWS4-HMAC-SHA256\s+Credential=([^/\s]+)\/(\d{8})\/([^/\s]+)\/([^/\s]+)\/aws4_request,\s*SignedHeaders=([a-z0-9;-]+),\s*Signature=([0-9a-fA-F]{64})$/.exec(
      header.trim(),
    );
  if (!m) return null;
  return {
    accessKey: m[1],
    dateStamp: m[2],
    region: m[3],
    service: m[4],
    signedHeaders: m[5].split(";").filter(Boolean),
    signatureHex: m[6].toLowerCase(),
  };
}

async function verifySigV4(request: Request, url: URL, env: Env): Promise<string | null> {
  if (!env.AYA_DMS_S3_ACCESS_KEY || !env.AYA_DMS_S3_SECRET_KEY) {
    return "Gateway credentials not configured";
  }
  const parsed = parseAuthHeader(request.headers.get("authorization"));
  if (!parsed || parsed.service !== "s3") {
    return "Invalid Authorization header";
  }
  const keyOk = await constantTimeStringEqual(parsed.accessKey, env.AYA_DMS_S3_ACCESS_KEY);
  if (!keyOk) {
    return "Invalid access key";
  }

  const amzDate = request.headers.get("x-amz-date") ?? "";
  const payloadHash = request.headers.get("x-amz-content-sha256") ?? "";
  if (!amzDate.startsWith(parsed.dateStamp) || !payloadHash) {
    return "Missing or mismatched x-amz-date / x-amz-content-sha256";
  }
  const reqMs = parseAmzDateMs(amzDate);
  if (reqMs === null || Math.abs(Date.now() - reqMs) > MAX_CLOCK_SKEW_MS) {
    return "Request timestamp outside allowed skew";
  }
  if (!parsed.signedHeaders.includes("host") || !parsed.signedHeaders.includes("x-amz-date")) {
    return "Required headers not signed";
  }

  let canonicalHeaders = "";
  for (const h of parsed.signedHeaders) {
    const val = h === "host" ? url.host : request.headers.get(h);
    if (val === null) {
      return `Signed header missing: ${h}`;
    }
    canonicalHeaders += `${h}:${val.trim()}\n`;
  }

  const canonicalRequest = [
    request.method.toUpperCase(),
    url.pathname,
    url.searchParams.toString(),
    canonicalHeaders,
    parsed.signedHeaders.join(";"),
    payloadHash,
  ].join("\n");

  const scope = `${parsed.dateStamp}/${parsed.region}/s3/aws4_request`;
  const stringToSign = [
    "AWS4-HMAC-SHA256",
    amzDate,
    scope,
    await sha256Hex(canonicalRequest),
  ].join("\n");

  const kDate = await hmacSha256(enc.encode("AWS4" + env.AYA_DMS_S3_SECRET_KEY), parsed.dateStamp);
  const kRegion = await hmacSha256(kDate, parsed.region);
  const kService = await hmacSha256(kRegion, "s3");
  const kSigning = await hmacSha256(kService, "aws4_request");
  const expectedSigBuf = await hmacSha256(kSigning, stringToSign);

  const providedSigBytes = hexToBytes(parsed.signatureHex);
  if (!providedSigBytes || providedSigBytes.byteLength !== expectedSigBuf.byteLength) {
    return "Malformed signature";
  }
  if (!crypto.subtle.timingSafeEqual(providedSigBytes, expectedSigBuf)) {
    return "Signature mismatch";
  }
  return null;
}

function parseBucketAndKey(pathname: string): { bucket: string; key: string } | null {
  const trimmed = pathname.replace(/^\/+/, "");
  const slash = trimmed.indexOf("/");
  if (slash <= 0 || slash >= trimmed.length - 1) {
    return null;
  }
  const bucket = decodeURIComponent(trimmed.slice(0, slash));
  const key = trimmed
    .slice(slash + 1)
    .split("/")
    .map((seg) => decodeURIComponent(seg))
    .join("/");
  if (!key || key.includes("..") || key.startsWith("/")) {
    return null;
  }
  return { bucket, key };
}

export default {
  async fetch(request: Request, env: Env, _ctx: ExecutionContext): Promise<Response> {
    const start = Date.now();
    const url = new URL(request.url);

    if (url.pathname === "/healthz" && request.method === "GET") {
      return Response.json({ ok: true, service: "aya-dms-r2-gateway", bucket: env.R2_BUCKET_NAME });
    }

    const authErr = await verifySigV4(request, url, env);
    if (authErr !== null) {
      console.log(
        JSON.stringify({
          service: "aya-dms-r2-gateway",
          method: request.method,
          status: 403,
          reason: authErr,
          durationMs: Date.now() - start,
        }),
      );
      return Response.json({ error: "Forbidden" }, { status: 403 });
    }

    const target = parseBucketAndKey(url.pathname);
    if (!target || target.bucket !== env.R2_BUCKET_NAME) {
      return Response.json({ error: "Invalid bucket or key" }, { status: 400 });
    }

    const method = request.method.toUpperCase();
    let status = 200;

    try {
      if (method === "PUT") {
        const contentType = request.headers.get("content-type") ?? "application/octet-stream";
        const payloadHash = request.headers.get("x-amz-content-sha256") ?? "UNSIGNED-PAYLOAD";
        const putOpts: R2PutOptions = {
          httpMetadata: { contentType },
        };
        if (/^[0-9a-fA-F]{64}$/.test(payloadHash)) {
          putOpts.sha256 = payloadHash;
        }
        const stored = await env.DMS_BUCKET.put(target.key, request.body, putOpts);
        status = 200;
        return new Response(null, {
          status: 200,
          headers: { etag: stored?.httpEtag ?? "" },
        });
      }

      if (method === "GET") {
        const obj = await env.DMS_BUCKET.get(target.key);
        if (!obj) {
          status = 404;
          return new Response(null, { status: 404 });
        }
        const headers = new Headers();
        obj.writeHttpMetadata(headers);
        headers.set("etag", obj.httpEtag);
        headers.set("content-length", String(obj.size));
        return new Response(obj.body, { status: 200, headers });
      }

      if (method === "HEAD") {
        const head = await env.DMS_BUCKET.head(target.key);
        if (!head) {
          status = 404;
          return new Response(null, { status: 404 });
        }
        const headers = new Headers();
        head.writeHttpMetadata(headers);
        headers.set("etag", head.httpEtag);
        headers.set("content-length", String(head.size));
        return new Response(null, { status: 200, headers });
      }

      if (method === "DELETE") {
        await env.DMS_BUCKET.delete(target.key);
        status = 204;
        return new Response(null, { status: 204 });
      }

      status = 405;
      return Response.json({ error: "Method Not Allowed" }, { status: 405 });
    } finally {
      console.log(
        JSON.stringify({
          service: "aya-dms-r2-gateway",
          method,
          bucket: target.bucket,
          status,
          durationMs: Date.now() - start,
        }),
      );
    }
  },
} satisfies ExportedHandler<Env>;
