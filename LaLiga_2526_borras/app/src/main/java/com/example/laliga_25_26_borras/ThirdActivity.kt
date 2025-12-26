package com.example.laliga_25_26_borras

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
    var jornadaSeleccionada by remember { mutableIntStateOf(1) }
    var partidosPorJornada by remember { mutableStateOf<List<Partido>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    // Cargar jornadas y partidos
    LaunchedEffect(Unit) {
        val partidos = db.partidoDao().getAllPartidos()
        val jornadasUnicas = partidos.map { it.jornada }.distinct().sorted()
        jornadas = jornadasUnicas
        if (jornadasUnicas.isNotEmpty()) {
            jornadaSeleccionada = jornadasUnicas.first()
            partidosPorJornada = partidos.filter { it.jornada == jornadaSeleccionada }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo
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
            // Arriba: Temporada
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

            // Medio: selector de jornada y partidos
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Top
            ) {
                // Selector de jornada tipo Dropdown
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Jornada $jornadaSeleccionada")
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
                                    coroutineScope.launch {
                                        val todos = db.partidoDao().getAllPartidos()
                                        partidosPorJornada = todos.filter { it.jornada == j }
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Lista de partidos
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(partidosPorJornada) { partido ->
                        PartidoCard(
                            db = db,
                            partido = partido,
                            onFinalizar = { golesLocal, golesVisitante ->
                                coroutineScope.launch(Dispatchers.IO) {
                                    db.partidoDao().updateGoles(
                                        partido.id,
                                        golesLocal,
                                        golesVisitante
                                    )
                                    db.partidoDao().updateJugado(partido.id, true)
                                    val todos = db.partidoDao().getAllPartidos()
                                    withContext(Dispatchers.Main) {
                                        partidosPorJornada =
                                            todos.filter { it.jornada == jornadaSeleccionada }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Abajo: botones Salir y Clasificación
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
                        // Abrir nueva activity de clasificación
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

// La tarjeta del partido
@Composable
fun PartidoCard(
    db: LigaDatabase,
    partido: Partido,
    onFinalizar: (Int, Int) -> Unit
) {
    var golesLocal by remember { mutableIntStateOf(partido.golesLocal) }
    var golesVisitante by remember { mutableIntStateOf(partido.golesVisitante) }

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
                EquipoCard(equipo = equipoLocal, tipo = "Local")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = golesLocal.toString(),
                        onValueChange = { golesLocal = it.toIntOrNull() ?: 0 },
                        modifier = Modifier.width(50.dp),
                        singleLine = true
                    )
                    Text(":", fontSize = 20.sp)
                    TextField(
                        value = golesVisitante.toString(),
                        onValueChange = { golesVisitante = it.toIntOrNull() ?: 0 },
                        modifier = Modifier.width(50.dp),
                        singleLine = true
                    )
                }
                EquipoCard(equipo = equipoVisitante, tipo = "Visitante")
            }

            Button(
                onClick = { onFinalizar(golesLocal, golesVisitante) },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFA500),
                    contentColor = Color.White)
            ) {
                Text("Finalizar partido")
            }
        }
    }
}

@Composable
fun EquipoCard(equipo: Equipo?, tipo: String) {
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
                .padding(4.dp)
        ) {
            Image(
                painter = painterResource(id = equipo?.logo ?: R.drawable.defaultteam),
                contentDescription = equipo?.nombre,
                modifier = Modifier.size(50.dp)
            )
            Text(text = equipo?.nombre ?: "Desconocido", fontSize = 14.sp)
            Text(text = tipo, fontSize = 12.sp)
        }
    }
}