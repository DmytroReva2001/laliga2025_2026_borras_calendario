package com.example.laliga_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.bd.*
import com.example.laliga_borras.elements.*
import com.example.laliga_borras.ui.theme.LigaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import com.example.laliga_borras.data.logoResource

class ClasificacionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = ContextCompat.getColor(this, R.color.app_system_bars)
        enableEdgeToEdge(SystemBarStyle.dark(transparent), SystemBarStyle.dark(transparent))
        val db = LigaDatabase.getDatabase(this)
        setContent { LigaTheme { ClasificacionScreen(db) { finish() } } }
    }
}

private data class DatosClasificacion(val equipos: List<Equipo>, val liga: List<Equipo>, val partidos: List<Partido>, val tabla: List<EquipoClasificacion>, val copa: List<PartidoCopa>, val supercopa: List<PartidoCopa>)

@Composable
fun ClasificacionScreen(db: LigaDatabase, onVolver: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var datos by remember { mutableStateOf<DatosClasificacion?>(null) }
    var error by remember { mutableStateOf(false) }
    var intento by remember { mutableIntStateOf(0) }
    var competicion by rememberSaveable { mutableStateOf("LaLiga") }
    var equipoId by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(db, intento) {
        error = false
        try {
            val resultado = withContext(Dispatchers.IO) {
                val equipos = db.equipoDao().getAllEquipos()
                val liga = db.equipoDao().getEquiposLiga()
                val partidos = db.partidoDao().getAllPartidos()
                val tabla = calcularTabla(liga, db.partidoDao().getPartidosJugados())
                DatosClasificacion(equipos, liga, partidos, tabla, db.partidoCopaDao().getAllPartidosCopaDelRey(), db.partidoCopaDao().getAllPartidosSupercopa())
            }
            if (resultado.liga.none { it.id == equipoId }) equipoId = resultado.liga.firstOrNull()?.id
            if ((competicion == "Copa del Rey" && resultado.copa.isEmpty()) || (competicion == "Supercopa" && resultado.supercopa.isEmpty())) competicion = "LaLiga"
            datos = resultado
        } catch (e: CancellationException) { throw e } catch (_: Exception) { error = true }
    }
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Image(painterResource(R.drawable.laliga), null, Modifier.align(Alignment.Center).fillMaxWidth(.85f).fillMaxHeight(.75f), contentScale = ContentScale.Fit, alpha = .23f)
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Clasificación",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            val d = datos
            if (d == null) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (error) Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("No se pudieron cargar los datos"); Button(onClick = { intento++ }) { Text("Reintentar") } } else CircularProgressIndicator()
                }
            } else {
                val opciones = buildList {
                    add(OpcionConLogo("LaLiga", "LaLiga", R.drawable.iconlaliga))
                    if (d.copa.isNotEmpty()) add(OpcionConLogo("Copa del Rey", "Copa del Rey", R.drawable.iconcopa))
                    if (d.supercopa.isNotEmpty()) add(OpcionConLogo("Supercopa", "Supercopa", R.drawable.iconsupercopa))
                }
                SelectorConLogo(opciones, competicion) { competicion = it }
                key(competicion) {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (competicion == "LaLiga") {
                            item { TablaClasificacion(d.tabla, equipoId) { equipoId = it } }
                            item {
                                Text(
                                    text = "Historial de partidos",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onBackground
                                )
                            }
                            item {
                                SelectorConLogo(
                                    d.liga.map {
                                        OpcionConLogo(
                                            it.id,
                                            it.nombre,
                                            logoResource(it.logo)
                                        )
                                    },
                                    equipoId
                                ) {
                                    equipoId = it
                                }
                            }
                            val historial = d.partidos.filter { it.equipoLocalId == equipoId || it.equipoVisitanteId == equipoId }.sortedBy { it.jornada }
                            if (historial.isEmpty()) item { Text("No hay partidos disponibles", color = colors.onSurfaceVariant) }
                            items(historial) { p -> HistorialLigaFila(p, d.liga, equipoId) }
                        } else {
                            val historial = if (competicion == "Copa del Rey") d.copa else d.supercopa
                            val final = historial.find { it.ronda.equals("$competicion | Final", true) && it.jugado }
                            val ganador = final?.let { p -> when { p.golesPrimerEquipo > p.golesSegundoEquipo -> d.equipos.find { it.id == p.primerEquipoId }; p.golesPrimerEquipo < p.golesSegundoEquipo -> d.equipos.find { it.id == p.segundoEquipoId }; else -> null } }
                            item { CampeonCompeticionCard(competicion, if (competicion == "Copa del Rey") R.drawable.copadelreyimg else R.drawable.supercopaimg, ganador, historial.any { it.jugado }, final != null) }
                            item {
                                Text(
                                    text = "Historial de partidos",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onBackground
                                )
                            }
                            items(historial.groupBy { it.ronda }.entries.toList()) { (ronda, partidos) -> HistorialCopaRonda(ronda, partidos, d.equipos) }
                        }
                    }
                }
            }
            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, colors.outline), colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.secondary, contentColor = colors.onSecondary)) { Text("←  Volver") }
        }
    }
}

private fun calcularTabla(equipos: List<Equipo>, partidos: List<Partido>): List<EquipoClasificacion> {
    val tabla = equipos.associate { it.id to EquipoClasificacion(it.id, it.nombre, it.logo) }
    partidos.forEach { p ->
        val l = tabla[p.equipoLocalId] ?: return@forEach
        val v = tabla[p.equipoVisitanteId] ?: return@forEach
        l.partidosJugados++; v.partidosJugados++; l.golesFavor += p.golesLocal; l.golesContra += p.golesVisitante; v.golesFavor += p.golesVisitante; v.golesContra += p.golesLocal
        l.diferenciaGoles = l.golesFavor - l.golesContra; v.diferenciaGoles = v.golesFavor - v.golesContra
        when { p.golesLocal > p.golesVisitante -> { l.victorias++; l.puntos += 3; v.derrotas++ }; p.golesLocal < p.golesVisitante -> { v.victorias++; v.puntos += 3; l.derrotas++ }; else -> { l.empates++; v.empates++; l.puntos++; v.puntos++ } }
    }
    return tabla.values.sortedWith(compareByDescending<EquipoClasificacion> { it.puntos }.thenByDescending { it.diferenciaGoles }.thenByDescending { it.golesFavor })
}

data class EquipoClasificacion(
    val id: Int,
    val nombre: String,
    val logo: String,
    var partidosJugados: Int = 0,
    var victorias: Int = 0,
    var empates: Int = 0,
    var derrotas: Int = 0,
    var golesFavor: Int = 0,
    var golesContra: Int = 0,
    var diferenciaGoles: Int = 0,
    var puntos: Int = 0
)