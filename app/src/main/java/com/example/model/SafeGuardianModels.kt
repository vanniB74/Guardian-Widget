package com.example.model

enum class ProductTier { BASE, PLUS }

enum class PermitState { NONE, ACTIVE, EXPIRED, REVOKED }

enum class QueueStatus { PENDING, APPROVED, REJECTED }

enum class WatchdogSeverity { CRITICAL, WARNING, INFO }

enum class CheckState { OK, WARN, BAD }

enum class PullDecision { AWAITING, APPROVED, REJECTED }

/**
 * Exactly 5 consolidated container-based pages for clean, low-complexity mobile & tablet UX.
 */
enum class ScreenRoute(val routeKey: String) {
  HOME("home"),
  SECURITY("security"),
  OPERATIONS("operations"),
  SETTINGS("settings"),
  WELCOME("welcome"),
}

data class RegistrationProfile(
  val firstName: String = "",
  val lastName: String = "",
  val email: String = "",
  val organization: String = "",
)

data class QueueItem(
  val id: String,
  val src: String,
  val repo: String,
  val status: QueueStatus = QueueStatus.PENDING,
)

data class AuditEvent(
  val id: String,
  val ts: String,
  val action: String,
  val detail: String,
  val level: String = "info",
)

data class ConnectorNode(
  val id: String,
  val name: String,
  val level: String, // "master" or "child"
  val parentId: String? = null,
  val scope: String,
  val endpoint: String,
  val status: String,
  val certFingerprint: String = "",
)

data class TokenRecord(
  val id: String,
  val label: String,
  val connectorId: String,
  val ageDays: Int,
  val expiresInHours: Double,
  val maxAgeDays: Int,
  val status: String,
)

data class PatchFolder(
  val repo: String,
  val folderPath: String,
  val cipher: String,
  val patchCount: Int,
  val lastUpdated: String,
  val integrityHash: String,
  val pendingUpgrade: Boolean,
)

data class UpdateBundleSpec(
  val packageVersion: String,
  val widgetVersion: String,
  val vaultVersion: String,
  val compatibleWidgetMin: String,
  val compatibleVaultMin: String,
  val widgetSha256: String,
  val vaultSha256: String,
  val signedBy: String,
  val simulateVaultFailure: Boolean,
)

data class WatchdogAlert(
  val id: String,
  val ts: String,
  val severity: WatchdogSeverity,
  val code: String,
  val message: String,
  val channel: String,
  val outOfBand: Boolean = false,
)

data class SanitizedErrorReport(
  val installId: String,
  val version: String,
  val connectorName: String,
  val errorCode: String,
  val timestamp: String,
  val note: String,
)

data class ConsentsState(
  val privacyAccepted: Boolean = false,
  val gdprAccepted: Boolean = false,
  val cookieAccepted: Boolean = false,
  val watchdogAlertConsent: Boolean = false,
  val cookieBannerDismissed: Boolean = false,
)

data class PlusImportItem(
  val source: String,
  val kind: String,
  val preview: String,
  val wiped: Boolean = false,
)

data class SecurityCheckItem(
  val id: String,
  val title: String,
  val detail: String,
  val state: CheckState,
)

data class VoiceCommand(
  val id: String,
  val phrase: String,
  val targetRoute: ScreenRoute,
  val sectionIndex: Int? = null,
)

data class SafeGuardianUiState(
  val darkTheme: Boolean = true,
  val lang: String = "it",
  val productTier: ProductTier = ProductTier.BASE,
  val demoMode: Boolean = false,
  val currentScreen: ScreenRoute = ScreenRoute.WELCOME,
  val securityTabIndex: Int = 0,
  val operationsTabIndex: Int = 0,
  val homeScrollTargetIndex: Int? = null,
  val welcomeStep: Int = 1,
  val onboardingDone: Boolean = false,
  val profile: RegistrationProfile = RegistrationProfile(),
  // Security & Lock Gate (always starts locked!)
  val permitState: PermitState = PermitState.NONE,
  val verified: Boolean = false,
  val granted: Boolean = false,
  val permitRemainingSec: Int = 0,
  val permitDurationMin: Int = 5,
  val failedAttempts: Int = 0,
  val lockoutRemainingSec: Int = 0,
  val idleTimeoutMin: Int = 5,
  val idleRemainingSec: Int = 300,
  val hasSecurityQuestion: Boolean = false,
  val secQuestionText: String = "",
  // Local install & device pairing metadata (no secrets)
  val installId: String = "sg-inst-unpaired",
  val widgetVersion: String = "2.4.0",
  val vaultVersion: String = "2.4.0",
  val deviceCertFingerprint: String = "unpaired",
  val deviceCertRevoked: Boolean = false,
  val localBackendOnline: Boolean = false,
  // Queues & Modules
  val queue: List<QueueItem> = emptyList(),
  val masterConnector: ConnectorNode? = null,
  val childConnectors: List<ConnectorNode> = emptyList(),
  val tokens: List<TokenRecord> = emptyList(),
  val patchFolders: List<PatchFolder> = emptyList(),
  val pullDecision: PullDecision = PullDecision.AWAITING,
  val pullResponseTimeoutSec: Int = 0,
  val watchdogAlerts: List<WatchdogAlert> = emptyList(),
  val auditLog: List<AuditEvent> = emptyList(),
  val sanitizedReports: List<SanitizedErrorReport> = emptyList(),
  val plusImports: List<PlusImportItem> = emptyList(),
  val plusClipboardPreview: String = "",
  val plusScreenshotSummary: String = "",
  val consents: ConsentsState = ConsentsState(),
  val navigatorEnabled: Boolean = true,
  val navigatorLocked: Boolean = true,
  val navigatorOffsetX: Float = 0f,
  val navigatorOffsetY: Float = 0f,
  val voiceCommands: List<VoiceCommand> = emptyList(),
  val voiceListening: Boolean = false,
  val lastSpokenPhrase: String = "",
  val lastStatusBanner: String? = null,
  val showChallengeDialog: Boolean = false,
  val challengePurpose: String = "unlock", // "unlock", "rotate_cert", "update_confirm"
  val validBundleSpec: UpdateBundleSpec? = null,
  val rollbackBundleSpec: UpdateBundleSpec? = null,
)
