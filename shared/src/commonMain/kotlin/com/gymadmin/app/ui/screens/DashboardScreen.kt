package com.gymadmin.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymadmin.app.core.Formateador
import com.gymadmin.app.ui.components.CabeceraTabla
import com.gymadmin.app.ui.components.CeldaTexto
import com.gymadmin.app.ui.components.EncabezadoPantalla
import com.gymadmin.app.ui.components.FilaTabla
import com.gymadmin.app.ui.components.TarjetaIndicador
import com.gymadmin.app.ui.navigation.Seccion
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.DashboardViewModel

/**
 * Dashboard principal con estadísticas reales del gimnasio y reloj del sistema en vivo.
 */
@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel = viewModel { DashboardViewModel() },
) {
    val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val resumen = state.resumen

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        EncabezadoPantalla(
            titulo = Seccion.DASHBOARD.titulo,
            descripcion = Seccion.DASHBOARD.descripcion,
            icono = Seccion.DASHBOARD.icono,
            acciones = {
                Surface(
                    color = GymColors.SuperficieElevada,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GymColors.BordeSutil),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Hora del sistema",
                            tint = GymColors.DoradoPrincipal,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = state.horaActual,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GymColors.DoradoBrillante,
                            )
                            Text(
                                text = state.fechaActual,
                                style = MaterialTheme.typography.labelSmall,
                                color = GymColors.TextoSecundario,
                            )
                        }
                    }
                }
            },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TarjetaIndicador(
                titulo = "Total usuarios registrados",
                valor = resumen.totalUsuarios.toString(),
                detalle = "${resumen.totalClientes} clientes y ${resumen.totalAdministradores} administradores",
                icono = Icons.Rounded.Group,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Usuarios activos",
                valor = resumen.usuariosActivos.toString(),
                detalle = "Clientes vigentes y administradores activos",
                icono = Icons.Rounded.VerifiedUser,
                colorAcento = GymColors.VerdeEstado,
                colorContenedorIcono = GymColors.VerdeContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Usuarios inactivos",
                valor = resumen.usuariosInactivos.toString(),
                detalle = "Socios vencidos o cuentas inactivas",
                icono = Icons.Rounded.PersonOff,
                colorAcento = GymColors.RojoEstado,
                colorContenedorIcono = GymColors.RojoContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TarjetaIndicador(
                titulo = "Suscripciones activas",
                valor = resumen.suscripcionesActivas.toString(),
                detalle = "Planes con fecha de término vigente",
                icono = Icons.Rounded.CardMembership,
                colorAcento = GymColors.VerdeEstado,
                colorContenedorIcono = GymColors.VerdeContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Suscripciones inactivas",
                valor = resumen.suscripcionesInactivas.toString(),
                detalle = "Planes vencidos pendientes de renovación",
                icono = Icons.Rounded.EventBusy,
                colorAcento = GymColors.AmbarAlerta,
                colorContenedorIcono = GymColors.AmbarContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GymColors.SuperficieElevada),
            border = BorderStroke(1.dp, GymColors.BordeSutil),
            shape = RoundedCornerShape(14.dp),
        ) {
            Column {
                Text(
                    text = "Distribución real por plan contratado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GymColors.TextoPrincipal,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = GymColors.BordeSutil)
                CabeceraTabla {
                    CeldaTexto("Plan", 1.5f, esCabecera = true)
                    CeldaTexto("Clientes", 1f, esCabecera = true)
                    CeldaTexto("Vigentes", 1f, esCabecera = true)
                    CeldaTexto("Vencidas", 1f, esCabecera = true)
                    CeldaTexto("Valor nominal", 1.2f, esCabecera = true)
                }
                HorizontalDivider(color = GymColors.BordeSutil)
                if (resumen.desglosePlanes.isEmpty()) {
                    Text(
                        text = "No existen suscripciones registradas en usuarios.csv.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GymColors.TextoSecundario,
                        modifier = Modifier.padding(18.dp),
                    )
                } else {
                    resumen.desglosePlanes.forEachIndexed { index, plan ->
                        FilaTabla {
                            CeldaTexto(plan.tipoPlan, 1.5f, destacado = true)
                            CeldaTexto(plan.cantidadClientes.toString(), 1f)
                            CeldaTexto(plan.clientesAlDia.toString(), 1f)
                            CeldaTexto(plan.clientesMorosos.toString(), 1f)
                            CeldaTexto(Formateador.formatearMoneda(plan.montoNominal), 1.2f)
                        }
                        if (index < resumen.desglosePlanes.lastIndex) {
                            HorizontalDivider(color = GymColors.BordeSutil.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }
}
