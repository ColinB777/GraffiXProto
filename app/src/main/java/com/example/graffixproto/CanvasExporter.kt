package com.example.graffixproto

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

suspend fun renderDrawingToBitmap(
    paths: List<PathData>,
    size: IntSize,
    density: Density
): Bitmap = withContext(Dispatchers.Default) {
    val image = ImageBitmap(size.width, size.height) //empty image in pixels
    CanvasDrawScope().draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = Canvas(image), //draw into the image
        size = Size(size.width.toFloat(), size.height.toFloat())
    ) {
        drawRect(Color.White) //background; remove if you want holes in the loops
        paths.forEach { drawPath(it.path, it.color) } //smoothing code
    }
    return@withContext  image.asAndroidBitmap() //compose image to Android Bitmap
}

//API 29+ or later
suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Uri? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver

        //describe the image to create
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "drawing_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/DrawingCanvas")
            put(MediaStore.Images.Media.IS_PENDING, 1) //hides from other apps cuz
        }

        //create an empty entry, which gives back its address (a Uri)
        val uri =
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext  null

        //write the PNG bytes
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        //mark it as finished
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        uri //last expression in a lambda is its result
}

suspend fun saveDrawingToAppStorage(context: Context, bitmap: Bitmap): File =
    withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "drawings") //makes path cuz nothin' exists without it
        dir.mkdirs() //create it if it's missing; it's safe every call
        val file = File(dir, "drawing_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } //opens file to write upon
        file
    }

suspend fun loadSavedDrawings(context: Context): List<File> =
    withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "drawings")
        dir.listFiles() //list every file in the folder, or null, then filters
            ?.filter { it.extension == "png" }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList() //folder missing nothin' saved yet
    }