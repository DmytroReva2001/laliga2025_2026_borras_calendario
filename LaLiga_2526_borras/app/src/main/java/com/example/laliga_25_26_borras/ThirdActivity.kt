package com.example.laliga_25_26_borras

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.bd.Equipo
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.Partido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ThirdActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = LigaDatabase.getDatabase(this)

        setContent {
            ThirdActivityContent(
                db = db,
                onSalir = {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            )
        }
    }
}

@Composable
fun ThirdActivityContent(
    db: LigaDatabase,
    onSalir: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var jornadas by remember { mutableStateOf<List<Int>>(emptyList()) }
    var jornadaSeleccionada by rememberSaveable { mutableStateOf<Int?>(null) }
    var partidosPorJornada by remember { mutableStateOf<List<Partido>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val partidos = db.partidoDao().getAllPartidos()
        val jornadasUnicas = partidos.map { it.jornada }.distinct().sorted()
        jornadas = jornadasUnicas

        if (jornadasUnicas.isNotEmpty() && jornadaSeleccionada == null) {
            jornadaSeleccionada = jornadasUnicas.first()
        }

        jornadaSeleccionada?.let { sel ->
            partidosPorJornada = partidos.filter { it.jornada == sel }
        }
    }

    fun refreshPartidos(jornada: Int) {
        coroutineScope.launch(Dispatchers.IO) {
            val todos = db.partidoDao().getAllPartidos()
            val filtrados = todos.filter { it.jornada == jornada }
            withContext(Dispatchers.Main) {
                partidosPorJornada = filtrados
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.laliga),
            contentDescription = "Fondo LaLiga",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Temporada",
                    fontSize = 30.sp,
                    color = Color.Black
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Top
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Jornada ${jornadaSeleccionada ?: 1}")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        jornadas.forEach { j ->
                            DropdownMenuItem(
                                text = { Text("Jornada $j") },
                                onClick = {
                                    expanded = false
                                    jornadaSeleccionada = j
                                    refreshPartidos(j)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(partidosPorJornada, key = { it.id }) { partido ->
                        PartidoCardResponsive(
                            db = db,
                            partido = partido,
                            onFinalizar = { golesLocalUI, golesVisitanteUI, modificar ->
                                coroutineScope.launch(Dispatchers.IO) {
                                    if (modificar) {
                                        db.partidoDao().updateGoles(partido.id, 0, 0)
                                        db.partidoDao().updateJugado(partido.id, false)
                                    } else {
                                        db.partidoDao().updateGoles(
                                            partido.id,
                                            golesLocalUI,
                                            golesVisitanteUI
                                        )
                                        db.partidoDao().updateJugado(partido.id, true)
                                    }
                                    jornadaSeleccionada?.let { refreshPartidos(it) }
                                }
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = onSalir,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Salir")
                }

                Button(
                    onClick = {
                        context.startActivity(Intent(context, ClasificacionActivity::class.java))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0066CC),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Clasificación")
                }
            }
        }
    }
}

@Composable
fun PartidoCardResponsive(
    db: LigaDatabase,
    partido: Partido,
    onFinalizar: (Int, Int, Boolean) -> Unit
) {
    var golesLocalUI by remember { mutableStateOf(partido.golesLocal) }
    var golesVisitanteUI by remember { mutableStateOf(partido.golesVisitante) }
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
                EquipoCardResponsive(db, equipoLocal, partido.jornada)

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

                EquipoCardResponsive(db, equipoVisitante, partido.jornada)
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
fun EquipoCardResponsive(db: LigaDatabase, equipo: Equipo?, jornadaActual: Int) {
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

            // Si hay menos de 3 partidos, rellenar con "NJ"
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