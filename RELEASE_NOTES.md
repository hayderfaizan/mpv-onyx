# MPV Onyx v0.7.0

A local-first Android media player built on mpv/libmpv — fast playback, broad codec support, original quality. No streaming services.

## What's new

- Format badges on file rows in the library: the same small chips from Media Info (container, resolution, frame rate) now appear next to the file name and file size, before playing
- 10-band equalizer in Settings → Audio, with presets (Flat, Rock, Pop, Jazz, Classical, Bass, Treble, Vocal) and per-band sliders from 31 Hz to 16 kHz
- Dynamic refresh rate in Settings → Decoder (off by default): matches the screen refresh rate to the video frame rate, for example 24 fps video on a 24 Hz screen, and falls back to the normal rate when unsupported
- Audio tab on the main screen, now a full music library: Songs, Albums, Artists, Playlists, and Folders tabs, search, and a Sort & View Options dialog just like the main window, with audio options: sort by Title, Date, Size, or Count, order, List/Grid layout with grid columns, and row fields (full name, path, total songs, total duration, folder size, date). Playlists include Favorites and your own created playlists — long-press a song to add it. Tap a song to play it audio-only with a music-player screen, with Next/Previous through the list. The audio player shows only audio controls — repeat, shuffle, speed, sleep timer, and lock — with no video controls, filters, stats, or Anime4K. Pressing Home keeps the audio playing. A switch in Settings → Audio does the same for video files
- Background playback fixed: tap the headset button to turn background mode on — the video keeps playing on screen. Locking the phone or pressing Home afterwards keeps the audio playing (like MX Player)

## Highlights

- libmpv/FFmpeg engine: MKV, MP4, MOV, WebM, TS, FLV, AVI, WMV; H.264, HEVC, AV1, VP9, FLAC, Opus, AC-3, DTS, TrueHD where supported by the device
- HDR10/HLG/Dolby Vision handling with tone-mapping, plus an HDR output toggle
- Decoder modes: Auto (HW+ -> HW copy -> Software), HW+ direct, HW copy, Software; gpu-next and Vulkan options; dynamic refresh rate
- Debanding and picture filters (brightness, saturation, gamma, contrast, hue, sharpness), optional Anime4K, thermal guard
- Folder/file browser with search, playlists, recently played, and resume; format badges on file rows
- Media Info with format badges, quick info tiles, track summary, and Video/Audio/Subtitles tabs
- Gestures: seek, volume, brightness, pinch zoom, pan-and-zoom, long-press speed
- A-B loop, chapters/bookmarks, frame navigation, playback speed, sleep timer, screenshots, PiP, background playback, volume boost
- 10-band equalizer with presets; Audio tab with Songs, Albums, Artists, Playlists, and Folders, search, sorting, and playlists; background playback
- Subtitles: ASS/SSA via libass, SRT, WebVTT, PGS, external and dual subtitles, styling/position/delay; audio delay, pitch correction, channel options
- Material 3 dark/AMOLED interface with mint accent; mpv.conf editor, Lua custom buttons, and scripting support
- Local files only — no streaming services

## Downloads

- `arm64-v8a` — recommended for most modern phones
- `armeabi-v7a` — older 32-bit devices
- `universal` — all architectures in one APK
- `x86` / `x86_64` — emulators and x86 devices

## Support

- Ethereum (ERC20): `0xb55ca387e48859de59875e2629b1c2cb104ed79a`
- Binance Pay ID: `99510162`
- Email: hayderfaizan@yahoo.com
- Telegram / WhatsApp: @hayderfaizan
