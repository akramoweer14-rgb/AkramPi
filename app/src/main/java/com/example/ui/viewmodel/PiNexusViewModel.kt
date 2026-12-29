package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PiPreferencesStore
import com.example.data.local.StoredPiPreferences
import com.example.data.model.PiAdFormat
import com.example.data.model.PiApiResult
import com.example.data.model.PiChecklistItem
import com.example.data.model.PiSdkEvent
import com.example.data.model.SdkEventType
import com.example.data.network.PiPlatformApi
import com.example.data.repository.PiNexusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class PiNexusUiState(
    val preferences: StoredPiPreferences = StoredPiPreferences(),
    val checklistItems: List<PiChecklistItem> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 9,
    val sdkEvents: List<PiSdkEvent> = emptyList(),
    val browserUrlInput: String = "file:///android_asset/pi_dapp/index.html",
    val activeBrowserUrl: String = "file:///android_asset/pi_dapp/index.html?sandbox=true",
    val isConsoleExpanded: Boolean = true,
    val selectedAdFormat: PiAdFormat = PiAdFormat.REWARDED,
    val apiResult: PiApiResult = PiApiResult.Idle,
    val serverApiKeyInput: String = "",
    val accessTokenInput: String = "",
    val paymentIdInput: String = "",
    val txidInput: String = "",
    val adIdInput: String = "",
    val domainCheckResult: PiApiResult = PiApiResult.Idle,
    val statusBannerMessage: String? = null
)

class PiNexusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PiNexusRepository(
        api = PiPlatformApi.create(),
        preferencesStore = PiPreferencesStore(application.applicationContext)
    )

    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _transientState = MutableStateFlow(TransientState())

    private data class TransientState(
        val sdkEvents: List<PiSdkEvent> = emptyList(),
        val browserUrlInput: String = "file:///android_asset/pi_dapp/index.html",
        val activeBrowserUrl: String = "file:///android_asset/pi_dapp/index.html?sandbox=true",
        val isConsoleExpanded: Boolean = true,
        val selectedAdFormat: PiAdFormat = PiAdFormat.REWARDED,
        val apiResult: PiApiResult = PiApiResult.Idle,
        val serverApiKeyInput: String = "",
        val accessTokenInput: String = "",
        val paymentIdInput: String = "",
        val txidInput: String = "",
        val adIdInput: String = "",
        val domainCheckResult: PiApiResult = PiApiResult.Idle,
        val statusBannerMessage: String? = null
    )

    val uiState: StateFlow<PiNexusUiState> = combine(
        repository.preferencesFlow,
        _transientState
    ) { prefs, transient ->
        val items = repository.buildChecklist(prefs.completedChecklistIds)
        PiNexusUiState(
            preferences = prefs,
            checklistItems = items,
            completedCount = items.count { it.isCompleted },
            totalCount = items.size,
            sdkEvents = transient.sdkEvents,
            browserUrlInput = transient.browserUrlInput,
            activeBrowserUrl = transient.activeBrowserUrl,
            isConsoleExpanded = transient.isConsoleExpanded,
            selectedAdFormat = transient.selectedAdFormat,
            apiResult = transient.apiResult,
            serverApiKeyInput = transient.serverApiKeyInput,
            accessTokenInput = transient.accessTokenInput,
            paymentIdInput = transient.paymentIdInput,
            txidInput = transient.txidInput,
            adIdInput = transient.adIdInput,
            domainCheckResult = transient.domainCheckResult,
            statusBannerMessage = transient.statusBannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PiNexusUiState(
            checklistItems = repository.buildChecklist(emptySet())
        )
    )

    fun toggleSandboxMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSandboxMode(enabled)
            val current = _transientState.value.activeBrowserUrl
            if (current.startsWith("file:///android_asset/pi_dapp/index.html")) {
                _transientState.update {
                    it.copy(activeBrowserUrl = "file:///android_asset/pi_dapp/index.html?sandbox=$enabled")
                }
            }
            recordSdkEvent(
                type = SdkEventType.INIT,
                method = "Pi.init",
                summary = "Switched SDK environment to ${if (enabled) "Sandbox Testnet" else "Mainnet"}",
                payloadJson = """{ "version": "2.0", "sandbox": $enabled }""",
                isError = false
            )
        }
    }

    fun updateBrowserUrlInput(url: String) {
        _transientState.update { it.copy(browserUrlInput = url) }
    }

    fun loadBrowserUrl(rawUrl: String) {
        val trimmed = rawUrl.trim()
        val resolved = when {
            trimmed.isEmpty() || trimmed == "sandbox" ->
                "file:///android_asset/pi_dapp/index.html?sandbox=${uiState.value.preferences.isSandboxMode}"
            trimmed.startsWith("pi://") ->
                "https://" + trimmed.removePrefix("pi://")
            trimmed.startsWith("https://") || trimmed.startsWith("http://") || trimmed.startsWith("file://") ->
                trimmed
            else -> "https://$trimmed"
        }
        _transientState.update {
            it.copy(
                browserUrlInput = resolved,
                activeBrowserUrl = resolved
            )
        }
        recordSdkEvent(
            type = SdkEventType.BRIDGE,
            method = "WebView.loadUrl",
            summary = "Loaded $resolved",
            payloadJson = null,
            isError = false
        )
    }

    fun loadBundledSandbox() {
        val sandbox = uiState.value.preferences.isSandboxMode
        val url = "file:///android_asset/pi_dapp/index.html?sandbox=$sandbox"
        _transientState.update {
            it.copy(
                browserUrlInput = "file:///android_asset/pi_dapp/index.html",
                activeBrowserUrl = url
            )
        }
    }

    fun toggleConsoleExpanded() {
        _transientState.update { it.copy(isConsoleExpanded = !it.isConsoleExpanded) }
    }

    fun clearSdkEvents() {
        _transientState.update { it.copy(sdkEvents = emptyList()) }
    }

    fun recordSdkEvent(
        type: SdkEventType,
        method: String,
        summary: String,
        payloadJson: String?,
        isError: Boolean
    ) {
        val event = PiSdkEvent(
            id = UUID.randomUUID().toString(),
            timestamp = timeFormatter.format(Date()),
            type = type,
            method = method,
            summary = summary,
            payloadJson = payloadJson?.takeIf { it.isNotBlank() },
            isError = isError
        )
        _transientState.update {
            it.copy(sdkEvents = (listOf(event) + it.sdkEvents).take(40))
        }
    }

    fun selectAdFormat(format: PiAdFormat) {
        _transientState.update { it.copy(selectedAdFormat = format) }
    }

    fun updateServerApiKey(value: String) {
        _transientState.update { it.copy(serverApiKeyInput = value) }
    }

    fun updateAccessToken(value: String) {
        _transientState.update { it.copy(accessTokenInput = value) }
    }

    fun updatePaymentId(value: String) {
        _transientState.update { it.copy(paymentIdInput = value) }
    }

    fun updateTxid(value: String) {
        _transientState.update { it.copy(txidInput = value) }
    }

    fun updateAdId(value: String) {
        _transientState.update { it.copy(adIdInput = value) }
    }

    fun verifyUserToken() {
        val token = _transientState.value.accessTokenInput
        viewModelScope.launch {
            _transientState.update { it.copy(apiResult = PiApiResult.Loading) }
            val result = repository.verifyAccessToken(token)
            _transientState.update { it.copy(apiResult = result) }
        }
    }

    fun fetchPaymentStatus() {
        val key = _transientState.value.serverApiKeyInput
        val pid = _transientState.value.paymentIdInput
        viewModelScope.launch {
            _transientState.update { it.copy(apiResult = PiApiResult.Loading) }
            val result = repository.getPaymentStatus(key, pid)
            _transientState.update { it.copy(apiResult = result) }
        }
    }

    fun approvePayment() {
        val key = _transientState.value.serverApiKeyInput
        val pid = _transientState.value.paymentIdInput
        viewModelScope.launch {
            _transientState.update { it.copy(apiResult = PiApiResult.Loading) }
            val result = repository.approvePayment(key, pid)
            _transientState.update { it.copy(apiResult = result) }
        }
    }

    fun completePayment() {
        val key = _transientState.value.serverApiKeyInput
        val pid = _transientState.value.paymentIdInput
        val txid = _transientState.value.txidInput
        viewModelScope.launch {
            _transientState.update { it.copy(apiResult = PiApiResult.Loading) }
            val result = repository.completePayment(key, pid, txid)
            _transientState.update { it.copy(apiResult = result) }
        }
    }

    fun verifyRewardedAdStatus() {
        val key = _transientState.value.serverApiKeyInput
        val adId = _transientState.value.adIdInput
        viewModelScope.launch {
            _transientState.update { it.copy(apiResult = PiApiResult.Loading) }
            val result = repository.verifyAdStatus(key, adId)
            _transientState.update { it.copy(apiResult = result) }
        }
    }

    fun toggleChecklistItem(itemId: String) {
        viewModelScope.launch {
            repository.toggleChecklistItem(itemId)
        }
    }

    fun saveAppConfiguration(
        appName: String,
        appDomainUrl: String,
        validationKey: String,
        bannerEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.saveAppConfig(appName, appDomainUrl, validationKey, bannerEnabled)
            _transientState.update {
                it.copy(statusBannerMessage = "Saved Pi Developer Portal settings.")
            }
        }
    }

    fun checkDomainValidation(domainUrl: String) {
        viewModelScope.launch {
            _transientState.update { it.copy(domainCheckResult = PiApiResult.Loading) }
            val result = repository.checkDomainValidationKey(domainUrl)
            _transientState.update { it.copy(domainCheckResult = result) }
        }
    }

    fun clearBannerMessage() {
        _transientState.update { it.copy(statusBannerMessage = null) }
    }

    fun buildExportKitText(): String {
        return repository.generateExportBundleText(uiState.value.preferences)
    }

    fun buildPiBrowserDeepLink(): String {
        val domain = uiState.value.preferences.appDomainUrl.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("pi://")
            .ifBlank { "develop.pi" }
        return "pi://$domain"
    }
}
