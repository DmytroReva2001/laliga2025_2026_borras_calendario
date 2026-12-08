package com.example.laliga_borras.elements

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.R
import com.example.laliga_borras.bd.Equipo
import com.example.laliga_borras.bd.LigaDatabase
import com.example.laliga_borras.bd.Partido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.font.FontWeight

@Composable
fun PartidoLigaCardResponsive(
    db: LigaDatabase,
    partido: Partido,
    onFinalizar: (Int, Int, Boolean) -> Unit
) {
    var golesLocalUI by remember { mutableIntStateOf(partido.golesLocal) }
    var golesVisitanteUI by remember { mutableIntStateOf(partido.golesVisitante) }
    var editEnabled by remember { mutableStateOf(!partido.jugado) }

    var equipoLocal by remember { mutableStateOf<Equipo?>(null) }
    var equipoVisitante by remember { mutableStateOf<Equipo?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(partido) {
        coroutineScope.launch(Dispatchers.IO) {
            val local = db.equipoDao().getEquipoById(partido.equipoLocalId)
            val visitante = db.equipoDao().getEquipoById(partido.equipoVisitanteId)
            withContext(Dispatchers.Main) {
                equipoLocal = local
                equipoVisitante = visitante
                editEnabled = !partido.jugado
            }
        }
    }

    MarcadorPartido(
        local = golesLocalUI, visitante = golesVisitanteUI, editable = editEnabled,
        onLocal = { golesLocalUI = it }, onVisitante = { golesVisitanteUI = it },
        onAccion = {
            onFinalizar(golesLocalUI, golesVisitanteUI, !editEnabled)
            editEnabled = !editEnabled
        },
        equipoLocal = { EquipoLigaCardResponsive(db, equipoLocal, partido.jornada) },
        equipoVisitante = { EquipoLigaCardResponsive(db, equipoVisitante, partido.jornada) }
    )
}

@Composable
fun EquipoLigaCardResponsive(db: LigaDatabase, equipo: Equipo?, jornadaActual: Int) {
    EquipoMarcador(equipo, R.drawable.defaultteam, "Desconocido") {
        if (equipo != null) LastThreeMatchesRow(db, equipo.id, jornadaActual)
        else HistorialResultados(List(3) { "NJ" })
    }
}

@Composable
fun LastThreeMatchesRow(db: LigaDatabase, equipoId: Int, jornadaActual: Int) {
    var lastThreeResults by remember { mutableStateOf(List(3) { "NJ" }) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(equipoId, jornadaActual) {
        coroutineScope.launch(Dispatchers.IO) {
            val partidos = db.partidoDao().getAllPartidos()
                .filter { it.jugado && (it.equipoLocalId == equipoId || it.equipoVisitanteId == equipoId) && it.jornada < jornadaActual }
                .sortedByDescending { it.jornada }

            val results = partidos.take(3).map { partido ->
                val golesEquipo = if (partido.equipoLocalId == equipoId) partido.golesLocal else partido.golesVisitante
                val golesRival = if (partido.equipoLocalId == equipoId) partido.golesVisitante else partido.golesLocal
                when {
                    golesEquipo > golesRival -> "V"
                    golesEquipo == golesRival -> "E"
                    else -> "D"
                }
            }.reversed()

            val paddedResults = List(3 - results.size) { "NJ" } + results

            withContext(Dispatchers.Main) {
                lastThreeResults = paddedResults
            }
        }
    }

    HistorialResultados(lastThreeResults)
}

@Composable
private fun HistorialResultados(resultados: List<String>) {
    val colors = MaterialTheme.colorScheme

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        resultados.forEach { res ->

            val fondo = when (res) {
                "V" -> colorResource(R.color.app_success)
                "E" -> colorResource(R.color.app_warning)
                "D" -> colors.error
                else -> colorResource(R.color.app_disabled)
            }

            val texto = when (res) {
                "E" -> colors.background
                "NJ" -> colors.onSurfaceVariant
                else -> colors.onPrimary
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        fondo,
                        RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = res,
                    color = texto,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}