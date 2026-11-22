package com.ccx.islamic.kids.littledeenapp.util


import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ccx.islamic.kids.littledeenapp.R
import com.ccx.islamic.kids.littledeenapp.ui.activities.main.MainActivity
import com.ccx.islamic.kids.littledeenapp.ui.activities.splash.SplashActivity
import java.util.Calendar

object ReminderNotificationHelper {

    const val CHANNEL_ID = "channel_little_deen_daily_routine"
    private const val KEY_WELCOME_NOTIF_SHOWN = "key_welcome_notif_shown"
    const val NOTIF_WELCOME_ID = 1003
    const val NOTIF_EARLY_ID = 1001
    const val NOTIF_EXACT_ID = 1002

    // 🌟 50+ Unique, Engaging, Islamic & Playtime Notifications
    private val notificationMessages = listOf(
        Pair("Time for Little Deen! 🕌", "Let's learn a beautiful new Dua and explore halal cartoons today!"),
        Pair("Your Islamic Garden Awaits! 🌿", "Come listen to an inspiring Prophet story before bedtime!"),
        Pair("Bismillah! Ready to Play? 🎨", "Pick up your magic brush in Drawing Pad and create glowing art!"),
        Pair("Can you trace this number? 🔢", "123 and ABC Tracing games are waiting for you, little champion!"),
        Pair("Daily Sunnah Habit ⭐", "Remember to say Bismillah before you start your playtime!"),
        Pair("A Surprise Story is Ready! 📚", "Discover the story of The Honest Merchant today!"),
        Pair("Time to Recite! 📖", "Practice Surah Al-Fatiha with sweet authentic recitation!"),
        Pair("6 Kalimas Challenge! 📜", "Can you recite the First Kalima today? Let's check!"),
        Pair("Pixel Art Adventure 👾", "Color by numbers and reveal the hidden cute mystery animals!"),
        Pair("Kindness is a Charity 💖", "Learn how small smiles make Allah happy in today's story!"),
        Pair("Alhamdulillah for Everything! 🤲", "Let's thank Allah for our family, blessings, and fun playtime!"),
        Pair("Time to Glow! 🌟", "Neon Pad is ready for your glowing laser drawings!"),
        Pair("Parent & Child Time 🤝", "Spend 15 minutes of safe, educational screen time together!"),
        Pair("Learn a New Shape! 🔺", "Circles, Stars, and Crescents are waiting for you to trace!"),
        Pair("Bedtime Dua Reminder 🌙", "Learn the soothing sleeping dua to keep bad dreams away!"),
        Pair("The Best Manners 🌸", "Discover the boy with beautiful manners in today's moral lesson!"),
        Pair("Arabic Pronunciation Practice 🎙️", "Practice saying SubhanAllah, Alhamdulillah, and Allahu Akbar!"),
        Pair("Ready for Takeoff, Explorer? 🚀", "Halal cartoons and safe adventures are waiting in your garden!"),
        Pair("Patience brings Sweet Rewards 🍯", "Listen to the Patient Little Gardener story today!"),
        Pair("A Gift for Your Heart 💝", "Replace mindless scrolling with meaningful learning routines!"),
        Pair("Let's Color Today! 🖍️", "Bring bright colors to fruits, birds, and fun Islamic illustrations!"),
        Pair("Trust in Allah (Tawakkul) 🛡️", "Read how Maryam overcame her fears on her first school trip!"),
        Pair("Protecting Surahs for Kids 📖", "Listen to Surah Al-Falaq and Surah An-Nas together!"),
        Pair("Sharing is Caring 🥪", "Remember Zayd's lunchbox story? Sharing brings barakah!"),
        Pair("Forgiveness is Strength 🌼", "Learn how forgiving your brother makes your heart light!"),
        Pair("Have you thanked your Parents? 👨‍👩‍👧", "Bring a glass of water to your mom like Layla did today!"),
        Pair("Mystery Cartoons Ready! 🎬", "Watch safe halal videos curated just for your age group!"),
        Pair("Let's Count in Arabic & English! 🔢", "Trace number 5 and number 10 on your stage!"),
        Pair("The Truthful Merchant 🛍️", "Honesty is the most precious treasure in the world!"),
        Pair("Help a Friend Today! 🤝", "Discover how Omar helped his classmate become confident!"),
        Pair("Shukr Challenge 🐦", "Even the tiny sparrow chirps Alhamdulillah in the cold winter!"),
        Pair("Draw a Mosque Today! 🕌", "Use the line and curve tools in Draw Pad to build a castle!"),
        Pair("Morning Dua Review ☀️", "Start your evening with peaceful remembrances of Allah!"),
        Pair("Your Digital Garden is Blooming 🌺", "Come water your learning seeds in Little Deen!"),
        Pair("Golden Words of Islam ✨", "Do you know what Kalima Shahadah means? Let's learn!"),
        Pair("Finger Gymnastics 🖐️", "Practice fine motor skills with fun trace-and-connect games!"),
        Pair("Who made the Stars? ⭐", "Allah created the moon, stars, and everything beautiful!"),
        Pair("Halal Screen Time Starts Now! 🎮", "Safe, ad-free games designed for pure hearts!"),
        Pair("The Generous Sparrow 🪶", "Discover how Allah provides for every creature on Earth!"),
        Pair("Be the Champion of Good Deeds! 🏆", "Complete your daily story mission before bedtime!"),
        Pair("A Special Quran Tale 📖", "Listen to Prophet Yunus (A.S.) and the friendly whale!"),
        Pair("Glow in the Dark! 🌟", "Neon laser lines look magical on the black canvas!"),
        Pair("Peaceful Mind, Happy Child 🕊️", "15 minutes of safe Islamic learning keeps hearts calm!"),
        Pair("Explore by Topics 🌈", "Check out new cartoon categories added to your hub!"),
        Pair("Recite with Tajweed 🎧", "Listen to Mishary Alafasy recite Surah Al-Ikhlas!"),
        Pair("Tap to Listen! 🔊", "Tap each Dua to hear authentic Arabic and English translations!"),
        Pair("The Golden Rule 🌟", "Treat others the way you want to be treated!"),
        Pair("Sunnah Habits Checklist 📝", "Did you smile at someone today? A smile is charity!"),
        Pair("Time to Shine! 💫", "Your learning adventure continues in Little Deen!"),
        Pair("Assalamu Alaikum, Explorer! 👋", "Your Islamic garden missed you! Come say Bismillah!")
    )

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Halal Playtime & Learning Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminds parents and children of daily halal learning and screen time routines."
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showRandomNotification(context: Context, isEarlyReminder: Boolean) {
        createNotificationChannel(context)

        val pair = notificationMessages.random()
        val title = if (isEarlyReminder) "⏰ 15 Mins Left: ${pair.first}" else pair.first
        val body = if (isEarlyReminder) "Get ready! Little explorer's halal learning time starts in 15 minutes! 🚀" else pair.second

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            if (isEarlyReminder) NOTIF_EARLY_ID else NOTIF_EXACT_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_icon_small)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(if (isEarlyReminder) NOTIF_EARLY_ID else NOTIF_EXACT_ID, notification)
    }

    /**
     * Schedules the two daily alarms (Early reminder + Exact playtime reminder).
     */
    fun scheduleDailyReminders(
        context: Context,
        hour: Int,
        minute: Int,
        earlyMinutesBefore: Int = 15
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 1. Schedule Exact Time Reminder
        scheduleSingleAlarm(context, alarmManager, hour, minute, NOTIF_EXACT_ID, isEarly = false)

        // 2. Schedule Early Reminder (if earlyMinutesBefore > 0)
        if (earlyMinutesBefore > 0) {
            val earlyCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                add(Calendar.MINUTE, -earlyMinutesBefore)
            }
            scheduleSingleAlarm(
                context,
                alarmManager,
                earlyCal.get(Calendar.HOUR_OF_DAY),
                earlyCal.get(Calendar.MINUTE),
                NOTIF_EARLY_ID,
                isEarly = true
            )
        }
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        hour: Int,
        minute: Int,
        requestCode: Int,
        isEarly: Boolean
    ) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1) // Schedule for tomorrow if time already passed today
            }
        }

        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(ReminderBroadcastReceiver.EXTRA_IS_EARLY, isEarly)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun cancelAllReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)

        val p1 = PendingIntent.getBroadcast(context, NOTIF_EARLY_ID, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val p2 = PendingIntent.getBroadcast(context, NOTIF_EXACT_ID, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        alarmManager.cancel(p1)
        alarmManager.cancel(p2)
    }


    fun showWelcomeNotificationIfFirstTime(context: Context, preferenceHelper: PreferenceHelper) {
        // Only show once ever!
        val hasShown = preferenceHelper.getBoolean(KEY_WELCOME_NOTIF_SHOWN, false)
        if (hasShown) return

        createNotificationChannel(context)

        val appName = context.getString(R.string.app_name)
        val title = "Assalamu Alaikum! Welcome to $appName 🌙"
        val body = "Your safe Islamic garden is ready! Explore fun stories, duas, and creative art every day."

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIF_WELCOME_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_icon_small)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIF_WELCOME_ID, notification)

        // Mark as shown so it never fires again
        preferenceHelper.putBoolean(KEY_WELCOME_NOTIF_SHOWN, true)
    }



}