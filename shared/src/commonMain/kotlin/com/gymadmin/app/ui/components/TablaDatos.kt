package com.gymadmin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gymadmin.app.ui.theme.GymColors

/**
 * Fila de cabecera diferenciada visualmente para tablas de datos.
 */
@Composable
fun CabeceraTabla(
    modifier: Modifier = Modifier,
    celdas: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(GymColors.SuperficieAlta)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = celdas,
    )
}

/**
 * Fila de contenido tabular alineada horizontalmente.
 */
@Composable
fun FilaTabla(
    modifier: Modifier = Modifier,
    celdas: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = celdas,
    )
}

/**
 * Celda textual con proporción configurable dentro de una fila.
 */
@Composable
fun RowScope.CeldaTexto(
    texto: String,
    peso: Float,
    esCabecera: Boolean = false,
    destacado: Boolean = false,
    maxLineas: Int = 1,
) {
    Text(
        text = texto,
        modifier = Modifier.weight(peso).padding(end = 8.dp),
        style = if (esCabecera) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
        fontWeight = when {
            esCabecera -> FontWeight.SemiBold
            destacado -> FontWeight.SemiBold
            else -> FontWeight.Normal
        },
        color = when {
            esCabecera -> GymColors.DoradoBrillante
            destacado -> GymColors.TextoPrincipal
            else -> GymColors.TextoPrincipal
        },
        maxLines = maxLineas,
        overflow = TextOverflow.Ellipsis,
    )
}
