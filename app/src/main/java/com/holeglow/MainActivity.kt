package com.holeglow
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var p: Prefs
    private lateinit var status: TextView
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        p = Prefs(this)
        val w = resources.displayMetrics.widthPixels
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(40), dp(16), dp(40)) }
        setContentView(ScrollView(this).apply { addView(root) })

        fun label(t: String, size: Float = 15f, bold: Boolean = false) = TextView(this).apply {
            text = t; textSize = size; if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(10), 0, dp(4)); root.addView(this)
        }
        fun button(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() }; root.addView(this) }
        fun slider(name: String, key: String, min: Int, max: Int, def: Int, unit: String) {
            val tv = label(""); val sb = SeekBar(this)
            sb.max = max - min; sb.progress = p.i(key, def) - min
            tv.text = "$name: ${p.i(key, def)} $unit"
            sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(b: SeekBar, v: Int, user: Boolean) {
                    p.put(key, v + min); tv.text = "$name: ${v + min} $unit"; Overlay.refresh(this@MainActivity)
                }
                override fun onStartTrackingTouch(b: SeekBar) {}
                override fun onStopTrackingTouch(b: SeekBar) {}
            })
            root.addView(sb)
        }
        fun switch(name: String, key: String, def: Boolean) = Switch(this).apply {
            text = name; isChecked = p.b(key, def); setPadding(0, dp(8), 0, dp(8))
            setOnCheckedChangeListener { _, c -> p.put(key, c); Overlay.refresh(this@MainActivity) }; root.addView(this)
        }

        label("Holeglow", 26f, true)
        status = label("")
        button("1. Allow notification access") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        button("2. Allow display over other apps") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }

        label("Calibrate camera hole", 18f, true)
        Switch(this).apply {
            text = "Show calibration circle on screen"
            setOnCheckedChangeListener { _, c ->
                if (c && !Overlay.can(this@MainActivity)) { isChecked = false; toast("Allow display over other apps first") }
                else Overlay.calib(this@MainActivity, c)
            }; root.addView(this)
        }
        slider("Hole size", "size", 10, 160, 60, "px")
        slider("Horizontal position", "x", 0, w, w / 2, "px")
        slider("Vertical position", "y", 0, 500, 90, "px")
        slider("Ring thickness", "th", 1, 24, 6, "px")
        slider("Ring gap", "gap", 0, 40, 6, "px")

        label("Behavior", 18f, true)
        switch("Expand into a pill with message", "pill", true)
        switch("Show message text", "text", true)
        switch("Only when screen is locked", "lock", false)
        switch("Vibrate", "vib", true)
        switch("Quiet hours (11 pm to 7 am)", "dnd", false)
        slider("Show for", "dur", 2, 12, 5, "s")

        label("Apps", 18f, true)
        switch("Apply to every app", "all", true)
        button("Choose apps (used when the switch is off)") { chooseApps() }

        button("Send test notification") {
            if (Overlay.can(this)) Overlay.show(this, Color.rgb(0, 229, 255), "Holeglow", "Test notification") else toast("Allow display over other apps first")
        }
        button("Save") { toast("Saved. Settings apply instantly.") }
    }

    private fun chooseApps() {
        val pm = packageManager
        val list = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }.distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
        val sel = p.apps.toMutableSet()
        AlertDialog.Builder(this).setTitle("Show notifications from")
            .setMultiChoiceItems(list.map { it.second }.toTypedArray(), BooleanArray(list.size) { list[it].first in sel }) { _, i, c ->
                if (c) sel.add(list[i].first) else sel.remove(list[i].first)
            }.setPositiveButton("Done") { _, _ -> p.apps = sel }.show()
    }

    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()

    override fun onResume() {
        super.onResume()
        val n = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")?.contains(packageName) == true
        status.text = "Notification access: ${if (n) "on" else "off"}   |   Overlay: ${if (Overlay.can(this)) "on" else "off"}"
    }

    override fun onPause() { super.onPause(); Overlay.calib(this, false) }
}
