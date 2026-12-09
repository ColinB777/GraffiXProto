package com.example.graffixproto

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun CanvasControls(
    selectedColor: Color,
    onSelectColor: (Color) -> Unit,
    brushSize: Float,
    onSelectBrushSize: (Float) -> Unit,
    onClearCanvas: () -> Unit,
    modifier: Modifier = Modifier,
    colorPalette: List<Color>,
    onEditColorPalette: (Int, Color) -> Unit,
    scope: CoroutineScope,
    canvasSize: IntSize,
    paths: List<PathData>,
    context: Context,
    density: Density,
) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        ) {
            colorPalette.forEachIndexed { index, color ->
                val isSelected = selectedColor == color
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val scale = if (isSelected) 1.2f else 1f
                            scaleX = scale
                            scaleY = scale
                        }
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = 2.dp,
                            color = if (selectedColor == color) {
                                Color.Black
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Size: ${brushSize.toInt()}px",
                modifier = Modifier.width(80.dp),
            )
            Slider(
                value = brushSize,
                onValueChange = onSelectBrushSize,
                valueRange = 2f..60f,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(brushSize.dp.coerceIn(4.dp, 32.dp))
                    .clip(CircleShape)
                    .background(selectedColor),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {

            Button(
                onClick = onClearCanvas,
            ) {
                Text("Clear Canvas")
            }
            Button(
                onClick = {
                    scope.launch {
                        val bitmap = renderDrawingToBitmap(paths, canvasSize, density)
                        saveDrawingToAppStorage(context, bitmap)
                    }
                }
            ) {
                Text("Post Art")
            }
            Button(
                onClick = {
                    scope.launch {
                        val bitmap = renderDrawingToBitmap(paths, canvasSize, density)
                        val uri = saveBitmapToGallery(context, bitmap)
                        val message = if (uri != null) "Saved to gallery!" else "Save failed"
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                },
            ) {
                Text("Save Art")
            }
        }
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
                Box(Modifier.fillMaxWidth().height(48.dp).background(color, RoundedCornerShape(8.dp)))
                Text("R ${(r * 255).toInt()}"); Slider(value = r, onValueChange = { r = it })
                Text("G ${(g * 255).toInt()}"); Slider(value = g, onValueChange = { g = it })
                Text("B ${(b * 255).toInt()}"); Slider(value = b, onValueChange = { b = it })
            }
        }
    )
}

