package com.utp.monitorpacientes.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.ui.graphics.vector.ImageVector

/** Las 3 pestañas de la NavigationBar con su ruta e íconos. */
sealed class Pantalla(
    val ruta: String,
    val titulo: String,
    val iconoSeleccionado: ImageVector,
    val icono: ImageVector
) {
    data object Monitoreo : Pantalla("monitoreo", "Monitoreo", Icons.Filled.Sensors, Icons.Outlined.Sensors)
    data object Pacientes : Pantalla("pacientes", "Pacientes", Icons.Filled.People, Icons.Outlined.People)
    data object Reportes : Pantalla("reportes", "Reportes", Icons.Filled.Cloud, Icons.Outlined.Cloud)

    companion object {
        val pestañas: List<Pantalla> by lazy { listOf(Monitoreo, Pacientes, Reportes) }
    }
}
