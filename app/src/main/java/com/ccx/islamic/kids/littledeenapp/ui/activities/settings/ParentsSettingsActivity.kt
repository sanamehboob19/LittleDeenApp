package com.ccx.islamic.kids.littledeenapp.ui.activities.settings



import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import androidx.activity.OnBackPressedCallback
import com.bumptech.glide.Glide
import com.google.android.material.materialswitch.MaterialSwitch
import com.ccx.islamic.kids.littledeenapp.BuildConfig
import com.ccx.islamic.kids.littledeenapp.R
import com.ccx.islamic.kids.littledeenapp.data.ThemeManager
import com.ccx.islamic.kids.littledeenapp.databinding.ActivityParentsSettingsBinding
import com.ccx.islamic.kids.littledeenapp.extension.setOnSafeClickListener
import com.ccx.islamic.kids.littledeenapp.extension.showToast
import com.ccx.islamic.kids.littledeenapp.ui.activities.onboarding.ChildNameActivity
import com.ccx.islamic.kids.littledeenapp.ui.activities.onboarding.OnboardingActivity
import com.ccx.islamic.kids.littledeenapp.ui.activities.onboarding.ThemeSelectionActivity
import com.ccx.islamic.kids.littledeenapp.ui.base.BaseActivity
import com.ccx.islamic.kids.littledeenapp.ui.dialog.AboutLittleDeenDialogFragment
import com.ccx.islamic.kids.littledeenapp.ui.dialog.RateUsDialogFragment
import com.ccx.islamic.kids.littledeenapp.util.PreferenceHelper
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import com.ccx.islamic.kids.littledeenapp.ui.dialog.ReminderSetupDialogFragment
import com.ccx.islamic.kids.littledeenapp.util.AppConstants
import com.ccx.islamic.kids.littledeenapp.util.ReminderNotificationHelper




@AndroidEntryPoint
class ParentsSettingsActivity : BaseActivity<ActivityParentsSettingsBinding>(
    ActivityParentsSettingsBinding::inflate
) {

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    @Inject
    lateinit var themeManager: ThemeManager

    override fun setupViews() {
        trackSettingsVisit()
        applyActiveTheme()
        loadChildProfile()
        loadReminderSettings()
        setupClickListeners()
        setupBackPressHandling()
    }

    override fun onResume() {
        super.onResume()
        loadChildProfile()
        applyActiveTheme()
    }

    // 🎯 Track how many times settings are opened
    private fun trackSettingsVisit() {
        val currentVisits = preferenceHelper.getInt(AppConstants.KEY_SETTINGS_VISIT_COUNT, 0)
        preferenceHelper.putInt(AppConstants.KEY_SETTINGS_VISIT_COUNT, currentVisits + 1)
    }

    private fun applyActiveTheme() {
        val theme = themeManager.getSelectedTheme()
        binding.tvHeaderTitle.setTextColor(theme.primaryColor)
        binding.cardProfileAvatar.strokeColor = theme.primaryColor
        binding.tvReminderTime.setTextColor(theme.primaryColor)

        styleIosSwitch(binding.switchReminder, theme.primaryColor)
    }

    private fun loadChildProfile() {
        val childName = preferenceHelper.childName
        val ageGroup = preferenceHelper.childAgeGroup
        binding.tvProfileName.text = "$childName ($ageGroup)"

        val customUri = preferenceHelper.customAvatarUri
        val defaultAvatarRes = preferenceHelper.childAvatarRes.let {
            if (it != 0) it else R.drawable.avatar_boy_1
        }

        val imageSource: Any = if (!customUri.isNullOrEmpty()) {
            Uri.parse(customUri)
        } else {
            defaultAvatarRes
        }

        Glide.with(this)
            .load(imageSource)
            .circleCrop()
            .placeholder(R.drawable.avatar_boy_1)
            .into(binding.ivChildAvatar)

        binding.tvAppVersion.text = "v${BuildConfig.VERSION_NAME}"
    }

    private fun loadReminderSettings() {
        val isEnabled = preferenceHelper.getBoolean(
            AppConstants.KEY_DAILY_REMINDER_ENABLED,
            true
        )
        val savedTime = preferenceHelper.getString(
            AppConstants.KEY_DAILY_REMINDER_TIME,
            "05:00 PM"
        )
        val leadMinutes = preferenceHelper.getInt(
            AppConstants.KEY_REMINDER_LEAD_TIME,
            AppConstants.DEFAULT_REMINDER_LEAD_MINUTES
        )

        binding.switchReminder.isChecked = isEnabled

        binding.tvReminderTime.text = if (leadMinutes > 0) {
            "Daily at $savedTime (${leadMinutes}m early reminder)"
        } else {
            "Daily at $savedTime (Tap to change)"
        }
    }

    private fun setupClickListeners() {
        // Back Button
        binding.btnBack.setOnSafeClickListener {
            handleExitFlow()
        }

        // Daily Reminder Dialog Trigger
        binding.tvReminderTime.setOnSafeClickListener {
            showReminderSetupDialog()
        }

        // Daily Reminder Switch Toggle
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, isChecked)

            if (isChecked) {
                val hour = preferenceHelper.getInt(
                    AppConstants.KEY_REMINDER_HOUR,
                    AppConstants.DEFAULT_REMINDER_HOUR
                )
                val minute = preferenceHelper.getInt(
                    AppConstants.KEY_REMINDER_MINUTE,
                    AppConstants.DEFAULT_REMINDER_MINUTE
                )
                val lead = preferenceHelper.getInt(
                    AppConstants.KEY_REMINDER_LEAD_TIME,
                    AppConstants.DEFAULT_REMINDER_LEAD_MINUTES
                )

                ReminderNotificationHelper.scheduleDailyReminders(this, hour, minute, lead)
                showToast("Daily playtime reminder activated ⏰")
            } else {
                ReminderNotificationHelper.cancelAllReminders(this)
                showToast("Daily reminders turned off")
            }
        }

        // Edit Child Profile
        binding.cardChildProfile.setOnSafeClickListener {
            startActivity(Intent(this, ChildNameActivity::class.java))
        }

        // Theme Selection
        binding.itemTheme.setOnSafeClickListener {
            startActivity(Intent(this, ThemeSelectionActivity::class.java))
        }

        // Audio Preferences
        binding.itemAudioPrefs.setOnSafeClickListener {
            startActivity(Intent(this, AudioPreferencesActivity::class.java))
        }

        // App Guide / Walkthrough Tutorial
        binding.itemAppTutorial.setOnSafeClickListener {
            startActivity(Intent(this, OnboardingActivity::class.java))
        }

        // Share App
        binding.itemShare.setOnSafeClickListener {
            val appName = getString(R.string.app_name)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "$appName - A safe, halal, and beautiful Islamic learning app for kids! Download today: https://play.google.com/store/apps/details?id=$packageName"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share $appName"))
        }

        // Rate App Button Click
        binding.itemRate.setOnSafeClickListener {
            val rateDialog = RateUsDialogFragment.newInstance(isFromSettings = true)
            rateDialog.show(supportFragmentManager, RateUsDialogFragment.TAG)
        }

        // Family Privacy Policy
        binding.itemPrivacy.setOnSafeClickListener {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(AppConstants.PRIVACY_POLICY_URL)
            )
            try {
                startActivity(browserIntent)
            } catch (e: Exception) {
                showToast("Cannot open web browser")
            }
        }

        // About App Dialog
        binding.itemAbout.setOnSafeClickListener {
            val dialog = AboutLittleDeenDialogFragment.newInstance()
            dialog.show(supportFragmentManager, AboutLittleDeenDialogFragment.TAG)
        }
    }

    // 🎯 Intercept Android System Back Button & Toolbar Back Button
    private fun setupBackPressHandling() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
             override fun handleOnBackPressed() {
                handleExitFlow()
            }
        })
    }

    // 🎯 Logic to conditionally show Rate Us on exit
    private fun handleExitFlow() {
        val visitCount = preferenceHelper.getInt(AppConstants.KEY_SETTINGS_VISIT_COUNT, 0)
        val hasRated = preferenceHelper.getBoolean(AppConstants.KEY_HAS_RATED_APP, false)

        // Show rate us dialog on every 2nd visit if they haven't rated yet
        if (!hasRated && visitCount % 2 == 0) {
            val rateDialog = RateUsDialogFragment.newInstance()
            rateDialog.show(supportFragmentManager, RateUsDialogFragment.TAG)

            // Mark as prompted so it doesn't loop continuously
            preferenceHelper.putBoolean(AppConstants.KEY_HAS_RATED_APP, true)
        } else {
            finish()
        }
    }

    private fun showRateUsDialog() {
        val rateDialog = RateUsDialogFragment.newInstance()
        rateDialog.show(supportFragmentManager, RateUsDialogFragment.TAG)
    }

    private fun showReminderSetupDialog() {
        val dialog = ReminderSetupDialogFragment.newInstance {
            loadReminderSettings()
        }
        dialog.show(supportFragmentManager, ReminderSetupDialogFragment.TAG)
    }

    private fun styleIosSwitch(switchView: MaterialSwitch, activeColor: Int) {
        val trackColors = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf(-android.R.attr.state_checked)),
            intArrayOf(activeColor, Color.parseColor("#E0E0E0"))
        )
        val thumbColors = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf(-android.R.attr.state_checked)),
            intArrayOf(Color.WHITE, Color.WHITE)
        )
        switchView.trackTintList = trackColors
        switchView.thumbTintList = thumbColors
    }
}

