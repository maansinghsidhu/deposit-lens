package com.northfield.depositlens.domain

import kotlinx.serialization.Serializable

enum class AuditCondition(val labelResName: String) {
    UNCHANGED("status_unchanged"),
    FAIR_WEAR("status_fair_wear"),
    TENANT_DAMAGE("status_tenant_damage"),
    MISSING("status_missing"),
}

enum class AssetCategory(val usefulLifeYears: Int) {
    PAINT_3YR(3),
    CARPET_5YR(5),
    APPLIANCE_10YR(10),
    FIXTURES_7YR(7),
    CLEANING_NO_PRORATION(0),
}

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingPlan(val productId: String, val fallbackPrice: String, val isSubscription: Boolean) {
    MONTHLY("depositlens_pro_monthly", "$4.99/mo", true),
    YEARLY("depositlens_pro_yearly", "$34.99/yr", true),
    LIFETIME("depositlens_pro_lifetime", "$59.99", false),
}

enum class PhotoSlot {
    MOVE_IN,
    MOVE_OUT,
}

data class TurnoverUnit(
    val id: String,
    val unitName: String,
    val address: String,
    val tenantName: String,
    val depositHeldCents: Long,
    val moveInDate: String,
    val moveOutDate: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val isArchived: Boolean = false,
)

data class RoomComparison(
    val id: String,
    val unitId: String,
    val roomName: String,
    val itemTitle: String,
    val sortOrder: Int,
    val condition: AuditCondition,
    val assetCategory: AssetCategory,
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

data class SignatureRecord(
    val id: String,
    val unitId: String,
    val landlordSignedAt: String?,
    val landlordSvgPath: String?,
    val tenantSignedAt: String?,
    val tenantSvgPath: String?,
)

data class LedgerLineItem(
    val roomId: String,
    val roomName: String,
    val itemTitle: String,
    val condition: AuditCondition,
    val assetCategory: AssetCategory,
    val assetAgeMonths: Int,
    val remainingLifePercent: Int,
    val repairCostCents: Long,
    val proratedDeductionCents: Long,
    val notes: String,
)

data class LedgerSummary(
    val unitId: String,
    val depositHeldCents: Long,
    val totalDeductionsCents: Long,
    val netRefundCents: Long,
    val balanceDueCents: Long,
    val auditedRoomsCount: Int,
    val totalRoomsCount: Int,
    val lineItems: List<LedgerLineItem>,
)

@Serializable
data class AiDeltaAnalysis(
    val recommendedCondition: String,
    val neutralSummary: String,
    val wearVsDamageRationale: String,
    val estimatedRepairDollars: Double,
    val isOfflineFallback: Boolean = false,
)
