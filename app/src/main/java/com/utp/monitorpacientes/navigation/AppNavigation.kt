package com.utp.monitorpacientes.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.utp.monitorpacientes.view.MonitoreoScreen
import com.utp.monitorpacientes.view.PacientesScreen
import com.utp.monitorpacientes.view.ReportesScreen
import com.utp.monitorpacientes.viewmodel.PacienteViewModel
import com.utp.monitorpacientes.viewmodel.ReporteViewModel
import com.utp.monitorpacientes.viewmodel.SensorViewModel

/**
 * Scaffold principal con NavigationBar (Material 3) y NavHost.
 *
 * Para no perder estado al alternar pestañas:
 *  - Los ViewModels se crean aquí, fuera del NavHost, así quedan ligados a la
 *    Activity y sobreviven a los cambios de pestaña (y a la rotación).
 *  - La navegación usa saveState / restoreState / launchSingleTop, que guarda
 *    el estado (scroll, rememberSaveable) de cada pestaña.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val sensorViewModel: SensorViewModel = viewModel()
    val pacienteViewModel: PacienteViewModel = viewModel()
    val reporteViewModel: ReporteViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val destinoActual = backStackEntry?.destination

                Pantalla.pestanas.forEach { pantalla ->
                    val seleccionada = destinoActual?.hierarchy?.any { it.route == pantalla.ruta } == true
                    NavigationBarItem(
                        selected = seleccionada,
                        onClick = {
                            navController.navigate(pantalla.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                if (seleccionada) pantalla.iconoSeleccionado else pantalla.icono,
                                contentDescription = pantalla.titulo
                            )
                        },
                        label = { Text(pantalla.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Pantalla.Monitoreo.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Pantalla.Monitoreo.ruta) { MonitoreoScreen(sensorViewModel) }
            composable(Pantalla.Pacientes.ruta) { PacientesScreen(pacienteViewModel) }
            composable(Pantalla.Reportes.ruta) { ReportesScreen(reporteViewModel) }
        }
    }
}
