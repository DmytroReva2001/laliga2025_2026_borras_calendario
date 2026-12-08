package com.example.laliga_borras.elements

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.laliga_borras.R

data class OpcionConLogo<T>(val id: T, val nombre: String, val logo: Int)

@Composable
fun LogoClasificacion(logo: Int, modifier: Modifier = Modifier, nombre: String? = null) {
    Surface(modifier = modifier, shape = RoundedCornerShape(6.dp), color = colorResource(R.color.white)) {
        Image(painterResource(logo), nombre, Modifier.fillMaxSize().padding(3.dp), contentScale = ContentScale.Fit)
    }
}

@Composable
fun <T> SelectorConLogo(opciones: List<OpcionConLogo<T>>, seleccionado: T?, onSelect: (T) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var abierto by remember { mutableStateOf(false) }
    var ancho by remember { mutableIntStateOf(0) }
    val actual = opciones.find { it.id == seleccionado }
    Box(Modifier.fillMaxWidth()) {
        Surface(onClick = { abierto = true }, enabled = opciones.size > 1, modifier = Modifier.fillMaxWidth().onSizeChanged { ancho = it.width }, shape = RoundedCornerShape(10.dp), color = colors.secondary, border = BorderStroke(1.dp, colors.outline)) {
            Row(Modifier.padding(8.dp).heightIn(min = 34.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                actual?.let { LogoClasificacion(it.logo, Modifier.size(34.dp)) }
                Text(actual?.nombre ?: "Seleccionar equipo", Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis, color = colors.onSecondary)
                if (opciones.size > 1) Text(if (abierto) "▴" else "▾", color = colors.onSecondary)
            }
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }, modifier = Modifier.width(with(LocalDensity.current) { ancho.toDp() }).heightIn(max = 400.dp).background(colors.surface).border(1.dp, colors.outline, RoundedCornerShape(10.dp))) {
            opciones.forEach { opcion ->
                DropdownMenuItem(modifier = Modifier.background(if (opcion.id == seleccionado) colors.secondary else colors.surface), text = { Text(opcion.nombre, color = colors.onSurface) }, leadingIcon = { LogoClasificacion(opcion.logo, Modifier.size(34.dp)) }, trailingIcon = { if (opcion.id == seleccionado) Text("✓", color = colors.tertiary) }, onClick = { abierto = false; onSelect(opcion.id) })
            }
        }
    }
}
