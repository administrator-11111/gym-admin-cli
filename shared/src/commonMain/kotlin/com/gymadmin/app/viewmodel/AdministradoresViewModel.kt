package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.services.GymAdminFacade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Proyección segura de un administrador para la capa visual.
 * Excluye explícitamente cualquier referencia a la contraseña.
 */
data class AdminFilaUi(
    val id: Int,
    val nombreCompleto: String,
    val nombreUsuario: String,
    val ultimoInicioSesion: String,
    val activo: Boolean,
    val esSesionActual: Boolean,
)

/**
 * Estado inmutable de la pantalla de administradores.
 */
data class AdministradoresUiState(
    val administradores: List<AdminFilaUi> = emptyList(),
    val totalActivos: Int = 0,
    val usuarioSesionActual: String? = null,
)

/**
 * ViewModel para la visualización de cuentas administrativas registradas en `administradores.csv`.
 */
class AdministradoresViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(construirEstado())
    val uiState: StateFlow<AdministradoresUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
    }

    private fun construirEstado(): AdministradoresUiState {
        val actual = facade.obtenerAdministradorActual()
        val filas = facade.obtenerAdministradores().map { admin ->
            AdminFilaUi(
                id = admin.id,
                nombreCompleto = admin.nombreCompleto,
                nombreUsuario = admin.obtenerNombreUsuario(),
                ultimoInicioSesion = admin.obtenerUltimoInicioSesion() ?: "Sin registros",
                activo = admin.estaActivo(),
                esSesionActual = actual?.id == admin.id,
            )
        }
        return AdministradoresUiState(
            administradores = filas,
            totalActivos = filas.count { it.activo },
            usuarioSesionActual = actual?.obtenerNombreUsuario(),
        )
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (
            evento == EventoSistema.DATOS_CARGADOS ||
            evento == EventoSistema.ADMINISTRADORES_ACTUALIZADOS ||
            evento == EventoSistema.SESION_ACTUALIZADA
        ) {
            _uiState.update { construirEstado() }
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }
}
