package com.utp.monitorpacientes.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PacienteDao {

    /** Inserta un paciente. Lanza excepción si el documento ya existe. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(paciente: PacienteEntity): Long

    /** Consulta reactiva: el Flow emite de nuevo cada vez que cambia la tabla. */
    @Query("SELECT * FROM pacientes ORDER BY fechaRegistro DESC")
    fun obtenerTodos(): Flow<List<PacienteEntity>>

    @Delete
    suspend fun eliminar(paciente: PacienteEntity)
}
