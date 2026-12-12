package com.example.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.i18n.SafeGuardianStrings
import com.example.model.ProductTier
import com.example.model.SafeGuardianUiState
import com.example.model.ScreenRoute
import com.example.model.WatchdogSeverity
import com.example.ui.components.GuardianCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperationsHubScreen(
  state: SafeGuardianUiState,
  onSelectTab: (Int) -> Unit,
  onSimulateTunnelDrop: () -> Unit,
  onApplyValidUpdate: () -> Unit,
  onTestAtomicRollback: () -> Unit,
  onBlindWipe: (String) -> Unit,
  onSendReport: (String, String, String) -> Unit,
) {
  val tabs = listOf(
    "Watchdog & Rollback",
    "Safe Web Plus",
    "Report & Audit",
    "Manuale & Video",
  )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      tabs.forEachIndexed { idx, label ->
        FilterChip(
          selected = state.operationsTabIndex == idx,
          onClick = { onSelectTab(idx) },
          label = { Text(label, style = MaterialTheme.typography.bodySmall) },
          modifier = Modifier.testTag("operations_tab_$idx"),
        )
      }
    }

    when (state.operationsTabIndex) {
      0 -> WatchdogScreen(
        state = state,
        onSimulateTunnelDrop = onSimulateTunnelDrop,
        onApplyValidUpdate = onApplyValidUpdate,
        onTestAtomicRollback = onTestAtomicRollback,
      )
      1 -> PlusImportScreen(
        state = state,
        onBlindWipe = onBlindWipe,
      )
      2 -> {
        ReportsScreen(state = state, onSendReport = onSendReport)
        AuditLogScreen(state = state)
      }
      else -> {
        VideoTeaserPlayerCard(state = state)
        ManualScreen()
      }
    }
  }
}

@Composable
fun WatchdogScreen(
  state: SafeGuardianUiState,
  onSimulateTunnelDrop: () -> Unit,
  onApplyValidUpdate: () -> Unit,
  onTestAtomicRollback: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Console Desktop Watchdog (Sola Lettura)",
      subtitle = "ROI Architect · Aether Workstation — monitora 3 livelli di gravità senza mai leggere chiavi.",
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Widget: v${state.widgetVersion}", style = MaterialTheme.typography.labelMedium)
        Text("Cassaforte: v${state.vaultVersion}", style = MaterialTheme.typography.labelMedium)
      }
      Button(
        onClick = onApplyValidUpdate,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("watchdog_valid_update_btn"),
      ) { Text(SafeGuardianStrings.t(state.lang, "atomic_update_btn")) }

      OutlinedButton(
        onClick = onTestAtomicRollback,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("watchdog_rollback_test_btn"),
      ) { Text(SafeGuardianStrings.t(state.lang, "atomic_rollback_btn")) }

      Button(
        onClick = onSimulateTunnelDrop,
        colors = ButtonDefaults.buttonColors(containerColor = StatusBad),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("watchdog_tunnel_drop_btn"),
      ) { Text("Simula Caduta Tunnel (Alert Out-of-Band)") }
    }

    GuardianCard(
      title = "Eventi Watchdog Emessi (${state.watchdogAlerts.size})",
      subtitle = "Critico (Push + Email immediato) · Avviso · Informativo",
    ) {
      if (state.watchdogAlerts.isEmpty()) {
        Text("Nessuna anomalia rilevata.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        state.watchdogAlerts.forEach { alert ->
          val sevColor = when (alert.severity) {
            WatchdogSeverity.CRITICAL -> StatusBad
            WatchdogSeverity.WARNING -> StatusWarn
            WatchdogSeverity.INFO -> StatusOk
          }
          GuardianCard(
            title = "${alert.severity.name} · ${alert.code}",
            subtitle = "${alert.ts} · Canale: ${alert.channel}",
            accentColor = sevColor,
          ) {
            Text(alert.message, style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }
  }
}

@Composable
fun ReportsScreen(
  state: SafeGuardianUiState,
  onSendReport: (String, String, String) -> Unit,
) {
  var connectorName by remember { mutableStateOf("Safe-Link Deploy Child") }
  var errorCode by remember { mutableStateOf("SG-TUNNEL-502") }
  var note by remember { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Report Errori Sanitizzato al Webmaster",
      subtitle = "Invia solo ID installazione, versione, nome connettore, codice errore e timestamp. Mai chiavi o dati Cassaforte.",
    ) {
      OutlinedTextField(
        value = connectorName,
        onValueChange = { connectorName = it },
        label = { Text("Connettore (solo nome)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("report_connector_input"),
      )
      OutlinedTextField(
        value = errorCode,
        onValueChange = { errorCode = it },
        label = { Text("Codice Errore") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("report_code_input"),
      )
      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Nota diagnostica (eventuali segreti vengono auto-rimossi)") },
        modifier = Modifier.fillMaxWidth().testTag("report_note_input"),
      )
      Button(
        onClick = { onSendReport(connectorName, errorCode, note); note = "" },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("report_send_btn"),
      ) { Text("Invia Report Tecnico Sanitizzato") }
    }

    if (state.sanitizedReports.isNotEmpty()) {
      GuardianCard(title = "Report Inviati (${state.sanitizedReports.size})") {
        state.sanitizedReports.forEach { rep ->
          Text(
            text = "[${rep.timestamp}] ${rep.errorCode} · ${rep.connectorName} · ${rep.installId} (${rep.version})",
            style = MaterialTheme.typography.labelMedium,
          )
          if (rep.note.isNotBlank()) {
            Text(
              text = rep.note,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PlusImportScreen(
  state: SafeGuardianUiState,
  onBlindWipe: (String) -> Unit,
) {
  GuardianCard(
    title = "Safe Web (Plus) · Acquisizione & Cancellazione Blindata",
    subtitle = "Importazione guidata da cartelle/Note Windows, appunti, markdown e screenshot con anteprima redatta.",
  ) {
    if (state.productTier != ProductTier.PLUS) {
      StatusPill(text = "RISERVATO A SAFE WEB (PLUS)", color = StatusWarn)
      Text(
        "Passa all'edizione Safe Web (Plus) in Permessi & Versioni per abilitare l'acquisizione guidata.",
        style = MaterialTheme.typography.bodyMedium,
      )
    } else if (state.plusImports.isEmpty()) {
      Text(
        "Nessun riferimento importato. Attiva la Modalità Demo o avvia acquisizione dal backend locale.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      if (state.plusClipboardPreview.isNotBlank()) {
        GuardianCard(title = "Anteprima Appunti", subtitle = "Solo conferma operatore") {
          Text(state.plusClipboardPreview, style = MaterialTheme.typography.labelMedium)
        }
      }
      if (state.plusScreenshotSummary.isNotBlank()) {
        GuardianCard(title = "Riepilogo Screenshot", subtitle = "Scansione redatta") {
          Text(state.plusScreenshotSummary, style = MaterialTheme.typography.bodySmall)
        }
      }
      state.plusImports.forEach { item ->
        GuardianCard(
          title = "${item.kind.uppercase()} · ${item.source}",
          accentColor = if (item.wiped) StatusOk else StatusWarn,
        ) {
          Text(item.preview, style = MaterialTheme.typography.labelMedium)
          Button(
            onClick = { onBlindWipe(item.source) },
            enabled = !item.wiped,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("plus_blind_wipe_btn"),
          ) { Text(if (item.wiped) "Cancellazione Blindata Completata" else "Conferma & Cancella Sicuro (Blind Wipe)") }
        }
      }
    }
  }
}

@Composable
fun AuditLogScreen(state: SafeGuardianUiState) {
  GuardianCard(
    title = "Storico Audit Sanitizzato (${state.auditLog.size})",
    subtitle = "Ogni tentativo di sblocco, lockout, emergenza, revoca o rollback viene registrato.",
  ) {
    state.auditLog.forEach { ev ->
      Text(
        text = "[${ev.ts}] ${ev.action} — ${ev.detail}",
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}

@Composable
fun ManualScreen() {
  GuardianCard(
    title = "Manuale Operativo Safe Guardian",
    subtitle = "Regole di funzionamento verificate tra front-end, Android e Cassaforte.",
  ) {
    Text(
      text = "1. Stato iniziale sempre chiuso (nessun permesso attivo).\n" +
        "2. Sblocco reale via PIN configurato o Biometria OS; 3 errori bloccano il widget in modo persistente.\n" +
        "3. Nessuna voce di coda viene approvata in automatico.\n" +
        "4. La cancellazione dati elimina esclusivamente le chiavi con prefisso sg_*.\n" +
        "5. In caso di perdita del dispositivo, revocare subito certificato e permessi.",
      style = MaterialTheme.typography.bodyMedium,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndWipeScreen(
  state: SafeGuardianUiState,
  onToggleDemo: (Boolean) -> Unit,
  onToggleNavigator: (Boolean) -> Unit,
  onToggleNavigatorLocked: (Boolean) -> Unit,
  onDictatePhrase: ((String) -> Unit) -> Unit,
  onAddVoiceCommand: (String, ScreenRoute, Int?) -> Unit,
  onDeleteVoiceCommand: (String) -> Unit,
  onWipeSgOnly: () -> Unit,
) {
  var draftPhrase by remember { mutableStateOf("") }
  var selectedTargetIndex by remember { mutableStateOf(0) }

  val targets = listOf(
    Triple("Home · Stato Cassaforte", ScreenRoute.HOME, 0),
    Triple("Home · Coda Operativa", ScreenRoute.HOME, 1),
    Triple("Home · 5 Check & Merge", ScreenRoute.HOME, 2),
    Triple("Sicurezza · Permessi & Edizioni", ScreenRoute.SECURITY, 0),
    Triple("Sicurezza · Connettori", ScreenRoute.SECURITY, 1),
    Triple("Sicurezza · Patch & Pull", ScreenRoute.SECURITY, 2),
    Triple("Sicurezza · Token", ScreenRoute.SECURITY, 3),
    Triple("Sicurezza · Recupero", ScreenRoute.SECURITY, 4),
    Triple("Operazioni · Watchdog", ScreenRoute.OPERATIONS, 0),
    Triple("Operazioni · Safe Web Plus", ScreenRoute.OPERATIONS, 1),
    Triple("Operazioni · Report & Audit", ScreenRoute.OPERATIONS, 2),
    Triple("Operazioni · Manuale & Video", ScreenRoute.OPERATIONS, 3),
    Triple("Impostazioni & Voce", ScreenRoute.SETTINGS, null),
    Triple("Benvenuto · Wizard 5 Step", ScreenRoute.WELCOME, null),
  )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Navigator & Modalità Demo",
      subtitle = "Controlla la visibilità e il blocco del pulsante Navigator flottante.",
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = SafeGuardianStrings.t(state.lang, "nav_toggle_label"),
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = state.navigatorEnabled,
          onCheckedChange = onToggleNavigator,
          modifier = Modifier.testTag("settings_navigator_switch"),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = SafeGuardianStrings.t(state.lang, "nav_lock_pos"),
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = state.navigatorLocked,
          onCheckedChange = onToggleNavigatorLocked,
          modifier = Modifier.testTag("settings_navigator_lock_switch"),
        )
      }
      Button(
        onClick = { onToggleDemo(!state.demoMode) },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_toggle_demo_btn"),
      ) {
        Text(if (state.demoMode) "Disattiva Modalità Demo" else SafeGuardianStrings.t(state.lang, "load_seed_btn"))
      }
    }

    GuardianCard(
      title = SafeGuardianStrings.t(state.lang, "voice_title"),
      subtitle = "Associa una frase vocale a una vista o container e attivala dal microfono del Navigator.",
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = draftPhrase,
          onValueChange = { draftPhrase = it },
          label = { Text(SafeGuardianStrings.t(state.lang, "voice_phrase_hint")) },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("voice_phrase_input"),
        )
        Spacer(Modifier.width(8.dp))
        IconButton(
          onClick = { onDictatePhrase { dictated -> draftPhrase = dictated } },
          modifier = Modifier.testTag("voice_dictate_btn"),
        ) {
          Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = "Detta frase vocale",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        targets.forEachIndexed { idx, (label, _, _) ->
          FilterChip(
            selected = selectedTargetIndex == idx,
            onClick = { selectedTargetIndex = idx },
            label = { Text(label, style = MaterialTheme.typography.bodySmall) },
            modifier = Modifier.testTag("voice_target_chip_$idx"),
          )
        }
      }

      Button(
        onClick = {
          val target = targets[selectedTargetIndex]
          onAddVoiceCommand(draftPhrase, target.second, target.third)
          draftPhrase = ""
        },
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("voice_add_btn"),
      ) {
        Text(SafeGuardianStrings.t(state.lang, "voice_add_btn"))
      }

      if (state.voiceCommands.isNotEmpty()) {
        state.voiceCommands.forEach { cmd ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("\"${cmd.phrase}\"", style = MaterialTheme.typography.labelLarge)
              Text(
                text = "Destinazione: ${cmd.targetRoute.routeKey}" + (cmd.sectionIndex?.let { " (Area #$it)" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onDeleteVoiceCommand(cmd.id) },
              modifier = Modifier.testTag("voice_del_${cmd.id}"),
            ) {
              Icon(Icons.Default.Delete, contentDescription = "Elimina comando vocale", tint = StatusBad)
            }
          }
        }
      }
    }

    GuardianCard(
      title = "Cancellazione Mirata",
      subtitle = "Rimuove esclusivamente le chiavi con prefisso sg_* lasciando intatto ogni altro dato esterno.",
      accentColor = StatusBad,
    ) {
      Button(
        onClick = onWipeSgOnly,
        colors = ButtonDefaults.buttonColors(containerColor = StatusBad),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("wipe_sg_only_btn"),
      ) {
        Text(SafeGuardianStrings.t(state.lang, "wipe_sg_btn"))
      }
    }
  }
}

@Composable
fun VideoTeaserPlayerCard(state: SafeGuardianUiState) {
  var videoError by remember { mutableStateOf(false) }

  GuardianCard(
    title = SafeGuardianStrings.t(state.lang, "video_title"),
    subtitle = "Asset di riferimento integrato (gb_video_teaser_e0c695.mp4)",
  ) {
    if (videoError) {
      Text(
        text = SafeGuardianStrings.t(state.lang, "video_missing"),
        style = MaterialTheme.typography.bodyMedium,
        color = StatusWarn,
        modifier = Modifier.testTag("video_fallback_message"),
      )
    } else {
      AndroidView(
        factory = { ctx ->
          VideoView(ctx).apply {
            val uri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.gb_video_teaser_e0c695}")
            val controller = MediaController(ctx)
            controller.setAnchorView(this)
            setMediaController(controller)
            setVideoURI(uri)
            setOnErrorListener { _, _, _ ->
              videoError = true
              true
            }
            setOnPreparedListener { mp ->
              mp.isLooping = true
              seekTo(1)
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp)
          .testTag("teaser_video_player"),
      )
    }
  }
}

@Composable
fun ContactAndVideoScreen(state: SafeGuardianUiState) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    VideoTeaserPlayerCard(state = state)

    GuardianCard(
      title = "Referente Master & Supporto Tecnico",
      subtitle = "The ROI Architect™ · Safe Guardian Security Suite",
    ) {
      Text("Referente: Giovanni Burdi", style = MaterialTheme.typography.bodyMedium)
      Text("Telefono / WhatsApp: +39 352 2101404", style = MaterialTheme.typography.bodyMedium)
      Text("Email: gianniburdi@gmail.com", style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
fun PrivacyAndGdprScreen(
  state: SafeGuardianUiState,
  onUpdateConsents: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
) {
  GuardianCard(
    title = "Conformità Privacy, GDPR & Cookie",
    subtitle = "Consensi obbligatori salvati localmente sotto prefisso sg_*.",
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Checkbox(
        checked = state.consents.privacyAccepted,
        onCheckedChange = { onUpdateConsents(it, null, null, null) },
        modifier = Modifier.testTag("privacy_accept_chk"),
      )
      Text("Informativa Privacy Locale", style = MaterialTheme.typography.bodyMedium)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      Checkbox(
        checked = state.consents.gdprAccepted,
        onCheckedChange = { onUpdateConsents(null, it, null, null) },
        modifier = Modifier.testTag("gdpr_accept_chk"),
      )
      Text("Consenso GDPR Log Tecnici Sanitizzati", style = MaterialTheme.typography.bodyMedium)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      Checkbox(
        checked = state.consents.cookieAccepted,
        onCheckedChange = { onUpdateConsents(null, null, it, null) },
        modifier = Modifier.testTag("cookie_accept_chk"),
      )
      Text("Preferenze Cookie Essenziali", style = MaterialTheme.typography.bodyMedium)
    }
  }
}
