/*
 * Copyright (C) 2024 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.geq.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import co.aospa.dolby.R
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.android.settingslib.spa.widget.scaffold.SettingsScaffold

@Composable
fun EqualizerScreen(
    viewModel: EqualizerViewModel,
    modifier: Modifier = Modifier,
) {
    val currentPreset by viewModel.preset.collectAsState()

    var showNewPresetDialog by remember { mutableStateOf(false) }
    var showRenamePresetDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    SettingsScaffold(
        title = stringResource(R.string.dolby_preset),
        actions = {
            TooltipIconButton(
                icon = ImageVector.vectorResource(R.drawable.save_as_24px),
                text = stringResource(R.string.dolby_geq_new_preset),
                onClick = { showNewPresetDialog = true },
            )
            if (currentPreset.isUserDefined) {
                TooltipIconButton(
                    icon = Icons.Rounded.Edit,
                    text = stringResource(R.string.dolby_geq_rename_preset),
                    onClick = { showRenamePresetDialog = true },
                )
                TooltipIconButton(
                    icon = Icons.Rounded.Delete,
                    text = stringResource(R.string.dolby_geq_delete_preset),
                    onClick = { showDeleteConfirmDialog = true },
                )
            }
            TooltipIconButton(
                icon = Icons.Rounded.RestartAlt,
                text = stringResource(R.string.dolby_geq_reset_gains),
                onClick = {
                    if (currentPreset.isUserDefined) {
                        showResetConfirmDialog = true
                    } else {
                        viewModel.reset()
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = SettingsSpace.small1)
                .then(modifier),
            verticalArrangement = Arrangement.spacedBy(SettingsSpace.extraSmall6),
        ) {
            Spacer(Modifier.height(SettingsSpace.extraSmall2))

            // 1. Wavelet-inspired interactive spline curve graph
            EqualizerCurveCanvas(
                bandGains = currentPreset.bandGains,
                onBandGainChanged = { index, gain -> viewModel.setGain(index, gain) },
            )

            // 2. Preset chip selector
            PresetSelector(viewModel = viewModel)

            // 3. Precision 10-band vertical sliders
            EqualizerBands(viewModel = viewModel)

            Spacer(Modifier.height(SettingsSpace.small4))
        }
    }

    if (showNewPresetDialog) {
        PresetNameDialog(
            title = stringResource(R.string.dolby_geq_new_preset),
            onPresetNameSet = { viewModel.createNewPreset(name = it) },
            onDismissDialog = { showNewPresetDialog = false },
        )
    }

    if (showRenamePresetDialog) {
        PresetNameDialog(
            title = stringResource(R.string.dolby_geq_rename_preset),
            presetName = currentPreset.name,
            onPresetNameSet = { viewModel.renamePreset(preset = currentPreset, name = it) },
            onDismissDialog = { showRenamePresetDialog = false },
        )
    }

    if (showDeleteConfirmDialog) {
        ConfirmationDialog(
            text = stringResource(R.string.dolby_geq_delete_preset_prompt),
            onConfirm = { viewModel.deletePreset(currentPreset) },
            onDismiss = { showDeleteConfirmDialog = false },
        )
    }

    if (showResetConfirmDialog) {
        ConfirmationDialog(
            text = stringResource(R.string.dolby_geq_reset_gains_prompt),
            onConfirm = { viewModel.reset() },
            onDismiss = { showResetConfirmDialog = false },
        )
    }
}
