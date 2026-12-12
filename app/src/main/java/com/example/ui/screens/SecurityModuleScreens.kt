package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.SafeGuardianStrings
import com.example.model.ProductTier
import com.example.model.PullDecision
import com.example.model.SafeGuardianUiState
import com.example.ui.components.GuardianCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecurityHubScreen(
  state: SafeGuardianUiState,
  onSelectTab: (Int) -> Unit,
  onSelectTier: (ProductTier) -> Unit,
  onSelectTimers: (Int, Int) -> Unit,
  onOpenUnlock: () -> Unit,
  onStartPullWindow: () -> Unit,
  onRespondPull: (Boolean) -> Unit,
  onMarkRotated: (String) -> Unit,
  onReportDeviceLost: () -> Unit,
  onRequestCertRotation: () -> Unit,
) {
  val tabs = listOf(
    "Permessi & Edizioni",
    "Connettori",
    "Patch & Pull",
    "Token",
    "Recupero & Cert",
  )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      tabs.forEachIndexed { idx, label ->
        FilterChip(
          selected = state.securityTabIndex == idx,
          onClick = { onSelectTab(idx) },
          label = { Text(label, style = MaterialTheme.typography.bodySmall) },
          modifier = Modifier.testTag("security_tab_$idx"),
        )
      }
    }

    when (state.securityTabIndex) {
      0 -> PermitsAndTiersScreen(
        state = state,
        onSelectTier = onSelectTier,
        onSelectTimers = onSelectTimers,
        onOpenUnlock = onOpenUnlock,
      )
      1 -> ConnectorsScreen(state = state)
      2 -> EncryptedPatchesScreen(
        state = state,
        onStartPullWindow = onStartPullWindow,
        onRespondPull = onRespondPull,
      )
      3 -> TokenRotationScreen(
        state = state,
        onMarkRotated = onMarkRotated,
      )
      else -> RecoveryAndCertificateScreen(
        state = state,
        onReportDeviceLost = onReportDeviceLost,
        onRequestCertRotation = onRequestCertRotation,
      )
    }
  }
}

@Composable
fun ConnectorsScreen(state: SafeGuardianUiState) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Connettori su Due Livelli",
      subtitle = "Master offline nella Cassaforte · Figli confinati a un singolo scopo.",
    ) {
      if (state.masterConnector == null) {
        Text(
          text = "Nessun connettore caricato. Collega il backend locale oppure attiva Modalità Demo.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        val m = state.masterConnector
        GuardianCard(
          title = "MASTER · ${m.name}",
          subtitle = "Scope: ${m.scope} · ${m.endpoint}",
          accentColor = MaterialTheme.colorScheme.primary,
        ) {
          StatusPill(text = m.status.uppercase(), color = StatusOk)
        }
        state.childConnectors.forEach { child ->
          GuardianCard(
            title = "FIGLIO · ${child.name}",
            subtitle = "Parent: ${child.parentId} · Scope: ${child.scope}",
          ) {
            Text("Endpoint: ${child.endpoint}", style = MaterialTheme.typography.bodySmall)
            Text("Certificato: ${child.certFingerprint}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            StatusPill(text = child.status.uppercase(), color = StatusOk)
          }
        }
      }
    }
  }
}

@Composable
fun EncryptedPatchesScreen(
  state: SafeGuardianUiState,
  onStartPullWindow: () -> Unit,
  onRespondPull: (Boolean) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Flusso Richieste di Pull (Default-Deny)",
      subtitle = "Se nessuno risponde entro il timeout, la richiesta viene rifiutata di default.",
    ) {
      val statusColor = when (state.pullDecision) {
        PullDecision.APPROVED -> StatusOk
        PullDecision.REJECTED -> StatusBad
        PullDecision.AWAITING -> StatusWarn
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusPill(text = "PULL: ${state.pullDecision.name}", color = statusColor)
        if (state.pullResponseTimeoutSec > 0) {
          Text("Timeout: ${state.pullResponseTimeoutSec}s", style = MaterialTheme.typography.labelMedium, color = StatusWarn)
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { onRespondPull(false) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("pull_no_patch_btn"),
        ) { Text(SafeGuardianStrings.t(state.lang, "pull_no_patch")) }
        Button(
          onClick = { onRespondPull(true) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("pull_yes_patch_btn"),
        ) { Text(SafeGuardianStrings.t(state.lang, "pull_yes_patch")) }
      }
      OutlinedButton(
        onClick = onStartPullWindow,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pull_open_window_btn"),
      ) { Text("Avvia Finestra Attesa 15s (Test Default-Deny)") }
    }

    GuardianCard(
      title = "Cartelle Cifrate per Repository (AES-256-GCM)",
      subtitle = "Ogni repository mantiene una propria cartella cifrata isolata.",
    ) {
      if (state.patchFolders.isEmpty()) {
        Text("Nessuna cartella patch caricata.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        state.patchFolders.forEach { folder ->
          GuardianCard(
            title = folder.repo,
            subtitle = "${folder.folderPath} · ${folder.cipher}",
          ) {
            Text("Patch presenti: ${folder.patchCount} · Hash: ${folder.integrityHash}", style = MaterialTheme.typography.labelMedium)
            StatusPill(
              text = if (folder.pendingUpgrade) "UPGRADE PENDENTE" else "AGGIORNATA",
              color = if (folder.pendingUpgrade) StatusWarn else StatusOk,
            )
          }
        }
      }
    }
  }
}

@Composable
fun TokenRotationScreen(
  state: SafeGuardianUiState,
  onMarkRotated: (String) -> Unit,
) {
  GuardianCard(
    title = "Promemoria Rotazione Token",
    subtitle = "Segnalazione proattiva di token in scadenza o superiori alla soglia di anzianità.",
  ) {
    if (state.tokens.isEmpty()) {
      Text("Nessun token censito.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
      state.tokens.forEach { token ->
        val due = token.status == "rotation_due" || token.ageDays >= token.maxAgeDays
        GuardianCard(
          title = token.label,
          subtitle = "Connettore: ${token.connectorId} · Età: ${token.ageDays}/${token.maxAgeDays} giorni",
          accentColor = if (due) StatusWarn else StatusOk,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            StatusPill(text = if (due) "ROTAZIONE RICHIESTA" else "SANO", color = if (due) StatusWarn else StatusOk)
            Button(
              onClick = { onMarkRotated(token.id) },
              modifier = Modifier.height(48.dp).testTag("rotate_token_${token.id}"),
            ) { Text("Ruota Ora") }
          }
        }
      }
    }
  }
}

@Composable
fun RecoveryAndCertificateScreen(
  state: SafeGuardianUiState,
  onReportDeviceLost: () -> Unit,
  onRequestCertRotation: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GuardianCard(
      title = "Certificato Dispositivo & Smarrimento",
      subtitle = "In caso di perdita o cambio dispositivo, revoca i permessi attivi e rigenera previa riautenticazione.",
      accentColor = if (state.deviceCertRevoked) StatusBad else MaterialTheme.colorScheme.primary,
    ) {
      Text("Install ID: ${state.installId}", style = MaterialTheme.typography.labelMedium)
      Text("Fingerprint Certificato: ${state.deviceCertFingerprint}", style = MaterialTheme.typography.labelMedium)
      StatusPill(
        text = if (state.deviceCertRevoked) "CERTIFICATO REVOCATO" else "CERTIFICATO VALIDO",
        color = if (state.deviceCertRevoked) StatusBad else StatusOk,
      )
      Button(
        onClick = onReportDeviceLost,
        colors = ButtonDefaults.buttonColors(containerColor = StatusBad),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("report_device_lost_btn"),
      ) { Text("Segnala Dispositivo Perso & Revoca Tutto") }

      OutlinedButton(
        onClick = onRequestCertRotation,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("rotate_device_cert_btn"),
      ) { Text("Rigenera Certificato (Richiede Riautenticazione)") }
    }
  }
}
