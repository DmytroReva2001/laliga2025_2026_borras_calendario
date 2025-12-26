package com.example.laliga_25_26_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.bd.Equipo
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.Partido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.laliga_25_26_borras.R

class ClasificacionActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = LigaDatabase.getDatabase(this)

        setContent {
            ClasificacionScreen(db = db, onVolver = { finish() })
        }
    }
}

@Composable
fun ClasificacionScreen(db: LigaDatabase, onVolver: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    var clasificacion by remember { mutableStateOf<List<EquipoClasificacion>>(emptyList()) }

    LaunchedEffect(Unit) {
        coroutineScope.launch(Dispatchers.IO) {
            val todosLosEquipos: List<Equipo> = db.equipoDao().getAllEquipos()
            val tabla = todosLosEquipos.map { EquipoClasificacion(it.id, it.nombre, it.logo) }
                .associateBy { it.id }
                .toMutableMap()

            val partidos: List<Partido> = db.partidoDao().getPartidosJugados()
            partidos.forEach { partido ->
                val local = tabla[partido.equipoLocalId] ?: return@forEach
                val visitante = tabla[partido.equipoVisitanteId] ?: return@forEach

                local.PJ += 1
                visitante.PJ += 1
                local.GF += partido.golesLocal
                local.GC += partido.golesVisitante
                visitante.GF += partido.golesVisitante
                visitante.GC += partido.golesLocal
                local.DG = local.GF - local.GC
                visitante.DG = visitante.GF - visitante.GC

                when {
                    partido.golesLocal > partido.golesVisitante -> {
                        local.V += 1
                        local.PTS += 3
                        visitante.D += 1
                    }
                    partido.golesLocal < partido.golesVisitante -> {
                        visitante.V += 1
                        visitante.PTS += 3
                        local.D += 1
                    }
                    else -> {
                        local.E += 1
                        visitante.E += 1
                        local.PTS += 1
                        visitante.PTS += 1
                    }
                }
            }

            val listaOrdenada = tabla.values.sortedWith(
                compareByDescending<EquipoClasificacion> { it.PTS }
                    .thenByDescending { it.DG }
                    .thenByDescending { it.GF }
            )

            withContext(Dispatchers.Main) { clasificacion = listaOrdenada }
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
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Clasificación",
                fontSize = 28.sp,
                color = Color.Black,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // Encabezado de tabla
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Gray)
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text("Equipo", fontSize = 12.sp, modifier = Modifier.weight(3f))
                Text("PJ", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("V", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("E", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("D", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("GF", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("GC", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("DG", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("PTS", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }

            // Filas de equipos
            clasificacion.forEach { eq ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEFEFEF))
                        .padding(vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(3f)
                    ) {
                        Image(
                            painter = painterResource(id = eq.logo),
                            contentDescription = eq.nombre,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(eq.nombre, fontSize = 12.sp)
                    }
                    Text(eq.PJ.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.V.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.E.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.D.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.GF.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.GC.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.DG.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text(eq.PTS.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onVolver,
                modifier = Modifier
                    .height(48.dp)
                    .width(180.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White
                )
            ) {
                Text("Volver")
            }
        }
    }
}

// Clase auxiliar
data class EquipoClasificacion(
    val id: Int,
    val nombre: String,
    val logo: Int,
    var PJ: Int = 0,
    var V: Int = 0,
    var E: Int = 0,
    var D: Int = 0,
    var GF: Int = 0,
    var GC: Int = 0,
    var DG: Int = 0,
    var PTS: Int = 0
)