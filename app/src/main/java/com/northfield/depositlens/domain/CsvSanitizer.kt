package com.northfield.depositlens.domain

object CsvSanitizer {

    private val formulaTriggerChars = setOf('=', '+', '-', '@', '\t', '\r')
    const val MAX_IMPORT_BYTES: Int = 15 * 1024 * 1024

    fun sanitizeCell(raw: String): String {
        val trimmedStart = raw.dropWhile { it == ' ' }
        val firstChar = trimmedStart.firstOrNull()
        val safe = if (firstChar != null && firstChar in formulaTriggerChars) {
            "'$raw"
        } else {
            raw
        }
        val escapedQuotes = safe.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun validateImportBytes(bytes: ByteArray, maxBytes: Int = MAX_IMPORT_BYTES): Boolean =
        bytes.isNotEmpty() && bytes.size <= maxBytes

    fun exportLedgerCsv(unit: TurnoverUnit, summary: LedgerSummary, rooms: List<RoomComparison>): String {
        val sb = StringBuilder()
        sb.appendLine(
            listOf(
                "Unit",
                "Address",
                "Tenant",
                "Move-In Date",
                "Move-Out Date",
                "Room",
                "Item",
                "Condition",
                "Depreciation Rule",
                "Age (Months)",
                "Remaining Life (%)",
                "Repair Cost",
                "Prorated Deduction",
                "Move-In Hash",
                "Move-Out Hash",
                "Notes",
            ).joinToString(",") { sanitizeCell(it) },
        )

        rooms.sortedBy { it.sortOrder }.forEach { room ->
            val prorated = DepreciationEngine.calculateProratedDeductionCents(
                room.condition,
                room.assetCategory,
                room.assetAgeMonths,
                room.repairCostCents,
            )
            val remaining = DepreciationEngine.calculateRemainingLifePercent(
                room.assetCategory,
                room.assetAgeMonths,
            )
            sb.appendLine(
                listOf(
                    unit.unitName,
                    unit.address,
                    unit.tenantName,
                    unit.moveInDate,
                    unit.moveOutDate,
                    room.roomName,
                    room.itemTitle,
                    room.condition.name,
                    room.assetCategory.name,
                    room.assetAgeMonths.toString(),
                    "$remaining%",
                    DepreciationEngine.formatCents(room.repairCostCents),
                    DepreciationEngine.formatCents(prorated),
                    room.moveInPhotoHash ?: "",
                    room.moveOutPhotoHash ?: "",
                    room.notes,
                ).joinToString(",") { sanitizeCell(it) },
            )
        }

        sb.appendLine(
            listOf(
                unit.unitName,
                "SUMMARY",
                unit.tenantName,
                "",
                "",
                "Deposit Held: ${DepreciationEngine.formatCents(summary.depositHeldCents)}",
                "Total Deductions: ${DepreciationEngine.formatCents(summary.totalDeductionsCents)}",
                "Net Refund: ${DepreciationEngine.formatCents(summary.netRefundCents)}",
                "Balance Due: ${DepreciationEngine.formatCents(summary.balanceDueCents)}",
            ).joinToString(",") { sanitizeCell(it) },
        )
        return sb.toString()
    }

    fun exportSummaryText(unit: TurnoverUnit, summary: LedgerSummary, signature: SignatureRecord?): String {
        val sb = StringBuilder()
        sb.appendLine("DEPOSITLENS CONDITION & DEPOSIT STATEMENT")
        sb.appendLine("Unit: ${unit.unitName} (${unit.address})")
        sb.appendLine("Tenant: ${unit.tenantName}")
        sb.appendLine("Move-In: ${unit.moveInDate} | Move-Out: ${unit.moveOutDate}")
        sb.appendLine("----------------------------------------")
        sb.appendLine("Security Deposit Held: ${DepreciationEngine.formatCents(summary.depositHeldCents)}")
        sb.appendLine("Total Prorated Deductions: ${DepreciationEngine.formatCents(summary.totalDeductionsCents)}")
        sb.appendLine("Net Refundable Balance: ${DepreciationEngine.formatCents(summary.netRefundCents)}")
        if (summary.balanceDueCents > 0L) {
            sb.appendLine("Remaining Balance Due: ${DepreciationEngine.formatCents(summary.balanceDueCents)}")
        }
        sb.appendLine("----------------------------------------")
        if (summary.lineItems.isEmpty()) {
            sb.appendLine("No chargeable tenant deductions recorded.")
        } else {
            summary.lineItems.forEach { item ->
                sb.appendLine(
                    "• ${item.roomName} (${item.itemTitle}): ${item.condition.name} | " +
                        "Repair ${DepreciationEngine.formatCents(item.repairCostCents)} × " +
                        "${item.remainingLifePercent}% life = " +
                        DepreciationEngine.formatCents(item.proratedDeductionCents),
                )
                if (item.notes.isNotBlank()) {
                    sb.appendLine("  Notes: ${item.notes}")
                }
            }
        }
        if (signature != null) {
            sb.appendLine("----------------------------------------")
            sb.appendLine("Landlord Signed: ${signature.landlordSignedAt ?: "Pending"}")
            sb.appendLine("Tenant Signed: ${signature.tenantSignedAt ?: "Pending"}")
        }
        return sb.toString()
    }
}
