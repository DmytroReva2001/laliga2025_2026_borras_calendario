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

    var itemsDropdown by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedItem by rememberSaveable { mutableStateOf<String?>(null) }
    var partidosMostrados by remember { mutableStateOf<List<Any>>(emptyList()) } // Puede ser Partido o PartidoCopa
    var expanded by remember { mutableStateOf(false) }

    // Cargar itemsDropdown y partidos iniciales
    LaunchedEffect(Unit) {
        val partidosLiga = db.partidoDao().getAllPartidos()
        val partidosCopa = db.partidoCopaDao().getAllPartidosCopa()

        val jornadasUnicas = partidosLiga.map { it.jornada }.distinct().sorted()
        val rondasUnicas = partidosCopa.map { it.ronda }.distinct()

        // Creamos dropdown combinando jornadas y rondas (orden simple: primero jornadas, luego rondas)
        val dropdownItems = mutableListOf<String>()

        val rondasIterator = rondasUnicas.iterator()

        for (jornada in jornadasUnicas) {
            dropdownItems.add("Jornada $jornada")

            if (rondasIterator.hasNext()) {
                dropdownItems.add(rondasIterator.next())
            }
        }

        itemsDropdown = dropdownItems

        if (dropdownItems.isNotEmpty() && selectedItem == null) {
            selectedItem = dropdownItems.first()
        }

        // Cargar partidos iniciales
        selectedItem?.let { sel ->
            partidosMostrados = when {
                sel.startsWith("Jornada") -> {
                    val j = sel.removePrefix("Jornada ").toInt()
                    partidosLiga.filter { it.jornada == j }
                }
                else -> partidosCopa.filter { it.ronda == sel }
            }
        }
    }

    fun refreshPartidos(sel: String) {
        coroutineScope.launch(Dispatchers.IO) {
            val partidosMostradosLocal = when {
                sel.startsWith("Jornada") -> {
                    val j = sel.removePrefix("Jornada ").toInt()
                    db.partidoDao().getAllPartidos().filter { it.jornada == j }
                }
                else -> db.partidoCopaDao().getAllPartidosCopa().filter { it.ronda == sel }
            }

            withContext(Dispatchers.Main) {
                partidosMostrados = partidosMostradosLocal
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
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)) {
                    Button(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(selectedItem ?: "")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 700.dp) // altura máxima visible
                    ) {
                        itemsDropdown.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    expanded = false
                                    selectedItem = item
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
                                            db.partidoDao().updateGoles(partido.id, 0, 0)
                                            db.partidoDao().updateJugado(partido.id, false)
                                        } else {
                                            db.partidoDao().updateGoles(partido.id, golesLocalUI, golesVisitanteUI)
                                            db.partidoDao().updateJugado(partido.id, true)
                                        }
                                        refreshPartidos(selectedItem!!)
                                    }
                                }
                            )
                            is PartidoCopa -> PartidoCopaCardResponsive(
                                db = db,
                                partido = partido,
                                onFinalizar = { golesLocalUI, golesVisitanteUI, modificar ->
                                    coroutineScope.launch(Dispatchers.IO) {
                                        if (modificar) {
                                            db.partidoCopaDao().updateGoles(partido.id, 0, 0)
                                            db.partidoCopaDao().updateJugado(partido.id, false)
                                        } else {
                                            db.partidoCopaDao().updateGoles(partido.id, golesLocalUI, golesVisitanteUI)
                                            db.partidoCopaDao().updateJugado(partido.id, true)
                                        }
                                        refreshPartidos(selectedItem!!)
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