// Layout adapted from Orpheon's Classic look (https://github.com/kota-zo/orpheon, GPL-3.0).
package com.music.solanomusic.ui.classic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The three tabs of the Classic bar. */
enum class ClassicTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    SEARCH("Search", Icons.Rounded.Search),
    LIBRARY("Your Library", Icons.Rounded.LibraryMusic),
}

/**
 * Spotify-style bottom bar: three tabs on a fade to black. [selected] is null when the
 * page on screen is none of the three (for example a Radio or Explore page).
 */
@Composable
fun ClassicBottomBar(
    selected: ClassicTab?,
    onSelect: (ClassicTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xF2000000), Color(0xFF000000))))
            .navigationBarsPadding()
            .padding(top = 14.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClassicTab.entries.forEach { tab ->
            ClassicTabItem(tab = tab, active = tab == selected, onClick = { onSelect(tab) })
        }
    }
}

@Composable
private fun RowScope.ClassicTabItem(tab: ClassicTab, active: Boolean, onClick: () -> Unit) {
    val tint = if (active) ClassicColors.Text else ClassicColors.Muted
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(26.dp))
        Text(text = tab.label, color = tint, fontSize = 11.sp)
    }
}
