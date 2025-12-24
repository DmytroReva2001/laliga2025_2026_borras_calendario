package com.example.laliga_25_26_borras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable

class ThirdActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FondoConImagenYBoton()
        }
    }

    @Composable
    fun FondoConImagenYBoton() {

    }
}