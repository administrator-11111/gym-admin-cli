package com.gymadmin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymadmin.app.ui.theme.GymColors

enum class TipoEstadoVisual {
    POSITIVO,
    ALERTA,
    NEGATIVO,
    NEUTRO,
}

/**
 * Insignia de estado con icono Material y contraste adaptado al tema Dark + Gold.
 */
@Composable
fun EtiquetaEstado(
    texto: String,
    tipo: TipoEstadoVisual,
    modifier: Modifier = Modifier,
    iconoPersonalizado: ImageVector? = null,
) {
    val (fondo, contenido, iconoPorDefecto) = when (tipo) {
        TipoEstadoVisual.POSITIVO -> Triple(
            GymColors.VerdeContenedorOscuro,
            GymColors.VerdeEstado,
            Icons.Rounded.CheckCircle,
        )
        TipoEstadoVisual.ALERTA -> Triple(
            GymColors.AmbarContenedorOscuro,
            GymColors.AmbarAlerta,
            Icons.Rounded.Warning,
        )
        TipoEstadoVisual.NEGATIVO -> Triple(
            GymColors.RojoContenedorOscuro,
            GymColors.RojoEstado,
            Icons.Rounded.Error,
        )
        TipoEstadoVisual.NEUTRO -> Triple(
            GymColors.DoradoContenedor,
            GymColors.DoradoBrillante,
            Icons.Rounded.Info,
        )
    }

    Surface(
        modifier = modifier,
        color = fondo,
        contentColor = contenido,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, contenido.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = iconoPersonalizado ?: iconoPorDefecto,
                contentDescription = texto,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
