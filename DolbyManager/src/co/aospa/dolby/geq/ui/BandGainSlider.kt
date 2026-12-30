/*
 * Copyright (C) 2024 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.geq.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import co.aospa.dolby.geq.data.BandGain
import kotlin.math.roundToInt

@Composable
fun BandGainSlider(
    bandGain: BandGain,
    onValueChangeFinished: (Int) -> Unit,
) {
    // Gain range: -1.0..1.0 in UI -> -100..100 in backend (-10.0..+10.0 dB).
    var sliderPosition by remember(bandGain.gain) {
        mutableFloatStateOf(bandGain.gain / 100f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(42.dp),
    ) {
        val dbVal = sliderPosition * 10f
        Text(
            text = if (dbVal > 0.05f) "+%.1f".format(dbVal) else "%.1f".format(dbVal),
            style = MaterialTheme.typography.labelSmall,
            color = if (bandGain.gain != 0) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Slider(
            value = sliderPosition,
            onValueChange = { sliderPosition = it },
            onValueChangeFinished = {
                onValueChangeFinished((sliderPosition * 100f).roundToInt().coerceIn(-100, 100))
            },
            valueRange = -1f..1f,
            modifier = Modifier
                .graphicsLayer {
                    rotationZ = 270f
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(
                        Constraints(
                            minWidth = constraints.minHeight,
                            maxWidth = constraints.maxHeight,
                            minHeight = constraints.minWidth,
                            maxHeight = constraints.maxHeight,
                        )
                    )
                    layout(placeable.height, placeable.width) {
                        placeable.place(-placeable.width, 0)
                    }
                }
                .width(180.dp)
                .height(38.dp)
                .padding(vertical = 4.dp),
        )
        Text(
            text = formatBandShort(bandGain.band),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
