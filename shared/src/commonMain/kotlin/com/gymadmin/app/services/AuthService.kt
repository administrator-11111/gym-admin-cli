package com.gymadmin.app.services

import com.gymadmin.app.core.Formateador
import com.gymadmin.app.core.Gestor
import com.gymadmin.app.modelos.Administrador
import com.gymadmin.app.plataforma.fechaHoraActualDelSistema

/**
 * Resultado de un intento de autenticación administrativa.
 */
sealed interface ResultadoLogin {
    data class Exito(val administrador: Administrador) : ResultadoLogin
    data class CredencialesInvalidas(val intentosFallidos: Int, val intentosRestantes: Int) : ResultadoLogin
    data object Bloqueado : ResultadoLogin
    data class ErrorValidacion(val mensaje: String) : ResultadoLogin
}

/**
 * Servicio responsable de autenticar administradores y aplicar el bloqueo temporal
 * de la ejecución actual después de [MAX_INTENTOS_FALLIDOS] intentos fallidos.
 *
 * El bloqueo vive únicamente en memoria durante el ciclo de vida del proceso actual:
 * no se persiste en CSV ni se levanta mediante temporizadores automáticos.
 */
class AuthService {

    var intentosFallidos: Int = 0
        private set

    var bloqueadoEnEjecucion: Boolean = false
        private set

    var administradorActivo: Administrador? = null
        private set

    fun autenticar(usuario: String, clave: String): ResultadoLogin {
        if (bloqueadoEnEjecucion) {
            return ResultadoLogin.Bloqueado
        }

        val usuarioLimpio = usuario.trim()
        val claveLimpia = clave.trim()
        if (usuarioLimpio.isEmpty() || claveLimpia.isEmpty()) {
            return ResultadoLogin.ErrorValidacion("Completa el nombre de usuario y la contraseña.")
        }

        val admin = Gestor.iniciarSesion(usuarioLimpio, claveLimpia)
        if (admin != null) {
            intentosFallidos = 0
            val timestamp = Formateador.formatearTimestampCompleto(fechaHoraActualDelSistema())
            Gestor.registrarInicioSesionAdmin(admin.id, timestamp)
            administradorActivo = admin
            return ResultadoLogin.Exito(admin)
        }

        intentosFallidos += 1
        return if (intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
            bloqueadoEnEjecucion = true
            ResultadoLogin.Bloqueado
        } else {
            ResultadoLogin.CredencialesInvalidas(
                intentosFallidos = intentosFallidos,
                intentosRestantes = MAX_INTENTOS_FALLIDOS - intentosFallidos,
            )
        }
    }

    /**
     * Cierra la sesión administrativa actual sin restablecer un bloqueo ya activado.
     */
    fun cerrarSesion(): Administrador? {
        val anterior = administradorActivo
        administradorActivo = null
        return anterior
    }

    /**
     * Restablece contadores internos exclusivamente para pruebas automatizadas.
     */
    fun reiniciarParaPruebas() {
        intentosFallidos = 0
        bloqueadoEnEjecucion = false
        administradorActivo = null
    }

    companion object {
        const val MAX_INTENTOS_FALLIDOS: Int = 3
    }
}
