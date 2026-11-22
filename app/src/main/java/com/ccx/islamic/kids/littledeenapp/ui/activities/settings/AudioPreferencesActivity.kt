package com.ccx.islamic.kids.littledeenapp.ui.activities.settings


import android.content.Intent
import com.ccx.islamic.kids.littledeenapp.R
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.SeekBar
import com.ccx.islamic.kids.littledeenapp.data.ThemeManager
import com.ccx.islamic.kids.littledeenapp.util.AppConstants
import com.ccx.islamic.kids.littledeenapp.util.VoiceAssistant
import com.ccx.islamic.kids.littledeenapp.extension.setOnSafeClickListener
import com.ccx.islamic.kids.littledeenapp.databinding.ActivityAudioPreferencesBinding
import com.ccx.islamic.kids.littledeenapp.extension.showToast
import com.ccx.islamic.kids.littledeenapp.ui.activities.main.MainActivity
import com.ccx.islamic.kids.littledeenapp.ui.base.BaseActivity
import com.ccx.islamic.kids.littledeenapp.util.MusicManager
import com.ccx.islamic.kids.littledeenapp.util.PreferenceHelper
import com.google.android.material.materialswitch.MaterialSwitch
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


import com.ccx.islamic.kids.littledeenapp.ui.dialog.FullScreenLoadingDialogFragment


@AndroidEntryPoint
class AudioPreferencesActivity : BaseActivity<ActivityAudioPreferencesBinding>(
    ActivityAudioPreferencesBinding::inflate
) {

    @Inject
    lateinit var voiceAssistant: VoiceAssistant
    @Inject
    lateinit var musicManager: MusicManager

    @Inject
    lateinit var themeManager: ThemeManager

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    override fun setupViews() {
        applyActiveThemeStyling()
        loadSavedSettings()
        setupListeners()

        // 🎯 If editing from settings, update button text
        if (!preferenceHelper.isFirstLaunch) {
            binding.btnLetsExplore.text = "Save Audio Settings"
        }
    }

    override fun onResume() {
        super.onResume()
        if (preferenceHelper.isTtsEnabled) {
            voiceAssistant.speak(getString(R.string.tts_audio_prefs_intro))
        }
    }

    private fun applyActiveThemeStyling() {
        val theme = themeManager.getSelectedTheme()
        val primaryColor = theme.primaryColor
        val lightColor = theme.lightColor

        binding.tvTitle.setTextColor(primaryColor)
        binding.btnLetsExplore.backgroundTintList = ColorStateList.valueOf(primaryColor)

        binding.btnTestVoice.setTextColor(primaryColor)
        binding.btnTestVoice.strokeColor = ColorStateList.valueOf(primaryColor)
        binding.btnTestVoice.backgroundTintList = ColorStateList.valueOf(lightColor)

        val primaryTint = ColorStateList.valueOf(primaryColor)
        binding.sbSpeed.progressTintList = primaryTint
        binding.sbSpeed.thumbTintList = primaryTint

        binding.sbPitch.progressTintList = primaryTint
        binding.sbPitch.thumbTintList = primaryTint

        binding.sbVolume.progressTintList = primaryTint
        binding.sbVolume.thumbTintList = primaryTint

        styleIosSwitch(binding.switchTts, primaryColor)
        styleIosSwitch(binding.switchBgMusic, primaryColor)
        styleIosSwitch(binding.switchSoundFx, primaryColor)
    }

    private fun styleIosSwitch(switchView: MaterialSwitch, activeColor: Int) {
        val trackColors = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                activeColor,
                Color.parseColor("#E0E0E0")
            )
        )

        val thumbColors = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                Color.WHITE,
                Color.WHITE
            )
        )

        switchView.trackTintList = trackColors
        switchView.thumbTintList = thumbColors
    }

    private fun loadSavedSettings() {
        binding.switchTts.isChecked = preferenceHelper.isTtsEnabled
        binding.switchBgMusic.isChecked = preferenceHelper.isBgMusicEnabled
        binding.switchSoundFx.isChecked = preferenceHelper.isSoundFxEnabled

        binding.sbSpeed.progress = preferenceHelper.ttsSpeechRate
        binding.sbPitch.progress = preferenceHelper.ttsPitch
        binding.sbVolume.progress = preferenceHelper.appVolume
    }

    private fun setupListeners() {
        binding.switchTts.setOnCheckedChangeListener { _, isChecked ->
            preferenceHelper.isTtsEnabled = isChecked
            if (!isChecked) voiceAssistant.stop()
        }

        binding.switchBgMusic.setOnCheckedChangeListener { _, isChecked ->
            musicManager.setMusicEnabled(isChecked)
        }

        binding.switchSoundFx.setOnCheckedChangeListener { _, isChecked ->
            preferenceHelper.isSoundFxEnabled = isChecked
        }

        binding.sbSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val rate = 0.5f + (progress / 100f)
                voiceAssistant.setSpeechRate(rate)
                preferenceHelper.ttsSpeechRate = progress
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        binding.sbPitch.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val pitch = 0.7f + (progress / 100f)
                voiceAssistant.setPitch(pitch)
                preferenceHelper.ttsPitch = progress
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        binding.sbVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                preferenceHelper.appVolume = progress
                musicManager.updateVolume(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        binding.btnTestVoice.setOnSafeClickListener {
            voiceAssistant.speak(getString(R.string.tts_sample_test))
        }

        // 🎯 Finish Onboarding & Let's Explore!
        binding.btnLetsExplore.setOnSafeClickListener {
            voiceAssistant.stop()

            if (preferenceHelper.isFirstLaunch) {
                // 1. Mark first launch as false so it never triggers setup again
                preferenceHelper.isFirstLaunch = false

                // 2. 🎯 SHOW FULL SCREEN LOADING DIALOG ON FIRST TIME SETUP ONLY
                val loadingDialog = FullScreenLoadingDialogFragment.newInstance()
                loadingDialog.show(supportFragmentManager, FullScreenLoadingDialogFragment.TAG)
            } else {
                showToast("Audio settings updated!")
                finish() // Returns straight back to Settings if edited from settings!
            }
        }
    }

    override fun onPause() {
        voiceAssistant.stop()
        super.onPause()
    }

    override fun onDestroy() {
        voiceAssistant.stop()
        super.onDestroy()
    }
}
