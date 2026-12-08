package com.example.laliga_borras

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.res.colorResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.laliga_borras.ui.theme.LigaTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.bd.LigaDatabase
import com.example.laliga_borras.bd.Partido
import com.example.laliga_borras.bd.PartidoCopa
import com.example.laliga_borras.elements.PartidoCopaCardResponsive
import com.example.laliga_borras.elements.PartidoLigaCardResponsive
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
        val transparent = ContextCompat.getColor(this, R.color.app_system_bars)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(transparent),
            navigationBarStyle = SystemBarStyle.dark(transparent)
        )
        db = LigaDatabase.getDatabase(this)

        setContent {
            LigaTheme {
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
}

@Composable
fun ThirdActivityContent(
    db: LigaDatabase,
    onSalir: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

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

    var selectedItem by rememberSaveable(stateSaver = dropdownItemSaver) {
        mutableStateOf(DropdownItem.Jornada(1))
    }

    val indiceActual by remember {
        derivedStateOf {
            itemsDropdown.indexOf(selectedItem)
        }
    }

    val esPrimero by remember {
        derivedStateOf {
            indiceActual == 0
        }
    }

    val esUltimo by remember {
        derivedStateOf {
            indiceActual == itemsDropdown.lastIndex
        }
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

        // Cargar partidos iniciales
        partidosMostrados = when (val sel = selectedItem) {
            is DropdownItem.Jornada -> partidosLiga.filter { it.jornada == sel.numero }
            is DropdownItem.Ronda -> partidosCopa.filter { it.ronda == sel.nombre }
        }
    }

    fun refreshPartidos(item: DropdownItem) {
        coroutineScope.launch(Dispatchers.IO) {

            if (item is DropdownItem.Ronda &&
                item.nombre.startsWith("Supercopa") &&
                (item.nombre.contains("Semifinales") || item.nombre.contains("Final"))
            ) {
                revisarPartidosSupercopa(db)
            }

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

    fun moverSeleccion(direccion: Int) {
        if (itemsDropdown.isEmpty()) return

        val indiceActual = itemsDropdown.indexOf(selectedItem)
        if (indiceActual == -1) return

        val nuevoIndice = (indiceActual + direccion)
            .mod(itemsDropdown.size)   // 🔥 CIRCULAR

        val nuevoItem = itemsDropdown[nuevoIndice]

        selectedItem = nuevoItem
        refreshPartidos(nuevoItem)
    }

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
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Temporada",
                    fontSize = 30.sp,
                    color = colors.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Top
            ) {
                // Selector de jornadas y rondas
                val disabled = colorResource(R.color.app_disabled)
                val disabledText = colorResource(R.color.app_disabled_text)
                val arrowColors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = colors.secondary,
                    contentColor = colors.onSecondary,
                    disabledContainerColor = disabled,
                    disabledContentColor = disabledText
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledIconButton(
                        onClick = { moverSeleccion(-1) },
                        enabled = itemsDropdown.isNotEmpty() && !esPrimero,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = arrowColors
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Anterior")
                    }
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expanded = true },
                            enabled = itemsDropdown.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outline),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            )
                        ) {
                            LogoCompeticion(selectedItem)
                            Spacer(Modifier.width(6.dp))
                            TextoCompeticion(
                                item = selectedItem,
                                modifier = Modifier.weight(1f),
                                seleccionado = true
                            )
                            Icon(Icons.Default.ArrowDropDown, null, Modifier.size(20.dp))
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.widthIn(max = 320.dp).heightIn(max = 480.dp),
                            containerColor = colors.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outline),
                            tonalElevation = 0.dp
                        ) {
                            itemsDropdown.forEach { item ->
                                val seleccionado = item == selectedItem
                                DropdownMenuItem(
                                    modifier = Modifier.background(
                                        if (seleccionado) colors.secondary else colors.surface
                                    ),
                                    leadingIcon = { LogoCompeticion(item) },
                                    text = {
                                        TextoCompeticion(
                                            item = item,
                                            seleccionado = seleccionado
                                        )
                                    },
                                    trailingIcon = {
                                        if (seleccionado) Icon(Icons.Default.Check, "Seleccionado", tint = colors.tertiary)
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
                    FilledIconButton(
                        onClick = { moverSeleccion(1) },
                        enabled = itemsDropdown.isNotEmpty() && !esUltimo,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = arrowColors
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "Siguiente")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(partidosMostrados, key = {
                        when (it) {
                            is Partido -> "liga_${it.id}"
                            is PartidoCopa -> "copa_${it.id}"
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
                                        if (modificar) {
                                            db.partidoCopaDao().updateJugado(partido.id, false)

                                            // Equipos del partido actual
                                            val equipos = listOf(partido.primerEquipoId, partido.segundoEquipoId)

                                            equipos.forEach { equipoId ->
                                                var siguienteId = partido.siguientePartidoId

                                                // Si es final de Copa, adjudicar id de semifinal correspondiete de Supercopa
                                                siguienteId = extraerIdPartidoSupercopa(partido, db, equipoId, siguienteId)

                                                while (siguienteId != null) {
                                                    val siguientePartido = db.partidoCopaDao().getPartidoById(siguienteId)

                                                    if (siguientePartido != null && !siguientePartido.ronda.contains("Vuelta")) {
                                                        // Modificar
                                                        if (siguientePartido.primerEquipoId == equipoId)
                                                            siguientePartido.primerEquipoId = 0

                                                        if (siguientePartido.segundoEquipoId == equipoId)
                                                            siguientePartido.segundoEquipoId = 0

                                                        // Actualzar datos
                                                        db.partidoCopaDao().insertPartidoCopa(siguientePartido) // RESET
                                                        db.partidoCopaDao().updateJugado(siguientePartido.id,false)

                                                        // Establecer siguiente partido
                                                        siguienteId = siguientePartido.siguientePartidoId

                                                        siguienteId = extraerIdPartidoSupercopa(siguientePartido, db, equipoId, siguienteId)
                                                    }
                                                    else if (siguientePartido != null && siguientePartido.ronda.contains("Vuelta"))
                                                    {
                                                        val idPartidoIdaAnterior = siguientePartido.id - 1
                                                        val partidoIdaAnterior = db.partidoCopaDao().getPartidoById(idPartidoIdaAnterior)

                                                        if (partidoIdaAnterior?.primerEquipoId == equipoId || partidoIdaAnterior?.segundoEquipoId == equipoId)
                                                        {
                                                            db.partidoCopaDao().updateJugado(siguientePartido.id,false)
                                                            // Establecer siguiente partido
                                                            siguienteId = siguientePartido.siguientePartidoId

                                                            siguienteId = extraerIdPartidoSupercopa(siguientePartido, db, equipoId, siguienteId)
                                                        }
                                                        else
                                                        {
                                                            // Modificar
                                                            if (siguientePartido.primerEquipoId == equipoId)
                                                                siguientePartido.primerEquipoId = 0

                                                            if (siguientePartido.segundoEquipoId == equipoId)
                                                                siguientePartido.segundoEquipoId = 0

                                                            // Actualzar datos
                                                            db.partidoCopaDao().insertPartidoCopa(siguientePartido) // RESET
                                                            db.partidoCopaDao().updateJugado(siguientePartido.id,false)

                                                            // Establecer siguiente partido
                                                            siguienteId = siguientePartido.siguientePartidoId

                                                            siguienteId = extraerIdPartidoSupercopa(siguientePartido, db, equipoId, siguienteId)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        else {
                                            db.partidoCopaDao().updateGoles(partido.id, golesLocalUI, golesVisitanteUI)
                                            db.partidoCopaDao().updateJugado(partido.id, true)
                                        }

                                        val partidoModificado = db.partidoCopaDao().getPartidoById(partido.id)

                                        // 🔥 Solo calcular agregado si es partido de VUELTA o es IDA pero VUELTA está jugada
                                        if (partidoModificado?.ronda?.contains("Vuelta") == true) {

                                            // Buscar partido de IDA con los mismos equipos
                                            val partidoIda = db.partidoCopaDao().getPartidoByEquipos(
                                                ronda = partidoModificado.ronda.replace("Vuelta", "Ida"),
                                                primerEquipoId = partidoModificado.segundoEquipoId,
                                                segundoEquipoId = partidoModificado.primerEquipoId
                                            )

                                            if (partidoIda?.jugado ?: false) {
                                                // 🔥 SUMA DE GOLES
                                                val totalEquipo1 =
                                                    partidoIda.golesPrimerEquipo + golesVisitanteUI

                                                val totalEquipo2 =
                                                    partidoIda.golesSegundoEquipo + golesLocalUI

                                                var ganadorId: Int? = null

                                                if (totalEquipo1 > totalEquipo2) {
                                                    ganadorId = partidoIda.primerEquipoId
                                                } else if (totalEquipo2 > totalEquipo1) {
                                                    ganadorId = partidoIda.segundoEquipoId
                                                }

                                                // 🔁 REASIGNAR SOLO SI HAY SIGUIENTE PARTIDO
                                                if (!modificar &&
                                                    ganadorId != null &&
                                                    partidoModificado.siguientePartidoId != null &&
                                                    partidoModificado.jugado
                                                ) {

                                                    val siguientePartidoIda =
                                                        db.partidoCopaDao()
                                                            .getPartidoById(partidoModificado.siguientePartidoId!!)

                                                    val siguientePartidoVueltaId = partidoModificado.siguientePartidoId!! + 1
                                                    val siguientePartidoVuelta =
                                                        db.partidoCopaDao()
                                                            .getPartidoById(siguientePartidoVueltaId)

                                                    if (siguientePartidoIda != null) {

                                                        if (partidoModificado.posicionEnSiguientePartido == 1) {
                                                            siguientePartidoIda.primerEquipoId = ganadorId
                                                            if (siguientePartidoVuelta != null)
                                                                siguientePartidoVuelta.segundoEquipoId = ganadorId
                                                        } else {
                                                            siguientePartidoIda.segundoEquipoId = ganadorId
                                                            if (siguientePartidoVuelta != null)
                                                                siguientePartidoVuelta.primerEquipoId = ganadorId
                                                        }

                                                        db.partidoCopaDao()
                                                            .insertPartidoCopa(siguientePartidoIda)
                                                        if (siguientePartidoVuelta != null)
                                                            db.partidoCopaDao()
                                                                .insertPartidoCopa(siguientePartidoVuelta)
                                                    }
                                                }
                                            }
                                        }
                                        else if (partidoModificado?.ronda?.contains("Ida") == true) {

                                            partidoModificado.siguientePartidoId?.let { id ->
                                                val siguientePartido = db.partidoCopaDao().getPartidoById(id)
                                                if (siguientePartido?.jugado ?: false)
                                                {
                                                    // 🔥 SUMA DE GOLES
                                                    val totalEquipo1 =
                                                        siguientePartido.golesPrimerEquipo + golesVisitanteUI

                                                    val totalEquipo2 =
                                                        siguientePartido.golesSegundoEquipo + golesLocalUI

                                                    var ganadorId: Int? = null

                                                    if (totalEquipo1 > totalEquipo2) {
                                                        ganadorId = siguientePartido.primerEquipoId
                                                    } else if (totalEquipo2 > totalEquipo1) {
                                                        ganadorId = siguientePartido.segundoEquipoId
                                                    }

                                                    // 🔁 REASIGNAR SOLO SI HAY SIGUIENTE PARTIDO
                                                    if (!modificar &&
                                                        ganadorId != null &&
                                                        siguientePartido.siguientePartidoId != null
                                                    ) {

                                                        val siguientePartidoIda =
                                                            db.partidoCopaDao()
                                                                .getPartidoById(siguientePartido.siguientePartidoId!!)

                                                        val siguientePartidoVueltaId = siguientePartido.siguientePartidoId!! + 1
                                                        val siguientePartidoVuelta =
                                                            db.partidoCopaDao()
                                                                .getPartidoById(siguientePartidoVueltaId)

                                                        if (siguientePartidoIda != null && siguientePartidoVuelta != null) {

                                                            if (siguientePartido.posicionEnSiguientePartido == 1) {
                                                                siguientePartidoIda.primerEquipoId = ganadorId
                                                                siguientePartidoVuelta.segundoEquipoId = ganadorId
                                                            } else {
                                                                siguientePartidoIda.segundoEquipoId = ganadorId
                                                                siguientePartidoVuelta.primerEquipoId = ganadorId
                                                            }

                                                            db.partidoCopaDao()
                                                                .insertPartidoCopa(siguientePartidoIda)
                                                            db.partidoCopaDao()
                                                                .insertPartidoCopa(siguientePartidoVuelta)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Modificar Semis de Supercopa con finalistas de Copa del Rey
                                        if (partidoModificado?.ronda == "Copa del Rey | Final" && partidoModificado.jugado) {

                                            val semifinalesSupercopa = db.partidoCopaDao().getSemifinalesSupercopa()

                                            // Separar idas y vueltas
                                            val idas = semifinalesSupercopa.filter { it.ronda.contains("Ida") }
                                            val vueltas = semifinalesSupercopa.filter { it.ronda.contains("Vuelta") }

                                            val equiposFinal = listOf(
                                                partidoModificado.primerEquipoId,
                                                partidoModificado.segundoEquipoId
                                            )

                                            for (i in equiposFinal.indices) {

                                                val ida = idas.getOrNull(i)
                                                val vuelta = vueltas.getOrNull(i)

                                                if (ida != null) {
                                                    ida.primerEquipoId = equiposFinal[i]
                                                    db.partidoCopaDao().insertPartidoCopa(ida)
                                                }

                                                if (vuelta != null) {
                                                    vuelta.segundoEquipoId = equiposFinal[i]
                                                    db.partidoCopaDao().insertPartidoCopa(vuelta)
                                                }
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
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                OutlinedButton(
                    onClick = onSalir,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary
                    ),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Salir") }

                Button(
                    onClick = { context.startActivity(Intent(context, ClasificacionActivity::class.java)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Clasificación") }
            }
        }
    }
}

private fun extraerIdPartidoSupercopa(
    partido: PartidoCopa,
    db: LigaDatabase,
    equipoId: Int,
    paramId: Int?
): Int? {
    var siguienteId = paramId
    if (partido.ronda == "Copa del Rey | Final") {
        val semifinalesSupercopa = db.partidoCopaDao().getPartidosPorRonda("Supercopa | Semifinales | Ida")
        semifinalesSupercopa.forEach { semi ->
            if (semi.primerEquipoId == equipoId || semi.segundoEquipoId == equipoId) {
                siguienteId = semi.id
            }
        }
    }
    return siguienteId
}
private suspend fun revisarPartidosSupercopa(
    db: LigaDatabase
) {

    val semifinalesSupercopa = db.partidoCopaDao()
        .getSemifinalesSupercopa()
        .sortedBy { it.id }

    // 1️⃣ Si la liga NO está finalizada, resetear semis y final
    if (!db.partidoDao().esLigaFinalizada()) {

        val idas = semifinalesSupercopa.filter { it.ronda.contains("Ida") }
        val vueltas = semifinalesSupercopa.filter { it.ronda.contains("Vuelta") }

        var seReseteoSemis = false

        for (i in idas.indices) {

            val ida = idas.getOrNull(i)
            val vuelta = vueltas.getOrNull(i)

            if (ida != null && ida.segundoEquipoId != 0) {

                ida.segundoEquipoId = 0
                ida.jugado = false

                vuelta?.primerEquipoId = 0
                vuelta?.jugado = false

                db.partidoCopaDao().insertPartidoCopa(ida)
                vuelta?.let { db.partidoCopaDao().insertPartidoCopa(it) }

                seReseteoSemis = true
            }
        }

        if (seReseteoSemis) {

            val finalSupercopa = db.partidoCopaDao()
                .getPartidosPorRonda("Supercopa | Final")
                .firstOrNull()

            finalSupercopa?.let { final ->
                final.primerEquipoId = 0
                final.segundoEquipoId = 0
                final.golesPrimerEquipo = 0
                final.golesSegundoEquipo = 0
                final.jugado = false

                db.partidoCopaDao().insertPartidoCopa(final)
            }
        }
        return
    }

    // 2️⃣ Calcular clasificación real
    val equipos = db.equipoDao().getEquiposLiga()

    val tabla = equipos
        .associate { it.id to EquipoClasificacion(it.id, it.nombre, it.logo) }
        .toMutableMap()

    val partidosJugados = db.partidoDao().getPartidosJugados()

    partidosJugados.forEach { p ->
        val local = tabla[p.equipoLocalId] ?: return@forEach
        val visitante = tabla[p.equipoVisitanteId] ?: return@forEach

        local.partidosJugados++
        visitante.partidosJugados++

        local.golesFavor += p.golesLocal
        local.golesContra += p.golesVisitante
        visitante.golesFavor += p.golesVisitante
        visitante.golesContra += p.golesLocal

        local.diferenciaGoles = local.golesFavor - local.golesContra
        visitante.diferenciaGoles = visitante.golesFavor - visitante.golesContra

        when {
            p.golesLocal > p.golesVisitante -> {
                local.victorias++; local.puntos += 3
                visitante.derrotas++
            }
            p.golesLocal < p.golesVisitante -> {
                visitante.victorias++; visitante.puntos += 3
                local.derrotas++
            }
            else -> {
                local.empates++; visitante.empates++
                local.puntos++; visitante.puntos++
            }
        }
    }

    val clasificacionOrdenada = tabla.values.sortedWith(
        compareByDescending<EquipoClasificacion> { it.puntos }
            .thenByDescending { it.diferenciaGoles }
            .thenByDescending { it.golesFavor }
    )

    // 3️⃣ Elegir líderes evitando duplicados en semis
    fun elegirLiderDisponible(
        excluidos: Set<Int>
    ): Int {
        return clasificacionOrdenada.first { it.id !in excluidos }.id
    }

    val idas = semifinalesSupercopa.filter { it.ronda.contains("Ida") }
    val vueltas = semifinalesSupercopa.filter { it.ronda.contains("Vuelta") }

    val semi1Ida = idas.getOrNull(0)
    val semi2Ida = idas.getOrNull(1)

    val semi1Vuelta = vueltas.getOrNull(0)
    val semi2Vuelta = vueltas.getOrNull(1)

    if (semi1Ida != null && semi2Ida != null) {

        val copaEquipos = setOf(semi1Ida.primerEquipoId, semi2Ida.primerEquipoId)

        // 1️⃣ Asignar semi1
        if (!semi1Ida.jugado) {

            val excluidos = copaEquipos + setOf(semi2Ida.segundoEquipoId)
            var candidato = elegirLiderDisponible(excluidos)

            if (candidato == semi1Ida.primerEquipoId) {
                candidato = elegirLiderDisponible(excluidos + setOf(candidato))
            }

            if (semi1Ida.segundoEquipoId != candidato) {

                semi1Ida.segundoEquipoId = candidato
                semi1Vuelta?.primerEquipoId = candidato

                db.partidoCopaDao().insertPartidoCopa(semi1Ida)
                semi1Vuelta?.let { db.partidoCopaDao().insertPartidoCopa(it) }
            }
        }

        // 2️⃣ Asignar semi2
        if (!semi2Ida.jugado) {

            val excluidos = copaEquipos + setOf(semi1Ida.segundoEquipoId)
            var candidato = elegirLiderDisponible(excluidos)

            if (candidato == semi2Ida.primerEquipoId) {
                candidato = elegirLiderDisponible(excluidos + setOf(candidato))
            }

            if (semi2Ida.segundoEquipoId != candidato) {

                semi2Ida.segundoEquipoId = candidato
                semi2Vuelta?.primerEquipoId = candidato

                db.partidoCopaDao().insertPartidoCopa(semi2Ida)
                semi2Vuelta?.let { db.partidoCopaDao().insertPartidoCopa(it) }
            }
        }
    }
}

fun iconoDropdown(item: DropdownItem): Int {
    return when (item) {
        is DropdownItem.Jornada -> R.drawable.iconlaliga
        is DropdownItem.Ronda -> {
            if (item.nombre.startsWith("Supercopa"))
                R.drawable.iconsupercopa
            else
                R.drawable.iconcopa
        }
    }
}


@Composable
private fun TextoCompeticion(
    item: DropdownItem,
    modifier: Modifier = Modifier,
    seleccionado: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val (titulo, subtitulo) = when (item) {
        is DropdownItem.Jornada -> "Jornada ${item.numero}" to ""
        is DropdownItem.Ronda -> {
            val partes = item.nombre.split('|').map { it.trim() }
                .filter { it.isNotEmpty() }
            (partes.firstOrNull() ?: item.nombre) to
                partes.drop(1).joinToString(" · ")
        }
    }

    Column(modifier = modifier) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitulo.isNotEmpty()) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LogoCompeticion(item: DropdownItem) {
    Surface(
        modifier = Modifier.size(36.dp),
        shape = RoundedCornerShape(6.dp),
        color = colorResource(R.color.white)
    ) {
        Image(
            painter = painterResource(iconoDropdown(item)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().padding(3.dp),
            contentScale = ContentScale.Fit
        )
    }
}
