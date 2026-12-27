package com.northfield.depositlens.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.depositlens.R
import com.northfield.depositlens.domain.AiDeltaAnalysis
import com.northfield.depositlens.domain.AssetCategory
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.PhotoSlot
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.ui.DepositLensUiState
import com.northfield.depositlens.ui.DepositLensViewModel
import com.northfield.depositlens.ui.RoomAuditUpdate
import com.northfield.depositlens.ui.components.CompareCurtainCanvas
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomInspectorSheet(
    room: RoomComparison,
    uiState: DepositLensUiState,
    viewModel: DepositLensViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var condition by remember(room.id) { mutableStateOf(room.condition) }
    var category by remember(room.id) { mutableStateOf(room.assetCategory) }
    var ageText by remember(room.id) { mutableStateOf(room.assetAgeMonths.toString()) }
    var repairText by remember(room.id) {
        mutableStateOf(if (room.repairCostCents > 0L) (room.repairCostCents / 100.0).toString() else "")
    }
    var notes by remember(room.id) { mutableStateOf(room.notes) }
    var ghostOpacity by remember(room.id) { mutableFloatStateOf(0f) }
    var pendingPhotoSlot by remember { mutableStateOf(PhotoSlot.MOVE_OUT) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.attachPhotoToRoom(room.id, pendingPhotoSlot, uri)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) viewModel.attachPhotoToRoom(room.id, pendingPhotoSlot, uri)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        RoomInspectorBody(
            room = room,
            uiState = uiState,
            condition = condition,
            category = category,
            ageText = ageText,
            repairText = repairText,
            notes = notes,
            ghostOpacity = ghostOpacity,
            onGhostOpacityChange = { ghostOpacity = it },
            onConditionChange = { condition = it },
            onCategoryChange = { category = it },
            onAgeChange = { ageText = it },
            onRepairChange = { repairText = it },
            onNotesChange = { notes = it },
            onPickMoveIn = {
                pendingPhotoSlot = PhotoSlot.MOVE_IN
                galleryPicker.launch("image/*")
            },
            onPickMoveOut = {
                pendingPhotoSlot = PhotoSlot.MOVE_OUT
                galleryPicker.launch("image/*")
            },
            onCaptureMoveOut = {
                pendingPhotoSlot = PhotoSlot.MOVE_OUT
                val file = viewModel.createCameraCaptureFile()
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                pendingCameraUri = uri
                cameraLauncher.launch(uri)
            },
            onAnalyze = { viewModel.runAiDeltaDraft(room.id) },
            onApplyAi = { viewModel.applyAiDraft(room.id) },
            onDismiss = onDismiss,
            onSave = {
                val parsedAge = ageText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                val parsedRepairCents = ((repairText.toDoubleOrNull() ?: 0.0) * 100.0)
                    .toLong()
                    .coerceAtLeast(0L)
                viewModel.updateRoomAudit(
                    RoomAuditUpdate(
                        roomId = room.id,
                        condition = condition,
                        category = category,
                        ageMonths = parsedAge,
                        repairCostCents = parsedRepairCents,
                        notes = notes,
                    ),
                )
                onDismiss()
            },
        )
    }
}

@Composable
private fun RoomInspectorBody(
    room: RoomComparison,
    uiState: DepositLensUiState,
    condition: AuditCondition,
    category: AssetCategory,
    ageText: String,
    repairText: String,
    notes: String,
    ghostOpacity: Float,
    onGhostOpacityChange: (Float) -> Unit,
    onConditionChange: (AuditCondition) -> Unit,
    onCategoryChange: (AssetCategory) -> Unit,
    onAgeChange: (String) -> Unit,
    onRepairChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPickMoveIn: () -> Unit,
    onPickMoveOut: () -> Unit,
    onCaptureMoveOut: () -> Unit,
    onAnalyze: () -> Unit,
    onApplyAi: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val parsedAge = ageText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val parsedRepairCents = ((repairText.toDoubleOrNull() ?: 0.0) * 100.0).toLong().coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { testTagsAsResourceId = true },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("${room.roomName} — ${room.itemTitle}", style = MaterialTheme.typography.headlineMedium)

        CompareCurtainCanvas(
            roomName = room.roomName,
            condition = condition,
            moveInPhotoPath = room.moveInPhotoPath,
            moveOutPhotoPath = room.moveOutPhotoPath,
            moveInTimestamp = room.moveInTimestamp,
            moveOutTimestamp = room.moveOutTimestamp,
            ghostOverlayAlpha = ghostOpacity,
        )

        GhostOpacityControl(ghostOpacity = ghostOpacity, onValueChange = onGhostOpacityChange)
        PhotoActionRow(
            room = room,
            onPickMoveIn = onPickMoveIn,
            onPickMoveOut = onPickMoveOut,
            onCaptureMoveOut = onCaptureMoveOut,
        )
        AuditControlsSection(
            condition = condition,
            category = category,
            ageText = ageText,
            repairText = repairText,
            notes = notes,
            parsedAge = parsedAge,
            parsedRepairCents = parsedRepairCents,
            onConditionChange = onConditionChange,
            onCategoryChange = onCategoryChange,
            onAgeChange = onAgeChange,
            onRepairChange = onRepairChange,
            onNotesChange = onNotesChange,
        )
        AiDeltaSection(
            isLoading = uiState.isAiLoading,
            aiDraft = uiState.aiDraft,
            onAnalyze = onAnalyze,
            onApply = onApplyAi,
        )
        InspectorFooterActions(onDismiss = onDismiss, onSave = onSave)
    }
}

@Composable
private fun GhostOpacityControl(ghostOpacity: Float, onValueChange: (Float) -> Unit) {
    Text(
        text = stringResource(R.string.inspector_curtain_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Column {
        Text(
            text = stringResource(R.string.inspector_ghost_label, (ghostOpacity * 100).roundToInt()),
            style = MaterialTheme.typography.labelLarge.merge(TextStyle(fontFeatureSettings = "tnum")),
        )
        Slider(
            value = ghostOpacity,
            onValueChange = onValueChange,
            valueRange = 0f..0.85f,
            modifier = Modifier.testTag("slider_ghost_opacity"),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuditControlsSection(
    condition: AuditCondition,
    category: AssetCategory,
    ageText: String,
    repairText: String,
    notes: String,
    parsedAge: Int,
    parsedRepairCents: Long,
    onConditionChange: (AuditCondition) -> Unit,
    onCategoryChange: (AssetCategory) -> Unit,
    onAgeChange: (String) -> Unit,
    onRepairChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val remainingPercent = DepreciationEngine.calculateRemainingLifePercent(category, parsedAge)
    val proratedDeduction = DepreciationEngine.calculateProratedDeductionCents(
        condition,
        category,
        parsedAge,
        parsedRepairCents,
    )

    Text(stringResource(R.string.inspector_condition_label), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AuditCondition.entries.forEach { item ->
            FilterChip(
                selected = condition == item,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onConditionChange(item)
                },
                label = { Text(conditionLabel(item)) },
                modifier = Modifier.testTag("chip_condition_${item.name.lowercase()}"),
            )
        }
    }

    Text(stringResource(R.string.inspector_asset_category), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AssetCategory.entries.forEach { cat ->
            FilterChip(
                selected = category == cat,
                onClick = { onCategoryChange(cat) },
                label = { Text(assetCategoryLabel(cat)) },
                modifier = Modifier.testTag("chip_asset_${cat.name.lowercase()}"),
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = ageText,
            onValueChange = onAgeChange,
            label = { Text(stringResource(R.string.inspector_age_months)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_asset_age_months"),
        )
        OutlinedTextField(
            value = repairText,
            onValueChange = onRepairChange,
            label = { Text(stringResource(R.string.inspector_repair_cost)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("input_repair_cost"),
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.inspector_useful_life, category.usefulLifeYears, remainingPercent),
                style = MaterialTheme.typography.labelLarge.merge(TextStyle(fontFeatureSettings = "tnum")),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = stringResource(
                    R.string.inspector_prorated_deduction,
                    DepreciationEngine.formatCents(proratedDeduction),
                ),
                style = MaterialTheme.typography.titleMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("text_prorated_deduction"),
            )
        }
    }

    OutlinedTextField(
        value = notes,
        onValueChange = onNotesChange,
        label = { Text(stringResource(R.string.inspector_notes_label)) },
        minLines = 2,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_room_notes"),
    )
}

@Composable
private fun InspectorFooterActions(onDismiss: () -> Unit, onSave: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.action_close))
        }
        Button(
            onClick = onSave,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_save_room_audit"),
        ) {
            Text(stringResource(R.string.action_save))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoActionRow(
    room: RoomComparison,
    onPickMoveIn: () -> Unit,
    onPickMoveOut: () -> Unit,
    onCaptureMoveOut: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPickMoveIn, modifier = Modifier.testTag("btn_import_move_in")) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.inspector_move_in_photo))
            }
            OutlinedButton(onClick = onPickMoveOut, modifier = Modifier.testTag("btn_import_move_out")) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.inspector_move_out_photo))
            }
            OutlinedButton(onClick = onCaptureMoveOut, modifier = Modifier.testTag("btn_capture_move_out")) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_capture_photo))
            }
        }
        val hashNote = listOfNotNull(
            room.moveInPhotoHash?.let { "In: #${it.take(8)}" },
            room.moveOutPhotoHash?.let { "Out: #${it.take(8)}" },
        ).joinToString(" · ")
        if (hashNote.isNotBlank()) {
            Text(
                text = "${stringResource(R.string.inspector_photo_attached)} ($hashNote)",
                style = MaterialTheme.typography.labelMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun AiDeltaSection(
    isLoading: Boolean,
    aiDraft: AiDeltaAnalysis?,
    onAnalyze: () -> Unit,
    onApply: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onAnalyze,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("btn_ai_delta"),
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.inspector_ai_button))
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = stringResource(R.string.inspector_ai_pro_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(stringResource(R.string.inspector_ai_loading), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (aiDraft != null) {
                Text(aiDraft.neutralSummary, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = aiDraft.wearVsDamageRationale,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = onApply, modifier = Modifier.testTag("btn_apply_ai_draft")) {
                    Text(stringResource(R.string.inspector_apply_ai))
                }
            }
        }
    }
}
