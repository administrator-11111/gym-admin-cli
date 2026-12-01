package com.gymadmin.app.modelos

import com.gymadmin.app.interfaces.Imprimible

/**
 * Categoría de evento administrativo registrado en el archivo de auditoría `logs.csv`.
 *
 * @property codigo Identificador persistido en el archivo CSV.
 * @property etiqueta Texto legible para mostrar en la interfaz administrativa.
 */
enum class TipoAccionLog(
    val codigo: String,
    val etiqueta: String,
) {
    LOGIN_EXITOSO("LOGIN_EXITOSO", "Inicio de sesión"),
    LOGIN_FALLIDO("LOGIN_FALLIDO", "Intento fallido"),
    LOGIN_BLOQUEADO("LOGIN_BLOQUEADO", "Acceso bloqueado"),
    CIERRE_SESION("CIERRE_SESION", "Cierre de sesión"),
    REGISTRAR_CLIENTE("REGISTRAR_CLIENTE", "Registro de cliente"),
    MODIFICAR_CLIENTE("MODIFICAR_CLIENTE", "Modificación de cliente"),
    ELIMINAR_CLIENTE("ELIMINAR_CLIENTE", "Eliminación de cliente"),
    SISTEMA("SISTEMA", "Evento de sistema");

    companion object {
        /**
         * Convierte el código textual del CSV al valor correspondiente del enum.
         */
        fun desdeCodigo(codigo: String): TipoAccionLog {
            val limpio = codigo.trim().uppercase()
            return entries.firstOrNull { it.codigo == limpio } ?: SISTEMA
        }
    }
}

/**
 * Representa un registro de auditoría administrativa del gimnasio.
 *
 * No almacena contraseñas ni credenciales sensibles.
 */
class RegistroLog(
    val fecha: String,
    val hora: String,
    val accion: TipoAccionLog,
    val actor: String,
    val detalle: String,
) : Imprimible {

    override fun resumenDatos(): String {
        return "[$fecha $hora] ${accion.etiqueta} | Usuario: $actor | $detalle"
    }

    /**
     * Serializa el registro como una fila CSV escapando comillas dobles en los campos de texto.
     */
    fun toCsvRow(): String {
        val actorSeguro = actor.replace("\"", "'")
        val detalleSeguro = detalle.replace("\"", "'")
        return "$fecha,$hora,${accion.codigo},\"$actorSeguro\",\"$detalleSeguro\""
    }

    companion object {
        const val CABECERA_CSV: String = "Fecha,Hora,Accion,Actor,Detalle"
    }
}
