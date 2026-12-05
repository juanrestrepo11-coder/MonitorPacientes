package com.utp.monitorpacientes.view.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Teal = Color(0xFF00897B)
private val TealOscuro = Color(0xFF4DB6AC)
private val Naranja = Color(0xFFF57C00)

private val ColoresClaros = lightColorScheme(
    primary = Teal,
    secondary = Naranja,
    tertiary = Color(0xFF5C6BC0)
)

private val ColoresOscuros = darkColorScheme(
    primary = TealOscuro,
    secondary = Color(0xFFFFB74D),
    tertiary = Color(0xFF9FA8DA)
)

@Composable
fun MonitorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // En Android 12+ usa los colores dinámicos del fondo de pantalla
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> ColoresOscuros
        else -> ColoresClaros
    }
    MaterialTheme(colorScheme = colors, content = content)
}
