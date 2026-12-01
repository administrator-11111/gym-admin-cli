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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymadmin.app.ui.components.CabeceraTabla
import com.gymadmin.app.ui.components.CeldaTexto
import com.gymadmin.app.ui.components.EncabezadoPantalla
import com.gymadmin.app.ui.components.EtiquetaEstado
import com.gymadmin.app.ui.components.FilaTabla
import com.gymadmin.app.ui.components.TarjetaIndicador
import com.gymadmin.app.ui.components.TipoEstadoVisual
import com.gymadmin.app.ui.navigation.Seccion
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.AdministradoresViewModel

/**
 * Pantalla de visualización de cuentas administrativas (`administradores.csv`).
 * No expone contraseñas bajo ninguna circunstancia.
 */
@Composable
fun AdministradoresScreen(
    administradoresViewModel: AdministradoresViewModel = viewModel { AdministradoresViewModel() },
) {
    val state by administradoresViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        EncabezadoPantalla(
            titulo = Seccion.ADMINISTRADORES.titulo,
            descripcion = Seccion.ADMINISTRADORES.descripcion,
            icono = Seccion.ADMINISTRADORES.icono,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TarjetaIndicador(
                titulo = "Administradores registrados",
                valor = state.administradores.size.toString(),
                detalle = "Cuentas cargadas desde administradores.csv",
                icono = Icons.Rounded.AdminPanelSettings,
                modifier = Modifier.weight(1f),
            )
            TarjetaIndicador(
                titulo = "Cuentas activas",
                valor = state.totalActivos.toString(),
                detalle = "Operador actual: ${state.usuarioSesionActual ?: "Sin sesión"}",
                icono = Icons.Rounded.VerifiedUser,
                colorAcento = GymColors.VerdeEstado,
                colorContenedorIcono = GymColors.VerdeContenedorOscuro,
                modifier = Modifier.weight(1f),
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = GymColors.SuperficieElevada),
            border = BorderStroke(1.dp, GymColors.BordeSutil),
            shape = RoundedCornerShape(14.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                CabeceraTabla {
                    CeldaTexto("ID", 0.6f, esCabecera = true)
                    CeldaTexto("Nombre de usuario", 2.0f, esCabecera = true)
                    CeldaTexto("Último inicio de sesión", 1.8f, esCabecera = true)
                    CeldaTexto("Estado", 1.4f, esCabecera = true)
                }
                HorizontalDivider(color = GymColors.BordeSutil)

                if (state.administradores.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No se encontraron administradores registrados.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = GymColors.TextoSecundario,
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.administradores, key = { it.id }) { admin ->
                            FilaTabla {
                                CeldaTexto("#${admin.id}", 0.6f, destacado = true)
                                Column(modifier = Modifier.weight(2.0f).padding(end = 8.dp)) {
                                    Text(
                                        text = admin.nombreUsuario,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GymColors.TextoPrincipal,
                                    )
                                    Text(
                                        text = admin.nombreCompleto,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GymColors.TextoSecundario,
                                    )
                                }
                                CeldaTexto(admin.ultimoInicioSesion, 1.8f)
                                Row(
                                    modifier = Modifier.weight(1.4f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    EtiquetaEstado(
                                        texto = if (admin.activo) "Activo" else "Inactivo",
                                        tipo = if (admin.activo) {
                                            TipoEstadoVisual.POSITIVO
                                        } else {
                                            TipoEstadoVisual.NEGATIVO
                                        },
                                    )
                                    if (admin.esSesionActual) {
                                        EtiquetaEstado(
                                            texto = "En sesión",
                                            tipo = TipoEstadoVisual.NEUTRO,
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
}
