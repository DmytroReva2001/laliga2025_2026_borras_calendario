package com.example.laliga_25_26_borras

import androidx.annotation.DrawableRes

data class EquipoObject(
    @param:DrawableRes @get:DrawableRes val logo: Int, // logo del equipo
    val nombre: String,                                   // nombre del equipo
    var puntos: Int = 0,                                 // puntos acumulados
    var partidosJugados: Int = 0,                        // partidos jugados
    var victorias: Int = 0,                               // victorias
    var empates: Int = 0,                                 // empates
    var derrotas: Int = 0,                                // derrotas
    var golesAFavor: Int = 0,                             // goles a favor
    var golesEnContra: Int = 0                            // goles en contra
) {
    val diferenciaGoles: Int
        get() = golesAFavor - golesEnContra          // diferencia de goles calculada automáticamente
}