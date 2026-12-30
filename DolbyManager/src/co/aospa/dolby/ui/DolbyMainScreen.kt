/*
 * Copyright (C) 2023-24 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import co.aospa.dolby.R
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.android.settingslib.spa.widget.dialog.AlertDialogButton
import com.android.settingslib.spa.widget.dialog.rememberAlertDialogPresenter
import com.android.settingslib.spa.widget.preference.ListPreference
import com.android.settingslib.spa.widget.preference.ListPreferenceModel
import com.android.settingslib.spa.widget.preference.ListPreferenceOption
import com.android.settingslib.spa.widget.preference.MainSwitchPreference
import com.android.settingslib.spa.widget.preference.Preference
import com.android.settingslib.spa.widget.preference.PreferenceModel
import com.android.settingslib.spa.widget.preference.SwitchPreference
import com.android.settingslib.spa.widget.preference.SwitchPreferenceModel
import com.android.settingslib.spa.widget.scaffold.RegularScaffold
import com.android.settingslib.spa.widget.ui.Category
import com.android.settingslib.spa.widget.ui.SettingsIcon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private data class ProfileItem(
    val id: Int,
    val label: String,
    val icon: ImageVector,
)

private data class IeqItem(
    val id: Int,
    val label: String,
)

private val ScallopedBadgeShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseRadius = min(cx, cy)
    val lobes = 9
    val amplitude = 0.085f
    val steps = 72
    for (i in 0 until steps) {
        val angle = (2.0 * PI * i / steps).toFloat()
        val r = baseRadius * (1f - amplitude + amplitude * cos(lobes * angle))
        val x = cx + r * cos(angle)
        val y = cy + r * sin(angle)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DolbyMainScreen(
    viewModel: DolbyViewModel,
    onOpenEqualizer: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val controlsEnabled = state.dsOn && state.profile != -1

    val profileEntries = stringArrayResource(R.array.dolby_profile_entries)
    val profileValues = stringArrayResource(R.array.dolby_profile_values)
    val profiles = remember(profileEntries, profileValues) {
        profileValues.indices.map { i ->
            val id = profileValues[i].toInt()
            ProfileItem(
                id = id,
                label = profileEntries[i],
                icon = profileIconFor(id),
            )
        }
    }

    val ieqEntries = stringArrayResource(R.array.dolby_ieq_entries)
    val ieqValues = stringArrayResource(R.array.dolby_ieq_values)
    val ieqItems = remember(ieqEntries, ieqValues) {
        ieqValues.indices.map { i ->
            IeqItem(id = ieqValues[i].toInt(), label = ieqEntries[i])
        }
    }

    val dialogueEntries = stringArrayResource(R.array.dolby_dialogue_entries)
    val dialogueValues = stringArrayResource(R.array.dolby_dialogue_values)
    val dialogueOptions = remember(dialogueEntries, dialogueValues) {
        dialogueValues.indices.map { i ->
            ListPreferenceOption(id = dialogueValues[i].toInt(), text = dialogueEntries[i])
        }
    }

    val stereoEntries = stringArrayResource(R.array.dolby_stereo_entries)
    val stereoValues = stringArrayResource(R.array.dolby_stereo_values)
    val stereoOptions = remember(stereoEntries, stereoValues) {
        stereoValues.indices.map { i ->
            ListPreferenceOption(id = stereoValues[i].toInt(), text = stereoEntries[i])
        }
    }

    val dialogueSelected = remember(state.dialogueEnhancer) { mutableIntStateOf(state.dialogueEnhancer) }
    val stereoSelected = remember(state.stereoWidening) { mutableIntStateOf(state.stereoWidening) }

    val resetDialog = rememberAlertDialogPresenter(
        confirmButton = AlertDialogButton(
            text = stringResource(android.R.string.ok),
            onClick = {
                val resetName = viewModel.resetCurrentProfile()
                Toast.makeText(
                    context,
                    context.getString(R.string.dolby_reset_profile_toast, resetName),
                    Toast.LENGTH_SHORT
                ).show()
            },
        ),
        dismissButton = AlertDialogButton(
            text = stringResource(android.R.string.cancel),
        ),
        title = stringResource(R.string.dolby_reset_profile),
        text = {
            Text(stringResource(R.string.dolby_reset_profile_prompt, state.profileName))
        },
    )

    RegularScaffold(title = stringResource(R.string.dolby_title)) {
        MainSwitchPreference(
            object : SwitchPreferenceModel {
                override val title = stringResource(R.string.dolby_enable)
                override val checked = { state.dsOn }
                override val onCheckedChange: (Boolean) -> Unit = { viewModel.setDsOn(it) }
            }
        )

        // Choose a profile (2x2 expressive card grid)
        Category(title = stringResource(R.string.dolby_profile_title)) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceBright,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (state.dsOn) 1f else 0.38f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    profiles.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { item ->
                                val selected = state.profile == item.id && state.dsOn
                                val cardBg by animateColorAsState(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer,
                                    label = "profileCardBg",
                                )
                                val labelColor by animateColorAsState(
                                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    label = "profileLabelFg",
                                )
                                val badgeBg by animateColorAsState(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceBright,
                                    label = "profileBadgeBg",
                                )
                                val badgeFg by animateColorAsState(
                                    if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    label = "profileBadgeFg",
                                )
                                val cardShape = RoundedCornerShape(20.dp)
                                val badgeShape = if (selected) ScallopedBadgeShape else CircleShape

                                Surface(
                                    color = cardBg,
                                    contentColor = labelColor,
                                    shape = cardShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(108.dp)
                                        .clip(cardShape)
                                        .clickable(enabled = state.dsOn) {
                                            viewModel.setProfile(item.id)
                                        },
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.Start,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                    ) {
                                        Surface(
                                            color = badgeBg,
                                            contentColor = badgeFg,
                                            shape = badgeShape,
                                            modifier = Modifier.size(40.dp),
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.fillMaxSize(),
                                            ) {
                                                Icon(
                                                    imageVector = item.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Intelligent equalizer (all four options as fully rounded pills)
        Category(title = stringResource(R.string.dolby_ieq)) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceBright,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (controlsEnabled) 1f else 0.38f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ieqItems.forEach { item ->
                        val selected = state.ieqPreset == item.id && controlsEnabled
                        val pillBg by animateColorAsState(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainer,
                            label = "ieqPillBg",
                        )
                        val pillFg by animateColorAsState(
                            if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            label = "ieqPillFg",
                        )

                        Surface(
                            color = pillBg,
                            contentColor = pillFg,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(CircleShape)
                                .clickable(enabled = controlsEnabled) {
                                    viewModel.setIeqPreset(item.id)
                                },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp),
                            ) {
                                Text(
                                    text = item.label,
                                    style = if (selected) {
                                        MaterialTheme.typography.labelLargeEmphasized
                                    } else {
                                        MaterialTheme.typography.labelLarge
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Settings
        Category(title = stringResource(R.string.dolby_category_settings)) {
            Preference(
                object : PreferenceModel {
                    override val title = stringResource(R.string.dolby_preset)
                    override val summary = { state.presetName }
                    override val icon = @Composable { SettingsIcon(Icons.Rounded.GraphicEq) }
                    override val enabled = { controlsEnabled }
                    override val onClick = onOpenEqualizer
                }
            )

            SwitchPreference(
                object : SwitchPreferenceModel {
                    override val title = stringResource(R.string.dolby_bass_enhancer)
                    override val summary = { context.getString(R.string.dolby_bass_enhancer_summary) }
                    override val icon = @Composable { SettingsIcon(Icons.Rounded.Tune) }
                    override val checked = { state.bassEnhancer }
                    override val changeable = { controlsEnabled }
                    override val onCheckedChange: (Boolean) -> Unit = { viewModel.setBassEnhancer(it) }
                }
            )

            ListPreference(
                object : ListPreferenceModel {
                    override val title = stringResource(R.string.dolby_dialogue_enhancer)
                    override val icon = @Composable { SettingsIcon(Icons.Rounded.RecordVoiceOver) }
                    override val enabled = { controlsEnabled }
                    override val options = dialogueOptions
                    override val selectedId = dialogueSelected
                    override val onIdSelected: (Int) -> Unit = { viewModel.setDialogueEnhancer(it) }
                }
            )

            SwitchPreference(
                object : SwitchPreferenceModel {
                    override val title = stringResource(R.string.dolby_volume_leveler)
                    override val summary = { context.getString(R.string.dolby_volume_leveler_summary) }
                    override val icon = @Composable { SettingsIcon(Icons.Rounded.VolumeUp) }
                    override val checked = { state.volumeLeveler }
                    override val changeable = { controlsEnabled }
                    override val onCheckedChange: (Boolean) -> Unit = { viewModel.setVolumeLeveler(it) }
                }
            )

            val hpEnabled = controlsEnabled && !state.isOnSpeaker
            SwitchPreference(
                object : SwitchPreferenceModel {
                    override val title = stringResource(R.string.dolby_hp_virtualizer)
                    override val summary = {
                        if (state.isOnSpeaker) {
                            context.getString(R.string.dolby_connect_headphones)
                        } else {
                            context.getString(R.string.dolby_hp_virtualizer_summary)
                        }
                    }
                    override val icon = @Composable { SettingsIcon(Icons.Rounded.Headphones) }
                    override val checked = { state.headphoneVirtualizer }
                    override val changeable = { hpEnabled }
                    override val onCheckedChange: (Boolean) -> Unit = { viewModel.setHeadphoneVirtualizer(it) }
                }
            )

            val stereoEnabled = hpEnabled && state.headphoneVirtualizer
            if (state.isOnSpeaker) {
                Preference(
                    object : PreferenceModel {
                        override val title = stringResource(R.string.dolby_stereo_widening)
                        override val summary = { context.getString(R.string.dolby_connect_headphones) }
                        override val icon = @Composable { SettingsIcon(Icons.Rounded.SurroundSound) }
                        override val enabled = { false }
                    }
                )
            } else {
                ListPreference(
                    object : ListPreferenceModel {
                        override val title = stringResource(R.string.dolby_stereo_widening)
                        override val icon = @Composable { SettingsIcon(Icons.Rounded.SurroundSound) }
                        override val enabled = { stereoEnabled }
                        override val options = stereoOptions
                        override val selectedId = stereoSelected
                        override val onIdSelected: (Int) -> Unit = { viewModel.setStereoWidening(it) }
                    }
                )
            }

            Preference(
                object : PreferenceModel {
                    override val title = stringResource(R.string.dolby_reset_profile)
                    override val summary = {
                        context.getString(R.string.dolby_reset_profile_summary, state.profileName)
                    }
                    override val icon = @Composable { SettingsIcon(Icons.Rounded.RestartAlt) }
                    override val enabled = { controlsEnabled }
                    override val onClick = { resetDialog.open() }
                }
            )
        }

        Spacer(Modifier.height(SettingsSpace.small4))
    }
}

private fun profileIconFor(id: Int): ImageVector = when (id) {
    0 -> Icons.Rounded.AutoAwesome
    1 -> Icons.Rounded.Movie
    2 -> Icons.Rounded.MusicNote
    8 -> Icons.Rounded.RecordVoiceOver
    else -> Icons.Rounded.GraphicEq
}
