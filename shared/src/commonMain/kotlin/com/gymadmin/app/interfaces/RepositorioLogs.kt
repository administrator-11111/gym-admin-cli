package com.gymadmin.app.interfaces

import com.gymadmin.app.modelos.RegistroLog

/**
 * Contrato multiplataforma para la persistencia y consulta de logs administrativos.
 */
interface RepositorioLogs {

    /**
     * Carga los registros desde el origen persistente configurado o desde [rutaArchivo] si se especifica.
     */
    fun cargarLogs(rutaArchivo: String? = null): List<RegistroLog>

    /**
     * Persiste un nuevo evento administrativo y lo incorpora al historial en memoria.
     */
    fun registrar(registro: RegistroLog): Result<Unit>

    /**
     * Devuelve los registros cargados en orden cronológico.
     */
    fun obtenerLogs(): List<RegistroLog>

    /**
     * Devuelve la marca de tiempo más reciente de inicio de sesión exitoso indexada por usuario.
     */
    fun obtenerUltimoLoginPorUsuario(): Map<String, String>

    /**
     * Redirige la ruta de persistencia y limpia el estado en memoria para pruebas aisladas.
     */
    fun reiniciarParaPruebas(rutaArchivo: String)
}
