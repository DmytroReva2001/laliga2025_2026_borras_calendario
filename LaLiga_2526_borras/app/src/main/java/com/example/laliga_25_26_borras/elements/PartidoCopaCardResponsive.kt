package com.example.laliga_25_26_borras.elements

import androidx.compose.foundation.Image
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
fun PartidoCopaCardResponsive(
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
                EquipoCopaCardResponsive(db, equipoLocal, partido.jornada)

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

                EquipoCopaCardResponsive(db, equipoVisitante, partido.jornada)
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
fun EquipoCopaCardResponsive(db: LigaDatabase, equipo: Equipo?, jornadaActual: Int) {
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