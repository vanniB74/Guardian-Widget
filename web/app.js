const seedUrl = "/app/src/main/assets/dry_test_seed.json";
const storageKey = "safe-guardian-web-demo";
const navLabels = { home: "Panoramica", security: "Sicurezza", operations: "Operazioni", settings: "Impostazioni" };
const checks = [
  ["Firma bundle", "Verifica firma crittografica del pacchetto"],
  ["Integrità Cassaforte", "Controllo hash e stato locale"],
  ["Compatibilità versioni", "Widget e Cassaforte compatibili"],
  ["Permessi quarantena", "Conferme esplicite richieste"],
  ["Tunnel locale", "Backend locale non collegato"],
];
let seed;
let state = {
  route: "home",
  securityTab: 0,
  operationsTab: 0,
  demoMode: false,
  granted: false,
  theme: "dark",
  queue: [],
  pullDecision: "AWAITING",
  permitMin: 5,
  idleMin: 5,
  tier: "BASE",
};
let toastTimeout;

const $ = (selector) => document.querySelector(selector);
const escapeHtml = (value) => String(value ?? "").replace(/[&<>"']/g, (char) => ({
  "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
}[char]));

function readState() {
  try {
    const saved = JSON.parse(localStorage.getItem(storageKey) || "{}");
    state = { ...state, ...saved, route: "home", granted: false };
    document.body.classList.toggle("light", state.theme === "light");
  } catch {
    localStorage.removeItem(storageKey);
  }
}

function persist() {
  const { route, ...saved } = state;
  localStorage.setItem(storageKey, JSON.stringify(saved));
}

function notify(message) {
  const toast = $("#toast");
  toast.textContent = message;
  toast.classList.add("visible");
  clearTimeout(toastTimeout);
  toastTimeout = setTimeout(() => toast.classList.remove("visible"), 3200);
}

function badge(text, variant = "neutral") {
  return `<span class="badge ${variant}">${escapeHtml(text)}</span>`;
}

function pageHeading(kicker, title, subtitle, meta = "") {
  return `<div class="page-heading"><div><p class="eyebrow">${kicker}</p><h1>${title}</h1><p class="page-subtitle">${subtitle}</p></div>${meta ? `<div class="heading-meta">${meta}</div>` : ""}</div>`;
}

function panel(title, subtitle, body, extra = "") {
  return `<section class="panel ${extra}"><div class="panel-heading"><div><h2>${title}</h2>${subtitle ? `<p>${subtitle}</p>` : ""}</div></div><div class="panel-body">${body}</div></section>`;
}

function demoBanner() {
  return `<div class="demo-banner"><span class="banner-icon">ⓘ</span><div><strong>Modalità demo attiva.</strong> I dati visualizzati provengono da fixture pubbliche del progetto. Le azioni sono locali al browser e non inviano deploy, patch o richieste a servizi esterni.</div></div>`;
}

function queueItem(item) {
  const status = item.status.toLowerCase();
  const variant = status === "approved" ? "ok" : status === "rejected" ? "bad" : "warn";
  const actions = status === "pending"
    ? `<div class="queue-actions"><button class="button" data-queue="${escapeHtml(item.id)}" data-decision="approved" ${state.granted ? "" : "disabled"}>Approva</button><button class="button" data-queue="${escapeHtml(item.id)}" data-decision="rejected" ${state.granted ? "" : "disabled"}>Rifiuta</button></div>`
    : "";
  return `<article class="queue-item"><div class="queue-line"><div><div class="queue-id">${escapeHtml(item.id)}</div><div class="queue-source">${escapeHtml(item.src)} <span aria-hidden="true">→</span> ${escapeHtml(item.repo)}</div></div>${badge(status.toUpperCase(), variant)}</div>${actions}</article>`;
}

function homePage() {
  const pending = state.queue.filter((item) => item.status === "pending").length;
  const queueMarkup = state.demoMode
    ? state.queue.map(queueItem).join("") || `<div class="empty-state"><strong>Coda vuota</strong>Nessuna operazione in attesa di revisione.</div>`
    : `<div class="empty-state"><strong>Modalità demo disattivata</strong>Attiva la demo per caricare la coda fixture. Nessun dato di produzione è collegato.</div>`;
  const statusTitle = state.granted ? "Cassaforte sbloccata" : "Cassaforte bloccata";
  const permitText = state.granted ? "Permesso demo attivo · sessione solo browser" : "Nessun permesso attivo · blocco predefinito";
  const mergeReady = state.granted && state.demoMode && state.queue.some((item) => item.id === "branch_merge" && item.status === "approved");
  const rows = checks.map((item, index) => `<div class="check-row"><span class="check-mark ${index === 4 ? "warn" : ""}">${index === 4 ? "!" : "✓"}</span><div><strong>${item[0]}</strong><small>${item[1]}</small></div>${index === 4 ? badge("OFFLINE", "warn") : ""}</div>`).join("");
  return `${pageHeading("CONTROL CENTER", "Panoramica", "Monitora lo stato della cassaforte e le operazioni in quarantena.", `INSTALLAZIONE<strong>${escapeHtml(seed?.installMeta?.installId || "demo-locale")}</strong>`)}
    ${state.demoMode ? demoBanner() : ""}
    <div class="grid metrics">
      <article class="panel metric-card"><div class="metric-top"><span>Stato cassaforte</span><span class="metric-icon">◈</span></div><div class="metric-value">${state.granted ? "ATTIVA" : "BLOCCATA"}</div><div class="metric-caption">${state.granted ? "Sessione demo temporanea" : "Protezione locale attiva"}</div></article>
      <article class="panel metric-card"><div class="metric-top"><span>In coda</span><span class="metric-icon">⌁</span></div><div class="metric-value">${state.demoMode ? pending : "—"}</div><div class="metric-caption">${state.demoMode ? "Richiedono approvazione individuale" : "Attiva la modalità demo"}</div></article>
      <article class="panel metric-card"><div class="metric-top"><span>Connettori</span><span class="metric-icon">⌘</span></div><div class="metric-value">${state.demoMode ? seed.connectors.children.length + 1 : "—"}</div><div class="metric-caption">${state.demoMode ? "Dati fixture · non collegati" : "Nessun backend connesso"}</div></article>
      <article class="panel metric-card"><div class="metric-top"><span>Watchdog</span><span class="metric-icon">⌖</span></div><div class="metric-value">OFFLINE</div><div class="metric-caption">Monitoraggio non collegato</div></article>
    </div>
    <div class="grid dashboard-grid">
      ${panel("Stato della cassaforte", "Controllo accesso e permessi temporanei", `<div class="vault-summary"><div class="vault-icon">◈</div><div class="vault-copy"><strong>${statusTitle}</strong><small>${permitText}</small></div>${badge(state.granted ? "PERMESSO DEMO" : "PROTETTA", state.granted ? "ok" : "neutral")}</div><div class="vault-actions"><button class="button primary" id="unlock-button" ${state.granted ? "disabled" : ""}>${state.granted ? "Cassaforte sbloccata" : "Verifica e sblocca"} <span>→</span></button><button class="button danger" id="lock-button">Blocco emergenza</button></div><div class="demo-toggle-row"><div class="demo-toggle-copy"><strong>Modalità demo</strong><small>${state.demoMode ? "Fixture caricata · nessun servizio esterno" : "Disattivata · nessun dato fixture caricato"}</small></div><button class="switch" id="demo-toggle" role="switch" aria-checked="${state.demoMode}" aria-label="Attiva modalità demo"></button></div>`, "vault-panel")}
      ${panel("Coda operazioni", `${pending} in attesa · approvazione esplicita obbligatoria`, `<div class="queue-list">${queueMarkup}</div>`)}
    </div>
    <div class="grid lower-grid">
      ${panel("Verifiche di sicurezza", "Il merge è consentito solo dopo approvazione e backend collegato", `<div class="check-list">${rows}</div><button class="button merge-button" id="merge-button" ${mergeReady ? "" : "disabled"}>Esegui merge quarantena</button>`)}
      ${panel("Moduli Safe Guardian", "Vai rapidamente alle aree operative", `<div class="shortcuts"><button class="shortcut" data-route="security"><span>◈</span> Permessi &amp; sicurezza</button><button class="shortcut" data-route="operations"><span>⌁</span> Watchdog</button><button class="shortcut" data-route="security" data-tab="2"><span>▤</span> Patch &amp; pull</button><button class="shortcut" data-route="operations" data-tab="3"><span>▷</span> Manuale &amp; video</button></div>`)}
    </div>`;
}

function securityPage() {
  const tabs = ["Permessi", "Connettori", "Patch & pull", "Token", "Recupero & certificato"];
  const tabBar = `<div class="tab-list">${tabs.map((tab, index) => `<button class="tab-button ${state.securityTab === index ? "active" : ""}" data-security-tab="${index}">${tab}</button>`).join("")}</div>`;
  let content;
  switch (state.securityTab) {
    case 1:
      content = state.demoMode
        ? `<div class="data-list">${[seed.connectors.master, ...seed.connectors.children].map((connector) => `<div class="data-row"><div><strong>${escapeHtml(connector.name)}</strong><small>${escapeHtml(connector.scope)} · ${escapeHtml(connector.endpoint)}</small></div>${badge(connector.status.toUpperCase(), "ok")}</div>`).join("")}</div><div class="warning-callout" style="margin-top:16px">I connettori mostrati sono dati fixture: non esiste una connessione attiva.</div>`
        : `<div class="empty-state"><strong>Nessun connettore collegato</strong>Attiva la modalità demo per visualizzare i connettori fixture.</div>`;
      break;
    case 2:
      content = `<div class="vault-summary"><div class="vault-icon">▤</div><div class="vault-copy"><strong>Flusso richieste pull · default-deny</strong><small>Le richieste scadute vengono rifiutate per impostazione predefinita.</small></div>${badge(state.pullDecision, state.pullDecision === "APPROVED" ? "ok" : state.pullDecision === "REJECTED" ? "bad" : "warn")}</div><div class="vault-actions"><button class="button primary" data-pull="APPROVED">Approva richiesta demo</button><button class="button" data-pull="REJECTED">Rifiuta richiesta</button></div><button class="button merge-button" id="pull-window">Avvia finestra di attesa (demo)</button>${state.demoMode ? `<div class="data-list" style="margin-top:22px">${seed.encryptedPatchFolders.map((folder) => `<div class="data-row"><div><strong>${escapeHtml(folder.repo)}</strong><small>${escapeHtml(folder.folderPath)} · ${escapeHtml(folder.cipher)} · ${folder.patchCount} patch</small></div>${badge(folder.pendingUpgrade ? "UPGRADE PENDENTE" : "AGGIORNATA", folder.pendingUpgrade ? "warn" : "ok")}</div>`).join("")}</div>` : ""}`;
      break;
    case 3:
      content = state.demoMode ? `<div class="data-list">${seed.tokens.map((token) => { const due = token.status === "rotation_due" || token.ageDays >= token.maxAgeDays; return `<div class="data-row"><div><strong>${escapeHtml(token.label)}</strong><small>${escapeHtml(token.connectorId)} · Età ${token.ageDays}/${token.maxAgeDays} giorni</small></div><div>${badge(due ? "ROTAZIONE RICHIESTA" : "SANO", due ? "warn" : "ok")}<button class="button token-rotate" data-token="${escapeHtml(token.id)}" style="margin-left:7px">Ruota</button></div></div>`; }).join("")}</div><div class="warning-callout" style="margin-top:16px">Non sono visualizzati né gestiti token reali: questa schermata usa esclusivamente metadati fixture.</div>` : `<div class="empty-state"><strong>Nessun token censito</strong>Attiva la demo per vedere i soli metadati dei token fixture.</div>`;
      break;
    case 4:
      content = `<div class="detail-grid"><article class="panel detail-card"><h3>Certificato dispositivo</h3><p>Install ID: ${escapeHtml(seed.installMeta.installId)}<br>Fingerprint: ${state.demoMode ? "sha256:fixture-demo" : "non associato"}</p>${badge("STATO NON VERIFICATO", "neutral")}</article><article class="panel detail-card"><h3>Recupero dispositivo</h3><p>Il browser demo non conserva certificati e non può revocare credenziali Android.</p><button class="button" id="recover-button">Simula segnalazione smarrimento</button></article></div>`;
      break;
    default:
      content = `<div class="grid detail-grid"><article class="panel detail-card"><h3>Edizione prodotto</h3><p>Seleziona un profilo visivo per la demo. Non abilita funzioni backend.</p><div class="vault-actions"><button class="button ${state.tier === "BASE" ? "primary" : ""}" data-tier="BASE">Safe Vault · Base</button><button class="button ${state.tier === "PLUS" ? "primary" : ""}" data-tier="PLUS">Safe Web · Plus</button></div></article><article class="panel detail-card"><h3>Permessi temporanei</h3><p>Una sessione demo sbloccata permette di provare i controlli locali sulla coda fixture.</p><label class="field-label" for="permit-duration">Durata permesso</label><select id="permit-duration">${[3,5,10,15].map((min) => `<option value="${min}" ${state.permitMin === min ? "selected" : ""}>${min} minuti</option>`).join("")}</select><label class="field-label" for="idle-duration">Auto-lock inattività</label><select id="idle-duration">${[1,3,5,10].map((min) => `<option value="${min}" ${state.idleMin === min ? "selected" : ""}>${min} minuti</option>`).join("")}</select><button class="button primary" id="unlock-button" style="margin-top:14px">Verifica e sblocca</button></article></div>`;
  }
  return `${pageHeading("ACCESS CONTROL", "Sicurezza", "Gestisci permessi, connettori e superfici di accesso.")}${state.demoMode ? demoBanner() : ""}${tabBar}${panel(tabs[state.securityTab], "I controlli eseguibili sono simulazioni locali, non collegamenti di produzione.", content)}`;
}

function operationsPage() {
  const tabs = ["Watchdog", "Safe Web Plus", "Report & audit", "Manuale & video"];
  const tabBar = `<div class="tab-list">${tabs.map((tab, index) => `<button class="tab-button ${state.operationsTab === index ? "active" : ""}" data-operations-tab="${index}">${tab}</button>`).join("")}</div>`;
  let content;
  switch (state.operationsTab) {
    case 1:
      content = `<div class="warning-callout">Le funzioni Safe Web Plus dipendono da componenti Android/backend non presenti nella versione web.</div><div class="empty-state"><strong>Acquisizione non disponibile</strong>Importazione e cancellazione sicura richiedono il backend locale.</div>`;
      break;
    case 2:
      content = `<div class="warning-callout">Nessun report viene inviato. In una versione collegata, inviare solo log tecnici sanitizzati e senza segreti.</div><label class="field-label" for="report-code">Codice errore (demo)</label><input id="report-code" value="SG-TUNNEL-502"><label class="field-label" for="report-note">Nota tecnica</label><input id="report-note" placeholder="Nota locale, non inviata"><button class="button primary" id="report-send" style="margin-top:14px">Salva report locale</button><div class="data-row" style="margin-top:18px"><div><strong>Audit locale</strong><small>Nessun evento backend disponibile.</small></div>${badge("OFFLINE", "neutral")}</div>`;
      break;
    case 3:
      content = `<div class="detail-grid"><article class="panel detail-card"><h3>Guida rapida</h3><p>Attiva la modalità demo, verifica lo stato bloccato, quindi prova lo sblocco con il PIN fixture. Le approvazioni restano limitate ai dati dimostrativi.</p></article><article class="panel detail-card"><h3>Video teaser</h3><p>Il video originale è disponibile nell'app Android; non viene copiato o richiesto alla console web.</p></article></div>`;
      break;
    default:
      content = `<div class="grid detail-grid"><article class="panel detail-card"><h3>Console desktop Watchdog</h3><p>Il watchdog Android sorveglia tunnel e aggiornamenti. Da browser non c'è un tunnel connesso né monitoraggio in tempo reale.</p><div class="vault-actions"><button class="button" id="update-demo">Simula aggiornamento valido</button><button class="button" id="rollback-demo">Testa rollback atomico</button></div></article><article class="panel detail-card"><h3>Stato osservabilità</h3><div class="data-list"><div class="data-row"><div><strong>Tunnel locale</strong><small>Connessione non configurata</small></div>${badge("OFFLINE", "neutral")}</div><div class="data-row"><div><strong>Push / email</strong><small>Nessun canale notifiche configurato</small></div>${badge("NON ATTIVO", "neutral")}</div><div class="data-row"><div><strong>Versioni</strong><small>Widget ${escapeHtml(seed.installMeta.widgetVersion)} · Cassaforte ${escapeHtml(seed.installMeta.vaultVersion)}</small></div>${badge("FIXTURE", "warn")}</div></div></article></div>`;
  }
  return `${pageHeading("OPERATIONS", "Operazioni", "Watchdog, audit e funzionalità web dimostrative.")}${tabBar}${panel(tabs[state.operationsTab], "Questa console non esegue aggiornamenti o chiamate esterne.", content)}`;
}

function settingsPage() {
  return `${pageHeading("PREFERENCES", "Impostazioni", "Preferenze visuali salvate solo nel browser.")}${panel("Preferenze console", "Le modifiche non cambiano la configurazione dell'app Android.", `<div class="settings-list"><div class="setting-row"><div><strong>Tema</strong><small>Alterna l'aspetto scuro e chiaro.</small></div><button class="button" id="settings-theme">${state.theme === "dark" ? "Scuro" : "Chiaro"} · Cambia</button></div><div class="setting-row"><div><strong>Lingua interfaccia</strong><small>Attualmente disponibile solo italiano.</small></div>${badge("ITALIANO", "neutral")}</div><div class="setting-row"><div><strong>Stato persistenza</strong><small>Solo impostazioni demo in localStorage. Nessun dato vault.</small></div>${badge("LOCALE", "ok")}</div><div class="setting-row"><div><strong>Ripristina demo</strong><small>Elimina le preferenze e le decisioni demo memorizzate.</small></div><button class="button danger" id="reset-demo">Ripristina</button></div></div>`)}`;
}

function render() {
  $("#page-crumb").textContent = navLabels[state.route];
  document.querySelectorAll(".nav-item").forEach((button) => button.classList.toggle("active", button.dataset.route === state.route));
  $("#content").innerHTML = state.route === "security" ? securityPage() : state.route === "operations" ? operationsPage() : state.route === "settings" ? settingsPage() : homePage();
  bindContentActions();
}

function setRoute(route, tab) {
  if (!navLabels[route]) return;
  state.route = route;
  if (route === "security" && tab !== undefined) state.securityTab = Number(tab);
  if (route === "operations" && tab !== undefined) state.operationsTab = Number(tab);
  $("#sidebar").classList.remove("open");
  render();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function enableDemo(enabled) {
  state.demoMode = enabled;
  if (enabled) {
    state.queue = seed.demoQueue.map((item) => ({ ...item }));
    state.pullDecision = "AWAITING";
    notify("Modalità demo attiva. Sono stati caricati solo dati fixture.");
  } else {
    state.queue = [];
    state.granted = false;
    notify("Modalità demo disattivata. La cassaforte è di nuovo bloccata.");
  }
  persist();
  render();
}

function bindContentActions() {
  document.querySelectorAll("[data-route]").forEach((button) => button.addEventListener("click", () => setRoute(button.dataset.route, button.dataset.tab)));
  document.querySelectorAll("[data-security-tab]").forEach((button) => button.addEventListener("click", () => { state.securityTab = Number(button.dataset.securityTab); render(); }));
  document.querySelectorAll("[data-operations-tab]").forEach((button) => button.addEventListener("click", () => { state.operationsTab = Number(button.dataset.operationsTab); render(); }));
  $("#demo-toggle")?.addEventListener("click", () => enableDemo(!state.demoMode));
  $("#unlock-button")?.addEventListener("click", () => {
    if (!state.demoMode) return notify("Attiva prima la modalità demo per provare lo sblocco.");
    $("#pin-error").textContent = "";
    $("#demo-pin").value = "";
    $("#unlock-modal").showModal();
    $("#demo-pin").focus();
  });
  $("#lock-button")?.addEventListener("click", () => { state.granted = false; persist(); render(); notify("Cassaforte demo bloccata."); });
  $("#panic-button")?.addEventListener("click", () => { state.granted = false; persist(); render(); notify("Blocco emergenza demo: permesso revocato."); });
  $("#merge-button")?.addEventListener("click", () => notify("Azione non eseguita: la console web non può connettersi a Git o Vercel."));
  $("#pull-window")?.addEventListener("click", () => notify("Finestra simulata. Nessuna richiesta viene inviata."));
  document.querySelectorAll("[data-pull]").forEach((button) => button.addEventListener("click", () => {
    if (!state.demoMode) return notify("Attiva la modalità demo per usare dati fixture.");
    state.pullDecision = button.dataset.pull;
    persist();
    render();
    notify(`Richiesta fixture ${state.pullDecision === "APPROVED" ? "approvata" : "rifiutata"}.`);
  }));
  document.querySelectorAll("[data-queue]").forEach((button) => button.addEventListener("click", () => {
    if (!state.granted) return notify("Verifica il PIN demo prima di decidere sulla coda.");
    const item = state.queue.find((entry) => entry.id === button.dataset.queue);
    if (!item) return;
    item.status = button.dataset.decision;
    persist();
    render();
    notify(`Elemento ${item.id}: ${item.status === "approved" ? "approvato" : "rifiutato"} nella demo.`);
  }));
  document.querySelectorAll("[data-tier]").forEach((button) => button.addEventListener("click", () => { state.tier = button.dataset.tier; persist(); render(); notify(`Profilo demo impostato: ${state.tier}.`); }));
  document.querySelectorAll(".token-rotate").forEach((button) => button.addEventListener("click", () => notify(`Rotazione simulata per ${button.dataset.token}; nessun token reale modificato.`)));
  $("#permit-duration")?.addEventListener("change", (event) => { state.permitMin = Number(event.target.value); persist(); });
  $("#idle-duration")?.addEventListener("change", (event) => { state.idleMin = Number(event.target.value); persist(); });
  $("#recover-button")?.addEventListener("click", () => notify("Simulazione locale: nessuna credenziale reale revocata."));
  $("#update-demo")?.addEventListener("click", () => notify("Aggiornamento dimostrativo: nessun file è stato modificato."));
  $("#rollback-demo")?.addEventListener("click", () => notify("Rollback dimostrativo completato; nessun aggiornamento reale eseguito."));
  $("#report-send")?.addEventListener("click", () => notify("Report conservato solo nella sessione; nessun dato inviato."));
  $("#settings-theme")?.addEventListener("click", toggleTheme);
  $("#reset-demo")?.addEventListener("click", () => {
    localStorage.removeItem(storageKey);
    state = { route: "settings", securityTab: 0, operationsTab: 0, demoMode: false, granted: false, theme: "dark", queue: [], pullDecision: "AWAITING", permitMin: 5, idleMin: 5, tier: "BASE" };
    document.body.classList.remove("light");
    render();
    notify("Preferenze demo ripristinate.");
  });
}

function toggleTheme() {
  state.theme = state.theme === "dark" ? "light" : "dark";
  document.body.classList.toggle("light", state.theme === "light");
  persist();
  render();
}

function bindGlobalActions() {
  document.querySelectorAll(".nav-item").forEach((button) => button.addEventListener("click", () => setRoute(button.dataset.route)));
  $(".brand").addEventListener("click", (event) => { event.preventDefault(); setRoute("home"); });
  $("#theme-toggle").addEventListener("click", toggleTheme);
  $("#mobile-menu").addEventListener("click", () => $("#sidebar").classList.toggle("open"));
  $("#language-toggle").addEventListener("click", () => notify("La versione web è attualmente disponibile in italiano."));
  $("#unlock-form").addEventListener("submit", (event) => {
    event.preventDefault();
    if ($("#demo-pin").value !== seed.demoAuth.demoPin) {
      $("#pin-error").textContent = "PIN non valido. Riprova con il PIN fixture.";
      $("#demo-pin").select();
      return;
    }
    state.granted = true;
    persist();
    $("#unlock-modal").close();
    render();
    notify("Permesso demo attivo nel browser.");
  });
  $("#unlock-modal").addEventListener("click", (event) => {
    if (event.target === $("#unlock-modal")) $("#unlock-modal").close();
  });
}

async function start() {
  readState();
  bindGlobalActions();
  try {
    const response = await fetch(seedUrl);
    if (!response.ok) throw new Error(`Fixture request failed: ${response.status}`);
    seed = await response.json();
  } catch {
    seed = {
      installMeta: { installId: "demo-locale", widgetVersion: "2.4.0", vaultVersion: "2.4.0" },
      demoAuth: { demoPin: "246810" },
      demoQueue: [],
      connectors: { master: null, children: [] },
      encryptedPatchFolders: [],
      tokens: [],
    };
    $("#content").innerHTML = `<div class="warning-callout">Impossibile caricare il file fixture demo. Verifica che il sito sia servito dalla root del repository.</div>`;
    return;
  }
  if (state.demoMode && state.queue.length === 0) state.queue = seed.demoQueue.map((item) => ({ ...item }));
  render();
}

start();
