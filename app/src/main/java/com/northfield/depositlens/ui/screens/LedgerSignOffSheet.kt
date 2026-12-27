package com.northfield.depositlens.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.depositlens.R
import com.northfield.depositlens.domain.AppTier
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.LedgerSummary
import com.northfield.depositlens.domain.SignatureRecord
import com.northfield.depositlens.domain.TurnoverUnit
import com.northfield.depositlens.ui.DepositLensViewModel
import com.northfield.depositlens.ui.components.SignaturePadCanvas
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerSignOffSheet(
    unit: TurnoverUnit,
    summary: LedgerSummary,
    signature: SignatureRecord?,
    effectiveTier: AppTier,
    lastExportedFile: File?,
    viewModel: DepositLensViewModel,
    onDismiss: () -> Unit,
) {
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
            Text(stringResource(R.string.ledger_title), style = MaterialTheme.typography.headlineMedium)
            LedgerTotalsBox(summary = summary)
            LedgerLineItemsSection(summary = summary)

            Text(stringResource(R.string.ledger_signatures_section), style = MaterialTheme.typography.titleMedium)
            SignaturePadCanvas(
                title = stringResource(R.string.ledger_landlord_sig),
                signedAt = signature?.landlordSignedAt,
                canvasTestTag = "canvas_landlord_signature",
                saveButtonTestTag = "btn_save_landlord_sig",
                clearButtonTestTag = "btn_clear_landlord_sig",
                onSaveSignature = { viewModel.saveSignature(true, it) },
                onClearSignature = { viewModel.clearSignature(true) },
            )
            SignaturePadCanvas(
                title = stringResource(R.string.ledger_tenant_sig),
                signedAt = signature?.tenantSignedAt,
                canvasTestTag = "canvas_tenant_signature",
                saveButtonTestTag = "btn_save_tenant_sig",
                clearButtonTestTag = "btn_clear_tenant_sig",
                onSaveSignature = { viewModel.saveSignature(false, it) },
                onClearSignature = { viewModel.clearSignature(false) },
            )

            LedgerExportSection(
                unit = unit,
                effectiveTier = effectiveTier,
                lastExportedFile = lastExportedFile,
                viewModel = viewModel,
            )

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("btn_close_ledger"),
            ) {
                Text(stringResource(R.string.action_close))
            }
        }
    }
}

@Composable
private fun LedgerTotalsBox(summary: LedgerSummary) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LedgerSummaryRow(
                label = stringResource(R.string.summary_deposit_held),
                amount = DepreciationEngine.formatCents(summary.depositHeldCents),
            )
            LedgerSummaryRow(
                label = stringResource(R.string.summary_deductions),
                amount = "-${DepreciationEngine.formatCents(summary.totalDeductionsCents)}",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LedgerSummaryRow(
                label = if (summary.balanceDueCents > 0L) {
                    stringResource(R.string.summary_balance_due)
                } else {
                    stringResource(R.string.summary_net_refund)
                },
                amount = DepreciationEngine.formatCents(
                    if (summary.balanceDueCents > 0L) summary.balanceDueCents else summary.netRefundCents,
                ),
            )
        }
    }
}

@Composable
private fun LedgerLineItemsSection(summary: LedgerSummary) {
    val tnum = TextStyle(fontFeatureSettings = "tnum")
    Text(stringResource(R.string.ledger_itemized_section), style = MaterialTheme.typography.titleMedium)
    if (summary.lineItems.isEmpty()) {
        Text(
            text = stringResource(R.string.ledger_no_deductions),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    summary.lineItems.forEach { line ->
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${line.roomName} · ${line.itemTitle}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${conditionLabel(line.condition)} · ${line.remainingLifePercent}% life",
                        style = MaterialTheme.typography.bodyMedium.merge(tnum),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = DepreciationEngine.formatCents(line.proratedDeductionCents),
                    style = MaterialTheme.typography.titleMedium.merge(tnum),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LedgerExportSection(
    unit: TurnoverUnit,
    effectiveTier: AppTier,
    lastExportedFile: File?,
    viewModel: DepositLensViewModel,
) {
    val context = LocalContext.current
    Text(stringResource(R.string.ledger_export_section), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = viewModel::exportCsvReport, modifier = Modifier.testTag("btn_export_csv")) {
            Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_csv))
        }
        OutlinedButton(
            onClick = {
                val summaryText = viewModel.buildPlainTextSummary() ?: return@OutlinedButton
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "${unit.unitName} Deposit Statement")
                    putExtra(Intent.EXTRA_TEXT, summaryText)
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            },
            modifier = Modifier.testTag("btn_export_text"),
        ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_text))
        }
        Button(onClick = viewModel::exportCourtPdfReport, modifier = Modifier.testTag("btn_export_pdf")) {
            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_pdf))
        }
    }
    if (effectiveTier != AppTier.PRO) {
        Text(
            text = stringResource(R.string.ledger_pro_pdf_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (lastExportedFile != null) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = stringResource(R.string.ledger_export_saved, lastExportedFile.name),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("text_export_saved"),
            )
            OutlinedButton(
                onClick = {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        lastExportedFile,
                    )
                    val mime = if (lastExportedFile.extension == "pdf") "application/pdf" else "text/csv"
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = mime
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, null))
                },
            ) {
                Text(stringResource(R.string.action_export_text))
            }
        }
    }
}

@Composable
private fun LedgerSummaryRow(label: String, amount: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
        )
    }
}
