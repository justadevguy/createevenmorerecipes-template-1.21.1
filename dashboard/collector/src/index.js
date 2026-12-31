// Collector: POST /ingest stores events, GET /api/state and /ws serve them to the page (public/index.html).
// Secrets INGEST_TOKEN (sessions send) and VIEW_TOKEN (you watch); both are set with `wrangler secret put`.
import { DurableObject } from "cloudflare:workers";
import { apply, clean } from "./state.js";

const DAY = 86400000;
const KEEP_DAYS = 7;
const MAX_BODY = 8192;
const PROTOCOL = "agentdash";

async function same(given, secret) {
  if (!secret || !given) return false;
  const encoder = new TextEncoder();
  const [a, b] = await Promise.all([given, secret].map((s) => crypto.subtle.digest("SHA-256", encoder.encode(s))));
  return crypto.subtle.timingSafeEqual(a, b);
}

const bearer = (request) => (request.headers.get("Authorization") || "").replace(/^Bearer\s+/i, "");
const denied = () => new Response("unauthorized", { status: 401 });

export default {
  async fetch(request, env) {
    const path = new URL(request.url).pathname;
    const hub = () => env.HUB.get(env.HUB.idFromName("hub"));
    if (path === "/ingest" && request.method === "POST") {
      if (!(await same(bearer(request), env.INGEST_TOKEN))) return denied();
      if (Number(request.headers.get("Content-Length") || 0) > MAX_BODY) return new Response("too large", { status: 413 });
      const body = await request.text();
      if (body.length > MAX_BODY) return new Response("too large", { status: 413 });
      let event = null;
      try { event = clean(JSON.parse(body)); } catch { /* handled below */ }
      if (!event) return new Response("bad event", { status: 400 });
      await hub().add(event);
      return new Response(null, { status: 204 });
    }
    if (path === "/api/state") {
      if (!(await same(bearer(request), env.VIEW_TOKEN))) return denied();
      return Response.json(await hub().snapshot(), { headers: { "Cache-Control": "no-store" } });
    }
    if (path === "/ws") {
      // A browser cannot set headers on a WebSocket: the token travels as a second subprotocol, not in the URL.
      const offered = (request.headers.get("Sec-WebSocket-Protocol") || "").split(",").map((s) => s.trim());
      if (request.headers.get("Upgrade") !== "websocket" || offered[0] !== PROTOCOL) return new Response("upgrade", { status: 426 });
      if (!(await same(offered[1], env.VIEW_TOKEN))) return denied();
      return hub().fetch(request);
    }
    return new Response("not found", { status: 404 });
  },
};

export class Hub extends DurableObject {
  constructor(ctx, env) {
    super(ctx, env);
    this.sql = ctx.storage.sql;
    // No secondary indexes: every index costs one more written row per event (free plan: 100,000 a day).
    this.sql.exec("CREATE TABLE IF NOT EXISTS events (at INTEGER, session TEXT, body TEXT)");
    this.sql.exec("CREATE TABLE IF NOT EXISTS sessions (id TEXT PRIMARY KEY, at INTEGER, state TEXT) WITHOUT ROWID");
  }

  async add(event) {
    const now = Date.now();
    const row = this.sql.exec("SELECT state FROM sessions WHERE id = ?", event.session).toArray()[0];
    const session = apply(row && JSON.parse(row.state), event, now);
    this.sql.exec("INSERT INTO events (at, session, body) VALUES (?, ?, ?)", now, event.session, JSON.stringify(event));
    this.sql.exec("INSERT OR REPLACE INTO sessions (id, at, state) VALUES (?, ?, ?)", session.id, now, JSON.stringify(session));
    const message = JSON.stringify({ now, session: view(session) });
    for (const socket of this.ctx.getWebSockets()) {
      try { socket.send(message); } catch { /* closing */ }
    }
    if ((await this.ctx.storage.getAlarm()) === null) await this.ctx.storage.setAlarm(now + DAY);
  }

  snapshot() {
    const rows = this.sql.exec("SELECT state FROM sessions WHERE at > ?", Date.now() - DAY).toArray();
    return { now: Date.now(), sessions: rows.map((r) => view(JSON.parse(r.state))) };
  }

  fetch() {
    const [client, server] = Object.values(new WebSocketPair());
    this.ctx.acceptWebSocket(server); // hibernates between events
    server.send(JSON.stringify(this.snapshot()));
    return new Response(null, { status: 101, webSocket: client, headers: { "Sec-WebSocket-Protocol": PROTOCOL } });
  }

  webSocketClose(socket, code) {
    try { socket.close(code === 1005 || code === 1006 ? 1000 : code); } catch { /* already closed */ }
  }

  async alarm() {
    const old = Date.now() - KEEP_DAYS * DAY;
    this.sql.exec("DELETE FROM events WHERE at < ?", old);
    this.sql.exec("DELETE FROM sessions WHERE at < ?", old);
    await this.ctx.storage.setAlarm(Date.now() + DAY);
  }
}

// The stored state without its bookkeeping.
function view({ closed, descriptions, ...session }) {
  return session;
}
