package com.example.laliga_25_26_borras

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.lifecycleScope
import com.example.laliga_25_26_borras.bd.LigaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase
    private var showConfirmDialog by mutableStateOf(false) // estado para mostrar el diálogo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = LigaDatabase.getDatabase(this)

        setContent {
            FondoConImagenYBotones(
                onNuevaTemporada = { empezarTemporada() },
                onContinuarTemporada = { continuarTemporada() },
                onBorrarBD = { showConfirmDialog = true }
            )

            // Diálogo de confirmación
            if (showConfirmDialog) {
                ConfirmarBorradoDialog(
                    onConfirm = {
                        borrarBaseDeDatos()
                        showConfirmDialog = false
                    },
                    onCancel = { showConfirmDialog = false }
                )
            }
        }
    }

    private fun empezarTemporada() {
        val intent = Intent(this, SecondActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun continuarTemporada() {
        lifecycleScope.launch {
            val partidos = withContext(Dispatchers.IO) { db.partidoDao().getAllPartidos() }
            if (partidos.isEmpty()) {
                Toast.makeText(this@MainActivity, "No hay partidas guardadas", Toast.LENGTH_SHORT)
                    .show()
            } else {
                val intent = Intent(this@MainActivity, ThirdActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }

    private fun borrarBaseDeDatos() {
        this.deleteDatabase("liga_database")
        Toast.makeText(this, "Aplicación restablecida", Toast.LENGTH_SHORT).show()
    }

    @Composable
    fun ConfirmarBorradoDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Seguro que quieres restablecer la aplicación? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(onClick = onConfirm) {
                    Text("Sí")
                }
            },
            dismissButton = {
                Button(onClick = onCancel) {
                    Text("No")
                }
            }
        )
    }

    @Composable
    fun FondoConImagenYBotones(
        onNuevaTemporada: () -> Unit,
        onContinuarTemporada: () -> Unit,
        onBorrarBD: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF003054))
        ) {
            // --- Botón restaurar esquina superior derecha ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 65.dp, end = 20.dp)
                    .zIndex(10f), // asegura que esté al frente
                contentAlignment = Alignment.TopEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.Yellow)
                        .clickable { onBorrarBD() }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.reset),
                        contentDescription = "Restaurar App",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mainmenu),
                    contentDescription = "Fondo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(bottom = 150.dp),
                    contentScale = ContentScale.FillWidth
                )
            }

            // Botones abajo
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 80.dp)
                ) {
                    Button(
                        onClick = { onNuevaTemporada() },
                        modifier = Modifier.width(300.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Nueva Temporada", fontSize = 16.sp)
                    }

                    Button(
                        onClick = { onContinuarTemporada() },
                        modifier = Modifier.width(300.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFA500),
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Continuar Temporada", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}