package com.example.laliga_borras.elements

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.R
import com.example.laliga_borras.bd.Equipo
import kotlin.math.cos
import kotlin.math.sin
import com.example.laliga_borras.data.logoResource

@Composable
fun CampeonCompeticionCard(competicion: String, trofeo: Int, campeon: Equipo?, iniciada: Boolean, finalJugado: Boolean) {
    val c = MaterialTheme.colorScheme
    val oro = colorResource(R.color.app_warning)
    val verde = colorResource(R.color.app_success_text)
    Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, if (campeon != null) oro else c.outline)) {
        if (campeon == null) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Image(painterResource(trofeo), null, Modifier.size(76.dp), contentScale = ContentScale.Fit)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(competicion.uppercase(), fontSize = 11.sp, color = c.onSurfaceVariant)
                    Text("Campeón por definir", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(when { finalJugado -> "Final disputada · ganador por determinar"; iniciada -> "Competición en curso"; else -> "Pendiente de inicio" }, fontSize = 12.sp, color = if (iniciada) c.tertiary else c.onSurfaceVariant)
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(competicion.uppercase(), fontSize = 11.sp, color = c.onSurfaceVariant)
                Text("CAMPEÓN", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = oro)
                Box(Modifier.fillMaxWidth().height(112.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.matchParentSize()) {
                        repeat(12) { i -> val a = i * Math.PI / 6; drawLine(oro.copy(alpha = .045f), center, Offset(center.x + cos(a).toFloat() * size.width, center.y + sin(a).toFloat() * size.width), strokeWidth = 8.dp.toPx()) }
                    }
                    Surface(Modifier.size(82.dp), shape = CircleShape, color = c.secondary, border = BorderStroke(1.dp, oro)) {
                        Box(contentAlignment = Alignment.Center) {
                            Surface(Modifier.size(68.dp), shape = CircleShape, color = colorResource(R.color.white)) {
                                Image(painterResource(logoResource(campeon.logo)), campeon.nombre, Modifier.padding(7.dp), contentScale = ContentScale.Fit)
                            }
                        }
                    }
                    Image(painterResource(R.drawable.ic_laureles_campeon), null, Modifier.size(140.dp, 112.dp), colorFilter = ColorFilter.tint(oro))
                }
                Text(campeon.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("✓  Competición finalizada", fontSize = 12.sp, color = verde)
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = c.outlineVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(painterResource(trofeo), null, Modifier.size(30.dp), contentScale = ContentScale.Fit)
                    Text("Ganador de la competición", fontSize = 12.sp, color = c.onSurfaceVariant)
                }
            }
        }
    }
}
