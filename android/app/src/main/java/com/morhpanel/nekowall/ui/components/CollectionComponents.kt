package com.morhpanel.nekowall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.morhpanel.nekowall.data.models.UserCollection
import com.morhpanel.nekowall.data.models.WallpaperItem
import com.morhpanel.nekowall.data.repository.CollectionManager
import com.morhpanel.nekowall.data.repository.CollectionMutationResult
import com.morhpanel.nekowall.data.repository.FavoritesManager
import com.morhpanel.nekowall.data.repository.PlaylistManager
import com.morhpanel.nekowall.ui.theme.NeonCyan
import com.morhpanel.nekowall.ui.theme.NeonPink
import com.morhpanel.nekowall.ui.theme.OutlineStrong
import com.morhpanel.nekowall.ui.theme.OutlineSubtle
import com.morhpanel.nekowall.ui.theme.SurfaceHigh
import com.morhpanel.nekowall.ui.theme.SurfaceLow
import com.morhpanel.nekowall.ui.theme.SurfaceMid
import com.morhpanel.nekowall.ui.theme.TextMuted
import com.morhpanel.nekowall.ui.theme.TextPrimary
import com.morhpanel.nekowall.ui.theme.TextSecondary
import com.morhpanel.nekowall.ui.theme.WallNiceRadii
import com.morhpanel.nekowall.ui.theme.WallNiceSpacing
import com.morhpanel.nekowall.util.WallNiceImageLoader
import kotlinx.coroutines.launch

@Composable
fun CollectionCard(
    title: String,
    itemCount: Int,
    previewWallpapers: List<WallpaperItem>,
    isBuiltInFavorites: Boolean,
    isRotating: Boolean,
    onClick: () -> Unit,
    onRename: () -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(WallNiceRadii.large)
    val interactionSource = remember { MutableInteractionSource() }
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .springPressBounce(interactionSource)
            .clip(shape)
            .background(SurfaceLow)
            .border(
                width = if (isRotating) 1.5.dp else 1.dp,
                color = if (isRotating) NeonCyan else OutlineSubtle,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        CollectionCollageGrid(
            previewWallpapers = previewWallpapers,
            isBuiltInFavorites = isBuiltInFavorites,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Black.copy(alpha = 0.08f),
                            0.45f to Color.Transparent,
                            0.74f to Color.Black.copy(alpha = 0.72f),
                            1f to Color.Black.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        if (isRotating) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(WallNiceSpacing.sm)
                    .clip(RoundedCornerShape(WallNiceRadii.small))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(WallNiceRadii.small))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Autorenew,
                    contentDescription = "Rotating",
                    tint = NeonCyan,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Auto",
                    color = TextPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!isBuiltInFavorites) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Collection options",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = SurfaceMid
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename", color = TextPrimary) },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = NeonCyan)
                        },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = NeonPink) },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = NeonPink)
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = WallNiceSpacing.sm, vertical = WallNiceSpacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isBuiltInFavorites) Icons.Default.Favorite else Icons.Default.Folder,
                    contentDescription = null,
                    tint = if (isBuiltInFavorites) NeonPink else NeonCyan,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (itemCount == 1) "1 wallpaper" else "$itemCount wallpapers",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun CollectionCollageGrid(
    previewWallpapers: List<WallpaperItem>,
    isBuiltInFavorites: Boolean,
    modifier: Modifier = Modifier
) {
    if (previewWallpapers.isEmpty()) {
        Box(
            modifier = modifier.background(SurfaceLow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isBuiltInFavorites) Icons.Default.Favorite else Icons.Default.Folder,
                contentDescription = null,
                tint = if (isBuiltInFavorites) NeonPink.copy(alpha = 0.45f) else TextMuted,
                modifier = Modifier.size(40.dp)
            )
        }
        return
    }

    val slots = List(4) { index -> previewWallpapers.getOrNull(index) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CollageTile(wallpaper = slots[0], modifier = Modifier.weight(1f).fillMaxHeight())
            CollageTile(wallpaper = slots[1], modifier = Modifier.weight(1f).fillMaxHeight())
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CollageTile(wallpaper = slots[2], modifier = Modifier.weight(1f).fillMaxHeight())
            CollageTile(wallpaper = slots[3], modifier = Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun CollageTile(
    wallpaper: WallpaperItem?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = remember(context) { WallNiceImageLoader.get(context) }

    if (wallpaper == null) {
        Box(modifier = modifier.background(SurfaceHigh.copy(alpha = 0.55f)))
        return
    }

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(wallpaper.thumbnailUrl.ifBlank { wallpaper.url })
            .crossfade(180)
            .build(),
        imageLoader = imageLoader,
        contentDescription = wallpaper.title,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = {
            Box(modifier = Modifier.fillMaxSize().background(SurfaceHigh))
        },
        error = {
            Box(modifier = Modifier.fillMaxSize().background(SurfaceHigh))
        },
        success = { SubcomposeAsyncImageContent() }
    )
}

@Composable
fun CreateOrRenameCollectionDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    onConfirm: (String) -> String?,
    onDismiss: () -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, OutlineStrong, RoundedCornerShape(WallNiceRadii.large)),
            shape = RoundedCornerShape(WallNiceRadii.large),
            color = SurfaceMid
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    singleLine = true,
                    placeholder = {
                        Text("Collection name", color = TextMuted)
                    },
                    isError = errorMessage != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = OutlineStrong,
                        errorBorderColor = NeonPink,
                        cursorColor = NeonPink
                    ),
                    shape = RoundedCornerShape(WallNiceRadii.medium),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = NeonPink,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val error = onConfirm(name)
                            if (error == null) {
                                onDismiss()
                            } else {
                                errorMessage = error
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPink,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(WallNiceRadii.medium)
                    ) {
                        Text(confirmLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteCollectionDialog(
    collectionName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Delete collection", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                text = "Delete \"$collectionName\"? The wallpapers in the catalog will not be affected.",
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = NeonPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = SurfaceMid
    )
}

@Composable
fun AddToCollectionDialog(
    wallpaper: WallpaperItem,
    allWallpapers: List<WallpaperItem>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val collections by CollectionManager.collections
    val favoriteIds by FavoritesManager.favoriteIds
    val isFavorite = wallpaper.id in favoriteIds
    var showCreateDialog by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, OutlineStrong, RoundedCornerShape(WallNiceRadii.large)),
            shape = RoundedCornerShape(WallNiceRadii.large),
            color = SurfaceMid
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Save to Collection",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = wallpaper.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NeonPink.copy(alpha = 0.16f))
                            .border(1.dp, NeonPink.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New collection",
                            tint = NeonPink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = CollectionManager.FAVORITES_COLLECTION_ID) {
                        CollectionSelectRow(
                            name = "Favorites",
                            count = favoriteIds.size,
                            selected = isFavorite,
                            onClick = {
                                FavoritesManager.toggleFavorite(context, wallpaper.id)
                                val updatedFavIds = FavoritesManager.favoriteIds.value
                                val favWallpapers = allWallpapers.filter { it.id in updatedFavIds }
                                coroutineScope.launch {
                                    PlaylistManager.syncActiveCollectionIfMatches(
                                        context = context,
                                        collectionId = CollectionManager.FAVORITES_COLLECTION_ID,
                                        wallpapers = favWallpapers
                                    )
                                }
                            }
                        )
                    }

                    items(collections, key = { it.id }) { collection ->
                        val selected = wallpaper.id in collection.wallpaperIds
                        CollectionSelectRow(
                            name = collection.name,
                            count = collection.wallpaperIds.size,
                            selected = selected,
                            onClick = {
                                CollectionManager.toggleWallpaperInCollection(context, collection.id, wallpaper.id)
                                val updatedIds = CollectionManager.getCollection(context, collection.id)?.wallpaperIds.orEmpty().toSet()
                                val folderWallpapers = allWallpapers.filter { it.id in updatedIds }
                                coroutineScope.launch {
                                    PlaylistManager.syncActiveCollectionIfMatches(
                                        context = context,
                                        collectionId = collection.id,
                                        wallpapers = folderWallpapers
                                    )
                                }
                            }
                        )
                    }
                }

                if (collections.isEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Tap + to create a custom collection folder.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { showCreateDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("New folder", color = NeonCyan, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Done", color = NeonPink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateOrRenameCollectionDialog(
            title = "New Collection",
            confirmLabel = "Create",
            onConfirm = { newName ->
                when (val result = CollectionManager.createCollection(context, newName)) {
                    is CollectionMutationResult.Success -> {
                        CollectionManager.addWallpaperToCollection(context, result.collection.id, wallpaper.id)
                        null
                    }
                    is CollectionMutationResult.Error -> result.message
                }
            },
            onDismiss = { showCreateDialog = false }
        )
    }
}

@Composable
private fun CollectionSelectRow(
    name: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) NeonPink.copy(alpha = 0.12f) else SurfaceLow
    val borderColor = if (selected) NeonPink else OutlineSubtle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WallNiceRadii.medium))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(WallNiceRadii.medium))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) NeonPink else TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = name,
            color = if (selected) TextPrimary else TextSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = count.toString(),
            color = if (selected) NeonPink else TextMuted,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
