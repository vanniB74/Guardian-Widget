package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.SafeGuardianRepository
import com.example.i18n.SafeGuardianStrings
import com.example.model.PermitState
import com.example.model.QueueStatus
import com.example.ui.SafeGuardianViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `app_name matches Safe Guardian`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Safe Guardian", context.getString(R.string.app_name))
  }

  @Test
  fun `starts strictly locked and empty without demo mode`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = SafeGuardianViewModel(app)
    val state = vm.uiState.value

    assertEquals(PermitState.NONE, state.permitState)
    assertFalse(state.verified)
    assertFalse(state.granted)
    assertTrue(state.queue.isEmpty())
    assertFalse(state.demoMode)
  }

  @Test
  fun `unknown language falls back cleanly to Italian`() {
    assertEquals("it", SafeGuardianStrings.normalizeLang("fr"))
    assertEquals("CASSAFORTE BLOCCATA", SafeGuardianStrings.t("fr", "vault_locked"))
  }

  @Test
  fun `external seed loads demo queue and valid PIN unlocks without auto-approving queue`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val repo = SafeGuardianRepository(app)
    val seed = repo.loadExternalSeedFromAssets()

    val vm = SafeGuardianViewModel(app)
    vm.toggleDemoMode(true)

    assertTrue(vm.uiState.value.demoMode)
    assertEquals(3, vm.uiState.value.queue.size)

    // Unlock using external seed PIN
    vm.submitVerification(pinInput = seed.demoPin)
    val afterUnlock = vm.uiState.value
    assertEquals(PermitState.ACTIVE, afterUnlock.permitState)
    assertTrue(afterUnlock.granted)

    // Queue items must NEVER be auto-approved
    assertTrue(afterUnlock.queue.all { it.status == QueueStatus.PENDING })
    assertFalse(vm.canExecuteMerge())

    // Accept Privacy + GDPR consents, approve branch_merge -> merge becomes eligible
    vm.updateConsents(privacy = true, gdpr = true)
    vm.decideQueueItem("branch_merge", approveItem = true)
    assertTrue(vm.canExecuteMerge())
  }

  @Test
  fun `three failed attempts trigger persistent 300s lockout and block valid PIN until expiry`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val repo = SafeGuardianRepository(app)
    val seed = repo.loadExternalSeedFromAssets()

    val vm = SafeGuardianViewModel(app)
    vm.toggleDemoMode(true)

    repeat(3) {
      vm.submitVerification(pinInput = "000000")
    }

    assertEquals(3, vm.uiState.value.failedAttempts)
    assertTrue(vm.uiState.value.lockoutRemainingSec > 250)
    assertFalse(vm.uiState.value.granted)

    // Even valid PIN is blocked while lockout is active & persisted across ViewModel recreation
    val vmReloaded = SafeGuardianViewModel(app)
    assertTrue(vmReloaded.uiState.value.lockoutRemainingSec > 250)
    vmReloaded.submitVerification(pinInput = seed.demoPin)
    assertFalse(vmReloaded.uiState.value.granted)
  }

  @Test
  fun `sg wipe removes only sg_ keys and preserves external keys`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val prefs = app.getSharedPreferences(SafeGuardianRepository.PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString("external_user_session_token", "keep-intact-123").apply()

    val vm = SafeGuardianViewModel(app)
    vm.setLanguage("en")
    vm.wipeSgDataOnly()

    assertEquals("keep-intact-123", prefs.getString("external_user_session_token", null))
    assertEquals(null, prefs.getString(SafeGuardianRepository.KEY_LANG, null))
  }

  @Test
  fun `atomic rollback keeps widget and vault versions aligned on failure`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = SafeGuardianViewModel(app)
    vm.toggleDemoMode(true)
    val initialWidget = vm.uiState.value.widgetVersion
    val initialVault = vm.uiState.value.vaultVersion

    vm.applyAtomicUpdateBundle(useRollbackFailureTest = true)
    assertEquals(initialWidget, vm.uiState.value.widgetVersion)
    assertEquals(initialVault, vm.uiState.value.vaultVersion)
  }

  @Test
  fun `main dashboard renders navigation controls locked vault button and emergency lock button`() {
    composeTestRule.onNodeWithTag("drawer_menu_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("floating_navigator_orb").assertIsDisplayed()
    composeTestRule.onNodeWithTag("unlock_vault_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("emergency_panic_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("demo_mode_switch").assertIsDisplayed()
  }
}
