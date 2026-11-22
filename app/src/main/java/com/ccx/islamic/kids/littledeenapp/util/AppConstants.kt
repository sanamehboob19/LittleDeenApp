package com.ccx.islamic.kids.littledeenapp.util



object AppConstants {

    // Preferences & DataStore keys
    // Policy URL
    const val PRIVACY_POLICY_URL = "https://sites.google.com/view/deentube-kids-privacy"
    // Developer Support Email
    const val DEVELOPER_SUPPORT_EMAIL = "circleup0719@gmail.com"
    const val PREFS_NAME = "little_deen_preferences"
    const val KEY_IS_FIRST_LAUNCH = "key_is_first_launch"
    const val KEY_CHILD_AVATAR_RES = "key_child_avatar_res"
    const val DEFAULT_CHILD_NAME = "Little Kid"

    const val KEY_CHILD_NAME = "key_child_name"
    const val KEY_CHILD_AGE_GROUP = "key_child_age_group"
    const val KEY_TTS_ENABLED = "key_tts_enabled"
    const val KEY_SOUND_FX_ENABLED = "key_sound_fx_enabled"

    // Animation & Splash Timings (Milliseconds)
    const val CLICK_DEBOUNCE_MS = 600L
    const val LOADING_PHRASE_INTERVAL_MS = 2800L
    const val CELEBRATION_DELAY_MS = 1800L

    // Age Groups
    const val AGE_GROUP_2_TO_5 = "2-5 Years"
    const val AGE_GROUP_6_TO_8 = "6-8 Years"
    const val AGE_GROUP_9_TO_12 = "9-12 Years"


    const val KEY_BG_MUSIC_ENABLED = "key_bg_music_enabled"
    const val KEY_TTS_SPEECH_RATE = "key_tts_speech_rate"
    const val KEY_TTS_PITCH = "key_tts_pitch"
    const val KEY_APP_VOLUME = "key_app_volume"



    // 🎯 Daily Playtime Reminder Keys & Defaults
    const val KEY_CUSTOM_REMINDER_SET = "key_custom_reminder_set"
    const val KEY_DAILY_REMINDER_TIME = "key_daily_reminder_time"
    const val KEY_REMINDER_HOUR = "key_reminder_hour"
    const val KEY_REMINDER_MINUTE = "key_reminder_minute"
    const val KEY_REMINDER_LEAD_TIME = "key_reminder_lead_time"
    const val KEY_DAILY_REMINDER_ENABLED = "key_daily_reminder_enabled"

    const val DEFAULT_REMINDER_LEAD_MINUTES = 15
    const val DEFAULT_REMINDER_HOUR = 17 // 5:00 PM
    const val DEFAULT_REMINDER_MINUTE = 0

    // Rate Us Tracking Keys
    const val KEY_SETTINGS_VISIT_COUNT = "key_settings_visit_count"
    const val KEY_HAS_RATED_APP = "key_has_rated_app"

    const val KEY_APP_EXIT_COUNT = "key_app_exit_count"
    const val NOTIF_EXIT_REMINDER_ID = 1004


}