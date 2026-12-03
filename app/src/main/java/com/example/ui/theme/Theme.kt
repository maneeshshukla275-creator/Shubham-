package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemePreset(
    val key: String,
    val labelHi: String,
    val subtitleHi: String,
    val previewPrimary: Color,
    val previewBg: Color
) {
    MILITARY_GOLD(
        key = "MILITARY_GOLD",
        labelHi = "क्लासिक स्लेट-ग्रीन व गोल्ड",
        subtitleHi = "साफ़ डार्क फॉरेस्ट स्लेट, एमरल्ड और सॉफ्ट गोल्ड",
        previewPrimary = Color(0xFFE6BE5A),
        previewBg = Color(0xFF141D1A)
    ),
    COMMANDO_BLACK(
        key = "COMMANDO_BLACK",
        labelHi = "मॉडर्न नेवी-ब्लैक व गोल्ड",
        subtitleHi = "डीप चारकोल स्लेट और ब्राइट गोल्ड एक्सेंट",
        previewPrimary = Color(0xFFF2C94C),
        previewBg = Color(0xFF101216)
    ),
    PARA_CRIMSON(
        key = "PARA_CRIMSON",
        labelHi = "रेजिमेंटल मरून व गोल्ड",
        subtitleHi = "एलिगेंट डार्क मरून और वार्म गोल्ड एक्सेंट",
        previewPrimary = Color(0xFFE06D53),
        previewBg = Color(0xFF181012)
    ),
    DESERT_KHAKI(
        key = "DESERT_KHAKI",
        labelHi = "सॉफ्ट आइवरी व ऑलिव (लाइट)",
        subtitleHi = "दिन की रोशनी के लिए साफ़ हल्का बैकग्राउंड और ऑलिव ग्रीन",
        previewPrimary = Color(0xFF2E5C36),
        previewBg = Color(0xFFF4F1E8)
    );

    companion object {
        fun fromKey(key: String): AppThemePreset = entries.firstOrNull { it.key == key } ?: MILITARY_GOLD
    }
}

data class TacticalPalette(
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textMuted: Color
)

val LocalTacticalPalette = staticCompositionLocalOf {
    TacticalPalette(
        bg = MilitaryObsidian,
        surface = MilitarySurface,
        surfaceElevated = MilitarySurfaceElevated,
        border = MilitaryCardBorder,
        accent = TacticalGold,
        secondaryAccent = MilitaryOliveBright,
        textPrimary = CrispWhite,
        textMuted = MutedSageText
    )
}

private val TacticalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ArmyGdMissionTheme(
    themePresetKey: String = AppThemePreset.MILITARY_GOLD.key,
    content: @Composable () -> Unit
) {
    val preset = AppThemePreset.fromKey(themePresetKey)

    val (colorScheme, palette) = when (preset) {
        AppThemePreset.MILITARY_GOLD -> {
            darkColorScheme(
                primary = TacticalGold,
                onPrimary = MilitaryObsidian,
                primaryContainer = TacticalGoldContainer,
                onPrimaryContainer = TacticalGoldBright,
                secondary = MilitaryOliveBright,
                onSecondary = MilitaryObsidian,
                secondaryContainer = MilitaryOliveContainer,
                onSecondaryContainer = CrispWhite,
                tertiary = StatusModified,
                onTertiary = MilitaryObsidian,
                background = MilitaryObsidian,
                onBackground = CrispWhite,
                surface = MilitarySurface,
                onSurface = CrispWhite,
                surfaceVariant = MilitarySurfaceElevated,
                onSurfaceVariant = MutedSageText,
                outline = MilitaryCardBorder,
                outlineVariant = SubtleDivider,
                error = StatusMissed,
                onError = CrispWhite
            ) to TacticalPalette(
                bg = MilitaryObsidian,
                surface = MilitarySurface,
                surfaceElevated = MilitarySurfaceElevated,
                border = MilitaryCardBorder,
                accent = TacticalGold,
                secondaryAccent = MilitaryOliveBright,
                textPrimary = CrispWhite,
                textMuted = MutedSageText
            )
        }
        AppThemePreset.COMMANDO_BLACK -> {
            val bg = Color(0xFF07080A)
            val surf = Color(0xFF101216)
            val elev = Color(0xFF191C22)
            val brd = Color(0xFF2D323B)
            val gold = Color(0xFFF2C94C)
            val sage = Color(0xFFB5BCC7)
            darkColorScheme(
                primary = gold,
                onPrimary = bg,
                primaryContainer = Color(0xFF2E260D),
                onPrimaryContainer = Color(0xFFFFE082),
                secondary = Color(0xFF56C271),
                onSecondary = bg,
                secondaryContainer = Color(0xFF18291E),
                onSecondaryContainer = CrispWhite,
                background = bg,
                onBackground = CrispWhite,
                surface = surf,
                onSurface = CrispWhite,
                surfaceVariant = elev,
                onSurfaceVariant = sage,
                outline = brd,
                error = StatusMissed,
                onError = CrispWhite
            ) to TacticalPalette(bg, surf, elev, brd, gold, Color(0xFF56C271), CrispWhite, sage)
        }
        AppThemePreset.PARA_CRIMSON -> {
            val bg = Color(0xFF0D0809)
            val surf = Color(0xFF181012)
            val elev = Color(0xFF24171A)
            val brd = Color(0xFF42292E)
            val gold = Color(0xFFE5B95C)
            val crimson = Color(0xFFE06D53)
            val muted = Color(0xFFCBB8BC)
            darkColorScheme(
                primary = gold,
                onPrimary = bg,
                primaryContainer = Color(0xFF332610),
                onPrimaryContainer = TacticalGoldBright,
                secondary = crimson,
                onSecondary = bg,
                secondaryContainer = Color(0xFF3A1D1E),
                onSecondaryContainer = CrispWhite,
                background = bg,
                onBackground = CrispWhite,
                surface = surf,
                onSurface = CrispWhite,
                surfaceVariant = elev,
                onSurfaceVariant = muted,
                outline = brd,
                error = StatusMissed,
                onError = CrispWhite
            ) to TacticalPalette(bg, surf, elev, brd, gold, crimson, CrispWhite, muted)
        }
        AppThemePreset.DESERT_KHAKI -> {
            val bg = Color(0xFFF4F1E8)
            val surf = Color(0xFFFFFFFF)
            val elev = Color(0xFFE9E4D4)
            val brd = Color(0xFFC6BFA8)
            val olive = Color(0xFF2E5C36)
            val brass = Color(0xFF9E7416)
            val darkInk = Color(0xFF182019)
            val mutedInk = Color(0xFF4E5B4F)
            lightColorScheme(
                primary = olive,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD3E8D5),
                onPrimaryContainer = darkInk,
                secondary = brass,
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFF3E4BA),
                onSecondaryContainer = darkInk,
                background = bg,
                onBackground = darkInk,
                surface = surf,
                onSurface = darkInk,
                surfaceVariant = elev,
                onSurfaceVariant = mutedInk,
                outline = brd,
                error = Color(0xFFC62828),
                onError = Color.White
            ) to TacticalPalette(bg, surf, elev, brd, olive, brass, darkInk, mutedInk)
        }
    }

    CompositionLocalProvider(LocalTacticalPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TacticalShapes,
            content = content
        )
    }
}
