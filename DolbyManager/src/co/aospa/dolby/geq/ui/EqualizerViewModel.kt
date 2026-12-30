/*
 * Copyright (C) 2024 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.geq.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.aospa.dolby.DolbyConstants.Companion.dlog
import co.aospa.dolby.geq.data.EqualizerRepository
import co.aospa.dolby.geq.data.Preset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class EqualizerViewModel(
    private val repository: EqualizerRepository,
) : ViewModel() {

    private val _presets = MutableStateFlow(repository.builtInPresets)
    val presets = _presets.asStateFlow()

    private val _preset = MutableStateFlow(repository.defaultPreset)
    val preset = _preset.asStateFlow()

    private var presetRestored = false

    init {
        repository.userPresets
            .onEach { userList ->
                dlog(TAG, "updated userPresets: ${userList.size}")
                _presets.value = buildList {
                    addAll(userList)
                    addAll(repository.builtInPresets)
                }

                if (!presetRestored) {
                    val bandGains = repository.getBandGains()
                    _preset.value = _presets.value.find { bandGains == it.bandGains }
                        ?: Preset(name = "Custom", bandGains = bandGains)
                    presetRestored = true
                }
            }
            .launchIn(viewModelScope)

        _preset
            .drop(1)
            .onEach { current ->
                if (!presetRestored) return@onEach
                repository.setBandGains(current.bandGains)
                if (current.isUserDefined) {
                    repository.addPreset(current)
                }
            }
            .launchIn(viewModelScope)
    }

    fun reset() {
        dlog(TAG, "reset()")
        if (_preset.value.isUserDefined) {
            _preset.value = _preset.value.copy(
                bandGains = repository.defaultPreset.bandGains
            )
        } else {
            _preset.value = repository.defaultPreset
        }
    }

    fun setPreset(preset: Preset) {
        dlog(TAG, "setPreset($preset)")
        _preset.value = preset
    }

    fun setGain(index: Int, gain: Int) {
        val clamped = gain.coerceIn(-100, 100)
        _preset.value = _preset.value.run {
            copy(
                name = if (!isUserDefined) "Custom" else name,
                bandGains = bandGains
                    .toMutableList()
                    .apply { this[index] = this[index].copy(gain = clamped) }
                    .toList(),
                isMutated = true
            )
        }
    }

    private fun validatePresetName(name: String): PresetNameValidationError? {
        return if (_presets.value.any { it.name.equals(name.trim(), ignoreCase = true) }) {
            PresetNameValidationError.NAME_EXISTS
        } else if (name.length > 50) {
            PresetNameValidationError.NAME_TOO_LONG
        } else null
    }

    fun createNewPreset(name: String): PresetNameValidationError? {
        validatePresetName(name)?.let { return it }
        _preset.value = _preset.value.copy(
            name = name.trim(),
            isUserDefined = true,
            isMutated = false
        )
        return null
    }

    fun renamePreset(preset: Preset, name: String): PresetNameValidationError? {
        createNewPreset(name = name)?.let { return it }
        deletePreset(preset, shouldReset = false)
        return null
    }

    fun deletePreset(preset: Preset, shouldReset: Boolean = true) {
        viewModelScope.launch {
            repository.removePreset(preset)
        }
        if (shouldReset) {
            _preset.value = repository.defaultPreset
        }
    }

    companion object {
        private const val TAG = "EqualizerViewModel"

        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                EqualizerViewModel(
                    repository = EqualizerRepository(app),
                )
            }
        }
    }
}
