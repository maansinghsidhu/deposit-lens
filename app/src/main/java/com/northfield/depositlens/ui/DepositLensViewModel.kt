package com.northfield.depositlens.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.depositlens.DepositLensApp
import com.northfield.depositlens.data.ai.RoomDeltaAnalyzer
import com.northfield.depositlens.data.billing.BillingCatalogItem
import com.northfield.depositlens.data.billing.BillingRepository
import com.northfield.depositlens.data.local.DepositLensDatabase
import com.northfield.depositlens.data.local.PdfReportExporter
import com.northfield.depositlens.data.local.PhotoEvidenceProcessor
import com.northfield.depositlens.data.local.PreferencesStore
import com.northfield.depositlens.data.local.UserPreferences
import com.northfield.depositlens.data.local.toDomain
import com.northfield.depositlens.data.local.toEntity
import com.northfield.depositlens.data.sync.CloudSyncRepository
import com.northfield.depositlens.data.sync.SyncAccountState
import com.northfield.depositlens.domain.AiDeltaAnalysis
import com.northfield.depositlens.domain.AppTier
import com.northfield.depositlens.domain.AssetCategory
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.BillingPlan
import com.northfield.depositlens.domain.CsvSanitizer
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.LedgerSummary
import com.northfield.depositlens.domain.PhotoSlot
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.SignatureRecord
import com.northfield.depositlens.domain.TurnoverUnit
import com.northfield.depositlens.widget.DepositWidget
import com.northfield.depositlens.widget.ShortcutSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class CreateUnitRequest(
    val unitName: String,
    val address: String,
    val tenantName: String,
    val depositDollars: Double,
    val moveInDate: String,
    val moveOutDate: String,
)

data class RoomAuditUpdate(
    val roomId: String,
    val condition: AuditCondition,
    val category: AssetCategory,
    val ageMonths: Int,
    val repairCostCents: Long,
    val notes: String,
)

data class DepositLensUiState(
    val units: List<TurnoverUnit> = emptyList(),
    val activeUnit: TurnoverUnit? = null,
    val rooms: List<RoomComparison> = emptyList(),
    val signature: SignatureRecord? = null,
    val ledgerSummary: LedgerSummary? = null,
    val selectedRoom: RoomComparison? = null,
    val effectiveTier: AppTier = AppTier.FREE,
    val preferences: UserPreferences = UserPreferences(),
    val billingCatalog: List<BillingCatalogItem> = emptyList(),
    val syncState: SyncAccountState = SyncAccountState(),
    val aiDraft: AiDeltaAnalysis? = null,
    val isAiLoading: Boolean = false,
    val statusBanner: String? = null,
    val lastExportedFile: File? = null,
    val pendingSharedUris: List<Uri> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class DepositLensViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val appInstance = application as? DepositLensApp
    private val db = appInstance?.database ?: DepositLensDatabase.getInstance(application)
    private val dao = db.depositLensDao()
    private val preferencesStore = appInstance?.preferencesStore ?: PreferencesStore(application)
    private val billingRepository = appInstance?.billingRepository
        ?: BillingRepository(application, preferencesStore)
    private val photoProcessor = appInstance?.photoEvidenceProcessor ?: PhotoEvidenceProcessor(application)
    private val pdfExporter = appInstance?.pdfReportExporter ?: PdfReportExporter(application)
    private val deltaAnalyzer = appInstance?.roomDeltaAnalyzer ?: RoomDeltaAnalyzer(application)
    private val cloudSync = appInstance?.cloudSyncRepository
        ?: CloudSyncRepository(application, preferencesStore)

    private val selectedRoomIdState = MutableStateFlow<String?>(null)
    private val aiDraftState = MutableStateFlow<AiDeltaAnalysis?>(null)
    private val aiLoadingState = MutableStateFlow(false)
    private val statusBannerState = MutableStateFlow<String?>(null)
    private val lastExportedFileState = MutableStateFlow<File?>(null)
    private val pendingSharedUrisState = MutableStateFlow<List<Uri>>(emptyList())

    private val unitsFlow = dao.observeActiveUnits().map { list -> list.map { it.toDomain() } }

    private val activeUnitFlow = combine(unitsFlow, preferencesStore.preferencesFlow) { units, prefs ->
        units.firstOrNull { it.id == prefs.activeUnitId } ?: units.firstOrNull()
    }

    private val roomsFlow = activeUnitFlow.flatMapLatest { unit ->
        if (unit == null) {
            flowOf(emptyList())
        } else {
            dao.observeRoomsForUnit(unit.id).map { list -> list.map { it.toDomain() } }
        }
    }

    private val signatureFlow = activeUnitFlow.flatMapLatest { unit ->
        if (unit == null) {
            flowOf(null)
        } else {
            dao.observeSignatureForUnit(unit.id).map { it?.toDomain() }
        }
    }

    private val coreSnapshotFlow = combine(
        unitsFlow,
        activeUnitFlow,
        roomsFlow,
        signatureFlow,
        preferencesStore.preferencesFlow,
    ) { units, activeUnit, rooms, signature, prefs ->
        CoreDataBundle(units, activeUnit, rooms, signature, prefs)
    }

    private val metaSnapshotFlow = combine(
        billingRepository.effectiveTier,
        billingRepository.catalog,
        cloudSync.state,
        selectedRoomIdState,
        pendingSharedUrisState,
    ) { tier, catalog, sync, roomId, sharedUris ->
        MetaBundle(tier, catalog, sync, roomId, sharedUris)
    }

    val uiState: StateFlow<DepositLensUiState> = combine(
        coreSnapshotFlow,
        metaSnapshotFlow,
        aiDraftState,
        aiLoadingState,
        combine(statusBannerState, lastExportedFileState) { banner, file -> banner to file },
    ) { core, meta, aiDraft, aiLoading, bannerPair ->
        val summary = core.activeUnit?.let { unit ->
            DepreciationEngine.computeLedgerSummary(unit, core.rooms)
        }
        val selectedRoom = core.rooms.firstOrNull { it.id == meta.selectedRoomId }
        DepositLensUiState(
            units = core.units,
            activeUnit = core.activeUnit,
            rooms = core.rooms,
            signature = core.signature,
            ledgerSummary = summary,
            selectedRoom = selectedRoom,
            effectiveTier = meta.tier,
            preferences = core.prefs,
            billingCatalog = meta.catalog,
            syncState = meta.sync,
            aiDraft = aiDraft,
            isAiLoading = aiLoading,
            statusBanner = bannerPair.first,
            lastExportedFile = bannerPair.second,
            pendingSharedUris = meta.sharedUris,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DepositLensUiState())

    private val openNewUnitTrigger = MutableStateFlow(false)
    val shouldOpenNewUnitDialog: StateFlow<Boolean> = openNewUnitTrigger.asStateFlow()

    private val openLedgerTrigger = MutableStateFlow(false)
    val shouldOpenLedgerSheet: StateFlow<Boolean> = openLedgerTrigger.asStateFlow()

    fun consumeNewUnitTrigger() {
        openNewUnitTrigger.value = false
    }

    fun consumeLedgerTrigger() {
        openLedgerTrigger.value = false
    }

    fun triggerOpenNewUnit() {
        openNewUnitTrigger.value = true
    }

    fun triggerOpenLedger() {
        openLedgerTrigger.value = true
    }

    fun setPendingSharedUris(uris: List<Uri>) {
        pendingSharedUrisState.value = uris
    }

    fun clearPendingSharedUris() {
        pendingSharedUrisState.value = emptyList()
    }

    fun clearStatusBanner() {
        statusBannerState.value = null
    }

    fun selectUnit(unitId: String) {
        viewModelScope.launch {
            preferencesStore.setActiveUnitId(unitId)
            selectedRoomIdState.value = null
            aiDraftState.value = null
        }
    }

    fun createUnit(request: CreateUnitRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val unitId = UUID.randomUUID().toString()
            val unit = TurnoverUnit(
                id = unitId,
                unitName = request.unitName.trim(),
                address = request.address.trim(),
                tenantName = request.tenantName.trim(),
                depositHeldCents = (request.depositDollars * 100.0).toLong().coerceAtLeast(0L),
                moveInDate = request.moveInDate.trim().ifBlank { todayIso() },
                moveOutDate = request.moveOutDate.trim().ifBlank { todayIso() },
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )
            dao.upsertUnit(unit.toEntity())

            val starterRooms = listOf(
                Triple("Living Room", "Walls & Trim", AssetCategory.PAINT_3YR),
                Triple("Kitchen", "Appliances & Counters", AssetCategory.APPLIANCE_10YR),
                Triple("Primary Bath", "Vanity & Tile", AssetCategory.FIXTURES_7YR),
                Triple("Bedroom", "Carpet & Pad", AssetCategory.CARPET_5YR),
            ).mapIndexed { index, (name, item, cat) ->
                RoomComparison(
                    id = UUID.randomUUID().toString(),
                    unitId = unitId,
                    roomName = name,
                    itemTitle = item,
                    sortOrder = index,
                    condition = AuditCondition.UNCHANGED,
                    assetCategory = cat,
                    assetAgeMonths = 12,
                    repairCostCents = 0L,
                    moveInPhotoPath = null,
                    moveInPhotoHash = null,
                    moveInTimestamp = null,
                    moveOutPhotoPath = null,
                    moveOutPhotoHash = null,
                    moveOutTimestamp = null,
                    notes = "",
                    aiDraftSummary = null,
                    isAudited = false,
                    updatedAtEpochMs = now,
                ).toEntity()
            }
            dao.upsertRooms(starterRooms)
            preferencesStore.setActiveUnitId(unitId)
            refreshNativeSurfaces()
        }
    }

    fun deleteUnit(unitId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteUnitById(unitId)
            selectedRoomIdState.value = null
            refreshNativeSurfaces()
        }
    }

    fun addRoom(roomName: String, itemTitle: String, category: AssetCategory) {
        val unit = uiState.value.activeUnit ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val nextOrder = (uiState.value.rooms.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val room = RoomComparison(
                id = UUID.randomUUID().toString(),
                unitId = unit.id,
                roomName = roomName.trim(),
                itemTitle = itemTitle.trim().ifBlank { "General Surface" },
                sortOrder = nextOrder,
                condition = AuditCondition.UNCHANGED,
                assetCategory = category,
                assetAgeMonths = 12,
                repairCostCents = 0L,
                moveInPhotoPath = null,
                moveInPhotoHash = null,
                moveInTimestamp = null,
                moveOutPhotoPath = null,
                moveOutPhotoHash = null,
                moveOutTimestamp = null,
                notes = "",
                aiDraftSummary = null,
                isAudited = false,
                updatedAtEpochMs = now,
            )
            dao.upsertRoom(room.toEntity())
            refreshNativeSurfaces()
        }
    }

    fun openRoomInspector(roomId: String) {
        aiDraftState.value = null
        selectedRoomIdState.value = roomId
    }

    fun closeRoomInspector() {
        selectedRoomIdState.value = null
        aiDraftState.value = null
    }

    fun updateRoomAudit(update: RoomAuditUpdate) {
        val existing = uiState.value.rooms.firstOrNull { it.id == update.roomId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val updated = existing.copy(
                condition = update.condition,
                assetCategory = update.category,
                assetAgeMonths = update.ageMonths.coerceAtLeast(0),
                repairCostCents = update.repairCostCents.coerceAtLeast(0L),
                notes = update.notes,
                isAudited = true,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertRoom(updated.toEntity())
            refreshNativeSurfaces()
        }
    }

    fun attachPhotoToRoom(roomId: String, slot: PhotoSlot, uri: Uri) {
        val existing = uiState.value.rooms.firstOrNull { it.id == roomId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val label = if (slot == PhotoSlot.MOVE_IN) "MOVE-IN" else "MOVE-OUT"
            val processed = photoProcessor.ingestImageUri(uri, label)
            processed.onSuccess { evidence ->
                val updated = when (slot) {
                    PhotoSlot.MOVE_IN -> existing.copy(
                        moveInPhotoPath = evidence.filePath,
                        moveInPhotoHash = evidence.sha256Hash,
                        moveInTimestamp = evidence.timestampLabel,
                        updatedAtEpochMs = System.currentTimeMillis(),
                    )
                    PhotoSlot.MOVE_OUT -> existing.copy(
                        moveOutPhotoPath = evidence.filePath,
                        moveOutPhotoHash = evidence.sha256Hash,
                        moveOutTimestamp = evidence.timestampLabel,
                        isAudited = true,
                        updatedAtEpochMs = System.currentTimeMillis(),
                    )
                }
                dao.upsertRoom(updated.toEntity())
                statusBannerState.value = "$label · ${evidence.timestampLabel}"
            }.onFailure { err ->
                statusBannerState.value = err.message
            }
        }
    }

    fun createCameraCaptureFile(): File = photoProcessor.createCameraTargetFile()

    fun runAiDeltaDraft(roomId: String) {
        val room = uiState.value.rooms.firstOrNull { it.id == roomId } ?: return
        if (uiState.value.effectiveTier != AppTier.PRO) {
            statusBannerState.value = "PRO_LOCKED"
            return
        }
        viewModelScope.launch {
            aiLoadingState.value = true
            val analysis = deltaAnalyzer.analyzeRoomPair(room)
            aiDraftState.value = analysis
            aiLoadingState.value = false
        }
    }

    fun applyAiDraft(roomId: String) {
        val draft = aiDraftState.value ?: return
        val existing = uiState.value.rooms.firstOrNull { it.id == roomId } ?: return
        val parsedCondition = AuditCondition.entries.firstOrNull { it.name == draft.recommendedCondition }
            ?: existing.condition
        val repairCents = (draft.estimatedRepairDollars * 100.0).toLong().coerceAtLeast(0L)
        viewModelScope.launch(Dispatchers.IO) {
            val updated = existing.copy(
                condition = parsedCondition,
                repairCostCents = if (repairCents > 0L) repairCents else existing.repairCostCents,
                notes = draft.neutralSummary,
                aiDraftSummary = "${draft.neutralSummary} (${draft.wearVsDamageRationale})",
                isAudited = true,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertRoom(updated.toEntity())
            aiDraftState.value = null
            refreshNativeSurfaces()
        }
    }

    fun saveSignature(isLandlord: Boolean, encodedPath: String) {
        val unit = uiState.value.activeUnit ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val current = dao.getSignatureSnapshot(unit.id)?.toDomain() ?: SignatureRecord(
                id = "sig_${unit.id}",
                unitId = unit.id,
                landlordSignedAt = null,
                landlordSvgPath = null,
                tenantSignedAt = null,
                tenantSvgPath = null,
            )
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val next = if (isLandlord) {
                current.copy(landlordSignedAt = stamp, landlordSvgPath = encodedPath)
            } else {
                current.copy(tenantSignedAt = stamp, tenantSvgPath = encodedPath)
            }
            dao.upsertSignature(next.toEntity())
        }
    }

    fun clearSignature(isLandlord: Boolean) {
        val unit = uiState.value.activeUnit ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val current = dao.getSignatureSnapshot(unit.id)?.toDomain() ?: return@launch
            val next = if (isLandlord) {
                current.copy(landlordSignedAt = null, landlordSvgPath = null)
            } else {
                current.copy(tenantSignedAt = null, tenantSvgPath = null)
            }
            dao.upsertSignature(next.toEntity())
        }
    }

    fun exportCsvReport() {
        val state = uiState.value
        val unit = state.activeUnit ?: return
        val summary = state.ledgerSummary ?: return
        viewModelScope.launch {
            pdfExporter.writeCsvReport(unit, summary, state.rooms)
                .onSuccess { file ->
                    lastExportedFileState.value = file
                    statusBannerState.value = file.name
                }
                .onFailure { statusBannerState.value = it.message }
        }
    }

    fun exportCourtPdfReport() {
        val state = uiState.value
        val unit = state.activeUnit
        val summary = state.ledgerSummary
        if (state.effectiveTier != AppTier.PRO) {
            statusBannerState.value = "PRO_LOCKED"
        } else if (unit != null && summary != null) {
            viewModelScope.launch {
                pdfExporter.writeCourtPdfReport(unit, summary, state.rooms, state.signature)
                    .onSuccess { file ->
                        lastExportedFileState.value = file
                        statusBannerState.value = file.name
                    }
                    .onFailure { statusBannerState.value = it.message }
            }
        }
    }

    fun buildPlainTextSummary(): String? {
        val state = uiState.value
        val unit = state.activeUnit
        val summary = state.ledgerSummary
        return if (unit != null && summary != null) {
            CsvSanitizer.exportSummaryText(unit, summary, state.signature)
        } else {
            null
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setDynamicColorEnabled(enabled)
        }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            billingRepository.setProPreviewEnabled(enabled)
        }
    }

    fun launchBillingPurchase(activity: Activity, plan: BillingPlan): Boolean {
        val launched = billingRepository.launchPurchase(activity, plan)
        if (!launched) {
            statusBannerState.value = billingRepository.statusMessage.value
                ?: "Play Billing catalog unavailable offline."
        }
        return launched
    }

    fun restorePurchases() {
        viewModelScope.launch {
            val restored = billingRepository.restorePurchases()
            statusBannerState.value = if (restored) "Pro restored" else "No active Play purchases found"
        }
    }

    fun refreshBillingOnResume() {
        billingRepository.refreshOnResume()
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudSync.signInWithGoogle(activityContext)
                .onSuccess { email -> statusBannerState.value = email }
                .onFailure { err -> statusBannerState.value = err.message }
        }
    }

    fun signOut() {
        cloudSync.signOut()
    }

    fun syncActiveUnitToCloud() {
        val state = uiState.value
        if (state.effectiveTier != AppTier.PRO) {
            statusBannerState.value = "PRO_LOCKED"
            return
        }
        val unit = state.activeUnit ?: return
        viewModelScope.launch {
            cloudSync.syncUnitAndRooms(unit, state.rooms)
                .onSuccess { ts -> statusBannerState.value = "Synced $ts" }
                .onFailure { err -> statusBannerState.value = err.message }
        }
    }

    private suspend fun refreshNativeSurfaces() {
        val units = dao.getAllUnitsSnapshot().filter { !it.isArchived }.map { it.toDomain() }
        ShortcutSyncHelper.syncUnitShortcuts(getApplication(), units)
        runCatching { DepositWidget().updateAll(getApplication()) }
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private data class CoreDataBundle(
        val units: List<TurnoverUnit>,
        val activeUnit: TurnoverUnit?,
        val rooms: List<RoomComparison>,
        val signature: SignatureRecord?,
        val prefs: UserPreferences,
    )

    private data class MetaBundle(
        val tier: AppTier,
        val catalog: List<BillingCatalogItem>,
        val sync: SyncAccountState,
        val selectedRoomId: String?,
        val sharedUris: List<Uri>,
    )
}
