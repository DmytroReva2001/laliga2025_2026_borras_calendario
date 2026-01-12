package com.example.laliga_25_26_borras.bd

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "partidos_copa")
data class PartidoCopa(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val primerEquipoId: Int,
    val segundoEquipoId: Int,
    var golesPrimerEquipo: Int = 0,
    var golesSegundoEquipo: Int = 0,
    var ronda: String = "",
    var jugado: Boolean = false // indica si el partido ya se ha jugado
) : Parcelable