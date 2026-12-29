package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.PiApiResult
import com.example.data.model.PiChecklistItem
import com.example.ui.viewmodel.PiNexusUiState

@Composable
fun ChecklistScreen(
    uiState: PiNexusUiState,
    exportBundleText: String,
    onToggleItem: (String) -> Unit,
    onSaveAppConfig: (String, String, String, Boolean) -> Unit,
    onCheckDomainValidation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var appName by remember(uiState.preferences.appName) {
        mutableStateOf(uiState.preferences.appName)
    }
    var appDomain by remember(uiState.preferences.appDomainUrl) {
        mutableStateOf(uiState.preferences.appDomainUrl)
    }
    var validationKey by remember(uiState.preferences.validationKey) {
        mutableStateOf(uiState.preferences.validationKey)
    }
    var bannerEnabled by remember(uiState.preferences.bannerEnabled) {
        mutableStateOf(uiState.preferences.bannerEnabled)
    }

    LaunchedEffect(uiState.preferences) {
        appName = uiState.preferences.appName
        appDomain = uiState.preferences.appDomainUrl
        validationKey = uiState.preferences.validationKey
        bannerEnabled = uiState.preferences.bannerEnabled
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PortalConfigCard(
                appName = appName,
                appDomain = appDomain,
                validationKey = validationKey,
                bannerEnabled = bannerEnabled,
                domainCheckResult = uiState.domainCheckResult,
                onAppNameChange = { appName = it },
                onAppDomainChange = { appDomain = it },
                onValidationKeyChange = { validationKey = it },
                onBannerEnabledChange = { bannerEnabled = it },
                onSave = { onSaveAppConfig(appName, appDomain, validationKey, bannerEnabled) },
                onVerifyDomain = { onCheckDomainValidation(appDomain) },
                onExport = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "$appName - Pi Browser Hackathon Kit")
                        putExtra(Intent.EXTRA_TEXT, exportBundleText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Export Pi Browser dApp Kit"))
                },
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Hackathon Standards (${uiState.completedCount}/${uiState.totalCount})",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Persisted",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        items(uiState.checklistItems, key = { it.id }) { item ->
            ChecklistItemCard(
                item = item,
                onToggle = { onToggleItem(item.id) },
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
    }
}

@Composable
private fun PortalConfigCard(
    appName: String,
    appDomain: String,
    validationKey: String,
    bannerEnabled: Boolean,
    domainCheckResult: PiApiResult,
    onAppNameChange: (String) -> Unit,
    onAppDomainChange: (String) -> Unit,
    onValidationKeyChange: (String) -> Unit,
    onBannerEnabledChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onVerifyDomain: () -> Unit,
    onExport: () -> Unit,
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
                    imageVector = Icons.Default.Dns,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column {
                    Text(
                        text = "Pi Developer Portal Configuration",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Configure domain & validation-key.txt for Pi Browser listing",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = appName,
                onValueChange = onAppNameChange,
                label = { Text("Pi App Display Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portal_app_name_input")
            )

            OutlinedTextField(
                value = appDomain,
                onValueChange = onAppDomainChange,
                label = { Text("Hosting Domain (https://...)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portal_domain_input")
            )

            OutlinedTextField(
                value = validationKey,
                onValueChange = onValidationKeyChange,
                label = { Text("validation-key.txt Token") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portal_validation_key_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable Pi Banner Ads", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Includes safe-area banner config in exported Pi Browser kit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = bannerEnabled,
                    onCheckedChange = onBannerEnabledChange,
                    modifier = Modifier.testTag("portal_banner_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSave,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("portal_save_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save")
                }
                FilledTonalButton(
                    onClick = onVerifyDomain,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("portal_verify_domain_button")
                ) {
                    Text("Check Key")
                }
                FilledTonalButton(
                    onClick = onExport,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("portal_export_kit_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Kit")
                }
            }

            when (domainCheckResult) {
                PiApiResult.Idle -> Unit
                PiApiResult.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Checking /validation-key.txt...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is PiApiResult.Success -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Found validation-key.txt (HTTP ${domainCheckResult.statusCode}): ${domainCheckResult.responseBody.take(60)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                is PiApiResult.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = domainCheckResult.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistItemCard(
    item: PiChecklistItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("checklist_item_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (item.isCompleted) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            1.dp,
            if (item.isCompleted) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("checklist_checkbox_${item.id}")
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "• ${item.standardTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (item.isCompleted) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = if (item.isCompleted) MaterialTheme.colorScheme.tertiary
                else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(20.dp)
            )
        }
    }
}
