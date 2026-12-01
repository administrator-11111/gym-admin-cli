package com.gymadmin.app.plataforma

import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.time.LocalDate
import java.time.LocalDateTime

internal actual fun fechaActualDelSistema(): Triple<Int, Int, Int> {
    val hoy = LocalDate.now()
    return Triple(hoy.dayOfMonth, hoy.monthValue, hoy.year)
}

internal actual fun fechaHoraActualDelSistema(): FechaHoraSistema {
    val ahora = LocalDateTime.now()
    return FechaHoraSistema(
        dia = ahora.dayOfMonth,
        mes = ahora.monthValue,
        anio = ahora.year,
        hora = ahora.hour,
        minuto = ahora.minute,
        segundo = ahora.second,
    )
}

internal actual fun resolverRutaDatos(nombreArchivo: String): String {
    val propiedad = System.getProperty("gymadmin.data.dir")?.trim().orEmpty()
    if (propiedad.isNotEmpty()) {
        return File(propiedad, nombreArchivo).path
    }

    val carpetaLocal = File("data")
    val carpetaPadre = File("../data")

    // Al ejecutar desde desktopApp (p. ej. Gradle :desktopApp:run), data/ reside un nivel arriba.
    val carpetaDatos = when {
        contieneDatosBase(carpetaLocal) -> carpetaLocal
        contieneDatosBase(carpetaPadre) -> carpetaPadre
        carpetaLocal.exists() && carpetaLocal.isDirectory -> carpetaLocal
        carpetaPadre.exists() && carpetaPadre.isDirectory -> carpetaPadre
        else -> carpetaLocal
    }

    return File(carpetaDatos, nombreArchivo).path
}

private fun contieneDatosBase(carpeta: File): Boolean {
    if (!carpeta.exists() || !carpeta.isDirectory) return false
    return File(carpeta, "usuarios.csv").exists() || File(carpeta, "administradores.csv").exists()
}

internal actual fun existeArchivo(ruta: String): Boolean = File(ruta).exists()

internal actual fun leerLineas(ruta: String): List<String> = File(ruta).readLines(Charsets.UTF_8)

internal actual fun escribirLineas(ruta: String, lineas: List<String>) {
    val archivo = File(ruta)
    archivo.parentFile?.mkdirs()
    OutputStreamWriter(FileOutputStream(archivo, false), Charsets.UTF_8).buffered().use { writer ->
        lineas.forEach { linea ->
            writer.write(linea)
            writer.newLine()
        }
    }
}

internal actual fun agregarLinea(ruta: String, linea: String) {
    val archivo = File(ruta)
    archivo.parentFile?.mkdirs()
    OutputStreamWriter(FileOutputStream(archivo, true), Charsets.UTF_8).buffered().use { writer ->
        writer.write(linea)
        writer.newLine()
    }
}
