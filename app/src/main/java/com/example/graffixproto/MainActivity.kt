package com.example.graffixproto

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.graffixproto.ui.theme.GraffiXProtoTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    Home,
    ExploreGallery,
    CreateDrawing,
    MyArt,
    Favorites,
    Profile
}

data class Artwork(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val author: String,
    val datePosted: String = "Just now",
    val paths: List<PathData> = emptyList(),
    val size: IntSize,
    val density: Density,
    val context: Context,
)

data class ArtCanvas(
    val id: String,
    val name: String,
    val creator: String,
    val distance: String,
    val description: String = "A collaborative community street art space.",
    val artworks: MutableList<Artwork> = mutableStateListOf()
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GraffiXProtoTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.Home) }
                var activeCanvas by remember { mutableStateOf<ArtCanvas?>(null) }

                // Persistent storage of canvases and their galleries
                val canvases = remember {
                    mutableStateListOf(
                        ArtCanvas(
                            id = "loc_x",
                            name = "Location X",
                            creator = "Person 1",
                            distance = "400m away",
                            artworks = mutableStateListOf()
                        ),
                        ArtCanvas(
                            id = "loc_y",
                            name = "Location Y",
                            creator = "Person 2",
                            distance = "250m away",
                            artworks = mutableStateListOf()
                        ),
                        ArtCanvas(
                            id = "loc_z",
                            name = "Location Z",
                            creator = "Person 3",
                            distance = "100m away",
                            artworks = mutableStateListOf()
                        )
                    )
                }
                val favoriteIds = remember { mutableStateListOf<String>() }
                val toggleFavorite: (Artwork) -> Unit = { artwork ->
                    if (artwork.id in favoriteIds) favoriteIds.remove(artwork.id)
                    else favoriteIds.add(artwork.id)
                }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        AppScreen.Home -> {
                            GraffiXHomeScreen(
                                canvases = canvases,
                                onExploreGallery = { canvas ->
                                    activeCanvas = canvas
                                    currentScreen = AppScreen.ExploreGallery
                                },
                                onCreateArtwork = { canvas ->
                                    activeCanvas = canvas
                                    currentScreen = AppScreen.CreateDrawing
                                },
                                onMyArt = { currentScreen = AppScreen.MyArt },
                                onFavorites = { currentScreen = AppScreen.Favorites },
                                onProfile = { currentScreen = AppScreen.Profile }
                            )
                        }
                        AppScreen.MyArt -> {
                            MyArtGalleryScreen(
                                canvases = canvases,
                                onBack = { currentScreen = AppScreen.Home }
                            )
                        }
                        AppScreen.Favorites -> {
                            FavoritesScreen(
                                canvases = canvases,
                                favoriteIds = favoriteIds,
                                onToggleFavorite = toggleFavorite,
                                onBack = { currentScreen = AppScreen.Home }
                            )
                        }
                        AppScreen.Profile -> {
                            ProfileScreen(
                                canvases = canvases,
                                favoriteCount = favoriteIds.size,
                                onBack = { currentScreen = AppScreen.Home }
                            )
                        }
                        AppScreen.ExploreGallery -> {
                            activeCanvas?.let { canvas ->
                                ArtworkGalleryScreen(
                                    canvas = canvas,
                                    onBack = { currentScreen = AppScreen.Home },
                                    favoriteIds = favoriteIds,
                                    onToggleFavorite = toggleFavorite,
                                    onCreateNewArtwork = {
                                        currentScreen = AppScreen.CreateDrawing
                                    }
                                )
                            } ?: run {
                                currentScreen = AppScreen.Home
                            }
                        }
                        AppScreen.CreateDrawing -> {
                            DrawingCanvasScreen(
                                canvasName = "Paint at ${activeCanvas?.name ?: "Canvas"}",
                                onBack = {
                                    currentScreen = AppScreen.ExploreGallery
                                },
                                onSave = { newPaths, newSize, newDensity, context ->
                                    activeCanvas?.let { targetCanvas ->
                                        val newArt = Artwork(
                                            title = "Street Piece #${targetCanvas.artworks.size + 1}",
                                            author = "You",
                                            datePosted = "Just now",
                                            paths = newPaths,
                                            size = newSize,
                                            density = newDensity,
                                            context = context,
                                        )
                                        targetCanvas.artworks.add(0, newArt)
                                    }
                                    currentScreen = AppScreen.ExploreGallery
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GraffiXHomeScreen(
    canvases: List<ArtCanvas>,
    onExploreGallery: (ArtCanvas) -> Unit = {},
    onCreateArtwork: (ArtCanvas) -> Unit = {},
    onMyArt: () -> Unit = {},
    onFavorites: () -> Unit = {},
    onProfile: () -> Unit = {}
) {
    var selectedCanvas by remember {
        mutableStateOf<ArtCanvas?>(null)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE7EBDD))
    ) {

        // MAP BACKGROUND
        GraffiXMapBackground(
            modifier = Modifier.fillMaxSize()
        )

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 38.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "GraffiX",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF263A32)
                )
                Text(
                    "Explore street art around you",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 5.dp
            ) {
                IconButton(onClick = onProfile) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color(0xFF263A32)
                    )
                }
            }
        }

        // MAP CANVAS MARKERS
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val markerPositions = listOf(
                Offset(maxWidth.value * 0.22f, maxHeight.value * 0.30f),
                Offset(maxWidth.value * 0.67f, maxHeight.value * 0.39f),
                Offset(maxWidth.value * 0.43f, maxHeight.value * 0.55f)
            )

            markerPositions.forEachIndexed { index, position ->
                if (index < canvases.size) {
                    val canvas = canvases[index]
                    Surface(
                        modifier = Modifier
                            .offset(x = position.x.dp, y = position.y.dp)
                            .size(55.dp)
                            .clickable { selectedCanvas = canvas },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 8.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.background(Color.White)
                        ) {
                            Text("🎨", fontSize = 26.sp)
                        }
                    }
                }
            }

            // USER LOCATION MARKER
            Box(
                modifier = Modifier
                    .offset(x = maxWidth * 0.49f, y = maxHeight * 0.69f)
                    .size(24.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(Color(0xFF4285F4), CircleShape)
                )
            }
        }

        // MAP CONTROLS
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MapControlButton(Icons.Default.Add) { }
            MapControlButton(Icons.Default.Remove) { }
            MapControlButton(Icons.Default.MyLocation) { }
        }

        // SELECTED CANVAS BOTTOM PANEL
        selectedCanvas?.let { canvas ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            canvas.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(onClick = { selectedCanvas = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Text("Created by ${canvas.creator}", color = Color.Gray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(canvas.description, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(canvas.distance, color = Color(0xFF56846A), fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onExploreGallery(canvas) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263A32))
                    ) {
                        Icon(Icons.Default.Collections, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Explore Art Gallery (${canvas.artworks.size})")
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedButton(
                        onClick = { onCreateArtwork(canvas) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Paint New Artwork+")
                    }
                }
            }
        } ?: run {
            // DEFAULT BOTTOM NAVIGATION
            NavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                containerColor = Color.White
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Explore") },
                    label = { Text("Explore") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onMyArt,
                    icon = { Icon(Icons.Default.Palette, contentDescription = "My Art") },
                    label = { Text("My Art") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onFavorites,
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onProfile,
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtworkGalleryScreen(
    canvas: ArtCanvas,
    onBack: () -> Unit,
    onCreateNewArtwork: () -> Unit,
    favoriteIds: List<String> = emptyList(),
    onToggleFavorite: (Artwork) -> Unit = {}
) {
    var selectedArtworkForView by remember { mutableStateOf<Artwork?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(canvas.name, fontWeight = FontWeight.Bold)
                        Text("${canvas.artworks.size} artworks posted", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE7EBDD))
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateNewArtwork,
                containerColor = Color(0xFF263A32),
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Brush, contentDescription = "Paint") },
                text = { Text("Paint Artwork") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE7EBDD))
        ) {
            if (canvas.artworks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🎨", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No artwork posted here yet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Be the first to paint at ${canvas.name}!", color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onCreateNewArtwork,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263A32))
                    ) {
                        Text("Paint First Piece")
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(canvas.artworks, key = { it.id }) { artwork ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedArtworkForView = artwork },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            artwork.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            "By ${artwork.author} • ${artwork.datePosted}",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val isFavorite = artwork.id in favoriteIds
                                        IconButton(onClick = { onToggleFavorite(artwork) }) {
                                            Icon(
                                                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                                tint = if (isFavorite) Color(0xFFE53935) else Color(
                                                    0xFF263A32
                                                )
                                            )
                                        }
                                        IconButton(onClick = { selectedArtworkForView = artwork }) {
                                            Icon(
                                                Icons.Default.Fullscreen,
                                                contentDescription = "Expand Fullscreen",
                                                tint = Color(0xFF263A32)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Render stored artwork paths on a Canvas
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .background(Color(0xFFFAFAF5), RoundedCornerShape(12.dp))
                                ) {
                                    DrawingCanvas(
                                        paths = artwork.paths,
                                        currentPath = null,
                                        onAction = {},
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        "Tap to view full screen 🔍",
                                        fontSize = 12.sp,
                                        color = Color(0xFF56846A),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // FULL SCREEN ARTWORK VIEWER DIALOG
            selectedArtworkForView?.let { artwork ->
                FullArtworkViewerDialog(
                    artwork = artwork,
                    locationName = canvas.name,
                    onDismiss = { selectedArtworkForView = null },
                    context = artwork.context
                )
            }
        }
    }
}

@Composable
fun FullArtworkViewerDialog(
    artwork: Artwork,
    locationName: String,
    onDismiss: () -> Unit,
    context: Context,
) {
    val scope = rememberCoroutineScope()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF1E1E1E)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
            ) {
                // TOP BAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = artwork.title,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Created by ${artwork.author} • ${artwork.datePosted}",
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "📍 $locationName",
                            color = Color(0xFF81C784),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color(0xFF333333), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                // FULL SCREEN CANVAS DISPLAY
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .background(Color.White, RoundedCornerShape(20.dp))
                ) {
                    DrawingCanvas(
                        paths = artwork.paths,
                        currentPath = null,
                        onAction = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // BOTTOM INFO BAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333))
                    ) {
                        Text("Close Full View")
                    }
                    Button(
                        onClick = {Log.d("Canvas", "0 = here")
                            scope.launch {
                                val bitmap = renderDrawingToBitmap(artwork.paths, artwork.size, artwork.density)
                                val uri = saveBitmapToGallery(context, bitmap)
                                Log.d("Canvas", "1 = here")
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
    }
}

@Composable
fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 5.dp
    ) {
        IconButton(onClick = onClick) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFF263A32)
            )
        }
    }
}

@Composable
fun GraffiXMapBackground(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        // Base map
        drawRect(Color(0xFFE7EBDD))

        // Parks and green areas
        drawRoundRect(
            Color(0xFFC7DDBB),
            topLeft = Offset(
                size.width * 0.05f,
                size.height * 0.22f
            ),
            size = androidx.compose.ui.geometry.Size(
                size.width * 0.35f,
                size.height * 0.22f
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(35f)
        )

        drawRoundRect(
            Color(0xFFC7DDBB),
            topLeft = Offset(
                size.width * 0.60f,
                size.height * 0.53f
            ),
            size = androidx.compose.ui.geometry.Size(
                size.width * 0.35f,
                size.height * 0.23f
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(35f)
        )

        // Roads
        val roadColor = Color(0xFFFAFAF5)
        val roadWidth = 34f

        val roadPaths = listOf(
            listOf(
                Offset(0f, size.height * 0.35f),
                Offset(size.width, size.height * 0.48f)
            ),
            listOf(
                Offset(size.width * 0.2f, 0f),
                Offset(size.width * 0.35f, size.height)
            ),
            listOf(
                Offset(size.width * 0.8f, 0f),
                Offset(size.width * 0.65f, size.height)
            ),
            listOf(
                Offset(0f, size.height * 0.72f),
                Offset(size.width, size.height * 0.65f)
            )
        )

        roadPaths.forEach { points ->
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(points[0].x, points[0].y)
                lineTo(points[1].x, points[1].y)
            }

            drawPath(
                path = path,
                color = roadColor,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = roadWidth
                )
            )
        }
    }
}
