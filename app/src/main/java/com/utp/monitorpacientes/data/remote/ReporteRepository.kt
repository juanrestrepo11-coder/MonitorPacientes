package com.utp.monitorpacientes.data.remote

import com.utp.monitorpacientes.model.Reporte
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReporteRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun obtenerReportes(): List<Reporte> = withContext(Dispatchers.IO) {
        api.obtenerReportes()
    }

    suspend fun crearReporte(reporte: Reporte): Reporte = withContext(Dispatchers.IO) {
        api.crearReporte(reporte)
    }
}
