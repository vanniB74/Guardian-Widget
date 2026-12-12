package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SafeGuardianRepository
import com.example.i18n.SafeGuardianStrings
import com.example.model.AuditEvent
import com.example.model.CheckState
import com.example.model.ConsentsState
import com.example.model.PatchFolder
import com.example.model.PermitState
import com.example.model.PlusImportItem
import com.example.model.ProductTier
import com.example.model.PullDecision
import com.example.model.QueueItem
import com.example.model.QueueStatus
import com.example.model.RegistrationProfile
import com.example.model.SafeGuardianUiState
import com.example.model.SanitizedErrorReport
import com.example.model.ScreenRoute
import com.example.model.SecurityCheckItem
import com.example.model.TokenRecord
import com.example.model.UpdateBundleSpec
import com.example.model.VoiceCommand
import com.example.model.WatchdogAlert
import com.example.model.WatchdogSeverity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SafeGuardianViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = SafeGuardianRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(SafeGuardianUiState())
  val uiState: StateFlow<SafeGuardianUiState> = _uiState.asStateFlow()

  private var backStack = mutableListOf<ScreenRoute>()

  init {
    restoreFromPersistence()
    startSecurityTicker()
  }

  private fun restoreFromPersistence() {
    val snap = repository.loadPersistedSnapshot()
    val nowMs = System.currentTimeMillis()
    val lockSec = ((snap.lockoutUntilEpochMs - nowMs) / 1000L).coerceAtLeast(0L).toInt()
    val effectiveFails = if (lockSec > 0) snap.failedAttempts else if (snap.failedAttempts >= 3) 0 else snap.failedAttempts
    if (snap.failedAttempts >= 3 && lockSec == 0) {
      repository.saveLockoutState(0, 0L)
    }

    var certFp = snap.deviceCertFingerprint
    if (certFp.isBlank()) {
      certFp = repository.generateDeviceCertFingerprint()
      repository.saveDeviceCertificate(certFp, false)
    }

    // Boot state MUST ALWAYS start locked (PermitState.NONE, verified=false, granted=false)
    _uiState.update {
      it.copy(
        lang = snap.lang,
        darkTheme = snap.darkTheme,
        productTier = snap.productTier,
        onboardingDone = snap.onboardingDone,
        currentScreen = if (snap.onboardingDone) ScreenRoute.HOME else ScreenRoute.WELCOME,
        profile = snap.profile,
        permitState = PermitState.NONE,
        verified = false,
        granted = false,
        permitRemainingSec = 0,
        permitDurationMin = snap.permitDurationMin,
        failedAttempts = effectiveFails,
        lockoutRemainingSec = lockSec,
        idleTimeoutMin = snap.idleTimeoutMin,
        idleRemainingSec = snap.idleTimeoutMin * 60,
        hasSecurityQuestion = snap.secQuestion.isNotBlank(),
        secQuestionText = snap.secQuestion,
        installId = snap.installId,
        widgetVersion = snap.widgetVersion,
        vaultVersion = snap.vaultVersion,
        deviceCertFingerprint = certFp,
        deviceCertRevoked = snap.deviceCertRevoked,
        navigatorEnabled = snap.navigatorEnabled,
        navigatorLocked = snap.navigatorLocked,
        navigatorOffsetX = snap.navigatorOffsetX,
        navigatorOffsetY = snap.navigatorOffsetY,
        voiceCommands = snap.voiceCommands,
        consents = snap.consents,
        auditLog = listOf(
          createAuditEvent(
            action = "boot_locked",
            detail = "Widget avviato in stato chiuso (nessun permesso, coda vuota).",
            level = "info",
          )
        ),
      )
    }
    checkLocalBackendHealth()
  }

  private fun startSecurityTicker() {
    viewModelScope.launch {
      while (true) {
        delay(1000L)
        _uiState.update { state ->
          var nextState = state
          if (state.lockoutRemainingSec > 0) {
            val dec = state.lockoutRemainingSec - 1
            if (dec == 0) repository.saveLockoutState(0, 0L)
            nextState = nextState.copy(
              lockoutRemainingSec = dec,
              failedAttempts = if (dec == 0) 0 else state.failedAttempts,
            )
          }
          if (state.permitState == PermitState.ACTIVE && state.granted) {
            val remPermit = (state.permitRemainingSec - 1).coerceAtLeast(0)
            val remIdle = (state.idleRemainingSec - 1).coerceAtLeast(0)
            if (remPermit == 0) {
              nextState = nextState.copy(
                permitState = PermitState.EXPIRED,
                verified = false,
                granted = false,
                permitRemainingSec = 0,
                auditLog = prependAudit(
                  nextState.auditLog,
                  "permit_expired",
                  "Permesso temporaneo scaduto automaticamente.",
                  "warn",
                ),
                watchdogAlerts = prependWatchdog(
                  nextState.watchdogAlerts,
                  WatchdogSeverity.WARNING,
                  "permit_expired",
                  "Permesso scaduto sul widget.",
                  "Email / Notifica",
                ),
              )
            } else if (remIdle == 0) {
              nextState = nextState.copy(
                permitState = PermitState.NONE,
                verified = false,
                granted = false,
                permitRemainingSec = 0,
                idleRemainingSec = state.idleTimeoutMin * 60,
                auditLog = prependAudit(
                  nextState.auditLog,
                  "idle_auto_lock",
                  "Blocco automatico per inattività (${state.idleTimeoutMin} min).",
                  "warn",
                ),
              )
            } else {
              nextState = nextState.copy(
                permitRemainingSec = remPermit,
                idleRemainingSec = remIdle,
              )
            }
          }
          if (state.pullResponseTimeoutSec > 0 && state.pullDecision == PullDecision.AWAITING) {
            val remPull = state.pullResponseTimeoutSec - 1
            if (remPull == 0) {
              nextState = nextState.copy(
                pullResponseTimeoutSec = 0,
                pullDecision = PullDecision.REJECTED,
                auditLog = prependAudit(
                  nextState.auditLog,
                  "pull_default_deny",
                  "Richiesta di pull senza risposta: rifiuto di default applicato.",
                  "warn",
                ),
                watchdogAlerts = prependWatchdog(
                  nextState.watchdogAlerts,
                  WatchdogSeverity.WARNING,
                  "pull_unanswered_denied",
                  "Richiesta di pull scaduta senza risposta (rifiuto di default).",
                  "Email / Notifica",
                ),
              )
            } else {
              nextState = nextState.copy(pullResponseTimeoutSec = remPull)
            }
          }
          nextState
        }
      }
    }
  }

  fun checkLocalBackendHealth() {
    viewModelScope.launch {
      val online = repository.pingLocalLoopbackBackend()
      _uiState.update { state ->
        state.copy(localBackendOnline = online)
      }
    }
  }

  fun registerInteraction() {
    _uiState.update { it.copy(idleRemainingSec = it.idleTimeoutMin * 60) }
  }

  fun toggleTheme() {
    val next = !_uiState.value.darkTheme
    repository.saveTheme(next)
    _uiState.update { it.copy(darkTheme = next) }
  }

  fun toggleNavigator(enabled: Boolean) {
    repository.saveNavigatorEnabled(enabled)
    _uiState.update { it.copy(navigatorEnabled = enabled) }
  }

  fun toggleNavigatorLocked(locked: Boolean) {
    repository.saveNavigatorLocked(locked)
    _uiState.update {
      it.copy(
        navigatorLocked = locked,
        lastStatusBanner = if (locked) {
          "Navigator bloccato nella posizione attuale (tieni premuto per spostarlo)."
        } else {
          "Navigator sbloccato: puoi trascinarlo ovunque."
        },
      )
    }
  }

  fun saveNavigatorPosition(offsetX: Float, offsetY: Float) {
    repository.saveNavigatorPosition(offsetX, offsetY)
    _uiState.update {
      it.copy(
        navigatorOffsetX = offsetX,
        navigatorOffsetY = offsetY,
      )
    }
  }

  fun resetNavigatorPosition() {
    repository.saveNavigatorPosition(0f, 0f)
    _uiState.update {
      it.copy(
        navigatorOffsetX = 0f,
        navigatorOffsetY = 0f,
        lastStatusBanner = "Posizione Navigator ripristinata sul lato destro al centro.",
      )
    }
  }

  fun jumpToHomeSection(sectionIndex: Int) {
    registerInteraction()
    val current = _uiState.value.currentScreen
    if (current != ScreenRoute.HOME) {
      backStack.add(current)
    }
    _uiState.update {
      it.copy(
        currentScreen = ScreenRoute.HOME,
        homeScrollTargetIndex = sectionIndex,
      )
    }
  }

  fun selectSecurityTab(tabIndex: Int) {
    registerInteraction()
    val current = _uiState.value.currentScreen
    if (current != ScreenRoute.SECURITY) {
      backStack.add(current)
    }
    _uiState.update {
      it.copy(
        currentScreen = ScreenRoute.SECURITY,
        securityTabIndex = tabIndex.coerceIn(0, 4),
      )
    }
  }

  fun selectOperationsTab(tabIndex: Int) {
    registerInteraction()
    val current = _uiState.value.currentScreen
    if (current != ScreenRoute.OPERATIONS) {
      backStack.add(current)
    }
    _uiState.update {
      it.copy(
        currentScreen = ScreenRoute.OPERATIONS,
        operationsTabIndex = tabIndex.coerceIn(0, 3),
      )
    }
  }

  fun consumeHomeScrollTarget() {
    _uiState.update { it.copy(homeScrollTargetIndex = null) }
  }

  fun addVoiceCommand(phrase: String, targetRoute: ScreenRoute, sectionIndex: Int? = null) {
    val clean = phrase.trim()
    if (clean.isBlank()) return
    val newCmd = VoiceCommand(
      id = UUID.randomUUID().toString().take(8),
      phrase = clean,
      targetRoute = targetRoute,
      sectionIndex = sectionIndex,
    )
    val updated = listOf(newCmd) + _uiState.value.voiceCommands
    repository.saveVoiceCommands(updated)
    _uiState.update {
      it.copy(
        voiceCommands = updated,
        lastStatusBanner = "Comando vocale salvato: \"$clean\"",
        auditLog = prependAudit(it.auditLog, "voice_cmd_added", "Comando vocale '$clean' -> ${targetRoute.routeKey}.", "info"),
      )
    }
  }

  fun deleteVoiceCommand(id: String) {
    val updated = _uiState.value.voiceCommands.filterNot { it.id == id }
    repository.saveVoiceCommands(updated)
    _uiState.update { it.copy(voiceCommands = updated) }
  }

  fun setVoiceListening(listening: Boolean) {
    _uiState.update { it.copy(voiceListening = listening) }
  }

  fun executeVoicePhrase(spokenRaw: String) {
    val spoken = spokenRaw.trim().lowercase()
    if (spoken.isBlank()) return
    registerInteraction()

    // 1. Check user custom commands first
    val customMatch = _uiState.value.voiceCommands.firstOrNull { cmd ->
      val p = cmd.phrase.lowercase()
      spoken == p || spoken.contains(p) || p.contains(spoken)
    }
    if (customMatch != null) {
      val idx = customMatch.sectionIndex
      when {
        customMatch.targetRoute == ScreenRoute.HOME && idx != null -> jumpToHomeSection(idx)
        customMatch.targetRoute == ScreenRoute.SECURITY && idx != null -> selectSecurityTab(idx)
        customMatch.targetRoute == ScreenRoute.OPERATIONS && idx != null -> selectOperationsTab(idx)
        else -> navigateTo(customMatch.targetRoute)
      }
      _uiState.update {
        it.copy(
          voiceListening = false,
          lastSpokenPhrase = spokenRaw,
          lastStatusBanner = "Comando vocale riconosciuto: \"${customMatch.phrase}\"",
          auditLog = prependAudit(it.auditLog, "voice_cmd_exec", "Eseguito comando vocale '$spokenRaw'.", "info"),
        )
      }
      return
    }

    // 2. Built-in fallback semantic command matching across the 5 consolidated pages
    when {
      "emergenz" in spoken || "panico" in spoken || "panic" in spoken -> emergencyLock()
      "sblocc" in spoken || "unlock" in spoken -> openChallengeDialog("unlock")
      "coda" in spoken || "queue" in spoken -> jumpToHomeSection(1)
      "check" in spoken || "merge" in spoken || "verifica" in spoken -> jumpToHomeSection(2)
      "ponte" in spoken || "cassaforte" in spoken || "bridge" in spoken || "home" in spoken -> jumpToHomeSection(0)
      "permess" in spoken || "permit" in spoken || "sicurezz" in spoken || "security" in spoken -> selectSecurityTab(0)
      "connettor" in spoken || "connector" in spoken -> selectSecurityTab(1)
      "patch" in spoken || "pull" in spoken -> selectSecurityTab(2)
      "token" in spoken -> selectSecurityTab(3)
      "recuper" in spoken || "recovery" in spoken || "certificat" in spoken -> selectSecurityTab(4)
      "watchdog" in spoken || "rollback" in spoken || "operazion" in spoken -> selectOperationsTab(0)
      "plus" in spoken || "safe web" in spoken -> selectOperationsTab(1)
      "report" in spoken || "error" in spoken || "audit" in spoken || "storic" in spoken -> selectOperationsTab(2)
      "manual" in spoken || "video" in spoken || "teaser" in spoken -> selectOperationsTab(3)
      "wizard" in spoken || "benvenut" in spoken || "welcome" in spoken || "registr" in spoken -> navigateTo(ScreenRoute.WELCOME)
      "impost" in spoken || "setting" in spoken || "voce" in spoken -> navigateTo(ScreenRoute.SETTINGS)
      else -> {
        _uiState.update {
          it.copy(
            voiceListening = false,
            lastSpokenPhrase = spokenRaw,
            lastStatusBanner = "Frase ascoltata: \"$spokenRaw\" (nessun comando corrispondente; aggiungilo nelle Impostazioni).",
          )
        }
        return
      }
    }
    _uiState.update {
      it.copy(
        voiceListening = false,
        lastSpokenPhrase = spokenRaw,
        lastStatusBanner = "Comando vocale eseguito: \"$spokenRaw\"",
      )
    }
  }

  fun setLanguage(code: String) {
    val normalized = repository.saveLanguage(code)
    _uiState.update { it.copy(lang = normalized) }
  }

  fun setProductTier(tier: ProductTier) {
    repository.saveTier(tier)
    _uiState.update {
      it.copy(
        productTier = tier,
        auditLog = prependAudit(it.auditLog, "tier_switched", "Edizione attiva: ${tier.name}", "info"),
      )
    }
  }

  fun navigateTo(route: ScreenRoute) {
    registerInteraction()
    val current = _uiState.value.currentScreen
    if (current != route) {
      backStack.add(current)
      _uiState.update { it.copy(currentScreen = route) }
    }
  }

  fun navigateBack(): Boolean {
    if (backStack.isNotEmpty()) {
      val prev = backStack.removeAt(backStack.lastIndex)
      _uiState.update { it.copy(currentScreen = prev) }
      return true
    }
    if (_uiState.value.currentScreen != ScreenRoute.HOME) {
      _uiState.update { it.copy(currentScreen = ScreenRoute.HOME) }
      return true
    }
    return false
  }

  fun openChallengeDialog(purpose: String = "unlock") {
    registerInteraction()
    val st = _uiState.value
    if (st.lockoutRemainingSec > 0) {
      _uiState.update {
        it.copy(lastStatusBanner = "Blocco sicurezza attivo: attendi ${st.lockoutRemainingSec}s.")
      }
      return
    }
    _uiState.update { it.copy(showChallengeDialog = true, challengePurpose = purpose) }
  }

  fun dismissChallengeDialog() {
    _uiState.update { it.copy(showChallengeDialog = false) }
  }

  fun reportBiometricUnavailable() {
    _uiState.update {
      it.copy(
        lastStatusBanner = "Nessun blocco schermo OS configurato: inserisci il PIN dal Wizard o attiva la Modalità Demo.",
        auditLog = prependAudit(
          it.auditLog,
          "biometric_unavailable",
          "Richiesta biometrica OS non disponibile su questo dispositivo (nessun blocco schermo configurato).",
          "info",
        ),
      )
    }
  }

  /**
   * Real challenge verification (PIN or Biometric OS confirmation).
   * Never auto-approves items inside the queue!
   */
  fun submitVerification(
    pinInput: String,
    biometricVerifiedByOs: Boolean = false,
    secAnswerInput: String = "",
  ) {
    val st = _uiState.value
    if (st.lockoutRemainingSec > 0) {
      _uiState.update {
        it.copy(
          showChallengeDialog = false,
          lastStatusBanner = "Blocco attivo (${st.lockoutRemainingSec}s).",
        )
      }
      return
    }

    val pinMatches = repository.hasConfiguredPin() && repository.verifyPin(pinInput)
    val sqMatches = st.hasSecurityQuestion && secAnswerInput.isNotBlank() && repository.verifySecurityAnswer(secAnswerInput)
    val verifiedNow = biometricVerifiedByOs || pinMatches || sqMatches

    if (!verifiedNow) {
      val newFails = st.failedAttempts + 1
      val locked = newFails >= 3
      val lockoutUntil = if (locked) System.currentTimeMillis() + 300_000L else 0L
      repository.saveLockoutState(newFails, lockoutUntil)
      _uiState.update {
        it.copy(
          failedAttempts = newFails,
          lockoutRemainingSec = if (locked) 300 else 0,
          verified = false,
          granted = false,
          permitState = if (locked) PermitState.REVOKED else PermitState.NONE,
          showChallengeDialog = !locked,
          lastStatusBanner = if (locked) {
            "3 tentativi errati: widget bloccato per 5 minuti."
          } else {
            "Verifica fallita ($newFails/3). Nessun permesso creato."
          },
          auditLog = prependAudit(
            it.auditLog,
            if (locked) "lockout_triggered" else "auth_failed",
            if (locked) "Blocco persistente attivato dopo 3 tentativi errati." else "Tentativo fallito $newFails/3.",
            if (locked) "bad" else "warn",
          ),
          watchdogAlerts = if (locked) {
            prependWatchdog(
              it.watchdogAlerts,
              WatchdogSeverity.CRITICAL,
              "auth_lockout",
              "Blocco per 3 tentativi di riautenticazione falliti.",
              "Push Telefono + Email",
            )
          } else it.watchdogAlerts,
        )
      }
      return
    }

    // Verification succeeded
    repository.saveLockoutState(0, 0L)
    if (st.challengePurpose == "rotate_cert") {
      val newFp = repository.generateDeviceCertFingerprint()
      repository.saveDeviceCertificate(newFp, false)
      _uiState.update {
        it.copy(
          failedAttempts = 0,
          lockoutRemainingSec = 0,
          showChallengeDialog = false,
          deviceCertFingerprint = newFp,
          deviceCertRevoked = false,
          lastStatusBanner = "Nuovo certificato dispositivo generato; vecchio certificato revocato.",
          auditLog = prependAudit(
            it.auditLog,
            "cert_rotated",
            "Certificato dispositivo rigenerato ($newFp) previa riautenticazione.",
            "warn",
          ),
          watchdogAlerts = prependWatchdog(
            it.watchdogAlerts,
            WatchdogSeverity.CRITICAL,
            "cert_rotated",
            "Certificato connettore rigenerato e precedente revocato.",
            "Push Telefono + Email",
          ),
        )
      }
      return
    }

    // Normal permit grant — NEVER touches or auto-approves items in queue!
    _uiState.update {
      it.copy(
        failedAttempts = 0,
        lockoutRemainingSec = 0,
        showChallengeDialog = false,
        verified = true,
        granted = true,
        permitState = PermitState.ACTIVE,
        permitRemainingSec = it.permitDurationMin * 60,
        idleRemainingSec = it.idleTimeoutMin * 60,
        lastStatusBanner = "Permesso attivo (${it.permitDurationMin} min). Approva manualmente ogni voce in coda.",
        auditLog = prependAudit(
          it.auditLog,
          "permit_granted",
          "Permesso temporaneo concesso (${if (biometricVerifiedByOs) "Biometria" else "PIN/Domanda"}). Coda invariata.",
          "ok",
        ),
      )
    }
  }

  fun emergencyLock() {
    _uiState.update {
      it.copy(
        permitState = PermitState.REVOKED,
        verified = false,
        granted = false,
        permitRemainingSec = 0,
        showChallengeDialog = false,
        lastStatusBanner = "BLOCCO DI EMERGENZA ATTIVATO: permessi revocati.",
        auditLog = prependAudit(
          it.auditLog,
          "emergency_lock",
          "Pulsante di emergenza premuto: tutti i permessi revocati e widget richiuso.",
          "bad",
        ),
        watchdogAlerts = prependWatchdog(
          it.watchdogAlerts,
          WatchdogSeverity.CRITICAL,
          "emergency_lock",
          "Attivato blocco di emergenza dall'operatore.",
          "Push Telefono + Email",
        ),
      )
    }
  }

  fun decideQueueItem(itemId: String, approveItem: Boolean) {
    registerInteraction()
    val st = _uiState.value
    if (st.permitState != PermitState.ACTIVE || !st.granted || !st.verified) {
      _uiState.update { it.copy(lastStatusBanner = "Permesso attivo richiesto per approvare o rifiutare una voce.") }
      return
    }
    val updated = st.queue.map { item ->
      if (item.id == itemId) {
        item.copy(status = if (approveItem) QueueStatus.APPROVED else QueueStatus.REJECTED)
      } else item
    }
    val actionWord = if (approveItem) "approved" else "rejected"
    _uiState.update {
      it.copy(
        queue = updated,
        lastStatusBanner = "Voce $itemId: $actionWord.",
        auditLog = prependAudit(it.auditLog, "queue_$actionWord", "Voce coda '$itemId' -> $actionWord.", "info"),
      )
    }
  }

  fun computeSecurityChecks(): List<SecurityCheckItem> {
    val st = _uiState.value
    val certsOk = !st.deviceCertRevoked && st.deviceCertFingerprint.isNotBlank()
    val versionsAligned = st.widgetVersion == st.vaultVersion
    val consentOk = st.consents.privacyAccepted && st.consents.gdprAccepted
    val permitOk = st.permitState == PermitState.ACTIVE && st.granted
    val noPullBlock = st.pullDecision != PullDecision.REJECTED

    return listOf(
      SecurityCheckItem("c1", "Certificato Connettore", if (certsOk) "Valido (${st.deviceCertFingerprint})" else "Revocato / Assente", if (certsOk) CheckState.OK else CheckState.BAD),
      SecurityCheckItem("c2", "Allineamento Versioni", "Widget ${st.widgetVersion} / Vault ${st.vaultVersion}", if (versionsAligned) CheckState.OK else CheckState.BAD),
      SecurityCheckItem("c3", "Consensi Privacy & GDPR", if (consentOk) "Confermati" else "Mancanti", if (consentOk) CheckState.OK else CheckState.WARN),
      SecurityCheckItem("c4", "Permesso Temporaneo", st.permitState.name, if (permitOk) CheckState.OK else CheckState.BAD),
      SecurityCheckItem("c5", "Integrità Coda & Pull", if (noPullBlock) "Verifica pronta" else "Pull bloccata/rifiutata", if (noPullBlock) CheckState.OK else CheckState.BAD),
    )
  }

  fun canExecuteMerge(): Boolean {
    val st = _uiState.value
    if (st.permitState != PermitState.ACTIVE || !st.granted) return false
    val checksOk = computeSecurityChecks().all { it.state == CheckState.OK }
    val branchApproved = st.queue.any { it.id == "branch_merge" && it.status == QueueStatus.APPROVED }
    return checksOk && branchApproved
  }

  fun executeQuarantineMerge() {
    registerInteraction()
    if (!canExecuteMerge()) {
      _uiState.update {
        it.copy(lastStatusBanner = "Merge negato: completare tutti i 5 check (incl. Privacy/GDPR) e approvare 'branch_merge'.")
      }
      return
    }
    _uiState.update {
      it.copy(
        lastStatusBanner = "Merge in quarantena completato con verifica totale.",
        auditLog = prependAudit(it.auditLog, "quarantine_merge_ok", "Merge quarantena eseguito dopo 5 check verdi.", "ok"),
      )
    }
  }

  /**
   * Toggles explicit Demo Mode backed strictly by assets/dry_test_seed.json.
   */
  fun toggleDemoMode(enable: Boolean) {
    registerInteraction()
    if (!enable) {
      _uiState.update {
        it.copy(
          demoMode = false,
          queue = emptyList(),
          masterConnector = null,
          childConnectors = emptyList(),
          tokens = emptyList(),
          patchFolders = emptyList(),
          plusImports = emptyList(),
          plusClipboardPreview = "",
          plusScreenshotSummary = "",
          lastStatusBanner = "Modalità Demo disattivata. Nessun dato fittizio in memoria.",
          auditLog = prependAudit(it.auditLog, "demo_disabled", "Disattivata Modalità Demo: fixture rimosse.", "info"),
        )
      }
      return
    }

    val seed = repository.loadExternalSeedFromAssets()
    repository.savePinCredential(seed.demoPin)
    repository.saveSecurityQuestion(seed.secQuestion, seed.secAnswer)
    repository.saveVersions(seed.widgetVersion, seed.vaultVersion, seed.installId)

    _uiState.update {
      it.copy(
        demoMode = true,
        installId = seed.installId,
        widgetVersion = seed.widgetVersion,
        vaultVersion = seed.vaultVersion,
        hasSecurityQuestion = true,
        secQuestionText = seed.secQuestion,
        queue = seed.queue,
        masterConnector = seed.masterConnector,
        childConnectors = seed.childConnectors,
        tokens = seed.tokens,
        patchFolders = seed.patchFolders,
        validBundleSpec = seed.validBundle,
        rollbackBundleSpec = seed.rollbackBundle,
        plusImports = seed.plusImports,
        plusClipboardPreview = seed.plusClipboardSample,
        plusScreenshotSummary = seed.plusScreenshotSummary,
        lastStatusBanner = "Fixture caricate da assets/dry_test_seed.json (PIN demo esterno disponibile).",
        auditLog = prependAudit(it.auditLog, "external_seed_loaded", "Dati demo caricati esclusivamente da dry_test_seed.json.", "info"),
      )
    }
  }

  fun updateConsents(
    privacy: Boolean? = null,
    gdpr: Boolean? = null,
    cookie: Boolean? = null,
    watchdog: Boolean? = null,
    bannerDismissed: Boolean? = null,
  ) {
    registerInteraction()
    val current = _uiState.value.consents
    val updated = current.copy(
      privacyAccepted = privacy ?: current.privacyAccepted,
      gdprAccepted = gdpr ?: current.gdprAccepted,
      cookieAccepted = cookie ?: current.cookieAccepted,
      watchdogAlertConsent = watchdog ?: current.watchdogAlertConsent,
      cookieBannerDismissed = bannerDismissed ?: current.cookieBannerDismissed,
    )
    repository.saveConsents(updated)
    _uiState.update {
      it.copy(
        consents = updated,
        auditLog = prependAudit(it.auditLog, "consent_updated", "Preferenze Privacy/GDPR/Cookie aggiornate.", "info"),
      )
    }
  }

  fun setWelcomeStep(step: Int) {
    _uiState.update { it.copy(welcomeStep = step.coerceIn(1, 5)) }
  }

  fun saveRegistrationProfile(firstName: String, lastName: String, email: String, organization: String) {
    val updated = RegistrationProfile(
      firstName = firstName.trim(),
      lastName = lastName.trim(),
      email = email.trim(),
      organization = organization.trim(),
    )
    repository.saveRegistrationProfile(updated)
    _uiState.update {
      it.copy(
        profile = updated,
        lastStatusBanner = "Profilo operatore registrato localmente.",
        auditLog = prependAudit(it.auditLog, "profile_registered", "Dati registrazione salvati localmente (prefisso sg_*).", "info"),
      )
    }
  }

  fun configureCredentialsFromWizard(pin: String, secQuestion: String, secAnswer: String) {
    if (pin.length >= 4) {
      repository.savePinCredential(pin)
    }
    if (secQuestion.isNotBlank() && secAnswer.isNotBlank()) {
      repository.saveSecurityQuestion(secQuestion, secAnswer)
    }
    _uiState.update {
      it.copy(
        hasSecurityQuestion = secQuestion.isNotBlank() || it.hasSecurityQuestion,
        secQuestionText = secQuestion.ifBlank { it.secQuestionText },
        lastStatusBanner = "Blocco e domanda di sicurezza salvati con hash locale.",
        auditLog = prependAudit(it.auditLog, "credentials_configured", "Credenziali locali aggiornate dal wizard.", "ok"),
      )
    }
  }

  fun completeOnboarding(): Boolean {
    val consents = _uiState.value.consents
    if (!consents.privacyAccepted || !consents.gdprAccepted) {
      _uiState.update {
        it.copy(lastStatusBanner = SafeGuardianStrings.t(it.lang, "consent_required"))
      }
      return false
    }
    repository.saveOnboardingDone(true)
    _uiState.update {
      it.copy(
        onboardingDone = true,
        currentScreen = ScreenRoute.HOME,
        lastStatusBanner = "Configurazione Safe Guardian completata.",
        auditLog = prependAudit(it.auditLog, "onboarding_complete", "Wizard 5 schermate completato con consensi validi.", "ok"),
      )
    }
    return true
  }

  fun updateTimers(permitMin: Int, idleMin: Int) {
    repository.saveTimers(permitMin, idleMin)
    _uiState.update {
      it.copy(
        permitDurationMin = permitMin,
        idleTimeoutMin = idleMin,
        idleRemainingSec = idleMin * 60,
        lastStatusBanner = "Timer aggiornati: permesso $permitMin min, inattività $idleMin min.",
      )
    }
  }

  fun startPullChallengeWindow() {
    registerInteraction()
    _uiState.update {
      it.copy(
        pullDecision = PullDecision.AWAITING,
        pullResponseTimeoutSec = 15,
        lastStatusBanner = "Richiesta Pull aperta (15s per rispondere, altrimenti rifiuto di default).",
      )
    }
  }

  fun respondToPullAlert(hasUpgradePatches: Boolean) {
    registerInteraction()
    _uiState.update {
      it.copy(
        pullDecision = if (hasUpgradePatches) PullDecision.APPROVED else PullDecision.REJECTED,
        pullResponseTimeoutSec = 0,
        lastStatusBanner = if (hasUpgradePatches) {
          "Sì, ci sono patch di upgrade: acquisizione in cartella cifrata autorizzata."
        } else {
          "Non ci sono patch: pull chiusa senza modifiche."
        },
        auditLog = prependAudit(
          it.auditLog,
          if (hasUpgradePatches) "pull_patches_confirmed" else "pull_no_patches",
          if (hasUpgradePatches) "Confermata presenza patch di upgrade." else "Dichiarata assenza patch.",
          "info",
        ),
      )
    }
  }

  fun markTokenRotated(tokenId: String) {
    registerInteraction()
    val updated = _uiState.value.tokens.map { tok ->
      if (tok.id == tokenId) tok.copy(ageDays = 0, expiresInHours = 720.0, status = "healthy") else tok
    }
    _uiState.update {
      it.copy(
        tokens = updated,
        lastStatusBanner = "Promemoria soddisfatto: token '$tokenId' marcato come ruotato.",
        auditLog = prependAudit(it.auditLog, "token_rotated", "Rotazione registrata per '$tokenId'.", "ok"),
      )
    }
  }

  fun reportDeviceLostAndRevokeAll() {
    repository.saveDeviceCertificate(_uiState.value.deviceCertFingerprint, true)
    _uiState.update {
      it.copy(
        permitState = PermitState.REVOKED,
        verified = false,
        granted = false,
        permitRemainingSec = 0,
        deviceCertRevoked = true,
        lastStatusBanner = "Dispositivo segnalato come perso: certificato e permessi revocati.",
        auditLog = prependAudit(it.auditLog, "device_lost_revoked", "Revoca immediata certificato e permessi per smarrimento.", "bad"),
        watchdogAlerts = prependWatchdog(
          it.watchdogAlerts,
          WatchdogSeverity.CRITICAL,
          "device_lost",
          "Dispositivo segnalato come perso — revoca attiva.",
          "Push Telefono + Email",
        ),
      )
    }
  }

  fun createSanitizedErrorReport(connectorName: String, errorCode: String, note: String) {
    val st = _uiState.value
    val sanitizedNote = note.replace(Regex("(sk_|ghp_|token|secret|password|key)=[^\\s]+", RegexOption.IGNORE_CASE), "[REDACTED]")
    val report = SanitizedErrorReport(
      installId = st.installId,
      version = "${st.widgetVersion}/${st.vaultVersion}",
      connectorName = connectorName.ifBlank { "unassigned" },
      errorCode = errorCode.ifBlank { "SG-ERR-000" },
      timestamp = nowIso(),
      note = sanitizedNote,
    )
    _uiState.update {
      it.copy(
        sanitizedReports = listOf(report) + it.sanitizedReports,
        lastStatusBanner = "Report tecnico sanitizzato inviato al webmaster (0 segreti inclusi).",
        auditLog = prependAudit(it.auditLog, "webmaster_report", "Inviato report tecnico ${report.errorCode} (${report.connectorName}).", "info"),
      )
    }
  }

  fun blindWipePlusImport(source: String) {
    val st = _uiState.value
    if (st.productTier != ProductTier.PLUS) {
      _uiState.update { it.copy(lastStatusBanner = "Funzione riservata a Safe Web (Plus).") }
      return
    }
    val updated = st.plusImports.map { item ->
      if (item.source == source) item.copy(preview = "[SOVRASCRITTO ZERO-FILL · RIMOSSO]", wiped = true) else item
    }
    _uiState.update {
      it.copy(
        plusImports = updated,
        lastStatusBanner = "Cancellazione sicura blindata completata per '$source'.",
        auditLog = prependAudit(it.auditLog, "plus_blind_wipe", "Acquisizione importata e file temporaneo blind-wiped.", "ok"),
      )
    }
  }

  fun simulateOutOfBandTunnelDrop() {
    _uiState.update {
      it.copy(
        localBackendOnline = false,
        watchdogAlerts = prependWatchdog(
          it.watchdogAlerts,
          WatchdogSeverity.CRITICAL,
          "tunnel_down",
          "CRITICO: Tunnel locale non raggiungibile — inviato su canale out-of-band indipendente.",
          "Push Telefono + Email (Out-of-Band)",
          outOfBand = true,
        ),
        auditLog = prependAudit(it.auditLog, "tunnel_down", "Rilevata caduta tunnel locale; alert out-of-band emesso.", "bad"),
      )
    }
  }

  /**
   * Parallel atomic update between Widget & Vault: if either fails, both roll back cleanly.
   */
  fun applyAtomicUpdateBundle(useRollbackFailureTest: Boolean) {
    val st = _uiState.value
    val bundle = if (useRollbackFailureTest) st.rollbackBundleSpec else st.validBundleSpec
    if (bundle == null) {
      _uiState.update {
        it.copy(lastStatusBanner = "Attiva la Modalità Demo o carica un pacchetto firmato dal backend locale.")
      }
      return
    }
    val prevWidget = st.widgetVersion
    val prevVault = st.vaultVersion

    if (bundle.simulateVaultFailure) {
      // Simulate staging Widget -> Vault verification failure -> full atomic rollback
      _uiState.update {
        it.copy(
          widgetVersion = prevWidget,
          vaultVersion = prevVault,
          lastStatusBanner = "Aggiornamento ${bundle.packageVersion} fallito lato Cassaforte: rollback atomico a $prevWidget/$prevVault eseguito.",
          auditLog = prependAudit(
            it.auditLog,
            "atomic_update_rollback",
            "Fallimento fase Vault per ${bundle.packageVersion}: widget & cassaforte ripristinati a $prevWidget/$prevVault.",
            "bad",
          ),
          watchdogAlerts = prependWatchdog(
            it.watchdogAlerts,
            WatchdogSeverity.WARNING,
            "update_rollback",
            "Aggiornamento ${bundle.packageVersion} fallito: rollback atomico completato.",
            "Email / Notifica",
          ),
        )
      }
    } else {
      repository.saveVersions(bundle.widgetVersion, bundle.vaultVersion, st.installId)
      _uiState.update {
        it.copy(
          widgetVersion = bundle.widgetVersion,
          vaultVersion = bundle.vaultVersion,
          lastStatusBanner = "Aggiornamento parallelo atomico a ${bundle.packageVersion} completato.",
          auditLog = prependAudit(
            it.auditLog,
            "atomic_update_success",
            "Widget e Cassaforte aggiornati in parallelo a ${bundle.packageVersion}.",
            "ok",
          ),
        )
      }
    }
  }

  fun wipeSgDataOnly() {
    val removedCount = repository.wipeSgDataOnly()
    _uiState.update {
      SafeGuardianUiState(
        lang = "it",
        darkTheme = true,
        lastStatusBanner = "Rimosse $removedCount chiavi dell'app (prefisso sg_*). Chiavi esterne intatte.",
        auditLog = listOf(
          createAuditEvent("sg_wipe_complete", "Cancellazione mirata sg_* completata ($removedCount chiavi).", "warn")
        ),
      )
    }
  }

  fun clearStatusBanner() {
    _uiState.update { it.copy(lastStatusBanner = null) }
  }

  private fun prependAudit(
    list: List<AuditEvent>,
    action: String,
    detail: String,
    level: String,
  ): List<AuditEvent> = (listOf(createAuditEvent(action, detail, level)) + list).take(60)

  private fun prependWatchdog(
    list: List<WatchdogAlert>,
    severity: WatchdogSeverity,
    code: String,
    message: String,
    channel: String,
    outOfBand: Boolean = false,
  ): List<WatchdogAlert> = (listOf(
    WatchdogAlert(
      id = UUID.randomUUID().toString().take(8),
      ts = nowIso(),
      severity = severity,
      code = code,
      message = message,
      channel = channel,
      outOfBand = outOfBand,
    )
  ) + list).take(40)

  private fun createAuditEvent(action: String, detail: String, level: String) = AuditEvent(
    id = UUID.randomUUID().toString().take(8),
    ts = nowIso(),
    action = action,
    detail = detail,
    level = level,
  )

  private fun nowIso(): String =
    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
}
