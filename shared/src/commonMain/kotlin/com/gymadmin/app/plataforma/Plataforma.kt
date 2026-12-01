package com.gymadmin.app.plataforma

/**
 * Representa la fecha y hora local obtenida desde el sistema operativo anfitrión.
 *
 * @property dia Día del mes (1-31).
 * @property mes Mes del año (1-12).
 * @property anio Año calendario.
 * @property hora Hora en formato de 24 horas (0-23).
 * @property minuto Minutos (0-59).
 * @property segundo Segundos (0-59).
 */
data class FechaHoraSistema(
    val dia: Int,
    val mes: Int,
    val anio: Int,
    val hora: Int,
    val minuto: Int,
    val segundo: Int,
)

/** Fecha actual del sistema como (día, mes, año). */
internal expect fun fechaActualDelSistema(): Triple<Int, Int, Int>

/** Fecha y hora actual del sistema para reloj en vivo y registro de eventos. */
internal expect fun fechaHoraActualDelSistema(): FechaHoraSistema

/** Resuelve la ruta absoluta o relativa adecuada para un archivo dentro de `data/`. */
internal expect fun resolverRutaDatos(nombreArchivo: String): String

/** Indica si existe un archivo en la ruta indicada. */
internal expect fun existeArchivo(ruta: String): Boolean

/** Lee todas las líneas de un archivo de texto (UTF-8). */
internal expect fun leerLineas(ruta: String): List<String>

/** Escribe las líneas en un archivo de texto (UTF-8), creando las carpetas necesarias. */
internal expect fun escribirLineas(ruta: String, lineas: List<String>)

/** Agrega una línea al final de un archivo de texto (UTF-8), creando el archivo y carpetas si no existen. */
internal expect fun agregarLinea(ruta: String, linea: String)
