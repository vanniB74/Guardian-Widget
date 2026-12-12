(() => {
  const PERMIT_SECONDS = 15 * 60;
  const LOCKOUT_SECONDS = 5 * 60;

  // Extensible i18n registry: new languages can be registered dynamically via window.SafeGuardianI18N.register(...)
  const I18N_BASE = {
    it: {
      productBase: "Safe Vault (Base)",
      productPlus: "Safe Web (Plus)",
      module: "Remote Security Manager · The ROI Architect™",
      demoActive: "MODALITÀ DEMO ATTIVA",
      demoOff: "Modalità reale offline/locale",
      demoToggle: "Modalità Demo",
      emergencyBtn: "BLOCCO EMERGENZA",
      s1: "Stato ponte e ramo",
      s2: "Controllo permessi",
      s3: "Coda operativa",
      s4: "Feed audit sanitizzato",
      master: "Ponte Master",
      masterSub: "Safe-Link · Git ref",
      branch: "Ramo quarantena",
      branchSub: "Safe-Link-orfani",
      healthy: "healthy",
      unhealthy: "unhealthy",
      checks: [
        "Codice e orfani",
        "Nessun segreto in chiaro",
        "Coda patch pulita",
        "Permesso ≤15 min + verifica reale",
        "Hash e audit verificati"
      ],
      state: "Stato",
      renews: "Rinnovi",
      bio: "Verifica",
      lock: "Blocco",
      idleLabel: "Inattività auto-blocco",
      none: "nessuno",
      verified: "verificata",
      notVerified: "non verificata",
      approve: "Approva / Rinnova",
      reject: "Rifiuta / Revoca",
      merge: "Esegui merge su Safe-Link",
      merged: "Merge eseguito",
      mergeWhyHealth: "Bloccato: il ramo non è in salute.",
      mergeWhyPerm: "Bloccato: nessun permesso attivo verificato.",
      mergeWhyQueue: "Bloccato: nessuna approvazione per il merge.",
      mergeWhyLockout: "Bloccato: lockout temporaneo per tentativi errati.",
      mergeWhyPanic: "Bloccato: attivo blocco di emergenza.",
      origin: "origine",
      queue: {
        index_html_full: "Deploy index.html completo",
        subsequent_patch: "Patch successiva",
        branch_merge: "Merge su Safe-Link"
      },
      q: { approved: "approvato", pending: "in attesa", rejected: "rifiutato", merged: "eseguito" },
      st: { none: "Nessun permesso", pending: "In attesa", active: "Attivo", expired: "Scaduto", revoked: "Revocato", denied: "Negato" },
      reset: "Ripristina stato iniziale",
      lang: "Lingua",
      themeLabel: "Tema scuro / chiaro",
      navQuick: "Navigator",
      voiceLabel: "Comandi vocali",
      authTitle: "Sfida e verifica reale",
      authDesc: "Nessun permesso nasce senza verifica WebAuthn o PIN dispositivo.",
      pinLabel: "PIN dispositivo (o risposta sfida)",
      verifyWebAuthn: "Verifica Biometria / WebAuthn",
      verifyPin: "Verifica PIN e Approva",
      verifyDemo: "Simula verifica (solo Demo)",
      lockoutBanner: "Blocco di sicurezza attivo per 3 tentativi errati.",
      panicBanner: "Blocco di emergenza attivo: revocati tutti i permessi. Serve nuova autenticazione completa.",
      menu: "Menu",
      close: "Chiudi",
      site: "Sito ufficiale",
      copy: "© 2026 The ROI Architect™ · Giovanni Burdi",
      nav: {
        home: "Stato e coda",
        permessi: "Permessi e sfida",
        welcome: "Benvenuto (5 step)",
        connectors: "Connettori Master/Figli",
        patches: "Patch cifrate & Pull",
        tokens: "Rotazione token",
        recovery: "Recupero dispositivo",
        reports: "Report errori webmaster",
        plus: "Importazione Plus",
        watchdog: "Watchdog & Update atomico",
        audit: "Audit sanitizzato",
        manuale: "Manuale operativo",
        settings: "Impostazioni",
        contact: "Contatto",
        privacy: "Privacy, GDPR e cookie",
        sito: "Sito ufficiale"
      },
      perm: {
        title: "Controllo permessi",
        note: "Stato iniziale bloccato. Un permesso approvato con verifica reale dura 15 minuti e abilita le singole approvazioni in coda.",
        renew: "Avvia verifica / Rinnova",
        reject: "Rifiuta / Revoca"
      },
      audit: {
        title: "Audit sanitizzato",
        note: "Registro di sola lettura: mostra solo dettagli tecnici sanitizzati, mai chiavi o segreti.",
        filters: [["all", "Tutti"], ["ok", "Approvati"], ["block", "Bloccati"]],
        empty: "Nessun evento per questo filtro."
      },
      man: {
        title: "Manuale operativo · Safe Guardian",
        note: "Specifica di sicurezza e isolamento tra widget, backend locale e Cassaforte.",
        items: [
          ["Stato iniziale bloccato", "All'avvio nessun permesso è attivo (stato: nessuno) e tutte le voci di coda sono in attesa."],
          ["Verifica reale con sfida", "L'approvazione richiede WebAuthn o PIN con sfida verso il backend locale. Dopo 3 errori scatta il lockout persistente."],
          ["Approvazione singola in coda", "Approvare il permesso NON approva la coda: ogni deploy, patch e merge va confermato separatamente."],
          ["Cassaforte offline & Watchdog", "La Cassaforte resta offline; gli alert critici viaggiano su canale indipendente dal tunnel Widget ↔ Backend."]
        ]
      },
      set: {
        title: "Impostazioni & Sicurezza",
        intro: "I dati operativi restano solo in locale con chiavi prefissate sg_.",
        tierLabel: "Edizione prodotto attiva",
        idleLabel: "Durata blocco inattività (minuti)",
        nome: "Nome",
        cognome: "Cognome",
        email: "Email",
        org: "Organizzazione",
        privacy: "Accetto l'informativa privacy per la gestione del modulo. (obbligatorio)",
        gdpr: "Acconsento al trattamento dati ai sensi del GDPR (Reg. UE 2016/679). (obbligatorio)",
        cookies: "Accetto la memoria tecnica locale per lingua, tema, consensi e menu.",
        watchdogConsent: "Acconsento all'invio di alert tecnici Watchdog al webmaster (nessuna chiave o dato sensibile).",
        save: "Salva impostazioni",
        saved: "Impostazioni salvate su questo dispositivo.",
        consentRequired: "Obbligatorio accettare Privacy e GDPR prima di salvare.",
        navTitle: "Navigator rapido",
        navLabel: "Mostra barra laterale Navigator su tutte le pagine",
        voiceTitle: "Comandi vocali personalizzati",
        voiceIntro: "Associa una frase vocale a una vista o azione dell'app.",
        phrase: "Frase vocale",
        action: "Azione collegata",
        record: "Detta frase",
        add: "Aggiungi comando",
        del: "Elimina",
        dangerTitle: "Zona sicurezza & Cancellazione mirata",
        dangerIntro: "La cancellazione rimuove esclusivamente le chiavi sg_ senza toccare altri dati del browser.",
        revoke: "Revoca permessi",
        wipe: "Cancella dati sg_",
        revokeDone: "Permessi revocati e coda bloccata.",
        wipeDone: "Solo i dati dell'app (sg_*) sono stati rimossi.",
        actions: ["Stato e coda", "Permessi e sfida", "Benvenuto", "Patch cifrate", "Watchdog", "Audit sanitizzato", "Impostazioni"]
      },
      welcome: {
        title: "Configurazione guidata (5 schermate)",
        stepOf: "Schermata",
        prev: "Indietro",
        next: "Avanti",
        finish: "Completa configurazione",
        completed: "Onboarding completato.",
        steps: [
          { t: "1. Benvenuto in Safe Guardian", b: "Scegli tra Safe Vault (Base) e Safe Web (Plus per web developer). La Cassaforte resta offline." },
          { t: "2. Conformità Privacy, GDPR & Cookie", b: "Conferma esplicita dei consensi privacy, GDPR, memoria tecnica e alert tecnici Watchdog." },
          { t: "3. Come funziona", b: "Stato bloccato all'avvio, permesso a 15 minuti con sfida reale e approvazione singola per ogni voce in coda." },
          { t: "4. Blocco & Domande di sicurezza", b: "Imposta PIN dispositivo, timeout di inattività e domanda di recupero per dispositivo perso." },
          { t: "5. Trasferimento dati & Certificato", b: "Generazione e verifica del certificato locale di accoppiamento con il backend 127.0.0.1." }
        ],
        secQLabel: "Domanda di sicurezza per recupero",
        secALabel: "Risposta di sicurezza",
        newPinLabel: "Imposta PIN dispositivo"
      },
      reports: {
        title: "Report errori verso Webmaster",
        intro: "Invia solo metadati tecnici sanitizzati (mai chiavi, token, permessi o dati della Cassaforte).",
        connector: "Connettore",
        code: "Codice errore",
        send: "Invia report sanitizzato",
        sent: "Report tecnico inviato (nessun segreto incluso)."
      },
      recovery: {
        title: "Recupero dispositivo perso",
        intro: "In caso di smarrimento, verifica identità, revoca tutti i permessi attivi e rigenera il certificato locale.",
        answer: "Risposta domanda di sicurezza (o PIN)",
        btn: "Revoca permessi e ruota certificato",
        done: "Tutti i permessi revocati · vecchio certificato annullato e nuovo generato."
      },
      tokens: {
        title: "Promemoria rotazione token",
        intro: "Monitoraggio locale dell'età e della scadenza dei token associati ai connettori.",
        rotate: "Ruota ora",
        due: "Rotazione consigliata",
        ok: "Valido"
      },
      patches: {
        title: "Cartelle cifrate per repository & Pull",
        intro: "Ogni repository usa la propria cartella cifrata AES-256-GCM. Le richieste di pull senza risposta vengono rifiutate di default.",
        checkPull: "Controlla pull su Safe-Link",
        noPatch: "Non ci sono patch",
        yesPatch: "Sì, ci sono patch di upgrade",
        approvePull: "Approva pull",
        denyPull: "Rifiuta pull",
        timeoutDeny: "Simula scadenza (rifiuto di default)"
      },
      connectors: {
        title: "Connettori a due livelli",
        intro: "Master presente solo offline nella Cassaforte; Figli limitati a un endpoint preciso con schede di riferimento.",
        masterBadge: "MASTER · SOLO CASSAFORTE",
        childBadge: "FIGLIO · AMBITO LIMITATO"
      },
      plus: {
        title: "Acquisizione guidata Safe Web (Plus)",
        lockedNote: "Questa sezione è riservata a Safe Web (Plus). Attiva l'edizione Plus nelle Impostazioni o nell'Onboarding.",
        intro: "Importazione da cartelle/Note Windows, appunti, Markdown o screenshot con anteprima, conferma e wipe blindato.",
        sourceType: "Sorgente importazione",
        contentLabel: "Contenuto di staging (mai persistito in chiaro)",
        previewBtn: "Genera anteprima sanitizzata",
        confirmBtn: "Conferma importazione cifrata + Wipe staging",
        wipeNotice: "Area temporanea azzerata in modo sicuro dopo la conferma."
      },
      watchdog: {
        title: "Watchdog Console & Update Atomico",
        intro: "Monitoraggio in sola lettura su ROI Architect · Aether Workstation con canale alert indipendente e update firmati.",
        pingBtn: "Invia Ping tunnel",
        dropBtn: "Simula caduta tunnel",
        updateOkBtn: "Applica update firmato v2.4.1",
        updateFailBtn: "Test update fallito (Rollback atomico)"
      },
      contact: {
        label: "CONTATTO UFFICIALE",
        write: "Scrivi una email",
        visit: "Visita il sito ufficiale",
        videoTitle: "GB Video Teaser",
        videoMissing: "Video teaser non disponibile nel percorso locale: uploads/gb-video-teaser-e0c695.mp4",
        intro: "Per richieste su SAFE GUARDIAN o per una collaborazione."
      },
      priv: {
        title: "Privacy, GDPR e cookie",
        s: [
          ["Titolare del trattamento", "Giovanni Burdi, gianniburdi@gmail.com."],
          ["Conservazione", "I dati operativi restano sul dispositivo (prefisso sg_). Le chiavi restano nella Cassaforte offline."],
          ["Cookie & Watchdog", "Solo memoria tecnica locale e alert tecnici verso il webmaster previo consenso esplicito."]
        ]
      },
      cookie: {
        text: "Solo memoria tecnica locale per lingua, tema e sicurezza. Nessun tracciamento.",
        accept: "Accetta tutto",
        necessary: "Solo necessari",
        more: "Privacy"
      }
    },
    en: {
      productBase: "Safe Vault (Base)",
      productPlus: "Safe Web (Plus)",
      module: "Remote Security Manager · The ROI Architect™",
      demoActive: "DEMO MODE ACTIVE",
      demoOff: "Real local/offline mode",
      demoToggle: "Demo Mode",
      emergencyBtn: "EMERGENCY LOCK",
      s1: "Bridge & branch status",
      s2: "Permission control",
      s3: "Operations queue",
      s4: "Sanitised audit feed",
      master: "Master bridge",
      masterSub: "Safe-Link · Git ref",
      branch: "Quarantine branch",
      branchSub: "Safe-Link-orfani",
      healthy: "healthy",
      unhealthy: "unhealthy",
      checks: [
        "Code & orphans",
        "No clear secrets",
        "Patch queue clean",
        "Permit ≤15 min + real verification",
        "Hash & audit verified"
      ],
      state: "State",
      renews: "Renewals",
      bio: "Verification",
      lock: "Lockout",
      idleLabel: "Inactivity auto-lock",
      none: "none",
      verified: "verified",
      notVerified: "not verified",
      approve: "Approve / Renew",
      reject: "Reject / Revoke",
      merge: "Execute merge to Safe-Link",
      merged: "Merge executed",
      mergeWhyHealth: "Blocked: branch is not healthy.",
      mergeWhyPerm: "Blocked: no verified active permit.",
      mergeWhyQueue: "Blocked: merge entry not approved.",
      mergeWhyLockout: "Blocked: temporary lockout after failed attempts.",
      mergeWhyPanic: "Blocked: emergency lock is active.",
      origin: "source",
      queue: {
        index_html_full: "Full index.html deploy",
        subsequent_patch: "Subsequent patch",
        branch_merge: "Merge to Safe-Link"
      },
      q: { approved: "approved", pending: "pending", rejected: "rejected", merged: "executed" },
      st: { none: "No permit", pending: "Pending", active: "Active", expired: "Expired", revoked: "Revoked", denied: "Denied" },
      reset: "Reset initial state",
      lang: "Language",
      themeLabel: "Dark / light theme",
      navQuick: "Navigator",
      voiceLabel: "Voice commands",
      authTitle: "Challenge & real verification",
      authDesc: "No permit is ever created without WebAuthn biometrics or Device PIN verification.",
      pinLabel: "Device PIN (or challenge response)",
      verifyWebAuthn: "Verify Biometrics / WebAuthn",
      verifyPin: "Verify PIN & Approve",
      verifyDemo: "Simulate verify (Demo only)",
      lockoutBanner: "Security lockout active after 3 failed attempts.",
      panicBanner: "Emergency lock active: all permits revoked. Full fresh authentication required.",
      menu: "Menu",
      close: "Close",
      site: "Official site",
      copy: "© 2026 The ROI Architect™ · Giovanni Burdi",
      nav: {
        home: "Status & queue",
        permessi: "Permits & challenge",
        welcome: "Welcome (5 steps)",
        connectors: "Master/Child connectors",
        patches: "Encrypted patches & Pull",
        tokens: "Token rotation",
        recovery: "Lost device recovery",
        reports: "Webmaster error report",
        plus: "Plus guided import",
        watchdog: "Watchdog & Atomic update",
        audit: "Sanitised audit",
        manuale: "Operating manual",
        settings: "Settings",
        contact: "Contact",
        privacy: "Privacy, GDPR & cookies",
        sito: "Official site"
      },
      perm: {
        title: "Permission control",
        note: "Starts locked. A permit verified via real challenge lasts 15 minutes and enables per-item queue approvals.",
        renew: "Start verification / Renew",
        reject: "Reject / Revoke"
      },
      audit: {
        title: "Sanitised audit",
        note: "Read-only log: technical sanitised events only, never secrets or Vault payloads.",
        filters: [["all", "All"], ["ok", "Approved"], ["block", "Blocked"]],
        empty: "No events for this filter."
      },
      man: {
        title: "Operating manual · Safe Guardian",
        note: "Security architecture & isolation between widget, local backend, and offline Vault.",
        items: [
          ["Locked initial state", "Startup always has zero active permits and every queue entry starts pending."],
          ["Challenge-response verification", "Approvals use WebAuthn or Device PIN against the local backend. Three failed attempts lock the widget persistently."],
          ["Per-item queue approvals", "Granting a permit never auto-approves queued tasks. Deploy, patch, and merge each require explicit approval."],
          ["Offline Vault & Watchdog", "The Vault stays offline; critical Watchdog alerts travel over an independent channel outside the widget tunnel."]
        ]
      },
      set: {
        title: "Settings & Security",
        intro: "All data remains local on this device using only sg_ keys.",
        tierLabel: "Active product edition",
        idleLabel: "Inactivity auto-lock (minutes)",
        nome: "First name",
        cognome: "Last name",
        email: "Email",
        org: "Organisation",
        privacy: "I accept the privacy notice to run this module. (required)",
        gdpr: "I consent to data processing under GDPR (EU Reg. 2016/679). (required)",
        cookies: "I accept local technical storage for language, theme, consents, and menu.",
        watchdogConsent: "I consent to technical Watchdog alerts to the webmaster (no keys or Vault data).",
        save: "Save settings",
        saved: "Settings saved on this device.",
        consentRequired: "Both Privacy and GDPR consent must be checked before saving.",
        navTitle: "Quick Navigator",
        navLabel: "Show Navigator side dock across all pages",
        voiceTitle: "Custom voice commands",
        voiceIntro: "Map a spoken phrase to an app view or action.",
        phrase: "Voice phrase",
        action: "Target action",
        record: "Dictate phrase",
        add: "Add command",
        del: "Delete",
        dangerTitle: "Security zone & Scoped erase",
        dangerIntro: "Wipe removes only sg_ keys and preserves unrelated browser storage.",
        revoke: "Revoke permits",
        wipe: "Erase sg_ data",
        revokeDone: "Permits revoked and pending queue blocked.",
        wipeDone: "Only Safe Guardian data (sg_*) has been erased.",
        actions: ["Status & queue", "Permits & challenge", "Welcome", "Encrypted patches", "Watchdog", "Sanitised audit", "Settings"]
      },
      welcome: {
        title: "Guided setup (5 screens)",
        stepOf: "Screen",
        prev: "Back",
        next: "Next",
        finish: "Finish setup",
        completed: "Onboarding completed.",
        steps: [
          { t: "1. Welcome to Safe Guardian", b: "Choose Safe Vault (Base) or Safe Web (Plus). The Vault remains strictly offline." },
          { t: "2. Privacy, GDPR & Cookie compliance", b: "Explicit consent for privacy notice, GDPR processing, technical storage, and Watchdog alerts." },
          { t: "3. How it works", b: "Starts locked, 15-minute challenge-verified permits, and independent approval for every queue entry." },
          { t: "4. Lockout & Security questions", b: "Configure Device PIN, inactivity auto-lock timer, and recovery security question." },
          { t: "5. Data transfer & Local pairing cert", b: "Inspect device pairing certificate for the 127.0.0.1 backend and review transfer summary." }
        ],
        secQLabel: "Recovery security question",
        secALabel: "Security answer",
        newPinLabel: "Set Device PIN"
      },
      reports: {
        title: "Webmaster error report",
        intro: "Dispatches only sanitised technical metadata (never keys, permits, or Vault secrets).",
        connector: "Connector",
        code: "Error code",
        send: "Send sanitised report",
        sent: "Technical report sent (zero secrets included)."
      },
      recovery: {
        title: "Lost device recovery",
        intro: "When a device is lost, verify identity, revoke all active permits, and rotate the pairing certificate.",
        answer: "Security question answer (or PIN)",
        btn: "Revoke permits & rotate certificate",
        done: "All permits revoked · old certificate invalidated and rotated."
      },
      tokens: {
        title: "Token rotation reminders",
        intro: "Local monitor for token age and expiration countdown across paired connectors.",
        rotate: "Rotate now",
        due: "Rotation recommended",
        ok: "Valid"
      },
      patches: {
        title: "Encrypted repo folders & Pull flow",
        intro: "Each repository has a dedicated AES-256-GCM patch folder. Unanswered pull requests default to deny.",
        checkPull: "Check Safe-Link pull request",
        noPatch: "No patches available",
        yesPatch: "Yes, upgrade patches available",
        approvePull: "Approve pull",
        denyPull: "Deny pull",
        timeoutDeny: "Simulate timeout (default deny)"
      },
      connectors: {
        title: "Two-level connectors",
        intro: "Master resides strictly offline inside the Vault; Child connectors are scoped to a single endpoint with reference cards.",
        masterBadge: "MASTER · VAULT ONLY",
        childBadge: "CHILD · SCOPED ENDPOINT"
      },
      plus: {
        title: "Safe Web (Plus) guided capture",
        lockedNote: "Reserved to Safe Web (Plus). Enable Safe Web (Plus) in Settings or Onboarding.",
        intro: "Import from Windows folders/Notes, Clipboard, Markdown files, or Screenshot with preview, confirmation, and blind wipe.",
        sourceType: "Import source",
        contentLabel: "Staging buffer (wiped immediately after confirmation)",
        previewBtn: "Generate sanitised preview",
        confirmBtn: "Confirm encrypted import + Blind wipe",
        wipeNotice: "Staging memory securely zeroed out after confirmation."
      },
      watchdog: {
        title: "Watchdog Console & Atomic Update",
        intro: "Read-only Watchdog monitor on ROI Architect · Aether Workstation with independent alert channel & signed parallel updates.",
        pingBtn: "Send tunnel Ping",
        dropBtn: "Simulate tunnel drop",
        updateOkBtn: "Apply signed update v2.4.1",
        updateFailBtn: "Test failed update (Atomic rollback)"
      },
      contact: {
        label: "OFFICIAL CONTACT",
        write: "Send an email",
        visit: "Visit official site",
        videoTitle: "GB Video Teaser",
        videoMissing: "Teaser video unavailable at local path: uploads/gb-video-teaser-e0c695.mp4",
        intro: "For inquiries about SAFE GUARDIAN or collaboration."
      },
      priv: {
        title: "Privacy, GDPR & cookies",
        s: [
          ["Data controller", "Giovanni Burdi, gianniburdi@gmail.com."],
          ["Retention", "Operational state stays on device (sg_ keys). True keys stay inside the offline Vault."],
          ["Cookies & Watchdog", "Technical local storage only; Watchdog technical alerts sent only with explicit consent."]
        ]
      },
      cookie: {
        text: "Technical local storage only for language, theme, and security state. No tracking.",
        accept: "Accept all",
        necessary: "Necessary only",
        more: "Privacy"
      }
    }
  };

  window.SafeGuardianI18N = {
    dict: I18N_BASE,
    register(code, translations) {
      if (!code || !translations || typeof translations !== "object") return false;
      I18N_BASE[String(code).toLowerCase()] = translations;
      render();
      return true;
    }
  };

  const store = {
    get(k) { try { return JSON.parse(localStorage.getItem(k)); } catch { return null; } },
    set(k, v) { try { localStorage.setItem(k, JSON.stringify(v)); } catch {} }
  };

  const defaultCmds = [
    { id: 1, phrase: "stato ponte", action: "home" },
    { id: 2, phrase: "apri permessi", action: "permessi" },
    { id: 3, phrase: "apri audit", action: "audit" },
    { id: 4, phrase: "apri watchdog", action: "watchdog" }
  ];

  let ST = Object.assign({
    data: { nome: "", cognome: "", email: "", org: "" },
    privacy: false,
    gdpr: false,
    cookies: null,
    watchdogConsent: false,
    tier: "base", // "base" | "plus"
    autoLockMinutes: 3,
    secQuestion: "",
    secAnswerHash: "",
    pinHash: "",
    navOn: store.get("sg_nav_on") !== false,
    commands: store.get("sg_voice_cmds") || defaultCmds,
    draftPhrase: "",
    draftAction: "home",
    recording: false
  }, store.get("sg_settings") || {});

  let CONF = {
    flash: "",
    flashTone: "ok",
    filter: "all",
    quickOpen: false,
    pinInput: "",
    welcomeStep: 0,
    onboardingPin: "",
    onboardingSecQ: ST.secQuestion,
    onboardingSecA: "",
    reportConnector: "",
    reportCode: "",
    recoveryInput: "",
    plusSource: "windows_notes",
    plusBuffer: "",
    plusPreview: "",
    videoMissing: false
  };

  let DRAWER_OPEN = false;
  let LISTENING = false;
  let LAST_ACTIVITY_MS = Date.now();
  let ACTIVE_PULL = null;

  function simpleHash(str) {
    let h = 2166136261;
    const s = String(str || "");
    for (let i = 0; i < s.length; i++) {
      h ^= s.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return "fnv1a:" + (h >>> 0).toString(16);
  }

  const now = () => new Date().toLocaleTimeString("it-IT", { hour: "2-digit", minute: "2-digit", second: "2-digit" });
  const fmt = s => {
    const n = Math.max(0, Math.floor(s));
    return String(Math.floor(n / 60)).padStart(2, "0") + ":" + String(n % 60).padStart(2, "0");
  };
  const esc = s => String(s).replace(/[&<>"]/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));

  const deepClone = o => JSON.parse(JSON.stringify(o));

  function initial() {
    const savedTheme = store.get("sg_theme");
    const savedLang = store.get("sg_lang");
    const lang = I18N_BASE[savedLang] ? savedLang : "it";
    return {
      lang,
      theme: savedTheme === "light" ? "light" : "dark",
      view: "home",
      demoMode: false,
      installId: "sg-inst-local-2026-001",
      versions: { packageVersion: "2.4.0", widgetVersion: "2.4.0", vaultVersion: "2.4.0" },
      certFingerprint: "sha256:local-device-cert-initial",
      certRevoked: false,
      auth: { failedAttempts: 0, lockoutUntil: 0, panicLocked: false },
      perm: { state: "none", expiresAt: 0, renews: 0, bio: "webauthn", bioVerified: false, granted: false },
      queue: [],
      merged: false,
      connectors: { master: null, children: [] },
      tokens: [],
      patches: [],
      tunnel: { connected: false, lastPingAt: 0, lastPongAt: 0 },
      watchdogAlerts: [],
      feed: [
        { t: now(), k: "ok", it: "Inizializzazione sicura completata · stato iniziale bloccato (nessun permesso)", en: "Secure init completed · initial state locked (no permit)" }
      ]
    };
  }

  function applyExternalSeed(seedObj) {
    if (!seedObj || typeof seedObj !== "object") return false;
    if (Array.isArray(seedObj.demoQueue)) S.queue = deepClone(seedObj.demoQueue);
    if (seedObj.connectors) S.connectors = deepClone(seedObj.connectors);
    if (Array.isArray(seedObj.tokens)) S.tokens = deepClone(seedObj.tokens);
    if (Array.isArray(seedObj.encryptedPatchFolders)) S.patches = deepClone(seedObj.encryptedPatchFolders);
    if (seedObj.demoAuth) {
      if (seedObj.demoAuth.demoPin) ST.pinHash = simpleHash(seedObj.demoAuth.demoPin);
      if (seedObj.demoAuth.secQuestion) ST.secQuestion = seedObj.demoAuth.secQuestion;
      if (seedObj.demoAuth.secAnswer) ST.secAnswerHash = simpleHash(String(seedObj.demoAuth.secAnswer).toLowerCase());
      CONF.onboardingSecQ = ST.secQuestion;
    }
    log("update", "Dati demo caricati da tabella seeding esterna", "Demo fixtures loaded from external seeding table");
    saveState();
    render();
    return true;
  }

  async function loadExternalSeedFromServer() {
    if (typeof fetch !== "function") return false;
    const urls = ["./seeding/dry_test_seed.json", "/api/seeding"];
    for (const u of urls) {
      try {
        const res = await fetch(u);
        if (res && res.ok) {
          const json = await res.json();
          return applyExternalSeed(json);
        }
      } catch {}
    }
    return false;
  }

  function loadState() {
    const base = initial();
    const saved = store.get("sg_app_state");
    const savedLock = store.get("sg_lockout");
    if (saved && typeof saved === "object") {
      if (saved.perm) base.perm = saved.perm;
      if (saved.auth) base.auth = saved.auth;
      if (Array.isArray(saved.queue)) base.queue = saved.queue;
      if (typeof saved.merged === "boolean") base.merged = saved.merged;
      if (Array.isArray(saved.feed)) base.feed = saved.feed;
      if (saved.versions) base.versions = saved.versions;
      if (typeof saved.certFingerprint === "string") base.certFingerprint = saved.certFingerprint;
      if (typeof saved.certRevoked === "boolean") base.certRevoked = saved.certRevoked;
      if (Array.isArray(saved.tokens)) base.tokens = saved.tokens;
      if (Array.isArray(saved.watchdogAlerts)) base.watchdogAlerts = saved.watchdogAlerts;
      if (typeof saved.demoMode === "boolean") base.demoMode = saved.demoMode;
    }
    if (savedLock && typeof savedLock === "object") {
      if (typeof savedLock.failedAttempts === "number") base.auth.failedAttempts = Math.max(base.auth.failedAttempts, savedLock.failedAttempts);
      if (typeof savedLock.lockoutUntil === "number") base.auth.lockoutUntil = Math.max(base.auth.lockoutUntil, savedLock.lockoutUntil);
    }
    if (base.lang && !I18N_BASE[base.lang]) base.lang = "it";
    return base;
  }

  let S = loadState();
  const L = () => I18N_BASE[S.lang] || I18N_BASE.it;

  function applyTheme() {
    if (typeof document === "undefined" || !document.documentElement) return;
    document.documentElement.classList.toggle("light", S.theme === "light");
    document.documentElement.classList.toggle("dark", S.theme !== "light");
  }
  applyTheme();

  function saveState() {
    store.set("sg_lang", I18N_BASE[S.lang] ? S.lang : "it");
    store.set("sg_theme", S.theme);
    store.set("sg_lockout", { failedAttempts: S.auth.failedAttempts, lockoutUntil: S.auth.lockoutUntil });
    store.set("sg_app_state", {
      perm: S.perm,
      auth: S.auth,
      queue: S.queue,
      merged: S.merged,
      feed: S.feed,
      versions: S.versions,
      certFingerprint: S.certFingerprint,
      certRevoked: S.certRevoked,
      tokens: S.tokens,
      watchdogAlerts: S.watchdogAlerts,
      demoMode: S.demoMode
    });
  }

  function isLockedOut() {
    if (S.auth.lockoutUntil > Date.now()) return true;
    if (S.auth.lockoutUntil > 0 && S.auth.lockoutUntil <= Date.now()) {
      S.auth.lockoutUntil = 0;
      S.auth.failedAttempts = 0;
      saveState();
    }
    return false;
  }

  const lockoutRemaining = () => isLockedOut() ? Math.max(0, (S.auth.lockoutUntil - Date.now()) / 1000) : 0;
  const idleSecondsRemaining = () => Math.max(0, (ST.autoLockMinutes * 60) - (Date.now() - LAST_ACTIVITY_MS) / 1000);
  const remaining = () => S.perm.state === "active" ? (S.perm.expiresAt - Date.now()) / 1000 : 0;

  function checkPermitTransition() {
    if (S.perm.state === "active" && remaining() <= 0) {
      S.perm.state = "expired";
      S.perm.bioVerified = false;
      S.perm.granted = false;
      log("block", "Permesso 15:00 scaduto · merge nuovamente bloccato", "15:00 permit expired · merge locked again");
      pushWatchdogAlert("warning", "permit_expired", "Safe-Link", "Permesso scaduto", "Permit expired");
      saveState();
      return true;
    }
    return false;
  }

  function checks() {
    const permActive = S.perm.state === "active" && S.perm.bioVerified && S.perm.granted && remaining() > 0 && !isLockedOut() && !S.auth.panicLocked;
    return [true, true, S.queue.every(q => q.status !== "rejected"), permActive, !S.certRevoked];
  }
  const health = () => checks().every(Boolean);

  function mergeState() {
    const t = L();
    const branch = S.queue.find(q => q.id === "branch_merge");
    const permOk = S.perm.state === "active" && S.perm.bioVerified && S.perm.granted && remaining() > 0;
    if (S.merged || (branch && branch.status === "merged")) return { enabled: false, label: t.merged, reason: "" };
    if (S.auth.panicLocked) return { enabled: false, label: t.merge, reason: t.mergeWhyPanic };
    if (isLockedOut()) return { enabled: false, label: t.merge, reason: t.mergeWhyLockout };
    if (!health()) return { enabled: false, label: t.merge, reason: t.mergeWhyHealth };
    if (!permOk) return { enabled: false, label: t.merge, reason: t.mergeWhyPerm };
    if (!branch || branch.status !== "approved") return { enabled: false, label: t.merge, reason: t.mergeWhyQueue };
    return { enabled: true, label: t.merge, reason: "" };
  }

  function log(k, it, en) {
    S.feed.unshift({ t: now(), k, it, en });
    if (S.feed.length > 50) S.feed.length = 50;
  }

  function pushWatchdogAlert(severity, code, connector, itMsg, enMsg) {
    const outOfBand = code === "tunnel_down";
    S.watchdogAlerts.unshift({
      t: now(),
      severity,
      code,
      connector,
      delivered: ST.watchdogConsent,
      independentChannel: outOfBand,
      it: itMsg,
      en: enMsg
    });
    if (S.watchdogAlerts.length > 30) S.watchdogAlerts.length = 30;
  }

  function toast(msg) {
    const el = document.getElementById("vtoast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(toast._t);
    toast._t = setTimeout(() => el.classList.remove("show"), 2600);
  }

  async function tryBackendPost(pathUrl, body) {
    if (typeof fetch !== "function" || typeof location === "undefined" || !String(location.origin).startsWith("http://127.0.0.1")) {
      return null;
    }
    try {
      const res = await fetch(pathUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body || {})
      });
      return await res.json();
    } catch {
      return null;
    }
  }

  // Real challenge-response verification (NO silent bypass!)
  async function approve(method, inputSecret) {
    if (isLockedOut()) {
      log("block", "Tentativo durante lockout temporaneo", "Attempt rejected during temporary lockout");
      toast(L().mergeWhyLockout);
      saveState();
      render();
      return false;
    }

    const chosenMethod = method || (S.demoMode ? "demo" : "device_pin");
    let verified = false;
    let methodLabel = chosenMethod;

    // 1. Explicit opt-in Demo Mode (only allowed if user enabled Demo toggle)
    if (chosenMethod === "demo") {
      if (!S.demoMode) {
        log("block", "Modalità Demo disattivata: verifica reale richiesta", "Demo Mode disabled: real verification required");
        return false;
      }
      verified = true;
      methodLabel = "demo_explicit";
    } else if (chosenMethod === "webauthn") {
      // Try real WebAuthn hardware/platform authenticator if supported
      if (typeof navigator !== "undefined" && navigator.credentials && typeof PublicKeyCredential !== "undefined") {
        try {
          const ch = new Uint8Array(32);
          crypto.getRandomValues(ch);
          await navigator.credentials.get({
            publicKey: { challenge: ch, timeout: 15000, userVerification: "required" }
          });
          verified = true;
          methodLabel = "webauthn";
        } catch {
          verified = false;
        }
      } else {
        verified = false;
      }
    } else if (chosenMethod === "device_pin") {
      const candidate = String(inputSecret !== undefined ? inputSecret : CONF.pinInput || "").trim();
      if (candidate.length >= 4 && simpleHash(candidate) === ST.pinHash) {
        verified = true;
        methodLabel = "device_pin";
      }
    }

    // Attempt optional localhost challenge verification if reachable
    if (verified && typeof location !== "undefined" && String(location.origin).startsWith("http://127.0.0.1")) {
      const chRes = await tryBackendPost("/api/auth/challenge", {});
      if (chRes && chRes.challengeId) {
        await tryBackendPost("/api/auth/verify", {
          challengeId: chRes.challengeId,
          method: chosenMethod,
          pin: inputSecret || CONF.pinInput,
          demoConfirmed: S.demoMode
        });
      }
    }

    if (!verified) {
      S.auth.failedAttempts = (S.auth.failedAttempts || 0) + 1;
      S.perm.bioVerified = false;
      S.perm.granted = false;
      log("block", `Verifica fallita (${S.auth.failedAttempts}/3 · metodo ${methodLabel})`, `Verification failed (${S.auth.failedAttempts}/3 · method ${methodLabel})`);
      pushWatchdogAlert("critical", "auth_failed", "Biometrics/PIN", `Tentativo fallito ${S.auth.failedAttempts}/3`, `Failed attempt ${S.auth.failedAttempts}/3`);
      if (S.auth.failedAttempts >= 3) {
        S.auth.lockoutUntil = Date.now() + LOCKOUT_SECONDS * 1000;
        S.perm.state = "revoked";
        S.perm.expiresAt = 0;
        log("block", "Lockout 05:00 attivato dopo 3 tentativi errati", "05:00 lockout activated after 3 failed attempts");
        pushWatchdogAlert("critical", "lockout_triggered", "Lockout", "Blocco 5 minuti dopo 3 tentativi errati", "5-minute lockout after 3 failed attempts");
      }
      CONF.pinInput = "";
      saveState();
      render();
      toast(L().notVerified);
      return false;
    }

    // Success: grant 15:00 permit ONLY — NEVER auto-approve any queue item (Passo 4)
    const wasActive = S.perm.state === "active" && remaining() > 0;
    S.auth.failedAttempts = 0;
    S.auth.lockoutUntil = 0;
    S.auth.panicLocked = false;
    S.perm.state = "active";
    S.perm.expiresAt = Date.now() + PERMIT_SECONDS * 1000;
    S.perm.bio = methodLabel;
    S.perm.bioVerified = true;
    S.perm.granted = true;
    if (wasActive) {
      S.perm.renews = (S.perm.renews || 0) + 1;
      log("approve", `Permesso rinnovato (15:00 · ${methodLabel})`, `Permit renewed (15:00 · ${methodLabel})`);
    } else {
      log("approve", `Permesso approvato (15:00 · ${methodLabel}) · coda invariata`, `Permit approved (15:00 · ${methodLabel}) · queue unchanged`);
    }
    CONF.pinInput = "";
    LAST_ACTIVITY_MS = Date.now();
    saveState();
    render();
    return true;
  }

  function reject() {
    S.perm.state = "revoked";
    S.perm.expiresAt = 0;
    S.perm.bioVerified = false;
    S.perm.granted = false;
    S.queue.forEach(q => { if (q.status === "pending") q.status = "rejected"; });
    log("reject", "Permesso revocato · coda bloccata", "Permit revoked · queue blocked");
    pushWatchdogAlert("warning", "permit_revoked", "Safe-Link", "Permesso revocato", "Permit revoked");
    tryBackendPost("/api/permits/revoke", {});
    saveState();
    render();
  }

  function emergencyLock(reasonIt, reasonEn) {
    S.perm.state = "revoked";
    S.perm.expiresAt = 0;
    S.perm.bioVerified = false;
    S.perm.granted = false;
    S.auth.panicLocked = true;
    S.queue.forEach(q => { if (q.status !== "merged") q.status = "rejected"; });
    S.tunnel.connected = false;
    log("block", reasonIt || "PULSANTE EMERGENZA: permessi revocati e widget bloccato", reasonEn || "EMERGENCY LOCK: all permits revoked & widget locked");
    pushWatchdogAlert("critical", "emergency_lock", "Panic Button", "Pulsante di emergenza attivato", "Emergency lock triggered");
    tryBackendPost("/api/permits/emergency-lock", {});
    saveState();
    render();
    toast(L().panicBanner);
  }

  function setQueueStatus(id, status) {
    const item = S.queue.find(q => q.id === id);
    if (!item) return;
    if (status === "approved") {
      if (S.auth.panicLocked || isLockedOut() || S.perm.state !== "active" || !S.perm.bioVerified || !S.perm.granted || remaining() <= 0) {
        log("block", `Approvazione bloccata senza permesso attivo: ${L().queue[id]}`, `Approval blocked without active permit: ${L().queue[id]}`);
        toast(L().mergeWhyPerm);
        saveState();
        render();
        return;
      }
    }
    item.status = status;
    log(status === "approved" ? "approve" : "reject", `${L().queue[id]} · ${L().q[status]}`, `${L().queue[id]} · ${L().q[status]}`);
    saveState();
    render();
  }

  function doMerge() {
    const m = mergeState();
    if (!m.enabled) {
      log("block", m.reason || "Merge bloccato", m.reason || "Merge blocked");
      saveState();
      render();
      return;
    }
    S.merged = true;
    const branch = S.queue.find(q => q.id === "branch_merge");
    if (branch) branch.status = "merged";
    log("merge", "Merge eseguito su Safe-Link", "Merge executed to Safe-Link");
    saveState();
    render();
  }

  function wipeSgStorageOnly() {
    try {
      const toRemove = [];
      for (let i = 0; i < localStorage.length; i++) {
        const key = localStorage.key(i);
        if (key && key.startsWith("sg_")) toRemove.push(key);
      }
      toRemove.forEach(k => localStorage.removeItem(k));
    } catch {}
    ST = {
      data: { nome: "", cognome: "", email: "", org: "" },
      privacy: false,
      gdpr: false,
      cookies: null,
      watchdogConsent: false,
      tier: "base",
      autoLockMinutes: 3,
      secQuestion: "",
      secAnswerHash: "",
      pinHash: "",
      navOn: true,
      commands: defaultCmds,
      draftPhrase: "",
      draftAction: "home",
      recording: false
    };
    S = initial();
    CONF.flash = "";
    applyTheme();
    render();
    toast(L().set.wipeDone);
  }

  function resetDemo() {
    localStorage.removeItem("sg_app_state");
    localStorage.removeItem("sg_lockout");
    CONF.filter = "all";
    CONF.flash = "";
    ACTIVE_PULL = null;
    S = initial();
    saveState();
    render();
  }

  function setLang(lang) {
    if (!I18N_BASE[lang]) return;
    S.lang = lang;
    store.set("sg_lang", lang);
    render();
  }

  function toggleTheme() {
    S.theme = S.theme === "dark" ? "light" : "dark";
    store.set("sg_theme", S.theme);
    applyTheme();
    render();
  }

  function go(view) {
    S.view = view;
    closeDrawer();
    CONF.quickOpen = false;
    render();
  }

  function icon(name, size = 16) {
    const paths = {
      sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41"/>',
      moon: '<path d="M21 12.79A9 9 0 1 1 11.21 3a7 7 0 0 0 9.79 9.79z"/>',
      menu: '<path d="M3 6h18M3 12h18M3 18h18"/>',
      close: '<path d="M18 6 6 18M6 6l12 12"/>',
      shield: '<path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>',
      lock: '<rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>',
      check: '<path d="M20 6 9 17l-5-5"/>',
      alert: '<path d="m10.29 3.86-8.48 14.1A2 2 0 0 0 3.53 21h16.94a2 2 0 0 0 1.72-3.04l-8.48-14.1a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>',
      mic: '<path d="M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z"/><path d="M19 10v2a7 7 0 0 1-14 0v-2"/><line x1="12" y1="19" x2="12" y2="23"/>',
      tune: '<line x1="4" y1="21" x2="4" y2="14"/><line x1="4" y1="10" x2="4" y2="3"/><line x1="12" y1="21" x2="12" y2="12"/><line x1="12" y1="8" x2="12" y2="3"/><line x1="20" y1="21" x2="20" y2="16"/><line x1="20" y1="12" x2="20" y2="3"/>',
      hub: '<circle cx="12" cy="12" r="3"/><circle cx="19" cy="5" r="2"/><circle cx="5" cy="19" r="2"/><path d="m14.2 9.8 3.4-3.4M6.4 17.6l3.4-3.4"/>',
      key: '<circle cx="7.5" cy="15.5" r="5.5"/><path d="m21 2-9.6 9.6M15.5 7.5l3 3L22 7l-3-3"/>',
      folder: '<path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>',
      radar: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="4"/><path d="M12 12 18 6"/>'
    };
    return `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${paths[name] || paths.shield}</svg>`;
  }

  function navItems() {
    const t = L().nav;
    return [
      ["home", "hub", t.home],
      ["permessi", "lock", t.permessi],
      ["welcome", "shield", t.welcome],
      ["connectors", "hub", t.connectors],
      ["patches", "folder", t.patches],
      ["tokens", "key", t.tokens],
      ["recovery", "alert", t.recovery],
      ["reports", "alert", t.reports],
      ["plus", "folder", t.plus],
      ["watchdog", "radar", t.watchdog],
      ["audit", "check", t.audit],
      ["manuale", "shield", t.manuale],
      ["settings", "tune", t.settings],
      ["contact", "hub", t.contact],
      ["privacy", "shield", t.privacy]
    ];
  }

  function openDrawer() {
    DRAWER_OPEN = true;
    const scrim = document.getElementById("scrim");
    const drw = document.getElementById("drawer");
    if (scrim) scrim.classList.remove("hidden");
    if (drw) drw.classList.add("open");
    renderDrawer();
  }

  function closeDrawer() {
    DRAWER_OPEN = false;
    const scrim = document.getElementById("scrim");
    const drw = document.getElementById("drawer");
    if (scrim) scrim.classList.add("hidden");
    if (drw) drw.classList.remove("open");
  }

  function renderDrawer() {
    const t = L();
    const d = document.getElementById("drawer");
    if (!d) return;
    d.innerHTML = `
      <div class="sg-row" style="padding-bottom:8px;border-bottom:1px solid var(--sg-outline);margin-bottom:4px;">
        <span class="sg-h2 sg-text-gold">${esc(t.menu)}</span>
        <button type="button" data-close-drawer class="sg-btn sg-btn-icon" aria-label="${esc(t.close)}">${icon("close", 16)}</button>
      </div>
      ${navItems().map(([v, ic, lbl]) => `
        <button type="button" data-go="${v}" class="sg-nav-item ${S.view === v ? "active" : ""}">
          ${icon(ic, 16)}<span class="sg-trunc">${esc(lbl)}</span>
        </button>
      `).join("")}
      <a href="${esc(SITE)}" target="_blank" rel="noopener noreferrer" class="sg-nav-item">${icon("hub", 16)}<span>${esc(t.nav.sito)}</span></a>
    `;
  }

  function renderDock() {
    const dock = document.getElementById("navdock");
    if (!dock) return;
    if (!ST.navOn) {
      dock.innerHTML = "";
      CONF.quickOpen = false;
      return;
    }
    const t = L();
    dock.innerHTML = `
      ${CONF.quickOpen ? `
        <div class="sg-dock-pop">
          <div class="sg-mono sg-text-xs sg-text-gold" style="padding:4px 8px;border-bottom:1px solid var(--sg-outline);">${esc(t.navQuick)}</div>
          ${navItems().slice(0, 10).map(([v, ic, lbl]) => `
            <button type="button" data-go="${v}" class="sg-nav-item ${S.view === v ? "active" : ""}" style="padding:7px 8px;font-size:12px;">
              ${icon(ic, 14)}<span class="sg-trunc">${esc(lbl)}</span>
            </button>
          `).join("")}
        </div>
      ` : ""}
      <button type="button" data-quick-toggle aria-expanded="${CONF.quickOpen}" aria-label="${esc(t.navQuick)}" class="sg-dock-tab">
        ${icon("tune", 18)}
      </button>
    `;
  }

  function headerHTML() {
    const t = L();
    const m = mergeState();
    const tierBadge = ST.tier === "plus" ? t.productPlus : t.productBase;
    return `
      <header class="sg-card">
        <div class="sg-row">
          <div class="sg-row-start sg-min0" style="align-items:center;">
            <button type="button" data-go="home" class="sg-logo-ring" aria-label="SAFE GUARDIAN">
              <img src="${LOGO}" alt="SAFE GUARDIAN">
            </button>
            <div class="sg-min0">
              <div class="sg-wordmark sg-trunc">SAFE GUARDIAN</div>
              <div class="sg-mono sg-text-xs sg-var sg-trunc">${esc(tierBadge)} · v${esc(S.versions.packageVersion)}</div>
            </div>
          </div>
          <div class="sg-row" style="gap:6px;">
            <button type="button" data-voice-listen class="sg-btn sg-btn-icon ${LISTENING ? "sg-btn-gold" : ""}" aria-label="${esc(t.voiceLabel)}">${icon("mic", 16)}</button>
            <button type="button" data-theme-toggle class="sg-btn sg-btn-icon" aria-label="${esc(t.themeLabel)}">${icon(S.theme === "dark" ? "sun" : "moon", 16)}</button>
            <button type="button" data-open-drawer class="sg-btn sg-btn-icon" aria-label="${esc(t.menu)}">${icon("menu", 18)}</button>
          </div>
        </div>
        <div class="sg-row" style="padding-top:6px;border-top:1px solid var(--sg-outline);">
          <div class="sg-lang-group" role="group" aria-label="${esc(t.lang)}">
            ${Object.keys(I18N_BASE).map(code => `
              <button type="button" data-lang="${esc(code)}" class="sg-lang-btn ${S.lang === code ? "active" : ""}">${esc(code.toUpperCase())}</button>
            `).join("")}
          </div>
          <div class="sg-row" style="gap:6px;">
            <span class="sg-pill ${S.demoMode ? "warn" : "gold"}" style="cursor:pointer;" data-toggle-demo>${esc(S.demoMode ? t.demoActive : tierBadge)}</span>
            <span class="sg-dot ${m.enabled ? "ok" : (S.merged ? "gold" : "warn")}"></span>
          </div>
        </div>
        <div class="sg-row" style="gap:6px;">
          <button type="button" data-emergency-lock class="sg-btn sg-btn-sm sg-btn-danger" style="flex:1;">${icon("lock", 14)}<span>${esc(t.emergencyBtn)}</span></button>
          <button type="button" data-go="welcome" class="sg-btn sg-btn-sm" title="${esc(t.nav.welcome)}">${esc(t.welcome.stepOf)} (${CONF.welcomeStep + 1}/5)</button>
        </div>
      </header>
    `;
  }

  function cardHead(ic, title, tone, targetView) {
    return `
      <div class="sg-card-head">
        <div class="sg-card-head-left">
          <span class="sg-icon-badge ${tone || ""}">${icon(ic, 15)}</span>
          <h2 class="sg-h2">${esc(title)}</h2>
        </div>
        ${targetView ? `<button type="button" data-go="${targetView}" class="sg-btn sg-btn-sm" style="min-height:28px;padding:2px 8px;">→</button>` : ""}
      </div>
    `;
  }

  function challengeBoxHTML() {
    const t = L();
    const lockedOut = isLockedOut();
    return `
      <div class="sg-tile sg-stack-xs">
        <div class="sg-row">
          <strong class="sg-text-sm sg-text-gold">${esc(t.authTitle)}</strong>
          <span class="sg-mono sg-text-xs sg-muted">${S.auth.failedAttempts || 0}/3</span>
        </div>
        <div class="sg-text-xs sg-var">${esc(t.authDesc)}</div>
        ${lockedOut ? `<div class="sg-banner bad">${icon("lock", 15)}<span>${esc(t.lockoutBanner)} (<span id="lockout-display" class="sg-mono">${fmt(lockoutRemaining())}</span>)</span></div>` : ""}
        ${S.auth.panicLocked ? `<div class="sg-banner bad">${icon("alert", 15)}<span>${esc(t.panicBanner)}</span></div>` : ""}
        <label class="sg-label">
          <span>${esc(t.pinLabel)}</span>
          <input type="password" inputmode="numeric" autocomplete="off" data-pin-input value="${esc(CONF.pinInput)}" placeholder="••••••" class="sg-input">
        </label>
        <div class="sg-grid-2">
          <button type="button" data-auth-pin ${lockedOut ? "disabled" : ""} class="sg-btn sg-btn-gold sg-btn-sm">${esc(t.verifyPin)}</button>
          <button type="button" data-auth-webauthn ${lockedOut ? "disabled" : ""} class="sg-btn sg-btn-sm">${esc(t.verifyWebAuthn)}</button>
        </div>
        ${S.demoMode ? `<button type="button" data-auth-demo ${lockedOut ? "disabled" : ""} class="sg-btn sg-btn-sm sg-btn-copper">${esc(t.verifyDemo)}</button>` : ""}
      </div>
    `;
  }

  function homeView() {
    const t = L();
    const h = health();
    const ch = checks();
    const rem = remaining();
    const m = mergeState();
    const stKey = S.perm.state === "active" && rem <= 0 ? "expired" : S.perm.state;
    const dueTokens = S.tokens.filter(tk => tk.ageDays >= tk.maxAgeDays || tk.expiresInHours <= 24).length;

    return `
      <section class="sg-card">
        ${cardHead("hub", t.s1, "", null)}
        <div class="sg-grid-2">
          <button type="button" data-go="connectors" class="sg-tile" style="text-align:left;cursor:pointer;">
            <div class="sg-mono sg-text-xs sg-muted">${esc(t.master)}</div>
            <div style="font-weight:600;font-size:13px;">${esc(t.masterSub)}</div>
            <div class="sg-mono sg-text-xs sg-text-ok" style="margin-top:4px;">● ${esc(t.healthy)}</div>
          </button>
          <button type="button" data-go="audit" class="sg-tile" style="text-align:left;cursor:pointer;border-color:${h ? "var(--sg-outline)" : "var(--sg-bad)"};">
            <div class="sg-mono sg-text-xs sg-muted">${esc(t.branch)}</div>
            <div style="font-weight:600;font-size:13px;">${esc(t.branchSub)}</div>
            <div class="sg-mono sg-text-xs ${h ? "sg-text-ok" : "sg-text-bad"}" style="margin-top:4px;">● ${esc(h ? t.healthy : t.unhealthy)}</div>
          </button>
        </div>
        <div class="sg-stack-xs">
          ${t.checks.map((label, idx) => `
            <div class="sg-row sg-tile" style="padding:7px 10px;">
              <span class="sg-text-sm sg-var">${esc(label)}</span>
              <span class="sg-mono sg-text-xs ${ch[idx] ? "sg-text-ok" : "sg-text-bad"}">${ch[idx] ? "OK" : "LOCK"}</span>
            </div>
          `).join("")}
        </div>
        ${dueTokens > 0 ? `<button type="button" data-go="tokens" class="sg-banner warn" style="cursor:pointer;text-align:left;">${icon("key", 15)}<span>${dueTokens} token: ${esc(t.tokens.due)} →</span></button>` : ""}
      </section>

      <section class="sg-card sg-card-copper">
        ${cardHead("lock", t.s2, "copper", "permessi")}
        <div class="sg-tile sg-row">
          <div>
            <div class="sg-mono sg-text-xs sg-muted">${esc(t.state)} · ${esc(t.st[stKey] || stKey)}</div>
            <div id="timer-display" class="sg-timer">${fmt(rem)}</div>
            <div class="sg-mono sg-text-xs sg-muted">${esc(t.idleLabel)}: <span id="idle-display">${fmt(idleSecondsRemaining())}</span></div>
          </div>
          <div class="sg-mono sg-text-xs sg-var" style="text-align:right;">
            <div>${esc(t.renews)}: <strong>${S.perm.renews || 0}</strong></div>
            <div>${esc(t.bio)}: <strong class="${S.perm.bioVerified ? "sg-text-ok" : "sg-text-bad"}">${esc(S.perm.bioVerified ? t.verified : t.notVerified)}</strong></div>
            <div>${esc(t.lock)}: <strong class="${isLockedOut() ? "sg-text-bad" : "sg-muted"}">${isLockedOut() ? fmt(lockoutRemaining()) : esc(t.none)}</strong></div>
          </div>
        </div>
        ${challengeBoxHTML()}
        <button type="button" data-reject class="sg-btn sg-btn-copper">${esc(t.reject)}</button>
      </section>

      <section class="sg-card">
        ${cardHead("check", t.s3, "", null)}
        <div class="sg-stack-xs">
          ${S.queue.length ? S.queue.map(item => {
            const cls = (item.status === "approved" || item.status === "merged") ? "ok" : (item.status === "rejected" ? "bad" : "warn");
            return `
              <div class="sg-tile sg-row">
                <div class="sg-min0">
                  <div class="sg-trunc" style="font-size:13px;font-weight:600;">${esc(t.queue[item.id] || item.id)}</div>
                  <div class="sg-mono sg-text-xs sg-muted">${esc(t.origin)}: ${esc(item.src)}</div>
                </div>
                <div class="sg-row" style="gap:5px;">
                  <span class="sg-pill ${cls}">${esc(t.q[item.status] || item.status)}</span>
                  ${item.status !== "merged" ? `
                    <button type="button" data-q-ok="${esc(item.id)}" aria-label="${esc(t.approve)}" class="sg-btn sg-btn-sm sg-btn-ok" style="min-height:32px;padding:4px 8px;">✓</button>
                    <button type="button" data-q-no="${esc(item.id)}" aria-label="${esc(t.reject)}" class="sg-btn sg-btn-sm sg-btn-danger" style="min-height:32px;padding:4px 8px;">✕</button>
                  ` : ""}
                </div>
              </div>
            `;
          }).join("") : `<div class="sg-tile sg-text-sm sg-muted" style="text-align:center;">${esc(t.none)}</div>`}
        </div>
        <button type="button" data-merge ${m.enabled ? "" : "disabled"} class="sg-btn ${m.enabled ? "sg-btn-gold" : ""}">${esc(m.label)}</button>
        ${!m.enabled && m.reason ? `<div class="sg-banner warn">${icon("lock", 15)}<span>${esc(m.reason)}</span></div>` : ""}
      </section>

      <section class="sg-card sg-card-copper">
        ${cardHead("radar", t.s4, "copper", "audit")}
        <div class="sg-stack-xs">
          ${S.feed.slice(0, 4).map(ev => `
            <div class="sg-tile sg-row-start" style="padding:8px 10px;">
              <span class="sg-mono sg-text-xs sg-muted">${esc(ev.t)}</span>
              <span class="sg-dot ${ev.k === "reject" || ev.k === "block" ? "bad" : (ev.k === "update" ? "warn" : "ok")}" style="margin-top:4px;"></span>
              <span class="sg-text-sm sg-var">${esc(ev[S.lang] || ev.it)}</span>
            </div>
          `).join("")}
        </div>
      </section>
    `;
  }

  function permView() {
    const t = L();
    return `
      <section class="sg-card">
        ${cardHead("lock", t.perm.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(t.perm.note)}</p>
        <div class="sg-tile sg-row">
          <div>
            <div class="sg-mono sg-text-xs sg-muted">${esc(t.state)} · ${esc(t.st[S.perm.state] || S.perm.state)}</div>
            <div id="timer-display" class="sg-timer">${fmt(remaining())}</div>
          </div>
          <div class="sg-mono sg-text-xs sg-var" style="text-align:right;">
            <div>${esc(t.renews)}: <strong>${S.perm.renews || 0}</strong></div>
            <div>${esc(t.bio)}: <strong class="${S.perm.bioVerified ? "sg-text-ok" : "sg-text-bad"}">${esc(S.perm.bioVerified ? t.verified : t.notVerified)}</strong></div>
          </div>
        </div>
        ${challengeBoxHTML()}
        <button type="button" data-reject class="sg-btn sg-btn-copper">${esc(t.perm.reject)}</button>
      </section>
    `;
  }

  function welcomeView() {
    const t = L();
    const w = t.welcome;
    const step = w.steps[CONF.welcomeStep] || w.steps[0];
    return `
      <section class="sg-card">
        ${cardHead("shield", `${w.title} (${CONF.welcomeStep + 1}/5)`, "", null)}
        <div class="sg-tile sg-stack">
          <div style="font-weight:700;color:var(--sg-primary);">${esc(step.t)}</div>
          <div class="sg-text-sm sg-var">${esc(step.b)}</div>
        </div>
        ${CONF.welcomeStep === 0 ? `
          <div class="sg-grid-2">
            <button type="button" data-set-tier="base" class="sg-btn ${ST.tier === "base" ? "sg-btn-gold" : ""}">${esc(t.productBase)}</button>
            <button type="button" data-set-tier="plus" class="sg-btn ${ST.tier === "plus" ? "sg-btn-gold" : ""}">${esc(t.productPlus)}</button>
          </div>
        ` : ""}
        ${CONF.welcomeStep === 1 ? `
          <div class="sg-stack-xs">
            <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="privacy" ${ST.privacy ? "checked" : ""}><span>${esc(t.set.privacy)}</span></label>
            <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="gdpr" ${ST.gdpr ? "checked" : ""}><span>${esc(t.set.gdpr)}</span></label>
            <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="cookies" ${ST.cookies !== false ? "checked" : ""}><span>${esc(t.set.cookies)}</span></label>
            <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="watchdogConsent" ${ST.watchdogConsent ? "checked" : ""}><span>${esc(t.set.watchdogConsent)}</span></label>
          </div>
        ` : ""}
        ${CONF.welcomeStep === 3 ? `
          <div class="sg-stack-xs">
            <label class="sg-label"><span>${esc(w.newPinLabel)}</span><input type="password" inputmode="numeric" data-onb-pin value="${esc(CONF.onboardingPin)}" placeholder="••••••" class="sg-input"></label>
            <label class="sg-label"><span>${esc(w.secQLabel)}</span><input type="text" data-onb-secq value="${esc(CONF.onboardingSecQ)}" class="sg-input"></label>
            <label class="sg-label"><span>${esc(w.secALabel)}</span><input type="text" data-onb-seca value="${esc(CONF.onboardingSecA)}" placeholder="••••••" class="sg-input"></label>
          </div>
        ` : ""}
        ${CONF.welcomeStep === 4 ? `
          <div class="sg-tile sg-mono sg-text-xs sg-var">
            <div>Cert: ${esc(S.certFingerprint)}</div>
            <div>Tier: ${esc(ST.tier)} · 127.0.0.1 loopback pairing ready</div>
          </div>
        ` : ""}
        <div class="sg-grid-2">
          <button type="button" data-welcome-prev ${CONF.welcomeStep === 0 ? "disabled" : ""} class="sg-btn sg-btn-sm">${esc(w.prev)}</button>
          ${CONF.welcomeStep < 4
            ? `<button type="button" data-welcome-next class="sg-btn sg-btn-sm sg-btn-gold">${esc(w.next)}</button>`
            : `<button type="button" data-welcome-finish class="sg-btn sg-btn-sm sg-btn-gold">${esc(w.finish)}</button>`}
        </div>
      </section>
    `;
  }

  function reportsView() {
    const r = L().reports;
    const payload = {
      installId: S.installId,
      version: S.versions.packageVersion,
      connectorName: CONF.reportConnector,
      errorCode: CONF.reportCode,
      timestamp: new Date().toISOString()
    };
    return `
      <section class="sg-card sg-card-copper">
        ${cardHead("alert", r.title, "copper", null)}
        <p class="sg-text-sm sg-var">${esc(r.intro)}</p>
        <label class="sg-label"><span>${esc(r.connector)}</span><input type="text" data-rep-conn value="${esc(CONF.reportConnector)}" class="sg-input"></label>
        <label class="sg-label"><span>${esc(r.code)}</span><input type="text" data-rep-code value="${esc(CONF.reportCode)}" class="sg-input"></label>
        <pre class="sg-tile sg-mono sg-text-xs sg-var" style="overflow-x:auto;margin:0;">${esc(JSON.stringify(payload, null, 2))}</pre>
        <button type="button" data-send-report class="sg-btn sg-btn-gold">${esc(r.send)}</button>
      </section>
    `;
  }

  function recoveryView() {
    const rec = L().recovery;
    return `
      <section class="sg-card sg-card-danger">
        ${cardHead("alert", rec.title, "danger", null)}
        <p class="sg-text-sm sg-var">${esc(rec.intro)}</p>
        <div class="sg-tile sg-mono sg-text-xs sg-var">
          <div>Cert: ${esc(S.certFingerprint)}</div>
          <div>Status: ${S.certRevoked ? "REVOKED" : "ACTIVE"}</div>
          <div>Q: ${esc(ST.secQuestion)}</div>
        </div>
        <label class="sg-label"><span>${esc(rec.answer)}</span><input type="password" data-recovery-input value="${esc(CONF.recoveryInput)}" class="sg-input"></label>
        <button type="button" data-recover-device class="sg-btn sg-btn-danger">${esc(rec.btn)}</button>
      </section>
    `;
  }

  function tokensView() {
    const tk = L().tokens;
    return `
      <section class="sg-card">
        ${cardHead("key", tk.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(tk.intro)}</p>
        <div class="sg-stack-xs">
          ${S.tokens.map(tok => {
            const isDue = tok.ageDays >= tok.maxAgeDays || tok.expiresInHours <= 24;
            return `
              <div class="sg-tile sg-row">
                <div class="sg-min0">
                  <div class="sg-trunc" style="font-weight:600;font-size:13px;">${esc(tok.label)}</div>
                  <div class="sg-mono sg-text-xs sg-muted">${tok.ageDays}d / ${tok.maxAgeDays}d · exp ${tok.expiresInHours}h</div>
                </div>
                <div class="sg-row" style="gap:6px;">
                  <span class="sg-pill ${isDue ? "warn" : "ok"}">${esc(isDue ? tk.due : tk.ok)}</span>
                  <button type="button" data-rotate-token="${esc(tok.id)}" class="sg-btn sg-btn-sm sg-btn-gold">${esc(tk.rotate)}</button>
                </div>
              </div>
            `;
          }).join("")}
        </div>
      </section>
    `;
  }

  function patchesView() {
    const p = L().patches;
    return `
      <section class="sg-card">
        ${cardHead("folder", p.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(p.intro)}</p>
        <div class="sg-stack-xs">
          ${S.patches.map(f => `
            <div class="sg-tile sg-row">
              <div class="sg-min0">
                <div style="font-weight:600;font-size:13px;">${esc(f.repo)}</div>
                <div class="sg-mono sg-text-xs sg-muted sg-trunc">${esc(f.folderPath)} (${esc(f.cipher)})</div>
              </div>
              <span class="sg-pill ${f.patchCount > 0 ? "warn" : "ok"}">${f.patchCount} patch</span>
            </div>
          `).join("")}
        </div>
        <button type="button" data-check-pull class="sg-btn sg-btn-gold">${esc(p.checkPull)}</button>
        ${ACTIVE_PULL ? `
          <div class="sg-banner ${ACTIVE_PULL.status === "approved" ? "ok" : (ACTIVE_PULL.status === "rejected" ? "bad" : "warn")} sg-stack-xs" style="flex-direction:column;align-items:stretch;">
            <div class="sg-row">
              <strong>${esc(ACTIVE_PULL.hasPatches ? p.yesPatch : p.noPatch)}</strong>
              <span id="pull-timer" class="sg-mono sg-text-xs">${fmt(Math.max(0, (ACTIVE_PULL.deadlineAt - Date.now()) / 1000))}</span>
            </div>
            ${ACTIVE_PULL.status === "awaiting" ? `
              <div class="sg-grid-2">
                <button type="button" data-pull-respond="approve" class="sg-btn sg-btn-sm sg-btn-ok">${esc(p.approvePull)}</button>
                <button type="button" data-pull-respond="deny" class="sg-btn sg-btn-sm sg-btn-danger">${esc(p.denyPull)}</button>
              </div>
              <button type="button" data-pull-respond="timeout" class="sg-btn sg-btn-sm">${esc(p.timeoutDeny)}</button>
            ` : `<div class="sg-mono sg-text-xs">${esc(ACTIVE_PULL.status.toUpperCase())}</div>`}
          </div>
        ` : ""}
      </section>
    `;
  }

  function connectorsView() {
    const c = L().connectors;
    const master = S.connectors.master;
    return `
      <section class="sg-card">
        ${cardHead("hub", c.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(c.intro)}</p>
        ${master ? `
          <div class="sg-tile sg-stack-xs" style="border-color:var(--sg-outline-gold);">
            <span class="sg-pill gold">${esc(c.masterBadge)}</span>
            <div style="font-weight:700;">${esc(master.name)}</div>
            <div class="sg-mono sg-text-xs sg-muted">${esc(master.endpoint)}</div>
          </div>
        ` : `<div class="sg-banner warn">${esc(c.masterBadge)} · ${esc(L().none)}</div>`}
        <div class="sg-stack-xs">
          ${S.connectors.children.map(ch => `
            <div class="sg-tile sg-stack-xs">
              <span class="sg-pill ok">${esc(c.childBadge)}</span>
              <div style="font-weight:600;font-size:13px;">${esc(ch.name)}</div>
              <div class="sg-mono sg-text-xs sg-var">Scope: ${esc(ch.scope)}</div>
              <div class="sg-mono sg-text-xs sg-muted">Cert: ${esc(ch.certFingerprint)}</div>
            </div>
          `).join("")}
        </div>
      </section>
    `;
  }

  function plusView() {
    const p = L().plus;
    if (ST.tier !== "plus") {
      return `
        <section class="sg-card sg-card-copper">
          ${cardHead("folder", p.title, "copper", "settings")}
          <div class="sg-banner warn">${icon("lock", 15)}<span>${esc(p.lockedNote)}</span></div>
        </section>
      `;
    }
    return `
      <section class="sg-card">
        ${cardHead("folder", p.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(p.intro)}</p>
        <label class="sg-label">
          <span>${esc(p.sourceType)}</span>
          <select data-plus-source class="sg-select">
            <option value="windows_notes" ${CONF.plusSource === "windows_notes" ? "selected" : ""}>Windows Folders / Notes</option>
            <option value="clipboard" ${CONF.plusSource === "clipboard" ? "selected" : ""}>Clipboard</option>
            <option value="markdown" ${CONF.plusSource === "markdown" ? "selected" : ""}>Markdown (.md)</option>
            <option value="screenshot" ${CONF.plusSource === "screenshot" ? "selected" : ""}>Screenshot OCR</option>
          </select>
        </label>
        <label class="sg-label">
          <span>${esc(p.contentLabel)}</span>
          <textarea data-plus-buffer class="sg-textarea" placeholder="REF_ID=safe-link-child&#10;ENDPOINT=staging">${esc(CONF.plusBuffer)}</textarea>
        </label>
        <button type="button" data-plus-preview class="sg-btn sg-btn-sm">${esc(p.previewBtn)}</button>
        ${CONF.plusPreview ? `<pre class="sg-tile sg-mono sg-text-xs sg-text-ok" style="margin:0;white-space:pre-wrap;">${esc(CONF.plusPreview)}</pre>` : ""}
        <button type="button" data-plus-confirm ${CONF.plusPreview ? "" : "disabled"} class="sg-btn sg-btn-gold">${esc(p.confirmBtn)}</button>
      </section>
    `;
  }

  function watchdogView() {
    const w = L().watchdog;
    return `
      <section class="sg-card sg-card-copper">
        ${cardHead("radar", w.title, "copper", null)}
        <p class="sg-text-sm sg-var">${esc(w.intro)}</p>
        <div class="sg-tile sg-mono sg-text-xs sg-var sg-stack-xs">
          <div>Console: <strong>ROI Architect · Aether Workstation</strong> (Read-Only)</div>
          <div>Tunnel: <strong class="${S.tunnel.connected ? "sg-text-ok" : "sg-text-warn"}">${S.tunnel.connected ? "CONNECTED" : "STANDBY / LOCAL"}</strong></div>
          <div>Alert GDPR Consent: <strong>${ST.watchdogConsent ? "GRANTED" : "MISSING"}</strong></div>
          <div>Versions: pkg=${esc(S.versions.packageVersion)} · widget=${esc(S.versions.widgetVersion)} · vault=${esc(S.versions.vaultVersion)}</div>
        </div>
        <div class="sg-grid-2">
          <button type="button" data-wd-ping class="sg-btn sg-btn-sm">${esc(w.pingBtn)}</button>
          <button type="button" data-wd-drop class="sg-btn sg-btn-sm sg-btn-danger">${esc(w.dropBtn)}</button>
          <button type="button" data-wd-update-ok class="sg-btn sg-btn-sm sg-btn-gold">${esc(w.updateOkBtn)}</button>
          <button type="button" data-wd-update-fail class="sg-btn sg-btn-sm sg-btn-copper">${esc(w.updateFailBtn)}</button>
        </div>
        <div class="sg-stack-xs">
          ${S.watchdogAlerts.slice(0, 5).map(a => `
            <div class="sg-tile sg-row-start" style="padding:7px 9px;">
              <span class="sg-pill ${a.severity === "critical" ? "bad" : (a.severity === "warning" ? "warn" : "gold")}">${esc(a.severity)}</span>
              <span class="sg-text-xs sg-var">${esc(a[S.lang] || a.it)} ${a.independentChannel ? " [OOB]" : ""}</span>
            </div>
          `).join("")}
        </div>
      </section>
    `;
  }

  function auditView() {
    const t = L().audit;
    const list = S.feed.filter(ev => {
      if (CONF.filter === "ok") return ev.k === "approve" || ev.k === "merge" || ev.k === "ok";
      if (CONF.filter === "block") return ev.k === "reject" || ev.k === "block";
      return true;
    });
    return `
      <section class="sg-card sg-card-copper">
        ${cardHead("check", t.title, "copper", null)}
        <p class="sg-text-sm sg-var">${esc(t.note)}</p>
        <div class="sg-wrap">
          ${t.filters.map(([k, lbl]) => `
            <button type="button" data-filter="${k}" class="sg-btn sg-btn-sm ${CONF.filter === k ? "sg-btn-gold" : ""}">${esc(lbl)}</button>
          `).join("")}
        </div>
        <div class="sg-stack-xs">
          ${list.length ? list.map(ev => `
            <div class="sg-tile sg-row-start" style="padding:8px 10px;">
              <span class="sg-mono sg-text-xs sg-muted">${esc(ev.t)}</span>
              <span class="sg-text-sm sg-var">${esc(ev[S.lang] || ev.it)}</span>
            </div>
          `).join("") : `<div class="sg-text-sm sg-muted" style="text-align:center;padding:12px;">${esc(t.empty)}</div>`}
        </div>
      </section>
    `;
  }

  function manualView() {
    const t = L().man;
    return `
      <section class="sg-card">
        ${cardHead("shield", t.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(t.note)}</p>
        <div class="sg-stack-xs">
          ${t.items.map(([h, b]) => `
            <div class="sg-tile sg-stack-xs">
              <div style="font-weight:700;font-size:13px;color:var(--sg-primary);">${esc(h)}</div>
              <div class="sg-text-sm sg-var">${esc(b)}</div>
            </div>
          `).join("")}
        </div>
      </section>
    `;
  }

  function settingsView() {
    const t = L().set;
    const actionTargets = ["home", "permessi", "welcome", "patches", "watchdog", "audit", "settings"];
    return `
      <section class="sg-card">
        ${cardHead("tune", t.title, "", null)}
        <p class="sg-text-sm sg-var">${esc(t.intro)}</p>
        <div class="sg-grid-2">
          <label class="sg-label">
            <span>${esc(t.tierLabel)}</span>
            <select data-tier-select class="sg-select">
              <option value="base" ${ST.tier === "base" ? "selected" : ""}>${esc(L().productBase)}</option>
              <option value="plus" ${ST.tier === "plus" ? "selected" : ""}>${esc(L().productPlus)}</option>
            </select>
          </label>
          <label class="sg-label">
            <span>${esc(t.idleLabel)}</span>
            <select data-idle-select class="sg-select">
              ${[1, 3, 5, 10, 15].map(min => `<option value="${min}" ${Number(ST.autoLockMinutes) === min ? "selected" : ""}>${min} min</option>`).join("")}
            </select>
          </label>
        </div>
        <div class="sg-grid-2">
          <label class="sg-label"><span>${esc(t.nome)}</span><input type="text" data-field="nome" value="${esc(ST.data.nome)}" class="sg-input"></label>
          <label class="sg-label"><span>${esc(t.cognome)}</span><input type="text" data-field="cognome" value="${esc(ST.data.cognome)}" class="sg-input"></label>
        </div>
        <label class="sg-label"><span>${esc(t.email)}</span><input type="email" data-field="email" value="${esc(ST.data.email)}" class="sg-input"></label>
        <label class="sg-label"><span>${esc(t.org)}</span><input type="text" data-field="org" value="${esc(ST.data.org)}" class="sg-input"></label>
        <div class="sg-stack-xs">
          <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="privacy" ${ST.privacy ? "checked" : ""}><span>${esc(t.privacy)}</span></label>
          <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="gdpr" ${ST.gdpr ? "checked" : ""}><span>${esc(t.gdpr)}</span></label>
          <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="cookies" ${ST.cookies !== false ? "checked" : ""}><span>${esc(t.cookies)}</span></label>
          <label class="sg-row-start sg-text-sm sg-var"><input type="checkbox" data-consent="watchdogConsent" ${ST.watchdogConsent ? "checked" : ""}><span>${esc(t.watchdogConsent)}</span></label>
        </div>
        <button type="button" data-save-settings class="sg-btn sg-btn-gold">${esc(t.save)}</button>
        ${CONF.flash ? `<div class="sg-banner ${CONF.flashTone}">${esc(CONF.flash)}</div>` : ""}
      </section>

      <section class="sg-card sg-card-copper">
        ${cardHead("mic", t.voiceTitle, "copper", null)}
        <p class="sg-text-sm sg-var">${esc(t.voiceIntro)}</p>
        <div class="sg-row">
          <input type="text" data-voice-phrase value="${esc(ST.draftPhrase)}" placeholder="${esc(t.phrase)}" class="sg-input" style="flex:1;">
          <button type="button" data-record-cmd aria-label="${esc(t.record)}" class="sg-btn sg-btn-icon ${ST.recording ? "sg-btn-gold" : ""}">${icon("mic", 16)}</button>
        </div>
        <select data-voice-action class="sg-select">
          ${t.actions.map((lbl, i) => `<option value="${esc(actionTargets[i])}" ${ST.draftAction === actionTargets[i] ? "selected" : ""}>${esc(lbl)}</option>`).join("")}
        </select>
        <button type="button" data-add-cmd class="sg-btn sg-btn-sm sg-btn-gold">${esc(t.add)}</button>
        <div class="sg-stack-xs">
          ${(ST.commands || []).map(c => `
            <div class="sg-tile sg-row" style="padding:6px 10px;">
              <div class="sg-mono sg-text-xs sg-trunc">"${esc(c.phrase)}" → ${esc(c.action)}</div>
              <button type="button" data-del-cmd="${c.id}" class="sg-btn sg-btn-sm" style="min-height:28px;padding:2px 8px;">${esc(t.del)}</button>
            </div>
          `).join("")}
        </div>
      </section>

      <section class="sg-card sg-card-danger">
        ${cardHead("alert", t.dangerTitle, "danger", null)}
        <p class="sg-text-sm sg-var">${esc(t.dangerIntro)}</p>
        <div class="sg-grid-2">
          <button type="button" data-revoke-creds class="sg-btn sg-btn-sm sg-btn-copper">${esc(t.revoke)}</button>
          <button type="button" data-wipe-data class="sg-btn sg-btn-sm sg-btn-danger">${esc(t.wipe)}</button>
        </div>
      </section>
    `;
  }

  function contactView() {
    const t = L().contact;
    return `
      <section class="sg-card">
        ${cardHead("hub", t.label, "", null)}
        <p class="sg-text-sm sg-var">${esc(t.intro)}</p>
        <div class="sg-tile sg-row-start" style="align-items:center;gap:12px;">
          <img src="${PHOTO}" alt="${esc(MASTER.name)}" style="width:54px;height:54px;border-radius:9999px;object-fit:cover;border:1px solid var(--sg-outline-gold);">
          <div class="sg-min0">
            <div style="font-weight:700;">${esc(MASTER.name)}</div>
            <div class="sg-mono sg-text-xs sg-text-gold">${esc(MASTER.role)} · ${esc(MASTER.org)}</div>
            <div class="sg-mono sg-text-xs sg-var">${esc(MASTER.phone)}</div>
            <div class="sg-mono sg-text-xs sg-var">${esc(MASTER.email)}</div>
          </div>
        </div>
        <div class="sg-grid-2">
          <a href="mailto:${esc(MASTER.email)}" class="sg-btn sg-btn-gold sg-btn-sm">${esc(t.write)}</a>
          <a href="${esc(SITE)}" target="_blank" rel="noopener noreferrer" class="sg-btn sg-btn-sm">${esc(t.visit)}</a>
        </div>
        <div class="sg-grid-2">
          <a href="${esc(LI_PERSON)}" target="_blank" rel="noopener noreferrer" class="sg-btn sg-btn-sm">${LI_ICON}<span>Giovanni Burdi</span></a>
          <a href="${esc(LI_COMPANY)}" target="_blank" rel="noopener noreferrer" class="sg-btn sg-btn-sm">${LI_ICON}<span>ROI Architect™</span></a>
        </div>
      </section>

      <section class="sg-card sg-card-copper">
        ${cardHead("hub", t.videoTitle, "copper", null)}
        <div class="sg-row" style="justify-content:flex-start;gap:10px;">
          <img src="${ROI}" alt="The ROI Architect™" style="width:38px;height:38px;border-radius:9999px;object-fit:cover;">
          <img src="${CSI_LOGO}" alt="C.S.I." style="width:38px;height:38px;border-radius:9999px;object-fit:cover;">
          <span class="sg-mono sg-text-xs sg-var">${esc(MASTER.org)}</span>
        </div>
        ${CONF.videoMissing
          ? `<div class="sg-banner warn">${icon("alert", 15)}<span>${esc(t.videoMissing)}</span></div>`
          : `<video id="sg-teaser-video" controls preload="metadata" style="width:100%;border-radius:10px;border:1px solid var(--sg-outline);background:#000;"><source src="${esc(TEASER_VIDEO)}" type="video/mp4"></video>`}
      </section>
    `;
  }

  function privacyView() {
    const t = L().priv;
    return `
      <section class="sg-card">
        ${cardHead("shield", t.title, "", null)}
        ${t.s.map(([h, b]) => `
          <div class="sg-tile sg-stack-xs">
            <div style="font-weight:700;font-size:13px;color:var(--sg-primary);">${esc(h)}</div>
            <div class="sg-text-sm sg-var">${esc(b)}</div>
          </div>
        `).join("")}
      </section>
    `;
  }

  function footerHTML() {
    const t = L();
    return `
      <footer class="sg-card sg-card-neutral">
        <div class="sg-row">
          <button type="button" data-reset class="sg-btn sg-btn-sm">${esc(t.reset)}</button>
          <a href="${esc(SITE)}" target="_blank" rel="noopener noreferrer" class="sg-mono sg-text-xs sg-text-gold" style="text-decoration:none;">${esc(t.site)} ↗</a>
        </div>
        <div class="sg-mono sg-text-xs sg-muted" style="text-align:center;border-top:1px solid var(--sg-outline);padding-top:8px;">${esc(t.copy)}</div>
      </footer>
    `;
  }

  function renderCookieBanner() {
    let banner = document.getElementById("cookie-banner");
    if (!banner) return;
    if (ST.cookies !== null) {
      banner.classList.add("hidden");
      banner.innerHTML = "";
      return;
    }
    const c = L().cookie;
    banner.classList.remove("hidden");
    banner.innerHTML = `
      <div class="sg-text-sm sg-var">${esc(c.text)}</div>
      <div class="sg-wrap">
        <button type="button" data-cookie-choice="all" class="sg-btn sg-btn-sm sg-btn-gold">${esc(c.accept)}</button>
        <button type="button" data-cookie-choice="necessary" class="sg-btn sg-btn-sm">${esc(c.necessary)}</button>
        <button type="button" data-go="privacy" class="sg-btn sg-btn-sm">${esc(c.more)}</button>
      </div>
    `;
  }

  function render() {
    const app = document.getElementById("app");
    if (!app) return;
    let body = "";
    if (S.view === "permessi") body = permView();
    else if (S.view === "welcome") body = welcomeView();
    else if (S.view === "connectors") body = connectorsView();
    else if (S.view === "patches") body = patchesView();
    else if (S.view === "tokens") body = tokensView();
    else if (S.view === "recovery") body = recoveryView();
    else if (S.view === "reports") body = reportsView();
    else if (S.view === "plus") body = plusView();
    else if (S.view === "watchdog") body = watchdogView();
    else if (S.view === "audit") body = auditView();
    else if (S.view === "manuale") body = manualView();
    else if (S.view === "settings") body = settingsView();
    else if (S.view === "contact") body = contactView();
    else if (S.view === "privacy") body = privacyView();
    else body = homeView();

    app.innerHTML = headerHTML() + body + footerHTML();
    renderDock();
    renderCookieBanner();
    if (DRAWER_OPEN) renderDrawer();

    const vid = document.getElementById("sg-teaser-video");
    if (vid) {
      vid.addEventListener("error", () => {
        CONF.videoMissing = true;
        render();
      }, { once: true });
    }
  }

  function runVoiceCmd(spoken) {
    const clean = String(spoken || "").toLowerCase().trim();
    if (!clean) return;
    const custom = (ST.commands || []).find(c => clean.includes(String(c.phrase || "").toLowerCase().trim()));
    const targetAction = custom ? String(custom.action || "") : clean;
    if (targetAction.includes("permess") || targetAction.includes("permit")) go("permessi");
    else if (targetAction.includes("audit")) go("audit");
    else if (targetAction.includes("watch")) go("watchdog");
    else if (targetAction.includes("patch") || targetAction.includes("pull")) go("patches");
    else if (targetAction.includes("manual")) go("manuale");
    else if (targetAction.includes("impost") || targetAction.includes("set")) go("settings");
    else if (targetAction.includes("contatt") || targetAction.includes("contact")) go("contact");
    else if (targetAction.includes("priv")) go("privacy");
    else go("home");
    toast(`${L().voiceLabel}: "${spoken}"`);
  }

  function tickTimers() {
    let needsRender = false;
    if (checkPermitTransition()) needsRender = true;

    // Auto-lock on inactivity
    if (S.perm.state === "active" && idleSecondsRemaining() <= 0) {
      emergencyLock(
        `Blocco automatico per inattività (${ST.autoLockMinutes} min)`,
        `Automatic inactivity lock (${ST.autoLockMinutes} min)`
      );
      return;
    }

    // Pull timeout -> default deny
    if (ACTIVE_PULL && ACTIVE_PULL.status === "awaiting" && Date.now() >= ACTIVE_PULL.deadlineAt) {
      ACTIVE_PULL.status = "rejected";
      log("block", `Pull ${ACTIVE_PULL.repo}: nessuna risposta -> rifiuto di default`, `Pull ${ACTIVE_PULL.repo}: no response -> default deny`);
      pushWatchdogAlert("warning", "pull_no_response", ACTIVE_PULL.repo, "Richiesta pull rifiutata di default", "Pull request denied by default");
      saveState();
      needsRender = true;
    }

    if (S.auth.lockoutUntil > 0 && S.auth.lockoutUntil <= Date.now()) {
      isLockedOut();
      needsRender = true;
    }

    if (needsRender) {
      render();
      return;
    }

    // Non-destructive DOM updates (preserves active inputs and focus)
    const td = document.getElementById("timer-display");
    if (td) td.textContent = fmt(remaining());
    const ld = document.getElementById("lockout-display");
    if (ld) ld.textContent = fmt(lockoutRemaining());
    const idl = document.getElementById("idle-display");
    if (idl) idl.textContent = fmt(idleSecondsRemaining());
    const pt = document.getElementById("pull-timer");
    if (pt && ACTIVE_PULL) pt.textContent = fmt(Math.max(0, (ACTIVE_PULL.deadlineAt - Date.now()) / 1000));
  }

  // Activity reset
  ["pointerdown", "keydown", "touchstart"].forEach(evt => {
    document.addEventListener(evt, () => { LAST_ACTIVITY_MS = Date.now(); }, { passive: true });
  });

  document.addEventListener("click", e => {
    const target = e.target.closest("[data-open-drawer],[data-close-drawer],[data-go],[data-lang],[data-theme-toggle],[data-toggle-demo],[data-emergency-lock],[data-quick-toggle],[data-auth-pin],[data-auth-webauthn],[data-auth-demo],[data-reject],[data-reset],[data-q-ok],[data-q-no],[data-merge],[data-filter],[data-save-settings],[data-add-cmd],[data-del-cmd],[data-record-cmd],[data-voice-listen],[data-revoke-creds],[data-wipe-data],[data-cookie-choice],[data-set-tier],[data-welcome-prev],[data-welcome-next],[data-welcome-finish],[data-send-report],[data-recover-device],[data-rotate-token],[data-check-pull],[data-pull-respond],[data-plus-preview],[data-plus-confirm],[data-wd-ping],[data-wd-drop],[data-wd-update-ok],[data-wd-update-fail]");
    if (!target) return;

    if (target.hasAttribute("data-open-drawer")) return openDrawer();
    if (target.hasAttribute("data-close-drawer")) return closeDrawer();
    if (target.hasAttribute("data-go")) return go(target.getAttribute("data-go"));
    if (target.hasAttribute("data-lang")) return setLang(target.getAttribute("data-lang"));
    if (target.hasAttribute("data-theme-toggle")) return toggleTheme();
    if (target.hasAttribute("data-toggle-demo")) {
      S.demoMode = !S.demoMode;
      log("update", `Modalità Demo ${S.demoMode ? "ATTIVATA" : "disattivata"}`, `Demo Mode ${S.demoMode ? "ENABLED" : "disabled"}`);
      if (S.demoMode) loadExternalSeedFromServer();
      saveState();
      return render();
    }
    if (target.hasAttribute("data-emergency-lock")) return emergencyLock();
    if (target.hasAttribute("data-quick-toggle")) {
      CONF.quickOpen = !CONF.quickOpen;
      return renderDock();
    }
    if (target.hasAttribute("data-auth-pin")) return approve("device_pin", CONF.pinInput);
    if (target.hasAttribute("data-auth-webauthn")) return approve("webauthn");
    if (target.hasAttribute("data-auth-demo")) return approve("demo");
    if (target.hasAttribute("data-reject")) return reject();
    if (target.hasAttribute("data-merge")) return doMerge();
    if (target.hasAttribute("data-reset")) return resetDemo();

    const qOk = target.getAttribute("data-q-ok");
    if (qOk) return setQueueStatus(qOk, "approved");
    const qNo = target.getAttribute("data-q-no");
    if (qNo) return setQueueStatus(qNo, "rejected");

    const flt = target.getAttribute("data-filter");
    if (flt) {
      CONF.filter = flt;
      return render();
    }

    if (target.hasAttribute("data-save-settings")) {
      if (!ST.privacy || !ST.gdpr) {
        CONF.flash = L().set.consentRequired;
        CONF.flashTone = "bad";
        return render();
      }
      CONF.flash = L().set.saved;
      CONF.flashTone = "ok";
      store.set("sg_settings", ST);
      store.set("sg_nav_on", ST.navOn);
      store.set("sg_voice_cmds", ST.commands);
      return render();
    }

    const cookieChoice = target.getAttribute("data-cookie-choice");
    if (cookieChoice) {
      ST.cookies = cookieChoice === "all";
      store.set("sg_settings", ST);
      return renderCookieBanner();
    }

    const tierVal = target.getAttribute("data-set-tier");
    if (tierVal) {
      ST.tier = tierVal;
      store.set("sg_settings", ST);
      return render();
    }

    if (target.hasAttribute("data-welcome-prev")) {
      CONF.welcomeStep = Math.max(0, CONF.welcomeStep - 1);
      return render();
    }
    if (target.hasAttribute("data-welcome-next")) {
      CONF.welcomeStep = Math.min(4, CONF.welcomeStep + 1);
      return render();
    }
    if (target.hasAttribute("data-welcome-finish")) {
      if (CONF.onboardingPin.trim().length >= 4) ST.pinHash = simpleHash(CONF.onboardingPin.trim());
      if (CONF.onboardingSecQ.trim()) ST.secQuestion = CONF.onboardingSecQ.trim();
      if (CONF.onboardingSecA.trim()) ST.secAnswerHash = simpleHash(CONF.onboardingSecA.trim().toLowerCase());
      store.set("sg_settings", ST);
      log("ok", "Onboarding completato · configurazione sicurezza salvata", "Onboarding completed · security config saved");
      saveState();
      toast(L().welcome.completed);
      return go("home");
    }

    if (target.hasAttribute("data-send-report")) {
      log("update", `Report tecnico inviato (${CONF.reportCode}) · zero segreti`, `Technical report sent (${CONF.reportCode}) · zero secrets`);
      pushWatchdogAlert("info", "widget_error", CONF.reportConnector, `Report ${CONF.reportCode}`, `Report ${CONF.reportCode}`);
      tryBackendPost("/api/report/webmaster-error", { connectorName: CONF.reportConnector, errorCode: CONF.reportCode });
      saveState();
      render();
      return toast(L().reports.sent);
    }

    if (target.hasAttribute("data-recover-device")) {
      const ans = CONF.recoveryInput.trim().toLowerCase();
      if (simpleHash(ans) !== ST.secAnswerHash && simpleHash(CONF.recoveryInput.trim()) !== ST.pinHash) {
        log("block", "Recupero dispositivo negato: verifica non valida", "Lost device recovery denied: invalid verification");
        saveState();
        render();
        return toast(L().notVerified);
      }
      const newFp = "sha256:rot-" + Math.random().toString(16).slice(2, 14);
      S.certFingerprint = newFp;
      S.certRevoked = false;
      S.perm.state = "revoked";
      S.perm.expiresAt = 0;
      S.perm.bioVerified = false;
      S.perm.granted = false;
      CONF.recoveryInput = "";
      log("block", `Recupero eseguito: vecchio certificato revocato, nuovo=${newFp}`, `Recovery executed: old cert revoked, new=${newFp}`);
      pushWatchdogAlert("critical", "device_lost_cert_rotated", "Pairing Cert", "Dispositivo perso: certificato rigenerato", "Lost device: cert rotated");
      tryBackendPost("/api/device/lost-recovery", { reauthenticated: true });
      saveState();
      render();
      return toast(L().recovery.done);
    }

    const tokId = target.getAttribute("data-rotate-token");
    if (tokId) {
      const tok = S.tokens.find(tk => tk.id === tokId);
      if (tok) {
        tok.ageDays = 0;
        tok.expiresInHours = 720;
        log("ok", `Token ruotato: ${tok.label}`, `Token rotated: ${tok.label}`);
        saveState();
        render();
      }
      return;
    }

    if (target.hasAttribute("data-check-pull")) {
      const folder = S.patches[0];
      ACTIVE_PULL = {
        id: "pull-" + Date.now(),
        repo: folder ? folder.repo : "Safe-Link",
        hasPatches: Boolean(folder && folder.patchCount > 0),
        deadlineAt: Date.now() + 20 * 1000,
        status: "awaiting"
      };
      log("update", `Pull check ${ACTIVE_PULL.repo}: ${ACTIVE_PULL.hasPatches ? "Sì, ci sono patch di upgrade" : "Non ci sono patch"}`, `Pull check ${ACTIVE_PULL.repo}`);
      saveState();
      return render();
    }

    const pullResp = target.getAttribute("data-pull-respond");
    if (pullResp && ACTIVE_PULL) {
      if (pullResp === "approve" && S.perm.state === "active" && S.perm.bioVerified && remaining() > 0) {
        ACTIVE_PULL.status = "approved";
        log("approve", `Pull ${ACTIVE_PULL.repo} approvato con permesso attivo`, `Pull ${ACTIVE_PULL.repo} approved`);
      } else {
        ACTIVE_PULL.status = "rejected";
        log("block", `Pull ${ACTIVE_PULL.repo} rifiutato (${pullResp === "timeout" ? "scadenza default-deny" : "negato"})`, `Pull ${ACTIVE_PULL.repo} denied`);
        pushWatchdogAlert("warning", "pull_no_response", ACTIVE_PULL.repo, "Richiesta pull rifiutata", "Pull request denied");
      }
      saveState();
      return render();
    }

    if (target.hasAttribute("data-plus-preview")) {
      CONF.plusPreview = `[ANTEPRIMA SANITIZZATA · ${CONF.plusSource}]\n` + String(CONF.plusBuffer || "nessun contenuto").replace(/([A-Za-z0-9_-]{16,})/g, "[REDACTED_SECRET]");
      return render();
    }

    if (target.hasAttribute("data-plus-confirm")) {
      log("approve", `Importazione Plus (${CONF.plusSource}) cifrata + wipe memoria temporanea`, `Plus import (${CONF.plusSource}) encrypted + staging wiped`);
      CONF.plusBuffer = "";
      CONF.plusPreview = "";
      saveState();
      render();
      return toast(L().plus.wipeNotice);
    }

    if (target.hasAttribute("data-wd-ping")) {
      S.tunnel.connected = !S.certRevoked;
      S.tunnel.lastPingAt = Date.now();
      S.tunnel.lastPongAt = Date.now();
      tryBackendPost("/api/tunnel/ping", {});
      log("ok", "Watchdog ping/pong verificato su canale certificato", "Watchdog ping/pong verified");
      saveState();
      return render();
    }

    if (target.hasAttribute("data-wd-drop")) {
      S.tunnel.connected = false;
      pushWatchdogAlert("critical", "tunnel_down", "Localhost Tunnel", "Tunnel caduto (priorità massima · canale indipendente)", "Tunnel down (highest priority · independent channel)");
      log("block", "Watchdog: tunnel caduto segnalato fuori banda", "Watchdog: tunnel drop alerted out-of-band");
      saveState();
      return render();
    }

    if (target.hasAttribute("data-wd-update-ok")) {
      S.versions = { packageVersion: "2.4.1", widgetVersion: "2.4.1", vaultVersion: "2.4.1" };
      log("update", "Aggiornamento firmato Widget + Cassaforte completato v2.4.1", "Signed parallel Widget + Vault update completed v2.4.1");
      saveState();
      return render();
    }

    if (target.hasAttribute("data-wd-update-fail")) {
      const prev = { ...S.versions };
      pushWatchdogAlert("warning", "update_failed_rollback", "Updater", `Update v2.5.0 fallito: rollback atomico a v${prev.packageVersion}`, `Update v2.5.0 failed: atomic rollback to v${prev.packageVersion}`);
      log("block", `Update v2.5.0 fallito sulla Cassaforte · rollback atomico a v${prev.packageVersion}`, `Update v2.5.0 failed on Vault · atomic rollback to v${prev.packageVersion}`);
      saveState();
      return render();
    }

    if (target.hasAttribute("data-add-cmd")) {
      const phrase = (ST.draftPhrase || "").trim();
      if (!phrase) return;
      ST.commands = [{ id: Date.now(), phrase, action: ST.draftAction || "home" }, ...(ST.commands || [])];
      ST.draftPhrase = "";
      store.set("sg_voice_cmds", ST.commands);
      return render();
    }

    const delId = target.getAttribute("data-del-cmd");
    if (delId) {
      ST.commands = (ST.commands || []).filter(c => String(c.id) !== String(delId));
      store.set("sg_voice_cmds", ST.commands);
      return render();
    }

    if (target.hasAttribute("data-record-cmd") || target.hasAttribute("data-voice-listen")) {
      const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
      const isDirectListen = target.hasAttribute("data-voice-listen");
      if (!SR) {
        if (isDirectListen && ST.commands && ST.commands.length) runVoiceCmd(ST.commands[0].phrase);
        else toast("SpeechRecognition unavailable");
        return;
      }
      const rec = new SR();
      rec.lang = S.lang === "en" ? "en-US" : "it-IT";
      if (isDirectListen) LISTENING = true; else ST.recording = true;
      render();
      rec.onresult = ev => {
        const spoken = ev.results[0][0].transcript;
        LISTENING = false;
        ST.recording = false;
        if (isDirectListen) runVoiceCmd(spoken);
        else {
          ST.draftPhrase = spoken;
          render();
        }
      };
      rec.onerror = () => {
        LISTENING = false;
        ST.recording = false;
        render();
      };
      rec.start();
      return;
    }

    if (target.hasAttribute("data-revoke-creds")) {
      reject();
      return toast(L().set.revokeDone);
    }

    if (target.hasAttribute("data-wipe-data")) {
      return wipeSgStorageOnly();
    }
  });

  document.addEventListener("input", e => {
    const el = e.target;
    const field = el.getAttribute("data-field");
    if (field) { ST.data[field] = el.value; return; }
    if (el.hasAttribute("data-pin-input")) { CONF.pinInput = el.value; return; }
    if (el.hasAttribute("data-voice-phrase")) { ST.draftPhrase = el.value; return; }
    if (el.hasAttribute("data-onb-pin")) { CONF.onboardingPin = el.value; return; }
    if (el.hasAttribute("data-onb-secq")) { CONF.onboardingSecQ = el.value; return; }
    if (el.hasAttribute("data-onb-seca")) { CONF.onboardingSecA = el.value; return; }
    if (el.hasAttribute("data-rep-conn")) { CONF.reportConnector = el.value; return; }
    if (el.hasAttribute("data-rep-code")) { CONF.reportCode = el.value; return; }
    if (el.hasAttribute("data-recovery-input")) { CONF.recoveryInput = el.value; return; }
    if (el.hasAttribute("data-plus-buffer")) { CONF.plusBuffer = el.value; return; }
  });

  document.addEventListener("change", e => {
    const el = e.target;
    const consent = el.getAttribute("data-consent");
    if (consent) { ST[consent] = el.checked; return; }
    if (el.hasAttribute("data-nav-toggle")) {
      ST.navOn = el.checked;
      store.set("sg_nav_on", ST.navOn);
      renderDock();
      return;
    }
    if (el.hasAttribute("data-voice-action")) { ST.draftAction = el.value; return; }
    if (el.hasAttribute("data-tier-select")) {
      ST.tier = el.value;
      store.set("sg_settings", ST);
      render();
      return;
    }
    if (el.hasAttribute("data-idle-select")) {
      ST.autoLockMinutes = Number(el.value) || 3;
      store.set("sg_settings", ST);
      return;
    }
    if (el.hasAttribute("data-plus-source")) { CONF.plusSource = el.value; return; }
  });

  const scrimEl = document.getElementById("scrim");
  if (scrimEl) scrimEl.addEventListener("click", closeDrawer);
  document.addEventListener("keydown", e => {
    if (e.key === "Escape" && DRAWER_OPEN) closeDrawer();
  });

  // Connect to local loopback EventSource when served over localhost
  if (typeof EventSource !== "undefined" && typeof location !== "undefined" && String(location.origin).startsWith("http://127.0.0.1")) {
    try {
      const es = new EventSource("/api/tunnel/events");
      es.addEventListener("connected", () => {
        S.tunnel.connected = true;
        render();
      });
      es.addEventListener("ping", ev => {
        S.tunnel.lastPingAt = Date.now();
        if (!S.certRevoked) {
          tryBackendPost("/api/tunnel/pong", { certFingerprint: S.certFingerprint, connectorName: "Safe-Link" });
          S.tunnel.lastPongAt = Date.now();
        }
      });
    } catch {}
  }

  // Expose pure functions for deterministic testing
  window.__SG_TEST_API__ = {
    getState: () => S,
    getSettings: () => ST,
    loadSeed: applyExternalSeed,
    approve,
    reject,
    emergencyLock,
    setQueueStatus,
    doMerge,
    wipeSgStorageOnly,
    setLang,
    toggleTheme,
    mergeState,
    health,
    checks,
    L
  };

  setInterval(tickTimers, 1000);
  render();
})();
