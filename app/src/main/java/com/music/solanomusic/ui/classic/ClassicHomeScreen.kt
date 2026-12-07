// Layout adapted from Orpheon's Classic look (https://github.com/kota-zo/orpheon, GPL-3.0).
package com.music.solanomusic.ui.classic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.solanomusic.data.model.HomeShelf
import com.music.solanomusic.data.model.ShelfItem
import com.music.solanomusic.data.model.UiState
import com.music.solanomusic.data.model.withoutVideos

private enum class HomeChip(val label: String) {
    ALL("All"),
    MUSIC("Music"),
    VIDEOS("Videos"),
}

private fun List<HomeShelf>.filteredBy(chip: HomeChip): List<HomeShelf> = when (chip) {
    HomeChip.ALL -> this
    HomeChip.MUSIC -> withoutVideos()
    HomeChip.VIDEOS -> mapNotNull { shelf ->
        val videos = shelf.items.filter { it.isVideo }
        if (videos.isEmpty()) null else shelf.copy(items = videos)
    }
}

private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

/**
 * Spotify-style Home: a greeting, filter chips, a two-column grid of quick-access tiles
 * (the feed's first shelf) and then one scrolling row of covers per shelf.
 */
@Composable
fun ClassicHomeScreen(
    state: UiState<List<HomeShelf>>,
    onItemClick: (ShelfItem, String) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    Box(modifier = modifier.fillMaxSize().background(ClassicColors.Background)) {
        when (state) {
            is UiState.Loading -> CircularProgressIndicator(
                color = ClassicColors.Accent,
                modifier = Modifier.align(Alignment.Center),
            )
            is UiState.Error -> Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = state.message, color = ClassicColors.Muted, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClassicColors.Accent,
                        contentColor = ClassicColors.OnAccent,
                    ),
                ) { Text("Retry") }
            }
            is UiState.Success -> ClassicHomeContent(
                shelves = state.data,
                onItemClick = onItemClick,
                contentPadding = contentPadding,
                listState = listState,
            )
        }
    }
}

@Composable
private fun ClassicHomeContent(
    shelves: List<HomeShelf>,
    onItemClick: (ShelfItem, String) -> Unit,
    contentPadding: PaddingValues,
    listState: LazyListState,
) {
    var chip by remember { mutableStateOf(HomeChip.ALL) }
    val visible = remember(shelves, chip) { shelves.filteredBy(chip) }
    val quickShelf = visible.firstOrNull()
    val quickItems = quickShelf?.items.orEmpty().take(8)
    val rest = if (quickItems.isEmpty()) visible else visible.drop(1)

    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = greeting(),
                color = ClassicColors.Text,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            )
        }
        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HomeChip.entries.forEach { entry ->
                    ClassicChip(label = entry.label, selected = entry == chip, onClick = { chip = entry })
                }
            }
        }
        if (quickItems.isNotEmpty()) {
            item { Spacer(Modifier.height(16.dp)) }
            items(quickItems.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { tileItem ->
                        QuickTile(
                            item = tileItem,
                            onClick = { onItemClick(tileItem, quickShelf?.title.orEmpty()) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        items(rest) { shelf ->
            Column(modifier = Modifier.padding(top = 24.dp)) {
                Text(
                    text = shelf.title,
                    color = ClassicColors.Text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(shelf.items) { cardItem ->
                        CoverCard(item = cardItem, onClick = { onItemClick(cardItem, shelf.title) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) ClassicColors.Accent else ClassicColors.Chip)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            color = if (selected) ClassicColors.OnAccent else ClassicColors.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun QuickTile(item: ShelfItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(ClassicColors.Chip)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(56.dp).background(ClassicColors.Card),
        )
        Text(
            text = item.title,
            color = ClassicColors.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
        )
    }
}

@Composable
private fun CoverCard(item: ShelfItem, onClick: () -> Unit) {
    Column(modifier = Modifier.width(140.dp).clickable(onClick = onClick)) {
        AsyncImage(
            model = item.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ClassicColors.Card),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            color = ClassicColors.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            color = ClassicColors.Muted,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
