package com.example.laliga_borras.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object EquipoRepository {

    private const val ARCHIVO = "equipos.json"

    fun cargarCatalogo(context: Context): CatalogoEquipos {

        val contenido = context.assets
            .open(ARCHIVO)
            .bufferedReader()
            .use { it.readText() }

        val json = JSONObject(contenido)

        return CatalogoEquipos(
            principales = leerEquipos(
                json.getJSONArray("principales")
            ),
            extra = leerEquipos(
                json.getJSONArray("extra")
            ),
            bonus = leerEquipos(
                json.getJSONArray("bonus")
            )
        )
    }

    private fun leerEquipos(
        array: JSONArray
    ): List<EquipoCatalogo> {

        return List(array.length()) { index ->

            val equipo = array.getJSONObject(index)

            EquipoCatalogo(
                nombre = equipo.getString("nombre"),
                logo = equipo.getString("logo")
            )
        }
    }
}