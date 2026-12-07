package com.sarotech.lteditor

import android.content.Context
import android.graphics.Color

object ThemeConfig {
    private const val PREFS = "lt_editor_theme"
    private const val KEY_ACCENT = "accent_hex"
    private const val KEY_SURFACE = "surface_hex"
    const val DEFAULT_ACCENT = "#F5C518"
    const val DEFAULT_SURFACE = "#101014"

    fun accentHex(context: Context): String = get(context, KEY_ACCENT, DEFAULT_ACCENT)
    fun surfaceHex(context: Context): String = get(context, KEY_SURFACE, DEFAULT_SURFACE)
    fun accent(context: Context): Int = parse(accentHex(context), DEFAULT_ACCENT)
    fun surface(context: Context): Int = parse(surfaceHex(context), DEFAULT_SURFACE)

    private fun get(context: Context, key: String, fallback: String): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, fallback) ?: fallback

    private fun parse(value: String, fallback: String): Int = try {
        Color.parseColor(value)
    } catch (_: IllegalArgumentException) {
        Color.parseColor(fallback)
    }

    fun setAccent(context: Context, hex: String): Boolean = set(context, KEY_ACCENT, hex)
    fun setSurface(context: Context, hex: String): Boolean = set(context, KEY_SURFACE, hex)

    private fun set(context: Context, key: String, hex: String): Boolean {
        val normalized = if (hex.startsWith("#")) hex else "#$hex"
        if (!normalized.matches(Regex("^#[0-9A-Fa-f]{6}$"))) return false
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(key, normalized.uppercase()).apply()
        return true
    }
}
