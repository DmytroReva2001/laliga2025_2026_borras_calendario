package com.example.laliga_25_26_borras.elements

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.R
import com.example.laliga_25_26_borras.bd.Equipo
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.PartidoCopa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PartidoCopaCardResponsive(
    db: LigaDatabase,
    partido: PartidoCopa,
    onFinalizar: (Int, Int, Boolean) -> Unit
) {
    val context = LocalContext.current
    var golesLocalUI by remember { mutableStateOf(partido.golesPrimerEquipo) }
    var golesVisitanteUI by remember { mutableStateOf(partido.golesSegundoEquipo) }
    var editEnabled by remember { mutableStateOf(!partido.jugado) }

    var equipoLocal by remember { mutableStateOf<Equipo?>(null) }
    var equipoVisitante by remember { mutableStateOf<Equipo?>(null) }
    var partidoEliminatoria by remember { mutableStateOf<PartidoCopa?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(partido) {
        coroutineScope.launch(Dispatchers.IO) {
            val local = db.equipoDao().getEquipoById(partido.primerEquipoId)
            val visitante = db.equipoDao().getEquipoById(partido.segundoEquipoId)
            withContext(Dispatchers.Main) {
                equipoLocal = local
                equipoVisitante = visitante
                editEnabled = !partido.jugado

                if (partido.ronda.contains("| Ida", ignoreCase = true))
                {
                    partidoEliminatoria = db.partidoCopaDao().getPartidoById(partido.id+1)
                }
                else if (partido.ronda.contains("| Vuelta", ignoreCase = true))
                {
                    partidoEliminatoria = db.partidoCopaDao().getPartidoById(partido.id-1)
                }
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
                EquipoCopaCardResponsive(equipoLocal)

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

                EquipoCopaCardResponsive(equipoVisitante)
            }

            Button(
                onClick = {
                    if (editEnabled) {
                        when {

                            // 1️⃣ Equipos no definidos
                            !equipoLocal.estaDefinido() || !equipoVisitante.estaDefinido() -> {
                                Toast.makeText(
                                    context,
                                    "No es posible finalizar partido sin equipos definidos",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // 2️⃣ No permitir empate en Final
                            partido.ronda.contains("| Final", ignoreCase = true) &&
                                    golesLocalUI == golesVisitanteUI -> {
                                Toast.makeText(
                                    context,
                                    "La Final no puede terminar en empate.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // 3️⃣ No permitir empate en eliminatoria ida/vuelta
                            partidoEliminatoria != null &&
                                    partidoEliminatoria!!.jugado &&
                                    golesLocalUI + partidoEliminatoria!!.golesSegundoEquipo ==
                                    golesVisitanteUI + partidoEliminatoria!!.golesPrimerEquipo -> {
                                Toast.makeText(
                                    context,
                                    "La eliminatoria no puede terminar en empate.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // No permitir empate en la Final
                            partido.ronda.contains("| Final", ignoreCase = true) &&
                                    golesLocalUI == golesVisitanteUI -> {
                                Toast.makeText(
                                    context,
                                    "La Final no puede terminar en empate.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // Correcto
                            else -> {
                                onFinalizar(golesLocalUI, golesVisitanteUI, false)
                                editEnabled = false
                            }
                        }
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

fun Equipo?.estaDefinido(): Boolean {
    return this != null && this.nombre != "Por definir" && this.logo != R.drawable.undefinedteam
}

@Composable
fun EquipoCopaCardResponsive(equipo: Equipo?) {
    // Esta tarjeta NO muestra historial de partidos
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
                painter = painterResource(id = equipo?.logo ?: R.drawable.undefinedteam),
                contentDescription = equipo?.nombre,
                modifier = Modifier.size(50.dp)
            )
            Text(
                text = equipo?.nombre ?: "Por definir",
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}