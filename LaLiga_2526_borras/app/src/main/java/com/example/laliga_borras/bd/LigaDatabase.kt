package com.example.laliga_borras.bd

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Equipo::class,
        Partido::class,
        PartidoCopa::class
    ],
    version = 4
)
abstract class LigaDatabase : RoomDatabase() {

    abstract fun equipoDao(): EquipoDao
    abstract fun partidoDao(): PartidoDao
    abstract fun partidoCopaDao(): PartidoCopaDao

    companion object {

        @Volatile
        private var INSTANCE: LigaDatabase? = null

        fun getDatabase(context: Context): LigaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LigaDatabase::class.java,
                    "liga_database"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}