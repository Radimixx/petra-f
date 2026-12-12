package cz.petraf.game

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    val Background = Color(0xFFFFF8EC)
    val TextDark = Color(0xFF3E2723)
    val TextMuted = Color(0xFF8D6E63)
    val Accent = Color(0xFFFF7043)
    val Good = Color(0xFF2E7D32)
    val Bad = Color(0xFFD32F2F)
    val Heart = Color(0xFFE53935)
    val HeartEmpty = Color(0xFFD7CCC8)
    val Table = Color(0xFFFFE0B2)

    val MenuGradient = Brush.verticalGradient(
        listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2), Color(0xFFFFCCBC))
    )
    val GameGradient = Brush.verticalGradient(
        listOf(Color(0xFFE3F2FD), Color(0xFFF1F8E9), Color(0xFFFFF8E1))
    )
}

@Composable
fun PetraFTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AppColors.Accent,
            onPrimary = Color.White,
            secondary = AppColors.Good,
            background = AppColors.Background,
            surface = Color.White,
            onSurface = AppColors.TextDark
        ),
        content = content
    )
}
