package com.example.graffixproto

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Deque

data class DrawingState(
    val selectedColor: Color = Color.Black,
    val brushSize: Float = 10f,
    val brushOpacity: Float = 1f,
    val currentPath: PathData? = null,
    val paths: List<PathData> = emptyList(),
    val colorPalette: List<Color> = listOf(
        Color.Black,
        Color("#EF3142".toColorInt()),
        Color("#EFA031".toColorInt()),
        Color("#F4F23D".toColorInt()),
        Color("#75E641".toColorInt()),
        Color("#3E96E5".toColorInt()),
        Color("#B728E8".toColorInt()),
        Color("#F030BC".toColorInt()),
    ),
    val redoDeque: ArrayDeque<PathData> = ArrayDeque<PathData>()
)

data class PathData(
    val id: String,
    val color: Color,
    val thickness: Float = 10f,
    val opacity: Float = 1f,
    val path: List<Offset>
)

sealed interface DrawingAction {
    data object OnNewPathStart : DrawingAction
    data class OnDraw(val offset: Offset) : DrawingAction
    data object OnPathEnd : DrawingAction
    data class OnSelectColor(val color: Color) : DrawingAction
    data class OnSelectBrushSize(val size: Float) : DrawingAction
    data class OnSelectBrushOpacity(val opacity: Float): DrawingAction
    data object OnClearCanvasClick : DrawingAction
    data class OnEditColorPalette(val index: Int, val color: Color) : DrawingAction
    data object OnUndoAction : DrawingAction
    data object OnRedoAction: DrawingAction
}

class DrawingViewModel : ViewModel() {

    private val _state = MutableStateFlow(DrawingState())
    val state: StateFlow<DrawingState> = _state.asStateFlow()

    fun onAction(action: DrawingAction) {
        when (action) {
            DrawingAction.OnClearCanvasClick -> onClearCanvasClick()
            is DrawingAction.OnDraw -> onDraw(action.offset)
            DrawingAction.OnNewPathStart -> onNewPathStart()
            DrawingAction.OnPathEnd -> onPathEnd()
            is DrawingAction.OnSelectColor -> onSelectColor(action.color)
            is DrawingAction.OnSelectBrushSize -> onSelectBrushSize(action.size)
            is DrawingAction.OnSelectBrushOpacity -> onSelectBrushOpacity(action.opacity)
            is DrawingAction.OnEditColorPalette -> onEditColorPalette(action.index, action.color)
            DrawingAction.OnUndoAction -> onUndoAction()
            DrawingAction.OnRedoAction -> onRedoAction()
        }
    }

    private fun onEditColorPalette(index: Int, color: Color) {
        _state.update {
            val old = it.colorPalette[index]
            it.copy(
                colorPalette = it.colorPalette.toMutableList().apply { set(index, color) },
                selectedColor = if (it.selectedColor == old) color else it.selectedColor
            )
        }
    }

    private fun onSelectColor(color: Color) {
        _state.update {
            it.copy(
                selectedColor = color
            )
        }
    }

    private fun onSelectBrushSize(size: Float) {
        _state.update {
            it.copy(
                brushSize = size
            )
        }
    }

    private fun onSelectBrushOpacity(opacity: Float) {
        _state.update {
            it.copy(
                brushOpacity = opacity
            )
        }
    }

    private fun onPathEnd() {
        val currentPathData = state.value.currentPath ?: return
        _state.update {
            it.copy(
                currentPath = null,
                paths = it.paths + currentPathData,
            )
        }
    }

    private fun onNewPathStart() {
        _state.update {
            it.copy(
                currentPath = PathData(
                    id = System.currentTimeMillis().toString(),
                    color = it.selectedColor,
                    thickness = it.brushSize,
                    opacity = it.brushOpacity,
                    path = emptyList()
                ),
                redoDeque = ArrayDeque<PathData>()
            )
        }
    }

    private fun onDraw(offset: Offset) {
        val currentPathData = state.value.currentPath ?: return
        _state.update {
            it.copy(
                currentPath = currentPathData.copy(
                    path = currentPathData.path + offset,
                ),
            )
        }
    }

    private fun onClearCanvasClick() {
        _state.update {
            it.copy(
                currentPath = null,
                paths = emptyList(),
                redoDeque = ArrayDeque<PathData>()
            )
        }
    }

    private fun onUndoAction() {
        if (state.value.paths.isEmpty()) {
            return
        }
        _state.update {
            val lastAction = it.paths.last()
            it.redoDeque.addLast(lastAction)
            it.copy(
                paths = it.paths.dropLast(1),
            )
        }
    }

    private fun onRedoAction() {
        if (state.value.redoDeque.isEmpty()) {
            return
        }
        _state.update {
            val lastAction = it.redoDeque.removeLast()
            it.copy(
                paths = it.paths + lastAction
            )
        }
    }
}