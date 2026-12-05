package com.utp.monitorpacientes.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utp.monitorpacientes.data.local.PacienteEntity
import com.utp.monitorpacientes.viewmodel.FormularioPaciente
import com.utp.monitorpacientes.viewmodel.PacienteViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Pestaña 2: formulario + lista de pacientes guardados en SQLite (Room). */
@Composable
fun PacientesScreen(viewModel: PacienteViewModel) {
    val pacientes by viewModel.pacientes.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<PacienteEntity?>(null) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Gestión de pacientes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            item {
                Formulario(
                    f = formulario,
                    onNombre = viewModel::onNombre,
                    onEdad = viewModel::onEdad,
                    onDocumento = viewModel::onDocumento,
                    onTelefono = viewModel::onTelefono,
                    onDiagnostico = viewModel::onDiagnostico,
                    onGuardar = viewModel::guardar
                )
            }
            item {
                Text(
                    "Pacientes registrados (${pacientes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (pacientes.isEmpty()) {
                item {
                    Text(
                        "Aún no hay pacientes. Registra el primero con el formulario.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(pacientes, key = { it.id }) { paciente ->
                PacienteItem(paciente, onEliminar = { porEliminar = paciente })
            }
        }
    }

    porEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar paciente") },
            text = { Text("¿Eliminar a ${p.nombre} (doc. ${p.documento})? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(p)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun Formulario(
    f: FormularioPaciente,
    onNombre: (String) -> Unit,
    onEdad: (String) -> Unit,
    onDocumento: (String) -> Unit,
    onTelefono: (String) -> Unit,
    onDiagnostico: (String) -> Unit,
    onGuardar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Nuevo paciente", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = f.nombre, onValueChange = onNombre,
                label = { Text("Nombre completo *") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = f.edad, onValueChange = onEdad,
                    label = { Text("Edad *") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = f.documento, onValueChange = onDocumento,
                    label = { Text("Documento *") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(2f)
                )
            }
            OutlinedTextField(
                value = f.telefono, onValueChange = onTelefono,
                label = { Text("Teléfono") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = f.diagnostico, onValueChange = onDiagnostico,
                label = { Text("Diagnóstico / observaciones") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            f.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onGuardar, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar paciente")
            }
        }
    }
}

@Composable
private fun PacienteItem(p: PacienteEntity, onEliminar: () -> Unit) {
    val fecha = remember(p.fechaRegistro) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(p.fechaRegistro))
    }
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        p.nombre.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Doc. ${p.documento} · ${p.edad} años", style = MaterialTheme.typography.bodyMedium)
                if (p.telefono.isNotBlank()) {
                    Text("Tel. ${p.telefono}", style = MaterialTheme.typography.bodySmall)
                }
                if (p.diagnostico.isNotBlank()) {
                    Text(p.diagnostico, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Registrado: $fecha", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
