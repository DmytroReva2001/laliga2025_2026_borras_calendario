package com.example.laliga_borras

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.lifecycleScope
import androidx.core.content.ContextCompat
import com.example.laliga_borras.bd.LigaDatabase
import com.example.laliga_borras.ui.theme.LigaTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    private var showConfirmDialog by mutableStateOf(false)
    private var isResetting by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Color de las barras del sistema desde colors.xml
        val systemBarsColor = ContextCompat.getColor(
            this,
            R.color.app_system_bars
        )

        // Pantalla completa
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                systemBarsColor
            ),
            navigationBarStyle = SystemBarStyle.dark(
                systemBarsColor
            )
        )

        db = LigaDatabase.getDatabase(this)

        setContent {

            LigaTheme {

                FondoConImagenYBotones(
                    onNuevaTemporada = {
                        empezarTemporada()
                    },
                    onContinuarTemporada = {
                        continuarTemporada()
                    },
                    onBorrarBD = {
                        showConfirmDialog = true
                    }
                )

                // Diálogo de confirmación
                if (showConfirmDialog) {

                    ConfirmarBorradoDialog(
                        onConfirm = {
                            showConfirmDialog = false
                            borrarBaseDeDatos()
                        },
                        onCancel = {
                            showConfirmDialog = false
                        }
                    )
                }
            }
        }
    }

    // ==========================================
    // NUEVA TEMPORADA
    // ==========================================

    private fun empezarTemporada() {

        if (isResetting) return

        val intent = Intent(
            this,
            SecondActivity::class.java
        )

        startActivity(intent)
        finish()
    }

    // ==========================================
    // CONTINUAR TEMPORADA
    // ==========================================

    private fun continuarTemporada() {

        if (isResetting) return

        lifecycleScope.launch {

            val partidos = withContext(Dispatchers.IO) {
                db.partidoDao().getAllPartidos()
            }

            if (isResetting) return@launch

            if (partidos.isEmpty()) {

                Toast.makeText(
                    this@MainActivity,
                    "No hay partidas guardadas",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val intent = Intent(
                    this@MainActivity,
                    ThirdActivity::class.java
                )

                startActivity(intent)
                finish()
            }
        }
    }

    // ==========================================
    // RESTABLECER BASE DE DATOS
    // ==========================================

    private fun borrarBaseDeDatos() {

        if (isResetting) return

        isResetting = true

        lifecycleScope.launch {

            try {

                withContext(Dispatchers.IO) {
                    db.clearAllTables()
                }

                Toast.makeText(
                    this@MainActivity,
                    "Aplicación restablecida",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: CancellationException) {

                throw e

            } catch (_: Exception) {

                Toast.makeText(
                    this@MainActivity,
                    "Error al restablecer la aplicación",
                    Toast.LENGTH_SHORT
                ).show()

            } finally {

                isResetting = false
            }
        }
    }

    // ==========================================
    // DIÁLOGO DE CONFIRMACIÓN
    // ==========================================

    @Composable
    fun ConfirmarBorradoDialog(
        onConfirm: () -> Unit,
        onCancel: () -> Unit
    ) {

        val colors = MaterialTheme.colorScheme

        AlertDialog(
            onDismissRequest = onCancel,

            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,

            title = {
                Text("Confirmar eliminación")
            },

            text = {
                Text(
                    "¿Seguro que quieres restablecer " +
                            "la aplicación? Esta acción no se " +
                            "puede deshacer."
                )
            },

            confirmButton = {

                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    Text("Sí")
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = onCancel,

                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.outline
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary
                    )
                ) {
                    Text("No")
                }
            }
        )
    }

    // ==========================================
    // DISEÑO DEL MENÚ PRINCIPAL
    // ==========================================

    @Composable
    fun FondoConImagenYBotones(
        onNuevaTemporada: () -> Unit,
        onContinuarTemporada: () -> Unit,
        onBorrarBD: () -> Unit
    ) {

        // Colores del tema global
        val colors = MaterialTheme.colorScheme

        // Colores personalizados desde colors.xml
        val disabledColor = colorResource(
            R.color.app_disabled
        )

        val disabledTextColor = colorResource(
            R.color.app_disabled_text
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {

            // ==================================
            // IMAGEN DE FONDO
            // ==================================

            val fondo = painterResource(R.drawable.mainmenu)

            // Capa inferior: cubre toda la pantalla.
            Image(
                painter = fondo,
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .blur(60.dp),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(colors.background.copy(alpha = 0.90f))
            )

            // Capa superior: conserva la imagen completa.
            Image(
                painter = fondo,
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()

                        val original = fondo.intrinsicSize
                        if (original.width.isFinite() &&
                            original.height.isFinite() &&
                            original.width > 0f && original.height > 0f &&
                            size.width > 0f && size.height > 0f
                        ) {
                            val escala = minOf(
                                size.width / original.width,
                                size.height / original.height
                            )
                            val altoImagen = original.height * escala
                            val inicio = (size.height - altoImagen) / 2f

                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.15f to Color.Black,
                                    0.85f to Color.Black,
                                    1f to Color.Transparent,
                                    startY = inicio,
                                    endY = inicio + altoImagen
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    },
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center
            )

            // ==================================
            // BOTÓN RESTAURAR
            // ==================================

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(
                        top = 16.dp,
                        end = 20.dp
                    )
                    .zIndex(10f)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isResetting) {
                            disabledColor
                        } else {
                            colors.surface
                        }
                    )
                    .clickable(
                        enabled = !isResetting,
                        onClick = onBorrarBD
                    )
                    .padding(12.dp),

                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(
                        id = R.drawable.reset
                    ),
                    contentDescription = "Restaurar App",
                    modifier = Modifier.fillMaxSize(),

                    colorFilter = ColorFilter.tint(
                        if (isResetting) {
                            disabledTextColor
                        } else {
                            colors.onSurface
                        }
                    )
                )
            }

            // ==================================
            // BOTONES INFERIORES
            // ==================================

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 40.dp
                    )
                    .widthIn(max = 300.dp)
                    .fillMaxWidth(),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // NUEVA TEMPORADA

                Button(
                    onClick = onNuevaTemporada,
                    enabled = !isResetting,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        disabledContainerColor = disabledColor,
                        disabledContentColor = disabledTextColor
                    )
                ) {

                    Text(
                        text = "Nueva Temporada",
                        fontSize = 16.sp
                    )
                }

                // CONTINUAR TEMPORADA

                OutlinedButton(
                    onClick = onContinuarTemporada,
                    enabled = !isResetting,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isResetting) {
                            disabledColor
                        } else {
                            colors.outline
                        }
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary,
                        disabledContainerColor = disabledColor,
                        disabledContentColor = disabledTextColor
                    )
                ) {

                    Text(
                        text = "Continuar Temporada",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
