package com.example.graffixproto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import kotlin.math.roundToInt

@Composable
fun CanvasControls(
    selectedColor: Color,
    onSelectColor: (Color) -> Unit,
    brushSize: Float,
    brushOpacity: Float,
    onSelectBrushSize: (Float) -> Unit,
    onSelectBrushOpacity: (Float) -> Unit,
    modifier: Modifier = Modifier,
    colorPalette: List<Color>,
    onEditColorPalette: (Int, Color) -> Unit,
    onUndoAction: () -> Unit,
    onRedoAction: () -> Unit
) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var showSliderMenu by remember { mutableStateOf(false)}
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(11.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showSliderMenu = !showSliderMenu }) {
                Icon(Icons.Default.MoreHoriz, contentDescription = "Clear Canvas",
                    Modifier.size(35.dp))
            }

            colorPalette.forEachIndexed { index, color ->
                val isSelected = selectedColor == color
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val scale = if (isSelected) 1.2f else 1f
                            scaleX = scale
                            scaleY = scale
                        }
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = 2.dp,
                            color = if (selectedColor == color) {
                                Color.Gray
                            } else {
                                Color.Transparent
                            },
                            shape = CircleShape,
                        )
                        .combinedClickable(
                            onClick = { onSelectColor(color) },
                            onLongClick = { editingIndex = index }
                        ),
                )
            }
        }
        editingIndex?.let { index ->
            ColorPickerDialog(
                initial = colorPalette[index],
                onDismiss = { editingIndex = null },
                onConfirm = { newColor ->
                    onEditColorPalette(index, newColor)
                    editingIndex = null
                }
            )
        }

        if (showSliderMenu) {
            SliderSettings(
                brushSize = brushSize,
                brushOpacity = brushOpacity,
                onSelectBrushSize = onSelectBrushSize,
                onSelectBrushOpacity = onSelectBrushOpacity,
                onUndoAction = onUndoAction,
                onRedoAction = onRedoAction
            )
        }

//            Column(
//                modifier = Modifier.width(80.dp).alignBy { it.measuredHeight },
//                verticalArrangement = Arrangement.Center,
//                horizontalAlignment = Alignment.CenterHorizontally,
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(brushSize.dp.coerceIn(4.dp, 32.dp))
//                        .clip(CircleShape)
//                        .background(selectedColor)
//                        .alpha(brushOpacity)
//                )
//            }
//        }
    }
}

@Composable
fun ColorPickerDialog(initial: Color, onDismiss: () -> Unit, onConfirm: (Color) -> Unit) {
    var r by remember { mutableFloatStateOf(initial.red) }
    var g by remember { mutableFloatStateOf(initial.green) }
    var b by remember { mutableFloatStateOf(initial.blue) }
    val color = Color(r, g, b)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onConfirm(color) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Pick a color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(color, RoundedCornerShape(8.dp)))
                Text("R ${(r * 255).toInt()}"); Slider(value = r, onValueChange = { r = it })
                Text("G ${(g * 255).toInt()}"); Slider(value = g, onValueChange = { g = it })
                Text("B ${(b * 255).toInt()}"); Slider(value = b, onValueChange = { b = it })
            }
        }
    )
}

@Composable
fun SliderSettings(
    brushSize: Float,
    brushOpacity: Float,
    onSelectBrushSize: (Float) -> Unit,
    onSelectBrushOpacity: (Float) -> Unit,
    onUndoAction: () -> Unit,
    onRedoAction: () -> Unit
) {
    Row {
        Column {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(Icons.Default.LineWeight, contentDescription = "Brush Size",
                    Modifier.size(30.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(12.dp))
                Slider(
                    value = brushSize,
                    onValueChange = onSelectBrushSize,
                    valueRange = 2f..60f,
                    modifier = Modifier
                        .weight(1f)
                        .width(170.dp)
                        .height(20.dp),
                )
                Box( modifier = Modifier
                    .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center) {
                    Text(
                        text = "${brushSize.toInt()}px",
                        modifier = Modifier.width(47.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(Icons.Default.WaterDrop, contentDescription = "Brush Opacity",
                    Modifier.size(30.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(12.dp))
                Slider(
                    value = brushOpacity,
                    onValueChange = onSelectBrushOpacity,
                    valueRange = 0.05f..1f,
                    modifier = Modifier
                        .weight(1f)
                        .width(170.dp)
                        .height(20.dp),
                )
                Box( modifier = Modifier
                    .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center) {
                    Text(
                        text = "${(brushOpacity * 100).toInt()}%",
                        modifier = Modifier.width(45.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            Row(
            ) {
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(onClick = { onUndoAction() }) {
                    Icon(
                        Icons.Default.Undo,
                        contentDescription = "Undo Action"
                    )
                }
                IconButton(onClick = { onRedoAction() }) {
                    Icon(Icons.Default.Redo, contentDescription = "Redo Action")
                }
            }
        }
    }
}

