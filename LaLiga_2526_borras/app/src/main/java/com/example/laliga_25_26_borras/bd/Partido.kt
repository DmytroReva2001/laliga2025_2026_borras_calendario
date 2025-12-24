package com.example.laliga_25_26_borras.bd

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "partidos")
data class Partido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val equipoLocalId: Int,   // FK hacia Equipo.id
    val equipoVisitanteId: Int,
    var golesLocal: Int = 0,
    var golesVisitante: Int = 0,
    var jornada: Int = 0,       // para saber la jornada
    var jugado: Boolean = false // indica si el partido ya se ha jugado
) : Parcelable