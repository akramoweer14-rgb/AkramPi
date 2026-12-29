package com.example.data.repository

import com.example.data.local.PiPreferencesStore
import com.example.data.local.StoredPiPreferences
import com.example.data.model.ChecklistCategory
import com.example.data.model.CompletePaymentRequest
import com.example.data.model.PiApiResult
import com.example.data.model.PiChecklistItem
import com.example.data.network.PiPlatformApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class PiNexusRepository(
    private val api: PiPlatformApi,
    private val preferencesStore: PiPreferencesStore
) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val completeAdapter = moshi.adapter(CompletePaymentRequest::class.java)

    val preferencesFlow: Flow<StoredPiPreferences> = preferencesStore.preferencesFlow

    suspend fun toggleChecklistItem(id: String) = preferencesStore.toggleChecklistItem(id)

    suspend fun setSandboxMode(enabled: Boolean) = preferencesStore.setSandboxMode(enabled)

    suspend fun saveAppConfig(
        appName: String,
        appDomainUrl: String,
        validationKey: String,
        bannerEnabled: Boolean
    ) = preferencesStore.updateAppConfig(appName, appDomainUrl, validationKey, bannerEnabled)

    fun buildChecklist(completedIds: Set<String>): List<PiChecklistItem> = listOf(
        PiChecklistItem(
            id = "sdk_init",
            title = "Pi SDK v2.0 Initialization",
            description = "Load https://sdk.minepi.com/pi-sdk.js and call Pi.init({ version: '2.0', sandbox }) on startup.",
            category = ChecklistCategory.SDK,
            standardTag = "Pi.init()",
            isCompleted = completedIds.contains("sdk_init")
        ),
        PiChecklistItem(
            id = "auth_scopes",
            title = "Authenticate with Required Scopes",
            description = "Call Pi.authenticate(['username', 'payments'], onIncompletePaymentFound) and verify accessToken via GET /v2/me.",
            category = ChecklistCategory.SDK,
            standardTag = "Pi.authenticate()",
            isCompleted = completedIds.contains("auth_scopes")
        ),
        PiChecklistItem(
            id = "incomplete_payment",
            title = "Incomplete Payment Recovery",
            description = "Implement onIncompletePaymentFound(payment) to resolve or complete stuck payments on session resume.",
            category = ChecklistCategory.PAYMENTS,
            standardTag = "Recovery Hook",
            isCompleted = completedIds.contains("incomplete_payment")
        ),
        PiChecklistItem(
            id = "payment_approval",
            title = "Server-Side Payment Approval",
            description = "Inside onReadyForServerApproval(paymentId), trigger backend POST /v2/payments/{id}/approve using Server API Key.",
            category = ChecklistCategory.PAYMENTS,
            standardTag = "U2A Phase 1",
            isCompleted = completedIds.contains("payment_approval")
        ),
        PiChecklistItem(
            id = "payment_completion",
            title = "Blockchain Tx Completion",
            description = "Inside onReadyForServerCompletion(paymentId, txid), trigger backend POST /v2/payments/{id}/complete.",
            category = ChecklistCategory.PAYMENTS,
            standardTag = "U2A Phase 2",
            isCompleted = completedIds.contains("payment_completion")
        ),
        PiChecklistItem(
            id = "ads_interstitial",
            title = "Pi Ad Network Interstitial & Banner",
            description = "Check Pi.Ads.isAdReady('interstitial') / requestAd before showAd(), and configure banners cleanly.",
            category = ChecklistCategory.ADS,
            standardTag = "Pi.Ads.showAd()",
            isCompleted = completedIds.contains("ads_interstitial")
        ),
        PiChecklistItem(
            id = "ads_rewarded_verify",
            title = "Server-Verified Rewarded Ads",
            description = "Authenticate Pioneer before Rewarded Ads and verify mediator_ack_status == 'granted' via /v2/ads_network/status/{adId}.",
            category = ChecklistCategory.ADS,
            standardTag = "Ad Verification",
            isCompleted = completedIds.contains("ads_rewarded_verify")
        ),
        PiChecklistItem(
            id = "domain_validation",
            title = "Host validation-key.txt at Root",
            description = "Serve your Pi Developer Portal validation key at https://your-domain.com/validation-key.txt over HTTPS.",
            category = ChecklistCategory.PORTAL,
            standardTag = "HTTPS Domain",
            isCompleted = completedIds.contains("domain_validation")
        ),
        PiChecklistItem(
            id = "mobile_viewport",
            title = "Pi Browser Responsive Viewport",
            description = "Optimize touch targets, safe areas, and deep links (pi://) for Pi Browser mobile rendering.",
            category = ChecklistCategory.PORTAL,
            standardTag = "Pi Browser UX",
            isCompleted = completedIds.contains("mobile_viewport")
        )
    )

    suspend fun verifyAccessToken(accessToken: String): PiApiResult {
        val cleanToken = accessToken.trim()
        if (cleanToken.isEmpty()) {
            return PiApiResult.Error("GET /v2/me", null, "Enter a Pi Pioneer accessToken first.")
        }
        return executeApiCall("GET /v2/me") {
            api.getMe("Bearer $cleanToken")
        }
    }

    suspend fun getPaymentStatus(serverApiKey: String, paymentId: String): PiApiResult {
        val key = serverApiKey.trim()
        val pid = paymentId.trim()
        if (key.isEmpty() || pid.isEmpty()) {
            return PiApiResult.Error("GET /v2/payments/$pid", null, "Server API Key and Payment ID are required.")
        }
        return executeApiCall("GET /v2/payments/$pid") {
            api.getPayment("Key $key", pid)
        }
    }

    suspend fun approvePayment(serverApiKey: String, paymentId: String): PiApiResult {
        val key = serverApiKey.trim()
        val pid = paymentId.trim()
        if (key.isEmpty() || pid.isEmpty()) {
            return PiApiResult.Error("POST /v2/payments/$pid/approve", null, "Server API Key and Payment ID are required.")
        }
        return executeApiCall("POST /v2/payments/$pid/approve") {
            api.approvePayment("Key $key", pid)
        }
    }

    suspend fun completePayment(serverApiKey: String, paymentId: String, txid: String): PiApiResult {
        val key = serverApiKey.trim()
        val pid = paymentId.trim()
        val tx = txid.trim()
        if (key.isEmpty() || pid.isEmpty() || tx.isEmpty()) {
            return PiApiResult.Error(
                "POST /v2/payments/$pid/complete",
                null,
                "Server API Key, Payment ID, and Blockchain txid are required."
            )
        }
        val json = completeAdapter.toJson(CompletePaymentRequest(txid = tx))
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        return executeApiCall("POST /v2/payments/$pid/complete") {
            api.completePayment("Key $key", pid, body)
        }
    }

    suspend fun verifyAdStatus(serverApiKey: String, adId: String): PiApiResult {
        val key = serverApiKey.trim()
        val aid = adId.trim()
        if (key.isEmpty() || aid.isEmpty()) {
            return PiApiResult.Error(
                "GET /v2/ads_network/status/$aid",
                null,
                "Server API Key and Ad ID are required."
            )
        }
        return executeApiCall("GET /v2/ads_network/status/$aid") {
            api.getAdStatus("Key $key", aid)
        }
    }

    suspend fun checkDomainValidationKey(domainUrl: String): PiApiResult {
        val base = domainUrl.trim().removeSuffix("/")
        if (!base.startsWith("https://") && !base.startsWith("http://")) {
            return PiApiResult.Error("GET /validation-key.txt", null, "Enter a valid https:// domain URL.")
        }
        val target = "$base/validation-key.txt"
        return executeApiCall("GET $target") {
            api.fetchRawUrl(target)
        }
    }

    private suspend fun executeApiCall(
        endpoint: String,
        block: suspend () -> retrofit2.Response<okhttp3.ResponseBody>
    ): PiApiResult {
        val start = System.currentTimeMillis()
        return try {
            val response = block()
            val latency = System.currentTimeMillis() - start
            val rawBody = if (response.isSuccessful) {
                response.body()?.string().orEmpty()
            } else {
                response.errorBody()?.string().orEmpty()
            }
            val formattedBody = formatJsonIfPossible(rawBody)
            if (response.isSuccessful) {
                PiApiResult.Success(
                    endpoint = endpoint,
                    statusCode = response.code(),
                    responseBody = formattedBody.ifBlank { "{ \"status\": \"ok\" }" },
                    latencyMs = latency
                )
            } else {
                PiApiResult.Error(
                    endpoint = endpoint,
                    statusCode = response.code(),
                    message = formattedBody.ifBlank { "HTTP ${response.code()} ${response.message()}" }
                )
            }
        } catch (e: Exception) {
            PiApiResult.Error(
                endpoint = endpoint,
                statusCode = null,
                message = e.localizedMessage ?: "Network request failed"
            )
        }
    }

    private fun formatJsonIfPossible(raw: String): String {
        val trimmed = raw.trim()
        return try {
            when {
                trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
                else -> trimmed
            }
        } catch (_: Exception) {
            trimmed
        }
    }

    fun generateExportBundleText(prefs: StoredPiPreferences): String {
        val appTitle = prefs.appName.ifBlank { "PiNexus dApp" }
        val sandboxFlag = prefs.isSandboxMode
        val validation = prefs.validationKey.ifBlank { "PASTE_YOUR_PI_DEVELOPER_PORTAL_VALIDATION_KEY" }
        return buildString {
            appendLine("=== 1. validation-key.txt (Host at ${prefs.appDomainUrl.ifBlank { "https://your-domain.com" }}/validation-key.txt) ===")
            appendLine(validation)
            appendLine()
            appendLine("=== 2. index.html (Host for Pi Browser - Pi SDK v2.0 + Ad Network) ===")
            appendLine(
                """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover" />
  <title>$appTitle</title>
  <script src="https://sdk.minepi.com/pi-sdk.js"></script>
</head>
<body>
  <main>
    <h1>$appTitle</h1>
    <button id="authBtn">Connect Pi Account</button>
    <button id="payBtn">Pay 1.0 Pi</button>
    <button id="adBtn">Watch Rewarded Ad</button>
  </main>
  <script>
    Pi.init({ version: "2.0", sandbox: $sandboxFlag });

    function onIncompletePaymentFound(payment) {
      return fetch('/api/payment/complete', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ paymentId: payment.identifier, txid: payment.transaction?.txid })
      });
    }

    document.getElementById('authBtn').onclick = async () => {
      const auth = await Pi.authenticate(['username', 'payments'], onIncompletePaymentFound);
      await fetch('/api/auth/verify', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ accessToken: auth.accessToken })
      });
    };

    document.getElementById('payBtn').onclick = () => {
      Pi.createPayment({
        amount: 1.0,
        memo: "$appTitle Sponsored Placement",
        metadata: { source: "pi_browser_hackathon" }
      }, {
        onReadyForServerApproval: (paymentId) => fetch('/api/payment/approve', {
          method: 'POST', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ paymentId })
        }),
        onReadyForServerCompletion: (paymentId, txid) => fetch('/api/payment/complete', {
          method: 'POST', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ paymentId, txid })
        }),
        onCancel: (paymentId) => console.log('Cancelled', paymentId),
        onError: (err) => console.error('Payment Error', err)
      });
    };

    document.getElementById('adBtn').onclick = async () => {
      const ready = await Pi.Ads.isAdReady('rewarded');
      if (!ready.ready) await Pi.Ads.requestAd('rewarded');
      const res = await Pi.Ads.showAd('rewarded');
      if (res.result === 'AD_REWARDED') {
        await fetch('/api/ads/verify', {
          method: 'POST', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ adId: res.adId })
        });
      }
    };
  </script>
</body>
</html>
                """.trimIndent()
            )
            appendLine()
            appendLine("=== 3. Backend Verification Routes (Node.js / Express Example) ===")
            appendLine(
                """
// Keep PI_SERVER_API_KEY in server environment variables ONLY (never expose in frontend).
const PI_API = 'https://api.minepi.com/v2';
const authHeader = { Authorization: 'Key ' + process.env.PI_SERVER_API_KEY };

// POST /api/payment/approve -> POST https://api.minepi.com/v2/payments/:id/approve
// POST /api/payment/complete -> POST https://api.minepi.com/v2/payments/:id/complete { txid }
// POST /api/ads/verify -> GET https://api.minepi.com/v2/ads_network/status/:adId
                """.trimIndent()
            )
        }
    }
}
