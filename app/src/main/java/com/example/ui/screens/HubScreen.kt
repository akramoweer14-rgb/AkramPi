package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.viewmodel.PiNexusUiState

@Composable
fun HubScreen(
    uiState: PiNexusUiState,
    piDeepLink: String,
    exportBundleText: String,
    onToggleSandbox: (Boolean) -> Unit,
    onOpenSandboxBrowser: () -> Unit,
    onOpenAdsAndPay: () -> Unit,
    onOpenChecklist: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val progressTarget = if (uiState.totalCount > 0) {
        uiState.completedCount.toFloat() / uiState.totalCount.toFloat()
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = 220f),
        label = "readiness_progress"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroBannerCard(
                uiState = uiState,
                onOpenSandboxBrowser = onOpenSandboxBrowser,
                onOpenPiBrowser = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(piDeepLink))
                    runCatching { context.startActivity(intent) }.onFailure {
                        onShowMessage("Pi Browser not detected on device. Deep link ready: $piDeepLink")
                    }
                },
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            EnvironmentToggleCard(
                isSandbox = uiState.preferences.isSandboxMode,
                piDeepLink = piDeepLink,
                onToggleSandbox = onToggleSandbox,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            ReadinessProgressCard(
                completed = uiState.completedCount,
                total = uiState.totalCount,
                progress = animatedProgress,
                onOpenChecklist = onOpenChecklist,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            HackathonPipelineCard(
                onOpenSandboxBrowser = onOpenSandboxBrowser,
                onOpenAdsAndPay = onOpenAdsAndPay,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        item {
            ExportKitCard(
                appName = uiState.preferences.appName,
                onExportClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "${uiState.preferences.appName} - Pi Browser Hackathon Kit")
                        putExtra(Intent.EXTRA_TEXT, exportBundleText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Export Pi Browser dApp Kit"))
                },
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
    }
}

@Composable
private fun HeroBannerCard(
    uiState: PiNexusUiState,
    onOpenSandboxBrowser: () -> Unit,
    onOpenPiBrowser: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(258.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_pi_hero_1797182358712),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC110820),
                                Color(0x99120822),
                                Color(0xEE0E0818)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art_1797182356691),
                        contentDescription = stringResource(R.string.cd_pi_emblem),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0x33F5A623),
                        border = BorderStroke(1.dp, Color(0x88F5A623))
                    ) {
                        Text(
                            text = stringResource(R.string.hero_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFBBF24),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = uiState.preferences.appName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFDCD3EE),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenSandboxBrowser,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF5A623),
                            contentColor = Color(0xFF1F1000)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_launch_sandbox_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_launch_sandbox), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenPiBrowser,
                        border = BorderStroke(1.dp, Color(0x99C4B5FD)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_open_pi_browser_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Pi Browser", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun EnvironmentToggleCard(
    isSandbox: Boolean,
    piDeepLink: String,
    onToggleSandbox: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isSandbox) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = if (isSandbox) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSandbox) stringResource(R.string.sandbox_mode_label)
                    else stringResource(R.string.mainnet_mode_label),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Deep link: $piDeepLink",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = isSandbox,
                onCheckedChange = onToggleSandbox,
                modifier = Modifier.testTag("hub_sandbox_switch")
            )
        }
    }
}

@Composable
private fun ReadinessProgressCard(
    completed: Int,
    total: Int,
    progress: Float,
    onOpenChecklist: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(66.dp)
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    strokeWidth = 6.dp
                )
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.tertiary,
                    strokeCap = StrokeCap.Round,
                    strokeWidth = 6.dp
                )
                Text(
                    text = "$completed/$total",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Hackathon Readiness",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (completed == total) {
                        "All Pi Browser & SDK v2.0 standards verified."
                    } else {
                        "${total - completed} standards remaining before Pi Developer Portal submission."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalButton(
                onClick = onOpenChecklist,
                modifier = Modifier.testTag("hub_open_checklist_button")
            ) {
                Text("Review")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun HackathonPipelineCard(
    onOpenSandboxBrowser: () -> Unit,
    onOpenAdsAndPay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Pi Hackathon Integration Architecture",
                style = MaterialTheme.typography.titleLarge
            )
            PipelineStepRow(
                icon = Icons.Default.VerifiedUser,
                title = "1. Pioneer Auth & Recovery",
                subtitle = "Pi.authenticate(['username', 'payments'], onIncompletePaymentFound) + GET /v2/me"
            )
            PipelineStepRow(
                icon = Icons.Default.Payments,
                title = "2. Two-Step U2A Payments",
                subtitle = "onReadyForServerApproval (/approve) -> blockchain tx -> onReadyForServerCompletion (/complete)"
            )
            PipelineStepRow(
                icon = Icons.Default.Campaign,
                title = "3. Pi Ad Network Monetization",
                subtitle = "Interstitial, Banner, & Server-Verified Rewarded Ads via Pi.Ads.showAd()"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenSandboxBrowser,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pipeline_test_sdk_button")
                ) {
                    Text("Test in WebView")
                }
                FilledTonalButton(
                    onClick = onOpenAdsAndPay,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pipeline_open_api_button")
                ) {
                    Text("API & Ads Studio")
                }
            }
        }
    }
}

@Composable
private fun PipelineStepRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ExportKitCard(
    appName: String,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Code,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.action_export_bundle),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Share ready-to-host HTML5 pi-sdk.js app, validation-key.txt, and backend routes for $appName.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onExportClick,
                modifier = Modifier.testTag("hub_export_kit_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share")
            }
        }
    }
}
