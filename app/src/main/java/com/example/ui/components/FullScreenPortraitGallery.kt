package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.MarvelCrimson

@Composable
fun FullScreenPortraitGallery(
    character: MarvelCharacter,
    activeCostume: MarvelCostume,
    onSelectCostume: (String) -> Unit,
    onShareCard: () -> Unit,
    onDismiss: () -> Unit
) {
    var scale by remember(activeCostume.id) { mutableFloatStateOf(1f) }
    var offset by remember(activeCostume.id) { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF707090E))
                .testTag("hd_gallery_dialog")
        ) {
            // Zoomable HD Image Canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeCostume.id) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            offset = if (newScale > 1f) {
                                Offset(
                                    x = (offset.x + pan.x).coerceIn(-600f, 600f),
                                    y = (offset.y + pan.y).coerceIn(-800f, 800f)
                                )
                            } else {
                                Offset.Zero
                            }
                        }
                    }
                    .pointerInput(activeCostume.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.4f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val url = activeCostume.imageUrl.ifBlank { character.imageUrl }
                if (url.isNotBlank()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(url)
                            .addHeader("User-Agent", "MarvelCodexAndroid/1.0 (Educational Comic Encyclopedia)")
                            .crossfade(250)
                            .build(),
                        contentDescription = "${character.name} HD portrait in ${activeCostume.name}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                } else {
                    MarvelCharacterPortrait(
                        name = character.name,
                        imageUrl = "",
                        costume = activeCostume,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .size(360.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                }
            }

            // Top Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC131722),
                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (scale > 1.05f) "${"%.1f".format(scale)}x ZOOM" else "PINCH / DOUBLE-TAP TO ZOOM",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onShareCard,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MarvelCrimson)
                            .testTag("hd_gallery_share_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share collector card", tint = Color.White)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC131722))
                            .testTag("hd_gallery_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close gallery", tint = Color.White)
                    }
                }
            }

            // Bottom Costume Switcher Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xD90A0C12))
                    .navigationBarsPadding()
                    .padding(top = 12.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val activeIdx = (character.costumes.indexOfFirst { it.id == activeCostume.id } + 1).coerceAtLeast(1)
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "${character.name.uppercase()} • ${activeCostume.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "SUIT $activeIdx / ${character.costumes.size} • ${activeCostume.era} • ${activeCostume.classification}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CollectorGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(character.costumes, key = { it.id }) { suit ->
                        val selected = suit.id == activeCostume.id
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MarvelCrimson else Color(0xFF1C2232))
                                .border(
                                    1.dp,
                                    if (selected) CollectorGold else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectCostume(suit.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(suit.primaryColorHex))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = suit.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
