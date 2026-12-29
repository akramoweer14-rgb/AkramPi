package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.PiSdkEvent
import com.example.data.model.SdkEventType
import com.example.ui.viewmodel.PiNexusUiState

private class PiBridgeInterface(
    private val onEvent: (SdkEventType, String, String, String?, Boolean) -> Unit
) {
    @JavascriptInterface
    fun onSdkEvent(
        type: String,
        method: String,
        summary: String,
        payloadJson: String?,
        isError: Boolean
    ) {
        val parsedType = when (type.uppercase()) {
            "INIT" -> SdkEventType.INIT
            "AUTH" -> SdkEventType.AUTH
            "PAYMENT" -> SdkEventType.PAYMENT
            "ADS" -> SdkEventType.ADS
            "ERROR" -> SdkEventType.ERROR
            else -> SdkEventType.BRIDGE
        }
        onEvent(parsedType, method, summary, payloadJson, isError)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PiBrowserScreen(
    uiState: PiNexusUiState,
    onUrlInputChange: (String) -> Unit,
    onLoadUrl: (String) -> Unit,
    onLoadBundledSandbox: () -> Unit,
    onToggleSandbox: (Boolean) -> Unit,
    onToggleConsole: () -> Unit,
    onClearLogs: () -> Unit,
    onRecordEvent: (SdkEventType, String, String, String?, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val textToolbar = LocalTextToolbar.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var loadingProgress by remember { mutableIntStateOf(100) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> {
                    if (textToolbar.status == TextToolbarStatus.Shown) {
                        textToolbar.hide()
                    }
                    webViewRef?.clearFocus()
                    webViewRef?.onPause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Address Bar & Quick Controls
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.browserUrlInput,
                        onValueChange = onUrlInputChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("browser_url_input"),
                        singleLine = true,
                        label = { Text("Pi App URL or Sandbox") },
                        leadingIcon = {
                            Icon(Icons.Default.Language, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                if (textToolbar.status == TextToolbarStatus.Shown) {
                                    textToolbar.hide()
                                }
                                focusManager.clearFocus()
                                onLoadUrl(uiState.browserUrlInput)
                            }
                        )
                    )
                    IconButton(
                        onClick = {
                            if (textToolbar.status == TextToolbarStatus.Shown) {
                                textToolbar.hide()
                            }
                            focusManager.clearFocus()
                            webViewRef?.reload() ?: onLoadUrl(uiState.browserUrlInput)
                        },
                        modifier = Modifier.testTag("reload_webview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_reload_webview)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.preferences.isSandboxMode,
                        onClick = { onToggleSandbox(!uiState.preferences.isSandboxMode) },
                        label = {
                            Text(
                                if (uiState.preferences.isSandboxMode) "Sandbox: ON" else "Mainnet",
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("sandbox_toggle_chip")
                    )
                    AssistChip(
                        onClick = onLoadBundledSandbox,
                        label = { Text("Local dApp") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("load_bundled_dapp_chip")
                    )
                    Spacer(Modifier.weight(1f))
                    AssistChip(
                        onClick = {
                            val targetUri = Uri.parse(
                                if (uiState.browserUrlInput.startsWith("pi://")) {
                                    uiState.browserUrlInput
                                } else {
                                    "pi://${uiState.preferences.appDomainUrl.removePrefix("https://").removePrefix("http://").ifBlank { "develop.pi" }}"
                                }
                            )
                            val intent = Intent(Intent.ACTION_VIEW, targetUri)
                            runCatching { context.startActivity(intent) }.onFailure {
                                onRecordEvent(
                                    SdkEventType.BRIDGE,
                                    "Intent(pi://)",
                                    "Pi Browser app not installed on device; install Pi Browser to open $targetUri",
                                    null,
                                    false
                                )
                            }
                        },
                        label = { Text("Pi Browser") },
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            leadingIconContentColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier.testTag("launch_external_pi_browser_chip")
                    )
                }
            }
        }

        if (loadingProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadingProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
            )
        }

        // Embedded WebView Workspace
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surface
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("pi_webview_container"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        addJavascriptInterface(
                            PiBridgeInterface { type, method, summary, payload, isError ->
                                post {
                                    onRecordEvent(type, method, summary, payload, isError)
                                }
                            },
                            "PiNexusBridge"
                        )
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return false
                                if (uri.scheme == "pi") {
                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                    runCatching { ctx.startActivity(intent) }
                                    return true
                                }
                                return false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    onRecordEvent(
                                        SdkEventType.ERROR,
                                        "WebView",
                                        "Failed to load ${request.url}: ${error?.description}",
                                        null,
                                        true
                                    )
                                }
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadingProgress = newProgress
                            }

                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                consoleMessage?.let { msg ->
                                    if (msg.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                                        onRecordEvent(
                                            SdkEventType.ERROR,
                                            "console.error",
                                            msg.message(),
                                            null,
                                            true
                                        )
                                    }
                                }
                                return super.onConsoleMessage(consoleMessage)
                            }
                        }
                        loadUrl(uiState.activeBrowserUrl)
                        webViewRef = this
                    }
                },
                update = { webView ->
                    if (webView.url != uiState.activeBrowserUrl &&
                        !(uiState.activeBrowserUrl.startsWith("file://") &&
                            webView.url?.startsWith(uiState.activeBrowserUrl) == true)
                    ) {
                        webView.loadUrl(uiState.activeBrowserUrl)
                    }
                },
                onRelease = { webView ->
                    if (textToolbar.status == TextToolbarStatus.Shown) {
                        textToolbar.hide()
                    }
                    webView.clearFocus()
                    webView.stopLoading()
                    webView.onPause()
                    webView.removeJavascriptInterface("PiNexusBridge")
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    webView.removeAllViews()
                    webView.destroy()
                    if (webViewRef === webView) {
                        webViewRef = null
                    }
                }
            )
        }

        // Collapsible Live SDK Console
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Live Pi SDK Console (${uiState.sdkEvents.size})",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onClearLogs,
                        modifier = Modifier.testTag("clear_sdk_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ClearAll,
                            contentDescription = stringResource(R.string.cd_clear_logs),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleConsole,
                        modifier = Modifier.testTag("toggle_sdk_console_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isConsoleExpanded) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                            contentDescription = stringResource(R.string.cd_toggle_console)
                        )
                    }
                }

                AnimatedVisibility(visible = uiState.isConsoleExpanded) {
                    if (uiState.sdkEvents.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.BugReport,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Tap buttons in the dApp workspace above to trace Pi.authenticate, Pi.createPayment, and Pi.Ads events.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 170.dp),
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(uiState.sdkEvents, key = { it.id }) { event ->
                                SdkEventRow(event = event)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SdkEventRow(event: PiSdkEvent) {
    val badgeColor = when {
        event.isError || event.type == SdkEventType.ERROR -> MaterialTheme.colorScheme.error
        event.type == SdkEventType.PAYMENT -> MaterialTheme.colorScheme.secondary
        event.type == SdkEventType.ADS -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Text(
                    text = event.method,
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = event.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = event.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            event.payloadJson?.let { json ->
                Text(
                    text = json,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
