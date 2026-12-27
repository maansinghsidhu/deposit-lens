package com.northfield.depositlens

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.depositlens.data.ai.RoomDeltaAnalyzer
import com.northfield.depositlens.data.local.PhotoEvidenceProcessor
import com.northfield.depositlens.domain.AiDeltaAnalysis
import com.northfield.depositlens.domain.AssetCategory
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.CsvSanitizer
import com.northfield.depositlens.domain.RoomComparison
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CsvSanitizerAndEvidenceTest {

    @Test
    fun `csv sanitizer neutralizes formula injection prefixes and quotes`() {
        assertEquals("\"'=CMD('calc')\"", CsvSanitizer.sanitizeCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CsvSanitizer.sanitizeCell("+1+1"))
        assertEquals("\"'-2*3\"", CsvSanitizer.sanitizeCell("-2*3"))
        assertEquals("\"'@SUM(A1:A2)\"", CsvSanitizer.sanitizeCell("@SUM(A1:A2)"))
        assertEquals("\"'\tTAB\"", CsvSanitizer.sanitizeCell("\tTAB"))
        assertEquals("\"' =HYPERLINK()\"", CsvSanitizer.sanitizeCell(" =HYPERLINK()"))
        assertEquals("\"Say \"\"Hi\"\"\"", CsvSanitizer.sanitizeCell("Say \"Hi\""))
    }

    @Test
    fun `import byte validation enforces non-empty and 15mb ceiling`() {
        assertFalse(CsvSanitizer.validateImportBytes(ByteArray(0)))
        assertTrue(CsvSanitizer.validateImportBytes(ByteArray(1024)))
        assertFalse(CsvSanitizer.validateImportBytes(ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 1)))
    }

    @Test
    fun `sha256 digest is deterministic`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val processor = PhotoEvidenceProcessor(context)
        val a = processor.computeSha256("deposit-lens-wall-photo".toByteArray())
        val b = processor.computeSha256("deposit-lens-wall-photo".toByteArray())
        assertEquals(64, a.length)
        assertEquals(a, b)
    }

    @Test
    fun `ai delta offline fallback returns structured json serializable analysis`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val analyzer = RoomDeltaAnalyzer(context)
        val room = RoomComparison(
            id = "r1",
            unitId = "u1",
            roomName = "Kitchen",
            itemTitle = "Countertop",
            sortOrder = 0,
            condition = AuditCondition.TENANT_DAMAGE,
            assetCategory = AssetCategory.FIXTURES_7YR,
            assetAgeMonths = 12,
            repairCostCents = 250_00L,
            moveInPhotoPath = null,
            moveInPhotoHash = null,
            moveInTimestamp = null,
            moveOutPhotoPath = null,
            moveOutPhotoHash = null,
            moveOutTimestamp = null,
            notes = "Burn mark near stove",
            aiDraftSummary = null,
            isAudited = true,
            updatedAtEpochMs = 1L,
        )
        val fallback = analyzer.buildDeterministicFallback(room)
        assertTrue(fallback.isOfflineFallback)
        assertEquals("TENANT_DAMAGE", fallback.recommendedCondition)
        val encoded = Json.encodeToString(AiDeltaAnalysis.serializer(), fallback)
        val decoded = Json.decodeFromString(AiDeltaAnalysis.serializer(), encoded)
        assertEquals(fallback.neutralSummary, decoded.neutralSummary)
    }
}
