package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.modelos.Cliente
import com.gymadmin.app.modelos.Fecha
import com.gymadmin.app.modelos.Suscripcion
import com.gymadmin.app.services.GymAdminFacade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class FiltroBusquedaCliente(val etiqueta: String) {
    TODOS("Nombre o ID"),
    NOMBRE("Solo nombre"),
    ID("Solo ID"),
}

enum class FiltroEstadoCliente(val etiqueta: String) {
    TODOS("Todos"),
    VIGENTES("Vigentes"),
    VENCIDAS("Vencidas"),
}

/**
 * Estado del formulario modal para registrar o editar un cliente.
 */
data class FormularioClienteState(
    val abierto: Boolean = false,
    val esEdicion: Boolean = false,
    val clienteId: Int? = null,
    val nombreCompleto: String = "",
    val tipoPlan: String = "Mensual",
    val costoTexto: String = "25000",
    val fechaInicioTexto: String = "",
    val fechaFinTexto: String = "",
    val errorFormulario: String? = null,
)

/**
 * Estado inmutable de la sección de administración de clientes.
 */
data class ClientesUiState(
    val clientesVisibles: List<Cliente> = emptyList(),
    val totalRegistrados: Int = 0,
    val consultaBusqueda: String = "",
    val filtroBusqueda: FiltroBusquedaCliente = FiltroBusquedaCliente.TODOS,
    val filtroEstado: FiltroEstadoCliente = FiltroEstadoCliente.TODOS,
    val formulario: FormularioClienteState = FormularioClienteState(),
    val clienteAEliminar: Cliente? = null,
    val mensajeFeedback: String? = null,
    val esErrorFeedback: Boolean = false,
)

/**
 * ViewModel para la gestión individual y masiva de clientes (`usuarios.csv`).
 *
 * Centraliza las búsquedas por nombre o ID, los filtros de estado de suscripción,
 * la creación, actualización (UPDATE) y eliminación (DELETE) con confirmación.
 */
class ClientesViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(ClientesUiState())
    val uiState: StateFlow<ClientesUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
        refrescarLista()
    }

    fun actualizarBusqueda(texto: String) {
        _uiState.update { aplicarFiltros(it.copy(consultaBusqueda = texto)) }
    }

    fun seleccionarFiltroBusqueda(filtro: FiltroBusquedaCliente) {
        _uiState.update { aplicarFiltros(it.copy(filtroBusqueda = filtro)) }
    }

    fun seleccionarFiltroEstado(filtro: FiltroEstadoCliente) {
        _uiState.update { aplicarFiltros(it.copy(filtroEstado = filtro)) }
    }

    fun abrirDialogoCrear() {
        val inicio = Fecha()
        val fin = Suscripcion.calcularFechaFinDesde(inicio, "Mensual")
        _uiState.update {
            it.copy(
                formulario = FormularioClienteState(
                    abierto = true,
                    esEdicion = false,
                    clienteId = null,
                    nombreCompleto = "",
                    tipoPlan = "Mensual",
                    costoTexto = "25000",
                    fechaInicioTexto = inicio.toString(),
                    fechaFinTexto = fin.toString(),
                    errorFormulario = null,
                ),
            )
        }
    }

    fun abrirDialogoEditar(cliente: Cliente) {
        val costoEntero = cliente.obtenerCostoSuscripcion()
        val costoTexto = if (costoEntero % 1.0 == 0.0) {
            costoEntero.toLong().toString()
        } else {
            costoEntero.toString()
        }
        _uiState.update {
            it.copy(
                formulario = FormularioClienteState(
                    abierto = true,
                    esEdicion = true,
                    clienteId = cliente.id,
                    nombreCompleto = cliente.nombreCompleto,
                    tipoPlan = cliente.obtenerTipoPlan(),
                    costoTexto = costoTexto,
                    fechaInicioTexto = cliente.obtenerFechaInicio().toString(),
                    fechaFinTexto = cliente.obtenerFechaFin().toString(),
                    errorFormulario = null,
                ),
            )
        }
    }

    fun cerrarFormulario() {
        _uiState.update { it.copy(formulario = FormularioClienteState()) }
    }

    fun actualizarNombreFormulario(valor: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(nombreCompleto = valor, errorFormulario = null))
        }
    }

    fun actualizarPlanFormulario(plan: String) {
        _uiState.update { estado ->
            val form = estado.formulario
            val nuevaFechaFin = runCatching {
                val inicio = Fecha.desdeString(form.fechaInicioTexto)
                Suscripcion.calcularFechaFinDesde(inicio, plan).toString()
            }.getOrElse { form.fechaFinTexto }

            val nuevoCosto = if (!form.esEdicion) {
                when (plan) {
                    "Mensual" -> "25000"
                    "Trimestral" -> "70000"
                    "Anual" -> "190000"
                    else -> form.costoTexto
                }
            } else {
                form.costoTexto
            }

            estado.copy(
                formulario = form.copy(
                    tipoPlan = plan,
                    costoTexto = nuevoCosto,
                    fechaFinTexto = nuevaFechaFin,
                    errorFormulario = null,
                ),
            )
        }
    }

    fun actualizarCostoFormulario(valor: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(costoTexto = valor, errorFormulario = null))
        }
    }

    fun actualizarFechaInicioFormulario(valor: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(fechaInicioTexto = valor, errorFormulario = null))
        }
    }

    fun actualizarFechaFinFormulario(valor: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(fechaFinTexto = valor, errorFormulario = null))
        }
    }

    fun recalcularFechaFinSegunPlan() {
        _uiState.update { estado ->
            val form = estado.formulario
            val resultado = runCatching {
                val inicio = Fecha.desdeString(form.fechaInicioTexto)
                Suscripcion.calcularFechaFinDesde(inicio, form.tipoPlan).toString()
            }
            if (resultado.isSuccess) {
                estado.copy(
                    formulario = form.copy(
                        fechaFinTexto = resultado.getOrThrow(),
                        errorFormulario = null,
                    ),
                )
            } else {
                estado.copy(
                    formulario = form.copy(
                        errorFormulario = "Ingresa una fecha de inicio válida (dd/mm/aaaa) antes de calcular el término.",
                    ),
                )
            }
        }
    }

    fun guardarFormulario() {
        val form = _uiState.value.formulario
        val resultado = if (form.esEdicion && form.clienteId != null) {
            facade.actualizarCliente(
                id = form.clienteId,
                nombreCompleto = form.nombreCompleto,
                tipoPlan = form.tipoPlan,
                costoTexto = form.costoTexto,
                fechaInicioTexto = form.fechaInicioTexto,
                fechaFinTexto = form.fechaFinTexto,
            )
        } else {
            facade.crearCliente(
                nombreCompleto = form.nombreCompleto,
                tipoPlan = form.tipoPlan,
                costoTexto = form.costoTexto,
                fechaInicioTexto = form.fechaInicioTexto,
                fechaFinTexto = form.fechaFinTexto,
            )
        }

        if (resultado.isSuccess) {
            val cliente = resultado.getOrThrow()
            val mensaje = if (form.esEdicion) {
                "Cliente #${cliente.id} (${cliente.nombreCompleto}) actualizado correctamente."
            } else {
                "Cliente #${cliente.id} (${cliente.nombreCompleto}) registrado correctamente."
            }
            _uiState.update { estado ->
                aplicarFiltros(
                    estado.copy(
                        formulario = FormularioClienteState(),
                        mensajeFeedback = mensaje,
                        esErrorFeedback = false,
                    ),
                )
            }
        } else {
            _uiState.update { estado ->
                estado.copy(
                    formulario = estado.formulario.copy(
                        errorFormulario = resultado.exceptionOrNull()?.message
                            ?: "No se pudo guardar el registro del cliente.",
                    ),
                )
            }
        }
    }

    fun solicitarEliminacion(cliente: Cliente) {
        _uiState.update { it.copy(clienteAEliminar = cliente) }
    }

    fun cancelarEliminacion() {
        _uiState.update { it.copy(clienteAEliminar = null) }
    }

    fun confirmarEliminacion() {
        val cliente = _uiState.value.clienteAEliminar ?: return
        val resultado = facade.eliminarCliente(cliente.id)
        if (resultado.isSuccess) {
            _uiState.update { estado ->
                aplicarFiltros(
                    estado.copy(
                        clienteAEliminar = null,
                        mensajeFeedback = "Cliente #${cliente.id} (${cliente.nombreCompleto}) eliminado del sistema.",
                        esErrorFeedback = false,
                    ),
                )
            }
        } else {
            _uiState.update { estado ->
                estado.copy(
                    clienteAEliminar = null,
                    mensajeFeedback = resultado.exceptionOrNull()?.message
                        ?: "No fue posible eliminar el cliente seleccionado.",
                    esErrorFeedback = true,
                )
            }
        }
    }

    fun limpiarFeedback() {
        _uiState.update { it.copy(mensajeFeedback = null, esErrorFeedback = false) }
    }

    private fun refrescarLista() {
        _uiState.update { aplicarFiltros(it) }
    }

    private fun aplicarFiltros(estado: ClientesUiState): ClientesUiState {
        val todos = facade.obtenerClientes()
        val filtradosPorTexto = when (estado.filtroBusqueda) {
            FiltroBusquedaCliente.TODOS -> facade.buscarClientesGeneral(estado.consultaBusqueda)
            FiltroBusquedaCliente.NOMBRE -> facade.buscarClientesPorNombre(estado.consultaBusqueda)
            FiltroBusquedaCliente.ID -> facade.buscarClientesPorId(estado.consultaBusqueda)
        }
        val filtradosPorEstado = when (estado.filtroEstado) {
            FiltroEstadoCliente.TODOS -> filtradosPorTexto
            FiltroEstadoCliente.VIGENTES -> filtradosPorTexto.filter { !it.esMoroso() }
            FiltroEstadoCliente.VENCIDAS -> filtradosPorTexto.filter { it.esMoroso() }
        }
        return estado.copy(
            clientesVisibles = filtradosPorEstado,
            totalRegistrados = todos.size,
        )
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (evento == EventoSistema.DATOS_CARGADOS || evento == EventoSistema.CLIENTES_ACTUALIZADOS) {
            refrescarLista()
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }
}
