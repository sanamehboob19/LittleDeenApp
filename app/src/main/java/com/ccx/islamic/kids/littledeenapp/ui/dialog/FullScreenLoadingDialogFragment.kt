package com.ccx.islamic.kids.littledeenapp.ui.dialog


import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.lifecycle.lifecycleScope
import com.ccx.islamic.kids.littledeenapp.data.ThemeManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.ccx.islamic.kids.littledeenapp.databinding.ActivityFullScreenLoadingBinding
import com.ccx.islamic.kids.littledeenapp.repo.VideoRepository
import com.ccx.islamic.kids.littledeenapp.ui.activities.main.MainActivity
import com.ccx.islamic.kids.littledeenapp.ui.base.BaseDialogFragment
import com.ccx.islamic.kids.littledeenapp.util.VoiceAssistant
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

import com.ccx.islamic.kids.littledeenapp.util.AppConstants
import com.ccx.islamic.kids.littledeenapp.util.PreferenceHelper
import com.ccx.islamic.kids.littledeenapp.util.ReminderNotificationHelper
import kotlinx.coroutines.async
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.math.exp
import kotlin.math.max


@AndroidEntryPoint
class FullScreenLoadingDialogFragment :
    BaseDialogFragment<ActivityFullScreenLoadingBinding>(
        ActivityFullScreenLoadingBinding::inflate
    ) {

    @Inject lateinit var voiceAssistant: VoiceAssistant
    @Inject lateinit var themeManager: ThemeManager
    @Inject lateinit var preferenceHelper: PreferenceHelper
    @Inject lateinit var videoRepository: VideoRepository

    private var loadingJob: Job? = null
    private var lastSpokenMilestone = 0
    private var shownProgress = 0f

    override fun onStart() {
        super.onStart()

        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundDrawable(ColorDrawable(Color.parseColor("#E6F4EA")))
        }

        dialog?.setCancelable(false)
        dialog?.setCanceledOnTouchOutside(false)
    }

    override fun setupViews() {
        applyTheme()
        startFluidProgressAndSync()
    }

    private fun applyTheme() {
        val theme = themeManager.getSelectedTheme()

        binding.progressLoading.apply {
            progressTintList = ColorStateList.valueOf(theme.primaryColor)
            isIndeterminate = false
            max = 100
            progress = 0
        }
        binding.tvLoadingMessage.text = getProgressMessage(0)
    }

    // ------------------------------------------
    // MAIN FLOW
    // ------------------------------------------

    private fun startFluidProgressAndSync() {
        loadingJob?.cancel()
        lastSpokenMilestone = 0
        shownProgress = 0f

        loadingJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                renderProgress(0f)
                speakSafe(
                    "Assalamu Alaikum! Welcome to your Islamic garden. " +
                            "Please wait while we prepare everything for you."
                )

                val appContext = requireContext().applicationContext

                // Real work runs in parallel. It never blocks the progress bar.
                val work = async(Dispatchers.IO) {
                    // A slow or failed network must not block the app (local data is used)
                    try {
                        withTimeoutOrNull(SYNC_TIMEOUT_MS) {
                            videoRepository.searchVideos("").first()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w(TAG, "Video sync failed, continuing with local data", e)
                    }

                    try {
                        setupDefaultReminderIfUnset(appContext)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w(TAG, "Reminder setup failed", e)
                    }
                }

                val startTime = SystemClock.elapsedRealtime()

                while (!work.isCompleted) {
                    val elapsedSec = (SystemClock.elapsedRealtime() - startTime) / 1000f

                    // Fast at first, then slows down but never stops (max 95%)
                    val target = 95f * (1f - exp(-elapsedSec / 6f))
                    shownProgress = max(shownProgress, target)
                    renderProgress(shownProgress)
                    speakMilestones(shownProgress.toInt())

                    // Reassure the user if it is taking long
                    if (elapsedSec > SLOW_HINT_AFTER_SEC) {
                        binding.tvLoadingMessage.text =
                            "Still working, your internet seems slow... (${shownProgress.toInt()}%)"
                    }

                    // Never keep the user here forever
                    if (elapsedSec > HARD_TIMEOUT_SEC) break

                    delay(50)
                }

                if (!work.isCompleted) work.cancel()

                // Glide quickly to 100%
                finishProgressTo100()

                binding.tvLoadingMessage.text = getProgressMessage(100)
                speakSafe(
                    "Alhamdulillah! Everything is ready. " +
                            "Thanks for waiting. Let's explore together!"
                )

                YoYo.with(Techniques.Bounce)
                    .duration(800)
                    .playOn(binding.tvLoadingMessage)

                delay(AppConstants.CELEBRATION_DELAY_MS)

                openMain()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Loading failed", e)

                if (isAdded && view != null) {
                    binding.tvLoadingMessage.text = "Something went wrong. Please try again."

                    // Dialog was non-cancelable, so unlock it to avoid trapping the user
                    dialog?.setCancelable(true)
                    dialog?.setCanceledOnTouchOutside(true)

                    speakSafe("We could not finish preparing your garden. Please try again.")
                }
            }
        }
    }

    // ------------------------------------------
    // PROGRESS HELPERS
    // ------------------------------------------

    private suspend fun finishProgressTo100() {
        val from = shownProgress
        val steps = 20
        for (i in 1..steps) {
            shownProgress = from + (100f - from) * (i / steps.toFloat())
            renderProgress(shownProgress)
            delay(20)
        }
        shownProgress = 100f
        renderProgress(100f)
    }

    private fun renderProgress(value: Float) {
        if (view == null) return
        val p = value.toInt().coerceIn(0, 100)
        binding.progressLoading.progress = p

        // Don't overwrite the "slow internet" hint
        if (binding.tvLoadingMessage.text?.startsWith("Still working") != true) {
            binding.tvLoadingMessage.text = getProgressMessage(p)
        }
    }

    private fun getProgressMessage(progress: Int): String = when (progress) {
        in 0..20 -> "Planting seeds in your Islamic garden... ($progress%)"
        in 21..40 -> "Preparing safe Islamic videos... ($progress%)"
        in 41..60 -> "Organizing beautiful daily duas... ($progress%)"
        in 61..80 -> "Polishing art and tracing activities... ($progress%)"
        in 81..99 -> "Almost ready, little explorer! ($progress%)"
        else -> "Your Islamic garden is fully ready! (100%) 🎉"
    }

    // ------------------------------------------
    // VOICE HELPERS
    // ------------------------------------------

    // Voice lines are fired at milestones and never block the loading
    private fun speakMilestones(progress: Int) {
        val milestone = (progress / 20) * 20 // 0, 20, 40, 60, 80
        if (milestone > lastSpokenMilestone) {
            lastSpokenMilestone = milestone
            when (milestone) {
                20 -> speakSafe("Great! Your video library is being prepared.")
                40 -> speakSafe("Let's get your Islamic learning activities ready!")
                60 -> speakSafe("We are organizing beautiful daily duas for you.")
                80 -> speakSafe("Your creative activities are almost ready!")
            }
        }
    }

    private fun speakSafe(text: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withTimeoutOrNull(SPEAK_TIMEOUT_MS) { voiceAssistant.speak(text) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Voice failed", e)
            }
        }
    }

    // ------------------------------------------
    // OPEN MAIN ACTIVITY
    // ------------------------------------------

    private fun openMain() {
        if (!isAdded) return

        // Grab the activity BEFORE dismissing; requireActivity() throws afterwards
        val hostActivity = requireActivity()

        val intent = Intent(hostActivity, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        dismissAllowingStateLoss()
        hostActivity.startActivity(intent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            hostActivity.overrideActivityTransition(
                Activity.OVERRIDE_TRANSITION_OPEN,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
        } else {
            @Suppress("DEPRECATION")
            hostActivity.overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
        }
        hostActivity.finish()
    }

    // ------------------------------------------
    // DEFAULT REMINDER SETUP
    // ------------------------------------------

    private fun setupDefaultReminderIfUnset(context: Context) {
        val isCustomSet = preferenceHelper.getBoolean(
            AppConstants.KEY_CUSTOM_REMINDER_SET,
            false
        )
        if (isCustomSet) return

        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        val formattedHour = if (hour % 12 == 0) 12 else hour % 12
        val formattedTime = String.format(
            Locale.US,
            "%02d:%02d %s",
            formattedHour,
            minute,
            if (hour >= 12) "PM" else "AM"
        )

        preferenceHelper.putString(AppConstants.KEY_DAILY_REMINDER_TIME, formattedTime)
        preferenceHelper.putInt(AppConstants.KEY_REMINDER_HOUR, hour)
        preferenceHelper.putInt(AppConstants.KEY_REMINDER_MINUTE, minute)
        preferenceHelper.putInt(
            AppConstants.KEY_REMINDER_LEAD_TIME,
            AppConstants.DEFAULT_REMINDER_LEAD_MINUTES
        )
        preferenceHelper.putBoolean(AppConstants.KEY_DAILY_REMINDER_ENABLED, true)

        ReminderNotificationHelper.scheduleDailyReminders(
            context,
            hour,
            minute,
            AppConstants.DEFAULT_REMINDER_LEAD_MINUTES
        )
    }

    // ------------------------------------------
    // CLEANUP
    // ------------------------------------------

    override fun onDestroyView() {
        loadingJob?.cancel()
        loadingJob = null
        voiceAssistant.stop()
        super.onDestroyView()
    }

    companion object {
        const val TAG = "FullScreenLoadingDialog"

        private const val SYNC_TIMEOUT_MS = 8_000L   // max wait for the network sync
        private const val SPEAK_TIMEOUT_MS = 6_000L  // a voice line can never hang the UI
        private const val SLOW_HINT_AFTER_SEC = 8f   // show the "slow internet" message
        private const val HARD_TIMEOUT_SEC = 20f     // open the app anyway after this long

        fun newInstance() = FullScreenLoadingDialogFragment()
    }
}






