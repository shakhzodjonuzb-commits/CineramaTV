# Cinerama TV

Minimal native IPTV player for Android TV and Windows. It plays the configured HLS stream URL pattern:

`https://stream2.cinerama.uz/{1000 + channel}/tracks-v1a1/mono.m3u8`

Examples: channel 16 → stream 1016; channel 263 → stream 1263.

## Android TV
- Kotlin + AndroidX Media3 ExoPlayer
- Fullscreen video, no playback controls
- DPAD digits enter a channel; OK opens the on-screen number pad
- CH+/CH- changes channels
- Small channel label at the screen edge

## Windows
- Native WPF desktop application (.NET 8)
- LibVLC playback engine
- No portable bundle: installer is generated with Inno Setup
- Number keys enter a channel; Enter tunes; PageUp/PageDown change channels

## Build
See `.github/workflows/build.yml`. It builds:
- Android Debug APK
- Windows self-contained app publish output and an installable Setup.exe

The Windows installer is an installer, not a portable executable. It creates Start Menu and optional Desktop shortcuts.

## Important
This project implements the URL pattern supplied in the conversation. Stream availability, authorization, and server-side behavior are controlled by the stream provider.
