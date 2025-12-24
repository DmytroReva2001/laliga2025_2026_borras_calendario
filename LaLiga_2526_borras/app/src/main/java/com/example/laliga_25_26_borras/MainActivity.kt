package com.example.laliga_25_26_borras

import android.app.Activity
import android.content.Intent
import android.os.Bundle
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FondoConImagenYBoton()
        }
    }
}

@Composable
fun FondoConImagenYBoton() {
    // Obtener el contexto actual
    val context = LocalContext.current

    // Box principal con color de fondo
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF003054)) // color de fondo
    ) {
        // Columna para centrar la imagen verticalmente
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Imagen centrada, ocupando el ancho y manteniendo proporción
            Image(
                painter = painterResource(id = R.drawable.mainmenu),
                contentDescription = "Fondo",
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(), // ajusta la altura proporcionalmente
                contentScale = ContentScale.FillWidth // mantiene la proporción
            )
        }

        // Botón centrado abajo
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Button(
                onClick = {
                    // Crear el intent para abrir la SegundaActivity
                    val intent = Intent(context, SecondActivity::class.java)
                    context.startActivity(intent)

                    // Cerrar la Activity actual
                    (context as? Activity)?.finish()
                },
                modifier = Modifier
                    .padding(bottom = 32.dp)
                    .width(200.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFA500), // color de fondo del botón
                    contentColor = Color.White // color del texto
                )
            ) {
                Text(text = "Empezar", fontSize = 18.sp)
            }
        }
    }
}