package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class CategoryAtmosphere(
    val code: String,
    val filterLabel: String,
    val atmosphereTag: String,
) {
    BASE(
        code = "ARC-00",
        filterLabel = "Archivo",
        atmosphereTag = "BASE EDITORIAL",
    ),
    UAP_EXTRATERRESTRIAL(
        code = "UAP-01",
        filterLabel = "UAP / OVNI",
        atmosphereTag = "TELEMETRÍA UAP",
    ),
    SUPERNATURAL_MYSTERY(
        code = "MYS-02",
        filterLabel = "Misterio",
        atmosphereTag = "ENIGMA DOCUMENTAL",
    ),
    TRAGIC_SOMBER(
        code = "TRG-03",
        filterLabel = "Tragedias",
        atmosphereTag = "MEMORIA HISTÓRICA",
    ),
}

@Immutable
data class SemanticThemeTokens(
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val accent: Color,
    val outline: Color,
    val outlineHairline: Color,
    val statusWarning: Color,
    val isDark: Boolean,
)

object AtmospherePalettes {
    val Base = SemanticThemeTokens(
        surface = Color(0xFFF4F4F2),
        surfaceElevated = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE7E7E3),
        onSurface = Color(0xFF141517),
        onSurfaceMuted = Color(0xFF575B62),
        primary = Color(0xFF1E242B),
        onPrimary = Color(0xFFF7F7F5),
        secondary = Color(0xFF4A5562),
        accent = Color(0xFF2F4858),
        outline = Color(0xFF8C9198),
        outlineHairline = Color(0x1F141517),
        statusWarning = Color(0xFF7A4B2A),
        isDark = false,
    )

    val UapExtraterrestrial = SemanticThemeTokens(
        surface = Color(0xFF11181F),
        surfaceElevated = Color(0xFF17212B),
        surfaceVariant = Color(0xFF1E2B38),
        onSurface = Color(0xFFE4EEF5),
        onSurfaceMuted = Color(0xFF8DA3B5),
        primary = Color(0xFF4FA3B8),
        onPrimary = Color(0xFF081217),
        secondary = Color(0xFF6C8799),
        accent = Color(0xFF78C2D4),
        outline = Color(0xFF364C5E),
        outlineHairline = Color(0x2E78C2D4),
        statusWarning = Color(0xFFC29B48),
        isDark = true,
    )

    val SupernaturalMystery = SemanticThemeTokens(
        surface = Color(0xFF15131D),
        surfaceElevated = Color(0xFF1D1A29),
        surfaceVariant = Color(0xFF262236),
        onSurface = Color(0xFFEAE7F2),
        onSurfaceMuted = Color(0xFF9992AD),
        primary = Color(0xFF8A7CB8),
        onPrimary = Color(0xFF110E19),
        secondary = Color(0xFF686085),
        accent = Color(0xFFA496D1),
        outline = Color(0xFF3E3854),
        outlineHairline = Color(0x2EA496D1),
        statusWarning = Color(0xFFB88958),
        isDark = true,
    )

    val TragicSomber = SemanticThemeTokens(
        surface = Color(0xFF0C0C0D),
        surfaceElevated = Color(0xFF141416),
        surfaceVariant = Color(0xFF1D1D20),
        onSurface = Color(0xFFE5E3E0),
        onSurfaceMuted = Color(0xFF8A8682),
        primary = Color(0xFF8C2D2D),
        onPrimary = Color(0xFFF5F2F0),
        secondary = Color(0xFF524E4C),
        accent = Color(0xFFA83838),
        outline = Color(0xFF333130),
        outlineHairline = Color(0x38A83838),
        statusWarning = Color(0xFF9E473B),
        isDark = true,
    )

    fun forAtmosphere(atmosphere: CategoryAtmosphere): SemanticThemeTokens = when (atmosphere) {
        CategoryAtmosphere.BASE -> Base
        CategoryAtmosphere.UAP_EXTRATERRESTRIAL -> UapExtraterrestrial
        CategoryAtmosphere.SUPERNATURAL_MYSTERY -> SupernaturalMystery
        CategoryAtmosphere.TRAGIC_SOMBER -> TragicSomber
    }
}
