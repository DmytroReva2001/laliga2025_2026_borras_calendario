package com.example.laliga_25_26_borras

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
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

    // Lista de equipos guardada con estado preservado en rotaciones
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

    // Estado del diálogo de creación/edición
    val dialogState = rememberSaveable { mutableStateOf<Pair<Boolean, Equipo?>>(false to null) }

    // Estado de confirmación de eliminación
    val confirmDeleteState = remember { mutableStateOf<Pair<Boolean, Int?>>(false to null) }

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
                // Botón + para crear nuevo equipo
                item {
                    Button(
                        onClick = { dialogState.value = true to null },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF003054),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Añadir Equipo")
                    }
                }

                // Lista de tarjetas de equipos
                items(equiposLista.size) { index ->
                    val equipo = equiposLista[index]

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Logo
                                Image(
                                    painter = painterResource(id = equipo.logo),
                                    contentDescription = "Logo Equipo",
                                    modifier = Modifier
                                        .size(80.dp)
                                        .aspectRatio(1f),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                // Nombre del equipo adaptativo
                                Text(
                                    text = equipo.nombre,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Botón Editar
                            Button(
                                onClick = { dialogState.value = true to equipo },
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

                            // Botón eliminar
                            IconButton(
                                onClick = { confirmDeleteState.value = true to index },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .size(28.dp)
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

            // Botones Volver y Crear calendario
            Row(
                modifier = Modifier
                    .padding(bottom = 32.dp)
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
                        containerColor = Color(0xFF003054),
                        contentColor = Color.White
                    )
                ) {
                    Text("Volver", fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        if (equiposLista.size < 3) {
                            Toast.makeText(context, "Se necesitan al menos 3 equipos", Toast.LENGTH_SHORT).show()
                        } else {
                            // Añadir Bot si hay número impar de equipos
                            if (equiposLista.size % 2 != 0) {
                                equiposLista.add(
                                    Equipo(
                                        nombre = "Bot",
                                        logo = R.drawable.defaultteam
                                    )
                                )
                            }

                            coroutineScope.launch(Dispatchers.IO) {
                                val db = LigaDatabase.getDatabase(context)
                                val equipoDao = db.equipoDao()
                                val partidoDao = db.partidoDao()

                                equipoDao.deleteAllEquipos()
                                partidoDao.deleteAllPartidos()

                                equipoDao.insertEquipos(equiposLista.toList())
                                val equiposBD = equipoDao.getAllEquipos()
                                generarCalendario(equiposBD, partidoDao)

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
                        containerColor = Color(0xFF003054),
                        contentColor = Color.White
                    )
                ) {
                    Text("Crear calendario", fontSize = 14.sp)
                }
            }
        }
    }

    // Diálogo de creación/edición
    if (dialogState.value.first) {
        EditarEquipoDlg(
            equipo = dialogState.value.second,
            onDismiss = { dialogState.value = false to null },
            onGuardar = { nuevoEquipo ->
                val editar = dialogState.value.second
                if (editar != null) {
                    val index = equiposLista.indexOf(editar)
                    equiposLista[index] = nuevoEquipo
                } else {
                    equiposLista.add(nuevoEquipo)
                }
                dialogState.value = false to null
            }
        )
    }

    // Diálogo de confirmación de borrado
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
    require(equipos.size % 2 == 0)
    val n = equipos.size
    val jornadasIda = n - 1
    val partidosPorJornada = n / 2
    val lista = equipos.shuffled().toMutableList()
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