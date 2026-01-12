package com.example.laliga_25_26_borras.bd

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PartidoCopaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartidoCopa(partido: PartidoCopa)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartidos(partidos: List<PartidoCopa>)

    @Query("SELECT * FROM partidos_copa")
    suspend fun getAllPartidosCopa(): List<PartidoCopa>

    @Query("SELECT * FROM partidos_copa WHERE primerEquipoId = :equipoId OR segundoEquipoId = :equipoId")
    suspend fun getPartidosDeEquipo(equipoId: Int): List<PartidoCopa>

    @Query("DELETE FROM partidos_copa")
    suspend fun deleteAllPartidos()

    @Query("UPDATE partidos_copa SET golesPrimerEquipo = :golesLocal, golesSegundoEquipo = :golesVisitante WHERE id = :partidoId")
    suspend fun updateGoles(partidoId: Int, golesLocal: Int, golesVisitante: Int)

    @Query("UPDATE partidos_copa SET jugado = :jugado WHERE id = :partidoId")
    suspend fun updateJugado(partidoId: Int, jugado: Boolean)

    @Query("SELECT * FROM partidos_copa WHERE jugado = 1")
    suspend fun getPartidosJugados(): List<PartidoCopa>
}
