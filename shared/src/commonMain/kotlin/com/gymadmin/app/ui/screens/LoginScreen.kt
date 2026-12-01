package com.gymadmin.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymadmin.app.resources.Res
import com.gymadmin.app.resources.login_bg
import com.gymadmin.app.ui.theme.GymColors
import com.gymadmin.app.viewmodel.LoginViewModel
import org.jetbrains.compose.resources.painterResource

/**
 * Pantalla de autenticación exclusiva para administradores registrados.
 *
 * Respeta el bloqueo de seguridad tras 3 intentos fallidos durante toda la ejecución
 * actual de la aplicación.
 */
@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel = viewModel { LoginViewModel() },
) {
    val state by loginViewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GymColors.FondoNegro),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.login_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Velo oscuro degradado para mantener legibilidad sobre cualquier imagen de fondo.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            GymColors.FondoNegro.copy(alpha = 0.58f),
                            GymColors.FondoNegro.copy(alpha = 0.78f),
                        ),
                    ),
                ),
        )

        Card(
            modifier = Modifier.padding(24.dp).width(440.dp),
            colors = CardDefaults.cardColors(containerColor = GymColors.SuperficieCarbon.copy(alpha = 0.94f)),
            border = BorderStroke(1.dp, GymColors.DoradoPrincipal.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GymColors.DoradoContenedor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = "GymAdmin",
                            tint = GymColors.DoradoPrincipal,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "GymAdmin",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = GymColors.DoradoPrincipal,
                        )
                        Text(
                            text = "Acceso exclusivo para administradores",
                            style = MaterialTheme.typography.bodySmall,
                            color = GymColors.TextoSecundario,
                        )
                    }
                }

                OutlinedTextField(
                    value = state.usuario,
                    onValueChange = loginViewModel::actualizarUsuario,
                    label = { Text("Nombre de usuario") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Person, contentDescription = null)
                    },
                    enabled = !state.bloqueado,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.clave,
                    onValueChange = loginViewModel::actualizarClave,
                    label = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = loginViewModel::alternarVisibilidadClave,
                            enabled = !state.bloqueado,
                        ) {
                            Icon(
                                imageVector = if (state.mostrarClave) {
                                    Icons.Rounded.VisibilityOff
                                } else {
                                    Icons.Rounded.Visibility
                                },
                                contentDescription = if (state.mostrarClave) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                },
                            )
                        }
                    },
                    visualTransformation = if (state.mostrarClave) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    enabled = !state.bloqueado,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (state.intentosFallidos > 0 && !state.bloqueado) {
                    Surface(
                        color = GymColors.AmbarContenedorOscuro,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GymColors.AmbarAlerta.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = GymColors.AmbarAlerta,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = state.mensajeError
                                    ?: "Intentos fallidos: ${state.intentosFallidos} de ${state.maxIntentos}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GymColors.TextoPrincipal,
                            )
                        }
                    }
                } else if (state.bloqueado) {
                    Surface(
                        color = GymColors.RojoContenedorOscuro,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GymColors.RojoEstado.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Acceso bloqueado",
                                tint = GymColors.RojoEstado,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = state.mensajeError ?: LoginViewModel.MENSAJE_BLOQUEO,
                                style = MaterialTheme.typography.bodySmall,
                                color = GymColors.TextoPrincipal,
                            )
                        }
                    }
                } else if (!state.mensajeError.isNullOrBlank()) {
                    Text(
                        text = state.mensajeError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = GymColors.RojoEstado,
                    )
                }

                Button(
                    onClick = loginViewModel::intentarLogin,
                    enabled = !state.bloqueado,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GymColors.DoradoPrincipal,
                        contentColor = GymColors.TextoSobreDorado,
                        disabledContainerColor = GymColors.SuperficieAlta,
                        disabledContentColor = GymColors.TextoSecundario,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (state.bloqueado) "Acceso bloqueado" else "Iniciar sesión",
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    text = "Fuente de credenciales: administradores.csv",
                    style = MaterialTheme.typography.labelSmall,
                    color = GymColors.TextoSecundario,
                )
            }
        }
    }
}
