package com.example.laliga_25_26_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.bd.Equipo
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.Partido
import kotlinx.coroutines.CoroutineScope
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
    var equipos by remember { mutableStateOf<List<Equipo>>(emptyList()) }
    var equipoSeleccionado by remember { mutableStateOf<Equipo?>(null) }
    var historial by remember { mutableStateOf<List<Partido>>(emptyList()) }
    var expandedEquipos by remember { mutableStateOf(false) }

    // Cargar clasificación y lista de equipos
    LaunchedEffect(Unit) {
        coroutineScope.launch(Dispatchers.IO) {
            equipos = db.equipoDao().getAllEquipos()
            val tabla = equipos.map { EquipoClasificacion(it.id, it.nombre, it.logo) }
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

            withContext(Dispatchers.Main) {
                clasificacion = listaOrdenada
                equipoSeleccionado = equipos.firstOrNull()
                actualizarHistorial(equipoSeleccionado, db, coroutineScope) { historial = it }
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
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título Clasificación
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
                Text("PJ", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("V", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("E", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("D", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("GF", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("GC", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("DG", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text("PTS", fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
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
                    Text(eq.PJ.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.V.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.E.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.D.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.GF.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.GC.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.DG.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(eq.PTS.toString(), fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Título Historial
            Text(
                text = "Historial de partidos",
                fontSize = 28.sp,
                color = Color.Black,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // Selector de equipo con logo
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Button(
                    onClick = { expandedEquipos = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.LightGray,
                        contentColor = Color.Black
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (equipoSeleccionado != null) {
                            Image(
                                painter = painterResource(id = equipoSeleccionado!!.logo),
                                contentDescription = equipoSeleccionado!!.nombre,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(equipoSeleccionado?.nombre ?: "Seleccionar equipo")
                    }
                }

                DropdownMenu(
                    expanded = expandedEquipos,
                    onDismissRequest = { expandedEquipos = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    equipos.forEach { eq ->
                        DropdownMenuItem(
                            onClick = {
                                equipoSeleccionado = eq
                                expandedEquipos = false
                                actualizarHistorial(equipoSeleccionado, db, coroutineScope) { historial = it }
                            },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = eq.logo),
                                        contentDescription = eq.nombre,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(eq.nombre)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Historial de partidos
            Column(modifier = Modifier.fillMaxWidth()) {
                historial.forEach { partido ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEFEFEF))
                            .padding(vertical = 4.dp)
                    ) {
                        // Columna 1: Jornada
                        Text("J${partido.jornada}", modifier = Modifier.width(40.dp), fontSize = 12.sp)

                        // Columna 2: partidos y resultado centrado
                        val equipoLocal = equipos.find { it.id == partido.equipoLocalId }
                        val equipoVisitante = equipos.find { it.id == partido.equipoVisitanteId }
                        Box(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = equipoLocal?.logo ?: R.drawable.defaultteam),
                                        contentDescription = equipoLocal?.nombre,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(equipoLocal?.nombre ?: "", fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(equipoVisitante?.nombre ?: "", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Image(
                                        painter = painterResource(id = equipoVisitante?.logo ?: R.drawable.defaultteam),
                                        contentDescription = equipoVisitante?.nombre,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Resultado centrado
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("${partido.golesLocal}:${partido.golesVisitante}", fontSize = 12.sp, textAlign = TextAlign.Center)
                            }
                        }

                        // Columna 3: V/E/D/NJ
                        val resultado = when {
                            !partido.jugado -> "NJ"
                            partido.golesLocal > partido.golesVisitante -> if (equipoSeleccionado?.id == partido.equipoLocalId) "V" else "D"
                            partido.golesLocal < partido.golesVisitante -> if (equipoSeleccionado?.id == partido.equipoLocalId) "D" else "V"
                            else -> "E"
                        }

                        val color = when (resultado) {
                            "V" -> Color(0xFF4CAF50)
                            "D" -> Color(0xFFF44336)
                            "E" -> Color(0xFFFFEB3B)
                            else -> Color.Gray
                        }

                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(24.dp)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(resultado, fontSize = 12.sp, color = Color.Black, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón Volver fijo al bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, top = 16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Button(
                    onClick = onVolver,
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(48.dp),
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
}

// Función auxiliar para actualizar historial de un equipo
fun actualizarHistorial(
    equipo: Equipo?,
    db: LigaDatabase,
    coroutineScope: CoroutineScope,
    historialSetter: (List<Partido>) -> Unit
) {
    if (equipo == null) {
        historialSetter(emptyList())
        return
    }

    coroutineScope.launch(Dispatchers.IO) {
        val partidos = db.partidoDao()
            .getAllPartidos()
            .filter { it.equipoLocalId == equipo.id || it.equipoVisitanteId == equipo.id }
            .sortedBy { it.jornada }
        withContext(Dispatchers.Main) {
            historialSetter(partidos)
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