package com.sonny.heartymusic.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonny.heartymusic.R
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyOutline
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.applePressable

data class Genre(@StringRes val titleRes: Int, val query: String, val icon: ImageVector)

val BrowseGenres = listOf(
    Genre(R.string.genre_lofi, "lofi hip hop chill beats", Icons.Rounded.Headphones),
    Genre(R.string.genre_hiphop, "hip hop rap hits", Icons.Rounded.Mic),
    Genre(R.string.genre_pop, "pop hits", Icons.Rounded.Star),
    Genre(R.string.genre_rnb, "r&b soul hits", Icons.Rounded.GraphicEq),
    Genre(R.string.genre_rock, "rock classics", Icons.Rounded.Bolt),
    Genre(R.string.genre_acoustic, "acoustic covers chill", Icons.Rounded.MusicNote)
)

@Composable
fun GenreTile(genre: Genre, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isCompact = LocalConfiguration.current.screenWidthDp < 360
    val cardShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .applePressable(pressedScale = 0.96f, hapticOnClick = true, onClick = onClick)
            .clip(cardShape)
            .background(HeartySurfaceLow)
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.3f), cardShape)
            .padding(horizontal = if (isCompact) 10.dp else 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (isCompact) 32.dp else 36.dp)
                .clip(CircleShape)
                .background(HeartySurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = genre.icon,
                contentDescription = null,
                tint = HeartyAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = stringResource(genre.titleRes),
            style = if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
            color = HeartyText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
