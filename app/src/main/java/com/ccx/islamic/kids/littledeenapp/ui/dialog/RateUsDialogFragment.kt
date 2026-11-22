package com.ccx.islamic.kids.littledeenapp.ui.dialog


import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.ccx.islamic.kids.littledeenapp.data.ThemeManager
import com.ccx.islamic.kids.littledeenapp.databinding.DialogRateUsBinding
import com.ccx.islamic.kids.littledeenapp.extension.setOnSafeClickListener
import com.ccx.islamic.kids.littledeenapp.util.AppConstants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject





@AndroidEntryPoint
class RateUsDialogFragment : DialogFragment() {

    private var _binding: DialogRateUsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var themeManager: ThemeManager

    private var selectedRating: Int = 5
    private lateinit var starViews: List<TextView>

    // Flag to check if opened from Settings vs Exit Back-Press
    private var isFromSettings: Boolean = true

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isFromSettings = arguments?.getBoolean(ARG_IS_FROM_SETTINGS, true) ?: true
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogRateUsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyThemeStyling()
        setupStars()
        setupClickListeners()
        updateRatingUI(selectedRating)
    }

    private fun applyThemeStyling() {
        val theme = themeManager.getSelectedTheme()
        binding.tvRateTitle.setTextColor(theme.primaryColor)
        binding.btnSubmitRating.backgroundTintList = ColorStateList.valueOf(theme.primaryColor)
    }

    private fun setupStars() {
        starViews = listOf(
            binding.btnStar1,
            binding.btnStar2,
            binding.btnStar3,
            binding.btnStar4,
            binding.btnStar5
        )

        starViews.forEachIndexed { index, starView ->
            starView.setOnSafeClickListener {
                selectedRating = index + 1
                updateRatingUI(selectedRating)

                YoYo.with(Techniques.Bounce)
                    .duration(500)
                    .playOn(starView)
            }
        }
    }

    private fun updateRatingUI(rating: Int) {
        starViews.forEachIndexed { index, starView ->
            if (index < rating) {
                starView.text = "★"
                starView.setTextColor(Color.parseColor("#FFD600"))
            } else {
                starView.text = "☆"
                starView.setTextColor(Color.parseColor("#BDBDBD"))
            }
        }

        when (rating) {
            1 -> {
                binding.tvReactionText.text = "We want to do better! 🥺"
                binding.tvReactionText.setTextColor(Color.parseColor("#E53935"))
                binding.btnSubmitRating.text = if (isFromSettings) "Send Direct Feedback 💬" else "Rate on Google Play ⭐"
            }
            2 -> {
                binding.tvReactionText.text = "Tell us what to improve! 💬"
                binding.tvReactionText.setTextColor(Color.parseColor("#FB8C00"))
                binding.btnSubmitRating.text = if (isFromSettings) "Send Direct Feedback 💬" else "Rate on Google Play ⭐"
            }
            3 -> {
                binding.tvReactionText.text = "Good, but can be better! 🙂"
                binding.tvReactionText.setTextColor(Color.parseColor("#FDD835"))
                binding.btnSubmitRating.text = if (isFromSettings) "Send Feedback to Developer 💌" else "Rate on Google Play ⭐"
            }
            4 -> {
                binding.tvReactionText.text = "We're so glad you like it! 😊"
                binding.tvReactionText.setTextColor(Color.parseColor("#43A047"))
                binding.btnSubmitRating.text = "Rate on Google Play ⭐"
            }
            5 -> {
                binding.tvReactionText.text = "Alhamdulillah! You made our day! 🌟"
                binding.tvReactionText.setTextColor(Color.parseColor("#FF9800"))
                binding.btnSubmitRating.text = "Rate 5 Stars on Google Play ⭐"

                YoYo.with(Techniques.Pulse)
                    .duration(600)
                    .playOn(binding.flStarBadgeContainer)
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnMaybeLater.setOnSafeClickListener {
            dismiss()
        }

        binding.btnSubmitRating.setOnSafeClickListener {
            if (isFromSettings && selectedRating < 4) {
                // 💌 Only from Settings: 1-3 stars route to private email feedback
                sendPrivateFeedbackEmail()
            } else {
                // 🌟 From MainActivity exit or 4-5 stars: Always open Play Store
                openPlayStore()
            }
            dismiss()
        }
    }

    private fun openPlayStore() {
        val packageName = requireContext().packageName
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        } catch (e: Exception) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                )
            )
        }
    }

    private fun sendPrivateFeedbackEmail() {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${AppConstants.DEVELOPER_SUPPORT_EMAIL}")
            putExtra(Intent.EXTRA_SUBJECT, "Little Deen App Feedback ($selectedRating Stars)")
            putExtra(
                Intent.EXTRA_TEXT,
                "Hi Sana,\n\nI rated Little Deen $selectedRating stars. Here is what you can improve:\n\n"
            )
        }
        try {
            startActivity(Intent.createChooser(emailIntent, "Send Feedback"))
        } catch (_: Exception) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "RateUsDialogFragment"
        private const val ARG_IS_FROM_SETTINGS = "arg_is_from_settings"

        fun newInstance(isFromSettings: Boolean = true): RateUsDialogFragment {
            return RateUsDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_IS_FROM_SETTINGS, isFromSettings)
                }
            }
        }
    }
}