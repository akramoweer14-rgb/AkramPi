package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PiPreferencesStore
import com.example.data.local.StoredPiPreferences
import com.example.data.network.PiPlatformApi
import com.example.data.repository.PiNexusRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches PiNexus`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("PiNexus", appName)
  }

  @Test
  fun `hackathon checklist and export kit include pi sdk standards`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PiNexusRepository(
      api = PiPlatformApi.create(),
      preferencesStore = PiPreferencesStore(context)
    )
    val checklist = repo.buildChecklist(setOf("sdk_init", "auth_scopes"))
    assertEquals(9, checklist.size)
    assertEquals(2, checklist.count { it.isCompleted })

    val bundle = repo.generateExportBundleText(
      StoredPiPreferences(
        appName = "PiNexus Demo",
        appDomainUrl = "https://example.com",
        validationKey = "test-validation-token",
        isSandboxMode = true
      )
    )
    assertTrue(bundle.contains("https://sdk.minepi.com/pi-sdk.js"))
    assertTrue(bundle.contains("Pi.authenticate"))
    assertTrue(bundle.contains("Pi.createPayment"))
    assertTrue(bundle.contains("Pi.Ads.showAd"))
    assertTrue(bundle.contains("test-validation-token"))
  }
}
