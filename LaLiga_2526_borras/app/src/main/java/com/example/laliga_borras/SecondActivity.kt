package com.example.laliga_borras

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.core.content.ContextCompat
import com.example.laliga_borras.ui.theme.LigaTheme
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.bd.Equipo
import com.example.laliga_borras.bd.LigaDatabase
import com.example.laliga_borras.bd.PartidoDao
import com.example.laliga_borras.dlg.EditarEquipoDlg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import com.example.laliga_borras.bd.PartidoCopa
import com.example.laliga_borras.bd.PartidoCopaDao

class SecondActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = ContextCompat.getColor(this, R.color.app_system_bars)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(transparent),
            navigationBarStyle = SystemBarStyle.dark(transparent)
        )
        setContent {
            LigaTheme {
                SecondActivityContent()
            }
        }
    }
}

@Composable
fun SecondActivityContent() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val colors = MaterialTheme.colorScheme
    val equiposLista = rememberSaveable(
        saver = listSaver(
            save = { list ->
                list.map {
                    listOf(
                        it.nombre,
                        it.logo,
                        it.puntos,
                        it.golesMarcados,
                        it.golesEncajados
                    )
                }
            },
            restore = { saved ->
                saved.map {
                    Equipo(
                        nombre = it[0] as String,
                        logo = it[1] as Int,
                        puntos = it[2] as Int,
                        golesMarcados = it[3] as Int,
                        golesEncajados = it[4] as Int
                    )
                }.toMutableStateList()
            }
        )
    ) { mutableStateListOf<Equipo>() }

    val dialogState = rememberSaveable { mutableStateOf(false) }
    val editingEquipoIndex = rememberSaveable { mutableStateOf<Int?>(null) }
    val confirmDeleteState = remember { mutableStateOf<Pair<Boolean, Int?>>(false to null) }

    val copaDelReyChecked = rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Image(
            painter = painterResource(id = R.drawable.laliga),
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center)
                .fillMaxWidth(0.85f).fillMaxHeight(0.75f),
            contentScale = ContentScale.Fit,
            alpha = 0.23f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Crear liga",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 4.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Text(
                text = "Configura los equipos de tu temporada",
                color = colors.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Button(
                        onClick = {
                            dialogState.value = true
                            editingEquipoIndex.value = null
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) {
                        Text("+ Añadir equipo")
                    }
                }

                items(equiposLista.size) { index ->
                    val equipo = equiposLista[index]

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface, contentColor = colors.onSurface),
                        border = BorderStroke(1.dp, colors.outline)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = equipo.logo),
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = equipo.nombre,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 44.dp, bottom = 28.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    dialogState.value = true
                                    editingEquipoIndex.value = index
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.secondary,
                                    contentColor = colors.onSecondary
                                )
                            ) {
                                Text("Editar")
                            }

                            IconButton(
                                onClick = { confirmDeleteState.value = true to index },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.bin),
                                    contentDescription = "Eliminar",
                                    tint = colors.error
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                color = colors.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, colors.outline)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = copaDelReyChecked.value,
                        onCheckedChange = { copaDelReyChecked.value = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.primary,
                            uncheckedColor = colors.outline,
                            checkmarkColor = colors.onPrimary
                        )
                    )
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp, top = 12.dp, bottom = 12.dp)) {
                        Text("Competiciones adicionales", color = colors.onSurface, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        Text("Copa del Rey y Supercopa", color = colors.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                        if (context is Activity) context.finish()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary
                    )
                ) {
                    Text("Volver")
                }

                Button(
                    onClick = {
                        if (equiposLista.size < 2) {
                            Toast.makeText(
                                context,
                                "Se necesitan al menos 2 equipos",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else if (equiposLista.size > 32) {
                            Toast.makeText(
                                context,
                                "No se puede crear más de 32 equipos",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            val botLogos = listOf(
                                R.drawable.defaultteam,
                                R.drawable.defaultteam2,
                                R.drawable.defaultteam3,
                                R.drawable.defaultteam4,
                                R.drawable.defaultteam5,
                                R.drawable.defaultteam6,
                                R.drawable.defaultteam7,
                                R.drawable.defaultteam8,
                                R.drawable.defaultteam9,
                                R.drawable.defaultteam10,
                                R.drawable.defaultteam11,
                                R.drawable.defaultteam12,
                                R.drawable.defaultteam13,
                                R.drawable.defaultteam14,
                                R.drawable.defaultteam15
                            )

                            var botCreado = false
                            var botIndex = 0

                            // 1️⃣ Si es impar, crear el primer Bot
                            if (equiposLista.size % 2 != 0) {
                                equiposLista.add(
                                    Equipo(
                                        nombre = "Bot 1",
                                        logo = botLogos[botIndex]
                                    )
                                )
                                botCreado = true
                                botIndex = 1
                            }

                            // 2️⃣ Rellenar hasta mínimo 6 equipos
                            while (equiposLista.size < 6) {
                                val logo = if (botCreado) {
                                    botLogos.getOrElse(botIndex) { R.drawable.defaultteam }
                                } else {
                                    botLogos.getOrElse(botIndex) { R.drawable.defaultteam }
                                }
                                equiposLista.add(
                                    Equipo(
                                        nombre = "Bot ${botIndex + 1}",
                                        logo = logo
                                    )
                                )
                                botIndex++
                            }

                            // 🔹 3️⃣ Copa del Rey
                            if (copaDelReyChecked.value) {
                                val totalDeseado = siguientePotenciaDe2(equiposLista.size)

                                while (equiposLista.size < totalDeseado) {
                                    val logo = botLogos.getOrElse(botIndex) { R.drawable.defaultteam }
                                    equiposLista.add(
                                        Equipo(
                                            nombre = "Bot ${botIndex + 1}",
                                            logo = logo,
                                            esEquipoLiga = false
                                        )
                                    )
                                    botIndex++
                                }
                            }
                            coroutineScope.launch(Dispatchers.IO) {
                                val db = LigaDatabase.getDatabase(context)
                                val equipoDao = db.equipoDao()
                                val partidoDao = db.partidoDao()
                                val partidoCopaDao = db.partidoCopaDao()

                                equipoDao.deleteAllEquipos()
                                partidoDao.deleteAllPartidos()
                                partidoCopaDao.deleteAllPartidos()

                                equipoDao.insertEquipos(equiposLista.toList())
                                val equiposBD = equipoDao.getAllEquipos()
                                generarCalendario(equiposBD, partidoDao)

                                if (copaDelReyChecked.value)
                                    generarCalendarioCopas(equiposBD, partidoCopaDao)

                                launch(Dispatchers.Main) {
                                    val intent = Intent(context, ThirdActivity::class.java)
                                    context.startActivity(intent)
                                    if (context is Activity) context.finish()
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text("Crear calendario")
                }
            }
        }
    }

    if (dialogState.value) {
        val equipo = editingEquipoIndex.value?.let { equiposLista[it] }
        EditarEquipoDlg(
            equipo = equipo,
            onDismiss = {
                dialogState.value = false
                editingEquipoIndex.value = null
            },
            onGuardar = { nuevoEquipo ->
                editingEquipoIndex.value?.let { index ->
                    equiposLista[index] = nuevoEquipo
                } ?: equiposLista.add(nuevoEquipo)
                dialogState.value = false
                editingEquipoIndex.value = null
            }
        )
    }

    if (confirmDeleteState.value.first) {
        AlertDialog(
            onDismissRequest = { confirmDeleteState.value = false to null },
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de eliminar este equipo?") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeleteState.value.second?.let { equiposLista.removeAt(it) }
                        confirmDeleteState.value = false to null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmDeleteState.value = false to null }) { Text("Cancelar") }
            }
        )
    }
}

private suspend fun generarCalendario(
    equipos: List<Equipo>,
    partidoDao: PartidoDao
) {
    // Solo equipos de Liga
    val equiposLiga = equipos.filter { it.esEquipoLiga }
    require(equiposLiga.size % 2 == 0)

    val n = equiposLiga.size
    val jornadasIda = n - 1
    val partidosPorJornada = n / 2
    val lista = equiposLiga.shuffled().toMutableList()
    val partidos = mutableListOf<com.example.laliga_borras.bd.Partido>()

    for (jornada in 1..jornadasIda) {
        val partidosJornada = mutableListOf<com.example.laliga_borras.bd.Partido>()
        for (i in 0 until partidosPorJornada) {
            val esPar = jornada % 2 == 0
            val local = if (esPar) lista[n - 1 - i] else lista[i]
            val visitante = if (esPar) lista[i] else lista[n - 1 - i]
            partidosJornada.add(
                com.example.laliga_borras.bd.Partido(
                    equipoLocalId = local.id,
                    equipoVisitanteId = visitante.id,
                    jornada = jornada
                )
            )
        }
        partidosJornada.shuffle()
        partidos.addAll(partidosJornada)

        val fijo = lista[0]
        val rotables = lista.subList(1, n).toMutableList()
        rotables.add(0, rotables.removeAt(rotables.size - 1))
        lista.clear()
        lista.add(fijo)
        lista.addAll(rotables)
    }

    val partidosVuelta = partidos.map {
        it.copy(
            equipoLocalId = it.equipoVisitanteId,
            equipoVisitanteId = it.equipoLocalId,
            jornada = it.jornada + jornadasIda
        )
    }
    partidoDao.insertPartidos(partidos + partidosVuelta)
}

private suspend fun generarCalendarioCopas(
    equipos: List<Equipo>,
    partidoCopaDao: PartidoCopaDao
) {

    if (equipos.size < 2) return

    val equiposIniciales = equipos.shuffled()
    val totalEquipos = equiposIniciales.size

    val rondas = mutableListOf<MutableList<PartidoCopa>>()
    var idContador = 1

    // =========================
    // 1️⃣ CREAR TODAS LAS RONDAS
    // =========================

    var partidosNivel = totalEquipos / 2
    var ronda = 1

    while (partidosNivel >= 1) {

        val partidos = mutableListOf<PartidoCopa>()

        val esFinal = partidosNivel == 1

        val nombreRonda = when (partidosNivel) {
            16 -> "Dieciseisavos"
            8 -> "Octavos"
            4 -> "Cuartos"
            2 -> "Semifinales"
            1 -> "Final"
            else -> "Ronda $ronda"
        }

        if (esFinal) {

            // 🔥 SOLO UN PARTIDO
            val final = PartidoCopa(
                id = idContador++,
                primerEquipoId = 0,
                segundoEquipoId = 0,
                ronda = "Copa del Rey | Final"
            )

            partidos.add(final)

        } else {

            // 🔥 Ida/Vuelta por emparejamientos
            repeat(partidosNivel) {

                val ida = PartidoCopa(
                    id = idContador++,
                    primerEquipoId = 0,
                    segundoEquipoId = 0,
                    ronda = "Copa del Rey | $nombreRonda | Ida"
                )

                val vuelta = PartidoCopa(
                    id = idContador++,
                    primerEquipoId = 0,
                    segundoEquipoId = 0,
                    ronda = "Copa del Rey | $nombreRonda | Vuelta"
                )

                partidos.add(ida)
                partidos.add(vuelta)
            }
        }

        rondas.add(partidos)

        partidosNivel /= 2
        ronda++
    }

    for (nivel in 0 until rondas.size - 1) {

        val actual = rondas[nivel]
        val siguiente = rondas[nivel + 1]

        val vueltas = actual.filter { it.ronda.contains("Vuelta") }

        val siguienteIdas = siguiente.filter { it.ronda.contains("Ida") }

        // Si no hay ida en la siguiente ronda → es final (partido único)
        val destinos = siguienteIdas.ifEmpty { siguiente }

        for (i in vueltas.indices) {

            val bloqueIndex = i / 2
            if (bloqueIndex >= destinos.size) break

            val vuelta = vueltas[i]
            val partidoDestino = destinos[bloqueIndex]

            vuelta.siguientePartidoId = partidoDestino.id

            vuelta.posicionEnSiguientePartido =
                if (i % 2 == 0) 1 else 2
        }
    }

    // =========================
    // 🔹 3️⃣ ASIGNAR EQUIPOS A PRIMERA RONDA
    // =========================

    // Primera ronda = rondas[0]
    val primeraRonda = rondas[0]

    // Obtener solo partidos de IDA
    val idasPrimeraRonda =
        primeraRonda.filter { it.ronda.contains("Ida") }

    var equipoIndex = 0

    for (i in idasPrimeraRonda.indices) {

        if (equipoIndex + 1 >= equiposIniciales.size) break

        val ida = idasPrimeraRonda[i]

        val equipoLocal = equiposIniciales[equipoIndex++]
        val equipoVisitante = equiposIniciales[equipoIndex++]

        // Ida
        ida.primerEquipoId = equipoLocal.id
        ida.segundoEquipoId = equipoVisitante.id

        // Buscar su vuelta (misma pareja)
        val vuelta = primeraRonda.firstOrNull {
            it.ronda == ida.ronda.replace("Ida", "Vuelta") &&
                    it.id == ida.id + 1
        }

        if (vuelta != null) {
            // Vuelta invertida
            vuelta.primerEquipoId = equipoVisitante.id
            vuelta.segundoEquipoId = equipoLocal.id
        }
    }

    // =========================
    // 🔗 ENLAZAR IDA → VUELTA (MISMA ELIMINATORIA)
    // =========================

    for (nivel in 0 until rondas.size) {

        val actual = rondas[nivel]

        val idas = actual.filter { it.ronda.contains("Ida") }

        for (ida in idas) {

            val vuelta = actual.firstOrNull { it.id == ida.id + 1 }

            if (vuelta != null) {
                ida.siguientePartidoId = vuelta.id
                ida.posicionEnSiguientePartido = 1
            }
        }
    }

    // =========================
    // 4️⃣ GUARDAR
    // =========================

    partidoCopaDao.insertPartidos(rondas.flatten())

    // =========================
    // 🔹 5️⃣ SUPERCOPA
    // =========================

    val supercopa = mutableListOf<PartidoCopa>()

    var idLocal = idContador

    // 🔹 Crear partidos
    val semifinal1 = PartidoCopa(
        id = idLocal++,
        primerEquipoId = 0,
        segundoEquipoId = 0,
        ronda = "Supercopa | Semifinales | Ida"
    )

    val semifinal1Vuelta = PartidoCopa(
        id = idLocal++,
        primerEquipoId = 0,
        segundoEquipoId = 0,
        ronda = "Supercopa | Semifinales | Vuelta"
    )

    val semifinal2 = PartidoCopa(
        id = idLocal++,
        primerEquipoId = 0,
        segundoEquipoId = 0,
        ronda = "Supercopa | Semifinales | Ida"
    )

    val semifinal2Vuelta = PartidoCopa(
        id = idLocal++,
        primerEquipoId = 0,
        segundoEquipoId = 0,
        ronda = "Supercopa | Semifinales | Vuelta"
    )

    val finalSupercopa = PartidoCopa(
        id = idLocal,
        primerEquipoId = 0,
        segundoEquipoId = 0,
        ronda = "Supercopa | Final"
    )

    // =========================
    // 🔗 ENLACES CORRECTOS
    // =========================

    // Ida → Vuelta
    semifinal1.siguientePartidoId = semifinal1Vuelta.id
    semifinal1.posicionEnSiguientePartido = 1

    semifinal2.siguientePartidoId = semifinal2Vuelta.id
    semifinal2.posicionEnSiguientePartido = 1

    // Vuelta → Final
    // (Cada pareja de semifinal va a la final)

    // Primera semifinal
    semifinal1Vuelta.siguientePartidoId = finalSupercopa.id
    semifinal1Vuelta.posicionEnSiguientePartido = 1

    // Segunda semifinal
    semifinal2Vuelta.siguientePartidoId = finalSupercopa.id
    semifinal2Vuelta.posicionEnSiguientePartido = 2

    // =========================
    // 🔹 Añadir a lista
    // =========================

    supercopa.addAll(
        listOf(
            semifinal1,
            semifinal1Vuelta,
            semifinal2,
            semifinal2Vuelta,
            finalSupercopa
        )
    )

    // =========================
    // 🔹 Guardar
    // =========================

    partidoCopaDao.insertPartidos(supercopa)
}

fun siguientePotenciaDe2(n: Int): Int {
    var potencia = 1
    while (potencia < n) {
        potencia *= 2
    }
    return potencia
}
