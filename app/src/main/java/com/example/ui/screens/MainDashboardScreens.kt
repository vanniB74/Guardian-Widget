package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.SafeGuardianStrings
import com.example.model.CheckState
import com.example.model.PermitState
import com.example.model.ProductTier
import com.example.model.QueueStatus
import com.example.model.SafeGuardianUiState
import com.example.model.ScreenRoute
import com.example.model.SecurityCheckItem
import com.example.ui.components.GuardianCard
import com.example.ui.components.StatusPill
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
  state: SafeGuardianUiState,
  checks: List<SecurityCheckItem>,
  canMerge: Boolean,
  onOpenUnlock: () -> Unit,
  onEmergencyLock: () -> Unit,
  onToggleDemo: (Boolean) -> Unit,
  onDecideQueue: (String, Boolean) -> Unit,
  onExecuteMerge: () -> Unit,
  onNavigate: (ScreenRoute) -> Unit,
  onOpenSecurityTab: (Int) -> Unit = { onNavigate(ScreenRoute.SECURITY) },
  onOpenOperationsTab: (Int) -> Unit = { onNavigate(ScreenRoute.OPERATIONS) },
  onSectionPositioned: (Int, Int) -> Unit = { _, _ -> },
) {
  val permitColor = when {
    state.lockoutRemainingSec > 0 -> StatusBad
    state.permitState == PermitState.ACTIVE && state.granted -> StatusOk
    state.permitState == PermitState.EXPIRED -> StatusWarn
    else -> StatusBad
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Vault Lock & Permit Status Card (Section 0)
    GuardianCard(
      title = when {
        state.lockoutRemainingSec > 0 -> SafeGuardianStrings.t(state.lang, "lockout_active")
        state.permitState == PermitState.ACTIVE && state.granted -> SafeGuardianStrings.t(state.lang, "vault_unlocked")
        state.permitState == PermitState.EXPIRED -> SafeGuardianStrings.t(state.lang, "vault_expired")
        state.permitState == PermitState.REVOKED -> SafeGuardianStrings.t(state.lang, "vault_revoked")
        else -> SafeGuardianStrings.t(state.lang, "vault_locked")
      },
      subtitle = "Install: ${state.installId} · Cert: ${state.deviceCertFingerprint}",
      accentColor = permitColor,
      modifier = Modifier.onGloballyPositioned { coords ->
        onSectionPositioned(0, coords.positionInParent().y.roundToInt())
      },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(
            imageVector = if (state.granted) Icons.Default.LockOpen else Icons.Default.Lock,
            contentDescription = "Stato lucchetto cassaforte",
            tint = permitColor,
            modifier = Modifier.size(28.dp),
          )
          Column {
            Text(
              text = if (state.lockoutRemainingSec > 0) {
                "Blocco persistente: ${state.lockoutRemainingSec}s"
              } else if (state.granted) {
                "Permesso: ${state.permitRemainingSec}s · Idle: ${state.idleRemainingSec}s"
              } else {
                "Nessun permesso attivo (boot bloccato di default)"
              },
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              text = if (state.localBackendOnline) "Backend 127.0.0.1:4197 connesso" else "Cassaforte offline / Locale",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onOpenUnlock,
          enabled = state.lockoutRemainingSec == 0,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("unlock_vault_button"),
        ) {
          Icon(Icons.Default.GppGood, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(SafeGuardianStrings.t(state.lang, "unlock_btn"), maxLines = 1)
        }
        OutlinedButton(
          onClick = onEmergencyLock,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusBad),
          border = BorderStroke(1.dp, StatusBad),
          modifier = Modifier
            .height(48.dp)
            .testTag("home_panic_button"),
        ) {
          Text("Panico")
        }
      }

      // Explicit Demo Mode Toggle (loads strictly from assets/dry_test_seed.json)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
          Column {
            Text(SafeGuardianStrings.t(state.lang, "demo_mode"), style = MaterialTheme.typography.bodyMedium)
            Text(
              text = if (state.demoMode) "Fixture da assets/dry_test_seed.json" else SafeGuardianStrings.t(state.lang, "demo_off"),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Switch(
          checked = state.demoMode,
          onCheckedChange = onToggleDemo,
          modifier = Modifier.testTag("demo_mode_switch"),
        )
      }
    }

    // Approval Queue (Never auto-approved!) (Section 1)
    GuardianCard(
      title = "Coda Operazioni Quarantena",
      subtitle = "Ogni deploy, patch e merge richiede approvazione esplicita individuale.",
      modifier = Modifier.onGloballyPositioned { coords ->
        onSectionPositioned(1, coords.positionInParent().y.roundToInt())
      },
    ) {
      if (state.queue.isEmpty()) {
        Text(
          text = SafeGuardianStrings.t(state.lang, "queue_empty"),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("queue_empty_message"),
        )
      } else {
        state.queue.forEach { item ->
          val badgeColor = when (item.status) {
            QueueStatus.APPROVED -> StatusOk
            QueueStatus.REJECTED -> StatusBad
            QueueStatus.PENDING -> StatusWarn
          }
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(item.id, style = MaterialTheme.typography.labelLarge)
                Text("${item.src} -> ${item.repo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              StatusPill(
                text = item.status.name,
                color = badgeColor,
                modifier = Modifier.testTag("queue_status_${item.id}"),
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = { onDecideQueue(item.id, true) },
                enabled = state.permitState == PermitState.ACTIVE && state.granted,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("approve_queue_${item.id}"),
              ) {
                Text(SafeGuardianStrings.t(state.lang, "approve_item"))
              }
              OutlinedButton(
                onClick = { onDecideQueue(item.id, false) },
                enabled = state.permitState == PermitState.ACTIVE && state.granted,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("reject_queue_${item.id}"),
              ) {
                Text(SafeGuardianStrings.t(state.lang, "reject_item"))
              }
            }
          }
        }
      }
    }

    // 5 Health Checks + Quarantine Merge Gate (Section 2)
    GuardianCard(
      title = "Verifica 5 Check & Merge Quarantena",
      subtitle = "Tutti i 5 check verdi + approvazione branch_merge richiesti.",
      modifier = Modifier.onGloballyPositioned { coords ->
        onSectionPositioned(2, coords.positionInParent().y.roundToInt())
      },
    ) {
      checks.forEach { check ->
        val (icon, tint) = when (check.state) {
          CheckState.OK -> Icons.Default.CheckCircle to StatusOk
          CheckState.WARN -> Icons.Default.Warning to StatusWarn
          CheckState.BAD -> Icons.Default.Error to StatusBad
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(icon, contentDescription = check.title, tint = tint, modifier = Modifier.size(18.dp))
          Column {
            Text(check.title, style = MaterialTheme.typography.bodyMedium)
            Text(check.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      Button(
        onClick = onExecuteMerge,
        enabled = canMerge,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("execute_merge_button"),
      ) {
        Text(
          if (canMerge) SafeGuardianStrings.t(state.lang, "merge_btn")
          else SafeGuardianStrings.t(state.lang, "merge_blocked")
        )
      }
    }

    // Quick Navigation Shortcuts (Section 3)
    GuardianCard(
      title = "Moduli Safe Guardian",
      modifier = Modifier.onGloballyPositioned { coords ->
        onSectionPositioned(3, coords.positionInParent().y.roundToInt())
      },
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { onNavigate(ScreenRoute.WELCOME) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("shortcut_welcome"),
        ) { Text("Wizard 5 Step") }
        OutlinedButton(
          onClick = { onOpenOperationsTab(0) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("shortcut_watchdog"),
        ) { Text("Watchdog") }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { onOpenSecurityTab(2) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("shortcut_patches"),
        ) { Text("Patch & Pull") }
        OutlinedButton(
          onClick = { onOpenOperationsTab(3) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("shortcut_video"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Video Teaser")
        }
      }
    }
  }
}

@Composable
fun PermitsAndTiersScreen(
  state: SafeGuardianUiState,
  onSelectTier: (ProductTier) -> Unit,
  onSelectTimers: (Int, Int) -> Unit,
  onOpenUnlock: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Edizioni Prodotto: Safe Vault & Safe Web",
      subtitle = "Seleziona il profilo funzionale attivo sul dispositivo.",
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = state.productTier == ProductTier.BASE,
          onClick = { onSelectTier(ProductTier.BASE) },
          label = { Text(SafeGuardianStrings.t(state.lang, "tier_base")) },
          modifier = Modifier.testTag("select_tier_base"),
        )
        FilterChip(
          selected = state.productTier == ProductTier.PLUS,
          onClick = { onSelectTier(ProductTier.PLUS) },
          label = { Text(SafeGuardianStrings.t(state.lang, "tier_plus")) },
          modifier = Modifier.testTag("select_tier_plus"),
        )
      }
      Text(
        text = if (state.productTier == ProductTier.PLUS) {
          "Safe Web (Plus): include acquisizione guidata da Note Windows, appunti, markdown, screenshot e cancellazione sicura blindata."
        } else {
          "Safe Vault (Base): include permessi temporanei, connettori Master/Figli, patch cifrate, recovery e Watchdog."
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    GuardianCard(
      title = "Durata Permesso & Auto-Lock Inattività",
      subtitle = "Configura finestra permesso e blocco automatico per inattività.",
    ) {
      Text("Durata permesso: ${state.permitDurationMin} min", style = MaterialTheme.typography.bodyMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(3, 5, 10, 15).forEach { mins ->
          FilterChip(
            selected = state.permitDurationMin == mins,
            onClick = { onSelectTimers(mins, state.idleTimeoutMin) },
            label = { Text("${mins}m") },
            modifier = Modifier.testTag("permit_min_$mins"),
          )
        }
      }
      Text("Blocco inattività: ${state.idleTimeoutMin} min", style = MaterialTheme.typography.bodyMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1, 3, 5, 10).forEach { idle ->
          FilterChip(
            selected = state.idleTimeoutMin == idle,
            onClick = { onSelectTimers(state.permitDurationMin, idle) },
            label = { Text("${idle}m") },
            modifier = Modifier.testTag("idle_min_$idle"),
          )
        }
      }
      Button(
        onClick = onOpenUnlock,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("permits_unlock_btn"),
      ) {
        Text(SafeGuardianStrings.t(state.lang, "unlock_btn"))
      }
    }
  }
}

@Composable
fun WelcomeWizardScreen(
  state: SafeGuardianUiState,
  onSetStep: (Int) -> Unit,
  onUpdateConsents: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
  onSaveProfile: (String, String, String, String) -> Unit,
  onSaveCredentials: (String, String, String) -> Unit,
  onCompleteOnboarding: () -> Unit,
) {
  var firstName by remember(state.profile.firstName) { mutableStateOf(state.profile.firstName) }
  var lastName by remember(state.profile.lastName) { mutableStateOf(state.profile.lastName) }
  var email by remember(state.profile.email) { mutableStateOf(state.profile.email) }
  var organization by remember(state.profile.organization) { mutableStateOf(state.profile.organization) }
  var customPin by remember { mutableStateOf("") }
  var secQuestion by remember { mutableStateOf(state.secQuestionText) }
  var secAnswer by remember { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Wizard Configurazione (${state.welcomeStep}/5)",
      subtitle = "Percorso guidato: Video di benvenuto, Privacy/GDPR/Cookie, Funzionamento, Registrazione e Trasferimento dati.",
    ) {
      LinearProgressIndicator(
        progress = { state.welcomeStep / 5f },
        modifier = Modifier.fillMaxWidth(),
      )

      when (state.welcomeStep) {
        1 -> {
          Text("1. Video di Benvenuto · Safe Guardian", style = MaterialTheme.typography.titleMedium)
          Text(
            "Controllo remoto zero-segreti tra Cassaforte locale offline (ROI ARCHITECT) e pipeline di quarantena.",
            style = MaterialTheme.typography.bodyMedium,
          )
          VideoTeaserPlayerCard(state = state)
        }
        2 -> {
          Text("2. Privacy, GDPR, Policy Cookie & Watchdog", style = MaterialTheme.typography.titleMedium)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = state.consents.privacyAccepted,
              onCheckedChange = { onUpdateConsents(it, null, null, null) },
              modifier = Modifier.testTag("wizard_privacy_checkbox"),
            )
            Text("Accetto informativa Privacy locale (zero telemetria segreta)", style = MaterialTheme.typography.bodySmall)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = state.consents.gdprAccepted,
              onCheckedChange = { onUpdateConsents(null, it, null, null) },
              modifier = Modifier.testTag("wizard_gdpr_checkbox"),
            )
            Text("Acconsento al trattamento GDPR dei soli log tecnici sanitizzati", style = MaterialTheme.typography.bodySmall)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = state.consents.cookieAccepted,
              onCheckedChange = { onUpdateConsents(null, null, it, null) },
              modifier = Modifier.testTag("wizard_cookie_checkbox"),
            )
            Text("Accetto Policy Cookie tecnici essenziali e preferenze locali", style = MaterialTheme.typography.bodySmall)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = state.consents.watchdogAlertConsent,
              onCheckedChange = { onUpdateConsents(null, null, null, it) },
              modifier = Modifier.testTag("wizard_watchdog_checkbox"),
            )
            Text("Abilita alert tecnici al webmaster (Watchdog sola lettura)", style = MaterialTheme.typography.bodySmall)
          }
        }
        3 -> {
          Text("3. Come Funziona la Quarantena", style = MaterialTheme.typography.titleMedium)
          Text(
            "1) La Cassaforte resta offline.\n2) Il backend locale usa token effimeri (120s) e ping su canale dedicato.\n3) Ogni voce in coda richiede tua approvazione esplicita.",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
        4 -> {
          Text("4. Registrazione Operatore & Sicurezza", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("Nome") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_first_name_input"),
          )
          OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("Cognome") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_last_name_input"),
          )
          OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email operatore") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_email_input"),
          )
          OutlinedTextField(
            value = organization,
            onValueChange = { organization = it },
            label = { Text("Organizzazione / Team (opzionale)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_org_input"),
          )
          OutlinedTextField(
            value = customPin,
            onValueChange = { customPin = it },
            label = { Text("Imposta PIN dispositivo (opzionale se usi Biometria)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_pin_input"),
          )
          OutlinedTextField(
            value = secQuestion,
            onValueChange = { secQuestion = it },
            label = { Text("Domanda di sicurezza") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_sq_input"),
          )
          OutlinedTextField(
            value = secAnswer,
            onValueChange = { secAnswer = it },
            label = { Text("Risposta segreta") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("wizard_sa_input"),
          )
          OutlinedButton(
            onClick = {
              onSaveProfile(firstName, lastName, email, organization)
              onSaveCredentials(customPin, secQuestion, secAnswer)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("wizard_save_creds_btn"),
          ) { Text("Salva Registrazione & Hash Credenziali") }
        }
        5 -> {
          Text("5. Trasferimento Dati & Attivazione", style = MaterialTheme.typography.titleMedium)
          Text(
            "I file in ingresso transitano solo cifrati in AES-256-GCM nella cartella della singola repository. Completa per accedere alla Cassaforte.",
            style = MaterialTheme.typography.bodyMedium,
          )
          if (state.profile.email.isNotBlank()) {
            Text(
              text = "Operatore registrato: ${state.profile.firstName} ${state.profile.lastName} (${state.profile.email})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        OutlinedButton(
          onClick = { onSetStep(state.welcomeStep - 1) },
          enabled = state.welcomeStep > 1,
          modifier = Modifier.height(48.dp).testTag("wizard_prev_btn"),
        ) { Text("Indietro") }

        if (state.welcomeStep < 5) {
          Button(
            onClick = { onSetStep(state.welcomeStep + 1) },
            modifier = Modifier.height(48.dp).testTag("wizard_next_btn"),
          ) { Text("Avanti") }
        } else {
          Button(
            onClick = onCompleteOnboarding,
            modifier = Modifier.height(48.dp).testTag("wizard_finish_btn"),
          ) { Text("Completa & Vai a Home") }
        }
      }
    }
  }
}
