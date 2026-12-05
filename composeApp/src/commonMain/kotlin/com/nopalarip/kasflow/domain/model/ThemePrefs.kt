package com.nopalarip.kasflow.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromRaw(raw: String?): ThemeMode {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
        }
    }
}

enum class AccentColorPreset(
    val label: String,
    val lightPrimaryHex: String,
    val darkPrimaryHex: String,
    val lightContainerHex: String,
    val darkContainerHex: String,
) {
    ROYAL_BLUE("Royal Blue", "#2563EB", "#3B82F6", "#DBEAFE", "#1E3A8A"),
    EMERALD("Emerald", "#059669", "#34D399", "#D1FAE5", "#064E3B"),
    INDIGO("Indigo", "#4F46E5", "#818CF8", "#E0E7FF", "#312E81"),
    TEAL("Teal", "#0D9488", "#2DD4BF", "#CCFBF1", "#134E4A"),
    AMBER("Amber", "#D97706", "#FBBF24", "#FEF3C7", "#78350F"),
    ROSE("Rose", "#E11D48", "#FB7185", "#FFE4E6", "#881337");

    companion object {
        fun fromRaw(raw: String?): AccentColorPreset {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ROYAL_BLUE
        }
    }
}

data class ThemePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPreset: AccentColorPreset = AccentColorPreset.ROYAL_BLUE,
)
