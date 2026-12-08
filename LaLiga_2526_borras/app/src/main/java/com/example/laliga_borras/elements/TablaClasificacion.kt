package com.example.laliga_borras.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laliga_borras.EquipoClasificacion
import com.example.laliga_borras.data.logoResource
import androidx.compose.foundation.layout.BoxWithConstraints

@Composable
fun TablaClasificacion(
    tabla: List<EquipoClasificacion>,
    seleccionado: Int?,
    onSelect: (Int) -> Unit
) {
    val c = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = c.surface,
        contentColor = c.onSurface,
        border = BorderStroke(1.dp, c.outline)
    ) {
        @Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val ancho = this.maxWidth.coerceAtLeast(352.dp)

            Column(
                modifier = Modifier
                    .horizontalScroll(scrollState)
                    .width(ancho)
            ) {

                // Cabecera de la tabla
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.secondary)
                        .padding(
                            vertical = 10.dp,
                            horizontal = 4.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#",
                        modifier = Modifier.width(22.dp),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = c.onSecondary
                    )

                    Text(
                        text = "Equipo",
                        modifier = Modifier.weight(3.5f),
                        fontSize = 11.sp,
                        color = c.onSecondary
                    )

                    listOf(
                        "PJ", "V", "E", "D",
                        "GF", "GC", "DG", "PTS"
                    ).forEach { columna ->

                        val esPuntos = columna == "PTS"

                        Text(
                            text = columna,
                            modifier = Modifier.weight(
                                if (esPuntos) 1.25f else 1f
                            ),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = if (esPuntos)
                                FontWeight.Bold
                            else
                                FontWeight.Normal,
                            color = c.onSecondary
                        )
                    }
                }

                // Filas de equipos
                tabla.forEachIndexed { index, equipo ->

                    val estaSeleccionado =
                        equipo.id == seleccionado

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (estaSeleccionado)
                                    c.secondary
                                else
                                    c.surface
                            )
                            .clickable {
                                onSelect(equipo.id)
                            }
                            .heightIn(min = 44.dp)
                            .padding(
                                horizontal = 4.dp,
                                vertical = 6.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Posición
                        Text(
                            text = "${index + 1}",
                            modifier = Modifier.width(22.dp),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = c.onSurfaceVariant
                        )

                        // Escudo y nombre
                        Row(
                            modifier = Modifier.weight(3.5f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {
                            LogoClasificacion(
                                logoResource(equipo.logo),
                                Modifier.size(23.dp)
                            )

                            Text(
                                text = equipo.nombre,
                                fontSize = 11.sp,
                                color = c.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Estadísticas
                        listOf(
                            equipo.partidosJugados,
                            equipo.victorias,
                            equipo.empates,
                            equipo.derrotas,
                            equipo.golesFavor,
                            equipo.golesContra,
                            equipo.diferenciaGoles
                        ).forEach { valor ->

                            Text(
                                text = valor.toString(),
                                modifier = Modifier.weight(1f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                color = c.onSurfaceVariant
                            )
                        }

                        // Puntos
                        Text(
                            text = equipo.puntos.toString(),
                            modifier = Modifier.weight(1.25f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = c.onSurface
                        )
                    }

                    // Separador entre equipos
                    if (index != tabla.lastIndex) {
                        HorizontalDivider(
                            color = c.outlineVariant
                        )
                    }
                }
            }
        }
    }
}