package com.northfield.depositlens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.depositlens.ui.DepositLensViewModel
import com.northfield.depositlens.ui.screens.TimelineWorkbenchScreen
import com.northfield.depositlens.ui.theme.DepositLensTheme
import com.northfield.depositlens.widget.ShortcutSyncHelper

class MainActivity : ComponentActivity() {

    private val viewModel: DepositLensViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            DepositLensTheme(dynamicColor = uiState.preferences.dynamicColorEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true },
                ) {
                    TimelineWorkbenchScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBillingOnResume()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val uri = extractParcelableUri(intent, Intent.EXTRA_STREAM) ?: intent.data
                if (uri != null) {
                    viewModel.setPendingSharedUris(listOf(uri))
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val uris = extractParcelableUriList(intent, Intent.EXTRA_STREAM)
                if (uris.isNotEmpty()) {
                    viewModel.setPendingSharedUris(uris)
                }
            }
            Intent.ACTION_VIEW -> {
                val uri = intent.data
                if (uri != null) {
                    viewModel.setPendingSharedUris(listOf(uri))
                }
            }
            ShortcutSyncHelper.ACTION_OPEN_UNIT -> {
                val unitId = intent.getStringExtra(ShortcutSyncHelper.EXTRA_UNIT_ID)
                if (!unitId.isNullOrBlank()) {
                    viewModel.selectUnit(unitId)
                }
            }
            "com.northfield.depositlens.ACTION_NEW_UNIT" -> {
                viewModel.triggerOpenNewUnit()
            }
            "com.northfield.depositlens.ACTION_OPEN_LEDGER" -> {
                viewModel.triggerOpenLedger()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractParcelableUri(intent: Intent, key: String): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(key, Uri::class.java)
        } else {
            intent.getParcelableExtra(key)
        }

    @Suppress("DEPRECATION")
    private fun extractParcelableUriList(intent: Intent, key: String): List<Uri> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(key, Uri::class.java).orEmpty()
        } else {
            intent.getParcelableArrayListExtra<Uri>(key).orEmpty()
        }
}
