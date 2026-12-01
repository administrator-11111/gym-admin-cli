package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymadmin.app.core.Formateador
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.modelos.ResumenDashboard
import com.gymadmin.app.plataforma.fechaHoraActualDelSistema
import com.gymadmin.app.services.GymAdminFacade
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Estado inmutable del Dashboard principal.
 */
data class DashboardUiState(
    val resumen: ResumenDashboard,
    val horaActual: String,
    val fechaActual: String,
)

/**
 * ViewModel del Dashboard.
 *
 * Mantiene sincronizados los indicadores reales calculados por [GymAdminFacade] y actualiza
 * el reloj del sistema cada segundo mediante corrutinas multiplataforma.
 */
class DashboardViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(crearEstadoInicial())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
        iniciarReloj()
    }

    private fun crearEstadoInicial(): DashboardUiState {
        val (fecha, hora) = Formateador.formatearFechaHora(fechaHoraActualDelSistema())
        return DashboardUiState(
            resumen = facade.obtenerResumenDashboard(),
            horaActual = hora,
            fechaActual = fecha,
        )
    }

    private fun iniciarReloj() {
        viewModelScope.launch {
            while (isActive) {
                val (fecha, hora) = Formateador.formatearFechaHora(fechaHoraActualDelSistema())
                _uiState.update { it.copy(horaActual = hora, fechaActual = fecha) }
                delay(1000L)
            }
        }
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (
            evento == EventoSistema.DATOS_CARGADOS ||
            evento == EventoSistema.CLIENTES_ACTUALIZADOS ||
            evento == EventoSistema.ADMINISTRADORES_ACTUALIZADOS
        ) {
            _uiState.update { it.copy(resumen = facade.obtenerResumenDashboard()) }
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }
}
