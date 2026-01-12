package com.example.laliga_25_26_borras.bd

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EquipoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipo(equipo: Equipo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipos(equipos: List<Equipo>)

    @Query("SELECT * FROM equipos")
    suspend fun getAllEquipos(): List<Equipo>

    @Query("DELETE FROM equipos")
    suspend fun deleteAllEquipos()

    @Query("SELECT * FROM equipos WHERE id = :equipoId LIMIT 1")
    suspend fun getEquipoById(equipoId: Int): Equipo?

    @Query("SELECT * FROM equipos WHERE esEquipoLiga = 1")
    suspend fun getEquiposLiga(): List<Equipo>

    @Query("SELECT * FROM equipos WHERE esEquipoLiga = 0")
    suspend fun getEquiposSoloCopa(): List<Equipo>

}