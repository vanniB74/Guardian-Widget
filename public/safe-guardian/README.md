# SAFE GUARDIAN — Remote Security Manager (Moduli Widget + Backend Locale)

## Panoramica
Safe Guardian e disponibile in due versioni:
- **Safe Vault (Base)**: protezione permessi 15 minuti, biometria/PIN con sfida-risposta, blocco dopo 3 tentativi errati, pulsante di emergenza, blocco per inattivita, coda operativa con approvazione singola, cartelle cifrate per repository, flusso pull con rifiuto di default, connettori a due livelli (Master / Figli), recupero dispositivo perso, rotazione token, onboarding in 5 schermate, report errori sanitizzato verso webmaster, watchdog in sola lettura nella console desktop e aggiornamenti atomici firmati tra Widget e Cassaforte.
- **Safe Web (Plus)**: include tutte le funzioni Safe Vault piu importazione automatica da cartelle e Note di Windows e acquisizione guidata da appunti, file Markdown o screenshot con anteprima, conferma esplicita e cancellazione sicura blindata.

## Architettura Silos e Sicurezza
1. **Zero segreti nel front-end**: nessuna chiave privata, token di deploy o master key viene mai salvata nel widget HTML o inviata nelle risposte HTTP/SSE/WebSocket.
2. **Server strettamente locale (`127.0.0.1`)**: `server.mjs` ascolta solo su loopback (`127.0.0.1:4197`), mai su `0.0.0.0` o interfacce esterne.
3. **Stato iniziale bloccato**: all'avvio `perm.state = "none"`, `bioVerified = false`, `granted = false` e tutte le voci in coda sono `pending`. La Modalita Demo e disattivata di default e attivabile solo tramite interruttore esplicito.
4. **Canale inverso per ping & certificato dispositivo**: il widget apre una connessione SSE (`/api/tunnel/events`) o WebSocket (`/ws`) verso il back end locale; il back end invia i `ping` sul canale e il widget risponde `pong` solo se il certificato locale del connettore e valido.
5. **Canale di alert indipendente**: gli alert critici del Watchdog (incluso `tunnel_down`) vengono inviati su un canale indipendente rispetto al tunnel Widget <-> Back end.

## Mappa delle Chiamate API Locali (`127.0.0.1:4197`)
- `GET /api/health` — Stato del server locale, versione pacchetto, watchdog e salute tunnel.
- `POST /api/auth/challenge` — Genera nonce crittografico di sfida WebAuthn / PIN locale.
- `POST /api/auth/verify` — Verifica risposta di sfida, gestisce contatore 3 tentativi e lockout persistente, rilascia token sessione a scadenza breve.
- `POST /api/permits/approve` — Rilascia/rinnova permesso 15 minuti previa verifica valida (non approva automaticamente la coda).
- `POST /api/permits/revoke` — Revoca permesso attivo.
- `POST /api/permits/emergency-lock` — Pulsante di emergenza: revoca tutti i permessi, chiude il tunnel e scrive audit/watchdog critico.
- `POST /api/queue/:id/decision` — Approvazione o rifiuto esplicito della singola voce (`index_html_full`, `subsequent_patch`, `branch_merge`).
- `POST /api/queue/merge` — Esegue merge solo se salute = true, permesso valido e `branch_merge` approvato.
- `GET /api/audit` — Restituisce feed audit sanitizzato (sola lettura).
- `POST /api/report/webmaster-error` — Accetta e invia solo campi tecnici sanitizzati (`installId`, `version`, `connectorName`, `errorCode`, `timestamp`).
- `POST /api/device/lost-recovery` — Revoca permessi attivi e rigenera certificato dispositivo previa riautenticazione.
- `GET /api/tokens/reminders`, `POST /api/tokens/rotate` — Promemoria e rotazione token in scadenza/vecchi.
- `GET /api/patches`, `POST /api/patches/pull-check`, `POST /api/patches/pull-respond` — Cartelle cifrate per repo e alert pull con rifiuto di default.
- `GET /api/connectors`, `POST /api/connectors/child` — Gestione connettori Master/Figli e revoca/rigenerazione certificato.
- `POST /api/plus/import` — Importazione guidata Plus con anteprima e wipe sicuro.
- `POST /api/updates/apply` — Verifica firma webmaster, compatibilita manifest e installazione atomica con rollback automatico in caso di errore su Widget o Cassaforte.
- `GET /api/watchdog/status` — Stato in sola lettura del watchdog desktop e coda alert out-of-band.

## Avvio Locale e Dry Test
```bash
node public/safe-guardian/server.mjs
```
