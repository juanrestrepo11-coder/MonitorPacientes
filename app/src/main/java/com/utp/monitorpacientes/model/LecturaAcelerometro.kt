package com.utp.monitorpacientes.model

import kotlin.math.sqrt

/** Una muestra del acelerómetro en m/s² (incluye la gravedad). */
data class LecturaAcelerometro(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val timestamp: Long = 0L
) {
    /** Magnitud del vector: en reposo ≈ 9.81 m/s². */
    val magnitud: Float get() = sqrt(x * x + y * y + z * z)
}
