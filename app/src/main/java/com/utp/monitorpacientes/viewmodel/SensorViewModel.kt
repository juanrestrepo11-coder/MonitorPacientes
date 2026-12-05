package com.utp.monitorpacientes.viewmodel

import androidx.lifecycle.ViewModel
import com.utp.monitorpacientes.model.LecturaAcelerometro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Estado de la pestaña de monitoreo. */
data class SensorUiState(
    val actual: LecturaAcelerometro = LecturaAcelerometro(),
    val historial: List<LecturaAcelerometro> = emptyList(),
    val escuchando: Boolean = false,
    val sensorDisponible: Boolean = true,
    val muestras: Long = 0
)

/**
 * Guarda las lecturas del acelerómetro. La vista registra/libera el listener
 * (DisposableEffect) y solo le entrega los datos a este ViewModel.
 */
class SensorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SensorUiState())
    val uiState: StateFlow<SensorUiState> = _uiState.asStateFlow()

    fun onNuevaLectura(x: Float, y: Float, z: Float, timestamp: Long) {
        val lectura = LecturaAcelerometro(x, y, z, timestamp)
        _uiState.update {
            it.copy(
                actual = lectura,
                historial = (it.historial + lectura).takeLast(MAX_HISTORIAL),
                muestras = it.muestras + 1
            )
        }
    }

    fun setEscuchando(activo: Boolean) = _uiState.update { it.copy(escuchando = activo) }

    fun setSensorDisponible(disponible: Boolean) =
        _uiState.update { it.copy(sensorDisponible = disponible) }

    fun limpiarHistorial() = _uiState.update { it.copy(historial = emptyList(), muestras = 0) }

    companion object {
        const val MAX_HISTORIAL = 120
    }
}
