package com.nopalarip.kasflow.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.nopalarip.kasflow.domain.model.AccentColorPreset
import com.nopalarip.kasflow.domain.model.ThemeMode
import com.nopalarip.kasflow.domain.model.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidThemePrefsStorage(context: Context) : ThemePrefsStorage {
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    override val preferences: StateFlow<ThemePreferences> = _preferences.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _preferences.value = _preferences.value.copy(themeMode = mode)
    }

    override fun setAccentPreset(preset: AccentColorPreset) {
        prefs.edit().putString(KEY_ACCENT_PRESET, preset.name).apply()
        _preferences.value = _preferences.value.copy(accentPreset = preset)
    }

    private fun loadPreferences(): ThemePreferences {
        val mode = ThemeMode.fromRaw(prefs.getString(KEY_THEME_MODE, null))
        val preset = AccentColorPreset.fromRaw(prefs.getString(KEY_ACCENT_PRESET, null))
        return ThemePreferences(themeMode = mode, accentPreset = preset)
    }

    private companion object {
        const val PREFS_NAME = "finance_dashboard_theme_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_ACCENT_PRESET = "accent_preset"
    }
}
