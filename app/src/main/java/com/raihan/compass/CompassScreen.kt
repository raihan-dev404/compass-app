@file:OptIn(ExperimentalMaterial3Api::class)

package com.raihan.compass

import android.content.Context
import android.hardware.Sensor
import androidx.compose.runtime.withFrameNanos
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

// ---- Tuning knobs ----
private const val TICK_STEP = 5f        // degrees between ticks
private const val SNAP_IN = 1.5f        // enter "snapped" zone (deg)
private const val SNAP_OUT = 3.5f       // leave zone (deg), avoids double fire
private const val STIFFNESS = 90f       // spring strength
private const val DAMPING = 16f         // spring damping
private const val MIN_TICK_GAP_MS = 35L // limit ticks when spinning fast

private val NAMES_16 = listOf(
    "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE",
    "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW",
)
private val FULL_16 = listOf(
    "North", "North-northeast", "Northeast", "East-northeast",
    "East", "East-southeast", "Southeast", "South-southeast",
    "South", "South-southwest", "Southwest", "West-southwest",
    "West", "West-northwest", "Northwest", "North-northwest",
)

private fun norm(a: Float) = ((a % 360f) + 360f) % 360f

/** Shortest signed distance from [from] to [to] (-180..180). Stops the 359 -> 0 backwards spin. */
private fun shortest(to: Float, from: Float) = (((to - from + 540f) % 360f) + 360f) % 360f - 180f

@Composable
fun CompassScreen(settings: AppSettings, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme

    // target[0] = latest sensor heading (0..360), target[1] = 1 once we got a reading
    val target = remember { FloatArray(2) }
    var hasSensor by remember { mutableStateOf(true) }
    var angle by remember { mutableFloatStateOf(0f) } // smoothed, unwrapped heading

    val feedback = remember { FeedbackManager(context) }
    DisposableEffect(Unit) { onDispose { feedback.release() } }

    // ---- Sensor ----
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensor == null) {
            hasSensor = false
            onDispose { }
        } else {
            val rot = FloatArray(9)
            val remapped = FloatArray(9)
            val ori = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(e: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rot, e.values)
                    // Phone held upright: use the back camera direction instead of the top edge.
                    val m = if (abs(rot[8]) < 0.5f) {
                        SensorManager.remapCoordinateSystem(
                            rot, SensorManager.AXIS_X, SensorManager.AXIS_Z, remapped
                        )
                        remapped
                    } else rot
                    SensorManager.getOrientation(m, ori)
                    target[0] = norm(Math.toDegrees(ori[0].toDouble()).toFloat())
                    target[1] = 1f
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    // ---- Physics + sound/haptics, once per frame ----
    LaunchedEffect(Unit) {
        var velocity = 0f
        var lastFrame = 0L
        var initialized = false
        var lastIdx = -1
        var inSnap = false
        var lastTickMs = 0L

        while (true) {
            withFrameNanos { now ->
                if (lastFrame == 0L) lastFrame = now
                val dt = ((now - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastFrame = now

                if (target[1] == 0f) return@withFrameNanos
                if (!initialized) {
                    angle = target[0] // jump to the first reading, no intro spin
                    initialized = true
                    return@withFrameNanos
                }

                val diff = shortest(target[0], angle)
                if (abs(diff) < 0.02f && abs(velocity) < 0.05f) return@withFrameNanos // settled

                velocity += (STIFFNESS * diff - DAMPING * velocity) * dt
                angle += velocity * dt

                // ---- feedback ----
                val h = norm(angle)
                val sound = !settings.muted
                val haptic = settings.haptics

                val nearest = norm(Math.round(h / 90f) * 90f)
                val dist = abs(shortest(nearest, h))
                if (!inSnap && dist <= SNAP_IN) {
                    inSnap = true
                    lastIdx = floor(h / TICK_STEP).toInt()
                    if (nearest == 0f) feedback.north(sound, haptic) else feedback.accent(sound, haptic)
                } else {
                    if (inSnap && dist > SNAP_OUT) inSnap = false
                    val idx = floor(h / TICK_STEP).toInt()
                    if (lastIdx != -1 && idx != lastIdx) {
                        val ms = SystemClock.uptimeMillis()
                        if (ms - lastTickMs >= MIN_TICK_GAP_MS) {
                            lastTickMs = ms
                            feedback.tick(sound, haptic)
                        }
                    }
                    lastIdx = idx
                }
            }
        }
    }

    val degrees by remember { derivedStateOf { norm(angle).roundToInt() % 360 } }
    val nameIdx by remember { derivedStateOf { (norm(angle) / 22.5f).roundToInt() % 16 } }

    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Compass", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { settings.updateMuted(!settings.muted) }) {
                        Icon(
                            if (settings.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = if (settings.muted) "Unmute" else "Mute",
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            if (!hasSensor) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = scheme.errorContainer,
                        contentColor = scheme.onErrorContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SensorsOff, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "No compass sensor found. Your device needs a magnetometer. " +
                                    "Emulators don't have one, so try a real phone.",
                        )
                    }
                }
            }

            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val side = minOf(maxWidth, maxHeight)
                CompassDial(side = side, heading = { norm(angle) })
            }

            Spacer(Modifier.size(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ReadoutCard(
                    value = "$degrees°",
                    label = "Degrees",
                    container = scheme.primaryContainer,
                    content = scheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                ReadoutCard(
                    value = NAMES_16[nameIdx],
                    label = FULL_16[nameIdx],
                    container = scheme.tertiaryContainer,
                    content = scheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Tonal card with a big number. Tabular figures ("tnum") keep digits from jittering. */
@Composable
private fun ReadoutCard(
    value: String,
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                value,
                maxLines = 1,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
            )
            Text(
                label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            )
        }
    }
}