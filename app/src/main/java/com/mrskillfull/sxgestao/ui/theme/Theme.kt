package com.mrskillfull.sxgestao.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.mrskillfull.sxgestao.model.EscalaFonte
import com.mrskillfull.sxgestao.model.TemaAplicativo

private val BrandColors = lightColorScheme(
    primary = Orange, onPrimary = OnOrange,
    primaryContainer = OrangeContainer, onPrimaryContainer = OnOrangeContainer,
    secondary = Orange, onSecondary = OnOrange,
    secondaryContainer = OrangeContainer, onSecondaryContainer = OnOrangeContainer,
    tertiary = MutedForeground, onTertiary = Background,
    background = Background, onBackground = Foreground,
    surface = Surface, onSurface = Foreground,
    surfaceVariant = SurfaceVariant, onSurfaceVariant = MutedForeground,
    surfaceDim = Background, surfaceBright = SurfaceVariant,
    surfaceContainerLowest = Background, surfaceContainerLow = Surface,
    surfaceContainer = Surface, surfaceContainerHigh = SurfaceVariant,
    surfaceContainerHighest = SurfaceVariant,
    outline = Outline, outlineVariant = SurfaceVariant,
    error = Error, onError = OnError,
    errorContainer = ErrorContainer, onErrorContainer = OnErrorContainer,
    inverseSurface = OrangeContainer, inverseOnSurface = OnOrangeContainer,
    inversePrimary = OrangeContainer, surfaceTint = Orange,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF9A52), onPrimary = Color(0xFF231100),
    primaryContainer = Color(0xFF592B00), onPrimaryContainer = Color(0xFFFFDCC0),
    secondary = Color(0xFFFF9A52), onSecondary = Color(0xFF231100),
    secondaryContainer = Color(0xFF592B00), onSecondaryContainer = Color(0xFFFFDCC0),
    tertiary = Color(0xFFCFC4BC), onTertiary = Color(0xFF121212),
    background = Color(0xFF121212), onBackground = Color(0xFFF4F1EF),
    surface = Color(0xFF1E1E1E), onSurface = Color(0xFFF4F1EF),
    surfaceVariant = Color(0xFF282828), onSurfaceVariant = Color(0xFFCFC4BC),
    surfaceDim = Color(0xFF121212), surfaceBright = Color(0xFF282828),
    surfaceContainerLowest = Color(0xFF121212), surfaceContainerLow = Color(0xFF1E1E1E),
    surfaceContainer = Color(0xFF1E1E1E), surfaceContainerHigh = Color(0xFF282828),
    surfaceContainerHighest = Color(0xFF282828),
    outline = Color(0xFF423D3A), outlineVariant = Color(0xFF282828),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF690005), onErrorContainer = Color(0xFFFFB4AB),
    inverseSurface = Color(0xFFF4F1EF), inverseOnSurface = Color(0xFF121212),
    inversePrimary = Color(0xFF592B00), surfaceTint = Color(0xFFFF9A52),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFC85000), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE2CC), onPrimaryContainer = Color(0xFF3D1600),
    secondary = Color(0xFFC85000), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE2CC), onSecondaryContainer = Color(0xFF3D1600),
    tertiary = Color(0xFF5E4D42), onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF7F4), onBackground = Color(0xFF1E1510),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF1E1510),
    surfaceVariant = Color(0xFFF3ECE6), onSurfaceVariant = Color(0xFF5E4D42),
    surfaceDim = Color(0xFFEBE2DA), surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF7F2ED),
    surfaceContainer = Color(0xFFF3ECE6), surfaceContainerHigh = Color(0xFFEDE4DC),
    surfaceContainerHighest = Color(0xFFE7DDD4),
    outline = Color(0xFF9C8B80), outlineVariant = Color(0xFFE2D7CE),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF322923), inverseOnSurface = Color(0xFFF8EFE9),
    inversePrimary = Color(0xFFFFB68A), surfaceTint = Color(0xFFC85000),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun SXGestaoTheme(
    tema: TemaAplicativo = TemaAplicativo.SISTEMA,
    escalaFonte: EscalaFonte = EscalaFonte.PADRAO,
    content: @Composable () -> Unit,
) {
    val colors = when (tema) {
        TemaAplicativo.PRETO -> DarkColors
        TemaAplicativo.LARANJA -> BrandColors
        TemaAplicativo.CLARO -> LightColors
        TemaAplicativo.SISTEMA -> if (isSystemInDarkTheme()) DarkColors else BrandColors
    }
    val densidadeAtual = LocalDensity.current
    val densidadeComEscala = Density(
        density = densidadeAtual.density,
        fontScale = densidadeAtual.fontScale * escalaFonte.fator
    )
    CompositionLocalProvider(LocalDensity provides densidadeComEscala) {
        MaterialTheme(colorScheme = colors, typography = Typography, shapes = AppShapes, content = content)
    }
}
