# Project: Hearty Music — personal YT Music-style Android app

## Who I'm working with
Sonny, junior dev. Strong in TypeScript/React/Next.js, new to native Android.
- Keep replies terse. When introducing an Android concept, give a 1-2 line mental model, mapping it to React where it fits (e.g. ViewModel ≈ Zustand store, Composable ≈ component, StateFlow ≈ state).
- Explain the "why" briefly, then fix. Don't dump walls of text.

## Goal
Personal-use app (sideloaded APK, never Play Store). Browse/search music, play it
in the background, show lyrics, favorites, playlists, share songs/playlists.

## Stack (do not change without asking)
- Kotlin + Jetpack Compose + Material 3, single module, MVVM
  (ViewModel + Repository + StateFlow)
- Navigation Compose, Coil for images, DataStore for settings
- Media3 (ExoPlayer + MediaSessionService) for playback
- NewPipeExtractor (via JitPack) for search + audio stream URLs
  - Needs a custom `Downloader` implementation using OkHttp
  - Stream URLs expire: resolve the URL right before playback (ResolvingDataSource), never at queue time
- LRCLIB (https://lrclib.net) for lyrics, synced (LRC) with plain fallback
- Room for local data. NO backend, NO server database in v1.
- DI: manual or Koin. No Hilt.
- Check the latest stable versions of every dependency before adding. Don't guess versions.

## Features (v1 order)
1. Search + play audio
2. Background playback + notification/lock-screen controls
3. Favorites, playlists (Room)
4. Lyrics (synced, auto-scroll)
5. Sharing:
   - Song: Android share sheet with a music.youtube.com link
   - Playlist: export compact share code (gzip + base64 of name + video IDs) or .json file via share sheet; import by paste or open file

## UI / design
Minimal, modern dark-mode music player. Clean flat surfaces, high contrast, zero clutter.
- Palette: source of truth is `ui/theme/Color.kt` (`Hearty*` tokens): bg `#222831`, deep bg `#1A1F26`, surface `#393E46`, surface low `#2B313B`, accent `#00ADB5`, active highlight `#00FFF5`, text `#EEEEEE`, muted `#9BA4B5`, on-accent `#12161B`. Use tokens, never raw hex in screens.
- Clean rounded corners (8–24dp), flat dark surfaces, no harsh borders or drop shadows
- Font: Plus Jakarta Sans (downloadable Google Fonts, `ui/theme/Type.kt`)
- Big album art on the player screen, simple bottom nav (Home, Search, Library)
- Unified dark theme across all screens and system bars

## Rules
- Plan before coding any new feature; list the files you'll touch.
- Small commits, one feature at a time. Stop after each phase so I can test on my phone.
- No `!!`, no hardcoded strings (use strings.xml), no giant composables (split them).
- Handle failures: extractor errors, no internet, expired URL -> retry once, then show a friendly message.
- Don't add libraries I didn't approve.
- Personal-use only. Don't add anything meant for publishing or monetizing.

## Status
Done: Phase 0 scaffold, 1 search+play, 2 background playback, 3 Room (favorites, history, playlists + add-to-playlist), Media3 multi-item queue + diversified radio autoplay, lyrics (synced + full-screen + LRCLIB `/api/search` fallback), stream URL TTL cache + auto-skip on unplayable tracks, `music.youtube.com` song sharing, unified dark-mode UI overhaul (Bibble & placeholder UI removed).
Next / known gaps:
- Playlist management UI: wire `deletePlaylist` and `removeSongFromPlaylist` in `LibraryScreen`.
- Playlist sharing: export/import share code (gzip + base64) or `.json` file not yet built.
- Code hygiene: extract remaining hardcoded UI strings to `strings.xml`, split large screen files if needed.

## Build & run (Windows)
- JDK: `$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"`
- Build + install on USB phone: `.\gradlew.bat installDebug`
- adb: `C:\Users\sonny\AppData\Local\Android\Sdk\platform-tools\adb.exe`
