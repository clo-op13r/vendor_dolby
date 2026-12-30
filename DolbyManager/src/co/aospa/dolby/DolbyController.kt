/*
 * Copyright (C) 2023-24 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioManager.AudioPlaybackCallback
import android.media.AudioPlaybackConfiguration
import android.os.Handler
import android.util.Log
import androidx.preference.PreferenceManager
import co.aospa.dolby.DolbyConstants.Companion.dlog
import co.aospa.dolby.DolbyConstants.DsParam
import co.aospa.dolby.R

internal class DolbyController private constructor(
    private val context: Context
) {
    private var dolbyEffect = DolbyAudioEffect(EFFECT_PRIORITY, audioSession = 0)
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val handler = Handler(context.mainLooper)

    // Restore current profile on every media session
    private val playbackCallback = object : AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: List<AudioPlaybackConfiguration>) {
            val isPlaying = configs.any {
                it.playerState == AudioPlaybackConfiguration.PLAYER_STATE_STARTED
            }
            dlog(TAG, "onPlaybackConfigChanged: isPlaying=$isPlaying")
            if (isPlaying)
                setCurrentProfile()
        }
    }

    // Restore current profile on audio device change
    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<AudioDeviceInfo>) {
            dlog(TAG, "onAudioDevicesAdded")
            setCurrentProfile()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<AudioDeviceInfo>) {
            dlog(TAG, "onAudioDevicesRemoved")
            setCurrentProfile()
        }
    }

    private var registerCallbacks = false
        set(value) {
            if (field == value) return
            field = value
            dlog(TAG, "setRegisterCallbacks($value)")
            if (value) {
                audioManager!!.registerAudioPlaybackCallback(playbackCallback, handler)
                audioManager.registerAudioDeviceCallback(audioDeviceCallback, handler)
            } else {
                audioManager!!.unregisterAudioPlaybackCallback(playbackCallback)
                audioManager.unregisterAudioDeviceCallback(audioDeviceCallback)
            }
        }

    var dsOn: Boolean
        get() =
            dolbyEffect.dsOn.also {
                dlog(TAG, "getDsOn: $it")
            }
        set(value) {
            dlog(TAG, "setDsOn: $value")
            checkEffect()
            dolbyEffect.dsOn = value
            registerCallbacks = value
            if (value)
                setCurrentProfile()
        }

    var profile: Int
        get() =
            dolbyEffect.profile.also {
                dlog(TAG, "getProfile: $it")
            }
        set(value) {
            dlog(TAG, "setProfile: $value")
            checkEffect()
            dolbyEffect.profile = value
        }

    init {
        dlog(TAG, "initialized")
    }

    private fun profilePrefs(profile: Int = this.profile) =
        context.getSharedPreferences("profile_$profile", Context.MODE_PRIVATE)

    fun onBootCompleted() {
        dlog(TAG, "onBootCompleted")

        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        dsOn = prefs.getBoolean(DolbyConstants.PREF_ENABLE, true)

        context.resources.getStringArray(R.array.dolby_profile_values)
            .map { it.toInt() }
            .forEach { profile ->
                dolbyEffect.resetProfileSpecificSettings(profile)
                restoreSettings(profile)
            }

        setCurrentProfile()
    }

    private fun restoreSettings(profile: Int) {
        dlog(TAG, "restoreSettings(profile=$profile)")
        val prefs = profilePrefs(profile)
        setPreset(
            prefs.getString(DolbyConstants.PREF_PRESET, getPreset(profile))!!,
            profile
        )
        setIeqPreset(
            prefs.getString(
                DolbyConstants.PREF_IEQ,
                getIeqPreset(profile).toString()
            )!!.toInt(),
            profile
        )
        setHeadphoneVirtEnabled(
            prefs.getBoolean(DolbyConstants.PREF_HP_VIRTUALIZER, getHeadphoneVirtEnabled(profile)),
            profile
        )
        setStereoWideningAmount(
            prefs.getString(
                DolbyConstants.PREF_STEREO,
                getStereoWideningAmount(profile).toString()
            )!!.toInt(),
            profile
        )
        setDialogueEnhancerAmount(
            prefs.getString(
                DolbyConstants.PREF_DIALOGUE,
                getDialogueEnhancerAmount(profile).toString()
            )!!.toInt(),
            profile
        )
        setBassEnhancerEnabled(
            prefs.getBoolean(DolbyConstants.PREF_BASS, getBassEnhancerEnabled(profile)),
            profile
        )
        setVolumeLevelerEnabled(
            prefs.getBoolean(DolbyConstants.PREF_VOLUME, getVolumeLevelerEnabled(profile)),
            profile
        )
    }

    private fun checkEffect() {
        if (!dolbyEffect.hasControl()) {
            Log.w(TAG, "lost control, recreating effect")
            dolbyEffect.release()
            dolbyEffect = DolbyAudioEffect(EFFECT_PRIORITY, audioSession = 0)
        }
    }

    private fun setCurrentProfile() {
        dlog(TAG, "setCurrentProfile")
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val saved = prefs.getString(DolbyConstants.PREF_PROFILE, "0") ?: "0"
        val validProfiles = context.resources.getStringArray(R.array.dolby_profile_values)
        val resolved = if (saved in validProfiles) saved else "0"
        if (resolved != saved) {
            prefs.edit().putString(DolbyConstants.PREF_PROFILE, resolved).apply()
        }
        profile = resolved.toInt()
    }

    fun setDsOnAndPersist(dsOn: Boolean) {
        this.dsOn = dsOn
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putBoolean(DolbyConstants.PREF_ENABLE, dsOn)
            .apply()
    }

    fun setProfileAndPersist(profile: Int) {
        this.profile = profile
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putString(DolbyConstants.PREF_PROFILE, profile.toString())
            .apply()
    }

    fun getProfileName(profileId: Int = dolbyEffect.profile): String? {
        val profileStr = profileId.toString()
        val profiles = context.resources.getStringArray(R.array.dolby_profile_values)
        val profileIndex = profiles.indexOf(profileStr)
        dlog(TAG, "getProfileName: profile=$profileStr index=$profileIndex")
        return if (profileIndex == -1) null else context.resources.getStringArray(
            R.array.dolby_profile_entries
        )[profileIndex]
    }

    fun resetProfileSpecificSettings() {
        dlog(TAG, "resetProfileSpecificSettings")
        checkEffect()
        dolbyEffect.resetProfileSpecificSettings()
        context.deleteSharedPreferences("profile_$profile")
    }

    fun getPreset(profile: Int = this.profile): String {
        profilePrefs(profile).getString(DolbyConstants.PREF_PRESET, null)?.let { saved ->
            if (saved.isNotEmpty()) return saved
        }
        val gains = dolbyEffect.getDapParameter(DsParam.GEQ_BAND_GAINS, profile)
        return gains.joinToString(separator = ",").also {
            dlog(TAG, "getPreset: $it")
        }
    }

    fun setPreset(value: String, profile: Int = this.profile) {
        dlog(TAG, "setPreset: $value")
        checkEffect()
        val gains = value.split(",")
            .map { it.toInt() }
            .toIntArray()
        val hasGains = gains.any { it != 0 }
        try {
            dolbyEffect.setDapParameter(DsParam.GEQ_ENABLE, hasGains, profile)
        } catch (e: Exception) {
            dlog(TAG, "setPreset GEQ_ENABLE failed: ${e.message}")
        }
        dolbyEffect.setDapParameter(DsParam.GEQ_BAND_GAINS, gains, profile)
        profilePrefs(profile).edit().putString(DolbyConstants.PREF_PRESET, value).apply()
    }

    fun getPresetName(): String {
        val currentGains = getPreset()
        val userPresets = context.getSharedPreferences("presets", Context.MODE_PRIVATE)
        userPresets.all.entries.firstOrNull { it.value.toString() == currentGains }?.let {
            return it.key
        }
        val presets = context.resources.getStringArray(R.array.dolby_preset_values)
        val presetIndex = presets.indexOf(currentGains)
        return if (presetIndex == -1) {
            context.getString(R.string.dolby_profile_custom)
        } else {
            context.resources.getStringArray(R.array.dolby_preset_entries)[presetIndex]
        }
    }

    fun getHeadphoneVirtEnabled(profile: Int = this.profile): Boolean {
        val prefs = profilePrefs(profile)
        if (prefs.contains(DolbyConstants.PREF_HP_VIRTUALIZER)) {
            return prefs.getBoolean(DolbyConstants.PREF_HP_VIRTUALIZER, false)
        }
        return dolbyEffect.getDapParameterBool(DsParam.HEADPHONE_VIRTUALIZER, profile)
    }

    fun setHeadphoneVirtEnabled(value: Boolean, profile: Int = this.profile) {
        checkEffect()
        dolbyEffect.setDapParameter(DsParam.HEADPHONE_VIRTUALIZER, value, profile)
        profilePrefs(profile).edit().putBoolean(DolbyConstants.PREF_HP_VIRTUALIZER, value).apply()
    }

    fun getBassEnhancerEnabled(profile: Int = this.profile): Boolean {
        val prefs = profilePrefs(profile)
        if (prefs.contains(DolbyConstants.PREF_BASS)) {
            return prefs.getBoolean(DolbyConstants.PREF_BASS, false)
        }
        return dolbyEffect.getDapParameterBool(DsParam.BASS_ENHANCER_ENABLE, profile)
    }

    fun setBassEnhancerEnabled(value: Boolean, profile: Int = this.profile) {
        checkEffect()
        dolbyEffect.setDapParameter(DsParam.BASS_ENHANCER_ENABLE, value, profile)
        profilePrefs(profile).edit().putBoolean(DolbyConstants.PREF_BASS, value).apply()
    }

    fun getVolumeLevelerEnabled(profile: Int = this.profile): Boolean {
        val prefs = profilePrefs(profile)
        if (prefs.contains(DolbyConstants.PREF_VOLUME)) {
            return prefs.getBoolean(DolbyConstants.PREF_VOLUME, false)
        }
        return dolbyEffect.getDapParameterBool(DsParam.VOLUME_LEVELER_ENABLE, profile)
    }

    fun setVolumeLevelerEnabled(value: Boolean, profile: Int = this.profile) {
        checkEffect()
        dolbyEffect.setDapParameter(DsParam.VOLUME_LEVELER_ENABLE, value, profile)
        try {
            dolbyEffect.setDapParameter(DsParam.VOLUME_LEVELER_AMOUNT, if (value) 4 else 0, profile)
        } catch (e: Exception) {
            dlog(TAG, "setVolumeLevelerAmount failed: ${e.message}")
        }
        profilePrefs(profile).edit().putBoolean(DolbyConstants.PREF_VOLUME, value).apply()
    }

    fun getStereoWideningAmount(profile: Int = this.profile): Int {
        val prefs = profilePrefs(profile)
        if (prefs.contains(DolbyConstants.PREF_STEREO)) {
            return prefs.getString(DolbyConstants.PREF_STEREO, "0")?.toIntOrNull() ?: 0
        }
        return dolbyEffect.getDapParameterInt(DsParam.STEREO_WIDENING_AMOUNT, profile)
    }

    fun setStereoWideningAmount(value: Int, profile: Int = this.profile) {
        checkEffect()
        dolbyEffect.setDapParameter(DsParam.STEREO_WIDENING_AMOUNT, value, profile)
        profilePrefs(profile).edit().putString(DolbyConstants.PREF_STEREO, value.toString()).apply()
    }

    fun getDialogueEnhancerAmount(profile: Int = this.profile): Int {
        val prefs = profilePrefs(profile)
        if (prefs.contains(DolbyConstants.PREF_DIALOGUE)) {
            return prefs.getString(DolbyConstants.PREF_DIALOGUE, "0")?.toIntOrNull() ?: 0
        }
        val enabled = dolbyEffect.getDapParameterBool(DsParam.DIALOGUE_ENHANCER_ENABLE, profile)
        return if (enabled) {
            dolbyEffect.getDapParameterInt(DsParam.DIALOGUE_ENHANCER_AMOUNT, profile)
        } else 0
    }

    fun setDialogueEnhancerAmount(value: Int, profile: Int = this.profile) {
        checkEffect()
        dolbyEffect.setDapParameter(DsParam.DIALOGUE_ENHANCER_ENABLE, value > 0, profile)
        dolbyEffect.setDapParameter(DsParam.DIALOGUE_ENHANCER_AMOUNT, value, profile)
        profilePrefs(profile).edit().putString(DolbyConstants.PREF_DIALOGUE, value.toString()).apply()
    }

    fun getIeqPreset(profile: Int = this.profile): Int {
        val prefs = profilePrefs(profile)
        if (prefs.contains(DolbyConstants.PREF_IEQ)) {
            return prefs.getString(DolbyConstants.PREF_IEQ, "0")?.toIntOrNull() ?: 0
        }
        return dolbyEffect.getDapParameterInt(DsParam.IEQ_PRESET, profile)
    }

    fun setIeqPreset(value: Int, profile: Int = this.profile) {
        checkEffect()
        dolbyEffect.setDapParameter(DsParam.IEQ_PRESET, value, profile)
        profilePrefs(profile).edit().putString(DolbyConstants.PREF_IEQ, value.toString()).apply()
    }

    companion object {
        private const val TAG = "DolbyController"
        private const val EFFECT_PRIORITY = 100

        @Volatile
        private var instance: DolbyController? = null

        fun getInstance(context: Context) =
            instance ?: synchronized(this) {
                instance ?: DolbyController(context.applicationContext).also { instance = it }
            }
    }
}
