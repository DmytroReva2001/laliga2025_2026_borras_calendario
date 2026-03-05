package com.example.laliga_25_26_borras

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.bd.Equipo
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.PartidoDao
import com.example.laliga_25_26_borras.dlg.EditarEquipoDlg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import com.example.laliga_25_26_borras.bd.PartidoCopa
import com.example.laliga_25_26_borras.bd.PartidoCopaDao

class SecondActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SecondActivityContent()
        }
    }
}

@Composable
fun SecondActivityContent() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // ✅ SOLUCIÓN: NO rememberSaveable
    val equiposLista = rememberSaveable(
        saver = listSaver(
            save = { list -> list.map { listOf(it.nombre, it.logo, it.puntos, it.golesMarcados, it.golesEncajados) } },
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
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Crear liga",
                fontSize = 35.sp,
                color = Color.Black,
                modifier = Modifier
                    .padding(top = 32.dp)
                    .align(Alignment.CenterHorizontally)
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
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0066CC),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Añadir Equipo")
                    }
                }

                items(equiposLista.size) { index ->
                    val equipo = equiposLista[index]

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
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
                                    modifier = Modifier.weight(1f)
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
                                    containerColor = Color(0xFFFFA500),
                                    contentColor = Color.White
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
                                    contentDescription = "Eliminar"
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = copaDelReyChecked.value,
                        onCheckedChange = { copaDelReyChecked.value = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF0066CC)
                        )
                    )
                    Text(
                        text = "\uD83C\uDFC6 Copa del Rey | Supercopa de España",
                        fontSize = 16.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .padding(bottom = 80.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                        if (context is Activity) context.finish()
                    },
                    modifier = Modifier.width(160.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color.White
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
                        } else {

                            val botLogos = listOf(
                                R.drawable.defaultteam,
                                R.drawable.defaultteam2,
                                R.drawable.defaultteam3,
                                R.drawable.defaultteam4
                            )

                            var botCreado = false
                            var botIndex = 0

                            // 1️⃣ Si es impar, crear el primer Bot
                            if (equiposLista.size % 2 != 0) {
                                equiposLista.add(
                                    Equipo(
                                        nombre = "Bot",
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
                                        nombre = "Bot",
                                        logo = logo
                                    )
                                )

                                botIndex++
                            }

                            // 🔹 3️⃣ Copa del Rey
                            if (copaDelReyChecked.value) {
                                if (!isPotenciaDe2(equiposLista.size)) {
                                    // Añadir 2 bots extra para Copa si faltan equipos
                                    equiposLista.add(
                                        Equipo(nombre = "Bot", logo = R.drawable.defaultteam5, esEquipoLiga = false)
                                    )
                                    equiposLista.add(
                                        Equipo(nombre = "Bot", logo = R.drawable.defaultteam6, esEquipoLiga = false)
                                    )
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
                    modifier = Modifier.width(160.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0066CC),
                        contentColor = Color.White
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
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de eliminar este equipo?") },
            confirmButton = {
                Button(onClick = {
                    confirmDeleteState.value.second?.let { equiposLista.removeAt(it) }
                    confirmDeleteState.value = false to null
                }) { Text("Aceptar") }
            },
            dismissButton = {
                Button(onClick = { confirmDeleteState.value = false to null }) { Text("Cancelar") }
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
    val partidos = mutableListOf<com.example.laliga_25_26_borras.bd.Partido>()

    for (jornada in 1..jornadasIda) {
        val partidosJornada = mutableListOf<com.example.laliga_25_26_borras.bd.Partido>()
        for (i in 0 until partidosPorJornada) {
            val esPar = jornada % 2 == 0
            val local = if (esPar) lista[n - 1 - i] else lista[i]
            val visitante = if (esPar) lista[i] else lista[n - 1 - i]
            partidosJornada.add(
                com.example.laliga_25_26_borras.bd.Partido(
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
    require(equipos.size % 2 == 0) { "El número de equipos debe ser par" }

    var idContador = 1
    var numRonda = 1

    val rondasNombres = mapOf(
        32 to "Copa del Rey | Dieciseisavos",
        16 to "Copa del Rey | Octavos",
        8 to "Copa del Rey | Cuartos",
        4 to "Copa del Rey | Semifinales",
        2 to "Copa del Rey | Final"
    )

    val todosPartidos = mutableListOf<PartidoCopa>()

    // 🔹 1️⃣ Primera ronda
    var partidosRondaActual = mutableListOf<PartidoCopa>()
    val equiposBarajados = equipos.shuffled()

    val nombreRonda = rondasNombres[equipos.size] ?: "Ronda $numRonda"

    val esIdaVuelta = rondasNombres.containsKey(equipos.size)

    for (i in equiposBarajados.indices step 2) {

        val equipo1 = equiposBarajados[i]
        val equipo2 = equiposBarajados[i + 1]

        if (esIdaVuelta) {

            // Ida
            partidosRondaActual.add(
                PartidoCopa(
                    id = idContador++,
                    primerEquipoId = equipo1.id,
                    segundoEquipoId = equipo2.id,
                    ronda = "$nombreRonda | Ida"
                )
            )

            // Vuelta
            partidosRondaActual.add(
                PartidoCopa(
                    id = idContador++,
                    primerEquipoId = equipo2.id,
                    segundoEquipoId = equipo1.id,
                    ronda = "$nombreRonda | Vuelta"
                )
            )

        } else {
            partidosRondaActual.add(
                PartidoCopa(
                    id = idContador++,
                    primerEquipoId = equipo1.id,
                    segundoEquipoId = equipo2.id,
                    ronda = nombreRonda
                )
            )

            numRonda++
        }
    }

    todosPartidos.addAll(partidosRondaActual)

    // 🔹 2️⃣ Generar rondas hasta la final de la Copa
    while (partidosRondaActual.size/2 > 1) {
        val partidosSiguienteRonda = mutableListOf<PartidoCopa>()
        val nombreSiguienteRonda = rondasNombres[partidosRondaActual.size/2] ?: "Ronda Siguiente"

        var i = 0
        while (i + 1 < partidosRondaActual.size/2) {
            if (nombreSiguienteRonda.contains("Final"))
            {
                val final = PartidoCopa(
                    id = idContador++,
                    primerEquipoId = 0, // placeholder
                    segundoEquipoId = 0, // placeholder
                    ronda = nombreSiguienteRonda
                )

                partidosSiguienteRonda.add(final)

                i += 2
            }
            else
            {
                val siguientePartidoIda = PartidoCopa(
                    id = idContador++,
                    primerEquipoId = 0, // placeholder
                    segundoEquipoId = 0, // placeholder
                    ronda = "$nombreSiguienteRonda | Ida"
                )

                val siguientePartidoVuelta = PartidoCopa(
                    id = idContador++,
                    primerEquipoId = 0, // placeholder
                    segundoEquipoId = 0, // placeholder
                    ronda = "$nombreSiguienteRonda | Vuelta"
                )

                partidosSiguienteRonda.add(siguientePartidoIda)
                partidosSiguienteRonda.add(siguientePartidoVuelta)

                // 🔹 Enlazar partidos actuales con el siguiente partido
                partidosRondaActual[i].siguientePartidoId = siguientePartidoIda.id
                partidosRondaActual[i].posicionEnSiguientePartido = 1

                partidosRondaActual[i + 1].siguientePartidoId = siguientePartidoIda.id
                partidosRondaActual[i + 1].posicionEnSiguientePartido = 2

                i += 2
            }
        }

        todosPartidos.addAll(partidosSiguienteRonda)
        partidosRondaActual = partidosSiguienteRonda
    }

        // 🔹 3️⃣ Crear Supercopa (2 semifinales + final)
        // 🔹 Semifinales Supercopa
        val semifinalSupercopa1 = PartidoCopa(
            id = idContador++,
            primerEquipoId = 0, // Ganador/Finalista Copa
            segundoEquipoId = 0, // Placeholder (ej: campeón liga o 3º)
            ronda = "Supercopa | Semifinales"
        )

        val semifinalSupercopa2 = PartidoCopa(
            id = idContador++,
            primerEquipoId = 0, // Ganador/Finalista Copa
            segundoEquipoId = 0, // Placeholder (ej: subcampeón liga)
            ronda = "Supercopa | Semifinales"
        )

        // 🔹 Final Supercopa
        val finalSupercopa = PartidoCopa(
            id = idContador + 1,
            primerEquipoId = 0, // Ganador semi 1
            segundoEquipoId = 0, // Ganador semi 2
            ronda = "Supercopa | Final"
        )

        // 🔹 Enlazar semifinales con la final
        semifinalSupercopa1.siguientePartidoId = finalSupercopa.id
        semifinalSupercopa1.posicionEnSiguientePartido = 1

        semifinalSupercopa2.siguientePartidoId = finalSupercopa.id
        semifinalSupercopa2.posicionEnSiguientePartido = 2

        todosPartidos.addAll(
            listOf(
                semifinalSupercopa1,
                semifinalSupercopa2,
                finalSupercopa
            )
        )

    partidoCopaDao.insertPartidos(todosPartidos)
}
fun isPotenciaDe2(n: Int): Boolean = n > 0 && (n and (n - 1)) == 0