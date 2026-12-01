package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.modelos.ResumenFinanciero
import com.gymadmin.app.services.GymAdminFacade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Estado inmutable de la sección de métricas financieras.
 */
data class MetricasUiState(
    val resumen: ResumenFinanciero,
)

/**
 * ViewModel para las estadísticas financieras y de morosidad del gimnasio.
 */
class MetricasViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(MetricasUiState(facade.obtenerResumenFinanciero()))
    val uiState: StateFlow<MetricasUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (evento == EventoSistema.DATOS_CARGADOS || evento == EventoSistema.CLIENTES_ACTUALIZADOS) {
            _uiState.update { it.copy(resumen = facade.obtenerResumenFinanciero()) }
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }
}
