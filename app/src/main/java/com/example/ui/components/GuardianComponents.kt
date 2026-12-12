package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.SafeGuardianStrings
import com.example.model.ProductTier
import com.example.model.SafeGuardianUiState
import com.example.model.ScreenRoute
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardianTopBar(
  state: SafeGuardianUiState,
  onOpenDrawer: () -> Unit,
  onNavigateBack: () -> Unit,
  onToggleTheme: () -> Unit,
  onSelectLang: (String) -> Unit,
  onEmergencyLock: () -> Unit,
) {
  TopAppBar(
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.surface,
      titleContentColor = MaterialTheme.colorScheme.onSurface,
    ),
    navigationIcon = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onOpenDrawer,
          modifier = Modifier.testTag("drawer_menu_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Apri menu Safe Guardian",
          )
        }
        if (state.currentScreen != ScreenRoute.HOME) {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("nav_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Torna indietro",
            )
          }
        }
      }
    },
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_safe_guardian_emblem_1797100642481),
          contentDescription = "Emblema Safe Guardian",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape),
        )
        Column {
          Text(
            text = SafeGuardianStrings.t(state.lang, "app_title"),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = if (state.productTier == ProductTier.PLUS) {
              SafeGuardianStrings.t(state.lang, "tier_plus")
            } else {
              SafeGuardianStrings.t(state.lang, "tier_base")
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
          )
        }
      }
    },
    actions = {
      // Language selector IT / EN in header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        TextButton(
          onClick = { onSelectLang("it") },
          modifier = Modifier.testTag("lang_it_button"),
        ) {
          Text(
            text = "IT",
            fontWeight = if (state.lang == "it") FontWeight.Bold else FontWeight.Normal,
            color = if (state.lang == "it") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(
          onClick = { onSelectLang("en") },
          modifier = Modifier.testTag("lang_en_button"),
        ) {
          Text(
            text = "EN",
            fontWeight = if (state.lang == "en") FontWeight.Bold else FontWeight.Normal,
            color = if (state.lang == "en") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      // Sun / Moon theme toggle
      IconButton(
        onClick = onToggleTheme,
        modifier = Modifier.testTag("theme_toggle_button"),
      ) {
        Icon(
          imageVector = if (state.darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
          contentDescription = if (state.darkTheme) "Attiva tema chiaro" else "Attiva tema scuro",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
      // Emergency Panic Lock button always reachable
      IconButton(
        onClick = onEmergencyLock,
        modifier = Modifier.testTag("emergency_panic_button"),
      ) {
        Icon(
          imageVector = Icons.Default.GppBad,
          contentDescription = SafeGuardianStrings.t(state.lang, "panic_btn"),
          tint = StatusBad,
        )
      }
    },
  )
}

@Composable
fun GuardianDrawerContent(
  state: SafeGuardianUiState,
  onSelectRoute: (ScreenRoute) -> Unit,
) {
  val items = listOf(
    ScreenRoute.HOME to SafeGuardianStrings.t(state.lang, "nav_home"),
    ScreenRoute.SECURITY to SafeGuardianStrings.t(state.lang, "nav_security"),
    ScreenRoute.OPERATIONS to SafeGuardianStrings.t(state.lang, "nav_operations"),
    ScreenRoute.SETTINGS to SafeGuardianStrings.t(state.lang, "nav_settings"),
    ScreenRoute.WELCOME to SafeGuardianStrings.t(state.lang, "nav_welcome"),
  )

  ModalDrawerSheet(
    drawerContainerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .padding(16.dp)
        .verticalScroll(rememberScrollState()),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_safe_guardian_emblem_1797100642481),
          contentDescription = "Safe Guardian",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape),
        )
        Column {
          Text("SAFE GUARDIAN", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
          Text(
            text = "v${state.widgetVersion} · ${if (state.demoMode) "DEMO" else "PROD"}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      HorizontalDivider()
      Spacer(Modifier.height(8.dp))

      items.forEach { (route, label) ->
        NavigationDrawerItem(
          label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
          selected = state.currentScreen == route,
          onClick = { onSelectRoute(route) },
          modifier = Modifier.testTag("drawer_item_${route.routeKey}"),
        )
      }
    }
  }
}

@Composable
fun GuardianCard(
  title: String? = null,
  subtitle: String? = null,
  accentColor: Color = MaterialTheme.colorScheme.outline,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (title != null) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      }
      if (subtitle != null) {
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      content()
    }
  }
}

@Composable
fun StatusPill(
  text: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = color.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = color,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun CookieConsentBanner(
  lang: String,
  onAcceptCookie: () -> Unit,
  onOpenPrivacy: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    tonalElevation = 6.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp)
      .testTag("cookie_consent_banner"),
    shape = RoundedCornerShape(14.dp),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Security,
        contentDescription = "Consenso Privacy e Cookie",
        tint = MaterialTheme.colorScheme.primary,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = SafeGuardianStrings.t(lang, "cookie_msg"),
          style = MaterialTheme.typography.bodySmall,
        )
      }
      TextButton(
        onClick = onOpenPrivacy,
        modifier = Modifier.testTag("cookie_privacy_link"),
      ) {
        Text("GDPR")
      }
      Button(
        onClick = onAcceptCookie,
        modifier = Modifier.testTag("cookie_accept_button"),
      ) {
        Text(SafeGuardianStrings.t(lang, "cookie_accept"))
      }
    }
  }
}

@Composable
fun ChallengeVerificationDialog(
  state: SafeGuardianUiState,
  onDismiss: () -> Unit,
  onSubmitPin: (String, String) -> Unit,
  onTriggerBiometric: () -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  var secAnswer by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
          text = when (state.challengePurpose) {
            "rotate_cert" -> "Riautenticazione Rotazione Certificato"
            else -> "Sfida Sicurezza Cassaforte"
          },
          style = MaterialTheme.typography.titleMedium,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = if (state.demoMode) {
            "Modalità Demo attiva (fixture da dry_test_seed.json). Inserisci PIN dispositivo o usa Biometria."
          } else {
            "Verifica reale richiesta: conferma tramite impronta/volto OS oppure inserisci il PIN configurato nel Wizard."
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.failedAttempts > 0) {
          Text(
            text = "Tentativi falliti: ${state.failedAttempts}/3",
            style = MaterialTheme.typography.labelMedium,
            color = StatusWarn,
          )
        }
        OutlinedTextField(
          value = pin,
          onValueChange = { pin = it },
          label = { Text("PIN Sicurezza (6+ cifre)") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("challenge_pin_input"),
        )
        if (state.hasSecurityQuestion) {
          OutlinedTextField(
            value = secAnswer,
            onValueChange = { secAnswer = it },
            label = { Text(state.secQuestionText) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("challenge_sec_answer_input"),
          )
        }
        OutlinedButton(
          onClick = onTriggerBiometric,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("challenge_biometric_button"),
        ) {
          Icon(Icons.Default.Fingerprint, contentDescription = "Verifica biometrica", tint = MaterialTheme.colorScheme.primary)
          Spacer(Modifier.width(8.dp))
          Text("Verifica Biometrica / Schermo")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmitPin(pin, secAnswer) },
        modifier = Modifier.testTag("challenge_submit_button"),
      ) {
        Text("Conferma")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("challenge_cancel_button"),
      ) {
        Text("Annulla")
      }
    },
  )
}

@Composable
fun StatusBannerBar(
  message: String,
  onDismiss: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer,
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp)
      .testTag("status_banner"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
      IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
        Icon(Icons.Default.Close, contentDescription = "Chiudi avviso", modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
fun GuardianBottomNavBar(
  state: SafeGuardianUiState,
  onNavigate: (ScreenRoute) -> Unit,
  onOpenNavigatorMenu: () -> Unit,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp,
    modifier = Modifier.testTag("guardian_bottom_nav_bar"),
  ) {
    val itemColors = NavigationBarItemDefaults.colors(
      selectedIconColor = MaterialTheme.colorScheme.primary,
      selectedTextColor = MaterialTheme.colorScheme.primary,
      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    )
    NavigationBarItem(
      selected = state.currentScreen == ScreenRoute.HOME,
      onClick = { onNavigate(ScreenRoute.HOME) },
      icon = { Icon(Icons.Default.Home, contentDescription = SafeGuardianStrings.t(state.lang, "nav_bar_home")) },
      label = { Text(SafeGuardianStrings.t(state.lang, "nav_bar_home"), maxLines = 1) },
      colors = itemColors,
      modifier = Modifier.testTag("bottom_nav_home"),
    )
    NavigationBarItem(
      selected = state.currentScreen == ScreenRoute.SECURITY,
      onClick = { onNavigate(ScreenRoute.SECURITY) },
      icon = { Icon(Icons.Default.Security, contentDescription = SafeGuardianStrings.t(state.lang, "nav_bar_security")) },
      label = { Text(SafeGuardianStrings.t(state.lang, "nav_bar_security"), maxLines = 1) },
      colors = itemColors,
      modifier = Modifier.testTag("bottom_nav_security"),
    )
    NavigationBarItem(
      selected = state.currentScreen == ScreenRoute.OPERATIONS,
      onClick = { onNavigate(ScreenRoute.OPERATIONS) },
      icon = { Icon(Icons.Default.Build, contentDescription = SafeGuardianStrings.t(state.lang, "nav_bar_operations")) },
      label = { Text(SafeGuardianStrings.t(state.lang, "nav_bar_operations"), maxLines = 1) },
      colors = itemColors,
      modifier = Modifier.testTag("bottom_nav_operations"),
    )
    NavigationBarItem(
      selected = state.currentScreen in setOf(ScreenRoute.SETTINGS, ScreenRoute.WELCOME),
      onClick = onOpenNavigatorMenu,
      icon = { Icon(Icons.Default.Explore, contentDescription = SafeGuardianStrings.t(state.lang, "nav_bar_navigator")) },
      label = { Text(SafeGuardianStrings.t(state.lang, "nav_bar_navigator"), maxLines = 1) },
      colors = itemColors,
      modifier = Modifier.testTag("bottom_nav_navigator"),
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuardianFooter(
  lang: String,
  onOpenContacts: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onOpenCookies: () -> Unit,
  onOpenDeleteAccount: () -> Unit,
  onOpenRoiArchitect: () -> Unit = {},
) {
  Spacer(Modifier.height(14.dp))
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("guardian_footer"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = SafeGuardianStrings.t(lang, "footer_title"),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        TextButton(
          onClick = onOpenContacts,
          modifier = Modifier.testTag("footer_contacts_btn"),
        ) {
          Text(SafeGuardianStrings.t(lang, "footer_contacts"))
        }
        TextButton(
          onClick = onOpenPrivacy,
          modifier = Modifier.testTag("footer_privacy_btn"),
        ) {
          Text(SafeGuardianStrings.t(lang, "footer_privacy"))
        }
        TextButton(
          onClick = onOpenCookies,
          modifier = Modifier.testTag("footer_cookies_btn"),
        ) {
          Text(SafeGuardianStrings.t(lang, "footer_cookies"))
        }
        TextButton(
          onClick = onOpenDeleteAccount,
          colors = ButtonDefaults.textButtonColors(contentColor = StatusBad),
          modifier = Modifier.testTag("footer_delete_account_btn"),
        ) {
          Text(SafeGuardianStrings.t(lang, "footer_delete_account"))
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Sviluppata da Giovanni Burdi · Fondatore di The ROI Architect™",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "© 2026 Giovanni Burdi · Tutti i diritti riservati",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        TextButton(
          onClick = onOpenRoiArchitect,
          modifier = Modifier.testTag("footer_roi_architect_btn"),
        ) {
          Text("The ROI Architect™")
        }
      }
    }
  }
}

@Composable
fun FooterContactsDialog(
  onDismiss: () -> Unit,
  onOpenVideoModule: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Contatti & Referente Master", style = MaterialTheme.typography.titleMedium) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("The ROI Architect™ · Safe Guardian Security Suite", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("Referente: Giovanni Burdi", style = MaterialTheme.typography.bodyMedium)
        Text("Telefono / WhatsApp: +39 352 2101404", style = MaterialTheme.typography.bodyMedium)
        Text("Email: gianniburdi@gmail.com", style = MaterialTheme.typography.bodyMedium)
      }
    },
    confirmButton = {
      Button(onClick = onOpenVideoModule, modifier = Modifier.testTag("contacts_dialog_video_btn")) {
        Text("Apri Video & Manuale")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Chiudi") }
    },
  )
}

@Composable
fun FooterPrivacyGdprDialog(
  state: SafeGuardianUiState,
  onUpdateConsents: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Privacy, GDPR & Policy Cookie", style = MaterialTheme.typography.titleMedium) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Consensi salvati esclusivamente in locale sotto prefisso sg_*.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = state.consents.privacyAccepted,
            onCheckedChange = { onUpdateConsents(it, null, null, null) },
            modifier = Modifier.testTag("footer_privacy_chk"),
          )
          Text("Informativa Privacy Locale", style = MaterialTheme.typography.bodySmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = state.consents.gdprAccepted,
            onCheckedChange = { onUpdateConsents(null, it, null, null) },
            modifier = Modifier.testTag("footer_gdpr_chk"),
          )
          Text("Consenso GDPR Log Tecnici Sanitizzati", style = MaterialTheme.typography.bodySmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = state.consents.cookieAccepted,
            onCheckedChange = { onUpdateConsents(null, null, it, null) },
            modifier = Modifier.testTag("footer_cookie_chk"),
          )
          Text("Policy Cookie Essenziali Locali", style = MaterialTheme.typography.bodySmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(
            checked = state.consents.watchdogAlertConsent,
            onCheckedChange = { onUpdateConsents(null, null, null, it) },
            modifier = Modifier.testTag("footer_watchdog_chk"),
          )
          Text("Alert Tecnici Watchdog", style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss, modifier = Modifier.testTag("footer_privacy_close_btn")) {
        Text("Salva & Chiudi")
      }
    },
  )
}

@Composable
fun FooterDeleteAccountDialog(
  lang: String,
  onConfirmWipe: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = StatusBad) },
    title = { Text(SafeGuardianStrings.t(lang, "delete_account_title"), style = MaterialTheme.typography.titleMedium) },
    text = {
      Text(
        text = SafeGuardianStrings.t(lang, "delete_account_msg"),
        style = MaterialTheme.typography.bodySmall,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirmWipe,
        colors = ButtonDefaults.buttonColors(containerColor = StatusBad),
        modifier = Modifier.testTag("confirm_delete_account_btn"),
      ) {
        Text(SafeGuardianStrings.t(lang, "delete_account_confirm"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Annulla") }
    },
  )
}
