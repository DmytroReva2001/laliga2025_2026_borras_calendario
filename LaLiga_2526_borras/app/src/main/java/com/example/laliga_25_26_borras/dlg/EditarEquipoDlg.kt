package com.example.laliga_25_26_borras.dlg

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

@Composable
fun EditarEquipoDlg(
    equipo: Equipo?,
    onDismiss: () -> Unit,
    onGuardar: (Equipo) -> Unit
) {
    val context = LocalContext.current
    val (nombre, setNombre) = remember { mutableStateOf(equipo?.nombre ?: "") }
    val (imagenSeleccionada, setImagenSeleccionada) = remember { mutableIntStateOf(equipo?.logo ?: R.drawable.defaultteam) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (equipo == null) "Crear Equipo" else "Editar Equipo") },
        text = {
            Column {
                Image(
                    painter = painterResource(id = imagenSeleccionada),
                    contentDescription = "Logo Equipo",
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterHorizontally)
                        .clickable { },
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = nombre,
                    onValueChange = setNombre,
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(equipoImages) { drawable ->
                        Image(
                            painter = painterResource(id = drawable),
                            contentDescription = null,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clickable { setImagenSeleccionada(drawable) },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        val nuevoEquipo = equipo?.copy(nombre = nombre, logo = imagenSeleccionada)
                            ?: Equipo(nombre = nombre, logo = imagenSeleccionada)
                        onGuardar(nuevoEquipo)
                    } else {
                        Toast.makeText(context, "El nombre del equipo no puede estar vacío", Toast.LENGTH_SHORT).show()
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
            Button(onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003054),
                    contentColor = Color.White
                )) { Text("Cancelar") }
        }
    )
}