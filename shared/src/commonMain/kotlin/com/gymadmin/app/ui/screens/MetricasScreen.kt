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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.ReportProblem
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
import com.gymadmin.app.viewmodel.MetricasViewModel

/**
 * Pantalla de métricas financieras y control de morosidad calculados con datos reales.
 */
@Composable
fun MetricasScreen(
    metricasViewModel: MetricasViewModel = viewModel { MetricasViewModel() },
) {
    val state by metricasViewModel.uiState.collectAsStateWithLifecycle()
    val resumen = state.resumen
    val sinClientes = resumen.totalClientes == 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        EncabezadoPantalla(
            titulo = Seccion.METRICAS.titulo,
            descripcion = Seccion.METRICAS.descripcion,
            icono = Seccion.METRICAS.icono,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TarjetaIndicador(
                titulo = "Total de clientes registrados",
                valor = resumen.totalClientes.toString(),
                detalle = "Socios contabilizados en usuarios.csv",
                icono = Icons.Rounded.Group,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Clientes al día",
                valor = resumen.clientesAlDia.toString(),
                detalle = "Suscripciones con vigencia activa",
                icono = Icons.Rounded.CheckCircle,
                colorAcento = GymColors.VerdeEstado,
                colorContenedorIcono = GymColors.VerdeContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Clientes morosos",
                valor = resumen.clientesMorosos.toString(),
                detalle = "Suscripciones vencidas a la fecha actual",
                icono = Icons.Rounded.ReportProblem,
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
                titulo = "Tasa de morosidad",
                valor = if (sinClientes) {
                    "No disponible"
                } else {
                    Formateador.formatearPorcentaje(resumen.tasaMorosidad)
                },
                detalle = "(Clientes morosos / Total de clientes) x 100",
                icono = Icons.Rounded.Percent,
                colorAcento = GymColors.AmbarAlerta,
                colorContenedorIcono = GymColors.AmbarContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Recaudación total acumulada",
                valor = Formateador.formatearMoneda(resumen.recaudacionAcumulada),
                detalle = "Suma nominal de costos de suscripción registrados",
                icono = Icons.Rounded.AccountBalanceWallet,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Ticket promedio por socio",
                valor = if (sinClientes) {
                    "No disponible"
                } else {
                    Formateador.formatearMoneda(resumen.ticketPromedio)
                },
                detalle = "Recaudación acumulada / Total de clientes",
                icono = Icons.Rounded.Paid,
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
                    text = "Resumen financiero por tipo de plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = GymColors.TextoPrincipal,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = GymColors.BordeSutil)
                CabeceraTabla {
                    CeldaTexto("Plan", 1.5f, esCabecera = true)
                    CeldaTexto("Socios", 1f, esCabecera = true)
                    CeldaTexto("Al día", 1f, esCabecera = true)
                    CeldaTexto("Morosos", 1f, esCabecera = true)
                    CeldaTexto("Monto acumulado", 1.3f, esCabecera = true)
                }
                HorizontalDivider(color = GymColors.BordeSutil)
                if (resumen.desglosePlanes.isEmpty()) {
                    Text(
                        text = "No hay registros suficientes para calcular el desglose por plan.",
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
                            CeldaTexto(Formateador.formatearMoneda(plan.montoNominal), 1.3f)
                        }
                        if (index < resumen.desglosePlanes.lastIndex) {
                            HorizontalDivider(color = GymColors.BordeSutil.copy(alpha = 0.55f))
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = GymColors.DoradoContenedor.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GymColors.DoradoPrincipal.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Nota sobre fuente de datos",
                    tint = GymColors.DoradoBrillante,
                    modifier = Modifier.size(20.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Criterio de cálculo y alcance de datos reales",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = GymColors.DoradoBrillante,
                    )
                    Text(
                        text = resumen.notaFuenteDatos,
                        style = MaterialTheme.typography.bodySmall,
                        color = GymColors.TextoPrincipal,
                    )
                }
            }
        }
    }
}
