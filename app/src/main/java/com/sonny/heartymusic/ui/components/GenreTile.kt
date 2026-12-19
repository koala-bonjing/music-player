package com.sonny.heartymusic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.applePressable

data class Genre(val title: String, val query: String, val icon: ImageVector)

val BrowseGenres = listOf(
    Genre("Lo-Fi", "lofi hip hop chill beats", Icons.Rounded.Headphones),
    Genre("Hip-Hop", "hip hop rap hits", Icons.Rounded.Mic),
    Genre("Pop", "pop hits", Icons.Rounded.Star),
    Genre("R&B", "r&b soul hits", Icons.Rounded.GraphicEq),
    Genre("Rock", "rock classics", Icons.Rounded.Bolt),
    Genre("Acoustic", "acoustic covers chill", Icons.Rounded.MusicNote)
)

@Composable
fun GenreTile(genre: Genre, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(64.dp)
            .applePressable(pressedScale = 0.96f, hapticOnClick = true, onClick = onClick)
            .clip(MaterialTheme.shapes.medium)
            .background(HeartySurfaceLow)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(genre.icon, contentDescription = null, tint = HeartyAccent)
        Text(genre.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = HeartyText)
    }
}
