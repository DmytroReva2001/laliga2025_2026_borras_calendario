package com.example.laliga_25_26_borras

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.laliga_25_26_borras.bd.PartidoCopa
import com.example.laliga_25_26_borras.elements.PartidoCopaCardResponsive
import com.example.laliga_25_26_borras.elements.PartidoLigaCardResponsive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 🔹 Modelo tipado para dropdown
sealed class DropdownItem {
    data class Jornada(val numero: Int) : DropdownItem()
    data class Ronda(val nombre: String) : DropdownItem()
}

class ThirdActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = LigaDatabase.getDatabase(this)

        setContent {
            ThirdActivityContent(
                db = db,
                onSalir = {
                    startActivity(Intent(this, MainActivity::class.java))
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

    var itemsDropdown by remember { mutableStateOf<List<DropdownItem>>(emptyList()) }
    var partidosMostrados by remember { mutableStateOf<List<Any>>(emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    // ✅ Saver para DropdownItem
    val dropdownItemSaver = Saver<DropdownItem, Pair<String, String>>(
        save = {
            when (it) {
                is DropdownItem.Jornada -> "J" to it.numero.toString()
                is DropdownItem.Ronda -> "R" to it.nombre
            }
        },
        restore = {
            when (it.first) {
                "J" -> DropdownItem.Jornada(it.second.toInt())
                "R" -> DropdownItem.Ronda(it.second)
                else -> DropdownItem.Jornada(1)
            }
        }
    )

    // selectedItem no nullable, con Saver
    var selectedItem by rememberSaveable(stateSaver = dropdownItemSaver) {
        mutableStateOf(DropdownItem.Jornada(1))
    }

    // Cargar itemsDropdown y partidos iniciales
    LaunchedEffect(Unit) {
        val partidosLiga = db.partidoDao().getAllPartidos()

        val partidosCopa = db.partidoCopaDao().getAllPartidosCopas()

        val partidosCopaDelRey = db.partidoCopaDao().getAllPartidosCopaDelRey()
        val partidosSupercopa =  db.partidoCopaDao().getAllPartidosSupercopa()

        val jornadasUnicas = partidosLiga.map { it.jornada }.distinct().sorted()
        val rondasUnicasCopa = partidosCopaDelRey.map { it.ronda }.distinct()
        val rondasUnicasSupercopa = partidosSupercopa.map { it.ronda }.distinct()

        // Dropdown combinando jornadas y rondas
        val dropdownItems = mutableListOf<DropdownItem>()
        val rondasIteratorCopa = rondasUnicasCopa.iterator()
        for (jornada in jornadasUnicas) {
            dropdownItems.add(DropdownItem.Jornada(jornada))
            if (rondasIteratorCopa.hasNext()) {
                dropdownItems.add(DropdownItem.Ronda(rondasIteratorCopa.next()))
            }
        }

        val rondasIteratorSupercopa = rondasUnicasSupercopa.iterator()

        while (rondasIteratorSupercopa.hasNext()) {
            dropdownItems.add(
                DropdownItem.Ronda(rondasIteratorSupercopa.next())
            )
        }

        itemsDropdown = dropdownItems
        selectedItem = dropdownItems.firstOrNull() ?: DropdownItem.Jornada(1)

        // Cargar partidos iniciales
        partidosMostrados = when (val sel = selectedItem) {
            is DropdownItem.Jornada -> partidosLiga.filter { it.jornada == sel.numero }
            is DropdownItem.Ronda -> partidosCopa.filter { it.ronda == sel.nombre }
        }
    }

    fun refreshPartidos(item: DropdownItem) {
        coroutineScope.launch(Dispatchers.IO) {
            /*
            if (item is DropdownItem.Ronda && item.nombre.contains("supercopa", ignoreCase = true)) {
                actualizarPartidosSupercopa(item)
            }
            */
            // 🔹 Cargar partidos
            val partidos = when (item) {
                is DropdownItem.Jornada ->
                    db.partidoDao()
                        .getAllPartidos()
                        .filter { it.jornada == item.numero }

                is DropdownItem.Ronda ->
                    db.partidoCopaDao()
                        .getAllPartidosCopas()
                        .filter { it.ronda == item.nombre }
            }

            withContext(Dispatchers.Main) {
                partidosMostrados = partidos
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
                // Dropdown de jornadas y rondas
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(
                                    id = iconoDropdown(selectedItem)
                                ),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(end = 8.dp)
                            )
                            Text(
                                text = when (selectedItem) {
                                    is DropdownItem.Jornada -> "Jornada ${(selectedItem as DropdownItem.Jornada).numero}"
                                    is DropdownItem.Ronda -> (selectedItem as DropdownItem.Ronda).nombre
                                }
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth().heightIn(max = 700.dp)
                    ) {
                        itemsDropdown.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(
                                                id = iconoDropdown(item)
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .padding(end = 8.dp)
                                        )
                                        Text(
                                            text = when (item) {
                                                is DropdownItem.Jornada -> "Jornada ${item.numero}"
                                                is DropdownItem.Ronda -> item.nombre
                                            }
                                        )
                                    }
                                },
                                onClick = {
                                    selectedItem = item
                                    expanded = false
                                    refreshPartidos(item)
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
                    items(partidosMostrados, key = {
                        when (it) {
                            is Partido -> it.id
                            is PartidoCopa -> it.id
                            else -> it.hashCode()
                        }
                    }) { partido ->
                        when (partido) {
                            is Partido -> PartidoLigaCardResponsive(
                                db = db,
                                partido = partido,
                                onFinalizar = { golesLocalUI, golesVisitanteUI, modificar ->
                                    coroutineScope.launch(Dispatchers.IO) {
                                        if (modificar) {
                                            db.partidoDao().updateJugado(partido.id, false)
                                        } else {
                                            db.partidoDao().updateGoles(partido.id, golesLocalUI, golesVisitanteUI)
                                            db.partidoDao().updateJugado(partido.id, true)
                                        }
                                        refreshPartidos(selectedItem)
                                    }
                                }
                            )
                            is PartidoCopa -> PartidoCopaCardResponsive(
                                db = db,
                                partido = partido,
                                onFinalizar = { golesLocalUI, golesVisitanteUI, modificar ->
                                    coroutineScope.launch(Dispatchers.IO) {
                                        val ganadorId = when {
                                            golesLocalUI > golesVisitanteUI -> partido.primerEquipoId
                                            golesVisitanteUI > golesLocalUI -> partido.segundoEquipoId
                                            else -> null // empate (opcional: gestionar penales)
                                        }

                                        if (modificar) {
                                            db.partidoCopaDao().updateJugado(partido.id, false)

                                            // Equipos del partido actual
                                            val equipos = listOf(partido.primerEquipoId, partido.segundoEquipoId)

                                            // Para cada equipo, seguimos su camino hacia adelante
                                            equipos.forEach { equipoId -> var siguienteId = partido.siguientePartidoId
                                                while (siguienteId != null) {
                                                    val siguientePartido = db.partidoCopaDao().getPartidoById(siguienteId) ?: break

                                                    // Si el equipo no está en el siguiente partido, paramos
                                                    if (siguientePartido.primerEquipoId != equipoId &&
                                                        siguientePartido.segundoEquipoId != equipoId) {
                                                        break
                                                    }

                                                    // Reseteamos el partido
                                                    if (siguientePartido.primerEquipoId == partido.primerEquipoId)
                                                        siguientePartido.primerEquipoId = 0

                                                    if (siguientePartido.primerEquipoId == partido.segundoEquipoId)
                                                        siguientePartido.primerEquipoId = 0

                                                    if (siguientePartido.segundoEquipoId == partido.primerEquipoId)
                                                        siguientePartido.segundoEquipoId = 0

                                                    if (siguientePartido.segundoEquipoId == partido.segundoEquipoId)
                                                        siguientePartido.segundoEquipoId = 0

                                                    db.partidoCopaDao().insertPartidoCopa(siguientePartido)
                                                    db.partidoCopaDao().updateJugado(siguientePartido.id, false)

                                                    // Continuamos con el siguiente de la cadena
                                                    siguienteId = siguientePartido.siguientePartidoId

                                                    // Si es Final de Copa, ya se sabe que hay que hacer comprobació
                                                    if (partido.ronda == "Copa del Rey | Final") {
                                                        val semifinalesSupercopa = db.partidoCopaDao().getPartidoPorRonda("Supercopa | Semifinales")

                                                        for (semifinal in semifinalesSupercopa) {
                                                            if (siguientePartido.primerEquipoId != equipoId &&
                                                                siguientePartido.segundoEquipoId != equipoId) {
                                                                siguienteId = semifinal.id
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        else {
                                            db.partidoCopaDao().updateGoles(partido.id, golesLocalUI, golesVisitanteUI)
                                            db.partidoCopaDao().updateJugado(partido.id, true)
                                        }

                                        // Actualizar siguiente partido si hay ganador
                                        if (!modificar && ganadorId != null && partido.siguientePartidoId != null) {
                                            val siguientePartido = db.partidoCopaDao().getPartidoById(partido.siguientePartidoId!!)
                                            if (siguientePartido != null) {
                                                if (partido.posicionEnSiguientePartido == 1) {
                                                    siguientePartido.primerEquipoId = ganadorId
                                                } else {
                                                    siguientePartido.segundoEquipoId = ganadorId
                                                }
                                                db.partidoCopaDao().insertPartidoCopa(siguientePartido) // REPLACE
                                            }
                                        }

                                        // Modificar Semis de Supercopa con finalistas de Copa del Rey
                                        if (partido.ronda == "Copa del Rey | Final") {

                                            val semifinalesSupercopa = db.partidoCopaDao().getSemifinalesSupercopa()

                                            // Guardamos los equipos finalistas en una lista
                                            val equiposFinal = listOf(partido.primerEquipoId, partido.segundoEquipoId)

                                            // Asignamos cada finalista a una semifinal
                                            for ((index, semifinal) in semifinalesSupercopa.withIndex()) {
                                                if (index == 0) {
                                                    semifinal.primerEquipoId = equiposFinal[0]
                                                } else {
                                                    semifinal.primerEquipoId = equiposFinal[1]
                                                }
                                                db.partidoCopaDao().insertPartidoCopa(semifinal) // REPLACE
                                            }
                                        }
                                        // Refrescar UI
                                        refreshPartidos(selectedItem)
                                    }
                                }
                            )
                        }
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
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Salir") }

                Button(
                    onClick = { context.startActivity(Intent(context, ClasificacionActivity::class.java)) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0066CC),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Clasificación") }
            }
        }
    }
}

fun iconoDropdown(item: DropdownItem): Int {
    return when (item) {
        is DropdownItem.Jornada -> R.drawable.iconlaliga
        is DropdownItem.Ronda -> {
            if (item.nombre == "Supercopa | Final" || item.nombre == "Supercopa | Semifinales")
                R.drawable.iconsupercopa
            else
                R.drawable.iconcopa
        }
    }
}
