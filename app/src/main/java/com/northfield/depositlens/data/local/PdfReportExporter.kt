package com.northfield.depositlens.data.local

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.depositlens.domain.CsvSanitizer
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.LedgerSummary
import com.northfield.depositlens.domain.RoomComparison
import com.northfield.depositlens.domain.SignatureRecord
import com.northfield.depositlens.domain.TurnoverUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfReportExporter(private val context: Context) {

    private val exportsDir: File
        get() = File(context.filesDir, "exports").apply { mkdirs() }

    suspend fun writeCsvReport(
        unit: TurnoverUnit,
        summary: LedgerSummary,
        rooms: List<RoomComparison>,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val csv = CsvSanitizer.exportLedgerCsv(unit, summary, rooms)
            val safeName = unit.unitName.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)
            val outFile = File(exportsDir, "deposit_ledger_${safeName}.csv")
            outFile.writeText(csv, Charsets.UTF_8)
            outFile
        }
    }

    suspend fun writeCourtPdfReport(
        unit: TurnoverUnit,
        summary: LedgerSummary,
        rooms: List<RoomComparison>,
        signature: SignatureRecord?,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 58, 138)
                textSize = 18f
                isFakeBoldText = true
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(24, 22, 19)
                textSize = 11f
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(82, 77, 69)
                textSize = 9.5f
            }
            val dividerPaint = Paint().apply {
                color = Color.rgb(207, 199, 184)
                strokeWidth = 1f
            }

            var y = 48f
            canvas.drawText("DEPOSITLENS — CONDITION & SECURITY DEPOSIT REPORT", 36f, y, headerPaint)
            y += 20f
            canvas.drawText("Unit: ${unit.unitName} · ${unit.address}", 36f, y, bodyPaint)
            y += 16f
            canvas.drawText(
                "Tenant: ${unit.tenantName} | Move-In: ${unit.moveInDate} | Move-Out: ${unit.moveOutDate}",
                36f,
                y,
                mutedPaint,
            )
            y += 14f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 20f

            canvas.drawText(
                "Deposit Held: ${DepreciationEngine.formatCents(summary.depositHeldCents)}   " +
                    "Deductions: ${DepreciationEngine.formatCents(summary.totalDeductionsCents)}   " +
                    "Net Refund: ${DepreciationEngine.formatCents(summary.netRefundCents)}",
                36f,
                y,
                bodyPaint,
            )
            y += 18f
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 20f

            rooms.sortedBy { it.sortOrder }.take(12).forEach { room ->
                if (y > 720f) return@forEach
                val deduction = DepreciationEngine.calculateProratedDeductionCents(
                    room.condition,
                    room.assetCategory,
                    room.assetAgeMonths,
                    room.repairCostCents,
                )
                val lifePct = DepreciationEngine.calculateRemainingLifePercent(
                    room.assetCategory,
                    room.assetAgeMonths,
                )
                canvas.drawText(
                    "${room.roomName} (${room.itemTitle}) — ${room.condition.name} · Life: $lifePct% · " +
                        "Deduction: ${DepreciationEngine.formatCents(deduction)}",
                    36f,
                    y,
                    bodyPaint,
                )
                y += 14f
                val hashLine = "In: ${room.moveInTimestamp ?: "none"} (${room.moveInPhotoHash?.take(8) ?: "-"}) | " +
                    "Out: ${room.moveOutTimestamp ?: "none"} (${room.moveOutPhotoHash?.take(8) ?: "-"})"
                canvas.drawText(hashLine, 44f, y, mutedPaint)
                y += 14f
                if (room.notes.isNotBlank()) {
                    canvas.drawText("Notes: ${room.notes.take(86)}", 44f, y, mutedPaint)
                    y += 14f
                }
                y += 4f
            }

            y = maxOf(y + 12f, 760f)
            canvas.drawLine(36f, y, 559f, y, dividerPaint)
            y += 18f
            canvas.drawText(
                "Landlord Sign-Off: ${signature?.landlordSignedAt ?: "Pending"}     " +
                    "Tenant Sign-Off: ${signature?.tenantSignedAt ?: "Pending"}",
                36f,
                y,
                bodyPaint,
            )

            doc.finishPage(page)
            val safeName = unit.unitName.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)
            val outFile = File(exportsDir, "court_report_${safeName}.pdf")
            FileOutputStream(outFile).use { fos ->
                doc.writeTo(fos)
            }
            doc.close()
            outFile
        }
    }
}
