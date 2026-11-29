package dev.mindfuldays.app

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import java.util.Calendar

data class Reminder(val enabled: Boolean, val minute: Int)
class Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("daily", Context.MODE_PRIVATE)
    fun read(kind: Int) = Reminder(prefs.getBoolean("enabled$kind", false), prefs.getInt("minute$kind", if (kind == 0) 540 else 1080))
    fun save(kind: Int, value: Reminder) { prefs.edit().putBoolean("enabled$kind", value.enabled).putInt("minute$kind", value.minute).apply() }
}
class Reminders : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in setOf("dev.mindfuldays.REMIND", Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED)) return
        val kind = intent.getIntExtra("kind", -1)
        if (kind in 0..1 && Preferences(context).read(kind).enabled && allowed(context)) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val label = context.getString(if (kind == 0) R.string.att_rem else R.string.med_rem)
            val builder = if (Build.VERSION.SDK_INT >= 26) {
                manager.createNotificationChannel(NotificationChannel("practice", context.getString(R.string.reminders), NotificationManager.IMPORTANCE_DEFAULT))
                Notification.Builder(context, "practice")
            } else { @Suppress("DEPRECATION") Notification.Builder(context) }
            val open = Intent(context, MainActivity::class.java).putExtra("timer", kind == 1)
            val content = context.getString(if (kind == 0) AttitudeRepository.today().description else R.string.notice)
            manager.notify(kind, builder.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(label)
                .setContentText(content).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(context, kind, open, flags)).build())
        }
        if (kind in 0..1) schedule(context, kind) else (0..1).forEach { schedule(context, it) }
    }
    companion object {
        private const val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        fun allowed(c: Context) = c.getSystemService(NotificationManager::class.java).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 || c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        fun schedule(c: Context, kind: Int) {
            val alarm = c.getSystemService(AlarmManager::class.java)
            val pi = PendingIntent.getBroadcast(c, kind, Intent(c, Reminders::class.java).setAction("dev.mindfuldays.REMIND").putExtra("kind", kind), flags)
            alarm.cancel(pi)
            val pref = Preferences(c).read(kind)
            if (!pref.enabled) return
            val next = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, pref.minute / 60); set(Calendar.MINUTE, pref.minute % 60)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DATE, 1)
            }
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
        }
    }
}

