package com.example.i18n

/**
 * Extensible localization registry supporting IT (default), EN, and dynamic registration
 * of additional languages without touching UI composables. Any unknown language code
 * safely falls back to "it".
 */
object SafeGuardianStrings {
  private val dictionaries = mutableMapOf<String, MutableMap<String, String>>(
    "it" to mutableMapOf(
      "app_title" to "SAFE GUARDIAN",
      "app_subtitle" to "Remote Security Manager · The ROI Architect™",
      "tier_base" to "Safe Vault · Base",
      "tier_plus" to "Safe Web · Plus",
      "demo_mode" to "Modalità Demo",
      "demo_off" to "Produzione Offline",
      "vault_locked" to "CASSAFORTE BLOCCATA",
      "vault_unlocked" to "PERMESSO ATTIVO",
      "vault_expired" to "PERMESSO SCADUTO",
      "vault_revoked" to "PERMESSO REVOCATO",
      "lockout_active" to "BLOCCO SICUREZZA ATTIVO",
      "unlock_btn" to "Sblocca con PIN / Biometria",
      "panic_btn" to "Blocco Emergenza",
      "approve_item" to "Approva Voce",
      "reject_item" to "Rifiuta Voce",
      "merge_btn" to "Esegui Merge Quarantena",
      "merge_blocked" to "Merge Bloccato (5 check + approvazione branch richiesti)",
      "queue_empty" to "Nessuna voce in coda. Avvia il backend locale o attiva la Modalità Demo.",
      "nav_home" to "1. Home & Cassaforte",
      "nav_security" to "2. Sicurezza & Connettori",
      "nav_operations" to "3. Operazioni & Supporto",
      "nav_settings" to "4. Impostazioni & Voce",
      "nav_welcome" to "5. Benvenuto & Wizard",
      "footer_title" to "Area Legale, Privacy GDPR & Contatti",
      "footer_contacts" to "Contatti",
      "footer_privacy" to "Privacy & GDPR",
      "footer_cookies" to "Policy Cookie",
      "footer_delete_account" to "Cancella Account (GDPR)",
      "delete_account_title" to "Cancella Account e Dati Locali (GDPR)",
      "delete_account_msg" to "Verranno eliminati profilo, consensi, PIN, comandi vocali e tutte le chiavi sg_* dell'app, lasciando intatti eventuali dati esterni.",
      "delete_account_confirm" to "Conferma Cancellazione",
      "wipe_sg_btn" to "Cancella Solo Dati App (sg_*)",
      "load_seed_btn" to "Carica Fixture Esterne (Demo)",
      "cookie_msg" to "Cookie tecnici essenziali e log sanitizzati gestiti localmente.",
      "cookie_accept" to "Accetta",
      "consent_required" to "Consenso Privacy e GDPR richiesto prima di proseguire.",
      "pull_no_patch" to "Non ci sono patch",
      "pull_yes_patch" to "Sì, ci sono patch di upgrade",
      "pull_timeout" to "Nessuna risposta: rifiuto di default applicato.",
      "video_title" to "Teaser Ufficiale Safe Guardian",
      "video_missing" to "File video non disponibile.",
      "atomic_update_btn" to "Installa Bundle Firmato (Valido)",
      "atomic_rollback_btn" to "Test Rollback Atomico (Fallimento Vault)",
      "nav_bar_home" to "Home",
      "nav_bar_security" to "Sicurezza",
      "nav_bar_operations" to "Operazioni",
      "nav_bar_settings" to "Impostazioni",
      "nav_bar_navigator" to "Navigator",
      "nav_toggle_label" to "Mostra Navigator flottante su tutte le schermate",
      "nav_lock_pos" to "Bloccato dove si trova (tieni premuto per spostare)",
      "nav_unlock_pos" to "Trascinamento libero attivo",
      "nav_home_sections" to "Aree Prima Pagina",
      "nav_all_views" to "Menu 5 Pagine",
      "nav_mic_btn" to "Comando Vocale",
      "voice_title" to "Comandi Vocali Personalizzati",
      "voice_phrase_hint" to "Frase vocale (es. apri sicurezza)",
      "voice_add_btn" to "Aggiungi comando",
    ),
    "en" to mutableMapOf(
      "app_title" to "SAFE GUARDIAN",
      "app_subtitle" to "Remote Security Manager · The ROI Architect™",
      "tier_base" to "Safe Vault · Base",
      "tier_plus" to "Safe Web · Plus",
      "demo_mode" to "Demo Mode",
      "demo_off" to "Offline Production",
      "vault_locked" to "VAULT LOCKED",
      "vault_unlocked" to "PERMIT ACTIVE",
      "vault_expired" to "PERMIT EXPIRED",
      "vault_revoked" to "PERMIT REVOKED",
      "lockout_active" to "SECURITY LOCKOUT ACTIVE",
      "unlock_btn" to "Unlock via PIN / Biometrics",
      "panic_btn" to "Emergency Lock",
      "approve_item" to "Approve Item",
      "reject_item" to "Reject Item",
      "merge_btn" to "Execute Quarantine Merge",
      "merge_blocked" to "Merge Blocked (5 health checks + branch approval required)",
      "queue_empty" to "Queue is empty. Connect local backend or enable Demo Mode.",
      "nav_home" to "1. Home & Vault",
      "nav_security" to "2. Security & Connectors",
      "nav_operations" to "3. Operations & Support",
      "nav_settings" to "4. Settings & Voice",
      "nav_welcome" to "5. Welcome & Wizard",
      "footer_title" to "Legal, GDPR Privacy & Contacts",
      "footer_contacts" to "Contacts",
      "footer_privacy" to "Privacy & GDPR",
      "footer_cookies" to "Cookie Policy",
      "footer_delete_account" to "Delete Account (GDPR)",
      "delete_account_title" to "Delete Account & Local Data (GDPR)",
      "delete_account_msg" to "Profile, consents, PIN, voice commands and all sg_* app keys will be erased while leaving external keys untouched.",
      "delete_account_confirm" to "Confirm Deletion",
      "wipe_sg_btn" to "Wipe App Keys Only (sg_*)",
      "load_seed_btn" to "Load External Fixtures (Demo)",
      "cookie_msg" to "Essential technical storage and sanitized logs remain on-device.",
      "cookie_accept" to "Accept",
      "consent_required" to "Privacy and GDPR consent is required before continuing.",
      "pull_no_patch" to "No patches available",
      "pull_yes_patch" to "Yes, upgrade patches exist",
      "pull_timeout" to "No response: default-deny enforced.",
      "video_title" to "Safe Guardian Official Teaser",
      "video_missing" to "Video file unavailable.",
      "atomic_update_btn" to "Install Signed Bundle (Valid)",
      "atomic_rollback_btn" to "Atomic Rollback Test (Vault Failure)",
      "nav_bar_home" to "Home",
      "nav_bar_security" to "Security",
      "nav_bar_operations" to "Operations",
      "nav_bar_settings" to "Settings",
      "nav_bar_navigator" to "Navigator",
      "nav_toggle_label" to "Show floating Navigator on all screens",
      "nav_lock_pos" to "Locked in place (press & hold to move)",
      "nav_unlock_pos" to "Free drag unlocked",
      "nav_home_sections" to "First Page Containers",
      "nav_all_views" to "5-Page Menu",
      "nav_mic_btn" to "Voice Command",
      "voice_title" to "Custom Voice Commands",
      "voice_phrase_hint" to "Spoken phrase (e.g. open security)",
      "voice_add_btn" to "Add command",
    ),
  )

  fun normalizeLang(lang: String?): String =
    if (lang != null && dictionaries.containsKey(lang.lowercase())) lang.lowercase() else "it"

  fun registerLanguage(code: String, entries: Map<String, String>) {
    val normalized = code.lowercase()
    val target = dictionaries.getOrPut(normalized) { mutableMapOf() }
    target.putAll(entries)
  }

  fun t(lang: String?, key: String): String {
    val safeLang = normalizeLang(lang)
    return dictionaries[safeLang]?.get(key)
      ?: dictionaries["it"]?.get(key)
      ?: key
  }
}
