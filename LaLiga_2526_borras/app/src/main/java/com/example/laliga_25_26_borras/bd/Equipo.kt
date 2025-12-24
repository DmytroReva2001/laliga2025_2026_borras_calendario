package com.example.laliga_25_26_borras.bd

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "equipos")
data class Equipo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // PK para Room
    val nombre: String,
    val logo: Int,
    var puntos: Int = 0,
    var golesMarcados: Int = 0,
    var golesEncajados: Int = 0
) : Parcelable {
    val diferenciaGoles: Int
        get() = golesMarcados - golesEncajados
}