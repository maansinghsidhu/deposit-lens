package com.northfield.depositlens.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.depositlens.R
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.LedgerSummary
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.TurnoverUnit
import com.northfield.depositlens.ui.DepositLensUiState
import com.northfield.depositlens.ui.DepositLensViewModel
import com.northfield.depositlens.ui.theme.StatusDamageDark
import com.northfield.depositlens.ui.theme.StatusDamageLight
import com.northfield.depositlens.ui.theme.StatusFairWearDark
import com.northfield.depositlens.ui.theme.StatusFairWearLight
import com.northfield.depositlens.ui.theme.StatusMissingDark
import com.northfield.depositlens.ui.theme.StatusMissingLight
import com.northfield.depositlens.ui.theme.StatusUnchangedDark
import com.northfield.depositlens.ui.theme.StatusUnchangedLight

@Composable
fun TimelineWorkbenchScreen(
    viewModel: DepositLensViewModel,
    uiState: DepositLensUiState,
) {
    var showCreateUnitDialog by rememberSaveable { mutableStateOf(false) }
    var showAddRoomDialog by rememberSaveable { mutableStateOf(false) }
    var showLedgerSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var unitPendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val unitPendingDelete = uiState.units.firstOrNull { it.id == unitPendingDeleteId }

    val openNewUnitTrigger by viewModel.shouldOpenNewUnitDialog.collectAsStateWithLifecycle()
    val openLedgerTrigger by viewModel.shouldOpenLedgerSheet.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val proLockedMsg = stringResource(R.string.pro_locked_message)

    LaunchedEffect(openNewUnitTrigger) {
        if (openNewUnitTrigger) {
            showCreateUnitDialog = true
            viewModel.consumeNewUnitTrigger()
        }
    }
    LaunchedEffect(openLedgerTrigger) {
        if (openLedgerTrigger) {
            showLedgerSheet = true
            viewModel.consumeLedgerTrigger()
        }
    }
    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        if (msg == "PRO_LOCKED") {
            snackbarHostState.showSnackbar(proLockedMsg)
            showSettingsSheet = true
        } else {
            snackbarHostState.showSnackbar(msg)
        }
        viewModel.clearStatusBanner()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            EditorialMastheadBar(
                units = uiState.units,
                activeUnit = uiState.activeUnit,
                onSelectUnit = viewModel::selectUnit,
                onOpenNewUnit = { showCreateUnitDialog = true },
                onOpenLedger = { showLedgerSheet = true },
                onOpenSettings = { showSettingsSheet = true },
                onRequestDeleteUnit = { unitPendingDeleteId = it.id },
            )
        },
        bottomBar = {
            if (uiState.activeUnit != null) {
                WorkbenchBottomBar(
                    onAddRoom = { showAddRoomDialog = true },
                    onOpenLedger = { showLedgerSheet = true },
                )
            }
        },
    ) { innerPadding ->
        val activeUnit = uiState.activeUnit
        if (activeUnit == null) {
            EmptyPortfolioHero(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                onCreateUnit = { showCreateUnitDialog = true },
            )
        } else {
            TimelineRoomList(
                unit = activeUnit,
                rooms = uiState.rooms,
                summary = uiState.ledgerSummary,
                onSelectRoom = { viewModel.openRoomInspector(it.id) },
                onAddRoom = { showAddRoomDialog = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        }
    }

    TimelineOverlaysHost(
        uiState = uiState,
        viewModel = viewModel,
        showCreateUnitDialog = showCreateUnitDialog,
        showAddRoomDialog = showAddRoomDialog,
        showLedgerSheet = showLedgerSheet,
        showSettingsSheet = showSettingsSheet,
        unitPendingDelete = unitPendingDelete,
        onCloseCreateUnit = { showCreateUnitDialog = false },
        onCloseAddRoom = { showAddRoomDialog = false },
        onCloseLedger = { showLedgerSheet = false },
        onCloseSettings = { showSettingsSheet = false },
        onClearDeleteUnit = { unitPendingDeleteId = null },
    )
}

@Composable
private fun TimelineOverlaysHost(
    uiState: DepositLensUiState,
    viewModel: DepositLensViewModel,
    showCreateUnitDialog: Boolean,
    showAddRoomDialog: Boolean,
    showLedgerSheet: Boolean,
    showSettingsSheet: Boolean,
    unitPendingDelete: TurnoverUnit?,
    onCloseCreateUnit: () -> Unit,
    onCloseAddRoom: () -> Unit,
    onCloseLedger: () -> Unit,
    onCloseSettings: () -> Unit,
    onClearDeleteUnit: () -> Unit,
) {
    if (showCreateUnitDialog) {
        CreateUnitDialog(
            onDismiss = onCloseCreateUnit,
            onCreate = { request ->
                viewModel.createUnit(request)
                onCloseCreateUnit()
            },
        )
    }
    if (showAddRoomDialog) {
        AddRoomDialog(
            onDismiss = onCloseAddRoom,
            onAdd = { name, item, cat ->
                viewModel.addRoom(name, item, cat)
                onCloseAddRoom()
            },
        )
    }
    unitPendingDelete?.let { unit ->
        DeleteUnitConfirmDialog(
            unit = unit,
            onDismiss = onClearDeleteUnit,
            onConfirm = {
                viewModel.deleteUnit(unit.id)
                onClearDeleteUnit()
            },
        )
    }
    if (uiState.pendingSharedUris.isNotEmpty() && uiState.rooms.isNotEmpty()) {
        ShareImportDialog(
            uriCount = uiState.pendingSharedUris.size,
            rooms = uiState.rooms,
            onDismiss = viewModel::clearPendingSharedUris,
            onConfirm = { roomId, slot ->
                uiState.pendingSharedUris.firstOrNull()?.let { uri ->
                    viewModel.attachPhotoToRoom(roomId, slot, uri)
                }
                viewModel.clearPendingSharedUris()
            },
        )
    }
    uiState.selectedRoom?.let { room ->
        RoomInspectorSheet(
            room = room,
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = viewModel::closeRoomInspector,
        )
    }
    if (showLedgerSheet && uiState.activeUnit != null && uiState.ledgerSummary != null) {
        LedgerSignOffSheet(
            unit = uiState.activeUnit,
            summary = uiState.ledgerSummary,
            signature = uiState.signature,
            effectiveTier = uiState.effectiveTier,
            lastExportedFile = uiState.lastExportedFile,
            viewModel = viewModel,
            onDismiss = onCloseLedger,
        )
    }
    if (showSettingsSheet) {
        SettingsProSyncSheet(uiState = uiState, viewModel = viewModel, onDismiss = onCloseSettings)
    }
}

@Composable
private fun WorkbenchBottomBar(
    onAddRoom: () -> Unit,
    onOpenLedger: () -> Unit,
) {
    Surface(
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onAddRoom,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_add_room"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_add_room), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = onOpenLedger,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_open_ledger"),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_ledger), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EditorialMastheadBar(
    units: List<TurnoverUnit>,
    activeUnit: TurnoverUnit?,
    onSelectUnit: (String) -> Unit,
    onOpenNewUnit: () -> Unit,
    onOpenLedger: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestDeleteUnit: (TurnoverUnit) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.masthead_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeUnit != null) {
                        IconButton(
                            onClick = { onRequestDeleteUnit(activeUnit) },
                            modifier = Modifier.testTag("btn_delete_active_unit"),
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.action_delete))
                        }
                        IconButton(
                            onClick = onOpenLedger,
                            modifier = Modifier.testTag("btn_top_ledger"),
                        ) {
                            Icon(Icons.Outlined.Description, stringResource(R.string.action_ledger))
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_open_settings"),
                    ) {
                        Icon(Icons.Outlined.Settings, stringResource(R.string.action_settings))
                    }
                }
            }
            if (units.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(units, key = { it.id }) { unit ->
                        FilterChip(
                            selected = unit.id == activeUnit?.id,
                            onClick = { onSelectUnit(unit.id) },
                            label = { Text(unit.unitName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenNewUnit,
                            leadingIcon = {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(stringResource(R.string.action_new_unit)) },
                            modifier = Modifier.testTag("btn_new_unit_chip"),
                        )
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@Composable
private fun TimelineRoomList(
    unit: TurnoverUnit,
    rooms: List<RoomComparison>,
    summary: LedgerSummary?,
    onSelectRoom: (RoomComparison) -> Unit,
    onAddRoom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.testTag("timeline_room_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { UnitDepositSummaryCard(unit = unit, summary = summary) }
        if (rooms.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(stringResource(R.string.empty_rooms_title), style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = stringResource(R.string.empty_rooms_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onAddRoom) { Text(stringResource(R.string.action_add_room)) }
                    }
                }
            }
        } else {
            items(rooms, key = { it.id }) { room ->
                RoomTimelineCard(room = room, onClick = { onSelectRoom(room) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitDepositSummaryCard(unit: TurnoverUnit, summary: LedgerSummary?) {
    val tnumStyle = TextStyle(fontFeatureSettings = "tnum")
    val held = summary?.depositHeldCents ?: unit.depositHeldCents
    val deductions = summary?.totalDeductionsCents ?: 0L
    val refund = summary?.netRefundCents ?: held
    val audited = summary?.auditedRoomsCount ?: 0
    val total = summary?.totalRoomsCount ?: 0
    val progress = if (total > 0) audited.toFloat() / total.toFloat() else 0f

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(unit.unitName, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "${unit.tenantName.ifBlank { "-" }} · ${unit.moveInDate} → ${unit.moveOutDate}",
                style = MaterialTheme.typography.bodyMedium.merge(tnumStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricCell(
                    label = stringResource(R.string.summary_deposit_held),
                    value = DepreciationEngine.formatCents(held),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    testTagName = "metric_deposit_held",
                )
                MetricCell(
                    label = stringResource(R.string.summary_deductions),
                    value = DepreciationEngine.formatCents(deductions),
                    valueColor = MaterialTheme.colorScheme.error,
                    testTagName = "metric_deductions",
                )
                MetricCell(
                    label = stringResource(R.string.summary_net_refund),
                    value = DepreciationEngine.formatCents(refund),
                    valueColor = MaterialTheme.colorScheme.primary,
                    testTagName = "metric_net_refund",
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )
            Text(
                text = stringResource(R.string.summary_progress_rooms, audited, total),
                style = MaterialTheme.typography.labelMedium.merge(tnumStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, valueColor: Color, testTagName: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AnimatedContent(targetState = value, label = testTagName) { target ->
            Text(
                text = target,
                style = MaterialTheme.typography.titleLarge.merge(TextStyle(fontFeatureSettings = "tnum")),
                color = valueColor,
                modifier = Modifier.testTag(testTagName),
            )
        }
    }
}

@Composable
private fun RoomTimelineCard(room: RoomComparison, onClick: () -> Unit) {
    val deduction = DepreciationEngine.calculateProratedDeductionCents(
        room.condition,
        room.assetCategory,
        room.assetAgeMonths,
        room.repairCostCents,
    )
    val dark = isSystemInDarkTheme()
    val statusColor = conditionColor(room.condition, dark)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("room_card_${room.roomName.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(conditionIcon(room.condition), contentDescription = null, tint = statusColor)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(room.roomName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${room.itemTitle} · ${conditionLabel(room.condition)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColor,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${if (room.moveInPhotoPath != null) "1" else "0"}/1 In · " +
                            "${if (room.moveOutPhotoPath != null) "1" else "0"}/1 Out",
                        style = MaterialTheme.typography.labelMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (deduction > 0L) {
                Text(
                    text = "-${DepreciationEngine.formatCents(deduction)}",
                    style = MaterialTheme.typography.titleMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun EmptyPortfolioHero(modifier: Modifier = Modifier, onCreateUnit: () -> Unit) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Apartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(stringResource(R.string.empty_units_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_units_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(onClick = onCreateUnit, modifier = Modifier.testTag("btn_empty_create_unit")) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.empty_units_cta))
        }
    }
}

@Composable
fun conditionLabel(condition: AuditCondition): String = when (condition) {
    AuditCondition.UNCHANGED -> stringResource(R.string.status_unchanged)
    AuditCondition.FAIR_WEAR -> stringResource(R.string.status_fair_wear)
    AuditCondition.TENANT_DAMAGE -> stringResource(R.string.status_tenant_damage)
    AuditCondition.MISSING -> stringResource(R.string.status_missing)
}

fun conditionColor(condition: AuditCondition, darkTheme: Boolean): Color = when (condition) {
    AuditCondition.UNCHANGED -> if (darkTheme) StatusUnchangedDark else StatusUnchangedLight
    AuditCondition.FAIR_WEAR -> if (darkTheme) StatusFairWearDark else StatusFairWearLight
    AuditCondition.TENANT_DAMAGE -> if (darkTheme) StatusDamageDark else StatusDamageLight
    AuditCondition.MISSING -> if (darkTheme) StatusMissingDark else StatusMissingLight
}

fun conditionIcon(condition: AuditCondition) = when (condition) {
    AuditCondition.UNCHANGED -> Icons.Outlined.CheckCircle
    AuditCondition.FAIR_WEAR -> Icons.Outlined.WarningAmber
    AuditCondition.TENANT_DAMAGE -> Icons.Outlined.ErrorOutline
    AuditCondition.MISSING -> Icons.AutoMirrored.Outlined.HelpOutline
}
