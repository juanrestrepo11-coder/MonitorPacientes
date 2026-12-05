package com.utp.monitorpacientes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utp.monitorpacientes.data.remote.ReporteRepository
import com.utp.monitorpacientes.model.Reporte
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Estados de la pantalla de red. */
sealed interface ReporteUiState {
    data object Cargando : ReporteUiState
    data class Exito(val reportes: List<Reporte>) : ReporteUiState
    data class Error(val mensaje: String) : ReporteUiState
}

/** Estado del envío (POST), independiente de la lista. */
sealed interface EnvioState {
    data object Inactivo : EnvioState
    data object Enviando : EnvioState
    data class Enviado(val reporte: Reporte) : EnvioState
    data class Fallido(val mensaje: String) : EnvioState
}

class ReporteViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReporteUiState>(ReporteUiState.Cargando)
    val uiState: StateFlow<ReporteUiState> = _uiState.asStateFlow()

    private val _envio = MutableStateFlow<EnvioState>(EnvioState.Inactivo)
    val envio: StateFlow<EnvioState> = _envio.asStateFlow()

    init {
        cargarReportes()
    }

    /** GET /posts */
    fun cargarReportes() {
        viewModelScope.launch {
            _uiState.value = ReporteUiState.Cargando
            _uiState.value = try {
                ReporteUiState.Exito(repository.obtenerReportes())
            } catch (e: IOException) {
                ReporteUiState.Error("Sin conexión a internet. Revisa tu red e intenta de nuevo.")
            } catch (e: HttpException) {
                ReporteUiState.Error("Error del servidor (HTTP ${e.code()})")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ReporteUiState.Error("Error inesperado: ${e.localizedMessage}")
            }
        }
    }

    /** POST /posts */
    fun publicarReporte(titulo: String, cuerpo: String) {
        if (titulo.isBlank() || cuerpo.isBlank()) {
            _envio.value = EnvioState.Fallido("Título y contenido son obligatorios")
            return
        }
        viewModelScope.launch {
            _envio.value = EnvioState.Enviando
            try {
                val creado = repository.crearReporte(
                    Reporte(userId = 1, title = titulo.trim(), body = cuerpo.trim())
                )
                _envio.value = EnvioState.Enviado(creado)
                // JSONPlaceholder no guarda de verdad el POST: se agrega a la lista
                // local para ver el resultado (el servidor responde con id = 101).
                val actual = _uiState.value
                if (actual is ReporteUiState.Exito) {
                    _uiState.value = ReporteUiState.Exito(listOf(creado) + actual.reportes)
                }
            } catch (e: IOException) {
                _envio.value = EnvioState.Fallido("Sin conexión: no se pudo publicar")
            } catch (e: HttpException) {
                _envio.value = EnvioState.Fallido("Error del servidor (HTTP ${e.code()})")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _envio.value = EnvioState.Fallido("Error inesperado: ${e.localizedMessage}")
            }
        }
    }

    fun envioMostrado() {
        _envio.value = EnvioState.Inactivo
    }
}
