package com.utp.monitorpacientes.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utp.monitorpacientes.model.Reporte
import com.utp.monitorpacientes.viewmodel.EnvioState
import com.utp.monitorpacientes.viewmodel.ReporteUiState
import com.utp.monitorpacientes.viewmodel.ReporteViewModel

/** Pestaña 3: GET y POST con Retrofit. La UI cambia según ReporteUiState. */
@Composable
fun ReportesScreen(viewModel: ReporteViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val envio by viewModel.envio.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var titulo by rememberSaveable { mutableStateOf("") }
    var cuerpo by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(envio) {
        when (val e = envio) {
            is EnvioState.Enviado -> {
                titulo = ""; cuerpo = ""; mostrarFormulario = false
                snackbar.showSnackbar("Reporte publicado (POST 201) con id ${e.reporte.id}")
                viewModel.envioMostrado()
            }
            is EnvioState.Fallido -> {
                snackbar.showSnackbar(e.mensaje)
                viewModel.envioMostrado()
            }
            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Reportes en red", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "API REST: jsonplaceholder.typicode.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { mostrarFormulario = !mostrarFormulario }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Nuevo reporte")
                }
                IconButton(onClick = viewModel::cargarReportes) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Recargar")
                }
            }

            AnimatedVisibility(visible = mostrarFormulario) {
                FormularioReporte(
                    titulo = titulo,
                    cuerpo = cuerpo,
                    enviando = envio is EnvioState.Enviando,
                    onTitulo = { titulo = it },
                    onCuerpo = { cuerpo = it },
                    onEnviar = { viewModel.publicarReporte(titulo, cuerpo) }
                )
            }

            Box(Modifier.fillMaxSize()) {
                when (val s = uiState) {
                    is ReporteUiState.Cargando -> EstadoCargando()
                    is ReporteUiState.Error -> EstadoError(s.mensaje, onReintentar = viewModel::cargarReportes)
                    is ReporteUiState.Exito -> ListaReportes(s.reportes)
                }
            }
        }
    }
}

@Composable
private fun FormularioReporte(
    titulo: String,
    cuerpo: String,
    enviando: Boolean,
    onTitulo: (String) -> Unit,
    onCuerpo: (String) -> Unit,
    onEnviar: () -> Unit
) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Publicar nuevo reporte (POST)", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = titulo, onValueChange = onTitulo,
                label = { Text("Título") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = cuerpo, onValueChange = onCuerpo,
                label = { Text("Contenido del reporte") }, minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onEnviar, enabled = !enviando, modifier = Modifier.fillMaxWidth()) {
                if (enviando) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Enviando…")
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Publicar")
                }
            }
        }
    }
}

@Composable
private fun EstadoCargando() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text("⏳ Cargando reportes…")
    }
}

@Composable
private fun EstadoError(mensaje: String, onReintentar: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Filled.CloudOff, contentDescription = null,
            modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(12.dp))
        Text("❌ $mensaje", textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
private fun ListaReportes(reportes: List<Reporte>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "✅ ${reportes.size} reportes recibidos (GET /posts)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        // Sin key: JSONPlaceholder responde siempre id = 101 a los POST (se repetiría)
        items(reportes) { r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssistChip(onClick = {}, label = { Text("#${r.id ?: "-"}") })
                        Spacer(Modifier.width(8.dp))
                        Text(
                            r.title.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        r.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
