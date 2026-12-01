package com.gymadmin.app.repositories

import com.gymadmin.app.core.ValidadorDatos
import com.gymadmin.app.interfaces.RepositorioLogs
import com.gymadmin.app.modelos.RegistroLog
import com.gymadmin.app.modelos.TipoAccionLog
import com.gymadmin.app.plataforma.agregarLinea
import com.gymadmin.app.plataforma.escribirLineas
import com.gymadmin.app.plataforma.existeArchivo
import com.gymadmin.app.plataforma.leerLineas
import com.gymadmin.app.plataforma.resolverRutaDatos

/**
 * Implementación multiplataforma de [RepositorioLogs] respaldada por `data/logs.csv`.
 *
 * Mantiene los registros en memoria sincronizados con el archivo CSV y permite consultar
 * el último inicio de sesión exitoso de cada administrador sin almacenar contraseñas.
 */
class CsvLogRepository(
    rutaInicial: String? = null,
) : RepositorioLogs {

    private var rutaArchivo: String = rutaInicial ?: resolverRutaDatos("logs.csv")
    private val registros: MutableList<RegistroLog> = mutableListOf()

    override fun reiniciarParaPruebas(rutaArchivo: String) {
        this.rutaArchivo = rutaArchivo
        registros.clear()
    }

    override fun cargarLogs(rutaArchivo: String?): List<RegistroLog> {
        if (!rutaArchivo.isNullOrBlank()) {
            this.rutaArchivo = rutaArchivo
        } else if (this.rutaArchivo.isBlank()) {
            this.rutaArchivo = resolverRutaDatos("logs.csv")
        }

        registros.clear()
        if (!existeArchivo(this.rutaArchivo)) {
            return emptyList()
        }

        val lineas = leerLineas(this.rutaArchivo)
        for (i in 1 until lineas.size) {
            val linea = lineas[i].trim()
            if (linea.isEmpty()) continue
            val campos = ValidadorDatos.parsearCamposCsv(linea)
            if (campos.size < 5) continue

            val registro = RegistroLog(
                fecha = campos[0],
                hora = campos[1],
                accion = TipoAccionLog.desdeCodigo(campos[2]),
                actor = campos[3],
                detalle = campos[4],
            )
            registros.add(registro)
        }
        return registros.toList()
    }

    override fun registrar(registro: RegistroLog): Result<Unit> {
        return runCatching {
            if (!existeArchivo(rutaArchivo)) {
                escribirLineas(rutaArchivo, listOf(RegistroLog.CABECERA_CSV, registro.toCsvRow()))
            } else {
                agregarLinea(rutaArchivo, registro.toCsvRow())
            }
            registros.add(registro)
        }
    }

    override fun obtenerLogs(): List<RegistroLog> = registros.toList()

    override fun obtenerUltimoLoginPorUsuario(): Map<String, String> {
        val mapa = mutableMapOf<String, String>()
        registros.forEach { registro ->
            if (registro.accion == TipoAccionLog.LOGIN_EXITOSO && registro.actor.isNotBlank()) {
                mapa[registro.actor] = "${registro.fecha} ${registro.hora}"
            }
        }
        return mapa
    }
}
