package com.example.laliga_borras.elements

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.EquipoClasificacion

@Composable
fun TablaClasificacion(tabla: List<EquipoClasificacion>, seleccionado: Int?, onSelect: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.outline)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val ancho = maxWidth.coerceAtLeast(352.dp)
            Column(Modifier.horizontalScroll(rememberScrollState()).width(ancho)) {
                Row(Modifier.fillMaxWidth().background(c.secondary).padding(vertical = 10.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("#", Modifier.width(22.dp), fontSize = 11.sp, textAlign = TextAlign.Center)
                    Text("Equipo", Modifier.weight(3.5f), fontSize = 11.sp)
                    listOf("PJ", "V", "E", "D", "GF", "GC", "DG", "PTS").forEach { Text(it, Modifier.weight(if (it == "PTS") 1.25f else 1f), fontSize = 10.sp, textAlign = TextAlign.Center, fontWeight = if (it == "PTS") FontWeight.Bold else FontWeight.Normal) }
                }
                tabla.forEachIndexed { index, e ->
                    Row(Modifier.fillMaxWidth().background(if (e.id == seleccionado) c.secondary else c.surface).clickable { onSelect(e.id) }.heightIn(min = 44.dp).padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", Modifier.width(22.dp), fontSize = 11.sp, textAlign = TextAlign.Center, color = c.onSurfaceVariant)
                        Row(Modifier.weight(3.5f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            LogoClasificacion(e.logo, Modifier.size(23.dp))
                            Text(e.nombre, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        listOf(e.PJ,e.V,e.E,e.D,e.GF,e.GC,e.DG,e.PTS).forEachIndexed { i, n -> Text(n.toString(), Modifier.weight(if (i == 7) 1.25f else 1f), fontSize = 11.sp, textAlign = TextAlign.Center, fontWeight = if (i == 7) FontWeight.Bold else FontWeight.Normal, color = if (i == 7) c.onSurface else c.onSurfaceVariant) }
                    }
                    if (index != tabla.lastIndex) HorizontalDivider(color = c.outlineVariant)
                }
            }
        }
    }
}
