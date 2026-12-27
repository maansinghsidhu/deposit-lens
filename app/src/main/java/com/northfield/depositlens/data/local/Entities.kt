package com.northfield.depositlens.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.depositlens.domain.AssetCategory
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.SignatureRecord
import com.northfield.depositlens.domain.TurnoverUnit

@Entity(tableName = "turnover_units")
data class TurnoverUnitEntity(
    @PrimaryKey val id: String,
    val unitName: String,
    val address: String,
    val tenantName: String,
    val depositHeldCents: Long,
    val moveInDate: String,
    val moveOutDate: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val isArchived: Boolean,
)

@Entity(
    tableName = "room_comparisons",
    foreignKeys = [
        ForeignKey(
            entity = TurnoverUnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("unitId")],
)
data class RoomComparisonEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val roomName: String,
    val itemTitle: String,
    val sortOrder: Int,
    val condition: String,
    val assetCategory: String,
    val assetAgeMonths: Int,
    val repairCostCents: Long,
    val moveInPhotoPath: String?,
    val moveInPhotoHash: String?,
    val moveInTimestamp: String?,
    val moveOutPhotoPath: String?,
    val moveOutPhotoHash: String?,
    val moveOutTimestamp: String?,
    val notes: String,
    val aiDraftSummary: String?,
    val isAudited: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "signatures",
    foreignKeys = [
        ForeignKey(
            entity = TurnoverUnitEntity::class,
            parentColumns = ["id"],
            childColumns = ["unitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["unitId"], unique = true)],
)
data class SignatureEntity(
    @PrimaryKey val id: String,
    val unitId: String,
    val landlordSignedAt: String?,
    val landlordSvgPath: String?,
    val tenantSignedAt: String?,
    val tenantSvgPath: String?,
)

fun TurnoverUnitEntity.toDomain(): TurnoverUnit = TurnoverUnit(
    id = id,
    unitName = unitName,
    address = address,
    tenantName = tenantName,
    depositHeldCents = depositHeldCents,
    moveInDate = moveInDate,
    moveOutDate = moveOutDate,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isArchived = isArchived,
)

fun TurnoverUnit.toEntity(): TurnoverUnitEntity = TurnoverUnitEntity(
    id = id,
    unitName = unitName,
    address = address,
    tenantName = tenantName,
    depositHeldCents = depositHeldCents,
    moveInDate = moveInDate,
    moveOutDate = moveOutDate,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    isArchived = isArchived,
)

fun RoomComparisonEntity.toDomain(): RoomComparison = RoomComparison(
    id = id,
    unitId = unitId,
    roomName = roomName,
    itemTitle = itemTitle,
    sortOrder = sortOrder,
    condition = AuditCondition.entries.firstOrNull { it.name == condition } ?: AuditCondition.UNCHANGED,
    assetCategory = AssetCategory.entries.firstOrNull { it.name == assetCategory } ?: AssetCategory.PAINT_3YR,
    assetAgeMonths = assetAgeMonths,
    repairCostCents = repairCostCents,
    moveInPhotoPath = moveInPhotoPath,
    moveInPhotoHash = moveInPhotoHash,
    moveInTimestamp = moveInTimestamp,
    moveOutPhotoPath = moveOutPhotoPath,
    moveOutPhotoHash = moveOutPhotoHash,
    moveOutTimestamp = moveOutTimestamp,
    notes = notes,
    aiDraftSummary = aiDraftSummary,
    isAudited = isAudited,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun RoomComparison.toEntity(): RoomComparisonEntity = RoomComparisonEntity(
    id = id,
    unitId = unitId,
    roomName = roomName,
    itemTitle = itemTitle,
    sortOrder = sortOrder,
    condition = condition.name,
    assetCategory = assetCategory.name,
    assetAgeMonths = assetAgeMonths,
    repairCostCents = repairCostCents,
    moveInPhotoPath = moveInPhotoPath,
    moveInPhotoHash = moveInPhotoHash,
    moveInTimestamp = moveInTimestamp,
    moveOutPhotoPath = moveOutPhotoPath,
    moveOutPhotoHash = moveOutPhotoHash,
    moveOutTimestamp = moveOutTimestamp,
    notes = notes,
    aiDraftSummary = aiDraftSummary,
    isAudited = isAudited,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun SignatureEntity.toDomain(): SignatureRecord = SignatureRecord(
    id = id,
    unitId = unitId,
    landlordSignedAt = landlordSignedAt,
    landlordSvgPath = landlordSvgPath,
    tenantSignedAt = tenantSignedAt,
    tenantSvgPath = tenantSvgPath,
)

fun SignatureRecord.toEntity(): SignatureEntity = SignatureEntity(
    id = id,
    unitId = unitId,
    landlordSignedAt = landlordSignedAt,
    landlordSvgPath = landlordSvgPath,
    tenantSignedAt = tenantSignedAt,
    tenantSvgPath = tenantSvgPath,
)
