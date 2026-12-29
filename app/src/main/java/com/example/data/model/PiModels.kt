package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class SdkEventType {
    INIT,
    AUTH,
    PAYMENT,
    ADS,
    BRIDGE,
    ERROR
}

data class PiSdkEvent(
    val id: String,
    val timestamp: String,
    val type: SdkEventType,
    val method: String,
    val summary: String,
    val payloadJson: String? = null,
    val isError: Boolean = false
)

enum class PiAdFormat(
    val title: String,
    val sdkMethod: String,
    val summary: String,
    val requiresAuth: Boolean,
    val serverVerificationEndpoint: String
) {
    INTERSTITIAL(
        title = "Interstitial Ad",
        sdkMethod = "Pi.Ads.showAd('interstitial')",
        summary = "Full-screen transition ad between major navigation flows or game rounds.",
        requiresAuth = false,
        serverVerificationEndpoint = "N/A (Impression tracked by Pi Ad Network)"
    ),
    REWARDED(
        title = "Rewarded Ad",
        sdkMethod = "Pi.Ads.showAd('rewarded')",
        summary = "Opt-in video ad granting verified in-app credits. Requires Pi.authenticate() and server-side status check.",
        requiresAuth = true,
        serverVerificationEndpoint = "GET https://api.minepi.com/v2/ads_network/status/{adId}"
    ),
    BANNER(
        title = "Banner Ad",
        sdkMethod = "Developer Portal Banner Config",
        summary = "Persistent top/bottom overlay configured in the Pi Developer Portal without blocking core interactive elements.",
        requiresAuth = false,
        serverVerificationEndpoint = "Configured via develop.pi Portal"
    )
}

enum class ChecklistCategory(val label: String) {
    SDK("Pi SDK v2.0"),
    PAYMENTS("U2A Payments"),
    ADS("Pi Ad Network"),
    PORTAL("Developer Portal")
}

data class PiChecklistItem(
    val id: String,
    val title: String,
    val description: String,
    val category: ChecklistCategory,
    val standardTag: String,
    val isCompleted: Boolean = false
)

sealed interface PiApiResult {
    data object Idle : PiApiResult
    data object Loading : PiApiResult
    data class Success(
        val endpoint: String,
        val statusCode: Int,
        val responseBody: String,
        val latencyMs: Long
    ) : PiApiResult

    data class Error(
        val endpoint: String,
        val statusCode: Int?,
        val message: String
    ) : PiApiResult
}

@JsonClass(generateAdapter = true)
data class PiUserDto(
    val uid: String,
    val username: String? = null
)

@JsonClass(generateAdapter = true)
data class PiPaymentStatusDto(
    @Json(name = "developer_approved") val developerApproved: Boolean = false,
    @Json(name = "transaction_verified") val transactionVerified: Boolean = false,
    @Json(name = "developer_completed") val developerCompleted: Boolean = false,
    val cancelled: Boolean = false,
    @Json(name = "user_cancelled") val userCancelled: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PiPaymentTransactionDto(
    val txid: String? = null,
    val verified: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PiPaymentDto(
    val identifier: String,
    @Json(name = "user_uid") val userUid: String? = null,
    val amount: Double = 0.0,
    val memo: String? = null,
    val status: PiPaymentStatusDto? = null,
    val transaction: PiPaymentTransactionDto? = null
)

@JsonClass(generateAdapter = true)
data class CompletePaymentRequest(
    val txid: String
)

@JsonClass(generateAdapter = true)
data class PiAdStatusDto(
    val identifier: String? = null,
    @Json(name = "mediator_ack_status") val mediatorAckStatus: String? = null,
    @Json(name = "mediator_granted_at") val mediatorGrantedAt: String? = null
)
