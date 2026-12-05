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
    val noteHighlightBg: Color,
    val noteHighlightText: Color,
    val pencilActiveBg: Color,
    val pencilActiveContent: Color,
    val fastModeActive: Color,
    val numberKeyBg: Color,
    val numberKeySelectedBg: Color,
    val numberKeyCompletedBg: Color,
    val accentGold: Color
)

val LocalSudokuBoardColors = staticCompositionLocalOf { LightBoardColors }

private val LightBoardColors = SudokuBoardColors(
    boardBackground = Color(0xFFFDFBF6),
    cellDefault = Color(0xFFFDFBF6),
    cellSelected = Color(0xFFC5E5E1),
    cellRelated = Color(0xFFF1EDE2),
    cellSameNumber = Color(0xFF72B9B2),
    cellErrorBackground = Color(0xFFFCE0E0),
    gridThinLine = Color(0xFFD5CEBC),
    gridThickLine = Color(0xFF8C7E6A),
    textFixed = Color(0xFF4A3E2E),
    textUser = Color(0xFF0E8787),
    textHint = Color(0xFF0A7373),
    textError = Color(0xFFC62828),
    textNote = Color(0xFF5D5040),
    textNoteHighlighted = Color(0xFF133A37),
    noteHighlightBg = Color(0xFF72B9B2),
    noteHighlightText = Color(0xFF133A37),
    pencilActiveBg = Color(0xFF0F9695),
    pencilActiveContent = Color(0xFFFFFFFF),
    fastModeActive = Color(0xFF0F9695),
    numberKeyBg = Color(0xFFFBF9F3),
    numberKeySelectedBg = Color(0xFFFFFFFF),
    numberKeyCompletedBg = Color(0xFFF2EFE6),
    accentGold = Color(0xFFD97706)
)

private val DarkBoardColors = SudokuBoardColors(
    boardBackground = Color(0xFF161C24),
    cellDefault = Color(0xFF161C24),
    cellSelected = Color(0xFF1E5252),
    cellRelated = Color(0xFF1D2632),
    cellSameNumber = Color(0xFF216663),
    cellErrorBackground = Color(0xFF4C1D24),
    gridThinLine = Color(0xFF2B3645),
    gridThickLine = Color(0xFF7C8FA6),
    textFixed = Color(0xFFE7EDF4),
    textUser = Color(0xFF4FD1C5),
    textHint = Color(0xFF67E8F9),
    textError = Color(0xFFFF7A85),
    textNote = Color(0xFF8C9BAE),
    textNoteHighlighted = Color(0xFF092221),
    noteHighlightBg = Color(0xFF2DD4BF),
    noteHighlightText = Color(0xFF092221),
    pencilActiveBg = Color(0xFF14B8A6),
    pencilActiveContent = Color(0xFF08201E),
    fastModeActive = Color(0xFF14B8A6),
    numberKeyBg = Color(0xFF1C2430),
    numberKeySelectedBg = Color(0xFF243446),
    numberKeyCompletedBg = Color(0xFF141A22),
    accentGold = Color(0xFFFBBF24)
)

private val SepiaBoardColors = SudokuBoardColors(
    boardBackground = Color(0xFFFAF4E6),
    cellDefault = Color(0xFFFAF4E6),
    cellSelected = Color(0xFFE2CCA4),
    cellRelated = Color(0xFFF0E6CF),
    cellSameNumber = Color(0xFF8AB9A8),
    cellErrorBackground = Color(0xFFF5CFCB),
    gridThinLine = Color(0xFFD5C5A6),
    gridThickLine = Color(0xFF6B533B),
    textFixed = Color(0xFF3E2C1A),
    textUser = Color(0xFF1D6F63),
    textHint = Color(0xFF2D6A4F),
    textError = Color(0xFFB3261E),
    textNote = Color(0xFF6D5A45),
    textNoteHighlighted = Color(0xFF183830),
    noteHighlightBg = Color(0xFF8AB9A8),
    noteHighlightText = Color(0xFF183830),
    pencilActiveBg = Color(0xFF2A7B6F),
    pencilActiveContent = Color(0xFFFAF4E6),
    fastModeActive = Color(0xFF2A7B6F),
    numberKeyBg = Color(0xFFF4ECDA),
    numberKeySelectedBg = Color(0xFFFFFBF2),
    numberKeyCompletedBg = Color(0xFFECE2CC),
    accentGold = Color(0xFFB45309)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0F8E8D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD0EEEB),
    onPrimaryContainer = Color(0xFF0A3A3A),
    secondary = Color(0xFF5C4E3C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8F4F2),
    onSecondaryContainer = Color(0xFF123F3D),
    background = Color(0xFFF7F4EB),
    onBackground = Color(0xFF4A3E2E),
    surface = Color(0xFFFDFBF6),
    onSurface = Color(0xFF4A3E2E),
    surfaceVariant = Color(0xFFEDE8DA),
    onSurfaceVariant = Color(0xFF7B6F5D),
    outline = Color(0xFFCFC7B6),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF072523),
    primaryContainer = Color(0xFF134E4A),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF082E2B),
    secondaryContainer = Color(0xFF164244),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0F141B),
    onBackground = Color(0xFFE7EDF4),
    surface = Color(0xFF161C24),
    onSurface = Color(0xFFE7EDF4),
    surfaceVariant = Color(0xFF1E2733),
    onSurfaceVariant = Color(0xFF96A5B8),
    outline = Color(0xFF334155),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF3B080D)
)

private val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF2A7B6F),
    onPrimary = Color(0xFFFAF4E6),
    primaryContainer = Color(0xFFD5E9E2),
    onPrimaryContainer = Color(0xFF183D37),
    secondary = Color(0xFF6D4423),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEC8),
    onSecondaryContainer = Color(0xFF3E2C1A),
    background = Color(0xFFF3EBDA),
    onBackground = Color(0xFF3E2C1A),
    surface = Color(0xFFFAF4E6),
    onSurface = Color(0xFF3E2C1A),
    surfaceVariant = Color(0xFFE9DFCA),
    onSurfaceVariant = Color(0xFF6D5A45),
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
