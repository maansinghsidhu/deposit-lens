package com.northfield.depositlens.data.ai

import android.content.Context
import android.graphics.BitmapFactory
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.depositlens.domain.AiDeltaAnalysis
import com.northfield.depositlens.domain.AuditCondition
import com.northfield.depositlens.domain.DepreciationEngine
import com.northfield.depositlens.domain.RoomComparison
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

class RoomDeltaAnalyzer(private val context: Context) {

    private val jsonParser = Json { ignoreUnknownKeys = true }

    suspend fun analyzeRoomPair(room: RoomComparison): AiDeltaAnalysis = withContext(Dispatchers.IO) {
        val firebaseAvailable = runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)

        if (firebaseAvailable) {
            val remoteResult = runCatching {
                val model = Firebase.ai.generativeModel(
                    modelName = "gemini-2.5-flash",
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                    },
                )
                val moveInBitmap = room.moveInPhotoPath
                    ?.takeIf { File(it).exists() }
                    ?.let { BitmapFactory.decodeFile(it) }
                val moveOutBitmap = room.moveOutPhotoPath
                    ?.takeIf { File(it).exists() }
                    ?.let { BitmapFactory.decodeFile(it) }

                val promptText = buildString {
                    append("You are an impartial residential property inspection assistant. ")
                    append("Compare the Move-In and Move-Out condition for room '${room.roomName}' ")
                    append("item '${room.itemTitle}'. ")
                    append("Asset rule: ${room.assetCategory.name}, age ${room.assetAgeMonths} months. ")
                    if (room.notes.isNotBlank()) {
                        append("Inspector notes: ${room.notes}. ")
                    }
                    append(
                        "Respond strictly in JSON matching keys: " +
                            "recommendedCondition (one of UNCHANGED, FAIR_WEAR, TENANT_DAMAGE, MISSING), " +
                            "neutralSummary (court-neutral 1-2 sentences), " +
                            "wearVsDamageRationale (1 sentence), " +
                            "estimatedRepairDollars (number).",
                    )
                }

                val response = model.generateContent(
                    content {
                        if (moveInBitmap != null) image(moveInBitmap)
                        if (moveOutBitmap != null) image(moveOutBitmap)
                        text(promptText)
                    },
                )
                moveInBitmap?.recycle()
                moveOutBitmap?.recycle()

                val rawText = response.text?.trim().orEmpty()
                jsonParser.decodeFromString(AiDeltaAnalysis.serializer(), rawText)
            }.getOrNull()

            if (remoteResult != null) {
                return@withContext remoteResult
            }
        }

        buildDeterministicFallback(room)
    }

    internal fun buildDeterministicFallback(room: RoomComparison): AiDeltaAnalysis {
        val lifePercent = DepreciationEngine.calculateRemainingLifePercent(
            room.assetCategory,
            room.assetAgeMonths,
        )
        val recommended = when {
            room.condition == AuditCondition.MISSING -> AuditCondition.MISSING
            room.repairCostCents > 0L && lifePercent > 0 -> AuditCondition.TENANT_DAMAGE
            room.moveOutPhotoPath != null && room.moveInPhotoPath != null -> room.condition
            else -> AuditCondition.FAIR_WEAR
        }
        val estimatedDollars = (room.repairCostCents / 100.0).let {
            if (it > 0.0) it else if (recommended == AuditCondition.TENANT_DAMAGE) 125.0 else 0.0
        }
        val summary = when (recommended) {
            AuditCondition.UNCHANGED ->
                "${room.roomName} (${room.itemTitle}) matches move-in baseline with no observable damage."
            AuditCondition.FAIR_WEAR ->
                "${room.roomName} (${room.itemTitle}) shows normal residential wear " +
                    "($lifePercent% asset life remaining)."
            AuditCondition.TENANT_DAMAGE ->
                "${room.roomName} (${room.itemTitle}) shows localized damage beyond normal wear; " +
                    "prorated at $lifePercent% remaining life."
            AuditCondition.MISSING ->
                "${room.roomName} (${room.itemTitle}) documented at move-in is absent at move-out audit."
        }
        val rationale = "Evaluated against ${room.assetCategory.usefulLifeYears}-year useful life " +
            "schedule at ${room.assetAgeMonths} months."
        return AiDeltaAnalysis(
            recommendedCondition = recommended.name,
            neutralSummary = summary,
            wearVsDamageRationale = rationale,
            estimatedRepairDollars = estimatedDollars,
            isOfflineFallback = true,
        )
    }
}
