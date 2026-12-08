package com.example.laliga_borras.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.R
import com.example.laliga_borras.bd.*
import com.example.laliga_borras.data.logoResource

@Composable
fun IndicadorResultadoClasificacion(resultado: String) {
    val c = MaterialTheme.colorScheme
    val fondo = colorResource(when (resultado) { "V" -> R.color.app_success; "E" -> R.color.app_warning; "D" -> R.color.app_error; else -> R.color.app_disabled })
    Surface(Modifier.size(24.dp), shape = RoundedCornerShape(4.dp), color = fondo) {
        Box(contentAlignment = Alignment.Center) { Text(resultado, fontSize = 10.sp, color = when (resultado) { "E" -> c.background; "NJ" -> c.onSurfaceVariant; else -> c.onPrimary }) }
    }
}

@Composable
fun HistorialLigaFila(p: Partido, equipos: List<Equipo>, seleccionado: Int?) {
    val c = MaterialTheme.colorScheme
    val resultado = when { !p.jugado -> "NJ"; p.golesLocal == p.golesVisitante -> "E"; (p.golesLocal > p.golesVisitante) == (p.equipoLocalId == seleccionado) -> "V"; else -> "D" }
    Surface(shape = RoundedCornerShape(10.dp), color = c.surface, border = BorderStroke(1.dp, c.outline)) {
        FilaHistorial(equipos.find { it.id == p.equipoLocalId }, equipos.find { it.id == p.equipoVisitanteId }, p.golesLocal, p.golesVisitante, p.jugado, "J${p.jornada}", resultado)
    }
}

@Composable
fun HistorialCopaRonda(ronda: String, partidos: List<PartidoCopa>, equipos: List<Equipo>) {
    val c = MaterialTheme.colorScheme
    val jugados = partidos.count { it.jugado }
    val partes = ronda.split("|").map { it.trim() }
    val fase = partes.getOrNull(1) ?: ronda
    val subtitulo = partes.getOrNull(2)
    Surface(shape = RoundedCornerShape(12.dp), color = c.surface, border = BorderStroke(1.dp, c.outline)) {
        Column {
            Row(Modifier.fillMaxWidth().background(c.secondary).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text(if (fase == "Cuartos") "Cuartos de final" else fase, fontWeight = FontWeight.SemiBold); subtitulo?.let { Text(it, fontSize = 12.sp, color = c.onSurfaceVariant) } }
                Text(
                    text = "$jugados/${partidos.size} jugados",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (jugados == partidos.size)
                        colorResource(R.color.app_success_text)
                    else
                        c.onSurfaceVariant
                )
            }
            partidos.forEachIndexed { index, p ->
                FilaHistorial(equipos.find { it.id == p.primerEquipoId }, equipos.find { it.id == p.segundoEquipoId }, p.golesPrimerEquipo, p.golesSegundoEquipo, p.jugado)
                if (index != partidos.lastIndex) HorizontalDivider(color = c.outlineVariant)
            }
        }
    }
}

@Composable
private fun FilaHistorial(local: Equipo?, visitante: Equipo?, gl: Int, gv: Int, jugado: Boolean, jornada: String? = null, resultado: String? = null) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        jornada?.let { Text(it, Modifier.width(26.dp), fontSize = 11.sp, color = c.onSurfaceVariant) }
        EquipoHistorial(local, Modifier.weight(1f))
        Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(shape = RoundedCornerShape(6.dp), color = c.background) { Text(if (jugado) "$gl : $gv" else "—", Modifier.fillMaxWidth().padding(vertical = 5.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            if (resultado == null) {
                Text(
                    text = if (jugado) "Finalizado" else "Pendiente",
                    fontSize = 12.sp,
                    color = if (jugado)
                        colorResource(R.color.app_success_text)
                    else
                        c.onSurfaceVariant
                )
            }
        }
        EquipoHistorial(visitante, Modifier.weight(1f))
        resultado?.let { IndicadorResultadoClasificacion(it) }
    }
}

@Composable
private fun EquipoHistorial(equipo: Equipo?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        LogoClasificacion(
            logoResource(equipo?.logo ?: "undefinedteam"),
            Modifier.size(32.dp)
        )
        Text(equipo?.nombre ?: "Por definir", fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
