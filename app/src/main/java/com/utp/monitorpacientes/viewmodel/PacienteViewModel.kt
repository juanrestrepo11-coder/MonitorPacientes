package com.utp.monitorpacientes.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utp.monitorpacientes.data.local.AppDatabase
import com.utp.monitorpacientes.data.local.PacienteEntity
import com.utp.monitorpacientes.data.local.PacienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Campos del formulario (se conservan al cambiar de pestaña). */
data class FormularioPaciente(
    val nombre: String = "",
    val edad: String = "",
    val documento: String = "",
    val telefono: String = "",
    val diagnostico: String = "",
    val error: String? = null
)

class PacienteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        PacienteRepository(AppDatabase.getInstance(application).pacienteDao())

    /** Lista persistente expuesta como StateFlow (Flow de Room -> stateIn). */
    val pacientes: StateFlow<List<PacienteEntity>> = repository.pacientes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _formulario = MutableStateFlow(FormularioPaciente())
    val formulario: StateFlow<FormularioPaciente> = _formulario.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun onNombre(v: String) = _formulario.update { it.copy(nombre = v, error = null) }
    fun onEdad(v: String) = _formulario.update { it.copy(edad = v.filter(Char::isDigit).take(3), error = null) }
    fun onDocumento(v: String) = _formulario.update { it.copy(documento = v.filter(Char::isLetterOrDigit).take(15), error = null) }
    fun onTelefono(v: String) = _formulario.update { it.copy(telefono = v.filter(Char::isDigit).take(10), error = null) }
    fun onDiagnostico(v: String) = _formulario.update { it.copy(diagnostico = v, error = null) }

    fun guardar() {
        val f = _formulario.value
        val edad = f.edad.toIntOrNull()
        val error = when {
            f.nombre.isBlank() -> "El nombre es obligatorio"
            edad == null || edad !in 0..120 -> "Edad inválida (0 a 120)"
            f.documento.length < 5 -> "Documento inválido (mínimo 5 caracteres)"
            else -> null
        }
        if (error != null) {
            _formulario.update { it.copy(error = error) }
            return
        }

        viewModelScope.launch {
            try {
                repository.insertar(
                    PacienteEntity(
                        nombre = f.nombre.trim(),
                        edad = edad!!,
                        documento = f.documento.trim(),
                        telefono = f.telefono.trim(),
                        diagnostico = f.diagnostico.trim()
                    )
                )
                _formulario.value = FormularioPaciente()
                _mensaje.value = "Paciente registrado"
            } catch (e: SQLiteConstraintException) {
                _formulario.update { it.copy(error = "Ya existe un paciente con ese documento") }
            }
        }
    }

    fun eliminar(paciente: PacienteEntity) {
        viewModelScope.launch {
            repository.eliminar(paciente)
            _mensaje.value = "Paciente ${paciente.nombre} eliminado"
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}
