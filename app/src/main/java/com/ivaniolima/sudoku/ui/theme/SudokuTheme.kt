package com.ivaniolima.sudoku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ivaniolima.sudoku.domain.AppThemeMode

@Immutable
data class SudokuBoardColors(
    val boardBackground: Color,
    val cellDefault: Color,
    val cellSelected: Color,
    val cellRelated: Color,
    val cellSameNumber: Color,
    val cellErrorBackground: Color,
    val gridThinLine: Color,
    val gridThickLine: Color,
    val textFixed: Color,
    val textUser: Color,
    val textHint: Color,
    val textError: Color,
    val textNote: Color,
    val textNoteHighlighted: Color,
    val pencilActiveBg: Color,
    val pencilActiveContent: Color,
    val numberKeyBg: Color,
    val numberKeyCompletedBg: Color,
    val accentGold: Color
)

val LocalSudokuBoardColors = staticCompositionLocalOf { LightBoardColors }

private val LightBoardColors = SudokuBoardColors(
    boardBackground = Color(0xFFFFFFFF),
    cellDefault = Color(0xFFFFFFFF),
    cellSelected = Color(0xFFBBDEFB),
    cellRelated = Color(0xFFEFF5FC),
    cellSameNumber = Color(0xFFD0E3FA),
    cellErrorBackground = Color(0xFFFDE2E4),
    gridThinLine = Color(0xFFCFD8E3),
    gridThickLine = Color(0xFF1E3A5F),
    textFixed = Color(0xFF162436),
    textUser = Color(0xFF1565C0),
    textHint = Color(0xFF0F766E),
    textError = Color(0xFFC62828),
    textNote = Color(0xFF5B6B7F),
    textNoteHighlighted = Color(0xFF1565C0),
    pencilActiveBg = Color(0xFF1E3A5F),
    pencilActiveContent = Color(0xFFFFFFFF),
    numberKeyBg = Color(0xFFEDF3FA),
    numberKeyCompletedBg = Color(0xFFF3F5F7),
    accentGold = Color(0xFFD97706)
)

private val DarkBoardColors = SudokuBoardColors(
    boardBackground = Color(0xFF161D29),
    cellDefault = Color(0xFF161D29),
    cellSelected = Color(0xFF284B7A),
    cellRelated = Color(0xFF1F2A3B),
    cellSameNumber = Color(0xFF273C5C),
    cellErrorBackground = Color(0xFF4C1D24),
    gridThinLine = Color(0xFF2E3B4E),
    gridThickLine = Color(0xFF8CA4C4),
    textFixed = Color(0xFFE6EDF7),
    textUser = Color(0xFF64B5F6),
    textHint = Color(0xFF4FD1C5),
    textError = Color(0xFFFF7A85),
    textNote = Color(0xFF8A9AB0),
    textNoteHighlighted = Color(0xFF90CAF9),
    pencilActiveBg = Color(0xFF64B5F6),
    pencilActiveContent = Color(0xFF0C1420),
    numberKeyBg = Color(0xFF1F2A3A),
    numberKeyCompletedBg = Color(0xFF141B26),
    accentGold = Color(0xFFFBBF24)
)

private val SepiaBoardColors = SudokuBoardColors(
    boardBackground = Color(0xFFFAF5E8),
    cellDefault = Color(0xFFFAF5E8),
    cellSelected = Color(0xFFE8D1A7),
    cellRelated = Color(0xFFF1E7D2),
    cellSameNumber = Color(0xFFEADAB8),
    cellErrorBackground = Color(0xFFF5CFCB),
    gridThinLine = Color(0xFFD7C7AA),
    gridThickLine = Color(0xFF4A3724),
    textFixed = Color(0xFF332415),
    textUser = Color(0xFF8C4A19),
    textHint = Color(0xFF2D6A4F),
    textError = Color(0xFFB3261E),
    textNote = Color(0xFF7B6751),
    textNoteHighlighted = Color(0xFF8C4A19),
    pencilActiveBg = Color(0xFF6D4423),
    pencilActiveContent = Color(0xFFFAF5E8),
    numberKeyBg = Color(0xFFEDE2CC),
    numberKeyCompletedBg = Color(0xFFF3ECDD),
    accentGold = Color(0xFFB45309)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E6FA),
    onPrimaryContainer = Color(0xFF10243E),
    secondary = Color(0xFF0F766E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF0A3D39),
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF162436),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF162436),
    surfaceVariant = Color(0xFFE8EEF6),
    onSurfaceVariant = Color(0xFF4A5A70),
    outline = Color(0xFFC5D0DE),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),
    onPrimary = Color(0xFF0B1C30),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFD6E6FA),
    secondary = Color(0xFF4FD1C5),
    onSecondary = Color(0xFF082E2B),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0F141D),
    onBackground = Color(0xFFE6EDF7),
    surface = Color(0xFF161D29),
    onSurface = Color(0xFFE6EDF7),
    surfaceVariant = Color(0xFF1F2A3A),
    onSurfaceVariant = Color(0xFF9AA8BC),
    outline = Color(0xFF334155),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF3B080D)
)

private val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF6D4423),
    onPrimary = Color(0xFFFAF5E8),
    primaryContainer = Color(0xFFE8D1A7),
    onPrimaryContainer = Color(0xFF332415),
    secondary = Color(0xFF2D6A4F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8F3DC),
    onSecondaryContainer = Color(0xFF1B4332),
    background = Color(0xFFF4ECDA),
    onBackground = Color(0xFF332415),
    surface = Color(0xFFFAF5E8),
    onSurface = Color(0xFF332415),
    surfaceVariant = Color(0xFFEBE0C9),
    onSurfaceVariant = Color(0xFF66533E),
    outline = Color(0xFFC9B799),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

private val SudokuTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun SudokuTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.SEPIA -> SepiaColorScheme
    }
    val boardColors = when (themeMode) {
        AppThemeMode.LIGHT -> LightBoardColors
        AppThemeMode.DARK -> DarkBoardColors
        AppThemeMode.SEPIA -> SepiaBoardColors
    }

    CompositionLocalProvider(LocalSudokuBoardColors provides boardColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SudokuTypography,
            content = content
        )
    }
}
