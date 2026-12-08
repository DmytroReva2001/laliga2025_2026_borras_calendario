package com.example.laliga_25_26_borras.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.laliga_25_26_borras.R

@Composable
fun LigaTheme(
    content: @Composable () -> Unit
) {

    val colors = darkColorScheme(

        primary = colorResource(R.color.app_primary),
        onPrimary = colorResource(R.color.app_text_primary),

        secondary = colorResource(R.color.app_secondary),
        onSecondary = colorResource(R.color.app_text_primary),

        tertiary = colorResource(R.color.app_accent),

        background = colorResource(R.color.app_background),
        onBackground = colorResource(R.color.app_text_primary),

        surface = colorResource(R.color.app_surface),
        onSurface = colorResource(R.color.app_text_primary),

        surfaceVariant = colorResource(R.color.app_secondary),
        onSurfaceVariant = colorResource(R.color.app_text_secondary),

        outline = colorResource(R.color.app_border),

        error = colorResource(R.color.app_error),
        onError = colorResource(R.color.app_text_primary)
    )

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}