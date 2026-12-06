package br.edu.iftm.contextpriority.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Paleta do app. Grafite em camadas para o fundo e os cartões, marfim para a ação principal,
 * uma cor por contexto e as cores de prazo reservadas aos alertas.
 */
object Palette {
    val Background = Color(0xFF0C0D10)
    val Surface = Color(0xFF15161B)
    val SurfaceHigh = Color(0xFF1C1D23)
    val SurfaceHighest = Color(0xFF24252D)
    val Outline = Color(0xFF2A2B33)
    val OutlineSoft = Color(0xFF1E1F25)
    val TextPrimary = Color(0xFFEDEDF2)
    val TextSecondary = Color(0xFF9B9CA8)
    val TextTertiary = Color(0xFF64656F)
    val Ivory = Color(0xFFF1ECE2)
    val OnIvory = Color(0xFF15140F)
    val Violet = Color(0xFFA78BFA)
    val VioletContainer = Color(0xFF241F3A)
    val Sky = Color(0xFF60B8FA)
    val SkyContainer = Color(0xFF162638)
    val Rose = Color(0xFFF472B6)
    val RoseContainer = Color(0xFF35182A)
    val Green = Color(0xFF34D399)
    val GreenContainer = Color(0xFF12301F)
    val Amber = Color(0xFFFBBF24)
    val AmberContainer = Color(0xFF362A0E)
    val Red = Color(0xFFF87171)
    val RedContainer = Color(0xFF3A1A1C)
}

private val colors = darkColorScheme(
    primary = Palette.Ivory,
    onPrimary = Palette.OnIvory,
    primaryContainer = Palette.SurfaceHighest,
    onPrimaryContainer = Palette.TextPrimary,
    secondary = Palette.Violet,
    onSecondary = Palette.Background,
    tertiary = Palette.Sky,
    background = Palette.Background,
    onBackground = Palette.TextPrimary,
    surface = Palette.Background,
    onSurface = Palette.TextPrimary,
    surfaceVariant = Palette.SurfaceHigh,
    onSurfaceVariant = Palette.TextSecondary,
    surfaceContainerLowest = Palette.Background,
    surfaceContainerLow = Palette.Surface,
    surfaceContainer = Palette.Surface,
    surfaceContainerHigh = Palette.SurfaceHigh,
    surfaceContainerHighest = Palette.SurfaceHighest,
    inverseSurface = Palette.TextPrimary,
    inverseOnSurface = Palette.Background,
    outline = Palette.Outline,
    outlineVariant = Palette.OutlineSoft,
    error = Palette.Red,
    onError = Palette.Background,
    errorContainer = Palette.RedContainer,
    onErrorContainer = Palette.Red
)

private val base = Typography()

private val typography = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Light, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 26.sp, letterSpacing = (-0.4).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, letterSpacing = (-0.3).sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = (-0.2).sp),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge = base.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = base.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = base.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 1.2.sp)
)

/**
 * Algarismos de largura fixa, para os números não mudarem de largura ao atualizar.
 */
val Numbers = TextStyle(fontFeatureSettings = "tnum")

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Aplica as cores, a tipografia e as formas do app.
 *
 * @param content conteúdo exibido dentro do tema.
 */
@Composable
fun ContextPriorityTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
}
