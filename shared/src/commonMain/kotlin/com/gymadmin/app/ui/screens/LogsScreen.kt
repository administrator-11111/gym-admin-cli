package com.gymadmin.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymadmin.app.modelos.TipoAccionLog
import com.gymadmin.app.ui.components.CabeceraTabla
import com.gymadmin.app.ui.components.CeldaTexto
import com.gymadmin.app.ui.components.EncabezadoPantalla
import com.gymadmin.app.ui.components.EtiquetaEstado
import com.gymadmin.app.ui.components.FilaTabla
import com.gymadmin.app.ui.components.TipoEstadoVisual
import com.gymadmin.app.ui.navigation.Seccion
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.FiltroCategoriaLog
import com.gymadmin.app.viewmodel.LogsViewModel

/**
 * Pantalla de consulta de auditoría administrativa (`logs.csv`).
 */
@Composable
fun LogsScreen(
    logsViewModel: LogsViewModel = viewModel { LogsViewModel() },
) {
    val state by logsViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EncabezadoPantalla(
            titulo = Seccion.LOGS.titulo,
            descripcion = Seccion.LOGS.descripcion,
            icono = Seccion.LOGS.icono,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GymColors.SuperficieElevada),
            border = BorderStroke(1.dp, GymColors.BordeSutil),
            shape = RoundedCornerShape(14.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = state.consultaBusqueda,
                        onValueChange = logsViewModel::actualizarBusqueda,
                        label = { Text("Filtrar por usuario, fecha o detalle") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.consultaBusqueda.isNotEmpty()) {
                                IconButton(onClick = { logsViewModel.actualizarBusqueda("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Limpiar filtro")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${state.logsVisibles.size} de ${state.totalLogs} eventos",
                        style = MaterialTheme.typography.labelLarge,
                        color = GymColors.DoradoBrillante,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FiltroCategoriaLog.entries.forEach { categoria ->
                        FilterChip(
                            selected = state.categoriaSeleccionada == categoria,
                            onClick = { logsViewModel.seleccionarCategoria(categoria) },
                            label = { Text(categoria.etiqueta) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GymColors.DoradoContenedor,
                                selectedLabelColor = GymColors.DoradoBrillante,
                            ),
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = GymColors.SuperficieElevada),
            border = BorderStroke(1.dp, GymColors.BordeSutil),
            shape = RoundedCornerShape(14.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                CabeceraTabla {
                    CeldaTexto("Fecha", 0.9f, esCabecera = true)
                    CeldaTexto("Hora", 0.8f, esCabecera = true)
                    CeldaTexto("Acción", 1.55f, esCabecera = true)
                    CeldaTexto("Usuario", 1.0f, esCabecera = true)
                    CeldaTexto("Detalle", 2.4f, esCabecera = true)
                }
                HorizontalDivider(color = GymColors.BordeSutil)

                if (state.logsVisibles.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No hay eventos registrados para el filtro seleccionado.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = GymColors.TextoSecundario,
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(state.logsVisibles) { indice, log ->
                            val (tipoEstado, iconoAccion) = when (log.accion) {
                                TipoAccionLog.LOGIN_EXITOSO -> TipoEstadoVisual.POSITIVO to Icons.AutoMirrored.Rounded.Login
                                TipoAccionLog.CIERRE_SESION -> TipoEstadoVisual.NEUTRO to Icons.AutoMirrored.Rounded.Logout
                                TipoAccionLog.LOGIN_FALLIDO -> TipoEstadoVisual.ALERTA to Icons.Rounded.Warning
                                TipoAccionLog.LOGIN_BLOQUEADO -> TipoEstadoVisual.NEGATIVO to Icons.Rounded.Shield
                                TipoAccionLog.REGISTRAR_CLIENTE -> TipoEstadoVisual.POSITIVO to Icons.Rounded.PersonAdd
                                TipoAccionLog.MODIFICAR_CLIENTE -> TipoEstadoVisual.NEUTRO to Icons.Rounded.Edit
                                TipoAccionLog.ELIMINAR_CLIENTE -> TipoEstadoVisual.NEGATIVO to Icons.Rounded.Delete
                                TipoAccionLog.SISTEMA -> TipoEstadoVisual.NEUTRO to null
                            }

                            FilaTabla {
                                CeldaTexto(log.fecha, 0.9f)
                                CeldaTexto(log.hora, 0.8f)
                                Box(modifier = Modifier.weight(1.55f).padding(end = 8.dp)) {
                                    EtiquetaEstado(
                                        texto = log.accion.etiqueta,
                                        tipo = tipoEstado,
                                        iconoPersonalizado = iconoAccion,
                                    )
                                }
                                CeldaTexto(log.actor, 1.0f, destacado = true)
                                CeldaTexto(log.detalle, 2.4f, maxLineas = 2)
                            }
                            if (indice < state.logsVisibles.lastIndex) {
                                HorizontalDivider(color = GymColors.BordeSutil.copy(alpha = 0.55f))
                            }
                        }
                    }
                }
            }
        }
    }
}
