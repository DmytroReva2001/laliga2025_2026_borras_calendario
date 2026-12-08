package com.example.laliga_borras.dlg

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.laliga_borras.bd.Equipo
import com.example.laliga_borras.data.EquipoCatalogo
import com.example.laliga_borras.data.EquipoRepository
import com.example.laliga_borras.data.logoResource
import com.example.laliga_borras.ui.theme.LigaTheme

@Composable
fun EditarEquipoDlg(
    equipo: Equipo?,
    onDismiss: () -> Unit,
    onGuardar: (Equipo) -> Unit
) {
    LigaTheme {
        val context = LocalContext.current
        val colors = MaterialTheme.colorScheme
        val resultadoCatalogo = remember(context) {
            try {
                Result.success(EquipoRepository.cargarCatalogo(context))
            } catch (e: Exception) {
                Log.e("EditarEquipoDlg", "Error al cargar equipos.json", e)
                Result.failure(e)
            }
        }
        val catalogo = resultadoCatalogo.getOrNull()
        var nombre by rememberSaveable(equipo?.id) {
            mutableStateOf(equipo?.nombre ?: "")
        }
        var imagenSeleccionada by rememberSaveable(equipo?.id) {
            mutableStateOf(equipo?.logo ?: "defaultteam")
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    if (equipo == null) "Crear equipo" else "Editar equipo",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(96.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.onSurfaceVariant,
                            border = BorderStroke(1.dp, colors.outline)
                        ) {
                            Image(
                                painter = painterResource(logoResource(imagenSeleccionada)),
                                contentDescription = "Escudo seleccionado",
                                modifier = Modifier.padding(12.dp).fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Text("Escudo seleccionado", style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant)
                    }
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del equipo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outline,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            focusedLabelColor = colors.tertiary,
                            unfocusedLabelColor = colors.onSurfaceVariant,
                            cursorColor = colors.primary
                        )
                    )
                    if (catalogo != null) {
                        val seleccionar: (EquipoCatalogo) -> Unit = { elegido ->
                            imagenSeleccionada = elegido.logo
                            nombre = elegido.nombre
                        }

                        EscudosCategoria(
                            "Equipos principales",
                            catalogo.principales,
                            imagenSeleccionada,
                            seleccionar
                        )

                        EscudosCategoria(
                            "⭐ Equipos extra",
                            catalogo.extra,
                            imagenSeleccionada,
                            seleccionar
                        )

                        EscudosCategoria(
                            "🏆 Equipos bonus",
                            catalogo.bonus,
                            imagenSeleccionada,
                            seleccionar
                        )
                    } else {
                        Text(
                            "No se pudo cargar el catálogo de equipos. Puedes introducir el nombre manualmente.",
                            color = colors.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nombre.isNotBlank()) {
                            onGuardar(equipo?.copy(nombre = nombre, logo = imagenSeleccionada)
                                ?: Equipo(nombre = nombre, logo = imagenSeleccionada))
                        } else {
                            Toast.makeText(context, "El nombre del equipo no puede estar vacío", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) { Text(if (equipo == null) "Crear" else "Modificar") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.secondary, contentColor = colors.onSecondary)
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EscudosCategoria(
    titulo: String,
    escudos: List<EquipoCatalogo>,
    seleccionado: String,
    onSeleccionar: (EquipoCatalogo) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
            Text(escudos.size.toString(), style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant)
        }
        escudos.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                fila.forEach { item ->
                    val activo = item.logo == seleccionado
                    Surface(
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                            .selectable(selected = activo, role = Role.RadioButton,
                                onClick = { onSeleccionar(item) }),
                        shape = RoundedCornerShape(10.dp),
                        color = if (activo) colors.secondary else colors.background,
                        border = BorderStroke(if (activo) 2.dp else 1.dp,
                            if (activo) colors.outline else colors.outlineVariant)
                    ) {
                        Image(
                            painter = painterResource(logoResource(item.logo)),
                            contentDescription = item.nombre,
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                repeat(4 - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
