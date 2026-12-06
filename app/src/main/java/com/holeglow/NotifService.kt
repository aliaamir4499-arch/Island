package com.holeglow
import android.app.KeyguardManager
import android.app.Notification
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.Calendar
import kotlin.math.abs

class NotifService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val p = Prefs(this); val n = sbn.notification; val pkg = sbn.packageName
        if (pkg == packageName) return
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (n.flags and Notification.FLAG_ONGOING_EVENT != 0) return
        if (!p.b("all", true) && pkg !in p.apps) return
        if (p.b("lock", false) && !(getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked) return
        if (p.b("dnd", false)) { val hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY); if (hr >= 23 || hr < 7) return }
        val label = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { pkg }
        val t = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val tx = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val body = if (p.b("text", true)) (if (t.isNotEmpty()) "$t: $tx" else tx) else "New notification"
        val color = if (n.color != 0) n.color else Color.HSVToColor(floatArrayOf((abs(pkg.hashCode()) % 360).toFloat(), 0.65f, 1f))
        if (p.b("vib", true)) (getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)
            .vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        Handler(Looper.getMainLooper()).post { Overlay.show(applicationContext, color or 0xFF000000.toInt(), label, body) }
    }
}
