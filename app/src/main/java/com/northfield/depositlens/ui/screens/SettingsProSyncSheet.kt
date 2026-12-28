package com.northfield.depositlens.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.northfield.depositlens.BuildConfig
import com.northfield.depositlens.R
import com.northfield.depositlens.data.billing.BillingCatalogItem
import com.northfield.depositlens.domain.AppTier
import com.northfield.depositlens.domain.BillingPlan
import com.northfield.depositlens.ui.DepositLensUiState
import com.northfield.depositlens.ui.DepositLensViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsProSyncSheet(
    uiState: DepositLensUiState,
    viewModel: DepositLensViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
            TierStatusBanner(effectiveTier = uiState.effectiveTier)

            uiState.billingCatalog.forEach { item ->
                PlanCatalogRow(
                    item = item,
                    onBuy = {
                        if (activity != null) {
                            viewModel.launchBillingPurchase(activity, item.plan)
                        }
                    },
                )
            }

            OutlinedButton(
                onClick = viewModel::restorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.settings_restore_purchases))
            }

            if (BuildConfig.DEBUG) {
                ToggleRow(
                    title = stringResource(R.string.settings_pro_preview_label),
                    subtitle = stringResource(R.string.settings_pro_preview_desc),
                    checked = uiState.preferences.proPreviewEnabled,
                    onCheckedChange = viewModel::setProPreviewEnabled,
                    testTagName = "switch_pro_preview",
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            CloudSyncSection(uiState = uiState, viewModel = viewModel)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ToggleRow(
                title = stringResource(R.string.settings_dynamic_color),
                subtitle = stringResource(R.string.settings_dynamic_color_desc),
                checked = uiState.preferences.dynamicColorEnabled,
                onCheckedChange = viewModel::setDynamicColorEnabled,
                testTagName = "switch_dynamic_color",
            )

            TextButton(
                onClick = {
                    val uri = Uri.parse(
                        "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens",
                    )
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                },
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text(stringResource(R.string.settings_privacy_policy))
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("btn_close_settings"),
            ) {
                Text(stringResource(R.string.action_close))
            }
        }
    }
}

@Composable
private fun TierStatusBanner(effectiveTier: AppTier) {
    Surface(
        color = if (effectiveTier == AppTier.PRO) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = if (effectiveTier == AppTier.PRO) {
                stringResource(R.string.settings_pro_active)
            } else {
                stringResource(R.string.settings_free_active)
            },
            style = MaterialTheme.typography.titleMedium,
            color = if (effectiveTier == AppTier.PRO) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier
                .padding(12.dp)
                .testTag("text_tier_badge"),
        )
    }
}

@Composable
private fun PlanCatalogRow(item: BillingCatalogItem, onBuy: () -> Unit) {
    val labelRes = when (item.plan) {
        BillingPlan.MONTHLY -> R.string.settings_plan_monthly
        BillingPlan.YEARLY -> R.string.settings_plan_yearly
        BillingPlan.LIFETIME -> R.string.settings_plan_lifetime
    }
    val isBestValue = item.plan == BillingPlan.YEARLY
    val containerColor = if (isBestValue) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = if (isBestValue) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val tnumTitleStyle = MaterialTheme.typography.titleMedium.merge(
        TextStyle(fontFeatureSettings = "tnum"),
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(width = if (isBestValue) 1.5.dp else 1.dp, color = borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(labelRes, item.formattedPrice),
                style = tnumTitleStyle,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onBuy,
                modifier = Modifier.testTag("btn_buy_${item.plan.productId}"),
            ) {
                Text(item.formattedPrice)
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTagName))
    }
}

@Composable
private fun CloudSyncSection(uiState: DepositLensUiState, viewModel: DepositLensViewModel) {
    val context = LocalContext.current
    Text(stringResource(R.string.settings_sync_section), style = MaterialTheme.typography.titleMedium)
    val signedEmail = uiState.syncState.signedInEmail
    if (signedEmail != null) {
        Text(stringResource(R.string.settings_signed_in_as, signedEmail), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = viewModel::syncActiveUnitToCloud,
                enabled = !uiState.syncState.isSyncing,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_sync_now"),
            ) {
                Text(stringResource(R.string.settings_sync_now))
            }
            OutlinedButton(onClick = viewModel::signOut, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.settings_sign_out))
            }
        }
    } else {
        Text(
            text = stringResource(R.string.settings_sync_local_only),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = { viewModel.signInWithGoogle(context) },
            enabled = uiState.syncState.isFirebaseConfigured,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_google_sign_in"),
        ) {
            Text(stringResource(R.string.settings_sign_in_google))
        }
    }
}
