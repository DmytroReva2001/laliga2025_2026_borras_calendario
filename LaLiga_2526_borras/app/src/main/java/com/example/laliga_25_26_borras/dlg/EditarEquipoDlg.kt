package com.example.laliga_25_26_borras.dlg

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.laliga_25_26_borras.R
import com.example.laliga_25_26_borras.bd.Equipo

val equipoImages = listOf(
    R.drawable.sevilla, R.drawable.atbilbao, R.drawable.barca, R.drawable.espanyol,
    R.drawable.rmadrid, R.drawable.atmadrid, R.drawable.betis, R.drawable.levante,
    R.drawable.rsociedad, R.drawable.mallorca, R.drawable.valencia, R.drawable.osasuna,
    R.drawable.alaves, R.drawable.elche, R.drawable.villareal, R.drawable.celta,
    R.drawable.rayo, R.drawable.oviedo, R.drawable.girona, R.drawable.getafe
)

val equipoExtraImages = listOf(
    R.drawable.granada, R.drawable.malaga, R.drawable.rcdeportivo, R.drawable.zaragoza,
    R.drawable.valladolid, R.drawable.laspalmas, R.drawable.recreativodehuelva,
    R.drawable.cordoba, R.drawable.cadiz, R.drawable.racing
)

val equipoExtraBonusImages = listOf(
    R.drawable.boca, R.drawable.river, R.drawable.corinthians,
    R.drawable.santos, R.drawable.tartessos, R.drawable.valdesleal
)

@Composable
fun EditarEquipoDlg(
    equipo: Equipo?,
    onDismiss: () -> Unit,
    onGuardar: (Equipo) -> Unit
) {
    val context = LocalContext.current

    val nombre = rememberSaveable(equipo?.id) {
        mutableStateOf(equipo?.nombre ?: "")
    }

    val imagenSeleccionada = rememberSaveable(equipo?.id) {
        mutableIntStateOf(equipo?.logo ?: R.drawable.defaultteam)
    }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (equipo == null) "Crear Equipo" else "Editar Equipo")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .verticalScroll(scrollState)
            ) {

                // Imagen seleccionada
                Image(
                    painter = painterResource(id = imagenSeleccionada.intValue),
                    contentDescription = "Logo del equipo",
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterHorizontally),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Nombre
                TextField(
                    value = nombre.value,
                    onValueChange = { nombre.value = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // =========================
                // BLOQUE 1
                // =========================
                Text(
                    text = "Equipos Principales",
                    color = Color(0xFF003054)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(equipoImages) { drawable ->
                        Image(
                            painter = painterResource(id = drawable),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .aspectRatio(1f)
                                .border(
                                    2.dp,
                                    if (drawable == imagenSeleccionada.intValue)
                                        Color.Blue
                                    else
                                        Color.Transparent
                                )
                                .clickable {
                                    imagenSeleccionada.intValue = drawable
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // =========================
                // BLOQUE 2
                // =========================
                Text(
                    text = "⭐ Equipos Extra",
                    color = Color(0xFF003054)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(equipoExtraImages) { drawable ->
                        Image(
                            painter = painterResource(id = drawable),
                            contentDescription = "Logo Extra",
                            modifier = Modifier
                                .aspectRatio(1f)
                                .border(
                                    2.dp,
                                    if (drawable == imagenSeleccionada.intValue)
                                        Color.Blue
                                    else
                                        Color.Transparent
                                )
                                .clickable {
                                    imagenSeleccionada.intValue = drawable
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // =========================
                // BLOQUE 3
                // =========================
                Text(
                    text = "🏆 Equipos Bonus",
                    color = Color(0xFF003054)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(equipoExtraBonusImages) { drawable ->
                        Image(
                            painter = painterResource(id = drawable),
                            contentDescription = "Logo Bonus",
                            modifier = Modifier
                                .aspectRatio(1f)
                                .border(
                                    2.dp,
                                    if (drawable == imagenSeleccionada.intValue)
                                        Color.Blue
                                    else
                                        Color.Transparent
                                )
                                .clickable {
                                    imagenSeleccionada.intValue = drawable
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.value.isNotBlank()) {
                        val nuevoEquipo = equipo?.copy(
                            nombre = nombre.value,
                            logo = imagenSeleccionada.intValue
                        ) ?: Equipo(
                            nombre = nombre.value,
                            logo = imagenSeleccionada.intValue
                        )

                        onGuardar(nuevoEquipo)
                    } else {
                        Toast.makeText(
                            context,
                            "El nombre del equipo no puede estar vacío",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003054),
                    contentColor = Color.White
                )
            ) {
                Text(if (equipo == null) "Crear" else "Modificar")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003054),
                    contentColor = Color.White
                )
            ) {
                Text("Cancelar")
            }
        }
    )
}