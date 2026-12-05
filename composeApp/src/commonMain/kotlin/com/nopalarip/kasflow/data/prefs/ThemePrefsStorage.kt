package com.nopalarip.kasflow.data.prefs

import com.nopalarip.kasflow.domain.model.AccentColorPreset
import com.nopalarip.kasflow.domain.model.ThemeMode
import com.nopalarip.kasflow.domain.model.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ThemePrefsStorage {
    val preferences: StateFlow<ThemePreferences>
    fun setThemeMode(mode: ThemeMode)
    fun setAccentPreset(preset: AccentColorPreset)
}

class InMemoryThemePrefsStorage(
    initial: ThemePreferences = ThemePreferences(),
) : ThemePrefsStorage {
    private val _preferences = MutableStateFlow(initial)
    override val preferences: StateFlow<ThemePreferences> = _preferences.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        _preferences.value = _preferences.value.copy(themeMode = mode)
    }

    override fun setAccentPreset(preset: AccentColorPreset) {
        _preferences.value = _preferences.value.copy(accentPreset = preset)
    }
}
