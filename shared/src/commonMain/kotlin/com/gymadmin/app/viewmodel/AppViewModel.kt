package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.modelos.Administrador
import com.gymadmin.app.services.GymAdminFacade
import com.gymadmin.app.ui.navigation.Seccion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Estado global de navegación y sesión de la aplicación.
 */
data class AppUiState(
    val inicializando: Boolean = true,
    val errorInicializacion: String? = null,
    val administradorActual: Administrador? = null,
    val seccionActual: Seccion = Seccion.DASHBOARD,
)

/**
 * ViewModel raíz encargado de coordinar la carga inicial, la sesión activa
 * y la sección seleccionada dentro del panel principal.
 */
class AppViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
        inicializarSistema()
    }

    fun inicializarSistema(forzarRecarga: Boolean = false) {
        _uiState.update { it.copy(inicializando = true, errorInicializacion = null) }
        val resultado = facade.inicializar(forzarRecarga = forzarRecarga)
        _uiState.update { estado ->
            if (resultado.isSuccess) {
                estado.copy(
                    inicializando = false,
                    errorInicializacion = null,
                    administradorActual = facade.obtenerAdministradorActual(),
                )
            } else {
                estado.copy(
                    inicializando = false,
                    errorInicializacion = resultado.exceptionOrNull()?.message
                        ?: "Error inesperado al cargar los datos del sistema.",
                )
            }
        }
    }

    fun seleccionarSeccion(seccion: Seccion) {
        _uiState.update { it.copy(seccionActual = seccion) }
    }

    fun cerrarSesion() {
        facade.cerrarSesion()
        _uiState.update {
            it.copy(
                administradorActual = null,
                seccionActual = Seccion.DASHBOARD,
            )
        }
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (evento == EventoSistema.SESION_ACTUALIZADA || evento == EventoSistema.DATOS_CARGADOS) {
            _uiState.update { estado ->
                val admin = facade.obtenerAdministradorActual()
                estado.copy(
                    administradorActual = admin,
                    seccionActual = if (admin == null) Seccion.DASHBOARD else estado.seccionActual,
                )
            }
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }
}
