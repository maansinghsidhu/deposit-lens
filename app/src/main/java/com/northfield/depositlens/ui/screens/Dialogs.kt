package com.northfield.depositlens.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.depositlens.R
import com.northfield.depositlens.domain.AssetCategory
import com.northfield.depositlens.domain.PhotoSlot
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.TurnoverUnit
import com.northfield.depositlens.ui.CreateUnitRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreateUnitDialog(
    onDismiss: () -> Unit,
    onCreate: (CreateUnitRequest) -> Unit,
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var unitName by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var tenantName by rememberSaveable { mutableStateOf("") }
    var depositText by rememberSaveable { mutableStateOf("1800") }
    var moveInDate by rememberSaveable { mutableStateOf(today) }
    var moveOutDate by rememberSaveable { mutableStateOf(today) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val nameRequiredError = stringResource(R.string.unit_error_name)
    val depositError = stringResource(R.string.unit_error_deposit)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.unit_dialog_title), style = MaterialTheme.typography.headlineMedium) },
        text = {
            UnitDialogFields(
                unitName = unitName,
                address = address,
                tenantName = tenantName,
                depositText = depositText,
                moveInDate = moveInDate,
                moveOutDate = moveOutDate,
                errorMessage = errorMessage,
                onUnitNameChange = {
                    unitName = it
                    errorMessage = null
                },
                onAddressChange = { address = it },
                onTenantChange = { tenantName = it },
                onDepositChange = {
                    depositText = it
                    errorMessage = null
                },
                onMoveInChange = { moveInDate = it },
                onMoveOutChange = { moveOutDate = it },
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedDeposit = depositText.toDoubleOrNull()
                    when {
                        unitName.isBlank() -> errorMessage = nameRequiredError
                        parsedDeposit == null || parsedDeposit < 0.0 -> errorMessage = depositError
                        else -> {
                            onCreate(
                                CreateUnitRequest(
                                    unitName = unitName,
                                    address = address,
                                    tenantName = tenantName,
                                    depositDollars = parsedDeposit,
                                    moveInDate = moveInDate,
                                    moveOutDate = moveOutDate,
                                ),
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("btn_confirm_create_unit"),
            ) {
                Text(stringResource(R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel_create_unit")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun UnitDialogFields(
    unitName: String,
    address: String,
    tenantName: String,
    depositText: String,
    moveInDate: String,
    moveOutDate: String,
    errorMessage: String?,
    onUnitNameChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onTenantChange: (String) -> Unit,
    onDepositChange: (String) -> Unit,
    onMoveInChange: (String) -> Unit,
    onMoveOutChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .semantics { testTagsAsResourceId = true },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = unitName,
            onValueChange = onUnitNameChange,
            label = { Text(stringResource(R.string.unit_field_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_unit_name"),
        )
        OutlinedTextField(
            value = address,
            onValueChange = onAddressChange,
            label = { Text(stringResource(R.string.unit_field_address)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_unit_address"),
        )
        OutlinedTextField(
            value = tenantName,
            onValueChange = onTenantChange,
            label = { Text(stringResource(R.string.unit_field_tenant)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_unit_tenant"),
        )
        OutlinedTextField(
            value = depositText,
            onValueChange = onDepositChange,
            label = { Text(stringResource(R.string.unit_field_deposit)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_unit_deposit"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = moveInDate,
                onValueChange = onMoveInChange,
                label = { Text(stringResource(R.string.unit_field_move_in_date)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = moveOutDate,
                onValueChange = onMoveOutChange,
                label = { Text(stringResource(R.string.unit_field_move_out_date)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun AddRoomDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, AssetCategory) -> Unit,
) {
    var roomName by rememberSaveable { mutableStateOf("") }
    var itemTitle by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf(AssetCategory.PAINT_3YR.name) }
    val category = AssetCategory.entries.firstOrNull { it.name == categoryName } ?: AssetCategory.PAINT_3YR
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val nameError = stringResource(R.string.room_error_name)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.room_dialog_title), style = MaterialTheme.typography.headlineMedium) },
        text = {
            RoomDialogFields(
                roomName = roomName,
                itemTitle = itemTitle,
                category = category,
                errorMessage = errorMessage,
                onRoomNameChange = {
                    roomName = it
                    errorMessage = null
                },
                onItemTitleChange = { itemTitle = it },
                onCategoryChange = { categoryName = it.name },
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (roomName.isBlank()) errorMessage = nameError else onAdd(roomName, itemTitle, category)
                },
                modifier = Modifier.testTag("btn_confirm_add_room"),
            ) {
                Text(stringResource(R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoomDialogFields(
    roomName: String,
    itemTitle: String,
    category: AssetCategory,
    errorMessage: String?,
    onRoomNameChange: (String) -> Unit,
    onItemTitleChange: (String) -> Unit,
    onCategoryChange: (AssetCategory) -> Unit,
) {
    val presets = listOf(
        stringResource(R.string.room_preset_living),
        stringResource(R.string.room_preset_kitchen),
        stringResource(R.string.room_preset_bath),
        stringResource(R.string.room_preset_bedroom),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .semantics { testTagsAsResourceId = true },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.forEach { preset ->
                FilterChip(
                    selected = roomName == preset,
                    onClick = { onRoomNameChange(preset) },
                    label = { Text(preset) },
                )
            }
        }
        OutlinedTextField(
            value = roomName,
            onValueChange = onRoomNameChange,
            label = { Text(stringResource(R.string.room_field_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_room_name"),
        )
        OutlinedTextField(
            value = itemTitle,
            onValueChange = onItemTitleChange,
            label = { Text(stringResource(R.string.room_field_item)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_room_item"),
        )
        AssetCategory.entries.forEach { cat ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onCategoryChange(cat) }.padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = category == cat, onClick = { onCategoryChange(cat) })
                Text(assetCategoryLabel(cat), style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun DeleteUnitConfirmDialog(
    unit: TurnoverUnit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.unit_delete_confirm_title)) },
        text = { Text(stringResource(R.string.unit_delete_confirm_body, unit.unitName)) },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_delete_unit")) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
fun ShareImportDialog(
    uriCount: Int,
    rooms: List<RoomComparison>,
    onDismiss: () -> Unit,
    onConfirm: (roomId: String, slot: PhotoSlot) -> Unit,
) {
    var selectedRoomId by remember(rooms) { mutableStateOf(rooms.firstOrNull()?.id.orEmpty()) }
    var selectedSlot by remember { mutableStateOf(PhotoSlot.MOVE_OUT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.share_import_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.share_import_body, uriCount), style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedSlot == PhotoSlot.MOVE_IN,
                        onClick = { selectedSlot = PhotoSlot.MOVE_IN },
                        label = { Text(stringResource(R.string.share_import_slot_in)) },
                    )
                    FilterChip(
                        selected = selectedSlot == PhotoSlot.MOVE_OUT,
                        onClick = { selectedSlot = PhotoSlot.MOVE_OUT },
                        label = { Text(stringResource(R.string.share_import_slot_out)) },
                    )
                }
                rooms.forEach { room ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedRoomId = room.id },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedRoomId == room.id, onClick = { selectedRoomId = room.id })
                        Text("${room.roomName} · ${room.itemTitle}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (selectedRoomId.isNotBlank()) onConfirm(selectedRoomId, selectedSlot) },
                enabled = selectedRoomId.isNotBlank(),
                modifier = Modifier.testTag("btn_confirm_share_import"),
            ) {
                Text(stringResource(R.string.share_import_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
fun assetCategoryLabel(category: AssetCategory): String = when (category) {
    AssetCategory.PAINT_3YR -> stringResource(R.string.asset_paint)
    AssetCategory.CARPET_5YR -> stringResource(R.string.asset_carpet)
    AssetCategory.APPLIANCE_10YR -> stringResource(R.string.asset_appliance)
    AssetCategory.FIXTURES_7YR -> stringResource(R.string.asset_fixtures)
    AssetCategory.CLEANING_NO_PRORATION -> stringResource(R.string.asset_cleaning)
}
