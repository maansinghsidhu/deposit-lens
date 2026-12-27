package com.northfield.depositlens.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.depositlens.R

@Composable
fun SignaturePadCanvas(
    title: String,
    signedAt: String?,
    canvasTestTag: String,
    saveButtonTestTag: String,
    clearButtonTestTag: String,
    onSaveSignature: (String) -> Unit,
    onClearSignature: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (signedAt != null) {
                Text(
                    text = stringResource(R.string.ledger_signed_at, signedAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        SignatureDrawingBox(
            strokes = strokes,
            activeStroke = activeStroke,
            canvasTestTag = canvasTestTag,
            onDragStart = { activeStroke = listOf(it) },
            onDrag = { activeStroke = activeStroke + it },
            onDragEnd = {
                if (activeStroke.size > 1) strokes.add(activeStroke)
                activeStroke = emptyList()
            },
        )

        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.End) {
            TextButton(
                onClick = {
                    strokes.clear()
                    activeStroke = emptyList()
                    onClearSignature()
                },
                modifier = Modifier.testTag(clearButtonTestTag),
            ) {
                Text(stringResource(R.string.action_clear))
            }
            TextButton(
                onClick = {
                    val encoded = if (strokes.isEmpty()) {
                        "SIGNED_TOUCH"
                    } else {
                        strokes.joinToString(";") { stroke ->
                            stroke.joinToString(",") { "${it.x.toInt()}:${it.y.toInt()}" }
                        }
                    }
                    onSaveSignature(encoded)
                },
                modifier = Modifier.testTag(saveButtonTestTag),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@Composable
private fun SignatureDrawingBox(
    strokes: List<List<Offset>>,
    activeStroke: List<Offset>,
    canvasTestTag: String,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val inkColor = MaterialTheme.colorScheme.primary
    val baselineColor = MaterialTheme.colorScheme.outline

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .height(110.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .testTag(canvasTestTag),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = onDragStart,
                        onDrag = { change, _ ->
                            change.consume()
                            onDrag(change.position)
                        },
                        onDragEnd = onDragEnd,
                    )
                },
        ) {
            drawLine(
                color = baselineColor.copy(alpha = 0.6f),
                start = Offset(16.dp.toPx(), size.height * 0.78f),
                end = Offset(size.width - 16.dp.toPx(), size.height * 0.78f),
                strokeWidth = 1.dp.toPx(),
            )
            (strokes + listOf(activeStroke)).forEach { pts ->
                if (pts.size > 1) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
                    }
                    drawPath(
                        path = path,
                        color = inkColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
    }
}
