package com.example.laliga_25_26_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var numEquipos by remember { mutableStateOf(4) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo
        Image(
            painter = painterResource(id = R.drawable.laliga),
            contentDescription = "Fondo LaLiga",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // UI dividida en 3 secciones
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1️⃣ Texto arriba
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

            // 2️⃣ Contenido scrollable en el medio
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                // Selector número de equipos
                item {
                    NumeroEquiposSelector(
                        seleccionado = numEquipos,
                        onNumeroSeleccionado = { numEquipos = it }
                    )
                }

                // Tarjetas dinámicas
                items(numEquipos) { index ->
                    EquipoItem(index + 1)
                }
            }

            // 3️⃣ Botones abajo
            Row(
                modifier = Modifier
                    .padding(bottom = 32.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = { /* Acción de Restablecer */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Gray,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.width(160.dp)
                ) {
                    Text("Restablecer", fontSize = 14.sp)
                }

                Button(
                    onClick = { /* Acción de Crear calendario */ },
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
fun EquipoItem(numEquipo: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Equipo $numEquipo",
            fontSize = 16.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        var nombre by remember { mutableStateOf("") }

        // Estado de la imagen seleccionada
        var imagenSeleccionada by remember { mutableStateOf(R.drawable.ic_launcher_foreground) }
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
                // Imagen seleccionable
                Image(
                    painter = painterResource(id = imagenSeleccionada),
                    contentDescription = "Imagen equipo $numEquipo",
                    modifier = Modifier
                        .width(80.dp)
                        .fillMaxHeight()
                        .clickable { mostrarDialogo = true },
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(8.dp))

                // TextField para nombre del equipo
                TextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    placeholder = { Text("Nombre de equipo") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Dialogo para seleccionar imagen
        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Seleccionar imagen") },
                text = {
                    val opciones = listOf(
                        R.drawable.sevilla, R.drawable.atbilbao, R.drawable.barca, R.drawable.espanyol,
                        R.drawable.rmadrid, R.drawable.atmadrid, R.drawable.betis, R.drawable.levante,
                        R.drawable.rsociedad, R.drawable.mallorca, R.drawable.valencia, R.drawable.osasuna,
                        R.drawable.alaves, R.drawable.elche, R.drawable.villareal, R.drawable.celta,
                        R.drawable.rayo, R.drawable.oviedo, R.drawable.girona, R.drawable.getafe
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(opciones) { drawableId ->
                            Image(
                                painter = painterResource(id = drawableId),
                                contentDescription = "Opciones de imagen",
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clickable {
                                        imagenSeleccionada = drawableId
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