package com.holeglow
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.LinearInterpolator

object Overlay {
    private var v: OverlayView? = null
    private var wm: WindowManager? = null
    private var rotAnim: ValueAnimator? = null
    private var growAnim: ValueAnimator? = null
    private val h = Handler(Looper.getMainLooper())
    private val hideRun = Runnable { dismiss() }

    fun can(c: Context) = Settings.canDrawOverlays(c)

    private fun ensure(c: Context): OverlayView? {
        if (!can(c)) return null
        val app = c.applicationContext
        if (v == null) {
            wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val view = OverlayView(app)
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, (app.resources.displayMetrics.density * 260).toInt(),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT)
            lp.gravity = Gravity.TOP or Gravity.START
            lp.layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= 30)
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            else WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            wm!!.addView(view, lp)
            v = view
        }
        apply(app)
        return v
    }

    private fun apply(c: Context) {
        val p = Prefs(c); val x = v ?: return
        val w = c.resources.displayMetrics.widthPixels
        x.cx = p.i("x", w / 2).toFloat(); x.cy = p.i("y", 90).toFloat()
        x.r = p.i("size", 60) / 2f; x.th = p.i("th", 6).toFloat(); x.gap = p.i("gap", 6).toFloat()
        x.pill = p.b("pill", true); x.invalidate()
    }

    fun refresh(c: Context) { if (v != null) apply(c.applicationContext) }

    fun calib(c: Context, on: Boolean) {
        if (on) { ensure(c)?.let { it.calib = true; it.invalidate() } }
        else { v?.calib = false; removeIfIdle() }
    }

    fun show(c: Context, color: Int, title: String, body: String) {
        val x = ensure(c) ?: return
        h.removeCallbacks(hideRun)
        x.color = color; x.title = title; x.body = body; x.ringOn = true; x.prog = 0f
        rotAnim?.cancel()
        rotAnim = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 1400; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
            addUpdateListener { x.rot = it.animatedValue as Float; x.invalidate() }; start()
        }
        growAnim?.cancel()
        growAnim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 380; addUpdateListener { x.prog = it.animatedValue as Float }; start()
        }
        h.postDelayed(hideRun, Prefs(c).i("dur", 5) * 1000L)
    }

    fun dismiss() {
        val x = v ?: return
        rotAnim?.cancel(); growAnim?.cancel()
        x.ringOn = false; x.prog = 0f; x.invalidate(); removeIfIdle()
    }

    private fun removeIfIdle() {
        val x = v ?: return
        if (!x.calib && !x.ringOn) { try { wm?.removeView(x) } catch (_: Exception) {}; v = null }
    }
}
