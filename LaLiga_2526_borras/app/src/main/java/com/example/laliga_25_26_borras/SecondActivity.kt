package com.example.laliga_25_26_borras

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_25_26_borras.bd.Equipo

class SecondActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SecondActivityContent()
        }
    }
}

// Lista global de imágenes disponibles
val equipoImages = listOf(
    R.drawable.sevilla, R.drawable.atbilbao, R.drawable.barca, R.drawable.espanyol,
    R.drawable.rmadrid, R.drawable.atmadrid, R.drawable.betis, R.drawable.levante,
    R.drawable.rsociedad, R.drawable.mallorca, R.drawable.valencia, R.drawable.osasuna,
    R.drawable.alaves, R.drawable.elche, R.drawable.villareal, R.drawable.celta,
    R.drawable.rayo, R.drawable.oviedo, R.drawable.girona, R.drawable.getafe
)

@Composable
fun SecondActivityContent() {
    var numEquipos by remember { mutableStateOf(4) }

    // Listas observables de imágenes y nombres
    val imagenesEquipos = remember(numEquipos) {
        mutableStateListOf<Int>().apply { repeat(numEquipos) { add(R.drawable.defaultteam) } }
    }
    val nombresEquipos = remember(numEquipos) {
        mutableStateListOf<String>().apply { repeat(numEquipos) { add("") } }
    }

    // Ajuste de tamaño de las listas según numEquipos
    LaunchedEffect(numEquipos) {
        if (imagenesEquipos.size < numEquipos) {
            repeat(numEquipos - imagenesEquipos.size) {
                imagenesEquipos.add(R.drawable.defaultteam)
                nombresEquipos.add("")
            }
        } else if (imagenesEquipos.size > numEquipos) {
            repeat(imagenesEquipos.size - numEquipos) {
                imagenesEquipos.removeAt(imagenesEquipos.lastIndex)
                nombresEquipos.removeAt(nombresEquipos.lastIndex)
            }
        }

        // Asignamos imágenes oficiales si son 20 equipos
        if (numEquipos == 20 && imagenesEquipos.size == 20) {
            equipoImages.forEachIndexed { index, drawable -> imagenesEquipos[index] = drawable }
        }
    }

    val context = LocalContext.current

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
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color.Black,
                modifier = Modifier
                    .padding(top = 32.dp)
                    .align(Alignment.CenterHorizontally)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                item {
                    NumeroEquiposSelector(
                        seleccionado = numEquipos,
                        onNumeroSeleccionado = { numEquipos = it }
                    )
                }

                items(
                    count = numEquipos,
                    key = { index -> "${index}_${imagenesEquipos.getOrNull(index)}" }
                ) { index ->
                    EquipoItem(
                        numEquipo = index + 1,
                        imagenInicial = imagenesEquipos.getOrNull(index) ?: R.drawable.defaultteam,
                        onImagenChange = { nuevaImagen -> imagenesEquipos[index] = nuevaImagen },
                        onNombreChange = { nuevoNombre -> nombresEquipos[index] = nuevoNombre }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .padding(bottom = 32.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = {
                        // Restablecer
                        numEquipos = 4
                        imagenesEquipos.clear()
                        nombresEquipos.clear()
                        repeat(numEquipos) {
                            imagenesEquipos.add(R.drawable.defaultteam)
                            nombresEquipos.add("")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Gray,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.width(160.dp)
                ) {
                    Text("Restablecer", fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        // Crear lista de objetos Equipo a partir de las listas actuales
                        val listaEquipos = mutableListOf<Equipo>()
                        for (i in 0 until numEquipos) {
                            val nombre = nombresEquipos.getOrNull(i) ?: ""
                            val imagen = imagenesEquipos.getOrNull(i) ?: R.drawable.defaultteam
                            listaEquipos.add(Equipo(nombre = nombre, logo = imagen))
                        }

                        // Comprobamos que todos los equipos tienen nombre
                        if (listaEquipos.any { it.nombre.isBlank() }) {
                            Toast.makeText(
                                context,
                                "Todos los equipos deben tener un nombre",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            // Pasar lista de objetos Equipo a ThirdActivity
                            val intent = Intent(context, ThirdActivity::class.java)
                            intent.putParcelableArrayListExtra("equipos", ArrayList(listaEquipos))
                            context.startActivity(intent)

                            // Cerrar SecondActivity
                            if (context is Activity) {
                                context.finish()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF54927),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.width(160.dp)
                ) {
                    Text("Crear calendario", fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun NumeroEquiposSelector(seleccionado: Int, onNumeroSeleccionado: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val numeros = (4..20 step 2).toList()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Núm. de equipos",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box {
            Button(
                onClick = { expanded = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.LightGray,
                    contentColor = Color.Black
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = seleccionado.toString())
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Flecha desplegable"
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                numeros.forEach { numero ->
                    DropdownMenuItem(
                        text = { Text(numero.toString()) },
                        onClick = {
                            onNumeroSeleccionado(numero)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EquipoItem(
    numEquipo: Int,
    imagenInicial: Int,
    onImagenChange: (Int) -> Unit,
    onNombreChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Equipo $numEquipo",
            fontSize = 16.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        var nombre by remember { mutableStateOf("") }
        var imagenSeleccionada by remember { mutableIntStateOf(imagenInicial) }
        var mostrarDialogo by remember { mutableStateOf(false) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = imagenSeleccionada),
                    contentDescription = "Imagen equipo $numEquipo",
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                        .clickable { mostrarDialogo = true },
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(8.dp))

                TextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        onNombreChange(it)
                    },
                    placeholder = { Text("Nombre de equipo") },
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                )
            }
        }

        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Seleccionar imagen") },
                text = {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(equipoImages) { drawableId ->
                            Image(
                                painter = painterResource(id = drawableId),
                                contentDescription = "Opciones de imagen",
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clickable {
                                        imagenSeleccionada = drawableId
                                        onImagenChange(drawableId)
                                        mostrarDialogo = false
                                    },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { mostrarDialogo = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}