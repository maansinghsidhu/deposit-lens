package com.northfield.depositlens.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.depositlens.R
import com.northfield.depositlens.domain.AuditCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

@Composable
fun CompareCurtainCanvas(
    roomName: String,
    condition: AuditCondition,
    moveInPhotoPath: String?,
    moveOutPhotoPath: String?,
    moveInTimestamp: String?,
    moveOutTimestamp: String?,
    ghostOverlayAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var curtainRatio by remember { mutableFloatStateOf(0.5f) }
    var crossedCenter by remember { mutableFloatStateOf(0.5f) }

    val moveInBitmap by produceState<ImageBitmap?>(initialValue = null, moveInPhotoPath) {
        value = decodeBitmapSafe(moveInPhotoPath)
    }
    val moveOutBitmap by produceState<ImageBitmap?>(initialValue = null, moveOutPhotoPath) {
        value = decodeBitmapSafe(moveOutPhotoPath)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val wallGridColor = MaterialTheme.colorScheme.outlineVariant
    val damageColor = MaterialTheme.colorScheme.error
    val hintDescription = stringResource(R.string.inspector_curtain_hint)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .testTag("canvas_split_curtain"),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = hintDescription }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            val next = (curtainRatio + dragAmount / size.width.coerceAtLeast(1))
                                .coerceIn(0.06f, 0.94f)
                            if (didCrossCenter(crossedCenter, next)) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            crossedCenter = next
                            curtainRatio = next
                        }
                    },
            ) {
                val splitX = size.width * curtainRatio
                drawSplitCurtainPanes(
                    splitX = splitX,
                    moveInBitmap = moveInBitmap,
                    moveOutBitmap = moveOutBitmap,
                    condition = condition,
                    ghostOverlayAlpha = ghostOverlayAlpha,
                    primaryColor = primaryColor,
                    wallGridColor = wallGridColor,
                    damageColor = damageColor,
                )
                drawCurtainHandle(splitX = splitX, accentColor = accentColor)
            }

            CurtainTimestampBadges(
                roomName = roomName,
                moveInTimestamp = moveInTimestamp,
                moveOutTimestamp = moveOutTimestamp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .align(Alignment.TopCenter),
            )
        }
    }
}

private suspend fun decodeBitmapSafe(path: String?): ImageBitmap? = withContext(Dispatchers.IO) {
    path?.takeIf { File(it).exists() }?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() }
}

private fun didCrossCenter(prev: Float, next: Float): Boolean =
    (prev < 0.5f && next >= 0.5f) || (prev > 0.5f && next <= 0.5f) || abs(next - 0.5f) < 0.015f

@Composable
private fun CurtainTimestampBadges(
    roomName: String,
    moveInTimestamp: String?,
    moveOutTimestamp: String?,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.SpaceBetween) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
        ) {
            Text(
                text = moveInTimestamp ?: "${stringResource(R.string.phase_move_in)} · $roomName",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
        ) {
            Text(
                text = moveOutTimestamp ?: stringResource(R.string.phase_move_out),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

private fun DrawScope.drawSplitCurtainPanes(
    splitX: Float,
    moveInBitmap: ImageBitmap?,
    moveOutBitmap: ImageBitmap?,
    condition: AuditCondition,
    ghostOverlayAlpha: Float,
    primaryColor: Color,
    wallGridColor: Color,
    damageColor: Color,
) {
    clipRect(left = 0f, top = 0f, right = splitX, bottom = size.height) {
        if (moveInBitmap != null) {
            drawImage(moveInBitmap, IntOffset.Zero, IntSize(size.width.toInt(), size.height.toInt()))
        } else {
            drawSchematicElevation(
                isMoveOut = false,
                condition = AuditCondition.UNCHANGED,
                wallColor = Color(0xFFF3ECE0),
                gridColor = wallGridColor,
                trimColor = primaryColor.copy(alpha = 0.35f),
                damageColor = damageColor,
            )
        }
    }

    clipRect(left = splitX, top = 0f, right = size.width, bottom = size.height) {
        if (moveOutBitmap != null) {
            drawImage(moveOutBitmap, IntOffset.Zero, IntSize(size.width.toInt(), size.height.toInt()))
        } else {
            drawSchematicElevation(
                isMoveOut = true,
                condition = condition,
                wallColor = Color(0xFFEAE2D4),
                gridColor = wallGridColor,
                trimColor = primaryColor.copy(alpha = 0.45f),
                damageColor = damageColor,
            )
        }
        drawGhostOverlay(moveInBitmap, ghostOverlayAlpha, primaryColor)
    }
}

private fun DrawScope.drawGhostOverlay(
    moveInBitmap: ImageBitmap?,
    ghostOverlayAlpha: Float,
    primaryColor: Color,
) {
    if (ghostOverlayAlpha <= 0.02f) return
    if (moveInBitmap != null) {
        drawImage(
            image = moveInBitmap,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
            alpha = ghostOverlayAlpha,
        )
    } else {
        drawRect(color = primaryColor.copy(alpha = ghostOverlayAlpha * 0.22f), size = size)
        drawLine(
            color = primaryColor.copy(alpha = ghostOverlayAlpha),
            start = Offset(size.width * 0.12f, size.height * 0.72f),
            end = Offset(size.width * 0.88f, size.height * 0.72f),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
        )
    }
}

private fun DrawScope.drawCurtainHandle(splitX: Float, accentColor: Color) {
    drawLine(
        color = accentColor,
        start = Offset(splitX, 0f),
        end = Offset(splitX, size.height),
        strokeWidth = 3.dp.toPx(),
    )
    drawCircle(color = accentColor, radius = 16.dp.toPx(), center = Offset(splitX, size.height / 2f))
    drawCircle(
        color = Color.White,
        radius = 12.dp.toPx(),
        center = Offset(splitX, size.height / 2f),
        style = Stroke(width = 2.dp.toPx()),
    )
    drawLine(
        color = Color(0xFF181613),
        start = Offset(splitX - 4.dp.toPx(), size.height / 2f - 5.dp.toPx()),
        end = Offset(splitX - 4.dp.toPx(), size.height / 2f + 5.dp.toPx()),
        strokeWidth = 1.6.dp.toPx(),
    )
    drawLine(
        color = Color(0xFF181613),
        start = Offset(splitX + 4.dp.toPx(), size.height / 2f - 5.dp.toPx()),
        end = Offset(splitX + 4.dp.toPx(), size.height / 2f + 5.dp.toPx()),
        strokeWidth = 1.6.dp.toPx(),
    )
}

private fun DrawScope.drawSchematicElevation(
    isMoveOut: Boolean,
    condition: AuditCondition,
    wallColor: Color,
    gridColor: Color,
    trimColor: Color,
    damageColor: Color,
) {
    drawRect(color = wallColor, size = size)
    val stepX = size.width / 8f
    val stepY = size.height / 6f
    for (i in 1..7) {
        drawLine(gridColor.copy(alpha = 0.45f), Offset(i * stepX, 0f), Offset(i * stepX, size.height), 1f)
    }
    for (j in 1..5) {
        drawLine(gridColor.copy(alpha = 0.45f), Offset(0f, j * stepY), Offset(size.width, j * stepY), 1f)
    }
    drawRoundRect(
        color = trimColor,
        topLeft = Offset(size.width * 0.16f, size.height * 0.2f),
        size = Size(size.width * 0.68f, size.height * 0.48f),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = Stroke(width = 2.dp.toPx()),
    )
    drawLine(trimColor, Offset(0f, size.height * 0.82f), Offset(size.width, size.height * 0.82f), 3.dp.toPx())
    if (isMoveOut) {
        drawConditionMarker(condition, damageColor)
    }
}

private fun DrawScope.drawConditionMarker(condition: AuditCondition, damageColor: Color) {
    when (condition) {
        AuditCondition.FAIR_WEAR -> drawLine(
            color = Color(0xFFD97706).copy(alpha = 0.7f),
            start = Offset(size.width * 0.56f, size.height * 0.62f),
            end = Offset(size.width * 0.72f, size.height * 0.76f),
            strokeWidth = 2.5.dp.toPx(),
        )
        AuditCondition.TENANT_DAMAGE -> {
            drawCircle(damageColor.copy(alpha = 0.28f), 22.dp.toPx(), Offset(size.width * 0.66f, size.height * 0.46f))
            drawLine(
                damageColor,
                Offset(size.width * 0.61f, size.height * 0.41f),
                Offset(size.width * 0.71f, size.height * 0.51f),
                3.dp.toPx(),
            )
            drawLine(
                damageColor,
                Offset(size.width * 0.71f, size.height * 0.41f),
                Offset(size.width * 0.61f, size.height * 0.51f),
                3.dp.toPx(),
            )
        }
        AuditCondition.MISSING -> drawRoundRect(
            color = Color(0xFF6D28D9).copy(alpha = 0.55f),
            topLeft = Offset(size.width * 0.52f, size.height * 0.30f),
            size = Size(size.width * 0.24f, size.height * 0.28f),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
        )
        AuditCondition.UNCHANGED -> Unit
    }
}
