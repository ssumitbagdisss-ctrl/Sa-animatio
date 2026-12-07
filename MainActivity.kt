package com.sa.animationstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class StrokeData(val points: List<Offset>, val color: Color, val width: Float)
data class AnimationFrame(val strokes: List<StrokeData> = emptyList())

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SAAnimationApp() }
    }
}

@Composable
fun SAAnimationApp() {
    var frames by remember { mutableStateOf(listOf(AnimationFrame())) }
    var selectedFrame by remember { mutableIntStateOf(0) }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var brushWidth by remember { mutableFloatStateOf(8f) }
    var playing by remember { mutableStateOf(false) }
    var playbackFrame by remember { mutableIntStateOf(0) }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedStudio by remember { mutableStateOf("2D Drawing") }
    var aiPrompt by remember { mutableStateOf("") }

    LaunchedEffect(playing, frames.size) {
        while (playing && frames.isNotEmpty()) {
            playbackFrame = (playbackFrame + 1) % frames.size
            delay(180)
        }
    }

    val shownFrame = if (playing) playbackFrame.coerceIn(frames.indices) else selectedFrame
    val strokesToShow = frames.getOrNull(shownFrame)?.strokes.orEmpty()

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF5B4BDB))) {
        Column(
            modifier = Modifier.fillMaxSize().background(Color(0xFFF5F4FA)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("SA animation", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color(0xFF29234F))
                    Text("Animation Studio", fontSize = 13.sp, color = Color.Gray)
                }
                Text("2D", color = Color(0xFF5B4BDB), fontWeight = FontWeight.Bold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolButton("＋ Frame") {
                    val copy = frames[selectedFrame].copy(strokes = frames[selectedFrame].strokes.toList())
                    frames = frames.toMutableList().apply { add(selectedFrame + 1, copy) }
                    selectedFrame++
                    currentPoints = emptyList()
                    playing = false
                }
                ToolButton("Duplicate") {
                    val copy = frames[selectedFrame].copy(strokes = frames[selectedFrame].strokes.toList())
                    frames = frames.toMutableList().apply { add(selectedFrame + 1, copy) }
                    selectedFrame++
                }
                ToolButton(if (playing) "Stop" else "▶ Play") {
                    if (!playing) playbackFrame = selectedFrame
                    playing = !playing
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("2D Drawing", "AI Cartoon", "3D Studio").forEach { mode ->
                    FilterChip(
                        selected = selectedStudio == mode,
                        onClick = { selectedStudio = mode; playing = false },
                        label = { Text(mode, fontSize = 11.sp) }
                    )
                }
            }
            if (selectedStudio == "AI Cartoon") {
                OutlinedTextField(
                    value = aiPrompt,
                    onValueChange = { aiPrompt = it },
                    label = { Text("Cartoon idea लिखें") },
                    placeholder = { Text("जैसे: जंगल में घूमता प्यारा रोबोट") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text(
                    "AI image generation के लिए आगे सुरक्षित AI service/API जोड़नी होगी। यह स्क्रीन अभी prompt तैयार करती है; अभी image generate नहीं करती।",
                    fontSize = 11.sp, color = Color.Gray
                )
            } else if (selectedStudio == "3D Studio") {
                Box(
                    Modifier.fillMaxWidth().height(118.dp)
                        .background(Color(0xFFEAE8F5), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("3D Studio", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF393451))
                        Text("3D model import, camera और animation tools अगला चरण हैं", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
            Box(
                Modifier.weight(1f).fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .border(1.dp, Color(0xFFE2DFF0), RoundedCornerShape(18.dp))
                    .padding(5.dp)
            ) {
                Canvas(
                    Modifier.fillMaxSize().pointerInput(selectedFrame, playing, selectedColor, brushWidth) {
                        if (!playing) {
                            detectDragGestures(
                                onDragStart = { offset -> currentPoints = listOf(offset) },
                                onDrag = { change, _ ->
                                    currentPoints = currentPoints + change.position
                                    change.consume()
                                },
                                onDragEnd = {
                                    if (currentPoints.size > 1) {
                                        val stroke = StrokeData(currentPoints, selectedColor, brushWidth)
                                        frames = frames.toMutableList().apply {
                                            this[selectedFrame] = this[selectedFrame].copy(strokes = this[selectedFrame].strokes + stroke)
                                        }
                                    }
                                    currentPoints = emptyList()
                                }
                            )
                        }
                    }
                ) {
                    fun drawStroke(stroke: StrokeData) {
                        if (stroke.points.size < 2) return
                        val path = Path().apply {
                            moveTo(stroke.points.first().x, stroke.points.first().y)
                            stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, stroke.color, style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = stroke.width, cap = androidx.compose.ui.graphics.StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                        ))
                    }
                    strokesToShow.forEach(::drawStroke)
                    if (!playing && currentPoints.size > 1) {
                        drawStroke(StrokeData(currentPoints, selectedColor, brushWidth))
                    }
                }
                if (strokesToShow.isEmpty() && currentPoints.isEmpty()) {
                    Text("यहाँ अपनी drawing बनाएँ", color = Color.LightGray, modifier = Modifier.align(Alignment.Center))
                }
            }

            Text("Brush colour", fontWeight = FontWeight.SemiBold, color = Color(0xFF393451))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Color.Black, Color.Red, Color(0xFF1976D2), Color(0xFF2E9D50), Color(0xFFFF9800), Color(0xFF9C27B0)).forEach { c ->
                    Button(onClick = { selectedColor = c }, contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c), modifier = Modifier.size(34.dp)) {}
                }
                Spacer(Modifier.weight(1f))
                Text("Size", modifier = Modifier.align(Alignment.CenterVertically))
                Slider(value = brushWidth, onValueChange = { brushWidth = it }, valueRange = 3f..20f, modifier = Modifier.width(110.dp))
            }

            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Frames  •  ${frames.size}", fontWeight = FontWeight.SemiBold)
                Text("Frame ${selectedFrame + 1}", color = Color.Gray, fontSize = 12.sp)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                frames.forEachIndexed { index, frame ->
                    OutlinedButton(
                        onClick = { selectedFrame = index; playing = false; currentPoints = emptyList() },
                        border = androidx.compose.foundation.BorderStroke(2.dp, if (selectedFrame == index) Color(0xFF5B4BDB) else Color.LightGray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) { Text("${index + 1}") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    frames = frames.toMutableList().apply { this[selectedFrame] = AnimationFrame() }
                }, modifier = Modifier.weight(1f)) { Text("Clear frame") }
                OutlinedButton(onClick = {
                    if (frames.size > 1) {
                        frames = frames.toMutableList().apply { removeAt(selectedFrame) }
                        selectedFrame = selectedFrame.coerceAtMost(frames.lastIndex)
                    } else {
                        frames = listOf(AnimationFrame())
                        selectedFrame = 0
                    }
                }, modifier = Modifier.weight(1f)) { Text("Delete frame") }
            }
            Text("अभी शुरुआती 2D drawing और frame animation tools शामिल हैं।", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ToolButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.height(42.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
        Text(label, fontSize = 12.sp)
    }
}
