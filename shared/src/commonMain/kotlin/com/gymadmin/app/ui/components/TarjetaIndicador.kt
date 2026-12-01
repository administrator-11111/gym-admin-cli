package com.gymadmin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymadmin.app.ui.theme.GymColors

/**
 * Tarjeta Dark + Gold para métricas e indicadores clave.
 */
@Composable
fun TarjetaIndicador(
    titulo: String,
    valor: String,
    detalle: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    colorAcento: Color = GymColors.DoradoPrincipal,
    colorContenedorIcono: Color = GymColors.DoradoContenedor,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = GymColors.SuperficieElevada),
        border = BorderStroke(1.dp, GymColors.BordeSutil),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelLarge,
                    color = GymColors.TextoSecundario,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(colorContenedorIcono),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = titulo,
                        tint = colorAcento,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colorAcento,
            )
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodySmall,
                color = GymColors.TextoSecundario,
            )
        }
    }
}
