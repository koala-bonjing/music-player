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
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonny.heartymusic.R
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.ui.components.BrowseGenres
import com.sonny.heartymusic.ui.components.GenreTile
import com.sonny.heartymusic.ui.theme.HeartyAccent
import com.sonny.heartymusic.ui.theme.HeartyBg
import com.sonny.heartymusic.ui.theme.HeartyHighlight
import com.sonny.heartymusic.ui.theme.HeartyOnAccent
import com.sonny.heartymusic.ui.theme.HeartyOutline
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
    val musicPredictions by viewModel.musicPredictions.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val focusManager = LocalFocusManager.current

    val showSuggestions = (suggestions.isNotEmpty() || musicPredictions.isNotEmpty()) && query.isNotBlank()
    var latestSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var latestError by remember { mutableStateOf("") }
    var latestSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var latestMusicPredictions by remember { mutableStateOf<List<Song>>(emptyList()) }
    if (showSuggestions) {
        latestSuggestions = suggestions
        latestMusicPredictions = musicPredictions
    }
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
        SearchHeader()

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
                        query = query,
                        suggestions = if (showSuggestions) suggestions else latestSuggestions,
                        musicPredictions = if (showSuggestions) musicPredictions else latestMusicPredictions,
                        onSelectSuggestion = { suggestion ->
                            focusManager.clearFocus()
                            viewModel.selectSuggestion(suggestion)
                        },
                        onPlaySong = { song ->
                            focusManager.clearFocus()
                            viewModel.playSong(song)
                        },
                        onPlayNext = viewModel::playNext,
                        onAddToQueue = viewModel::addToQueue,
                        bottomContentPadding = bottomContentPadding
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
private fun SearchHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineLarge,
            color = HeartyText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(HeartySurface.copy(alpha = 0.8f))
                .border(0.5.dp, HeartyOutline.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = stringResource(R.string.cd_account_profile),
                tint = HeartyText,
                modifier = Modifier.size(22.dp)
            )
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
            .height(52.dp)
            .border(0.5.dp, HeartyOutline.copy(alpha = 0.5f), CircleShape),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(
                text = stringResource(R.string.search_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = HeartyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.search_title),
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
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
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
    query: String,
    suggestions: List<String>,
    musicPredictions: List<Song>,
    onSelectSuggestion: (String) -> Unit,
    onPlaySong: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    bottomContentPadding: Dp
) {
    val textPredictions = remember(suggestions) { suggestions.take(3) }
    val songPredictions = remember(musicPredictions) { musicPredictions.take(5) }
    val trimmedQuery = remember(query) { query.trim() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp + bottomContentPadding)
    ) {
        itemsIndexed(
            items = textPredictions,
            key = { index, item -> "suggestion_${index}_$item" }
        ) { index, suggestion ->
            if (index > 0) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = HeartyOutline.copy(alpha = 0.3f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .applePressable(pressedScale = 0.98f, hapticOnClick = false) {
                        onSelectSuggestion(suggestion)
                    }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = HeartyTextMuted,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = buildAnnotatedString {
                        if (trimmedQuery.isNotEmpty() && suggestion.startsWith(trimmedQuery, ignoreCase = true)) {
                            withStyle(SpanStyle(color = HeartyText)) {
                                append(suggestion.substring(0, trimmedQuery.length))
                            }
                            withStyle(SpanStyle(color = HeartyTextMuted)) {
                                append(suggestion.substring(trimmedQuery.length))
                            }
                        } else {
                            withStyle(SpanStyle(color = HeartyText)) {
                                append(suggestion)
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Rounded.NorthWest,
                    contentDescription = stringResource(R.string.cd_select_suggestion),
                    tint = HeartyTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (songPredictions.isNotEmpty()) {
            if (textPredictions.isNotEmpty()) {
                item(key = "predictions_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            itemsIndexed(
                items = songPredictions,
                key = { index, song -> "prediction_${song.id}_$index" }
            ) { _, song ->
                MusicPredictionRow(
                    song = song,
                    onPlaySong = { onPlaySong(song) },
                    onPlayNext = { onPlayNext(song) },
                    onAddToQueue = { onAddToQueue(song) }
                )
            }
        }
    }
}

@Composable
private fun MusicPredictionRow(
    song: Song,
    onPlaySong: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val thumbShape = RoundedCornerShape(4.dp)
    val metaText = formatSongMetaWithTnum(
        fullText = stringResource(R.string.search_song_meta, song.artist, song.formattedDuration),
        duration = song.formattedDuration
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.98f, hapticOnClick = true, onClick = onPlaySong)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(thumbShape)
                .background(HeartySurfaceLow)
                .border(0.5.dp, HeartyOutline.copy(alpha = 0.4f), thumbShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                color = HeartyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodyMedium,
                color = HeartyTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = stringResource(R.string.cd_more_options, song.title),
                    tint = HeartyTextMuted
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = HeartySurface
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.action_play_now),
                            color = HeartyText
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onPlaySong()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.action_play_next),
                            color = HeartyText
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onPlayNext()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.action_add_to_queue),
                            color = HeartyText
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onAddToQueue()
                    }
                )
            }
        }
    }
}

private fun formatSongMetaWithTnum(fullText: String, duration: String): AnnotatedString {
    val durationStart = fullText.lastIndexOf(duration)
    return buildAnnotatedString {
        if (durationStart >= 0) {
            append(fullText.substring(0, durationStart))
            withStyle(SpanStyle(fontFeatureSettings = "tnum")) {
                append(duration)
            }
            append(fullText.substring(durationStart + duration.length))
        } else {
            append(fullText)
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
                text = stringResource(R.string.search_results_header),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                color = HeartyTextMuted
            )
            Text(
                text = stringResource(R.string.search_results_count, songs.size),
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
                text = buildAnnotatedString {
                    append("${song.artist} · ")
                    withStyle(SpanStyle(fontFeatureSettings = "tnum")) {
                        append(song.formattedDuration)
                    }
                },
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
                contentDescription = stringResource(R.string.cd_now_playing),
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
            text = stringResource(R.string.search_browse_header),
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
            text = stringResource(R.string.search_loading),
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
                text = stringResource(R.string.search_retry),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = HeartyOnAccent
            )
        }
    }
}
