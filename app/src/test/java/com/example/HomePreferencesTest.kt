package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SettingsPreferences
import com.example.data.SyncSettings
import com.example.data.TaskCategory
import java.util.Calendar
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomePreferencesTest {

  private lateinit var context: Context
  private lateinit var prefs: SettingsPreferences

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    prefs = SettingsPreferences(context)
  }

  private fun timeAt(hour: Int, minute: Int): Long =
    Calendar.getInstance()
      .apply {
        set(Calendar.YEAR, 2026)
        set(Calendar.MONTH, Calendar.JUNE)
        set(Calendar.DAY_OF_MONTH, 15)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      .timeInMillis

  @Test
  fun `suvichar cutoff allows morning up to 11_50 and hides from 11_51 onwards`() {
    assertTrue(SyncSettings.isBeforeSuvicharCutoff(timeAt(7, 0)))
    assertTrue(SyncSettings.isBeforeSuvicharCutoff(timeAt(11, 50)))
    assertFalse(SyncSettings.isBeforeSuvicharCutoff(timeAt(11, 51)))
    assertFalse(SyncSettings.isBeforeSuvicharCutoff(timeAt(18, 0)))

    val enabledSettings = SyncSettings(showSuvicharCard = true)
    assertTrue(enabledSettings.isSuvicharVisibleAt(timeAt(11, 50)))
    assertFalse(enabledSettings.isSuvicharVisibleAt(timeAt(11, 51)))

    val disabledSettings = SyncSettings(showSuvicharCard = false)
    assertFalse(disabledSettings.isSuvicharVisibleAt(timeAt(8, 0)))
  }

  @Test
  fun `home preferences persist partial categories, empty categories, and card toggles`() = runTest {
    val subset = setOf(TaskCategory.MEDICATION, TaskCategory.YOGA, TaskCategory.MONEY)
    prefs.saveHomePreferences(
      preferredCategories = subset,
      showSuvicharCard = true,
      showSummaryMetrics = false,
      showPanchangCard = false,
      showRashifalCard = true,
    )

    val loadedSubset = prefs.getCurrentSettings()
    assertEquals(subset, loadedSubset.preferredCategories)
    assertTrue(loadedSubset.showSuvicharCard)
    assertFalse(loadedSubset.showSummaryMetrics)
    assertFalse(loadedSubset.showPanchangCard)
    assertTrue(loadedSubset.showRashifalCard)

    prefs.saveHomePreferences(
      preferredCategories = emptySet(),
      showSuvicharCard = false,
      showSummaryMetrics = true,
      showPanchangCard = true,
      showRashifalCard = false,
    )

    val loadedEmpty = prefs.getCurrentSettings()
    assertTrue(loadedEmpty.preferredCategories.isEmpty())
    assertFalse(loadedEmpty.showSuvicharCard)
    assertTrue(loadedEmpty.showSummaryMetrics)
    assertTrue(loadedEmpty.showPanchangCard)
    assertFalse(loadedEmpty.showRashifalCard)
  }

  @Test
  fun `setInternetAutoSync persists both disabled and enabled user preferences`() = runTest {
    prefs.setInternetAutoSync(allowed = false, asked = true)
    val disabled = prefs.getCurrentSettings()
    assertFalse(disabled.internetAutoSyncAllowed)
    assertTrue(disabled.internetConsentAsked)

    prefs.setInternetAutoSync(allowed = true, asked = false)
    val reEnabled = prefs.getCurrentSettings()
    assertTrue(reEnabled.internetAutoSyncAllowed)
    assertFalse(reEnabled.internetConsentAsked)
  }
}
