package com.holeglow
import android.content.Context

class Prefs(c: Context) {
    private val p = c.getSharedPreferences("hg", 0)
    fun i(k: String, d: Int) = p.getInt(k, d)
    fun b(k: String, d: Boolean) = p.getBoolean(k, d)
    fun put(k: String, v: Int) = p.edit().putInt(k, v).apply()
    fun put(k: String, v: Boolean) = p.edit().putBoolean(k, v).apply()
    var apps: Set<String>
        get() = p.getStringSet("apps", emptySet()) ?: emptySet()
        set(v) = p.edit().putStringSet("apps", v).apply()
}
