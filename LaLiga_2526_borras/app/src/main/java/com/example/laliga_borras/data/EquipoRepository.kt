package com.example.laliga_borras.data

import android.content.Context
import android.util.Log
import com.example.laliga_borras.R
import org.json.JSONArray
import org.json.JSONObject

object EquipoRepository {

    private const val ARCHIVO = "equipos.json"
    private const val TAG = "EquipoRepository"

    fun cargarCatalogo(context: Context): CatalogoEquipos {

        val contenido = context.assets
            .open(ARCHIVO)
            .bufferedReader()
            .use { it.readText() }

        val json = JSONObject(contenido)

        return CatalogoEquipos(
            principales = leerEquipos(
                context,
                json.getJSONArray("principales")
            ),
            extra = leerEquipos(
                context,
                json.getJSONArray("extra")
            ),
            bonus = leerEquipos(
                context,
                json.getJSONArray("bonus")
            )
        )
    }

    private fun leerEquipos(
        context: Context,
        array: JSONArray
    ): List<EquipoCatalogo> {

        return List(array.length()) { index ->

            val equipo = array.getJSONObject(index)

            val nombre = equipo.getString("nombre")
            val logoNombre = equipo.getString("logo")

            val logoId = context.resources.getIdentifier(
                logoNombre,
                "drawable",
                context.packageName
            )

            if (logoId == 0) {
                Log.w(
                    TAG,
                    "Escudo no encontrado: $logoNombre"
                )
            }

            EquipoCatalogo(
                nombre = nombre,
                logo = if (logoId != 0) {
                    logoId
                } else {
                    R.drawable.defaultteam
                }
            )
        }
    }
}
