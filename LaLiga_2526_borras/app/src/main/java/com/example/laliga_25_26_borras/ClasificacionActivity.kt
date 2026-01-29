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
import com.example.laliga_25_26_borras.bd.*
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

    var todosEquipos by remember { mutableStateOf<List<Equipo>>(emptyList()) }
    var equiposLiga by remember { mutableStateOf<List<Equipo>>(emptyList()) }
    var clasificacion by remember { mutableStateOf<List<EquipoClasificacion>>(emptyList()) }
    var historialLiga by remember { mutableStateOf<List<Partido>>(emptyList()) }
    var historialCopaDelRey by remember { mutableStateOf<List<PartidoCopa>>(emptyList()) }
    var historialSupercopa by remember { mutableStateOf<List<PartidoCopa>>(emptyList()) }

    var equipoSeleccionadoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var expandedEquipos by remember { mutableStateOf(false) }

    // Dropdown competiciones
    var expandedDropdown by remember { mutableStateOf(false) }
    var opcionSeleccionada by rememberSaveable { mutableStateOf("LaLiga") }
    var hayMasCompeticiones by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        coroutineScope.launch(Dispatchers.IO) {
            // Equipos
            todosEquipos = db.equipoDao().getAllEquipos()
            equiposLiga = db.equipoDao().getEquiposLiga()

            // Partidos de Copa del Rey
            val partidosCopaDelRey = db.partidoCopaDao().getAllPartidosCopaDelRey()
            historialCopaDelRey = partidosCopaDelRey

            // Partidos de Supercopa
            val partidosSupercopa = db.partidoCopaDao().getAllPartidosSupercopa()
            historialSupercopa = partidosSupercopa

            hayMasCompeticiones = partidosCopaDelRey.isNotEmpty()

            // Clasificación LaLiga
            val tabla = equiposLiga
                .map { EquipoClasificacion(it.id, it.nombre, it.logo) }
                .associateBy { it.id }
                .toMutableMap()

            val partidosLiga = db.partidoDao().getPartidosJugados()
            partidosLiga.forEach { partido ->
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
                if (equipoSeleccionadoId == null) equipoSeleccionadoId = todosEquipos.firstOrNull()?.id
                actualizarHistorial(equipoSeleccionadoId, db, coroutineScope) { historialLiga = it }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.laliga),
            contentDescription = "Fondo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // --- Dropdown competiciones ---
            if (hayMasCompeticiones) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Button(
                        onClick = { expandedDropdown = true },
                        modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.Black)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val imagen = when(opcionSeleccionada) {
                                "LaLiga" -> R.drawable.iconlaliga
                                "Copa del Rey" -> R.drawable.iconcopa
                                "Supercopa" -> R.drawable.iconsupercopa
                                else -> R.drawable.iconlaliga
                            }
                            Image(painter = painterResource(id = imagen), contentDescription = opcionSeleccionada, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(opcionSeleccionada)
                        }
                    }

                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "LaLiga" to R.drawable.iconlaliga,
                            "Copa del Rey" to R.drawable.iconcopa,
                            "Supercopa" to R.drawable.iconsupercopa
                        ).forEach { (nombre, logo) ->
                            DropdownMenuItem(
                                onClick = { opcionSeleccionada = nombre; expandedDropdown = false },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(painter = painterResource(id = logo), contentDescription = nombre, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(nombre)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Contenido según competición ---
            when (opcionSeleccionada) {
                "LaLiga" -> ContenidoLaLiga(
                    clasificacion = clasificacion,
                    equipos = equiposLiga,
                    equipoSeleccionadoId = equipoSeleccionadoId,
                    historial = historialLiga,
                    expandedEquipos = expandedEquipos,
                    onEquipoSelect = { id ->
                        equipoSeleccionadoId = id
                        actualizarHistorial(equipoSeleccionadoId, db, coroutineScope) { historialLiga = it }
                    },
                    onExpandedEquiposChange = { expandedEquipos = it }
                )
                "Copa del Rey" -> ContenidoCopaDelRey(
                    equipos = todosEquipos,
                    historial = historialCopaDelRey
                )
                "Supercopa" -> ContenidoSupercopa(
                    equipos = todosEquipos,
                    historial = historialSupercopa
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            // Botón Volver
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 80.dp), contentAlignment = Alignment.BottomCenter) {
                Button(
                    onClick = onVolver,
                    modifier = Modifier.height(48.dp).fillMaxWidth().padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
                ) { Text("Volver") }
            }
        }
    }
}

// --- CONTENIDOS ---

@Composable
fun ContenidoSupercopa(equipos: List<Equipo>, historial: List<PartidoCopa>) {

    // Buscar final de la Supercopa y campeón
    val partidoFinal = historial.find {
        it.ronda.equals("Supercopa | Final", ignoreCase = true) && it.jugado
    }

    val equipoGanador = when {
        partidoFinal == null -> null
        partidoFinal.golesPrimerEquipo > partidoFinal.golesSegundoEquipo ->
            equipos.find { it.id == partidoFinal.primerEquipoId }
        partidoFinal.golesPrimerEquipo < partidoFinal.golesSegundoEquipo ->
            equipos.find { it.id == partidoFinal.segundoEquipoId }
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Título
        Text("Supercopa", fontSize = 28.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))

        // Imagen de la Supercopa
        Image(
            painter = painterResource(id = R.drawable.supercopaimg),
            contentDescription = "Supercopa",
            modifier = Modifier.size(150.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Campeón
        val logoSize = 120.dp
        val fondoSize = 160.dp
        Box(modifier = Modifier.size(fondoSize), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(id = R.drawable.medalla),
                contentDescription = null,
                modifier = Modifier.size(fondoSize)
            )
            Image(
                painter = painterResource(id = equipoGanador?.logo ?: R.drawable.undefinedteam),
                contentDescription = equipoGanador?.nombre ?: "Equipo campeón",
                modifier = Modifier.size(logoSize)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Historial
        Text(
            "Historial de partidos",
            fontSize = 28.sp,
            color = Color.Black,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        val partidosPorRonda = historial.groupBy { it.ronda }

        Column(modifier = Modifier.fillMaxWidth()) {
            partidosPorRonda.forEach { (ronda, partidos) ->

                Text(
                    ronda,
                    fontSize = 18.sp,
                    color = Color.DarkGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFDADADA))
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                partidos.forEach { partido ->
                    val equipo1 = equipos.find { it.id == partido.primerEquipoId }
                    val equipo2 = equipos.find { it.id == partido.segundoEquipoId }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEFEFEF))
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(id = equipo1?.logo ?: R.drawable.undefinedteam),
                                    contentDescription = equipo1?.nombre,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    equipo1?.nombre ?: "",
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Box(
                                modifier = Modifier.width(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${partido.golesPrimerEquipo}:${partido.golesSegundoEquipo}",
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(id = equipo2?.logo ?: R.drawable.undefinedteam),
                                    contentDescription = equipo2?.nombre,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    equipo2?.nombre ?: "",
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.Gray, thickness = 1.dp)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ContenidoLaLiga(
    clasificacion: List<EquipoClasificacion>,
    equipos: List<Equipo>,
    equipoSeleccionadoId: Int?,
    historial: List<Partido>,
    expandedEquipos: Boolean,
    onEquipoSelect: (Int) -> Unit,
    onExpandedEquiposChange: (Boolean) -> Unit
) {
    val equipoSeleccionado = equipos.find { it.id == equipoSeleccionadoId }

    // --- Tabla Clasificación ---
    Text("Clasificación", fontSize = 28.sp, color = Color.Black, modifier = Modifier.padding(vertical = 12.dp))

    Row(
        modifier = Modifier.fillMaxWidth().background(Color.Gray).padding(vertical = 2.dp),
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
            modifier = Modifier.fillMaxWidth().background(Color(0xFFEFEFEF)).padding(vertical = 2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(3f)) {
                Image(painter = painterResource(id = eq.logo), contentDescription = eq.nombre, modifier = Modifier.size(20.dp))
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

    // --- Historial ---
    Text("Historial de partidos", fontSize = 28.sp, color = Color.Black, modifier = Modifier.padding(vertical = 12.dp))

    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Button(
            onClick = { onExpandedEquiposChange(true) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.Black)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                equipoSeleccionado?.let {
                    Image(painter = painterResource(id = it.logo), contentDescription = it.nombre, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(equipoSeleccionado?.nombre ?: "Seleccionar equipo")
            }
        }

        DropdownMenu(expanded = expandedEquipos, onDismissRequest = { onExpandedEquiposChange(false) }, modifier = Modifier.fillMaxWidth()) {
            equipos.forEach { eq ->
                DropdownMenuItem(
                    onClick = { onEquipoSelect(eq.id); onExpandedEquiposChange(false) },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painter = painterResource(id = eq.logo), contentDescription = eq.nombre, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(eq.nombre)
                        }
                    }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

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
                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFEFEFEF)).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("J${partido.jornada}", modifier = Modifier.width(40.dp), fontSize = 12.sp)
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Image(painter = painterResource(id = equipoLocal?.logo ?: R.drawable.undefinedteam), contentDescription = equipoLocal?.nombre, modifier = Modifier.size(20.dp))
                            Text(equipoLocal?.nombre ?: "", fontSize = 10.sp, textAlign = TextAlign.Center)
                        }
                        Box(modifier = Modifier.width(40.dp), contentAlignment = Alignment.Center) {
                            Text("${partido.golesLocal}:${partido.golesVisitante}", fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Image(painter = painterResource(id = equipoVisitante?.logo ?: R.drawable.undefinedteam), contentDescription = equipoVisitante?.nombre, modifier = Modifier.size(20.dp))
                            Text(equipoVisitante?.nombre ?: "", fontSize = 10.sp, textAlign = TextAlign.Center)
                        }
                    }
                    Box(modifier = Modifier.size(24.dp).background(color), contentAlignment = Alignment.Center) {
                        Text(resultadoFinal, fontSize = 12.sp, color = Color.Black)
                    }
                }
                HorizontalDivider(color = Color.Gray, thickness = 1.dp)
            }
        }
    }
}

@Composable
fun ContenidoCopaDelRey(equipos: List<Equipo>, historial: List<PartidoCopa>) {
    // Buscar campeón de Copa del Rey
    val partidoFinal = historial.find { it.ronda.equals("Copa del Rey | Final", ignoreCase = true) && it.jugado }
    val equipoGanador = when {
        partidoFinal == null -> null
        partidoFinal.golesPrimerEquipo > partidoFinal.golesSegundoEquipo -> equipos.find { it.id == partidoFinal.primerEquipoId }
        partidoFinal.golesPrimerEquipo < partidoFinal.golesSegundoEquipo -> equipos.find { it.id == partidoFinal.segundoEquipoId }
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título Copa
        Text("Copa del Rey", fontSize = 28.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))

        // Imagen de la copa
        Image(
            painter = painterResource(id = R.drawable.copadelreyimg),
            contentDescription = "Copa del Rey",
            modifier = Modifier.size(150.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Logo campeón con fondo
        val logoSize = 120.dp
        val fondoSize = 160.dp
        Box(modifier = Modifier.size(fondoSize), contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = R.drawable.medalla), contentDescription = null, modifier = Modifier.size(fondoSize))
            Image(
                painter = painterResource(id = equipoGanador?.logo ?: R.drawable.undefinedteam),
                contentDescription = equipoGanador?.nombre ?: "Equipo campeón",
                modifier = Modifier.size(logoSize)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Historial de partidos por ronda
        Text("Historial de partidos", fontSize = 28.sp, color = Color.Black, modifier = Modifier.padding(vertical = 12.dp))

        val partidosPorRonda = historial.groupBy { it.ronda }

        Column(modifier = Modifier.fillMaxWidth()) {
            partidosPorRonda.forEach { (ronda, partidos) ->
                Text(
                    ronda,
                    fontSize = 18.sp,
                    color = Color.DarkGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFDADADA))
                        .padding(vertical = 4.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))

                partidos.forEach { partido ->
                    val equipo1 = equipos.find { it.id == partido.primerEquipoId }
                    val equipo2 = equipos.find { it.id == partido.segundoEquipoId }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEFEFEF))
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Image(
                                    painter = painterResource(id = equipo1?.logo ?: R.drawable.undefinedteam),
                                    contentDescription = equipo1?.nombre,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(equipo1?.nombre ?: "", fontSize = 10.sp, textAlign = TextAlign.Center)
                            }

                            Box(modifier = Modifier.width(40.dp), contentAlignment = Alignment.Center) {
                                Text("${partido.golesPrimerEquipo}:${partido.golesSegundoEquipo}", fontSize = 12.sp, textAlign = TextAlign.Center)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Image(
                                    painter = painterResource(id = equipo2?.logo ?: R.drawable.undefinedteam),
                                    contentDescription = equipo2?.nombre,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(equipo2?.nombre ?: "", fontSize = 10.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    HorizontalDivider(color = Color.Gray, thickness = 1.dp)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

// Actualizar historial de LaLiga por equipo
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
        val partidos = db.partidoDao().getAllPartidos().filter { it.equipoLocalId == equipoId || it.equipoVisitanteId == equipoId }.sortedBy { it.jornada }
        withContext(Dispatchers.Main) { historialSetter(partidos) }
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