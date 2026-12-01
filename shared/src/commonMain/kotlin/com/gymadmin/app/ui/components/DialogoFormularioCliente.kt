package com.gymadmin.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymadmin.app.modelos.Suscripcion
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.FormularioClienteState

/**
 * Diálogo modal para registrar un nuevo cliente o modificar uno existente (UPDATE).
 */
@Composable
fun DialogoFormularioCliente(
    estado: FormularioClienteState,
    onNombreChange: (String) -> Unit,
    onPlanChange: (String) -> Unit,
    onCostoChange: (String) -> Unit,
    onFechaInicioChange: (String) -> Unit,
    onFechaFinChange: (String) -> Unit,
    onRecalcularFechaFin: () -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
) {
    if (!estado.abierto) return

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = GymColors.SuperficieElevada,
        icon = {
            Icon(
                imageVector = if (estado.esEdicion) Icons.Rounded.Edit else Icons.Rounded.PersonAdd,
                contentDescription = null,
                tint = GymColors.DoradoPrincipal,
            )
        },
        title = {
            Text(
                text = if (estado.esEdicion) {
                    "Administrar cliente #${estado.clienteId}"
                } else {
                    "Registrar nuevo cliente"
                },
                fontWeight = FontWeight.Bold,
                color = GymColors.TextoPrincipal,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = estado.nombreCompleto,
                    onValueChange = onNombreChange,
                    label = { Text("Nombre completo") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tipo de suscripción",
                        style = MaterialTheme.typography.labelLarge,
                        color = GymColors.TextoSecundario,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Suscripcion.PLANES_VALIDOS.forEach { plan ->
                            val seleccionado = estado.tipoPlan.equals(plan, ignoreCase = true)
                            FilterChip(
                                selected = seleccionado,
                                onClick = { onPlanChange(plan) },
                                label = { Text(plan) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GymColors.DoradoContenedor,
                                    selectedLabelColor = GymColors.DoradoBrillante,
                                ),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = estado.costoTexto,
                    onValueChange = onCostoChange,
                    label = { Text("Costo del plan") },
                    leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = estado.fechaInicioTexto,
                        onValueChange = onFechaInicioChange,
                        label = { Text("Inicio (dd/mm/aaaa)") },
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = estado.fechaFinTexto,
                        onValueChange = onFechaFinChange,
                        label = { Text("Término (dd/mm/aaaa)") },
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onRecalcularFechaFin) {
                        Icon(
                            imageVector = Icons.Rounded.Autorenew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Calcular término según plan")
                    }
                }

                if (!estado.errorFormulario.isNullOrBlank()) {
                    Text(
                        text = estado.errorFormulario,
                        style = MaterialTheme.typography.bodySmall,
                        color = GymColors.RojoEstado,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onGuardar,
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(if (estado.esEdicion) "Guardar cambios" else "Registrar cliente")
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
