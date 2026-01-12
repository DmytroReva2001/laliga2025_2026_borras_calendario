package com.example.laliga_25_26_borras

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.laliga_25_26_borras.bd.LigaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ------------------------------------------------------------
        // 🔹 Borrar toda la BD al iniciar (solo para desarrollo)
        // this.deleteDatabase("liga_database") // 🔹 nombre exacto de tu BD
        // ------------------------------------------------------------

        db = LigaDatabase.getDatabase(this)

        setContent {
            FondoConImagenYBotones(
                onNuevaTemporada = { empezarTemporada() },
                onContinuarTemporada = { continuarTemporada() }
            )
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

    @Composable
    fun FondoConImagenYBotones(
        onNuevaTemporada: () -> Unit,
        onContinuarTemporada: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF003054))
        ) {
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
                        .padding(bottom = 150.dp), // ⬆️ SUBE LA IMAGEN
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