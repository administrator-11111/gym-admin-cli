package com.gymadmin.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EsquemaDarkGold = darkColorScheme(
    primary = GymColors.DoradoPrincipal,
    onPrimary = GymColors.TextoSobreDorado,
    primaryContainer = GymColors.DoradoContenedor,
    onPrimaryContainer = GymColors.DoradoBrillante,
    secondary = GymColors.VerdeEstado,
    onSecondary = GymColors.TextoSobreDorado,
    secondaryContainer = GymColors.VerdeContenedorOscuro,
    onSecondaryContainer = GymColors.VerdeEstado,
    tertiary = GymColors.AmbarAlerta,
    onTertiary = GymColors.TextoSobreDorado,
    tertiaryContainer = GymColors.AmbarContenedorOscuro,
    onTertiaryContainer = GymColors.AmbarAlerta,
    error = GymColors.RojoEstado,
    onError = GymColors.TextoPrincipal,
    errorContainer = GymColors.RojoContenedorOscuro,
    onErrorContainer = GymColors.RojoEstado,
    background = GymColors.FondoNegro,
    onBackground = GymColors.TextoPrincipal,
    surface = GymColors.SuperficieCarbon,
    onSurface = GymColors.TextoPrincipal,
    surfaceVariant = GymColors.SuperficieAlta,
    onSurfaceVariant = GymColors.TextoSecundario,
    surfaceContainerLowest = GymColors.FondoNegro,
    surfaceContainerLow = GymColors.SuperficieElevada,
    surfaceContainer = GymColors.SuperficieCarbon,
    surfaceContainerHigh = GymColors.SuperficieAlta,
    outline = GymColors.BordeSutil,
    outlineVariant = GymColors.BordeSutil,
)

/**
 * Tema Material Design 3 centralizado para toda la aplicación multiplataforma.
 */
@Composable
fun GymAdminTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaDarkGold,
        content = content,
    )
}
