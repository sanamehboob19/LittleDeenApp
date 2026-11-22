package com.ccx.islamic.kids.littledeenapp.ui.dialog


import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.ccx.islamic.kids.littledeenapp.data.ThemeManager
import com.ccx.islamic.kids.littledeenapp.databinding.DialogDailyReminderSetupBinding
import com.ccx.islamic.kids.littledeenapp.extension.setOnSafeClickListener
import com.ccx.islamic.kids.littledeenapp.util.PreferenceHelper
import com.ccx.islamic.kids.littledeenapp.util.ReminderNotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import android.content.res.ColorStateList
import com.ccx.islamic.kids.littledeenapp.util.AppConstants

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat




@AndroidEntryPoint
class ReminderSetupDialogFragment : DialogFragment() {

    private var _binding: DialogDailyReminderSetupBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    @Inject
    lateinit var themeManager: ThemeManager

    var onSavedCallback: (() -> Unit)? = null

    private var selectedHour = AppConstants.DEFAULT_REMINDER_HOUR
    private var selectedMinute = AppConstants.DEFAULT_REMINDER_MINUTE

    // Permission launcher for Android 13+ notifications
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            binding.switchDialogNotification.isChecked = true
            preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, true)
            Toast.makeText(requireContext(), "Notifications enabled! 🔔", Toast.LENGTH_SHORT).show()
        } else {
            binding.switchDialogNotification.isChecked = false
            preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, false)
            Toast.makeText(requireContext(), "Permission denied. Redirecting to settings...", Toast.LENGTH_SHORT).show()
            openAppSettings()
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogDailyReminderSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyTheme()
        loadCurrentSettings()
        setupListeners()
        updateNextNotificationPreview()
    }

    private fun applyTheme() {
        val theme = themeManager.getSelectedTheme()
        binding.tvDisplayTime.setTextColor(theme.primaryColor)
        binding.btnSaveReminder.backgroundTintList = ColorStateList.valueOf(theme.primaryColor)

        // Tint switch thumb/track
        val trackColors = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf(-android.R.attr.state_checked)),
            intArrayOf(theme.primaryColor, Color.parseColor("#E0E0E0"))
        )
        binding.switchDialogNotification.trackTintList = trackColors
    }

    private fun loadCurrentSettings() {
        val isEnabled = preferenceHelper.getBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, true)
        val hasSystemPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        binding.switchDialogNotification.isChecked = isEnabled && hasSystemPermission

        val savedTimeStr = preferenceHelper.getString(AppConstants.KEY_DAILY_REMINDER_TIME, "05:00 PM")
        binding.tvDisplayTime.text = savedTimeStr

        selectedHour = preferenceHelper.getInt(AppConstants.KEY_REMINDER_HOUR, AppConstants.DEFAULT_REMINDER_HOUR)
        selectedMinute = preferenceHelper.getInt(AppConstants.KEY_REMINDER_MINUTE, AppConstants.DEFAULT_REMINDER_MINUTE)

        val lead = preferenceHelper.getInt(AppConstants.KEY_REMINDER_LEAD_TIME, AppConstants.DEFAULT_REMINDER_LEAD_MINUTES)
        when (lead) {
            0 -> binding.rbExactOnly.isChecked = true
            5 -> binding.rb5Mins.isChecked = true
            else -> binding.rb15Mins.isChecked = true
        }
    }

    private fun setupListeners() {
        // Master Notification Switch Toggle
        binding.switchDialogNotification.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        return@setOnCheckedChangeListener
                    }
                }
                preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, true)
            } else {
                preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, false)
                ReminderNotificationHelper.cancelAllReminders(requireContext())
            }
        }

        // Change Time via Clock Picker
        binding.cardPickTime.setOnSafeClickListener {
            TimePickerDialog(requireContext(), { _, hour, minute ->
                selectedHour = hour
                selectedMinute = minute

                val isPm = hour >= 12
                val formattedHour = if (hour % 12 == 0) 12 else hour % 12
                val formatted = String.format(Locale.US, "%02d:%02d %s", formattedHour, minute, if (isPm) "PM" else "AM")

                binding.tvDisplayTime.text = formatted
                updateNextNotificationPreview()
            }, selectedHour, selectedMinute, false).show()
        }

        // Radio group changes update preview
        binding.rgLeadTime.setOnCheckedChangeListener { _, _ ->
            updateNextNotificationPreview()
        }

        // Save Button
        binding.btnSaveReminder.setOnSafeClickListener {
            val lead = when {
                binding.rbExactOnly.isChecked -> 0
                binding.rb5Mins.isChecked -> 5
                else -> 15
            }

            val timeStr = binding.tvDisplayTime.text.toString()

            preferenceHelper.putString(AppConstants.KEY_DAILY_REMINDER_TIME, timeStr)
            preferenceHelper.putInt(AppConstants.KEY_REMINDER_HOUR, selectedHour)
            preferenceHelper.putInt(AppConstants.KEY_REMINDER_MINUTE, selectedMinute)
            preferenceHelper.putInt(AppConstants.KEY_REMINDER_LEAD_TIME, lead)
            preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, binding.switchDialogNotification.isChecked)
            preferenceHelper.putBoolean(AppConstants.KEY_CUSTOM_REMINDER_SET, true)

            if (binding.switchDialogNotification.isChecked) {
                ReminderNotificationHelper.scheduleDailyReminders(requireContext(), selectedHour, selectedMinute, lead)
                Toast.makeText(requireContext(), "Daily routine set for $timeStr! ⏰", Toast.LENGTH_SHORT).show()
            } else {
                ReminderNotificationHelper.cancelAllReminders(requireContext())
                Toast.makeText(requireContext(), "Notifications are turned off", Toast.LENGTH_SHORT).show()
            }

            dismiss()
            onSavedCallback?.invoke()
        }
    }

    private fun updateNextNotificationPreview() {
        val lead = when {
            binding.rbExactOnly.isChecked -> 0
            binding.rb5Mins.isChecked -> 5
            else -> 15
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            add(Calendar.MINUTE, -lead)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val sdf = SimpleDateFormat("EEE, hh:mm a", Locale.US)
        val nextTimeFormatted = sdf.format(cal.time)

        binding.tvNextNotificationPreview.text = if (lead > 0) {
            "Next early reminder will fire on: $nextTimeFormatted"
        } else {
            "Next exact reminder will fire on: $nextTimeFormatted"
        }
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", requireContext().packageName, null)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ReminderSetupDialog"
        fun newInstance(onSaved: () -> Unit) = ReminderSetupDialogFragment().apply {
            this.onSavedCallback = onSaved
        }
    }
}