package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.data.local.ReminderConfigEntity
import java.util.Calendar

object ReminderScheduler {

    fun hasNotificationPermission(context: Context): Boolean {
        val channelEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!channelEnabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun syncReminders(context: Context, reminders: List<ReminderConfigEntity>) {
        ReminderReceiver.ensureChannel(context)
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        reminders.forEach { r ->
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(ReminderReceiver.EXTRA_ID, r.id)
                putExtra(ReminderReceiver.EXTRA_CODE, r.code)
                putExtra(ReminderReceiver.EXTRA_TITLE, "Mission 2027: ${r.labelHi}")
                putExtra(ReminderReceiver.EXTRA_BODY, bodyForCode(r.code))
            }
            val pi = PendingIntent.getBroadcast(
                context,
                r.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!r.enabled) {
                alarmMgr.cancel(pi)
            } else {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, r.hour)
                    set(Calendar.MINUTE, r.minute)
                    set(Calendar.SECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                alarmMgr.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pi
                )
            }
        }
    }

    fun sendTestNotification(context: Context) {
        ReminderReceiver.showNotification(
            context = context,
            notifId = 999,
            title = "MANEESH ARMY GD – MISSION 2027",
            body = "रिमाइंडर सिस्टम सक्रिय है। आज का फिजिकल और स्टडी मिशन जांचें!",
            code = "TEST"
        )
    }

    private fun bodyForCode(code: String): String = when (code) {
        "MORNING_CHECKIN" -> "नींद, शरीर की स्थिति और सुबह की उपलब्धता दर्ज करें।"
        "MORNING_PRACTICE" -> "वैकल्पिक हल्का सड़क अभ्यास (समय हो तभी करें)।"
        "EVENING_GROUND" -> "Chormara Ground (9 km साइकिल) के लिए निकलने का समय।"
        "STUDY_SESSION" -> "2 घंटे पढ़ाई सत्र: GK/GS प्राथमिकता + Spaced Revision।"
        "NIGHT_REPORT" -> "आज की वास्तविक प्रगति सेव करें और कल की योजना देखें।"
        else -> "आज का Mission देखें।"
    }
}
