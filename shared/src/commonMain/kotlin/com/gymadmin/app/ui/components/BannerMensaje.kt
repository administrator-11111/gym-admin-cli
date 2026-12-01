package com.gymadmin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gymadmin.app.ui.theme.GymColors

/**
 * Banner contextual para informar resultados de operaciones CRUD o errores de validación.
 */
@Composable
fun BannerMensaje(
    mensaje: String,
    esError: Boolean,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fondo = if (esError) GymColors.RojoContenedorOscuro else GymColors.VerdeContenedorOscuro
    val acento = if (esError) GymColors.RojoEstado else GymColors.VerdeEstado
    val icono = if (esError) Icons.Rounded.Error else Icons.Rounded.CheckCircle

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = fondo,
        contentColor = acento,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, acento.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icono,
                contentDescription = if (esError) "Error" else "Confirmación",
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = GymColors.TextoPrincipal,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onCerrar,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cerrar aviso",
                    tint = acento,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
