package com.utp.monitorpacientes.model

/**
 * Reporte remoto. Mapea el recurso /posts de JSONPlaceholder:
 * { "userId": 1, "id": 1, "title": "...", "body": "..." }
 */
data class Reporte(
    val userId: Int,
    val id: Int? = null,
    val title: String,
    val body: String
)
