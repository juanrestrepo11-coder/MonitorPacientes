package com.utp.monitorpacientes.view

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utp.monitorpacientes.model.LecturaAcelerometro
import com.utp.monitorpacientes.viewmodel.SensorUiState
import com.utp.monitorpacientes.viewmodel.SensorViewModel
import java.util.Locale
import kotlin.math.abs

private const val TAG = "MonitoreoScreen"
private val ColorX = Color(0xFFE53935)
private val ColorY = Color(0xFF43A047)
private val ColorZ = Color(0xFF1E88E5)

/**
 * Pestaña 1: lee el acelerómetro con SensorManager.
 *
 * El DisposableEffect registra el listener al entrar a la pestaña y lo libera
 * en onDispose al cambiar de pestaña. Además observa el ciclo de vida: al
 * minimizar la app (ON_PAUSE) suelta el sensor y al volver (ON_RESUME) lo
 * registra de nuevo, para no gastar batería en segundo plano.
 */
@Composable
fun MonitoreoScreen(viewModel: SensorViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val acelerometro = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    DisposableEffect(lifecycleOwner, acelerometro) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                viewModel.onNuevaLectura(
                    event.values[0], event.values[1], event.values[2], event.timestamp
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun registrar() {
            if (acelerometro != null) {
                sensorManager.registerListener(listener, acelerometro, SensorManager.SENSOR_DELAY_UI)
                viewModel.setEscuchando(true)
                Log.d(TAG, "Acelerómetro REGISTRADO")
            }
        }

        fun liberar() {
            sensorManager.unregisterListener(listener)
            viewModel.setEscuchando(false)
            Log.d(TAG, "Acelerómetro LIBERADO")
        }

        viewModel.setSensorDisponible(acelerometro != null)

        // Minimizar / volver a la app
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> registrar()
                Lifecycle.Event.ON_PAUSE -> liberar()
                else -> Unit
            }
        }
        // addObserver "pone al día" al observador: si la app ya está visible
        // recibe ON_RESUME de inmediato, así que el sensor se registra al entrar.
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            // Al cambiar de pestaña: liberar el sensor y quitar el observador
            lifecycleOwner.lifecycle.removeObserver(observer)
            liberar()
        }
    }

    MonitoreoContenido(state = state, onLimpiar = viewModel::limpiarHistorial)
}

@Composable
private fun MonitoreoContenido(state: SensorUiState, onLimpiar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Monitoreo físico", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Acelerómetro del dispositivo (m/s²). Mueve o inclina el teléfono.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        EstadoSensor(state)

        if (!state.sensorDisponible) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    "Este dispositivo no tiene acelerómetro.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        } else {
            DatosSensor(state, onLimpiar)
        }
    }
}

@Composable
private fun DatosSensor(state: SensorUiState, onLimpiar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TarjetaEje("Eje X", state.actual.x, ColorX)
        TarjetaEje("Eje Y", state.actual.y, ColorY)
        TarjetaEje("Eje Z", state.actual.z, ColorZ)

        Card(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // El estado va debajo del número para que no se parta en dos líneas
                Column {
                    Text("Magnitud |a|", style = MaterialTheme.typography.labelLarge)
                    Text(
                        formato(state.actual.magnitud) + " m/s²",
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                    Text(
                        if (abs(state.actual.magnitud - SensorManager.GRAVITY_EARTH) < 1.0f) "En reposo" else "En movimiento",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Señal en tiempo real", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Leyenda("X", ColorX); Leyenda("Y", ColorY); Leyenda("Z", ColorZ)
                }
                Spacer(Modifier.height(8.dp))
                GraficaHistorial(state.historial)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Muestras: ${state.muestras}", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = onLimpiar) { Text("Limpiar") }
                }
            }
        }
    }
}

@Composable
private fun EstadoSensor(state: SensorUiState) {
    val activo = state.escuchando
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(12.dp),
            shape = CircleShape,
            color = if (activo) Color(0xFF43A047) else Color.Gray
        ) {}
        Spacer(Modifier.width(8.dp))
        Text(
            if (activo) "Sensor activo (escuchando)" else "Sensor liberado",
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun TarjetaEje(nombre: String, valor: Float, color: Color) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(nombre, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
                Text(
                    formato(valor) + " m/s²",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(Modifier.height(8.dp))
            // Barra: 0 m/s² en el centro, ±2g en los extremos
            val rango = 2 * SensorManager.GRAVITY_EARTH
            LinearProgressIndicator(
                progress = { ((valor + rango) / (2 * rango)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = color,
                trackColor = color.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun Leyenda(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(10.dp), shape = CircleShape, color = color) {}
        Spacer(Modifier.width(4.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun GraficaHistorial(historial: List<LecturaAcelerometro>) {
    val ejeColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val rango = 2 * SensorManager.GRAVITY_EARTH
        val centroY = size.height / 2
        // Línea de 0 m/s²
        drawLine(ejeColor, Offset(0f, centroY), Offset(size.width, centroY), strokeWidth = 2f)
        if (historial.size < 2) return@Canvas

        val paso = size.width / (SensorViewModel.MAX_HISTORIAL - 1)
        fun yPx(v: Float) = centroY - (v / rango).coerceIn(-1f, 1f) * centroY

        listOf<Pair<(LecturaAcelerometro) -> Float, Color>>(
            Pair({ l: LecturaAcelerometro -> l.x }, ColorX),
            Pair({ l: LecturaAcelerometro -> l.y }, ColorY),
            Pair({ l: LecturaAcelerometro -> l.z }, ColorZ)
        ).forEach { (selector, color) ->
            val path = Path()
            historial.forEachIndexed { i, l ->
                val px = i * paso
                val py = yPx(selector(l))
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(path, color, style = Stroke(width = 4f))
        }
    }
}

private fun formato(v: Float) = String.format(Locale.US, "%+.2f", v)
