package com.utp.monitorpacientes.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Tabla "pacientes" en SQLite. El documento es único. */
@Entity(
    tableName = "pacientes",
    indices = [Index(value = ["documento"], unique = true)]
)
data class PacienteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val edad: Int,
    val documento: String,
    val telefono: String,
    val diagnostico: String,
    val fechaRegistro: Long = System.currentTimeMillis()
)
