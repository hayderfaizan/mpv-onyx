# MPV Onyx

A local-first Android media player built on mpv/libmpv. MPV Onyx focuses on fast playback, broad codec support, original quality, and a clean modern interface — without streaming services. Everything plays from your own files; there are no streaming, server, or torrent features.

## Features

### Playback and codecs
- libmpv/FFmpeg playback engine
- Containers: MKV, MP4, MOV, WebM, TS, FLV, AVI, WMV, and more
- Video codecs: H.264, HEVC (8/10-bit), AV1, VP9, VP8, MPEG-2, MPEG-4, VC-1
- Audio codecs: AAC, MP3, FLAC, Opus, Vorbis, AC-3, E-AC-3, DTS, TrueHD (where supported by the device)
- HDR10, HLG, and Dolby Vision handling with tone-mapping fallback
- HDR output toggle (HDR passthrough or SDR tone-mapping)

### Decoding and picture
- Decoder modes: Auto (HW+ -> HW copy -> Software fallback), HW+ direct, HW copy, Software
- Smart decoder choice: formats without a real hardware decoder on your phone (for example AV1 on phones without an AV1 chip) use mpv's fast software decode instead of Android's slow software decoders that pretend to be hardware
- gpu-next and Vulkan rendering options
- Debanding (None / CPU / GPU) with iterations, threshold, range, and grain controls
- Picture filters: brightness, saturation, gamma, contrast, hue, sharpness
- Optional Anime4K upscaling shaders
- Thermal guard: reduces picture processing when the device gets hot
- Dynamic refresh rate: matches the screen refresh rate to the video frame rate (off by default)
- Precise seeking and a playback statistics page

### Library and browsing
- Folder and file browser with video list, search, and sorting
- Format badges on file rows in the library, next to the file name and file size (container, resolution, codec, HDR, frame rate)
- Audio tab on the main screen: a full music library with Songs, Albums, Artists, Playlists, and Folders tabs, search, and a Sort & View Options dialog just like the main window, with audio options: sort by Title, Date, Size, or Count, order, List/Grid layout with grid columns, and row fields (full name, path, total songs, total duration, folder size, date). Playlists include Favorites and your own created playlists — long-press a song to add it. Tapping a song plays it audio-only, with Next/Previous through the list, on a stripped audio-only player screen with just repeat, shuffle, speed, lock, background, and More (sleep timer inside More) — no video controls
- Playlists, recently played, and resume playback
- Media Info page with format badges, quick info tiles (resolution, file size, duration, bitrate), track summary, and Video/Audio/Subtitles tabs
- Optional folder-path display in the browser

### Player controls
- Gestures: seek, volume, brightness, pinch zoom, pan-and-zoom, long-press speed
- A-B loop, chapters and bookmarks, frame-by-frame navigation
- Playback speed control, sleep timer, screenshots
- Picture-in-picture and background playback: tap the headset button to arm background mode — the video keeps playing on screen, and locking the phone or pressing Home afterwards keeps the audio playing
- Volume boost

### Subtitles and audio
- Subtitles: ASS/SSA via libass, SRT, WebVTT, PGS, DVB, external subtitles, dual subtitles
- Subtitle styling, position, and delay controls
- Audio track selection, audio delay, pitch correction, and channel options
- 10-band equalizer with presets (Flat, Rock, Pop, Jazz, Classical, Bass, Treble, Vocal)
- Audio-only mode: the Audio tab plays audio files with the video off; a switch in Settings → Audio does the same for video files

### Customization
- Material 3 interface with dark/AMOLED defaults and mint accent, compact layout
- Built-in mpv.conf editor and mpv scripting support
- Custom Lua buttons
- Decoder, gesture, subtitle, audio, and appearance settings

## Downloads

Release APKs are published on GitHub Releases:

- `arm64-v8a` — recommended for most modern phones
- `armeabi-v7a` — older 32-bit devices
- `universal` — all architectures in one APK
- `x86` / `x86_64` — emulators and x86 devices

## Build

Requirements: JDK 17 and Android SDK (compile SDK 37).

```bash
./gradlew assembleStandardDebug
```

APKs are generated under `app/build/outputs/apk/standard/debug/`.

## Support

If MPV Onyx is useful to you, you can support development:

- Ethereum (ERC20): `0xb55ca387e48859de59875e2629b1c2cb104ed79a`
- Binance Pay ID: `99510162`

## Contact

- Email: hayderfaizan@yahoo.com
- Telegram: [@hayderfaizan](https://t.me/hayderfaizan)
- WhatsApp: @hayderfaizan

## License

MPV Onyx is based on mpvEx. App code is licensed under Apache-2.0 (see `LICENSE`). Bundled libmpv/FFmpeg components carry their own licenses; see `NOTICE.md`.

## Credits

- [mpv](https://mpv.io/) and [mpv-android](https://github.com/mpv-android/mpv-android)
- [mpvEx](https://github.com/marlboro-advance/mpvex)
- [FFmpeg](https://ffmpeg.org/)
