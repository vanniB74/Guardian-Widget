package com.example

import com.example.i18n.SafeGuardianStrings
import com.example.model.PermitState
import com.example.model.ProductTier
import com.example.model.PullDecision
import com.example.model.SafeGuardianUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

  @Test
  fun default_ui_state_boots_locked_and_empty() {
    val state = SafeGuardianUiState()
    assertEquals(PermitState.NONE, state.permitState)
    assertFalse(state.verified)
    assertFalse(state.granted)
    assertFalse(state.demoMode)
    assertTrue(state.queue.isEmpty())
    assertTrue(state.childConnectors.isEmpty())
    assertEquals(ProductTier.BASE, state.productTier)
    assertEquals(PullDecision.AWAITING, state.pullDecision)
  }

  @Test
  fun i18n_supports_it_en_dynamic_registration_and_safe_fallback() {
    assertEquals("CASSAFORTE BLOCCATA", SafeGuardianStrings.t("it", "vault_locked"))
    assertEquals("VAULT LOCKED", SafeGuardianStrings.t("en", "vault_locked"))
    // Invalid language falls back cleanly to Italian
    assertEquals("it", SafeGuardianStrings.normalizeLang("fr"))
    assertEquals("CASSAFORTE BLOCCATA", SafeGuardianStrings.t("fr", "vault_locked"))

    // Extensible runtime registration without modifying UI composables
    SafeGuardianStrings.registerLanguage("es", mapOf("vault_locked" to "BÓVEDA BLOQUEADA"))
    assertEquals("BÓVEDA BLOQUEADA", SafeGuardianStrings.t("es", "vault_locked"))
  }

  @Test
  fun external_seed_and_teaser_video_exist_on_disk() {
    val seedFile = listOf(
      File("app/src/main/assets/dry_test_seed.json"),
      File("src/main/assets/dry_test_seed.json"),
    ).firstOrNull { it.exists() }
    assertTrue("External dry_test_seed.json asset must exist", seedFile != null)
    val seedText = seedFile!!.readText()
    assertTrue(seedText.contains("SAFE_GUARDIAN_EXTERNAL_SEEDING_FIXTURES"))
    assertTrue(seedText.contains("demoPin"))
    assertTrue(seedText.contains("atomicRollbackTest"))

    val videoFile = listOf(
      File("app/src/main/res/raw/gb_video_teaser_e0c695.mp4"),
      File("src/main/res/raw/gb_video_teaser_e0c695.mp4"),
    ).firstOrNull { it.exists() }
    assertTrue("Reference demo video must exist in res/raw", videoFile != null && videoFile.length() > 1024)

    val roiLogoFile = listOf(
      File("app/src/main/res/drawable/img_roi_architect_logo_1797102478159.jpg"),
      File("src/main/res/drawable/img_roi_architect_logo_1797102478159.jpg"),
    ).firstOrNull { it.exists() }
    assertTrue("The ROI Architect logo drawable must exist", roiLogoFile != null && roiLogoFile.length() > 1024)

    val linkedinIconFile = listOf(
      File("app/src/main/res/drawable/ic_linkedin_logo.xml"),
      File("src/main/res/drawable/ic_linkedin_logo.xml"),
    ).firstOrNull { it.exists() }
    assertTrue("LinkedIn vector drawable must exist", linkedinIconFile != null)
  }

  @Test
  fun consolidated_navigation_menu_has_five_pages_starting_on_welcome() {
    assertEquals(5, com.example.model.ScreenRoute.entries.size)
    assertEquals(com.example.model.ScreenRoute.WELCOME, SafeGuardianUiState().currentScreen)
  }
}
