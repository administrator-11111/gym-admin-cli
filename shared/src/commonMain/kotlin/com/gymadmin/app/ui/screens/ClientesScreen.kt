package com.gymadmin.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymadmin.app.ui.components.BannerMensaje
import com.gymadmin.app.ui.components.CabeceraTabla
import com.gymadmin.app.ui.components.CeldaTexto
import com.gymadmin.app.ui.components.DialogoConfirmarEliminacion
import com.gymadmin.app.ui.components.DialogoFormularioCliente
import com.gymadmin.app.ui.components.EncabezadoPantalla
import com.gymadmin.app.ui.components.EtiquetaEstado
import com.gymadmin.app.ui.components.FilaTabla
import com.gymadmin.app.ui.components.TipoEstadoVisual
import com.gymadmin.app.ui.navigation.Seccion
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.ClientesViewModel
import com.gymadmin.app.viewmodel.FiltroBusquedaCliente
import com.gymadmin.app.viewmodel.FiltroEstadoCliente

/**
 * Pantalla de administración de clientes conectados a `usuarios.csv`.
 * Incluye búsqueda por nombre/ID, filtros de vigencia y acciones CREATE / UPDATE / DELETE.
 */
@Composable
fun ClientesScreen(
    clientesViewModel: ClientesViewModel = viewModel { ClientesViewModel() },
) {
    val state by clientesViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EncabezadoPantalla(
            titulo = Seccion.CLIENTES.titulo,
            descripcion = Seccion.CLIENTES.descripcion,
            icono = Seccion.CLIENTES.icono,
            acciones = {
                Button(
                    onClick = clientesViewModel::abrirDialogoCrear,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GymColors.DoradoPrincipal,
                        contentColor = GymColors.TextoSobreDorado,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Nuevo cliente", fontWeight = FontWeight.SemiBold)
                }
            },
        )

        if (!state.mensajeFeedback.isNullOrBlank()) {
            BannerMensaje(
                mensaje = state.mensajeFeedback.orEmpty(),
                esError = state.esErrorFeedback,
                onCerrar = clientesViewModel::limpiarFeedback,
            )
        }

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
                        onValueChange = clientesViewModel::actualizarBusqueda,
                        label = {
                            val textoAyuda = when (state.filtroBusqueda) {
                                FiltroBusquedaCliente.TODOS -> "Buscar por nombre o ID"
                                FiltroBusquedaCliente.NOMBRE -> "Buscar por nombre completo"
                                FiltroBusquedaCliente.ID -> "Buscar por ID exacto"
                            }
                            Text(textoAyuda)
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (state.consultaBusqueda.isNotEmpty()) {
                                IconButton(onClick = { clientesViewModel.actualizarBusqueda("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Limpiar búsqueda")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )

                    Text(
                        text = "${state.clientesVisibles.size} de ${state.totalRegistrados} clientes",
                        style = MaterialTheme.typography.labelLarge,
                        color = GymColors.DoradoBrillante,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FiltroBusquedaCliente.entries.forEach { modo ->
                            FilterChip(
                                selected = state.filtroBusqueda == modo,
                                onClick = { clientesViewModel.seleccionarFiltroBusqueda(modo) },
                                label = { Text(modo.etiqueta) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GymColors.DoradoContenedor,
                                    selectedLabelColor = GymColors.DoradoBrillante,
                                ),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FiltroEstadoCliente.entries.forEach { estadoFiltro ->
                            FilterChip(
                                selected = state.filtroEstado == estadoFiltro,
                                onClick = { clientesViewModel.seleccionarFiltroEstado(estadoFiltro) },
                                label = { Text(estadoFiltro.etiqueta) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GymColors.DoradoContenedor,
                                    selectedLabelColor = GymColors.DoradoBrillante,
                                ),
                            )
                        }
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
                    CeldaTexto("ID", 0.55f, esCabecera = true)
                    CeldaTexto("Nombre completo", 2.1f, esCabecera = true)
                    CeldaTexto("Suscripción", 1.0f, esCabecera = true)
                    CeldaTexto("Fecha inicio", 1.0f, esCabecera = true)
                    CeldaTexto("Fecha fin", 1.0f, esCabecera = true)
                    CeldaTexto("Estado", 1.05f, esCabecera = true)
                    CeldaTexto("Administrar", 0.9f, esCabecera = true)
                }
                HorizontalDivider(color = GymColors.BordeSutil)

                if (state.clientesVisibles.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No hay clientes que coincidan con el criterio de búsqueda.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = GymColors.TextoSecundario,
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.clientesVisibles, key = { it.id }) { cliente ->
                            val alDia = !cliente.esMoroso()
                            FilaTabla {
                                CeldaTexto("#${cliente.id}", 0.55f, destacado = true)
                                CeldaTexto(cliente.nombreCompleto, 2.1f)
                                CeldaTexto(cliente.obtenerTipoPlan(), 1.0f)
                                CeldaTexto(cliente.obtenerFechaInicio().toString(), 1.0f)
                                CeldaTexto(cliente.obtenerFechaFin().toString(), 1.0f)
                                Box(modifier = Modifier.weight(1.05f)) {
                                    EtiquetaEstado(
                                        texto = if (alDia) "Vigente" else "Vencida",
                                        tipo = if (alDia) TipoEstadoVisual.POSITIVO else TipoEstadoVisual.NEGATIVO,
                                    )
                                }
                                Row(
                                    modifier = Modifier.weight(0.9f),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        onClick = { clientesViewModel.abrirDialogoEditar(cliente) },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Editar cliente ${cliente.nombreCompleto}",
                                            tint = GymColors.DoradoPrincipal,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { clientesViewModel.solicitarEliminacion(cliente) },
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Eliminar cliente ${cliente.nombreCompleto}",
                                            tint = GymColors.RojoEstado,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = GymColors.BordeSutil.copy(alpha = 0.55f))
                        }
                    }
                }
            }
        }
    }

    DialogoFormularioCliente(
        estado = state.formulario,
        onNombreChange = clientesViewModel::actualizarNombreFormulario,
        onPlanChange = clientesViewModel::actualizarPlanFormulario,
        onCostoChange = clientesViewModel::actualizarCostoFormulario,
        onFechaInicioChange = clientesViewModel::actualizarFechaInicioFormulario,
        onFechaFinChange = clientesViewModel::actualizarFechaFinFormulario,
        onRecalcularFechaFin = clientesViewModel::recalcularFechaFinSegunPlan,
        onGuardar = clientesViewModel::guardarFormulario,
        onCancelar = clientesViewModel::cerrarFormulario,
    )

    DialogoConfirmarEliminacion(
        cliente = state.clienteAEliminar,
        onConfirmar = clientesViewModel::confirmarEliminacion,
        onCancelar = clientesViewModel::cancelarEliminacion,
    )
}
