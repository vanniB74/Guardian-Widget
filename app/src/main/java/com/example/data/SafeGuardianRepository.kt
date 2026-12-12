package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.i18n.SafeGuardianStrings
import com.example.model.ConnectorNode
import com.example.model.ConsentsState
import com.example.model.PatchFolder
import com.example.model.PlusImportItem
import com.example.model.ProductTier
import com.example.model.QueueItem
import com.example.model.QueueStatus
import com.example.model.RegistrationProfile
import com.example.model.ScreenRoute
import com.example.model.TokenRecord
import com.example.model.UpdateBundleSpec
import com.example.model.VoiceCommand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom

data class ExternalSeedPayload(
  val demoPin: String,
  val secQuestion: String,
  val secAnswer: String,
  val installId: String,
  val widgetVersion: String,
  val vaultVersion: String,
  val queue: List<QueueItem>,
  val masterConnector: ConnectorNode?,
  val childConnectors: List<ConnectorNode>,
  val tokens: List<TokenRecord>,
  val patchFolders: List<PatchFolder>,
  val validBundle: UpdateBundleSpec?,
  val rollbackBundle: UpdateBundleSpec?,
  val plusImports: List<PlusImportItem>,
  val plusClipboardSample: String,
  val plusScreenshotSummary: String,
)

data class PersistedVaultSnapshot(
  val lang: String,
  val darkTheme: Boolean,
  val productTier: ProductTier,
  val onboardingDone: Boolean,
  val failedAttempts: Int,
  val lockoutUntilEpochMs: Long,
  val permitDurationMin: Int,
  val idleTimeoutMin: Int,
  val pinSalt: String,
  val pinHash: String,
  val secQuestion: String,
  val secAnswerHash: String,
  val deviceCertFingerprint: String,
  val deviceCertRevoked: Boolean,
  val widgetVersion: String,
  val vaultVersion: String,
  val installId: String,
  val navigatorEnabled: Boolean,
  val navigatorLocked: Boolean,
  val navigatorOffsetX: Float,
  val navigatorOffsetY: Float,
  val voiceCommands: List<VoiceCommand>,
  val consents: ConsentsState,
  val profile: RegistrationProfile,
)

class SafeGuardianRepository(private val context: Context) {

  private val prefs: SharedPreferences =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadPersistedSnapshot(): PersistedVaultSnapshot {
    val rawLang = prefs.getString(KEY_LANG, "it")
    val normalizedLang = SafeGuardianStrings.normalizeLang(rawLang)
    if (rawLang != normalizedLang) {
      prefs.edit().putString(KEY_LANG, normalizedLang).apply()
    }
    val tier = if (prefs.getString(KEY_TIER, "BASE") == "PLUS") ProductTier.PLUS else ProductTier.BASE
    return PersistedVaultSnapshot(
      lang = normalizedLang,
      darkTheme = prefs.getBoolean(KEY_DARK_THEME, true),
      productTier = tier,
      onboardingDone = prefs.getBoolean(KEY_ONBOARDING_DONE, false),
      failedAttempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0),
      lockoutUntilEpochMs = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L),
      permitDurationMin = prefs.getInt(KEY_PERMIT_MIN, 5),
      idleTimeoutMin = prefs.getInt(KEY_IDLE_MIN, 5),
      pinSalt = prefs.getString(KEY_PIN_SALT, "") ?: "",
      pinHash = prefs.getString(KEY_PIN_HASH, "") ?: "",
      secQuestion = prefs.getString(KEY_SEC_QUESTION, "") ?: "",
      secAnswerHash = prefs.getString(KEY_SEC_ANSWER_HASH, "") ?: "",
      deviceCertFingerprint = prefs.getString(KEY_CERT_FP, "") ?: "",
      deviceCertRevoked = prefs.getBoolean(KEY_CERT_REVOKED, false),
      widgetVersion = prefs.getString(KEY_WIDGET_VER, "2.4.0") ?: "2.4.0",
      vaultVersion = prefs.getString(KEY_VAULT_VER, "2.4.0") ?: "2.4.0",
      installId = prefs.getString(KEY_INSTALL_ID, "sg-inst-unpaired") ?: "sg-inst-unpaired",
      navigatorEnabled = prefs.getBoolean(KEY_NAV_ON, true),
      navigatorLocked = prefs.getBoolean(KEY_NAV_LOCKED, true),
      navigatorOffsetX = prefs.getFloat(KEY_NAV_X, 0f),
      navigatorOffsetY = prefs.getFloat(KEY_NAV_Y, 0f),
      voiceCommands = loadVoiceCommands(),
      consents = ConsentsState(
        privacyAccepted = prefs.getBoolean(KEY_CONSENT_PRIVACY, false),
        gdprAccepted = prefs.getBoolean(KEY_CONSENT_GDPR, false),
        cookieAccepted = prefs.getBoolean(KEY_CONSENT_COOKIE, false),
        watchdogAlertConsent = prefs.getBoolean(KEY_CONSENT_WATCHDOG, false),
        cookieBannerDismissed = prefs.getBoolean(KEY_COOKIE_DISMISSED, false),
      ),
      profile = RegistrationProfile(
        firstName = prefs.getString(KEY_REG_FIRST, "") ?: "",
        lastName = prefs.getString(KEY_REG_LAST, "") ?: "",
        email = prefs.getString(KEY_REG_EMAIL, "") ?: "",
        organization = prefs.getString(KEY_REG_ORG, "") ?: "",
      ),
    )
  }

  fun saveLanguage(lang: String): String {
    val safe = SafeGuardianStrings.normalizeLang(lang)
    prefs.edit().putString(KEY_LANG, safe).apply()
    return safe
  }

  fun saveTheme(dark: Boolean) {
    prefs.edit().putBoolean(KEY_DARK_THEME, dark).apply()
  }

  fun saveNavigatorEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_NAV_ON, enabled).apply()
  }

  fun saveNavigatorLocked(locked: Boolean) {
    prefs.edit().putBoolean(KEY_NAV_LOCKED, locked).apply()
  }

  fun saveNavigatorPosition(x: Float, y: Float) {
    prefs.edit()
      .putFloat(KEY_NAV_X, x)
      .putFloat(KEY_NAV_Y, y)
      .apply()
  }

  fun saveVoiceCommands(commands: List<VoiceCommand>) {
    val arr = JSONArray()
    commands.forEach { cmd ->
      val obj = JSONObject()
        .put("id", cmd.id)
        .put("phrase", cmd.phrase)
        .put("route", cmd.targetRoute.routeKey)
      if (cmd.sectionIndex != null) obj.put("sectionIndex", cmd.sectionIndex)
      arr.put(obj)
    }
    prefs.edit().putString(KEY_VOICE_CMDS, arr.toString()).apply()
  }

  private fun loadVoiceCommands(): List<VoiceCommand> {
    val raw = prefs.getString(KEY_VOICE_CMDS, null) ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          val routeKey = obj.optString("route", "home")
          val route = ScreenRoute.entries.firstOrNull { it.routeKey == routeKey } ?: ScreenRoute.HOME
          val sec = if (obj.has("sectionIndex")) obj.getInt("sectionIndex") else null
          add(
            VoiceCommand(
              id = obj.getString("id"),
              phrase = obj.getString("phrase"),
              targetRoute = route,
              sectionIndex = sec,
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveTier(tier: ProductTier) {
    prefs.edit().putString(KEY_TIER, tier.name).apply()
  }

  fun saveLockoutState(failedAttempts: Int, lockoutUntilEpochMs: Long) {
    prefs.edit()
      .putInt(KEY_FAILED_ATTEMPTS, failedAttempts)
      .putLong(KEY_LOCKOUT_UNTIL, lockoutUntilEpochMs)
      .apply()
  }

  fun savePinCredential(pin: String) {
    val salt = generateRandomHex(8)
    val hash = sha256Hex("$salt:$pin")
    prefs.edit()
      .putString(KEY_PIN_SALT, salt)
      .putString(KEY_PIN_HASH, hash)
      .apply()
  }

  fun verifyPin(candidatePin: String): Boolean {
    val salt = prefs.getString(KEY_PIN_SALT, "") ?: ""
    val storedHash = prefs.getString(KEY_PIN_HASH, "") ?: ""
    if (salt.isBlank() || storedHash.isBlank() || candidatePin.isBlank()) return false
    return sha256Hex("$salt:$candidatePin") == storedHash
  }

  fun hasConfiguredPin(): Boolean =
    !(prefs.getString(KEY_PIN_HASH, "") ?: "").isBlank()

  fun saveSecurityQuestion(question: String, answer: String) {
    val normalized = answer.trim().lowercase()
    val answerHash = if (normalized.isNotEmpty()) sha256Hex("sg_sq:$normalized") else ""
    prefs.edit()
      .putString(KEY_SEC_QUESTION, question.trim())
      .putString(KEY_SEC_ANSWER_HASH, answerHash)
      .apply()
  }

  fun verifySecurityAnswer(answer: String): Boolean {
    val stored = prefs.getString(KEY_SEC_ANSWER_HASH, "") ?: ""
    if (stored.isBlank()) return false
    return sha256Hex("sg_sq:${answer.trim().lowercase()}") == stored
  }

  fun saveConsents(consents: ConsentsState) {
    prefs.edit()
      .putBoolean(KEY_CONSENT_PRIVACY, consents.privacyAccepted)
      .putBoolean(KEY_CONSENT_GDPR, consents.gdprAccepted)
      .putBoolean(KEY_CONSENT_COOKIE, consents.cookieAccepted)
      .putBoolean(KEY_CONSENT_WATCHDOG, consents.watchdogAlertConsent)
      .putBoolean(KEY_COOKIE_DISMISSED, consents.cookieBannerDismissed)
      .apply()
  }

  fun saveOnboardingDone(done: Boolean) {
    prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
  }

  fun saveRegistrationProfile(profile: RegistrationProfile) {
    prefs.edit()
      .putString(KEY_REG_FIRST, profile.firstName.trim())
      .putString(KEY_REG_LAST, profile.lastName.trim())
      .putString(KEY_REG_EMAIL, profile.email.trim())
      .putString(KEY_REG_ORG, profile.organization.trim())
      .apply()
  }

  fun saveTimers(permitDurationMin: Int, idleTimeoutMin: Int) {
    prefs.edit()
      .putInt(KEY_PERMIT_MIN, permitDurationMin)
      .putInt(KEY_IDLE_MIN, idleTimeoutMin)
      .apply()
  }

  fun saveDeviceCertificate(fingerprint: String, revoked: Boolean) {
    prefs.edit()
      .putString(KEY_CERT_FP, fingerprint)
      .putBoolean(KEY_CERT_REVOKED, revoked)
      .apply()
  }

  fun saveVersions(widgetVer: String, vaultVer: String, installId: String) {
    prefs.edit()
      .putString(KEY_WIDGET_VER, widgetVer)
      .putString(KEY_VAULT_VER, vaultVer)
      .putString(KEY_INSTALL_ID, installId)
      .apply()
  }

  fun generateDeviceCertFingerprint(): String = "sha256:" + generateRandomHex(8)

  /**
   * Removes strictly keys prefixed with "sg_", leaving any unrelated keys untouched.
   */
  fun wipeSgDataOnly(): Int {
    val allKeys = prefs.all.keys.toList()
    val editor = prefs.edit()
    var removed = 0
    for (key in allKeys) {
      if (key.startsWith("sg_")) {
        editor.remove(key)
        removed++
      }
    }
    editor.apply()
    return removed
  }

  /**
   * Reads demo fixtures strictly from the external asset table dry_test_seed.json.
   */
  fun loadExternalSeedFromAssets(): ExternalSeedPayload {
    val rawJson = context.assets.open("dry_test_seed.json").bufferedReader().use { it.readText() }
    val root = JSONObject(rawJson)

    val demoAuth = root.getJSONObject("demoAuth")
    val installMeta = root.getJSONObject("installMeta")

    val queueArray = root.getJSONArray("demoQueue")
    val queueList = buildList {
      for (i in 0 until queueArray.length()) {
        val obj = queueArray.getJSONObject(i)
        add(
          QueueItem(
            id = obj.getString("id"),
            src = obj.getString("src"),
            repo = obj.getString("repo"),
            status = when (obj.optString("status", "pending")) {
              "approved" -> QueueStatus.APPROVED
              "rejected" -> QueueStatus.REJECTED
              else -> QueueStatus.PENDING
            },
          )
        )
      }
    }

    val connectorsObj = root.getJSONObject("connectors")
    val masterJson = connectorsObj.getJSONObject("master")
    val master = ConnectorNode(
      id = masterJson.getString("id"),
      name = masterJson.getString("name"),
      level = masterJson.getString("level"),
      scope = masterJson.getString("scope"),
      endpoint = masterJson.getString("endpoint"),
      status = masterJson.getString("status"),
    )

    val childrenArray = connectorsObj.getJSONArray("children")
    val children = buildList {
      for (i in 0 until childrenArray.length()) {
        val obj = childrenArray.getJSONObject(i)
        add(
          ConnectorNode(
            id = obj.getString("id"),
            name = obj.getString("name"),
            level = obj.getString("level"),
            parentId = obj.optString("parentId"),
            scope = obj.getString("scope"),
            endpoint = obj.getString("endpoint"),
            status = obj.getString("status"),
            certFingerprint = obj.optString("certFingerprint", ""),
          )
        )
      }
    }

    val tokensArray = root.getJSONArray("tokens")
    val tokens = buildList {
      for (i in 0 until tokensArray.length()) {
        val obj = tokensArray.getJSONObject(i)
        add(
          TokenRecord(
            id = obj.getString("id"),
            label = obj.getString("label"),
            connectorId = obj.getString("connectorId"),
            ageDays = obj.getInt("ageDays"),
            expiresInHours = obj.getDouble("expiresInHours"),
            maxAgeDays = obj.getInt("maxAgeDays"),
            status = obj.getString("status"),
          )
        )
      }
    }

    val patchArray = root.getJSONArray("encryptedPatchFolders")
    val patches = buildList {
      for (i in 0 until patchArray.length()) {
        val obj = patchArray.getJSONObject(i)
        add(
          PatchFolder(
            repo = obj.getString("repo"),
            folderPath = obj.getString("folderPath"),
            cipher = obj.getString("cipher"),
            patchCount = obj.getInt("patchCount"),
            lastUpdated = obj.getString("lastUpdated"),
            integrityHash = obj.getString("integrityHash"),
            pendingUpgrade = obj.getBoolean("pendingUpgrade"),
          )
        )
      }
    }

    val bundles = root.getJSONObject("updateBundles")
    val validBundle = parseBundle(bundles.getJSONObject("valid"))
    val rollbackBundle = parseBundle(bundles.getJSONObject("atomicRollbackTest"))

    val plusObj = root.getJSONObject("plusImportSamples")
    val notesArray = plusObj.getJSONArray("windowsNotes")
    val plusImports = buildList {
      for (i in 0 until notesArray.length()) {
        val obj = notesArray.getJSONObject(i)
        add(
          PlusImportItem(
            source = obj.getString("source"),
            kind = obj.getString("kind"),
            preview = obj.getString("preview"),
          )
        )
      }
    }
    val screenshotObj = plusObj.getJSONObject("screenshotMeta")

    return ExternalSeedPayload(
      demoPin = demoAuth.getString("demoPin"),
      secQuestion = demoAuth.getString("secQuestion"),
      secAnswer = demoAuth.getString("secAnswer"),
      installId = installMeta.getString("installId"),
      widgetVersion = installMeta.getString("widgetVersion"),
      vaultVersion = installMeta.getString("vaultVersion"),
      queue = queueList,
      masterConnector = master,
      childConnectors = children,
      tokens = tokens,
      patchFolders = patches,
      validBundle = validBundle,
      rollbackBundle = rollbackBundle,
      plusImports = plusImports,
      plusClipboardSample = plusObj.getString("clipboardSample"),
      plusScreenshotSummary = "${screenshotObj.getString("fileName")}: ${screenshotObj.getString("ocrSummary")}",
    )
  }

  suspend fun pingLocalLoopbackBackend(): Boolean = withContext(Dispatchers.IO) {
    try {
      val conn = (URL("http://127.0.0.1:4197/api/health").openConnection() as HttpURLConnection).apply {
        connectTimeout = 900
        readTimeout = 900
        requestMethod = "GET"
      }
      val code = conn.responseCode
      conn.disconnect()
      code == 200
    } catch (_: Exception) {
      false
    }
  }

  private fun parseBundle(obj: JSONObject): UpdateBundleSpec = UpdateBundleSpec(
    packageVersion = obj.getString("packageVersion"),
    widgetVersion = obj.getString("widgetVersion"),
    vaultVersion = obj.getString("vaultVersion"),
    compatibleWidgetMin = obj.getString("compatibleWidgetMin"),
    compatibleVaultMin = obj.getString("compatibleVaultMin"),
    widgetSha256 = obj.getString("widgetSha256"),
    vaultSha256 = obj.getString("vaultSha256"),
    signedBy = obj.getString("signedBy"),
    simulateVaultFailure = obj.getBoolean("simulateVaultFailure"),
  )

  private fun sha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
  }

  private fun generateRandomHex(byteCount: Int): String {
    val bytes = ByteArray(byteCount)
    SecureRandom().nextBytes(bytes)
    return bytes.joinToString("") { "%02x".format(it) }
  }

  companion object {
    const val PREFS_NAME = "sg_prefs"
    const val KEY_LANG = "sg_lang"
    const val KEY_DARK_THEME = "sg_theme_dark"
    const val KEY_TIER = "sg_product_tier"
    const val KEY_ONBOARDING_DONE = "sg_onboarding_done"
    const val KEY_FAILED_ATTEMPTS = "sg_failed_attempts"
    const val KEY_LOCKOUT_UNTIL = "sg_lockout_until"
    const val KEY_PERMIT_MIN = "sg_permit_min"
    const val KEY_IDLE_MIN = "sg_idle_min"
    const val KEY_PIN_SALT = "sg_pin_salt"
    const val KEY_PIN_HASH = "sg_pin_hash"
    const val KEY_SEC_QUESTION = "sg_sec_q"
    const val KEY_SEC_ANSWER_HASH = "sg_sec_a_hash"
    const val KEY_CERT_FP = "sg_cert_fp"
    const val KEY_CERT_REVOKED = "sg_cert_revoked"
    const val KEY_WIDGET_VER = "sg_widget_ver"
    const val KEY_VAULT_VER = "sg_vault_ver"
    const val KEY_INSTALL_ID = "sg_install_id"
    const val KEY_CONSENT_PRIVACY = "sg_consent_privacy"
    const val KEY_CONSENT_GDPR = "sg_consent_gdpr"
    const val KEY_CONSENT_COOKIE = "sg_consent_cookie"
    const val KEY_CONSENT_WATCHDOG = "sg_consent_watchdog"
    const val KEY_COOKIE_DISMISSED = "sg_cookie_dismissed"
    const val KEY_NAV_ON = "sg_nav_on"
    const val KEY_NAV_LOCKED = "sg_nav_locked"
    const val KEY_NAV_X = "sg_nav_offset_x"
    const val KEY_NAV_Y = "sg_nav_offset_y"
    const val KEY_VOICE_CMDS = "sg_voice_cmds"
    const val KEY_REG_FIRST = "sg_reg_first"
    const val KEY_REG_LAST = "sg_reg_last"
    const val KEY_REG_EMAIL = "sg_reg_email"
    const val KEY_REG_ORG = "sg_reg_org"
  }
}
