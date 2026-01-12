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
import androidx.compose.runtime.saveable.rememberSaveable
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

    // ✅ Guardar solo el ID del equipo seleccionado
    var equipoSeleccionadoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var historial by remember { mutableStateOf<List<Partido>>(emptyList()) }
    var expandedEquipos by remember { mutableStateOf(false) }

    // Seleccionar competición correspondiente
    var expandedDropdown by remember { mutableStateOf(false) }
    var opcionSeleccionada by rememberSaveable { mutableStateOf("LaLiga") }
    var hayMasCompeticiones by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        coroutineScope.launch(Dispatchers.IO) {
            val partidosCopa = db.partidoCopaDao().getAllPartidosCopa()
            hayMasCompeticiones = partidosCopa.isNotEmpty()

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
                if (equipoSeleccionadoId == null) {
                    equipoSeleccionadoId = equipos.firstOrNull()?.id
                }
                actualizarHistorial(equipoSeleccionadoId, db, coroutineScope) { historial = it }
            }
        }
    }

    val equipoSeleccionado = equipos.find { it.id == equipoSeleccionadoId }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.iconlaliga),
            contentDescription = "Fondo LaLiga",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (hayMasCompeticiones) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Button(
                        onClick = { expandedDropdown = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Imagen según la opción seleccionada
                            val imagen = if (opcionSeleccionada == "LaLiga") R.drawable.laliga else R.drawable.iconcopa
                            Image(
                                painter = painterResource(id = imagen),
                                contentDescription = opcionSeleccionada,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(opcionSeleccionada)
                        }
                    }

                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("LaLiga" to R.drawable.laliga, "Copa del Rey" to R.drawable.iconcopa).forEach { (nombre, logo) ->
                            DropdownMenuItem(
                                onClick = {
                                    opcionSeleccionada = nombre
                                    expandedDropdown = false
                                    // Aquí luego puedes actualizar tus tablas según la competición
                                },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = logo),
                                            contentDescription = nombre,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(nombre)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Tabla Clasificación
            Text(
                text = "Clasificación",
                fontSize = 28.sp,
                color = Color.Black,
                modifier = Modifier.padding(vertical = 12.dp)
            )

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
                HorizontalDivider(color = Color.Gray, thickness = 1.dp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Historial
            Text(
                text = "Historial de partidos",
                fontSize = 28.sp,
                color = Color.Black,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // Selector de equipo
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
                        equipoSeleccionado?.let {
                            Image(
                                painter = painterResource(id = it.logo),
                                contentDescription = it.nombre,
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
                                equipoSeleccionadoId = eq.id
                                expandedEquipos = false
                                actualizarHistorial(equipoSeleccionadoId, db, coroutineScope) { historial = it }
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

            // Historial tabla con separadores
            Column(modifier = Modifier.fillMaxWidth()) {
                historial.forEach { partido ->
                    val equipoLocal = equipos.find { it.id == partido.equipoLocalId }
                    val equipoVisitante = equipos.find { it.id == partido.equipoVisitanteId }
                    val resultadoFinal = when {
                        !partido.jugado -> "NJ"
                        partido.golesLocal > partido.golesVisitante -> if (equipoSeleccionado?.id == partido.equipoLocalId) "V" else "D"
                        partido.golesLocal < partido.golesVisitante -> if (equipoSeleccionado?.id == partido.equipoLocalId) "D" else "V"
                        else -> "E"
                    }
                    val color = when (resultadoFinal) {
                        "V" -> Color(0xFF4CAF50)
                        "D" -> Color(0xFFF44336)
                        "E" -> Color(0xFFFFEB3B)
                        else -> Color.Gray
                    }

                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFEFEFEF))
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Jornada
                            Text("J${partido.jornada}", modifier = Modifier.width(40.dp), fontSize = 12.sp)

                            // Columna partido responsive
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                // Equipo Local
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Image(
                                        painter = painterResource(id = equipoLocal?.logo ?: R.drawable.defaultteam),
                                        contentDescription = equipoLocal?.nombre,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = equipoLocal?.nombre ?: "",
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Resultado fijo
                                Box(
                                    modifier = Modifier.width(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${partido.golesLocal}:${partido.golesVisitante}",
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Equipo Visitante
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Image(
                                        painter = painterResource(id = equipoVisitante?.logo ?: R.drawable.defaultteam),
                                        contentDescription = equipoVisitante?.nombre,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = equipoVisitante?.nombre ?: "",
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            // Resultado final V/E/D/NJ
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(color),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(resultadoFinal, fontSize = 12.sp, color = Color.Black)
                            }
                        }
                        HorizontalDivider(color = Color.Gray, thickness = 1.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(64.dp))

            // Botón Volver fijo arriba 80.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 80.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Button(
                    onClick = onVolver,
                    modifier = Modifier
                        .height(48.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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

// Función auxiliar
fun actualizarHistorial(
    equipoId: Int?,
    db: LigaDatabase,
    coroutineScope: CoroutineScope,
    historialSetter: (List<Partido>) -> Unit
) {
    if (equipoId == null) {
        historialSetter(emptyList())
        return
    }

    coroutineScope.launch(Dispatchers.IO) {
        val partidos = db.partidoDao()
            .getAllPartidos()
            .filter { it.equipoLocalId == equipoId || it.equipoVisitanteId == equipoId }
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