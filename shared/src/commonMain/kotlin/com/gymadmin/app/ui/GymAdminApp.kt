package com.gymadmin.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymadmin.app.ui.navigation.BarraNavegacion
import com.gymadmin.app.ui.navigation.Seccion
import com.gymadmin.app.ui.screens.AdministradoresScreen
import com.gymadmin.app.ui.screens.ClientesScreen
import com.gymadmin.app.ui.screens.DashboardScreen
import com.gymadmin.app.ui.screens.LoginScreen
import com.gymadmin.app.ui.screens.LogsScreen
import com.gymadmin.app.ui.screens.MetricasScreen
import com.gymadmin.app.ui.theme.GymAdminTheme
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.AppViewModel

private class GymAdminViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}

/**
 * Raíz visual multiplataforma de GymAdmin.
 *
 * Garantiza que exista un [ViewModelStoreOwner] disponible en `LocalViewModelStoreOwner`
 * (necesario en entornos como Compose Desktop) y delega el flujo visual a [GymAdminAppContenido].
 */
@Composable
fun GymAdminApp() {
    val ownerExistente = LocalViewModelStoreOwner.current
    if (ownerExistente != null) {
        GymAdminAppContenido()
    } else {
        val ownerPropio = remember { GymAdminViewModelStoreOwner() }
        DisposableEffect(ownerPropio) {
            onDispose { ownerPropio.viewModelStore.clear() }
        }
        CompositionLocalProvider(LocalViewModelStoreOwner provides ownerPropio) {
            GymAdminAppContenido()
        }
    }
}

@Composable
private fun GymAdminAppContenido(
    appViewModel: AppViewModel = viewModel { AppViewModel() },
) {
    val state by appViewModel.uiState.collectAsStateWithLifecycle()

    GymAdminTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = GymColors.FondoNegro,
        ) {
            when {
                state.inicializando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            CircularProgressIndicator(color = GymColors.DoradoPrincipal)
                            Text(
                                text = "Cargando datos del sistema...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GymColors.TextoSecundario,
                            )
                        }
                    }
                }

                !state.errorInicializacion.isNullOrBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Error al inicializar GymAdmin",
                                style = MaterialTheme.typography.titleLarge,
                                color = GymColors.RojoEstado,
                            )
                            Text(
                                text = state.errorInicializacion.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = GymColors.TextoSecundario,
                            )
                            Button(onClick = { appViewModel.inicializarSistema(forzarRecarga = true) }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                state.administradorActual == null -> {
                    LoginScreen()
                }

                else -> {
                    val admin = state.administradorActual ?: return@Surface
                    Row(modifier = Modifier.fillMaxSize()) {
                        BarraNavegacion(
                            seccionActual = state.seccionActual,
                            administradorActual = admin,
                            onSeleccionar = appViewModel::seleccionarSeccion,
                            onCerrarSesion = appViewModel::cerrarSesion,
                        )
                        VerticalDivider(color = GymColors.BordeSutil)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(GymColors.FondoNegro),
                        ) {
                            when (state.seccionActual) {
                                Seccion.DASHBOARD -> DashboardScreen()
                                Seccion.CLIENTES -> ClientesScreen()
                                Seccion.ADMINISTRADORES -> AdministradoresScreen()
                                Seccion.LOGS -> LogsScreen()
                                Seccion.METRICAS -> MetricasScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
