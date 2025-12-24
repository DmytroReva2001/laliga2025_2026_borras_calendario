package com.example.laliga_25_26_borras

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.laliga_25_26_borras.bd.LigaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = LigaDatabase.getDatabase(this)

        setContent {
            FondoConImagenYBotones(
                onNuevaTemporada = { borrarBDYEjecutar() },
                onContinuarTemporada = { continuarTemporada() }
            )
        }
    }

    // Borra toda la base de datos y va a SecondActivity
    private fun borrarBDYEjecutar() {
        lifecycleScope.launch(Dispatchers.IO) {
            db.partidoDao().deleteAllPartidos()
            db.equipoDao().deleteAllEquipos()
        }

        empezarTemporada()
    }

    private fun empezarTemporada() {
        val intent = Intent(this, SecondActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun continuarTemporada() {
        val intent = Intent(this, ThirdActivity::class.java)
        startActivity(intent)
        finish()
    }
}

@Composable
fun FondoConImagenYBotones(
    onNuevaTemporada: () -> Unit,
    onContinuarTemporada: () -> Unit
) {
    val context = LocalContext.current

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
                    .wrapContentHeight(),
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
                modifier = Modifier.padding(bottom = 30.dp)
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