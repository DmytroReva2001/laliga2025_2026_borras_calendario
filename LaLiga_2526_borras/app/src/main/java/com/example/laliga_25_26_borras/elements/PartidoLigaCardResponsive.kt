package com.example.laliga_25_26_borras.elements

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.R
import com.example.laliga_25_26_borras.bd.Equipo
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.Partido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                EquipoLigaCardResponsive(db, equipoLocal, partido.jornada)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.weight(1f)
                ) {
                    // Local
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { if (editEnabled) golesLocalUI++ },
                            enabled = editEnabled
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (editEnabled) R.drawable.plus else R.drawable.plus_deshabilitado
                                ),
                                contentDescription = "Sumar"
                            )
                        }
                        Text(text = golesLocalUI.toString(), fontSize = 20.sp)
                        IconButton(
                            onClick = { if (editEnabled && golesLocalUI > 0) golesLocalUI-- },
                            enabled = editEnabled
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (editEnabled) R.drawable.menos else R.drawable.menos_deshabilitado
                                ),
                                contentDescription = "Restar"
                            )
                        }
                    }

                    // Visitante
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { if (editEnabled) golesVisitanteUI++ },
                            enabled = editEnabled
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (editEnabled) R.drawable.plus else R.drawable.plus_deshabilitado
                                ),
                                contentDescription = "Sumar"
                            )
                        }
                        Text(text = golesVisitanteUI.toString(), fontSize = 20.sp)
                        IconButton(
                            onClick = { if (editEnabled && golesVisitanteUI > 0) golesVisitanteUI-- },
                            enabled = editEnabled
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (editEnabled) R.drawable.menos else R.drawable.menos_deshabilitado
                                ),
                                contentDescription = "Restar"
                            )
                        }
                    }
                }

                EquipoLigaCardResponsive(db, equipoVisitante, partido.jornada)
            }

            Button(
                onClick = {
                    if (editEnabled) {
                        onFinalizar(golesLocalUI, golesVisitanteUI, false)
                        editEnabled = false
                    } else {
                        onFinalizar(golesLocalUI, golesVisitanteUI, true)
                        editEnabled = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (editEnabled) Color(0xFFFFA500) else Color.Gray,
                    contentColor = Color.White
                )
            ) {
                Text(if (editEnabled) "Finalizar partido" else "Modificar resultado")
            }
        }
    }
}

@Composable
fun EquipoLigaCardResponsive(db: LigaDatabase, equipo: Equipo?, jornadaActual: Int) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(120.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp)
        ) {
            Image(
                painter = painterResource(id = equipo?.logo ?: R.drawable.defaultteam),
                contentDescription = equipo?.nombre,
                modifier = Modifier.size(50.dp)
            )
            Text(
                text = equipo?.nombre ?: "Desconocido",
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (equipo != null) {
                LastThreeMatchesRow(db, equipo.id, jornadaActual)
            } else {
                Box(
                    modifier = Modifier
                        .height(20.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "NJ", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun LastThreeMatchesRow(db: LigaDatabase, equipoId: Int, jornadaActual: Int) {
    var lastThreeResults by remember { mutableStateOf(listOf<String>()) }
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

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        lastThreeResults.forEach { res ->
            val color = when (res) {
                "V" -> Color(0xFF4CAF50)
                "E" -> Color(0xFFFFEB3B)
                "D" -> Color(0xFFF44336)
                else -> Color.Gray
            }
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = res,
                    fontSize = 12.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}