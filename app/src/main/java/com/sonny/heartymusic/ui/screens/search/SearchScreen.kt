package com.sonny.heartymusic.ui.screens.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.ui.components.BrowseGenres
import com.sonny.heartymusic.ui.components.GenreTile
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyHighlight
import com.sonny.heartymusic.ui.theme.HeartyOnAccent
import com.sonny.heartymusic.ui.theme.HeartySurface
import com.sonny.heartymusic.ui.theme.HeartySurfaceLow
import com.sonny.heartymusic.ui.theme.HeartyText
import com.sonny.heartymusic.ui.theme.HeartyTextMuted
import com.sonny.heartymusic.ui.theme.applePressable
import com.sonny.heartymusic.ui.theme.rememberPrefersReducedMotion

private enum class SearchContentMode {
    Suggestions,
    Idle,
    Loading,
    Error,
    Results
}

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp
) {
    val query by viewModel.query.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val focusManager = LocalFocusManager.current

    val showSuggestions = query.isNotBlank() && suggestions.isNotEmpty()
    var latestSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var latestError by remember { mutableStateOf("") }
    var latestSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    if (suggestions.isNotEmpty()) latestSuggestions = suggestions
    (uiState as? SearchUiState.Success)?.let { latestSongs = it.songs }
    (uiState as? SearchUiState.Error)?.let { latestError = it.message }

    val contentMode = when {
        showSuggestions -> SearchContentMode.Suggestions
        uiState is SearchUiState.Idle -> SearchContentMode.Idle
        uiState is SearchUiState.Loading -> SearchContentMode.Loading
        uiState is SearchUiState.Error -> SearchContentMode.Error
        else -> SearchContentMode.Results
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HeartyBg)
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Text(
            text = "Search",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = HeartyText
        )

        Spacer(modifier = Modifier.height(16.dp))

        SearchInputBar(
            query = query,
            onQueryChange = viewModel::onQueryChange,
            onSearch = {
                focusManager.clearFocus()
                viewModel.search()
            },
            onClear = {
                viewModel.onQueryChange("")
                viewModel.clearSuggestions()
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(
            targetState = contentMode,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(130)) },
            label = "searchContent",
            modifier = Modifier.weight(1f)
        ) { mode ->
            when (mode) {
                SearchContentMode.Suggestions -> {
                    SearchSuggestionsList(
                        suggestions = if (showSuggestions) suggestions else latestSuggestions,
                        bottomContentPadding = bottomContentPadding,
                        onSelectSuggestion = { suggestion ->
                            focusManager.clearFocus()
                            viewModel.selectSuggestion(suggestion)
                        }
                    )
                }
                SearchContentMode.Idle -> {
                    SearchIdleView(
                        bottomContentPadding = bottomContentPadding,
                        onGenreClick = { genreQuery ->
                            viewModel.onQueryChange(genreQuery)
                            viewModel.search()
                        }
                    )
                }
                SearchContentMode.Loading -> {
                    SearchLoadingView()
                }
                SearchContentMode.Error -> {
                    SearchErrorView(
                        errorMessage = (uiState as? SearchUiState.Error)?.message ?: latestError,
                        onRetry = viewModel::retry
                    )
                }
                SearchContentMode.Results -> {
                    SearchResultList(
                        songs = (uiState as? SearchUiState.Success)?.songs ?: latestSongs,
                        currentlyPlayingId = playerState.currentSong?.id,
                        isPlaying = playerState.isPlaying,
                        bottomContentPadding = bottomContentPadding,
                        onSongClick = viewModel::playSong
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchInputBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()

    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        placeholder = {
            Text(
                text = "Search songs or artists",
                style = MaterialTheme.typography.bodyMedium,
                color = HeartyTextMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = HeartyTextMuted,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = if (reducedMotion) fadeIn(tween(150)) else fadeIn(tween(150)) + scaleIn(initialScale = 0.85f),
                exit = if (reducedMotion) fadeOut(tween(120)) else fadeOut(tween(120)) + scaleOut(targetScale = 0.85f)
            ) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = "Clear search",
                        tint = HeartyTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = HeartySurfaceLow,
            unfocusedContainerColor = HeartySurfaceLow,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = HeartyText,
            unfocusedTextColor = HeartyText,
            cursorColor = HeartyAccent
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() })
    )
}

@Composable
private fun SearchSuggestionsList(
    suggestions: List<String>,
    bottomContentPadding: Dp,
    onSelectSuggestion: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp + bottomContentPadding)
    ) {
        itemsIndexed(suggestions) { _, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .applePressable(pressedScale = 0.98f, hapticOnClick = false) { onSelectSuggestion(item) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = HeartyTextMuted,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyLarge,
                    color = HeartyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Rounded.NorthWest,
                    contentDescription = "Select suggestion",
                    tint = HeartyTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchResultList(
    songs: List<Song>,
    currentlyPlayingId: String?,
    isPlaying: Boolean,
    bottomContentPadding: Dp,
    onSongClick: (Song) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RESULTS",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                color = HeartyTextMuted
            )
            Text(
                text = "${songs.size} results",
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp + bottomContentPadding)
        ) {
            itemsIndexed(
                items = songs,
                key = { index, song -> "${song.id}_$index" }
            ) { _, song ->
                SongListItem(
                    song = song,
                    isCurrentSong = song.id == currentlyPlayingId,
                    isPlaying = isPlaying && song.id == currentlyPlayingId,
                    onClick = { onSongClick(song) }
                )
            }
        }
    }
}

@Composable
private fun SongListItem(
    song: Song,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.98f, hapticOnClick = true, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(HeartySurfaceLow)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isCurrentSong) HeartyHighlight else HeartyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${song.artist} · ${song.formattedDuration}",
                style = MaterialTheme.typography.labelSmall,
                color = HeartyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isPlaying) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = "Now playing",
                tint = HeartyHighlight,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SearchIdleView(
    bottomContentPadding: Dp,
    onGenreClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp + bottomContentPadding)
    ) {
        Text(
            text = "Browse",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HeartyText
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BrowseGenres.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { genre ->
                        GenreTile(
                            genre = genre,
                            onClick = { onGenreClick(genre.query) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchLoadingView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = HeartyAccent,
            strokeWidth = 3.dp,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Searching…",
            style = MaterialTheme.typography.bodyMedium,
            color = HeartyTextMuted
        )
    }
}

@Composable
private fun SearchErrorView(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(HeartySurface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = HeartyAccent,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = HeartyText
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .applePressable(pressedScale = 0.94f, hapticOnClick = true, onClick = onRetry)
                .clip(CircleShape)
                .background(HeartyAccent)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Retry",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = HeartyOnAccent
            )
        }
    }
}
