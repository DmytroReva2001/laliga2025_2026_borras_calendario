package com.example.laliga_25_26_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
            // Todos los equipos
            val todosLosEquipos: List<Equipo> = db.equipoDao().getAllEquipos()
            val tabla = todosLosEquipos.map { EquipoClasificacion(it.id, it.nombre, it.logo) }
                .associateBy { it.id }
                .toMutableMap()

            // Partidos jugados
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

            // Ordenar por PTS, DG, GF
            val listaOrdenada = tabla.values.sortedWith(
                compareByDescending<EquipoClasificacion> { it.PTS }
                    .thenByDescending { it.DG }
                    .thenByDescending { it.GF }
            )

            withContext(Dispatchers.Main) { clasificacion = listaOrdenada }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título grande
            Text(
                text = "Clasificación",
                fontSize = 32.sp,
                color = Color.Black,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            // Encabezado de tabla
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Gray)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Equipo", fontSize = 14.sp, modifier = Modifier.width(160.dp))
                Text("PJ", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("V", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("E", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("D", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("GF", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("GC", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("DG", fontSize = 14.sp, modifier = Modifier.width(30.dp))
                Text("PTS", fontSize = 14.sp, modifier = Modifier.width(30.dp))
            }

            // Filas de equipos
            clasificacion.forEach { eq ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                        .background(Color.LightGray)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(160.dp)
                    ) {
                        Image(
                            painter = painterResource(id = eq.logo),
                            contentDescription = eq.nombre,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(eq.nombre, fontSize = 14.sp)
                    }
                    Text(eq.PJ.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.V.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.E.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.D.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.GF.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.GC.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.DG.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                    Text(eq.PTS.toString(), fontSize = 14.sp, modifier = Modifier.width(30.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botón volver
            Button(
                onClick = onVolver,
                modifier = Modifier
                    .height(50.dp)
                    .width(200.dp)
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