package com.utp.monitorpacientes.data.local

import kotlinx.coroutines.flow.Flow

/** Única puerta de entrada del ViewModel a los datos locales. */
class PacienteRepository(private val dao: PacienteDao) {

    val pacientes: Flow<List<PacienteEntity>> = dao.obtenerTodos()

    suspend fun insertar(paciente: PacienteEntity) = dao.insertar(paciente)

    suspend fun eliminar(paciente: PacienteEntity) = dao.eliminar(paciente)
}
