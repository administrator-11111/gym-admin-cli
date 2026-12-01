package com.gymadmin.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymadmin.app.modelos.Cliente
import com.gymadmin.app.ui.theme.GymColors

/**
 * Diálogo de confirmación previo a eliminar un cliente de forma permanente.
 */
@Composable
fun DialogoConfirmarEliminacion(
    cliente: Cliente?,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    if (cliente == null) return

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = GymColors.SuperficieElevada,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = "Confirmar eliminación",
                tint = GymColors.RojoEstado,
                modifier = Modifier.size(30.dp),
            )
        },
        title = {
            Text(
                text = "Confirmar eliminación",
                fontWeight = FontWeight.Bold,
                color = GymColors.TextoPrincipal,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Esta acción eliminará al cliente seleccionado del registro y actualizará el archivo usuarios.csv.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GymColors.TextoSecundario,
                )
                Text(
                    text = "ID #${cliente.id} - ${cliente.nombreCompleto} (Plan ${cliente.obtenerTipoPlan()})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GymColors.DoradoBrillante,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GymColors.RojoEstado,
                    contentColor = GymColors.TextoPrincipal,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Eliminar cliente")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCancelar,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Cancelar")
            }
        },
    )
}
