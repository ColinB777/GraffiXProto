package com.example.graffixproto

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingCanvasScreen(
    canvasName: String = "New Canvas",
    viewModel: DrawingViewModel = viewModel(),
    onBack: () -> Unit,
    onSave: (List<PathData>, IntSize, Density, Context) -> Unit
) {
    val state by viewModel.state.collectAsState()
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val context = LocalContext.current
    var showClearCanvasAlert by remember { mutableStateOf(false)}

    // Automatically clear canvas state whenever leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            viewModel.onAction(DrawingAction.OnClearCanvasClick)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(canvasName) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.onAction(DrawingAction.OnClearCanvasClick)
                            onBack()
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showClearCanvasAlert = !showClearCanvasAlert }) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear Canvas")
                    }
                    if (showClearCanvasAlert) {
                        ClearCanvasAlert(onDismiss = { showClearCanvasAlert = !showClearCanvasAlert},
                            onConfirmation = {viewModel.onAction(DrawingAction.OnClearCanvasClick)
                                showClearCanvasAlert = !showClearCanvasAlert},
                            dialogTitle = "Clear Canvas?",
                            dialogText = "You will lose your current progress."
                        )
                    }

                    IconButton(
                        onClick = {
                            if (state.paths.isNotEmpty()) {
                                val savedPaths = state.paths.toList()
                                viewModel.onAction(DrawingAction.OnClearCanvasClick)
                                onSave(savedPaths, canvasSize, density, context)
                            } else {
                                viewModel.onAction(DrawingAction.OnClearCanvasClick)
                                onBack()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save & Post Artwork")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE7EBDD)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE7EBDD))
        ) {
            DrawingCanvas(
                paths = state.paths,
                currentPath = state.currentPath,
                onAction = viewModel::onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onSizeChanged { canvasSize = it }
            )
            Surface(
                color = Color.White,
                tonalElevation = 4.dp
            ) {
                CanvasControls(
                    selectedColor = state.selectedColor,
                    onSelectColor = { viewModel.onAction(DrawingAction.OnSelectColor(it)) },
                    brushSize = state.brushSize,
                    brushOpacity = state.brushOpacity,
                    onSelectBrushSize = { viewModel.onAction(DrawingAction.OnSelectBrushSize(it)) },
                    onSelectBrushOpacity = { viewModel.onAction(DrawingAction.OnSelectBrushOpacity(
                        (((it * 100).roundToInt()).toFloat()/100)
                    )) },
                    colorPalette = state.colorPalette,
                    onEditColorPalette = {
                            i, c -> viewModel.onAction(DrawingAction.OnEditColorPalette(i, c)) },
                    onUndoAction = { viewModel.onAction(DrawingAction.OnUndoAction) },
                    onRedoAction = { viewModel.onAction(DrawingAction.OnRedoAction) }
                )
            }
        }
    }
}

@Composable
fun ClearCanvasAlert (
    onDismiss: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
) {
    AlertDialog(
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirmation() },
            ) { Text(text = "Delete", color = Color.Red) }
        },
        dismissButton = {
            TextButton(
                onClick = { onDismiss() }
            ) { Text("Cancel") }
        }
    )
}