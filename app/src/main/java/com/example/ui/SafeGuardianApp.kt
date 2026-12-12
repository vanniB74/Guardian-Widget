package com.example.ui

import android.Manifest
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ScreenRoute
import com.example.ui.components.ChallengeVerificationDialog
import com.example.ui.components.CookieConsentBanner
import com.example.ui.components.FloatingNavigatorOrb
import com.example.ui.components.FooterContactsDialog
import com.example.ui.components.FooterDeleteAccountDialog
import com.example.ui.components.FooterPrivacyGdprDialog
import com.example.ui.components.GuardianDrawerContent
import com.example.ui.components.GuardianFooter
import com.example.ui.components.GuardianTopBar
import com.example.ui.components.MatrixCodeBackground
import com.example.ui.components.RoiArchitectFixedDrawer
import com.example.ui.components.StatusBannerBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OperationsHubScreen
import com.example.ui.screens.SecurityHubScreen
import com.example.ui.screens.SettingsAndWipeScreen
import com.example.ui.screens.WelcomeWizardScreen
import com.example.ui.theme.SafeGuardianTheme
import kotlinx.coroutines.launch

@Composable
fun SafeGuardianApp(
  viewModel: SafeGuardianViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val scrollState = rememberScrollState()
  val homeSectionOffsets = remember { mutableStateMapOf<Int, Int>() }

  var pendingVoiceCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
  var showVoiceFallbackDialog by remember { mutableStateOf(false) }
  var voiceFallbackInput by remember { mutableStateOf("") }
  var showFooterContactsDialog by remember { mutableStateOf(false) }
  var showFooterPrivacyDialog by remember { mutableStateOf(false) }
  var showFooterDeleteAccountDialog by remember { mutableStateOf(false) }
  var roiDrawerOpen by remember { mutableStateOf(false) }

  @Suppress("DEPRECATION")
  val deviceCredentialLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
      viewModel.submitVerification(pinInput = "", biometricVerifiedByOs = true)
    } else {
      viewModel.submitVerification(pinInput = "", biometricVerifiedByOs = false)
    }
  }

  val speechLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    viewModel.setVoiceListening(false)
    if (result.resultCode == Activity.RESULT_OK) {
      val spoken = result.data
        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        ?.firstOrNull()
        .orEmpty()
      if (spoken.isNotBlank()) {
        val cb = pendingVoiceCallback
        pendingVoiceCallback = null
        if (cb != null) cb(spoken) else viewModel.executeVoicePhrase(spoken)
      }
    }
  }

  fun launchSpeechRecognizerOrFallback() {
    val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (state.lang == "en") "en-US" else "it-IT")
      putExtra(RecognizerIntent.EXTRA_PROMPT, "Pronuncia un comando Safe Guardian")
    }
    if (speechIntent.resolveActivity(context.packageManager) != null) {
      viewModel.setVoiceListening(true)
      speechLauncher.launch(speechIntent)
    } else {
      viewModel.setVoiceListening(false)
      showVoiceFallbackDialog = true
    }
  }

  val audioPermLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      launchSpeechRecognizerOrFallback()
    } else {
      viewModel.setVoiceListening(false)
      pendingVoiceCallback = null
    }
  }

  fun startVoiceFlow(customCallback: ((String) -> Unit)? = null) {
    pendingVoiceCallback = customCallback
    val hasPerm = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPerm) {
      launchSpeechRecognizerOrFallback()
    } else {
      audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  LaunchedEffect(state.homeScrollTargetIndex, state.currentScreen) {
    val targetIdx = state.homeScrollTargetIndex
    if (state.currentScreen == ScreenRoute.HOME && targetIdx != null) {
      val y = homeSectionOffsets[targetIdx]
      if (y != null) {
        scrollState.animateScrollTo(y)
        viewModel.consumeHomeScrollTarget()
      }
    }
  }

  BackHandler(enabled = drawerState.isOpen || roiDrawerOpen || state.currentScreen != ScreenRoute.HOME) {
    when {
      drawerState.isOpen -> scope.launch { drawerState.close() }
      roiDrawerOpen -> roiDrawerOpen = false
      else -> viewModel.navigateBack()
    }
  }

  SafeGuardianTheme(darkTheme = state.darkTheme) {
    ModalNavigationDrawer(
      drawerState = drawerState,
      drawerContent = {
        GuardianDrawerContent(
          state = state,
          onSelectRoute = { route ->
            viewModel.navigateTo(route)
            scope.launch { drawerState.close() }
          },
        )
      },
    ) {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
          GuardianTopBar(
            state = state,
            onOpenDrawer = { scope.launch { drawerState.open() } },
            onNavigateBack = { viewModel.navigateBack() },
            onToggleTheme = { viewModel.toggleTheme() },
            onSelectLang = { viewModel.setLanguage(it) },
            onEmergencyLock = { viewModel.emergencyLock() },
          )
        },
        bottomBar = {
          if (!state.consents.cookieBannerDismissed) {
            CookieConsentBanner(
              lang = state.lang,
              onAcceptCookie = {
                viewModel.updateConsents(cookie = true, bannerDismissed = true)
              },
              onOpenPrivacy = { showFooterPrivacyDialog = true },
            )
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding),
        ) {
          // Subtle falling green Matrix code background (letters & numbers, non-invasive)
          MatrixCodeBackground(
            darkTheme = state.darkTheme,
            modifier = Modifier.fillMaxSize(),
          )

          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            ) {
              state.lastStatusBanner?.let { msg ->
                StatusBannerBar(
                  message = msg,
                  onDismiss = { viewModel.clearStatusBanner() },
                )
              }

              when (state.currentScreen) {
                ScreenRoute.HOME -> HomeScreen(
                  state = state,
                  checks = viewModel.computeSecurityChecks(),
                  canMerge = viewModel.canExecuteMerge(),
                  onOpenUnlock = { viewModel.openChallengeDialog("unlock") },
                  onEmergencyLock = { viewModel.emergencyLock() },
                  onToggleDemo = { viewModel.toggleDemoMode(it) },
                  onDecideQueue = { id, approve -> viewModel.decideQueueItem(id, approve) },
                  onExecuteMerge = { viewModel.executeQuarantineMerge() },
                  onNavigate = { viewModel.navigateTo(it) },
                  onOpenSecurityTab = { viewModel.selectSecurityTab(it) },
                  onOpenOperationsTab = { viewModel.selectOperationsTab(it) },
                  onSectionPositioned = { idx, y -> homeSectionOffsets[idx] = y },
                )
                ScreenRoute.SECURITY -> SecurityHubScreen(
                  state = state,
                  onSelectTab = { viewModel.selectSecurityTab(it) },
                  onSelectTier = { viewModel.setProductTier(it) },
                  onSelectTimers = { permit, idle -> viewModel.updateTimers(permit, idle) },
                  onOpenUnlock = { viewModel.openChallengeDialog("unlock") },
                  onStartPullWindow = { viewModel.startPullChallengeWindow() },
                  onRespondPull = { viewModel.respondToPullAlert(it) },
                  onMarkRotated = { viewModel.markTokenRotated(it) },
                  onReportDeviceLost = { viewModel.reportDeviceLostAndRevokeAll() },
                  onRequestCertRotation = { viewModel.openChallengeDialog("rotate_cert") },
                )
                ScreenRoute.OPERATIONS -> OperationsHubScreen(
                  state = state,
                  onSelectTab = { viewModel.selectOperationsTab(it) },
                  onSimulateTunnelDrop = { viewModel.simulateOutOfBandTunnelDrop() },
                  onApplyValidUpdate = { viewModel.applyAtomicUpdateBundle(useRollbackFailureTest = false) },
                  onTestAtomicRollback = { viewModel.applyAtomicUpdateBundle(useRollbackFailureTest = true) },
                  onBlindWipe = { viewModel.blindWipePlusImport(it) },
                  onSendReport = { conn, code, note -> viewModel.createSanitizedErrorReport(conn, code, note) },
                )
                ScreenRoute.SETTINGS -> SettingsAndWipeScreen(
                  state = state,
                  onToggleDemo = { viewModel.toggleDemoMode(it) },
                  onToggleNavigator = { viewModel.toggleNavigator(it) },
                  onToggleNavigatorLocked = { viewModel.toggleNavigatorLocked(it) },
                  onDictatePhrase = { cb -> startVoiceFlow(cb) },
                  onAddVoiceCommand = { phrase, route, sec -> viewModel.addVoiceCommand(phrase, route, sec) },
                  onDeleteVoiceCommand = { id -> viewModel.deleteVoiceCommand(id) },
                  onWipeSgOnly = { viewModel.wipeSgDataOnly() },
                )
                ScreenRoute.WELCOME -> WelcomeWizardScreen(
                  state = state,
                  onSetStep = { viewModel.setWelcomeStep(it) },
                  onUpdateConsents = { p, g, c, w -> viewModel.updateConsents(p, g, c, w) },
                  onSaveProfile = { f, l, e, o -> viewModel.saveRegistrationProfile(f, l, e, o) },
                  onSaveCredentials = { pin, q, a -> viewModel.configureCredentialsFromWizard(pin, q, a) },
                  onCompleteOnboarding = { viewModel.completeOnboarding() },
                )
              }

              GuardianFooter(
                lang = state.lang,
                onOpenContacts = { showFooterContactsDialog = true },
                onOpenPrivacy = { showFooterPrivacyDialog = true },
                onOpenCookies = { showFooterPrivacyDialog = true },
                onOpenDeleteAccount = { showFooterDeleteAccountDialog = true },
                onOpenRoiArchitect = { roiDrawerOpen = true },
              )
            }
          }

          // Floating Navigator anchored at persisted right-edge linguetta (stays fixed on scroll; press & hold to move anywhere)
          if (state.navigatorEnabled) {
            FloatingNavigatorOrb(
              state = state,
              onNavigateRoute = { viewModel.navigateTo(it) },
              onJumpHomeSection = { idx -> viewModel.jumpToHomeSection(idx) },
              onSelectSecurityTab = { tab -> viewModel.selectSecurityTab(tab) },
              onSelectOperationsTab = { tab -> viewModel.selectOperationsTab(tab) },
              onToggleLockPosition = { locked -> viewModel.toggleNavigatorLocked(locked) },
              onSavePosition = { x, y -> viewModel.saveNavigatorPosition(x, y) },
              onResetPosition = { viewModel.resetNavigatorPosition() },
              onTriggerMicrophone = { startVoiceFlow(null) },
              modifier = Modifier.fillMaxSize(),
            )
          }

          // Fixed (non-movable) retractable right-edge drawer for The ROI Architect™ & Giovanni Burdi © 2026
          RoiArchitectFixedDrawer(
            drawerOpen = roiDrawerOpen,
            onDrawerOpenChange = { roiDrawerOpen = it },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    if (showFooterContactsDialog) {
      FooterContactsDialog(
        onDismiss = { showFooterContactsDialog = false },
        onOpenVideoModule = {
          showFooterContactsDialog = false
          viewModel.selectOperationsTab(3)
        },
      )
    }

    if (showFooterPrivacyDialog) {
      FooterPrivacyGdprDialog(
        state = state,
        onUpdateConsents = { p, g, c, w -> viewModel.updateConsents(p, g, c, w) },
        onDismiss = { showFooterPrivacyDialog = false },
      )
    }

    if (showFooterDeleteAccountDialog) {
      FooterDeleteAccountDialog(
        lang = state.lang,
        onConfirmWipe = {
          showFooterDeleteAccountDialog = false
          viewModel.wipeSgDataOnly()
        },
        onDismiss = { showFooterDeleteAccountDialog = false },
      )
    }

    if (state.showChallengeDialog) {
      ChallengeVerificationDialog(
        state = state,
        onDismiss = { viewModel.dismissChallengeDialog() },
        onSubmitPin = { pin, ans -> viewModel.submitVerification(pinInput = pin, secAnswerInput = ans) },
        onTriggerBiometric = {
          val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
          @Suppress("DEPRECATION")
          val intent = if (km != null && km.isDeviceSecure) {
            km.createConfirmDeviceCredentialIntent(
              "Safe Guardian",
              "Conferma identità con impronta, volto o blocco schermo"
            )
          } else null

          if (intent != null) {
            deviceCredentialLauncher.launch(intent)
          } else {
            viewModel.reportBiometricUnavailable()
          }
        },
      )
    }

    if (showVoiceFallbackDialog) {
      AlertDialog(
        onDismissRequest = {
          showVoiceFallbackDialog = false
          pendingVoiceCallback = null
        },
        title = { Text("Comando Vocale (Microfono)") },
        text = {
          Column {
            Text(
              text = "Riconoscimento vocale offline non attivo su questo dispositivo: inserisci la frase di comando configurata.",
              style = MaterialTheme.typography.bodySmall,
            )
            OutlinedTextField(
              value = voiceFallbackInput,
              onValueChange = { voiceFallbackInput = it },
              label = { Text("Frase vocale") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .testTag("voice_fallback_input"),
            )
          }
        },
        confirmButton = {
          Button(
            onClick = {
              val spoken = voiceFallbackInput.trim()
              voiceFallbackInput = ""
              showVoiceFallbackDialog = false
              if (spoken.isNotBlank()) {
                val cb = pendingVoiceCallback
                pendingVoiceCallback = null
                if (cb != null) cb(spoken) else viewModel.executeVoicePhrase(spoken)
              }
            },
            modifier = Modifier.testTag("voice_fallback_confirm_btn"),
          ) { Text("Esegui") }
        },
        dismissButton = {
          TextButton(onClick = {
            showVoiceFallbackDialog = false
            pendingVoiceCallback = null
          }) { Text("Annulla") }
        },
      )
    }
  }
}
