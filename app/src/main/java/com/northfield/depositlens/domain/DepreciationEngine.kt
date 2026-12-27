package com.northfield.depositlens.domain

import kotlin.math.max
import kotlin.math.roundToLong

object DepreciationEngine {

    fun calculateRemainingLifeRatio(category: AssetCategory, ageMonths: Int): Double {
        if (category == AssetCategory.CLEANING_NO_PRORATION || category.usefulLifeYears <= 0) {
            return 1.0
        }
        val totalLifeMonths = category.usefulLifeYears * 12
        val clampedAge = max(0, ageMonths)
        if (clampedAge >= totalLifeMonths) {
            return 0.0
        }
        return (totalLifeMonths - clampedAge).toDouble() / totalLifeMonths.toDouble()
    }

    fun calculateRemainingLifePercent(category: AssetCategory, ageMonths: Int): Int =
        (calculateRemainingLifeRatio(category, ageMonths) * 100.0).roundToLong().toInt()

    fun calculateProratedDeductionCents(
        condition: AuditCondition,
        category: AssetCategory,
        ageMonths: Int,
        repairCostCents: Long,
    ): Long {
        if (repairCostCents <= 0L) return 0L
        return when (condition) {
            AuditCondition.UNCHANGED, AuditCondition.FAIR_WEAR -> 0L
            AuditCondition.TENANT_DAMAGE, AuditCondition.MISSING -> {
                val ratio = calculateRemainingLifeRatio(category, ageMonths)
                (repairCostCents * ratio).roundToLong().coerceAtLeast(0L)
            }
        }
    }

    fun computeLedgerSummary(unit: TurnoverUnit, rooms: List<RoomComparison>): LedgerSummary {
        val lineItems = rooms.sortedBy { it.sortOrder }.mapNotNull { room ->
            val prorated = calculateProratedDeductionCents(
                condition = room.condition,
                category = room.assetCategory,
                ageMonths = room.assetAgeMonths,
                repairCostCents = room.repairCostCents,
            )
            val include = room.condition == AuditCondition.TENANT_DAMAGE ||
                room.condition == AuditCondition.MISSING ||
                prorated > 0L
            if (!include) {
                null
            } else {
                LedgerLineItem(
                    roomId = room.id,
                    roomName = room.roomName,
                    itemTitle = room.itemTitle,
                    condition = room.condition,
                    assetCategory = room.assetCategory,
                    assetAgeMonths = room.assetAgeMonths,
                    remainingLifePercent = calculateRemainingLifePercent(room.assetCategory, room.assetAgeMonths),
                    repairCostCents = room.repairCostCents,
                    proratedDeductionCents = prorated,
                    notes = room.notes,
                )
            }
        }

        val totalDeductions = lineItems.sumOf { it.proratedDeductionCents }
        val diff = unit.depositHeldCents - totalDeductions
        val netRefund = if (diff >= 0L) diff else 0L
        val balanceDue = if (diff < 0L) -diff else 0L
        val auditedCount = rooms.count { it.isAudited }

        return LedgerSummary(
            unitId = unit.id,
            depositHeldCents = unit.depositHeldCents,
            totalDeductionsCents = totalDeductions,
            netRefundCents = netRefund,
            balanceDueCents = balanceDue,
            auditedRoomsCount = auditedCount,
            totalRoomsCount = rooms.size,
            lineItems = lineItems,
        )
    }

    fun formatCents(cents: Long): String {
        val negative = cents < 0L
        val absCents = kotlin.math.abs(cents)
        val dollars = absCents / 100L
        val rem = absCents % 100L
        val formatted = "$$dollars.${rem.toString().padStart(2, '0')}"
        return if (negative) "-$formatted" else formatted
    }
}
