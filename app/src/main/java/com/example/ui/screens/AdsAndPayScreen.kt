package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.PiAdFormat
import com.example.data.model.PiApiResult
import com.example.ui.viewmodel.PiNexusUiState

@Composable
fun AdsAndPayScreen(
    uiState: PiNexusUiState,
    onSelectAdFormat: (PiAdFormat) -> Unit,
    onOpenInSandbox: () -> Unit,
    onServerApiKeyChange: (String) -> Unit,
    onAccessTokenChange: (String) -> Unit,
    onPaymentIdChange: (String) -> Unit,
    onTxidChange: (String) -> Unit,
    onAdIdChange: (String) -> Unit,
    onVerifyUserToken: () -> Unit,
    onFetchPaymentStatus: () -> Unit,
    onApprovePayment: () -> Unit,
    onCompletePayment: () -> Unit,
    onVerifyRewardedAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PiAdNetworkCard(
                selectedFormat = uiState.selectedAdFormat,
                bannerEnabled = uiState.preferences.bannerEnabled,
                onSelectFormat = onSelectAdFormat,
                onOpenInSandbox = onOpenInSandbox,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            PlatformApiVerifierCard(
                uiState = uiState,
                onServerApiKeyChange = onServerApiKeyChange,
                onAccessTokenChange = onAccessTokenChange,
                onPaymentIdChange = onPaymentIdChange,
                onTxidChange = onTxidChange,
                onAdIdChange = onAdIdChange,
                onVerifyUserToken = onVerifyUserToken,
                onFetchPaymentStatus = onFetchPaymentStatus,
                onApprovePayment = onApprovePayment,
                onCompletePayment = onCompletePayment,
                onVerifyRewardedAd = onVerifyRewardedAd,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            ApiResponseCard(
                result = uiState.apiResult,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
    }
}

@Composable
private fun PiAdNetworkCard(
    selectedFormat: PiAdFormat,
    bannerEnabled: Boolean,
    onSelectFormat: (PiAdFormat) -> Unit,
    onOpenInSandbox: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pi Ad Network Studio",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Hackathon monetization formats for Pi Browser apps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PiAdFormat.entries.forEach { format ->
                    FilterChip(
                        selected = format == selectedFormat,
                        onClick = { onSelectFormat(format) },
                        label = { Text(format.title) },
                        modifier = Modifier.testTag("ad_format_${format.name.lowercase()}")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = selectedFormat.sdkMethod,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = selectedFormat.summary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedFormat.requiresAuth) "Auth: Required" else "Auth: Optional",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedFormat.requiresAuth) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                        Text(
                            text = if (bannerEnabled) "Banner Slot: Active" else "Banner Slot: Off",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Verification: ${selectedFormat.serverVerificationEndpoint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onOpenInSandbox,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ads_test_in_sandbox_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Run ${selectedFormat.title} in WebView Sandbox")
            }
        }
    }
}

@Composable
private fun PlatformApiVerifierCard(
    uiState: PiNexusUiState,
    onServerApiKeyChange: (String) -> Unit,
    onAccessTokenChange: (String) -> Unit,
    onPaymentIdChange: (String) -> Unit,
    onTxidChange: (String) -> Unit,
    onAdIdChange: (String) -> Unit,
    onVerifyUserToken: () -> Unit,
    onFetchPaymentStatus: () -> Unit,
    onApprovePayment: () -> Unit,
    onCompletePayment: () -> Unit,
    onVerifyRewardedAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Pi Platform API v2 Verifier",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Live requests to https://api.minepi.com/v2/ (in-memory only, never persisted)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = uiState.serverApiKeyInput,
                onValueChange = onServerApiKeyChange,
                label = { Text("Server API Key (Authorization: Key ...)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("server_api_key_input")
            )

            OutlinedTextField(
                value = uiState.accessTokenInput,
                onValueChange = onAccessTokenChange,
                label = { Text("Pioneer accessToken (for GET /v2/me)") },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("access_token_input")
            )

            FilledTonalButton(
                onClick = onVerifyUserToken,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("verify_me_button")
            ) {
                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Verify Pioneer Token (GET /v2/me)")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.paymentIdInput,
                    onValueChange = onPaymentIdChange,
                    label = { Text("Payment ID") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("payment_id_input")
                )
                OutlinedTextField(
                    value = uiState.txidInput,
                    onValueChange = onTxidChange,
                    label = { Text("Blockchain TxID") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("txid_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onFetchPaymentStatus,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("check_payment_button")
                ) {
                    Text("Status", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onApprovePayment,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("approve_payment_button")
                ) {
                    Text("Approve", maxLines = 1)
                }
                Button(
                    onClick = onCompletePayment,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("complete_payment_button")
                ) {
                    Text("Complete", maxLines = 1)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.adIdInput,
                    onValueChange = onAdIdChange,
                    label = { Text("Rewarded Ad ID (adId)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ad_id_input")
                )
                FilledTonalButton(
                    onClick = onVerifyRewardedAd,
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("verify_ad_status_button")
                ) {
                    Text("Verify Ad")
                }
            }
        }
    }
}

@Composable
private fun ApiResponseCard(
    result: PiApiResult,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "API Response Output",
                style = MaterialTheme.typography.titleSmall
            )
            when (result) {
                PiApiResult.Idle -> {
                    Text(
                        text = "No API call executed yet. Enter credentials from Pi Developer Portal to test real Platform API v2 responses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PiApiResult.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Contacting api.minepi.com...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is PiApiResult.Success -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${result.endpoint} • HTTP ${result.statusCode} (${result.latencyMs}ms)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = result.responseBody,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                is PiApiResult.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${result.endpoint}${result.statusCode?.let { " • HTTP $it" } ?: ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Text(
                        text = result.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
