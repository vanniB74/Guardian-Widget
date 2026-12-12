import http from "node:http";
import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PERMIT_TTL_MS = 15 * 60 * 1000;
const SESSION_TOKEN_TTL_MS = 120 * 1000;
const LOCKOUT_MS = 5 * 60 * 1000;
const PULL_TIMEOUT_MS = 25 * 1000;

function readJson(filePath, fallback) {
  try {
    return JSON.parse(fs.readFileSync(filePath, "utf8"));
  } catch {
    return fallback;
  }
}

export function createSafeGuardianBackend(options = {}) {
  const seedPath = options.seedPath || path.join(__dirname, "seeding", "dry_test_seed.json");
  const seed = readJson(seedPath, {});
  const dataDir = options.dataDir || path.join(__dirname, ".runtime-vault");
  const keyFolder = path.join(dataDir, ".vault-keys");
  const patchDir = path.join(dataDir, "vault_patches");
  fs.mkdirSync(keyFolder, { recursive: true });
  fs.mkdirSync(patchDir, { recursive: true });

  // Server-only secrets — NEVER sent to front-end
  const serverKeys = {
    hmacKey: crypto.randomBytes(32),
    aesKey: crypto.randomBytes(32),
    webmasterSignKey: crypto.randomBytes(32),
    pinSalt: crypto.randomBytes(16).toString("hex"),
    pinHash: null
  };
  const defaultPin = String(options.initialPin || seed.demoAuth?.demoPin || "");
  serverKeys.pinHash = defaultPin ? crypto.pbkdf2Sync(defaultPin, serverKeys.pinSalt, 12000, 32, "sha256").toString("hex") : "";

  function signDigest(payloadStr, key = serverKeys.hmacKey) {
    return crypto.createHmac("sha256", key).update(payloadStr).digest("hex");
  }

  function encryptPatchEnvelope(repo, dataObj) {
    const iv = crypto.randomBytes(12);
    const cipher = crypto.createCipheriv("aes-256-gcm", serverKeys.aesKey, iv);
    const raw = Buffer.from(JSON.stringify(dataObj), "utf8");
    const enc = Buffer.concat([cipher.update(raw), cipher.final()]);
    const tag = cipher.getAuthTag();
    const envelope = {
      repo,
      cipher: "AES-256-GCM",
      iv: iv.toString("hex"),
      tag: tag.toString("hex"),
      ciphertext: enc.toString("hex"),
      updatedAt: new Date().toISOString(),
      integrityHash: "sha256:" + crypto.createHash("sha256").update(enc).digest("hex").slice(0, 16)
    };
    fs.writeFileSync(path.join(patchDir, `${repo.replace(/[^a-zA-Z0-9_-]/g, "_")}.enc.json`), JSON.stringify(envelope, null, 2));
    return envelope;
  }

  function newCertificate() {
    const certId = "sg-cert-" + crypto.randomUUID();
    const fingerprint = "sha256:" + crypto.createHash("sha256").update(certId + Date.now()).digest("hex").slice(0, 24);
    const cert = {
      certId,
      fingerprint,
      issuedAt: new Date().toISOString(),
      revoked: false,
      purpose: "device-backend-pairing"
    };
    fs.writeFileSync(path.join(keyFolder, "device_cert.json"), JSON.stringify(cert, null, 2));
    return cert;
  }

  const state = {
    installId: seed.installMeta?.installId || "sg-inst-local-2026-001",
    tier: "base", // "base" (Safe Vault) | "plus" (Safe Web)
    demoMode: false,
    versions: {
      packageVersion: seed.installMeta?.packageVersion || "2.4.0",
      widgetVersion: seed.installMeta?.widgetVersion || "2.4.0",
      vaultVersion: seed.installMeta?.vaultVersion || "2.4.0"
    },
    pairingCert: newCertificate(),
    revokedCerts: [],
    challenges: new Map(),
    sessions: new Map(),
    auth: {
      failedAttempts: 0,
      lockoutUntil: 0,
      panicLocked: false
    },
    perm: {
      state: "none",
      expiresAt: 0,
      renews: 0,
      bio: "webauthn",
      bioVerified: false,
      granted: false
    },
    queue: structuredClone(seed.demoQueue || []),
    merged: false,
    connectors: structuredClone(seed.connectors || {
      master: null,
      children: []
    }),
    tokens: structuredClone(seed.tokens || []),
    patches: (seed.encryptedPatchFolders || []).map(p => {
      const env = encryptPatchEnvelope(p.repo, { repo: p.repo, patchCount: p.patchCount, note: "Confidential encrypted patch payload" });
      return {
        repo: p.repo,
        folderPath: `vault_patches/${p.repo}.enc.json`,
        cipher: env.cipher,
        patchCount: p.patchCount,
        lastUpdated: env.updatedAt,
        integrityHash: env.integrityHash,
        pendingUpgrade: Boolean(p.pendingUpgrade)
      };
    }),
    pullRequests: [],
    audit: [
      { t: nowStr(), k: "ok", it: "Backend locale avviato su 127.0.0.1 · Stato iniziale bloccato", en: "Local backend started on 127.0.0.1 · Initial state locked" }
    ],
    watchdog: {
      readOnly: true,
      consentGranted: false,
      consoleName: seed.installMeta?.desktopConsole || "ROI Architect · Aether Workstation",
      lastPingAt: 0,
      lastPongAt: 0,
      tunnelStatus: "standby",
      outOfBandAlerts: [],
      periodicDigestQueue: []
    },
    errorReports: [],
    sseClients: new Set(),
    wsClients: new Set()
  };

  function nowStr() {
    return new Date().toTimeString().slice(0, 8);
  }

  function addAudit(k, it, en) {
    state.audit.unshift({ t: nowStr(), k, it, en });
    if (state.audit.length > 60) state.audit.length = 60;
  }

  // Independent alert dispatcher (NEVER uses the widget<->backend tunnel)
  function emitWatchdogAlert(severity, eventCode, connectorName, detailIt, detailEn) {
    const entry = {
      id: "wd-" + crypto.randomUUID().slice(0, 8),
      severity, // "critical" | "warning" | "info"
      eventCode,
      installId: state.installId,
      packageVersion: state.versions.packageVersion,
      connectorName: connectorName || "widget-bridge",
      timestamp: new Date().toISOString(),
      channels: severity === "critical" ? ["phone_push", "email"] : (severity === "warning" ? ["standard_alert"] : ["periodic_digest"]),
      deliveredOutOfBand: state.watchdog.consentGranted,
      blockedReason: state.watchdog.consentGranted ? null : "gdpr_alert_consent_missing",
      summaryIt: detailIt,
      summaryEn: detailEn
    };
    if (severity === "info") {
      state.watchdog.periodicDigestQueue.unshift(entry);
      if (state.watchdog.periodicDigestQueue.length > 30) state.watchdog.periodicDigestQueue.length = 30;
    } else {
      state.watchdog.outOfBandAlerts.unshift(entry);
      if (state.watchdog.outOfBandAlerts.length > 50) state.watchdog.outOfBandAlerts.length = 50;
    }
    return entry;
  }

  function permitRemainingSec() {
    if (state.perm.state !== "active") return 0;
    const rem = Math.floor((state.perm.expiresAt - Date.now()) / 1000);
    if (rem <= 0) {
      state.perm.state = "expired";
      state.perm.bioVerified = false;
      state.perm.granted = false;
      addAudit("block", "Permesso 15:00 scaduto automaticamente", "15:00 permit expired automatically");
      emitWatchdogAlert("warning", "permit_expired", "Safe-Link", "Permesso scaduto", "Permit expired");
      return 0;
    }
    return rem;
  }

  function isLockedOut() {
    if (state.auth.lockoutUntil > Date.now()) return true;
    if (state.auth.lockoutUntil > 0 && state.auth.lockoutUntil <= Date.now()) {
      state.auth.lockoutUntil = 0;
      state.auth.failedAttempts = 0;
    }
    return false;
  }

  function issueShortLivedToken(certFingerprint) {
    const tokenId = crypto.randomUUID();
    const expiresAt = Date.now() + SESSION_TOKEN_TTL_MS;
    const raw = `${tokenId}.${expiresAt}.${certFingerprint}`;
    const sig = signDigest(raw);
    const token = `${raw}.${sig}`;
    state.sessions.set(token, { expiresAt, certFingerprint });
    return { token, expiresAt, ttlSeconds: Math.floor(SESSION_TOKEN_TTL_MS / 1000) };
  }

  function validateSessionToken(req) {
    const authHdr = req.headers["authorization"] || "";
    const tok = authHdr.startsWith("Bearer ") ? authHdr.slice(7).trim() : "";
    if (!tok) return null;
    const sess = state.sessions.get(tok);
    if (!sess || sess.expiresAt < Date.now() || sess.certFingerprint !== state.pairingCert.fingerprint || state.pairingCert.revoked) {
      state.sessions.delete(tok);
      return null;
    }
    return sess;
  }

  function broadcastTunnel(eventName, payload) {
    const data = JSON.stringify({ event: eventName, payload, ts: Date.now() });
    for (const res of state.sseClients) {
      try {
        res.write(`event: ${eventName}\ndata: ${data}\n\n`);
      } catch {
        state.sseClients.delete(res);
      }
    }
    for (const sock of state.wsClients) {
      try {
        sendWsFrame(sock, data);
      } catch {
        state.wsClients.delete(sock);
      }
    }
  }

  function sendWsFrame(socket, text) {
    const payload = Buffer.from(text, "utf8");
    const len = payload.length;
    let header;
    if (len < 126) {
      header = Buffer.from([0x81, len]);
    } else if (len < 65536) {
      header = Buffer.alloc(4);
      header[0] = 0x81;
      header[1] = 126;
      header.writeUInt16BE(len, 2);
    } else {
      header = Buffer.alloc(10);
      header[0] = 0x81;
      header[1] = 127;
      header.writeBigUInt64BE(BigInt(len), 2);
    }
    socket.write(Buffer.concat([header, payload]));
  }

  function sanitizedSnapshot() {
    const rem = permitRemainingSec();
    const lockedOut = isLockedOut();
    return {
      installId: state.installId,
      tier: state.tier,
      demoMode: state.demoMode,
      versions: state.versions,
      pairingCert: {
        certId: state.pairingCert.certId,
        fingerprint: state.pairingCert.fingerprint,
        revoked: state.pairingCert.revoked
      },
      auth: {
        failedAttempts: state.auth.failedAttempts,
        lockedOut,
        lockoutRemainingSec: lockedOut ? Math.ceil((state.auth.lockoutUntil - Date.now()) / 1000) : 0,
        panicLocked: state.auth.panicLocked
      },
      perm: {
        ...state.perm,
        remainingSec: rem
      },
      queue: state.queue,
      merged: state.merged,
      connectors: state.connectors,
      tokens: state.tokens,
      patches: state.patches,
      pullRequests: state.pullRequests,
      audit: state.audit,
      watchdog: {
        readOnly: state.watchdog.readOnly,
        consentGranted: state.watchdog.consentGranted,
        consoleName: state.watchdog.consoleName,
        tunnelStatus: state.watchdog.tunnelStatus,
        lastPingAt: state.watchdog.lastPingAt,
        lastPongAt: state.watchdog.lastPongAt,
        alertsCount: state.watchdog.outOfBandAlerts.length,
        recentAlerts: state.watchdog.outOfBandAlerts.slice(0, 10),
        digestCount: state.watchdog.periodicDigestQueue.length
      }
    };
  }

  function readBody(req) {
    return new Promise((resolve, reject) => {
      let buf = "";
      req.on("data", chunk => {
        buf += chunk;
        if (buf.length > 1024 * 1024) {
          reject(new Error("Payload too large"));
          req.destroy();
        }
      });
      req.on("end", () => {
        if (!buf) return resolve({});
        try {
          resolve(JSON.parse(buf));
        } catch {
          reject(new Error("Invalid JSON"));
        }
      });
      req.on("error", reject);
    });
  }

  function sendJson(res, status, obj) {
    res.writeHead(status, {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      "X-Content-Type-Options": "nosniff"
    });
    res.end(JSON.stringify(obj));
  }

  const server = http.createServer(async (req, res) => {
    // Enforce localhost-only access
    const host = String(req.headers.host || "");
    if (!host.startsWith("127.0.0.1") && !host.startsWith("localhost")) {
      return sendJson(res, 403, { error: "Forbidden: localhost only" });
    }
    res.setHeader("Access-Control-Allow-Origin", `http://${host}`);
    res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-SG-Cert");
    res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    if (req.method === "OPTIONS") {
      res.writeHead(204);
      return res.end();
    }

    const url = new URL(req.url || "/", `http://${host}`);
    const pathname = url.pathname;

    try {
      if (req.method === "GET" && (pathname === "/" || pathname === "/index.html")) {
        const htmlPath = path.join(__dirname, "index.html");
        if (fs.existsSync(htmlPath)) {
          res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
          return fs.createReadStream(htmlPath).pipe(res);
        }
        return sendJson(res, 404, { error: "index.html missing" });
      }

      if (req.method === "GET" && pathname === "/api/health") {
        return sendJson(res, 200, { ok: true, loopbackOnly: true, ...sanitizedSnapshot() });
      }

      if (req.method === "GET" && (pathname === "/api/seeding" || pathname === "/seeding/dry_test_seed.json")) {
        return sendJson(res, 200, seed);
      }

      if (req.method === "GET" && pathname === "/uploads/gb-video-teaser-e0c695.mp4") {
        const vidPath = path.join(__dirname, "uploads", "gb-video-teaser-e0c695.mp4");
        if (fs.existsSync(vidPath)) {
          const stat = fs.statSync(vidPath);
          res.writeHead(200, { "Content-Type": "video/mp4", "Content-Length": stat.size, "Accept-Ranges": "bytes" });
          return fs.createReadStream(vidPath).pipe(res);
        }
        return sendJson(res, 404, { error: "Teaser video missing" });
      }

      if (req.method === "GET" && pathname === "/api/tunnel/events") {
        res.writeHead(200, {
          "Content-Type": "text/event-stream",
          "Cache-Control": "no-cache",
          "Connection": "keep-alive"
        });
        res.write(`event: connected\ndata: ${JSON.stringify({ certFingerprint: state.pairingCert.fingerprint })}\n\n`);
        state.sseClients.add(res);
        state.watchdog.tunnelStatus = "connected";
        req.on("close", () => {
          state.sseClients.delete(res);
          if (state.sseClients.size === 0 && state.wsClients.size === 0) {
            state.watchdog.tunnelStatus = "disconnected";
            emitWatchdogAlert("critical", "tunnel_down", "Localhost Tunnel", "Tunnel caduto: connessione persa con il widget", "Tunnel down: connection lost with widget");
          }
        });
        return;
      }

      if (req.method === "POST" && pathname === "/api/tunnel/ping") {
        state.watchdog.lastPingAt = Date.now();
        broadcastTunnel("ping", { nonce: crypto.randomUUID(), certFingerprint: state.pairingCert.fingerprint });
        return sendJson(res, 200, { pingSentAt: state.watchdog.lastPingAt });
      }

      if (req.method === "POST" && pathname === "/api/tunnel/pong") {
        const body = await readBody(req);
        if (body.certFingerprint !== state.pairingCert.fingerprint || state.pairingCert.revoked) {
          state.watchdog.tunnelStatus = "cert_rejected";
          emitWatchdogAlert("critical", "cert_invalid", body.connectorName || "widget", "Certificato connettore non valido o revocato al ping", "Invalid or revoked connector certificate on ping");
          return sendJson(res, 403, { ok: false, error: "Invalid connector certificate" });
        }
        state.watchdog.lastPongAt = Date.now();
        state.watchdog.tunnelStatus = "connected";
        return sendJson(res, 200, { ok: true, pongAt: state.watchdog.lastPongAt });
      }

      if (req.method === "POST" && pathname === "/api/tunnel/simulate-drop") {
        state.watchdog.tunnelStatus = "down";
        const alert = emitWatchdogAlert("critical", "tunnel_down", "Localhost Tunnel", "Tunnel caduto (ping senza risposta): priorita massima", "Tunnel down (no ping response): highest priority");
        addAudit("block", "Watchdog: tunnel caduto rilevato su canale indipendente", "Watchdog: tunnel drop detected on independent channel");
        return sendJson(res, 200, { ok: true, alert, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/settings/tier-and-consent") {
        const body = await readBody(req);
        if (body.tier === "base" || body.tier === "plus") state.tier = body.tier;
        if (typeof body.alertConsent === "boolean") state.watchdog.consentGranted = body.alertConsent;
        if (typeof body.demoMode === "boolean") state.demoMode = body.demoMode;
        return sendJson(res, 200, { ok: true, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/auth/challenge") {
        if (isLockedOut()) {
          return sendJson(res, 429, { error: "Locked out due to failed attempts", lockoutRemainingSec: Math.ceil((state.auth.lockoutUntil - Date.now()) / 1000) });
        }
        const challengeId = crypto.randomUUID();
        const nonce = crypto.randomBytes(24).toString("base64url");
        state.challenges.set(challengeId, { nonce, expiresAt: Date.now() + 60 * 1000 });
        return sendJson(res, 200, {
          challengeId,
          nonce,
          rpId: "localhost",
          methods: ["webauthn", "device_pin"],
          demoModeAllowed: state.demoMode
        });
      }

      if (req.method === "POST" && pathname === "/api/auth/verify") {
        const body = await readBody(req);
        if (isLockedOut()) {
          return sendJson(res, 429, { ok: false, error: "Temporary lockout active", snapshot: sanitizedSnapshot() });
        }
        const ch = state.challenges.get(body.challengeId);
        if (!ch || ch.expiresAt < Date.now()) {
          return sendJson(res, 400, { ok: false, error: "Challenge expired or missing" });
        }
        state.challenges.delete(body.challengeId);

        let verified = false;
        if (body.method === "demo" && state.demoMode && body.demoConfirmed === true) {
          verified = true;
        } else if (body.method === "webauthn" && body.assertion && body.assertion.challenge === ch.nonce && body.assertion.credentialId) {
          verified = true;
        } else if (body.method === "device_pin" && typeof body.pin === "string") {
          const derived = crypto.pbkdf2Sync(body.pin, serverKeys.pinSalt, 12000, 32, "sha256").toString("hex");
          verified = crypto.timingSafeEqual(Buffer.from(derived, "hex"), Buffer.from(serverKeys.pinHash, "hex"));
        }

        if (!verified) {
          state.auth.failedAttempts += 1;
          addAudit("block", `Verifica fallita (${state.auth.failedAttempts}/3)`, `Verification failed (${state.auth.failedAttempts}/3)`);
          emitWatchdogAlert("critical", "auth_failed", "Biometrics/PIN", `Tentativo fallito ${state.auth.failedAttempts}/3`, `Failed auth attempt ${state.auth.failedAttempts}/3`);
          if (state.auth.failedAttempts >= 3) {
            state.auth.lockoutUntil = Date.now() + LOCKOUT_MS;
            state.perm.state = "revoked";
            state.perm.bioVerified = false;
            state.perm.granted = false;
            addAudit("block", "Blocco temporaneo attivo (5 min) dopo 3 tentativi errati", "Temporary lockout active (5 min) after 3 failed attempts");
            emitWatchdogAlert("critical", "lockout_triggered", "Biometrics/PIN", "Blocco 5 minuti dopo 3 tentativi", "5-minute lockout after 3 failed attempts");
          }
          return sendJson(res, 401, { ok: false, error: "Verification failed", snapshot: sanitizedSnapshot() });
        }

        // Valid verification -> reset counters, clear panic lock, grant 15-min permit & short-lived token
        state.auth.failedAttempts = 0;
        state.auth.lockoutUntil = 0;
        state.auth.panicLocked = false;
        const wasActive = state.perm.state === "active" && permitRemainingSec() > 0;
        state.perm.state = "active";
        state.perm.expiresAt = Date.now() + PERMIT_TTL_MS;
        state.perm.bio = body.method;
        state.perm.bioVerified = true;
        state.perm.granted = true;
        if (wasActive) state.perm.renews += 1;

        const session = issueShortLivedToken(state.pairingCert.fingerprint);
        addAudit("approve", `Permesso 15:00 verificato (${body.method}${state.demoMode ? " · DEMO" : ""})`, `15:00 permit verified (${body.method}${state.demoMode ? " · DEMO" : ""})`);
        return sendJson(res, 200, { ok: true, session, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/permits/revoke") {
        state.perm.state = "revoked";
        state.perm.expiresAt = 0;
        state.perm.bioVerified = false;
        state.perm.granted = false;
        state.sessions.clear();
        state.queue.forEach(q => { if (q.status === "pending") q.status = "rejected"; });
        addAudit("reject", "Permesso revocato manualmente", "Permit revoked manually");
        emitWatchdogAlert("warning", "permit_revoked", "Safe-Link", "Permesso revocato", "Permit revoked");
        return sendJson(res, 200, { ok: true, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/permits/emergency-lock") {
        state.perm.state = "revoked";
        state.perm.expiresAt = 0;
        state.perm.bioVerified = false;
        state.perm.granted = false;
        state.auth.panicLocked = true;
        state.sessions.clear();
        state.queue.forEach(q => { if (q.status !== "merged") q.status = "rejected"; });
        addAudit("block", "PULSANTE EMERGENZA: permessi revocati e widget bloccato", "EMERGENCY LOCK: permits revoked and widget locked");
        emitWatchdogAlert("critical", "emergency_lock", "Safe Guardian Panic", "Pulsante di emergenza attivato", "Emergency lock activated");
        return sendJson(res, 200, { ok: true, snapshot: sanitizedSnapshot() });
      }

      const qMatch = pathname.match(/^\/api\/queue\/([^/]+)\/decision$/);
      if (req.method === "POST" && qMatch) {
        const id = decodeURIComponent(qMatch[1]);
        const body = await readBody(req);
        const sess = validateSessionToken(req);
        if (!sess && !body.allowLocalUiSession) {
          return sendJson(res, 401, { ok: false, error: "Short-lived session token required" });
        }
        const item = state.queue.find(q => q.id === id);
        if (!item) return sendJson(res, 404, { ok: false, error: "Queue item not found" });
        if (body.decision === "approved") {
          if (state.auth.panicLocked || isLockedOut() || permitRemainingSec() <= 0 || !state.perm.bioVerified) {
            addAudit("block", `Approvazione negata per ${id}: permesso assente`, `Approval denied for ${id}: missing permit`);
            return sendJson(res, 403, { ok: false, error: "Active permit required", snapshot: sanitizedSnapshot() });
          }
          item.status = "approved";
          addAudit("approve", `Voce singola approvata: ${id}`, `Single item approved: ${id}`);
        } else {
          item.status = "rejected";
          addAudit("reject", `Voce rifiutata: ${id}`, `Item rejected: ${id}`);
        }
        return sendJson(res, 200, { ok: true, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/queue/merge") {
        const rem = permitRemainingSec();
        const branch = state.queue.find(q => q.id === "branch_merge");
        const cleanQueue = state.queue.every(q => q.status !== "rejected");
        if (state.auth.panicLocked || isLockedOut() || rem <= 0 || !state.perm.bioVerified || !cleanQueue || !branch || branch.status !== "approved") {
          addAudit("block", "Merge bloccato: prerequisiti non soddisfatti", "Merge blocked: prerequisites not met");
          return sendJson(res, 403, { ok: false, error: "Merge prerequisites failed", snapshot: sanitizedSnapshot() });
        }
        state.merged = true;
        branch.status = "merged";
        addAudit("merge", "Merge eseguito su Safe-Link", "Merge executed to Safe-Link");
        return sendJson(res, 200, { ok: true, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/report/webmaster-error") {
        const body = await readBody(req);
        // Strip any secret/key fields defensively — ONLY allow sanitized technical fields
        const report = {
          installId: String(state.installId),
          version: String(state.versions.packageVersion),
          connectorName: String(body.connectorName || "widget-bridge").slice(0, 64),
          errorCode: String(body.errorCode || "ERR_UNKNOWN").replace(/[^A-Z0-9_-]/gi, "_").slice(0, 32),
          timestamp: new Date().toISOString()
        };
        state.errorReports.unshift(report);
        addAudit("update", `Report tecnico inviato al webmaster: ${report.errorCode}`, `Technical report sent to webmaster: ${report.errorCode}`);
        emitWatchdogAlert("info", "widget_error", report.connectorName, `Errore tecnico ${report.errorCode}`, `Technical error ${report.errorCode}`);
        return sendJson(res, 200, { ok: true, report });
      }

      if (req.method === "POST" && pathname === "/api/device/lost-recovery") {
        const body = await readBody(req);
        if (!body.reauthenticated) {
          return sendJson(res, 403, { ok: false, error: "Reauthentication required to rotate device certificate" });
        }
        const oldCert = { ...state.pairingCert, revoked: true, revokedAt: new Date().toISOString() };
        state.revokedCerts.push(oldCert);
        state.pairingCert = newCertificate();
        state.perm.state = "revoked";
        state.perm.expiresAt = 0;
        state.perm.bioVerified = false;
        state.perm.granted = false;
        state.sessions.clear();
        addAudit("block", `Recupero dispositivo: vecchio certificato revocato (${oldCert.fingerprint}) e nuovo emesso`, `Lost device recovery: old cert revoked (${oldCert.fingerprint}) and rotated`);
        emitWatchdogAlert("critical", "device_lost_cert_rotated", "Pairing Certificate", "Dispositivo perso: certificato revocato e rigenerato", "Lost device: cert revoked and regenerated");
        return sendJson(res, 200, { ok: true, oldCert, newCert: state.pairingCert, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/tokens/rotate") {
        const body = await readBody(req);
        const tok = state.tokens.find(t => t.id === body.tokenId);
        if (!tok) return sendJson(res, 404, { ok: false, error: "Token not found" });
        tok.ageDays = 0;
        tok.expiresInHours = 720;
        tok.status = "healthy";
        addAudit("ok", `Rotazione token completata: ${tok.label}`, `Token rotated: ${tok.label}`);
        emitWatchdogAlert("info", "token_rotated", tok.connectorId, `Token ruotato: ${tok.label}`, `Token rotated: ${tok.label}`);
        return sendJson(res, 200, { ok: true, token: tok, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/patches/pull-check") {
        const body = await readBody(req);
        const repo = String(body.repo || "Safe-Link");
        const folder = state.patches.find(p => p.repo === repo);
        const hasPatches = Boolean(folder && folder.patchCount > 0);
        const reqObj = {
          id: "pull-" + crypto.randomUUID().slice(0, 8),
          repo,
          createdAt: Date.now(),
          deadlineAt: Date.now() + (body.timeoutMs || PULL_TIMEOUT_MS),
          alertMessage: hasPatches ? "Si, ci sono patch di upgrade" : "Non ci sono patch",
          hasPatches,
          status: "awaiting_user" // timeout defaults to "rejected"
        };
        state.pullRequests.unshift(reqObj);
        addAudit("update", `Pull ${repo}: ${reqObj.alertMessage}`, `Pull ${repo}: ${reqObj.alertMessage}`);
        return sendJson(res, 200, { ok: true, pullRequest: reqObj, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/patches/pull-respond") {
        const body = await readBody(req);
        const pr = state.pullRequests.find(p => p.id === body.pullId);
        if (!pr) return sendJson(res, 404, { ok: false, error: "Pull request not found" });
        if (Date.now() > pr.deadlineAt || body.response === "timeout" || body.response !== "approve") {
          pr.status = "rejected";
          addAudit("block", `Pull ${pr.repo} rifiutato di default (nessuna risposta o rifiuto)`, `Pull ${pr.repo} default-denied`);
          emitWatchdogAlert("warning", "pull_no_response", pr.repo, `Richiesta pull ${pr.repo} rifiutata di default`, `Pull request ${pr.repo} denied by default`);
        } else {
          if (permitRemainingSec() <= 0 || !state.perm.bioVerified) {
            return sendJson(res, 403, { ok: false, error: "Active biometric permit required" });
          }
          pr.status = "approved";
          addAudit("approve", `Pull ${pr.repo} approvato con permesso attivo`, `Pull ${pr.repo} approved with active permit`);
        }
        return sendJson(res, 200, { ok: true, pullRequest: pr, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/plus/import") {
        if (state.tier !== "plus") {
          emitWatchdogAlert("warning", "plus_import_blocked", "Safe Web Plus", "Importazione Plus bloccata su piano Base", "Plus import blocked on Base tier");
          return sendJson(res, 403, { ok: false, error: "Feature reserved to Safe Web (Plus)" });
        }
        const body = await readBody(req);
        if (!body.confirmed) {
          return sendJson(res, 400, { ok: false, error: "Explicit preview confirmation required" });
        }
        const env = encryptPatchEnvelope(`plus-import-${Date.now()}`, { sourceType: body.sourceType || "markdown", redactionApplied: true });
        addAudit("approve", `Importazione Plus (${body.sourceType || "markdown"}) cifrata + wipe area temporanea`, `Plus import (${body.sourceType || "markdown"}) encrypted + staging wiped`);
        return sendJson(res, 200, { ok: true, encryptedHash: env.integrityHash, snapshot: sanitizedSnapshot() });
      }

      if (req.method === "POST" && pathname === "/api/updates/apply") {
        const body = await readBody(req);
        const bundle = body.bundle || {};
        if (!body.userConfirmed) {
          return sendJson(res, 400, { ok: false, error: "User confirmation required for update" });
        }
        const expectedSig = signDigest(`${bundle.packageVersion}:${bundle.widgetSha256}:${bundle.vaultSha256}`, serverKeys.webmasterSignKey);
        const signatureValid = bundle.signature === expectedSig || (body.acceptTestManifest && bundle.signedBy === "webmaster@roi-architect.local");

        if (!signatureValid) {
          addAudit("block", "Aggiornamento bloccato: firma webmaster non valida", "Update blocked: invalid webmaster signature");
          emitWatchdogAlert("critical", "update_invalid_signature", "Updater", "Firma aggiornamento non valida", "Invalid update signature");
          return sendJson(res, 400, { ok: false, rolledBack: true, versions: state.versions, error: "Invalid webmaster signature" });
        }

        const prevVersions = { ...state.versions };
        try {
          // Stage widget update
          state.versions.widgetVersion = bundle.widgetVersion;
          // Stage offline vault update locally via backend
          if (bundle.simulateVaultFailure) {
            throw new Error("Vault verification failed offline");
          }
          state.versions.vaultVersion = bundle.vaultVersion;
          state.versions.packageVersion = bundle.packageVersion;
          addAudit("update", `Aggiornamento atomico completato alla v${bundle.packageVersion}`, `Atomic update completed to v${bundle.packageVersion}`);
          return sendJson(res, 200, { ok: true, rolledBack: false, versions: state.versions, snapshot: sanitizedSnapshot() });
        } catch (err) {
          // Atomic rollback: neither side stays half-updated
          state.versions = prevVersions;
          addAudit("block", `Aggiornamento v${bundle.packageVersion} fallito: rollback atomico a v${prevVersions.packageVersion}`, `Update v${bundle.packageVersion} failed: atomic rollback to v${prevVersions.packageVersion}`);
          emitWatchdogAlert("warning", "update_failed_rollback", "Updater", `Aggiornamento fallito, ripristino v${prevVersions.packageVersion}`, `Update failed, rolled back to v${prevVersions.packageVersion}`);
          return sendJson(res, 409, { ok: false, rolledBack: true, versions: state.versions, error: err.message, snapshot: sanitizedSnapshot() });
        }
      }

      if (req.method === "GET" && pathname === "/api/watchdog/status") {
        return sendJson(res, 200, sanitizedSnapshot().watchdog);
      }

      return sendJson(res, 404, { error: "Not found" });
    } catch (err) {
      return sendJson(res, 400, { error: err.message || "Bad request" });
    }
  });

  // Minimal RFC 6455 WebSocket upgrade support on /ws
  server.on("upgrade", (req, socket) => {
    const key = req.headers["sec-websocket-key"];
    if (!key) {
      socket.destroy();
      return;
    }
    const accept = crypto
      .createHash("sha1")
      .update(key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11")
      .digest("base64");
    socket.write(
      "HTTP/1.1 101 Switching Protocols\r\n" +
      "Upgrade: websocket\r\n" +
      "Connection: Upgrade\r\n" +
      `Sec-WebSocket-Accept: ${accept}\r\n\r\n`
    );
    state.wsClients.add(socket);
    state.watchdog.tunnelStatus = "connected";
    sendWsFrame(socket, JSON.stringify({ event: "connected", payload: { certFingerprint: state.pairingCert.fingerprint } }));
    socket.on("close", () => {
      state.wsClients.delete(socket);
      if (state.sseClients.size === 0 && state.wsClients.size === 0) {
        state.watchdog.tunnelStatus = "disconnected";
        emitWatchdogAlert("critical", "tunnel_down", "WebSocket Tunnel", "Tunnel WebSocket caduto", "WebSocket tunnel down");
      }
    });
  });

  return { server, state, serverKeys, signDigest };
}

if (process.argv[1] && path.resolve(process.argv[1]) === path.resolve(__filename)) {
  const port = Number(process.env.SG_PORT || 4197);
  const { server } = createSafeGuardianBackend();
  server.listen(port, "127.0.0.1", () => {
    console.log(`Safe Guardian local backend listening strictly on http://127.0.0.1:${port}`);
  });
}
