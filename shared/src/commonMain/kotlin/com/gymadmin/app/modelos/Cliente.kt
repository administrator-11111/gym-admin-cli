package com.gymadmin.app.modelos

/**
 * Representa a un cliente del gimnasio.
 * Hereda de [Usuario] y tiene asociada una [Suscripcion].
 *
 * @property suscripcionActual La suscripción vigente del cliente.
 * @constructor Crea un cliente con ID, nombre y suscripción.
 */
class Cliente(
    // Atributos heredados de clase Usuario
    id: Int,
    nombreCompleto: String,

    // Atributo privado
    private val suscripcionActual: Suscripcion,
    private var activo: Boolean = true
) : Usuario(id, nombreCompleto) {

    init {
        if (esMoroso()) {
            activo = false
        }
    }

    /**
     * Constructor secundario que crea un cliente con una suscripción mensual por defecto.
     * @param id Identificador único del cliente.
     * @param nombreCompleto Nombre completo del cliente.
     */
    constructor(id: Int, nombreCompleto: String) : this (
        id,
        nombreCompleto,
        suscripcionActual = Suscripcion(tipoPlan = "Mensual", costo = 0.0)
    )

    fun estaActivo(): Boolean = activo && !esMoroso()
    fun activar() { activo = true }
    fun desactivar() { activo = false }

    /**
     * Crea una nueva instancia del cliente conservando su [id] con los datos actualizados.
     */
    fun conDatosActualizados(nuevoNombre: String, nuevaSuscripcion: Suscripcion): Cliente {
        return Cliente(
            id = id,
            nombreCompleto = nuevoNombre,
            suscripcionActual = nuevaSuscripcion,
            activo = true,
        )
    }

    /**
     * Verifica si la suscripción del cliente ha caducado.
     * @return true si la fecha actual es posterior a la fecha de fin de la suscripción.
     */
    fun esMoroso() : Boolean {
        val fechaActual = Fecha()
        return fechaActual > suscripcionActual.obtenerFechaFin()
    }

    /**
     * Obtiene el costo de la suscripción actual.
     * @return Costo como Double.
     */
    fun obtenerCostoSuscripcion(): Double {
        return suscripcionActual.obtenerCosto()
    }
    fun obtenerTipoPlan(): String = suscripcionActual.obtenerTipoPlan()
    fun obtenerFechaInicio(): Fecha = suscripcionActual.obtenerFechaInicio()
    fun obtenerFechaFin(): Fecha = suscripcionActual.obtenerFechaFin()

    override fun resumenDatos() : String {
        val estado = if (estaActivo()) "Activo" else "Inactivo"
        return "${super.resumenDatos()}(Plan: ${suscripcionActual.obtenerTipoPlan()} | Desde: ${suscripcionActual.obtenerFechaInicio()} | Hasta: ${suscripcionActual.obtenerFechaFin()} | Estado: $estado)"
    }

    fun toCsvRow(): String {
        val nombreSeguro = nombreCompleto.replace("\"", "'")
        return "$id,\"$nombreSeguro\",${suscripcionActual.obtenerTipoPlan()},${suscripcionActual.obtenerCosto()},${suscripcionActual.obtenerFechaInicio()},${suscripcionActual.obtenerFechaFin()}"
    }
}


