package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppThemePreset

@Immutable
data class StoryAiPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardElevated: Color,
    val neonGlow: Color,
    val neonBorder: Color,
    val goldAccent: Color,
    val success: Color,
    val danger: Color,
    val noticeBg: Color,
    val noticeText: Color
)

val LocalStoryAiPalette = staticCompositionLocalOf {
    StoryAiPalette(
        bgTop = ObsidianBlack,
        bgBottom = MidnightPlum,
        cardBg = DarkPurpleSurface,
        cardElevated = ElevatedPurpleCard,
        neonGlow = NeonPurple,
        neonBorder = RoyalVioletBorder,
        goldAccent = GoldCrown,
        success = SuccessGreen,
        danger = DangerRed,
        noticeBg = NoticeAmberContainer,
        noticeText = NoticeAmber
    )
}

private val MidnightShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MyAutomaticStoryAITheme(
    preset: AppThemePreset = AppThemePreset.MIDNIGHT_NEON,
    content: @Composable () -> Unit
) {
    val bg = when (preset) {
        AppThemePreset.MIDNIGHT_NEON -> ObsidianBlack
        AppThemePreset.ROYAL_VIOLET -> DeepVioletBg
        AppThemePreset.DEEP_OBSIDIAN -> PureBlackBg
    }
    val bgBottom = when (preset) {
        AppThemePreset.MIDNIGHT_NEON -> MidnightPlum
        AppThemePreset.ROYAL_VIOLET -> DarkPurpleSurface
        AppThemePreset.DEEP_OBSIDIAN -> Color(0xFF0A0415)
    }
    val card = when (preset) {
        AppThemePreset.MIDNIGHT_NEON -> DarkPurpleSurface
        AppThemePreset.ROYAL_VIOLET -> Color(0xFF21113E)
        AppThemePreset.DEEP_OBSIDIAN -> Color(0xFF100720)
    }
    val cardElevated = when (preset) {
        AppThemePreset.MIDNIGHT_NEON -> ElevatedPurpleCard
        AppThemePreset.ROYAL_VIOLET -> Color(0xFF2C1852)
        AppThemePreset.DEEP_OBSIDIAN -> Color(0xFF190C30)
    }
    val primary = when (preset) {
        AppThemePreset.MIDNIGHT_NEON -> NeonPurple
        AppThemePreset.ROYAL_VIOLET -> Color(0xFFB779FF)
        AppThemePreset.DEEP_OBSIDIAN -> VividPurple
    }

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF3B0764),
        onPrimaryContainer = ElectricLavender,
        secondary = SoftMagentaGlow,
        onSecondary = ObsidianBlack,
        secondaryContainer = Color(0xFF4A044E),
        onSecondaryContainer = Color(0xFFFAE8FF),
        tertiary = GoldCrown,
        onTertiary = ObsidianBlack,
        background = bg,
        onBackground = CrispWhite,
        surface = card,
        onSurface = CrispWhite,
        surfaceVariant = cardElevated,
        onSurfaceVariant = SoftMutedLavender,
        outline = RoyalVioletBorder,
        outlineVariant = Color(0xFF2E1065),
        error = DangerRedBright,
        onError = Color.White
    )

    val extendedPalette = StoryAiPalette(
        bgTop = bg,
        bgBottom = bgBottom,
        cardBg = card,
        cardElevated = cardElevated,
        neonGlow = primary,
        neonBorder = if (preset == AppThemePreset.DEEP_OBSIDIAN) Color(0xFF4C1D95) else RoyalVioletBorder,
        goldAccent = GoldCrown,
        success = SuccessGreen,
        danger = DangerRed,
        noticeBg = NoticeAmberContainer,
        noticeText = NoticeAmber
    )

    CompositionLocalProvider(LocalStoryAiPalette provides extendedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = MidnightShapes,
            content = content
        )
    }
}
