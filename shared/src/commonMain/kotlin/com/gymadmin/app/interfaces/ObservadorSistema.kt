package com.gymadmin.app.interfaces

/**
 * Eventos emitidos por el núcleo del sistema cuando cambia el estado compartido.
 */
enum class EventoSistema {
    DATOS_CARGADOS,
    CLIENTES_ACTUALIZADOS,
    ADMINISTRADORES_ACTUALIZADOS,
    LOGS_ACTUALIZADOS,
    SESION_ACTUALIZADA,
}

/**
 * Observador del patrón Observer que reacciona a cambios relevantes del estado del sistema.
 */
interface ObservadorSistema {
    fun onDatosActualizados(evento: EventoSistema)
}
