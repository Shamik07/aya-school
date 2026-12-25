export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const incoming = new URL(request.url);
    const canonicalOrigin = env.CANONICAL_ORIGIN || "https://aya.shamik.app";
    const apiTunnelOrigin = env.API_TUNNEL_ORIGIN || "https://aya-api.shamik.app";
    const webAppPagesOrigin = env.WEB_APP_PAGES_ORIGIN || "https://aya-app-27e.pages.dev";

    // 1. Permanent 301 redirect from retired 4-level app.aya.shamik.app to aya.shamik.app/app/
    if (incoming.hostname === "app.aya.shamik.app") {
      const sub = incoming.pathname === "/" ? "/" : incoming.pathname;
      const target = `${canonicalOrigin}/app${sub}${incoming.search}`;
      return new Response(null, {
        status: 301,
        headers: {
          Location: target,
          "Cache-Control": "public, max-age=3600",
        },
      });
    }

    // 2. Streaming API proxy for same-origin aya.shamik.app/api/*, short payment links /p/*, and direct api.aya.shamik.app
    if (
      incoming.hostname === "api.aya.shamik.app" ||
      (incoming.hostname === "aya.shamik.app" &&
        (incoming.pathname.startsWith("/api/") || incoming.pathname.startsWith("/p/")))
    ) {
      const tunnelUrl = new URL(apiTunnelOrigin);
      const upstream = new URL(incoming.pathname + incoming.search, tunnelUrl);
      const headers = new Headers(request.headers);
      headers.set("host", tunnelUrl.host);

      const proxied = new Request(upstream.toString(), {
        method: request.method,
        headers,
        body: request.method === "GET" || request.method === "HEAD" ? undefined : request.body,
        redirect: "manual",
      });
      return fetch(proxied);
    }

    // 3. Same-origin Flutter Web app mounted at aya.shamik.app/app/
    if (incoming.hostname === "aya.shamik.app") {
      if (incoming.pathname === "/app") {
        return new Response(null, {
          status: 301,
          headers: {
            Location: `${canonicalOrigin}/app/${incoming.search}`,
            "Cache-Control": "public, max-age=3600",
          },
        });
      }

      if (incoming.pathname.startsWith("/app/")) {
        const strippedPath = incoming.pathname.slice(4) || "/";
        const appUpstream = new URL(strippedPath + incoming.search, webAppPagesOrigin);
        const appHeaders = new Headers(request.headers);
        appHeaders.delete("host");

        const upstreamResp = await fetch(appUpstream.toString(), {
          method: request.method,
          headers: appHeaders,
          redirect: "follow",
        });

        // SPA history-route fallback for extensionless client paths under /app/*
        const lastSegment = strippedPath.split("/").pop() ?? "";
        if (
          upstreamResp.status === 404 &&
          (request.method === "GET" || request.method === "HEAD") &&
          !lastSegment.includes(".")
        ) {
          const indexUrl = new URL("/index.html", webAppPagesOrigin);
          return fetch(indexUrl.toString(), {
            method: request.method,
            headers: appHeaders,
          });
        }

        return upstreamResp;
      }
    }

    return fetch(request);
  },
};
