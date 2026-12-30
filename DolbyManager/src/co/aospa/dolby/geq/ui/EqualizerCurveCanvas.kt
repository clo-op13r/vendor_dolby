/*
 * Copyright (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.geq.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import co.aospa.dolby.R
import co.aospa.dolby.geq.data.BandGain
import com.android.settingslib.spa.framework.theme.SettingsShape
import com.android.settingslib.spa.framework.theme.SettingsSpace
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EqualizerCurveCanvas(
    bandGains: List<BandGain>,
    onBandGainChanged: (index: Int, gain: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val outline = MaterialTheme.colorScheme.outline
    val surfaceBright = MaterialTheme.colorScheme.surfaceBright
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    var activeBandIndex by remember { mutableIntStateOf(-1) }

    Surface(
        color = surfaceBright,
        shape = SettingsShape.CornerLarge2,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SettingsSpace.small1),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.dolby_geq_curve_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.dolby_geq_curve_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant,
                    )
                }

                if (activeBandIndex in bandGains.indices) {
                    val bg = bandGains[activeBandIndex]
                    Surface(
                        color = primaryContainer,
                        shape = SettingsShape.CornerFull,
                    ) {
                        Text(
                            text = "${formatBandFreq(bg.band)} • ${formatGainDb(bg.gain)}",
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(SettingsSpace.extraSmall6))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(bandGains.size) {
                            fun applyPoint(pos: Offset) {
                                if (bandGains.isEmpty()) return
                                val padH = 14.dp.toPx()
                                val padV = 14.dp.toPx()
                                val plotW = (size.width - padH * 2).coerceAtLeast(1f)
                                val plotH = (size.height - padV * 2).coerceAtLeast(1f)
                                val normX = ((pos.x - padH) / plotW).coerceIn(0f, 1f)
                                val idx = (normX * (bandGains.size - 1)).roundToInt()
                                    .coerceIn(0, bandGains.lastIndex)
                                val normY = ((pos.y - padV) / plotH).coerceIn(0f, 1f)
                                // top = +100 (+10 dB), bottom = -100 (-10 dB)
                                val rawGain = ((1f - normY * 2f) * 100f).roundToInt()
                                    .coerceIn(-100, 100)
                                // Snap to 0.5 dB steps (5 units) for smooth tactile feel
                                val snapped = ((rawGain / 5f).roundToInt() * 5).coerceIn(-100, 100)
                                activeBandIndex = idx
                                onBandGainChanged(idx, snapped)
                            }

                            detectTapGestures(
                                onTap = { offset -> applyPoint(offset) }
                            )
                        }
                        .pointerInput(bandGains.size) {
                            fun applyDrag(pos: Offset) {
                                if (bandGains.isEmpty()) return
                                val padH = 14.dp.toPx()
                                val padV = 14.dp.toPx()
                                val plotW = (size.width - padH * 2).coerceAtLeast(1f)
                                val plotH = (size.height - padV * 2).coerceAtLeast(1f)
                                val normX = ((pos.x - padH) / plotW).coerceIn(0f, 1f)
                                val idx = (normX * (bandGains.size - 1)).roundToInt()
                                    .coerceIn(0, bandGains.lastIndex)
                                val normY = ((pos.y - padV) / plotH).coerceIn(0f, 1f)
                                val rawGain = ((1f - normY * 2f) * 100f).roundToInt()
                                    .coerceIn(-100, 100)
                                val snapped = ((rawGain / 5f).roundToInt() * 5).coerceIn(-100, 100)
                                activeBandIndex = idx
                                onBandGainChanged(idx, snapped)
                            }

                            detectDragGestures(
                                onDragStart = { offset -> applyDrag(offset) },
                                onDragEnd = { activeBandIndex = -1 },
                                onDragCancel = { activeBandIndex = -1 },
                                onDrag = { change, _ ->
                                    change.consume()
                                    applyDrag(change.position)
                                }
                            )
                        }
                ) {
                    val padH = 14.dp.toPx()
                    val padV = 14.dp.toPx()
                    val plotW = (size.width - padH * 2).coerceAtLeast(1f)
                    val plotH = (size.height - padV * 2).coerceAtLeast(1f)
                    val centerY = padV + plotH / 2f

                    // Horizontal dB gridlines (+10, +5, 0, -5, -10 dB)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (step in -2..2) {
                        val y = centerY - (step / 2f) * (plotH / 2f)
                        drawLine(
                            color = if (step == 0) outline.copy(alpha = 0.55f) else outlineVariant.copy(alpha = 0.45f),
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = if (step == 0) 1.5.dp.toPx() else 1.dp.toPx(),
                            pathEffect = if (step == 0) null else dashEffect,
                        )
                    }

                    if (bandGains.size < 2) return@Canvas

                    val points = bandGains.mapIndexed { index, bg ->
                        val x = padH + (index.toFloat() / (bandGains.size - 1)) * plotW
                        val y = centerY - (bg.gain / 100f) * (plotH / 2f)
                        Offset(x, y)
                    }

                    // Vertical subtle band guides
                    points.forEach { pt ->
                        drawLine(
                            color = outlineVariant.copy(alpha = 0.25f),
                            start = Offset(pt.x, padV),
                            end = Offset(pt.x, size.height - padV),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    // Build smooth Catmull-Rom cubic Bezier curve
                    val curvePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 0 until points.lastIndex) {
                            val p0 = points[(i - 1).coerceAtLeast(0)]
                            val p1 = points[i]
                            val p2 = points[i + 1]
                            val p3 = points[(i + 2).coerceAtMost(points.lastIndex)]

                            val cp1x = p1.x + (p2.x - p0.x) / 6f
                            val cp1y = (p1.y + (p2.y - p0.y) / 6f).coerceIn(padV, size.height - padV)
                            val cp2x = p2.x - (p3.x - p1.x) / 6f
                            val cp2y = (p2.y - (p3.y - p1.y) / 6f).coerceIn(padV, size.height - padV)

                            cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
                        }
                    }

                    // Filled area between curve and 0 dB baseline
                    val fillPath = Path().apply {
                        addPath(curvePath)
                        lineTo(points.last().x, centerY)
                        lineTo(points.first().x, centerY)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primary.copy(alpha = 0.28f),
                                primary.copy(alpha = 0.06f),
                                primary.copy(alpha = 0.22f),
                            ),
                            startY = padV,
                            endY = size.height - padV,
                        ),
                    )

                    // Curve stroke
                    drawPath(
                        path = curvePath,
                        color = primary,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    // Band control nodes
                    points.forEachIndexed { idx, pt ->
                        val isActive = idx == activeBandIndex
                        if (isActive) {
                            drawCircle(
                                color = primary.copy(alpha = 0.22f),
                                radius = 14.dp.toPx(),
                                center = pt,
                            )
                        }
                        drawCircle(
                            color = primary,
                            radius = if (isActive) 6.5.dp.toPx() else 4.5.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = onPrimary,
                            radius = if (isActive) 3.dp.toPx() else 2.dp.toPx(),
                            center = pt,
                        )
                    }
                }
            }

            // Bottom frequency axis ticks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                bandGains.forEach { bg ->
                    Text(
                        text = formatBandShort(bg.band),
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant,
                    )
                }
            }
        }
    }
}

internal fun formatBandShort(freq: Int): String =
    if (freq >= 1000) "${freq / 1000}k" else "$freq"

internal fun formatBandFreq(freq: Int): String =
    if (freq >= 1000) "${freq / 1000} kHz" else "$freq Hz"

internal fun formatGainDb(gain: Int): String {
    val db = gain / 10f
    return if (db > 0f) "+%.1f dB".format(db) else "%.1f dB".format(db)
}
