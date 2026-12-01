package com.gymadmin.app.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gymadmin.app.modelos.Administrador
import com.gymadmin.app.ui.theme.GymColors

/**
 * Barra lateral fija Dark + Gold con acceso a las secciones principales y sesión activa.
 */
@Composable
fun BarraNavegacion(
    seccionActual: Seccion,
    administradorActual: Administrador,
    onSeleccionar: (Seccion) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.width(248.dp).fillMaxHeight(),
        color = GymColors.SuperficieCarbon,
    ) {
        Column(
            modifier = Modifier.fillMaxHeight().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GymColors.DoradoContenedor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = "GymAdmin",
                            tint = GymColors.DoradoPrincipal,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "GymAdmin",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = GymColors.DoradoPrincipal,
                        )
                        Text(
                            text = "Panel Administrativo",
                            style = MaterialTheme.typography.labelSmall,
                            color = GymColors.TextoSecundario,
                        )
                    }
                }

                HorizontalDivider(color = GymColors.BordeSutil)
                Spacer(Modifier.height(4.dp))

                Seccion.entries.forEach { seccion ->
                    val seleccionada = seccion == seccionActual
                    NavigationDrawerItem(
                        selected = seleccionada,
                        onClick = { onSeleccionar(seccion) },
                        icon = {
                            Icon(
                                imageVector = seccion.icono,
                                contentDescription = seccion.titulo,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        label = {
                            Text(
                                text = seccion.titulo,
                                fontWeight = if (seleccionada) FontWeight.SemiBold else FontWeight.Medium,
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = GymColors.DoradoContenedor,
                            selectedIconColor = GymColors.DoradoBrillante,
                            selectedTextColor = GymColors.DoradoBrillante,
                            unselectedContainerColor = Color.Transparent,
                            unselectedIconColor = GymColors.TextoSecundario,
                            unselectedTextColor = GymColors.TextoPrincipal,
                        ),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(color = GymColors.BordeSutil)
                Surface(
                    color = GymColors.SuperficieElevada,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GymColors.BordeSutil),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GymColors.DoradoContenedor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Administrador activo",
                                tint = GymColors.DoradoPrincipal,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = administradorActual.nombreCompleto,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = GymColors.TextoPrincipal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "@${administradorActual.obtenerNombreUsuario()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GymColors.DoradoBrillante,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GymColors.BordeSutil),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Cerrar sesión",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión")
                }
            }
        }
    }
}
