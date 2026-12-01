package com.gymadmin.app.viewmodel

import androidx.lifecycle.ViewModel
import com.gymadmin.app.interfaces.EventoSistema
import com.gymadmin.app.interfaces.ObservadorSistema
import com.gymadmin.app.services.AuthService
import com.gymadmin.app.services.GymAdminFacade
import com.gymadmin.app.services.ResultadoLogin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Estado inmutable de la pantalla de inicio de sesión.
 */
data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val mostrarClave: Boolean = false,
    val intentosFallidos: Int = 0,
    val maxIntentos: Int = AuthService.MAX_INTENTOS_FALLIDOS,
    val bloqueado: Boolean = false,
    val mensajeError: String? = null,
) {
    val intentosRestantes: Int
        get() = (maxIntentos - intentosFallidos).coerceAtLeast(0)
}

/**
 * ViewModel de autenticación administrativa.
 *
 * Sincroniza el estado de bloqueo directamente con [GymAdminFacade] para asegurar que,
 * tras 3 intentos fallidos, el bloqueo permanezca activo durante toda la ejecución actual
 * aunque la pantalla vuelva a mostrarse.
 */
class LoginViewModel(
    private val facade: GymAdminFacade = GymAdminFacade.instanciaPorDefecto,
) : ViewModel(), ObservadorSistema {

    private val _uiState = MutableStateFlow(crearEstadoInicial())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        facade.agregarObservador(this)
    }

    private fun crearEstadoInicial(): LoginUiState {
        val bloqueado = facade.estaLoginBloqueado()
        val fallidos = facade.obtenerIntentosFallidos()
        return LoginUiState(
            intentosFallidos = fallidos,
            bloqueado = bloqueado,
            mensajeError = if (bloqueado) MENSAJE_BLOQUEO else null,
        )
    }

    fun actualizarUsuario(valor: String) {
        _uiState.update { it.copy(usuario = valor, mensajeError = if (it.bloqueado) MENSAJE_BLOQUEO else null) }
    }

    fun actualizarClave(valor: String) {
        _uiState.update { it.copy(clave = valor, mensajeError = if (it.bloqueado) MENSAJE_BLOQUEO else null) }
    }

    fun alternarVisibilidadClave() {
        _uiState.update { it.copy(mostrarClave = !it.mostrarClave) }
    }

    fun intentarLogin() {
        val estadoActual = _uiState.value
        when (val resultado = facade.iniciarSesion(estadoActual.usuario, estadoActual.clave)) {
            is ResultadoLogin.Exito -> {
                _uiState.update {
                    it.copy(
                        clave = "",
                        intentosFallidos = 0,
                        bloqueado = false,
                        mensajeError = null,
                    )
                }
            }
            is ResultadoLogin.CredencialesInvalidas -> {
                _uiState.update {
                    it.copy(
                        clave = "",
                        intentosFallidos = resultado.intentosFallidos,
                        bloqueado = false,
                        mensajeError = "Credenciales incorrectas. Te quedan ${resultado.intentosRestantes} intento(s).",
                    )
                }
            }
            ResultadoLogin.Bloqueado -> {
                _uiState.update {
                    it.copy(
                        clave = "",
                        intentosFallidos = AuthService.MAX_INTENTOS_FALLIDOS,
                        bloqueado = true,
                        mensajeError = MENSAJE_BLOQUEO,
                    )
                }
            }
            is ResultadoLogin.ErrorValidacion -> {
                _uiState.update {
                    it.copy(mensajeError = resultado.mensaje)
                }
            }
        }
    }

    override fun onDatosActualizados(evento: EventoSistema) {
        if (evento == EventoSistema.SESION_ACTUALIZADA) {
            val bloqueado = facade.estaLoginBloqueado()
            val fallidos = facade.obtenerIntentosFallidos()
            _uiState.update {
                it.copy(
                    intentosFallidos = fallidos,
                    bloqueado = bloqueado,
                    mensajeError = if (bloqueado) MENSAJE_BLOQUEO else it.mensajeError,
                )
            }
        }
    }

    override fun onCleared() {
        facade.eliminarObservador(this)
        super.onCleared()
    }

    companion object {
        const val MENSAJE_BLOQUEO: String =
            "Acceso bloqueado tras 3 intentos fallidos. Cierra y vuelve a ejecutar la aplicación para reintentar."
    }
}
