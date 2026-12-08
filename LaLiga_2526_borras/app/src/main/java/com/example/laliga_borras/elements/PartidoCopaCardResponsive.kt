package com.example.laliga_borras.elements

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.R
import com.example.laliga_borras.bd.Equipo
import com.example.laliga_borras.bd.LigaDatabase
import com.example.laliga_borras.bd.PartidoCopa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PartidoCopaCardResponsive(
    db: LigaDatabase,
    partido: PartidoCopa,
    onFinalizar: (Int, Int, Boolean) -> Unit
) {
    val context = LocalContext.current
    var golesLocalUI by remember { mutableStateOf(partido.golesPrimerEquipo) }
    var golesVisitanteUI by remember { mutableStateOf(partido.golesSegundoEquipo) }
    var editEnabled by remember { mutableStateOf(!partido.jugado) }

    var equipoLocal by remember { mutableStateOf<Equipo?>(null) }
    var equipoVisitante by remember { mutableStateOf<Equipo?>(null) }
    var partidoEliminatoria by remember { mutableStateOf<PartidoCopa?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(partido) {
        coroutineScope.launch(Dispatchers.IO) {
            val local = db.equipoDao().getEquipoById(partido.primerEquipoId)
            val visitante = db.equipoDao().getEquipoById(partido.segundoEquipoId)
            withContext(Dispatchers.Main) {
                equipoLocal = local
                equipoVisitante = visitante
                editEnabled = !partido.jugado

                if (partido.ronda.contains("| Ida", ignoreCase = true))
                {
                    partidoEliminatoria = db.partidoCopaDao().getPartidoById(partido.id+1)
                }
                else if (partido.ronda.contains("| Vuelta", ignoreCase = true))
                {
                    partidoEliminatoria = db.partidoCopaDao().getPartidoById(partido.id-1)
                }
            }
        }
    }

    // 🔥 CALCULO GLOBAL CENTRALIZADO
    val esFinal = partido.ronda.contains("| Final", ignoreCase = true)
    val mostrarGlobal = !esFinal

    var globalLocal by remember { mutableStateOf(0) }
    var globalVisitante by remember { mutableStateOf(0) }

    LaunchedEffect(partido.id, partido.jugado, partido.golesPrimerEquipo, partido.golesSegundoEquipo, partidoEliminatoria) {

        if (!mostrarGlobal) return@LaunchedEffect

        coroutineScope.launch(Dispatchers.IO) {

            var golesIdaLocal = 0
            var golesIdaVisitante = 0
            var golesVueltaLocal = 0
            var golesVueltaVisitante = 0

            // 🔹 Si es VUELTA → buscar IDA (id - 1)
            if (partido.ronda.contains("Vuelta", true)) {

                val ida = db.partidoCopaDao().getPartidoById(partido.id - 1)

                if (ida?.jugado == true) {
                    golesIdaLocal = ida.golesPrimerEquipo
                    golesIdaVisitante = ida.golesSegundoEquipo
                }

                if (partido.jugado) {
                    golesVueltaLocal = partido.golesPrimerEquipo
                    golesVueltaVisitante = partido.golesSegundoEquipo
                }
            }

            // 🔹 Si es IDA → buscar VUELTA (id + 1)
            if (partido.ronda.contains("Ida", true)) {

                if (partido.jugado) {
                    golesIdaLocal = partido.golesPrimerEquipo
                    golesIdaVisitante = partido.golesSegundoEquipo
                }

                val vuelta = db.partidoCopaDao().getPartidoById(partido.id + 1)

                if (vuelta?.jugado == true) {
                    golesVueltaLocal = vuelta.golesPrimerEquipo
                    golesVueltaVisitante = vuelta.golesSegundoEquipo
                }
            }

            withContext(Dispatchers.Main) {

                globalLocal = golesIdaLocal + golesVueltaVisitante
                globalVisitante = golesIdaVisitante + golesVueltaLocal
            }
        }
    }

    val textoGlobal = if (!mostrarGlobal) null else if (partido.ronda.contains("Vuelta", true)) {
        "Global: $globalVisitante - $globalLocal"
    } else "Global: $globalLocal - $globalVisitante"

    MarcadorPartido(
        local = golesLocalUI, visitante = golesVisitanteUI, editable = editEnabled,
        onLocal = { golesLocalUI = it }, onVisitante = { golesVisitanteUI = it },
        global = textoGlobal,
        onAccion = {
                    if (editEnabled) {
                        when {

                            // 1️⃣ Equipos no definidos
                            !equipoLocal.estaDefinido() || !equipoVisitante.estaDefinido() -> {
                                Toast.makeText(
                                    context,
                                    "No es posible finalizar partido sin equipos definidos",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // 2️⃣ No permitir empate en Final
                            partido.ronda.contains("| Final", ignoreCase = true) &&
                                    golesLocalUI == golesVisitanteUI -> {
                                Toast.makeText(
                                    context,
                                    "La Final no puede terminar en empate.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // 3️⃣ No permitir empate en eliminatoria ida/vuelta
                            partidoEliminatoria != null &&
                                    partidoEliminatoria!!.jugado &&
                                    golesLocalUI + partidoEliminatoria!!.golesSegundoEquipo ==
                                    golesVisitanteUI + partidoEliminatoria!!.golesPrimerEquipo -> {
                                Toast.makeText(
                                    context,
                                    "La eliminatoria no puede terminar en empate.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            // Correcto
                            else -> {
                                onFinalizar(golesLocalUI, golesVisitanteUI, false)
                                editEnabled = false
                            }
                        }
                    } else {
                        onFinalizar(golesLocalUI, golesVisitanteUI, true)
                        editEnabled = true
                    }
                },
        equipoLocal = { EquipoCopaCardResponsive(equipoLocal) },
        equipoVisitante = { EquipoCopaCardResponsive(equipoVisitante) }
    )
}

fun Equipo?.estaDefinido(): Boolean = this != null && nombre != "Por definir" && logo != R.drawable.undefinedteam

@Composable
fun EquipoCopaCardResponsive(equipo: Equipo?) {
    EquipoMarcador(equipo, R.drawable.undefinedteam, "Por definir")
}
