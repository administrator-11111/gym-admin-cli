package com.gymadmin.app.services

import com.gymadmin.app.core.Formateador
import com.gymadmin.app.core.Gestor
import com.gymadmin.app.core.ValidadorDatos
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.interfaces.RepositorioLogs
import com.gymadmin.app.modelos.Administrador
import com.gymadmin.app.modelos.Cliente
import com.gymadmin.app.modelos.RegistroLog
import com.gymadmin.app.modelos.ResumenDashboard
import com.gymadmin.app.modelos.ResumenFinanciero
import com.gymadmin.app.modelos.Suscripcion
import com.gymadmin.app.modelos.TipoAccionLog
import com.gymadmin.app.plataforma.fechaHoraActualDelSistema
import com.gymadmin.app.plataforma.resolverRutaDatos
import com.gymadmin.app.repositories.CsvLogRepository

/**
 * Fachada principal del sistema (Patrón Facade) y emisor de eventos (Patrón Observer).
 *
 * Desacopla a los ViewModels de la persistencia CSV y de la coordinación entre [Gestor],
 * [AuthService], [MetricsService] y [RepositorioLogs], asegurando consistencia entre clientes,
 * administradores, métricas y auditoría en `logs.csv`.
 */
class GymAdminFacade(
    private val repositorioLogs: RepositorioLogs = CsvLogRepository(),
    private val authService: AuthService = AuthService(),
    private val metricsService: MetricsService = MetricsService(),
) {

    private val observadores: MutableSet<ObservadorSistema> = mutableSetOf()
    private var inicializado: Boolean = false

    fun agregarObservador(observador: ObservadorSistema) {
        observadores.add(observador)
    }

    fun eliminarObservador(observador: ObservadorSistema) {
        observadores.remove(observador)
    }

    private fun notificar(vararg eventos: EventoSistema) {
        val copiaObservadores = observadores.toList()
        eventos.forEach { evento ->
            copiaObservadores.forEach { it.onDatosActualizados(evento) }
        }
    }

    /**
     * Inicializa el estado del sistema cargando administradores, clientes y logs desde CSV.
     */
    fun inicializar(
        rutaClientes: String = resolverRutaDatos("usuarios.csv"),
        rutaAdmins: String = resolverRutaDatos("administradores.csv"),
        rutaLogs: String = resolverRutaDatos("logs.csv"),
        forzarRecarga: Boolean = false,
    ): Result<Unit> {
        if (inicializado && !forzarRecarga) {
            return Result.success(Unit)
        }

        Gestor.limpiarUltimoErrorPersistencia()
        Gestor.cargarAdministradores(rutaAdmins)
        val errorAdmins = Gestor.ultimoErrorPersistencia
        if (errorAdmins != null) {
            return Result.failure(IllegalStateException(errorAdmins))
        }

        Gestor.cargarDatos(rutaClientes)
        val errorClientes = Gestor.ultimoErrorPersistencia
        if (errorClientes != null && Gestor.obtenerListaClientes().isEmpty()) {
            return Result.failure(IllegalStateException(errorClientes))
        }

        val cargaLogs = runCatching {
            repositorioLogs.cargarLogs(rutaLogs)
        }
        if (cargaLogs.isFailure) {
            return Result.failure(
                cargaLogs.exceptionOrNull()
                    ?: IllegalStateException("No fue posible cargar el historial de logs.")
            )
        }

        Gestor.hidratarUltimosIniciosSesion(repositorioLogs.obtenerUltimoLoginPorUsuario())
        inicializado = true
        notificar(EventoSistema.DATOS_CARGADOS)
        return Result.success(Unit)
    }

    /**
     * Procesa un intento de inicio de sesión, aplica el bloqueo temporal si corresponde
     * y registra el evento en `logs.csv` sin almacenar contraseñas.
     */
    fun iniciarSesion(usuario: String, clave: String): ResultadoLogin {
        val usuarioSeguro = usuario.trim().ifEmpty { "(vacío)" }
        val resultado = authService.autenticar(usuario, clave)

        when (resultado) {
            is ResultadoLogin.Exito -> {
                registrarEvento(
                    accion = TipoAccionLog.LOGIN_EXITOSO,
                    actor = resultado.administrador.obtenerNombreUsuario(),
                    detalle = "Inicio de sesión exitoso de ${resultado.administrador.nombreCompleto} (ID ${resultado.administrador.id})",
                )
                notificar(
                    EventoSistema.SESION_ACTUALIZADA,
                    EventoSistema.ADMINISTRADORES_ACTUALIZADOS,
                    EventoSistema.LOGS_ACTUALIZADOS,
                )
            }
            is ResultadoLogin.CredencialesInvalidas -> {
                registrarEvento(
                    accion = TipoAccionLog.LOGIN_FALLIDO,
                    actor = usuarioSeguro,
                    detalle = "Intento fallido ${resultado.intentosFallidos} de ${AuthService.MAX_INTENTOS_FALLIDOS}",
                )
                notificar(EventoSistema.LOGS_ACTUALIZADOS)
            }
            ResultadoLogin.Bloqueado -> {
                registrarEvento(
                    accion = TipoAccionLog.LOGIN_BLOQUEADO,
                    actor = usuarioSeguro,
                    detalle = "Acceso bloqueado para esta ejecución tras ${AuthService.MAX_INTENTOS_FALLIDOS} intentos fallidos",
                )
                notificar(EventoSistema.LOGS_ACTUALIZADOS)
            }
            is ResultadoLogin.ErrorValidacion -> Unit
        }
        return resultado
    }

    /**
     * Cierra la sesión del administrador activo y registra el evento en auditoría.
     */
    fun cerrarSesion() {
        val admin = authService.cerrarSesion()
        if (admin != null) {
            registrarEvento(
                accion = TipoAccionLog.CIERRE_SESION,
                actor = admin.obtenerNombreUsuario(),
                detalle = "Cierre de sesión de ${admin.nombreCompleto} (ID ${admin.id})",
            )
            notificar(EventoSistema.SESION_ACTUALIZADA, EventoSistema.LOGS_ACTUALIZADOS)
        } else {
            notificar(EventoSistema.SESION_ACTUALIZADA)
        }
    }

    /**
     * Crea un nuevo cliente validando los campos, generando un ID único y registrando el evento.
     */
    fun crearCliente(
        nombreCompleto: String,
        tipoPlan: String,
        costoTexto: String,
        fechaInicioTexto: String,
        fechaFinTexto: String,
    ): Result<Cliente> {
        val nombreValido = ValidadorDatos.validarNombreCliente(nombreCompleto)
            .getOrElse { return Result.failure(it) }
        val planValido = ValidadorDatos.validarTipoPlan(tipoPlan)
            .getOrElse { return Result.failure(it) }
        val costoValido = ValidadorDatos.validarCosto(costoTexto)
            .getOrElse { return Result.failure(it) }
        val (fechaInicio, fechaFin) = ValidadorDatos.validarRangoFechas(fechaInicioTexto, fechaFinTexto)
            .getOrElse { return Result.failure(it) }

        val nuevoId = Gestor.generarSiguienteClienteId()
        val suscripcion = Suscripcion(planValido, costoValido, fechaInicio, fechaFin)
        val nuevoCliente = Cliente(nuevoId, nombreValido, suscripcion)

        if (!Gestor.inscribirCliente(nuevoCliente)) {
            val mensaje = Gestor.ultimoErrorPersistencia
                ?: "No fue posible inscribir al cliente con ID $nuevoId."
            return Result.failure(IllegalStateException(mensaje))
        }

        registrarEvento(
            accion = TipoAccionLog.REGISTRAR_CLIENTE,
            actor = obtenerActorActual(),
            detalle = "Cliente registrado: ID $nuevoId - $nombreValido ($planValido, vigencia $fechaInicio a $fechaFin)",
        )
        notificar(EventoSistema.CLIENTES_ACTUALIZADOS, EventoSistema.LOGS_ACTUALIZADOS)
        return Result.success(nuevoCliente)
    }

    /**
     * Modifica un cliente existente validando los datos y sincronizando `usuarios.csv` y `logs.csv`.
     */
    fun actualizarCliente(
        id: Int,
        nombreCompleto: String,
        tipoPlan: String,
        costoTexto: String,
        fechaInicioTexto: String,
        fechaFinTexto: String,
    ): Result<Cliente> {
        val existente = Gestor.buscarClientePorId(id)
            ?: return Result.failure(IllegalArgumentException("No existe un cliente con ID $id."))

        val nombreValido = ValidadorDatos.validarNombreCliente(nombreCompleto)
            .getOrElse { return Result.failure(it) }
        val planValido = ValidadorDatos.validarTipoPlan(tipoPlan)
            .getOrElse { return Result.failure(it) }
        val costoValido = ValidadorDatos.validarCosto(costoTexto)
            .getOrElse { return Result.failure(it) }
        val (fechaInicio, fechaFin) = ValidadorDatos.validarRangoFechas(fechaInicioTexto, fechaFinTexto)
            .getOrElse { return Result.failure(it) }

        val suscripcionActualizada = Suscripcion(planValido, costoValido, fechaInicio, fechaFin)
        val clienteActualizado = existente.conDatosActualizados(nombreValido, suscripcionActualizada)

        if (!Gestor.actualizarCliente(clienteActualizado)) {
            val mensaje = Gestor.ultimoErrorPersistencia
                ?: "No fue posible guardar los cambios del cliente ID $id."
            return Result.failure(IllegalStateException(mensaje))
        }

        registrarEvento(
            accion = TipoAccionLog.MODIFICAR_CLIENTE,
            actor = obtenerActorActual(),
            detalle = "Cliente modificado: ID $id - $nombreValido ($planValido, vigencia $fechaInicio a $fechaFin)",
        )
        notificar(EventoSistema.CLIENTES_ACTUALIZADOS, EventoSistema.LOGS_ACTUALIZADOS)
        return Result.success(clienteActualizado)
    }

    /**
     * Elimina un cliente por ID tras confirmación explícita del administrador y registra el evento.
     */
    fun eliminarCliente(id: Int): Result<Cliente> {
        val existente = Gestor.buscarClientePorId(id)
            ?: return Result.failure(IllegalArgumentException("No se encontró el cliente con ID $id."))

        if (!Gestor.quitarCliente(id)) {
            val mensaje = Gestor.ultimoErrorPersistencia
                ?: "No fue posible eliminar al cliente con ID $id."
            return Result.failure(IllegalStateException(mensaje))
        }

        registrarEvento(
            accion = TipoAccionLog.ELIMINAR_CLIENTE,
            actor = obtenerActorActual(),
            detalle = "Cliente eliminado: ID ${existente.id} - ${existente.nombreCompleto} (${existente.obtenerTipoPlan()})",
        )
        notificar(EventoSistema.CLIENTES_ACTUALIZADOS, EventoSistema.LOGS_ACTUALIZADOS)
        return Result.success(existente)
    }

    fun obtenerClientes(): List<Cliente> = Gestor.obtenerListaClientes()

    fun buscarClientesPorNombre(nombre: String): List<Cliente> = Gestor.buscarClientesPorNombre(nombre)

    fun buscarClientesPorId(textoId: String): List<Cliente> = Gestor.buscarClientesPorIdTexto(textoId)

    fun buscarClientesGeneral(criterio: String): List<Cliente> = Gestor.buscarCliente(criterio)

    fun obtenerAdministradores(): List<Administrador> = Gestor.obtenerAdministradores()

    fun obtenerLogs(): List<RegistroLog> = repositorioLogs.obtenerLogs()

    fun obtenerResumenDashboard(): ResumenDashboard = metricsService.obtenerResumenDashboard()

    fun obtenerResumenFinanciero(): ResumenFinanciero = metricsService.obtenerResumenFinanciero()

    fun obtenerAdministradorActual(): Administrador? = authService.administradorActivo

    fun obtenerIntentosFallidos(): Int = authService.intentosFallidos

    fun estaLoginBloqueado(): Boolean = authService.bloqueadoEnEjecucion

    private fun obtenerActorActual(): String =
        authService.administradorActivo?.obtenerNombreUsuario() ?: "sistema"

    private fun registrarEvento(accion: TipoAccionLog, actor: String, detalle: String) {
        val (fecha, hora) = Formateador.formatearFechaHora(fechaHoraActualDelSistema())
        val registro = RegistroLog(
            fecha = fecha,
            hora = hora,
            accion = accion,
            actor = actor,
            detalle = detalle,
        )
        repositorioLogs.registrar(registro)
    }

    companion object {
        /**
         * Instancia única compartida durante la ejecución de la aplicación gráfica.
         */
        val instanciaPorDefecto: GymAdminFacade by lazy { GymAdminFacade() }
    }
}
