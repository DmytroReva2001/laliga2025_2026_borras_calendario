package com.example.laliga_25_26_borras.bd

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PartidoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartido(partido: Partido)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartidos(partidos: List<Partido>)

    @Query("SELECT * FROM partidos")
    suspend fun getAllPartidos(): List<Partido>

    @Query("SELECT * FROM partidos WHERE equipoLocalId = :equipoId OR equipoVisitanteId = :equipoId")
    suspend fun getPartidosDeEquipo(equipoId: Int): List<Partido>

    @Query("DELETE FROM partidos")
    suspend fun deleteAllPartidos()

    @Query("UPDATE partidos SET golesLocal = :golesLocal, golesVisitante = :golesVisitante WHERE id = :partidoId")
    suspend fun updateGoles(partidoId: Int, golesLocal: Int, golesVisitante: Int)

    @Query("UPDATE partidos SET jugado = :jugado WHERE id = :partidoId")
    suspend fun updateJugado(partidoId: Int, jugado: Boolean)

    @Query("SELECT * FROM partidos WHERE jugado = 1")
    suspend fun getPartidosJugados(): List<Partido>

    @Query("SELECT * FROM partidos WHERE jornada <= :jornadaLimite ")
    suspend fun getPartidosHastaJornada(jornadaLimite: Int): List<Partido>

    @Query("SELECT COUNT(*) FROM partidos WHERE jornada <= :jornadaLimite AND jugado = 0")
    suspend fun countPartidosNoJugadosHastaJornada(jornadaLimite: Int): Int

    @Query("SELECT COUNT(*) = 0 FROM partidos WHERE jugado = 0")
    suspend fun esLigaFinalizada(): Boolean
}
