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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.Partido
import com.example.laliga_25_26_borras.elements.PartidoLigaCardResponsive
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
                        PartidoLigaCardResponsive(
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
                    .padding(bottom = 60.dp),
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