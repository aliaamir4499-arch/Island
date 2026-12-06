package com.holeglow
import android.content.Context
import android.graphics.*
import android.text.TextPaint
import android.text.TextUtils
import android.view.View

class OverlayView(c: Context) : View(c) {
    var cx = 0f; var cy = 0f; var r = 30f; var th = 6f; var gap = 6f
    var color = Color.WHITE; var rot = 0f; var prog = 0f
    var ringOn = false; var calib = false; var pill = true
    var title = ""; var body = ""
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val cal = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = 0xFF00E5FF.toInt() }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    private val tp = TextPaint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(cv: Canvas) {
        val d = resources.displayMetrics.density
        val rr = r + gap + th / 2
        val h = 2 * (rr + th / 2)
        if (pill && prog > 0f) {
            val maxW = width - 24 * d
            val w = h + (maxW - h) * prog
            val left = (cx - w / 2).coerceIn(12 * d, maxOf(12 * d, width - 12 * d - w))
            val top = cy - h / 2
            val extra = prog * 46 * d
            cv.drawRoundRect(left, top, left + w, top + h + extra, h / 2, h / 2, fill)
            if (prog > 0.85f) {
                val a = ((prog - 0.85f) / 0.15f * 255).toInt()
                val mw = w - h
                tp.textSize = 13 * d; tp.isFakeBoldText = true; tp.color = Color.WHITE; tp.alpha = a
                cv.drawText(TextUtils.ellipsize(title, tp, mw, TextUtils.TruncateAt.END).toString(), left + h / 2, top + h + extra * 0.38f, tp)
                tp.textSize = 12 * d; tp.isFakeBoldText = false; tp.color = 0xFFBBBBBB.toInt(); tp.alpha = a
                cv.drawText(TextUtils.ellipsize(body, tp, mw, TextUtils.TruncateAt.END).toString(), left + h / 2, top + h + extra * 0.8f, tp)
            }
        }
        if (ringOn) {
            val faded = Color.argb(40, Color.red(color), Color.green(color), Color.blue(color))
            ring.shader = SweepGradient(cx, cy, intArrayOf(color, faded, color), null)
            ring.strokeWidth = th
            cv.save(); cv.rotate(rot, cx, cy); cv.drawCircle(cx, cy, rr, ring); cv.restore()
        }
        if (calib) {
            cv.drawCircle(cx, cy, r, cal)
            cv.drawLine(cx - r - 24, cy, cx + r + 24, cy, cal)
            cv.drawLine(cx, cy - r - 24, cx, cy + r + 24, cal)
        }
    }
}
