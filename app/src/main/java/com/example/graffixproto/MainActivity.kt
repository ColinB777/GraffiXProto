package com.example.graffixproto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.graffixproto.ui.theme.GraffiXProtoTheme

enum class AppScreen {
    Home,
    DrawingCanvas,
    Gallery
}
//Fix any compatibility issue with macos
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GraffiXProtoTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.Home) }
                var activeCanvas by remember { mutableStateOf<ArtCanvas?>(null) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        AppScreen.Home -> {
                            GraffiXHomeScreen(
                                onOpenCanvas = { canvas ->
                                    activeCanvas = canvas
                                    currentScreen = AppScreen.DrawingCanvas
                                },
                                onOpenGallery = { canvas ->
                                    activeCanvas = canvas
                                    currentScreen = AppScreen.Gallery
                                }
                            )
                        }
                        AppScreen.DrawingCanvas -> {
                            DrawingCanvasScreen(
                                canvasName = activeCanvas?.name ?: "New Canvas",
                                onBack = {
                                    currentScreen = AppScreen.Home
                                },
                            )
                        }
                        AppScreen.Gallery -> {
                            GalleryScreen(
                                canvasName = activeCanvas?.name ?: "New Canvas",
                                onBack = {
                                    currentScreen = AppScreen.Home
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ArtCanvas(
    val name: String,
    val creator: String,
    val distance: String
)

@Composable
fun GraffiXHomeScreen(
    onOpenCanvas: (ArtCanvas?) -> Unit = {},
    onOpenGallery: (ArtCanvas?) -> Unit = {}
) {

    var selectedCanvas by remember {
        mutableStateOf<ArtCanvas?>(null)
    }

    val canvases = listOf(
        ArtCanvas(
            "Location X",
            "Person 1",
            "400m away"
        ),
        ArtCanvas(
            "Location Y",
            "Person 2",
            "250m away"
        ),
        ArtCanvas(
            "Location Z",
            "Person 3",
            "100m away"
        )
    )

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
            }
        }

        // MAP CANVAS MARKERS
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {

            val markerPositions = listOf(
                Offset(
                    maxWidth.value * 0.22f,
                    maxHeight.value * 0.30f
                ),
                Offset(
                    maxWidth.value * 0.67f,
                    maxHeight.value * 0.39f
                ),
                Offset(
                    maxWidth.value * 0.43f,
                    maxHeight.value * 0.55f
                )
            )

            markerPositions.forEachIndexed { index, position ->

                Surface(
                    modifier = Modifier
                        .offset(
                            x = position.x.dp,
                            y = position.y.dp
                        )
                        .size(55.dp)
                        .clickable {
                            selectedCanvas = canvases[index]
                        },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .background(Color.White)
                    ) {
                        Text(
                            "🎨",
                            fontSize = 26.sp
                        )
                    }
                }
            }

            // USER LOCATION
            Box(
                modifier = Modifier
                    .offset(
                        x = maxWidth * 0.49f,
                        y = maxHeight * 0.69f
                    )
                    .size(24.dp)
                    .background(
                        Color.White,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            Color(0xFF4285F4),
                            CircleShape
                        )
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

        // SELECTED CANVAS PANEL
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
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            canvas.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                selectedCanvas = null
                            }
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close"
                            )
                        }
                    }

                    Text(
                        "Created by ${canvas.creator}",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        canvas.distance,
                        color = Color(0xFF56846A),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onOpenGallery(canvas)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF263A32)
                        )
                    ) {
                        Text("Explore Artwork")
                    }

                    Button(
                        onClick = {
                            onOpenCanvas(canvas)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF263A32)
                        )
                    ) {
                        Text("Create Artwork+")
                    }
                }
            }

        } ?: run {

            // DEFAULT BOTTOM NAVIGATION
            NavigationBar(
                modifier = Modifier
                    .align(Alignment.BottomCenter),
                containerColor = Color.White
            ) {

                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = {
                        Icon(
                            Icons.Default.Map,
                            contentDescription = "Explore"
                        )
                    },
                    label = { Text("Explore") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = {
                        Icon(
                            Icons.Default.Palette,
                            contentDescription = "My Art"
                        )
                    },
                    label = { Text("My Art") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Favorites"
                        )
                    },
                    label = { Text("Favorites") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { },
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile") }
                )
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
            size = Size(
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
            size = Size(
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
            val path = Path().apply {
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

@Preview(showBackground = true)
@Composable
fun GraffiXHomeScreenPreview() {
    GraffiXProtoTheme {
        GraffiXHomeScreen()
    }
}
