package com.example.graffixproto

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class MyArtItem(
    val artwork: Artwork,
    val locationName: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyArtGalleryScreen(
    canvases: List<ArtCanvas>,
    onBack: () -> Unit
) {
    var selectedItem by remember { mutableStateOf<MyArtItem?>(null) }

    val myArt = canvases.flatMap { canvas ->
        canvas.artworks
            .filter { it.author == "You" }
            .map { MyArtItem(it, canvas.name) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Art", fontWeight = FontWeight.Bold)
                        Text(
                            "${myArt.size} ${if (myArt.size == 1) "piece" else "pieces"}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE7EBDD))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE7EBDD))
        ) {
            if (myArt.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🎨", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("You haven't painted anything yet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "Draw your first piece and see it here",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263A32))
                    ) {
                        Text("Back to Map")
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(myArt, key = { it.artwork.id }) { item ->
                        MyArtCard(
                            item = item,
                            onClick = { selectedItem = item }
                        )
                    }
                }
            }

            selectedItem?.let { item ->
                FullArtworkViewerDialog(
                    artwork = item.artwork,
                    locationName = item.locationName,
                    onDismiss = { selectedItem = null },
                    context = item.artwork.context
                )
            }
        }
    }
}

@Composable
private fun MyArtCard(
    item: MyArtItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFAFAF5))
            ) {
                DrawingCanvas(
                    paths = item.artwork.paths,
                    currentPath = null,
                    onAction = {},
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(onClick = onClick)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                item.artwork.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "📍 ${item.locationName}",
                fontSize = 11.sp,
                color = Color(0xFF56846A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                item.artwork.datePosted,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}