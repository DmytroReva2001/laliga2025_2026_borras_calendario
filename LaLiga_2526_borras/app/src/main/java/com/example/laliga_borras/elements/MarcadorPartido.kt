package com.example.laliga_borras.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.laliga_borras.R
import com.example.laliga_borras.bd.Equipo
import androidx.compose.material.icons.filled.CheckCircle
import com.example.laliga_borras.data.logoResource

@Composable
internal fun MarcadorPartido(
    local: Int, visitante: Int, editable: Boolean,
    onLocal: (Int) -> Unit, onVisitante: (Int) -> Unit,
    onAccion: () -> Unit, global: String? = null,
    equipoLocal: @Composable () -> Unit,
    equipoVisitante: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface, contentColor = colors.onSurface),
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (global != null) {
                Surface(Modifier.align(Alignment.CenterHorizontally), shape = RoundedCornerShape(8.dp), color = colors.secondary) {
                    Text(global, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
            }
            if (!editable) {

                val successText = colorResource(
                    R.color.app_success_text
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = successText,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "FINALIZADO",
                        color = successText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { equipoLocal() }
                Column(Modifier.width(100.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (editable) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            ControlGol(sumar = true, habilitado = true, "Sumar gol local") { onLocal(local + 1) }
                            ControlGol(sumar = true, habilitado = true, "Sumar gol visitante") { onVisitante(visitante + 1) }
                        }
                    }
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), color = colors.background) {
                        Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(local.toString(), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(":", color = colors.onSurfaceVariant, style = MaterialTheme.typography.titleLarge)
                            Text(visitante.toString(), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (editable) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            ControlGol(false, local > 0, "Restar gol local") { onLocal((local - 1).coerceAtLeast(0)) }
                            ControlGol(false, visitante > 0, "Restar gol visitante") { onVisitante((visitante - 1).coerceAtLeast(0)) }
                        }
                    }
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { equipoVisitante() }
            }
            HorizontalDivider(color = colors.outlineVariant)
            if (editable) {
                Button(onClick = onAccion, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Default.Check, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Finalizar partido")
                }
            } else {
                OutlinedButton(onClick = onAccion, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, colors.outline), colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.secondary, contentColor = colors.onSecondary)) {
                    Icon(Icons.Default.Edit, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Modificar resultado")
                }
            }
        }
    }
}

@Composable
private fun ControlGol(sumar: Boolean, habilitado: Boolean, descripcion: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilledIconButton(onClick = onClick, enabled = habilitado, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(8.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (sumar) colorResource(R.color.app_success) else colors.error, contentColor = colors.onPrimary, disabledContainerColor = colorResource(R.color.app_disabled), disabledContentColor = colorResource(R.color.app_disabled_text))) {
        if (sumar) Icon(Icons.Default.Add, descripcion, Modifier.size(24.dp))
        else Icon(painterResource(R.drawable.ic_restar_gol), descripcion, Modifier.size(24.dp))
    }
}

@Composable
internal fun EquipoMarcador(equipo: Equipo?, logoAlternativo: Int, nombreAlternativo: String, historial: (@Composable () -> Unit)? = null) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(shape = RoundedCornerShape(10.dp), color = colorResource(R.color.white)) {
            Image(
                painter = painterResource(
                    if (equipo != null) {
                        logoResource(equipo.logo)
                    } else {
                        logoAlternativo
                    }
                ),
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .padding(5.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }
        Text(equipo?.nombre ?: nombreAlternativo, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        historial?.invoke()
    }
}
