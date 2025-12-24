package com.example.laliga_25_26_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.laliga_25_26_borras.bd.LigaDatabase
import com.example.laliga_25_26_borras.bd.Equipo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ThirdActivity : ComponentActivity() {

    private lateinit var db: LigaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val equipos = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // API 33+ usa la nueva firma con clase explícita
            intent.getParcelableArrayListExtra("equipos", Equipo::class.java) ?: arrayListOf()
        } else {
            // API < 33 usa la firma antigua (deprecated)
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra<Equipo>("equipos") ?: arrayListOf()
        }

        db = LigaDatabase.getDatabase(this)

        // Subir equipos
        createLiga(equipos)

        setContent {
            // Pasamos la función clearDatabase al Composable
            ThirdActivityContent(onClearDatabase = { clearDatabase() })
        }
    }

    private fun createLiga(equipos: List<Equipo>) {
        lifecycleScope.launch(Dispatchers.IO) {
            val equipoDao = db.equipoDao()
            equipos.forEach { equipo ->
                equipoDao.insertEquipo(equipo)
            }
            print("Se han añadido equipos")
            // Aquí se podrían generar y subir partidos
        }
    }

    // Cambiamos de private a public para poder llamarlo desde el Composable
    fun clearDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            db.partidoDao().deleteAllPartidos()
            db.equipoDao().deleteAllEquipos()
        }
    }
}

@Composable
fun ThirdActivityContent(onClearDatabase: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = { onClearDatabase() },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Borrar toda la liga / Reiniciar juego")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Aquí podrías mostrar la lista de equipos y partidos",
            color = Color.Black
        )
    }
}