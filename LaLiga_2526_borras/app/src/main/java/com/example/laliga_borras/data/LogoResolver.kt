package com.example.laliga_borras.data

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.laliga_borras.R
import java.util.concurrent.ConcurrentHashMap

object LogoResolver {

    private const val TAG = "LogoResolver"

    private val cache = ConcurrentHashMap<String, Int>()

    @DrawableRes
    @SuppressLint("DiscouragedApi")
    fun resolver(
        context: Context,
        nombre: String
    ): Int {

        return cache.getOrPut(nombre) {

            val id = context.resources.getIdentifier(
                nombre,
                "drawable",
                context.packageName
            )

            if (id != 0) {
                id
            } else {
                Log.w(TAG, "Escudo no encontrado: $nombre")
                R.drawable.defaultteam
            }
        }
    }
}

@Composable
@DrawableRes
fun logoResource(nombre: String): Int {
    return LogoResolver.resolver(
        LocalContext.current,
        nombre
    )
}