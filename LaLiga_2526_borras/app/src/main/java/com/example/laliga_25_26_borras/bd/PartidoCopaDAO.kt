package com.example.laliga_25_26_borras.bd

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PartidoCopaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartidoCopa(partido: PartidoCopa)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartidos(partidos: List<PartidoCopa>)

    @Query("SELECT * FROM partidos_copa")
    suspend fun getAllPartidosCopas(): List<PartidoCopa>

    @Query("SELECT * FROM partidos_copa WHERE ronda NOT LIKE '%Supercopa%'")
    suspend fun getAllPartidosCopaDelRey(): List<PartidoCopa>

    @Query("SELECT * FROM partidos_copa WHERE ronda LIKE '%Supercopa%'")
    suspend fun getAllPartidosSupercopa(): List<PartidoCopa>

    @Query("SELECT * FROM partidos_copa WHERE ronda LIKE '%Supercopa%' AND ronda LIKE '%Semifinales%'")
    suspend fun getSemifinalesSupercopa(): List<PartidoCopa>

    @Query("SELECT * FROM partidos_copa WHERE primerEquipoId = :equipoId OR segundoEquipoId = :equipoId")
    suspend fun getPartidosDeEquipo(equipoId: Int): List<PartidoCopa>

    @Query("DELETE FROM partidos_copa")
    suspend fun deleteAllPartidos()

    @Query("UPDATE partidos_copa SET golesPrimerEquipo = :golesPrimerEquipo, golesSegundoEquipo = :golesSegundoEquipo WHERE id = :partidoId")
    suspend fun updateGoles(partidoId: Int, golesPrimerEquipo: Int, golesSegundoEquipo: Int)

    @Query("UPDATE partidos_copa SET jugado = :jugado WHERE id = :partidoId")
    suspend fun updateJugado(partidoId: Int, jugado: Boolean)

    @Query("SELECT * FROM partidos_copa WHERE jugado = 1")
    suspend fun getPartidosJugados(): List<PartidoCopa>

    @Query("SELECT * FROM partidos_copa WHERE id = :partidoId LIMIT 1")
    suspend fun getPartidoById(partidoId: Int): PartidoCopa?

    @Query("SELECT * FROM partidos_copa WHERE ronda = :ronda")
    fun getPartidosPorRonda(ronda: String): List<PartidoCopa>
    @Update
    suspend fun updatePartido(partido: PartidoCopa)

    @Query("""
    SELECT * FROM partidos_copa
    WHERE ronda = :ronda
    AND primerEquipoId = :primerEquipoId
    AND segundoEquipoId = :segundoEquipoId
    LIMIT 1
""")
    suspend fun getPartidoByEquipos(ronda: String, primerEquipoId: Int, segundoEquipoId: Int): PartidoCopa?
}
