package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.modelos.RegistroLog
import com.gymadmin.app.modelos.TipoAccionLog
import com.gymadmin.app.services.GymAdminFacade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class FiltroCategoriaLog(val etiqueta: String) {
    TODOS("Todos"),
    ACCESOS("Accesos"),
    CLIENTES("Clientes"),
    SEGURIDAD("Seguridad"),
}

/**
 * Estado inmutable de la pantalla de auditoría (`logs.csv`).
 */
data class LogsUiState(
    val logsVisibles: List<RegistroLog> = emptyList(),
    val totalLogs: Int = 0,
    val categoriaSeleccionada: FiltroCategoriaLog = FiltroCategoriaLog.TODOS,
    val consultaBusqueda: String = "",
)

/**
 * ViewModel encargado de exponer y filtrar los registros de auditoría del sistema.
 */
class LogsViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(LogsUiState())
    val uiState: StateFlow<LogsUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
        refrescarLogs()
    }

    fun seleccionarCategoria(categoria: FiltroCategoriaLog) {
        _uiState.update { aplicarFiltros(it.copy(categoriaSeleccionada = categoria)) }
    }

    fun actualizarBusqueda(texto: String) {
        _uiState.update { aplicarFiltros(it.copy(consultaBusqueda = texto)) }
    }

    private fun refrescarLogs() {
        _uiState.update { aplicarFiltros(it) }
    }

    private fun aplicarFiltros(estado: LogsUiState): LogsUiState {
        // Se muestran los eventos más recientes primero para facilitar la auditoría.
        val todos = facade.obtenerLogs().asReversed()
        val porCategoria = when (estado.categoriaSeleccionada) {
            FiltroCategoriaLog.TODOS -> todos
            FiltroCategoriaLog.ACCESOS -> todos.filter {
                it.accion == TipoAccionLog.LOGIN_EXITOSO || it.accion == TipoAccionLog.CIERRE_SESION
            }
            FiltroCategoriaLog.CLIENTES -> todos.filter {
                it.accion == TipoAccionLog.REGISTRAR_CLIENTE ||
                    it.accion == TipoAccionLog.MODIFICAR_CLIENTE ||
                    it.accion == TipoAccionLog.ELIMINAR_CLIENTE
            }
            FiltroCategoriaLog.SEGURIDAD -> todos.filter {
                it.accion == TipoAccionLog.LOGIN_FALLIDO || it.accion == TipoAccionLog.LOGIN_BLOQUEADO
            }
        }
        val consulta = estado.consultaBusqueda.trim()
        val visibles = if (consulta.isEmpty()) {
            porCategoria
        } else {
            porCategoria.filter { log ->
                log.actor.contains(consulta, ignoreCase = true) ||
                    log.detalle.contains(consulta, ignoreCase = true) ||
                    log.accion.etiqueta.contains(consulta, ignoreCase = true) ||
                    log.fecha.contains(consulta, ignoreCase = true)
            }
        }
        return estado.copy(
            logsVisibles = visibles,
            totalLogs = todos.size,
        )
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (evento == EventoSistema.DATOS_CARGADOS || evento == EventoSistema.LOGS_ACTUALIZADOS) {
            refrescarLogs()
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }
}
