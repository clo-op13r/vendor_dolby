/*
 * Copyright (C) 2023-24 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.ui

import android.app.Application
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.aospa.dolby.DolbyController
import co.aospa.dolby.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DolbyUiState(
    val dsOn: Boolean = false,
    val profile: Int = 0,
    val profileName: String = "",
    val presetName: String = "",
    val ieqPreset: Int = 0,
    val bassEnhancer: Boolean = false,
    val dialogueEnhancer: Int = 0,
    val headphoneVirtualizer: Boolean = false,
    val stereoWidening: Int = 4,
    val volumeLeveler: Boolean = false,
    val isOnSpeaker: Boolean = true,
)

class DolbyViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val controller = DolbyController.getInstance(context)
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val handler = Handler(Looper.getMainLooper())

    private val _uiState = MutableStateFlow(DolbyUiState())
    val uiState: StateFlow<DolbyUiState> = _uiState.asStateFlow()

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<AudioDeviceInfo>) = refresh()
        override fun onAudioDevicesRemoved(removedDevices: Array<AudioDeviceInfo>) = refresh()
    }

    init {
        audioManager?.registerAudioDeviceCallback(audioDeviceCallback, handler)
        refresh()
    }

    override fun onCleared() {
        audioManager?.unregisterAudioDeviceCallback(audioDeviceCallback)
        super.onCleared()
    }

    private fun checkIsOnSpeaker(): Boolean {
        val devices = audioManager?.getDevicesForAttributes(ATTRIBUTES_MEDIA)
        val first = devices?.firstOrNull() ?: return true
        return first.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
    }

    fun refresh() {
        val dsOn = controller.dsOn
        val profile = controller.profile
        val isOnSpeaker = checkIsOnSpeaker()
        val unknown = context.getString(R.string.dolby_unknown)
        val profileName = controller.getProfileName(profile) ?: unknown

        if (!dsOn || profile == -1) {
            _uiState.value = _uiState.value.copy(
                dsOn = dsOn,
                profile = profile,
                profileName = profileName,
                isOnSpeaker = isOnSpeaker,
            )
            return
        }

        _uiState.value = DolbyUiState(
            dsOn = dsOn,
            profile = profile,
            profileName = profileName,
            presetName = controller.getPresetName(),
            ieqPreset = controller.getIeqPreset(profile),
            bassEnhancer = controller.getBassEnhancerEnabled(profile),
            dialogueEnhancer = controller.getDialogueEnhancerAmount(profile),
            headphoneVirtualizer = if (isOnSpeaker) false else controller.getHeadphoneVirtEnabled(profile),
            stereoWidening = if (isOnSpeaker) _uiState.value.stereoWidening else controller.getStereoWideningAmount(profile),
            volumeLeveler = controller.getVolumeLevelerEnabled(profile),
            isOnSpeaker = isOnSpeaker,
        )
    }

    fun setDsOn(enabled: Boolean) {
        controller.setDsOnAndPersist(enabled)
        refresh()
    }

    fun setProfile(profile: Int) {
        controller.setProfileAndPersist(profile)
        refresh()
    }

    fun setIeqPreset(value: Int) {
        controller.setIeqPreset(value)
        refresh()
    }

    fun setBassEnhancer(enabled: Boolean) {
        controller.setBassEnhancerEnabled(enabled)
        refresh()
    }

    fun setDialogueEnhancer(amount: Int) {
        controller.setDialogueEnhancerAmount(amount)
        refresh()
    }

    fun setHeadphoneVirtualizer(enabled: Boolean) {
        controller.setHeadphoneVirtEnabled(enabled)
        refresh()
    }

    fun setStereoWidening(amount: Int) {
        controller.setStereoWideningAmount(amount)
        refresh()
    }

    fun setVolumeLeveler(enabled: Boolean) {
        controller.setVolumeLevelerEnabled(enabled)
        refresh()
    }

    fun resetCurrentProfile(): String {
        val name = controller.getProfileName() ?: context.getString(R.string.dolby_unknown)
        controller.resetProfileSpecificSettings()
        refresh()
        return name
    }

    companion object {
        private val ATTRIBUTES_MEDIA = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()

        val Factory = viewModelFactory {
            initializer {
                DolbyViewModel(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                )
            }
        }
    }
}
