package com.utp.monitorpacientes.data.remote

import com.utp.monitorpacientes.model.Reporte
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Endpoints de JSONPlaceholder usados como "servidor de reportes". */
interface ApiService {

    @GET("posts")
    suspend fun obtenerReportes(): List<Reporte>

    @POST("posts")
    suspend fun crearReporte(@Body reporte: Reporte): Reporte
}
