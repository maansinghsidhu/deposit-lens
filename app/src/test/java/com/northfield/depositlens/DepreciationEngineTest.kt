package com.northfield.depositlens

import com.northfield.depositlens.domain.AssetCategory
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.TurnoverUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class DepreciationEngineTest {

    @Test
    fun `unchanged and fair wear always yield zero deduction`() {
        val unchanged = DepreciationEngine.calculateProratedDeductionCents(
            condition = AuditCondition.UNCHANGED,
            category = AssetCategory.PAINT_3YR,
            ageMonths = 6,
            repairCostCents = 450_00L,
        )
        val fairWear = DepreciationEngine.calculateProratedDeductionCents(
            condition = AuditCondition.FAIR_WEAR,
            category = AssetCategory.CARPET_5YR,
            ageMonths = 12,
            repairCostCents = 800_00L,
        )
        assertEquals(0L, unchanged)
        assertEquals(0L, fairWear)
    }

    @Test
    fun `tenant damage prorates linearly over useful life`() {
        // 3-year paint = 36 months; at 18 months remaining life is 50%
        val halfLife = DepreciationEngine.calculateProratedDeductionCents(
            condition = AuditCondition.TENANT_DAMAGE,
            category = AssetCategory.PAINT_3YR,
            ageMonths = 18,
            repairCostCents = 500_00L,
        )
        assertEquals(250_00L, halfLife)

        // 5-year carpet = 60 months; at 60+ months remaining life is 0%
        val fullyDepreciated = DepreciationEngine.calculateProratedDeductionCents(
            condition = AuditCondition.TENANT_DAMAGE,
            category = AssetCategory.CARPET_5YR,
            ageMonths = 72,
            repairCostCents = 1200_00L,
        )
        assertEquals(0L, fullyDepreciated)
    }

    @Test
    fun `cleaning and missing key charges do not prorate`() {
        val missingKey = DepreciationEngine.calculateProratedDeductionCents(
            condition = AuditCondition.MISSING,
            category = AssetCategory.CLEANING_NO_PRORATION,
            ageMonths = 48,
            repairCostCents = 175_00L,
        )
        assertEquals(175_00L, missingKey)
    }

    @Test
    fun `ledger summary computes net refund and balance due accurately`() {
        val unit = TurnoverUnit(
            id = "u1",
            unitName = "Apt 4B",
            address = "120 Oak St",
            tenantName = "Jordan Lee",
            depositHeldCents = 1500_00L,
            moveInDate = "2024-01-01",
            moveOutDate = "2026-01-01",
            createdAtEpochMs = 1L,
            updatedAtEpochMs = 1L,
        )
        val rooms = listOf(
            RoomComparison(
                id = "r1",
                unitId = "u1",
                roomName = "Living Room",
                itemTitle = "Walls",
                sortOrder = 0,
                condition = AuditCondition.TENANT_DAMAGE,
                assetCategory = AssetCategory.PAINT_3YR,
                assetAgeMonths = 18,
                repairCostCents = 600_00L,
                moveInPhotoPath = null,
                moveInPhotoHash = null,
                moveInTimestamp = null,
                moveOutPhotoPath = null,
                moveOutPhotoHash = null,
                moveOutTimestamp = null,
                notes = "Large wall gouge",
                aiDraftSummary = null,
                isAudited = true,
                updatedAtEpochMs = 2L,
            ),
            RoomComparison(
                id = "r2",
                unitId = "u1",
                roomName = "Kitchen",
                itemTitle = "Appliances",
                sortOrder = 1,
                condition = AuditCondition.FAIR_WEAR,
                assetCategory = AssetCategory.APPLIANCE_10YR,
                assetAgeMonths = 24,
                repairCostCents = 200_00L,
                moveInPhotoPath = null,
                moveInPhotoHash = null,
                moveInTimestamp = null,
                moveOutPhotoPath = null,
                moveOutPhotoHash = null,
                moveOutTimestamp = null,
                notes = "Minor scuffs",
                aiDraftSummary = null,
                isAudited = true,
                updatedAtEpochMs = 2L,
            ),
        )

        val summary = DepreciationEngine.computeLedgerSummary(unit, rooms)
        assertEquals(300_00L, summary.totalDeductionsCents)
        assertEquals(1200_00L, summary.netRefundCents)
        assertEquals(0L, summary.balanceDueCents)
        assertEquals(1, summary.lineItems.size)
        assertEquals(2, summary.auditedRoomsCount)
    }
}
