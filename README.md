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
- gpu-next and Vulkan rendering options
- Debanding (None / CPU / GPU) with iterations, threshold, range, and grain controls
- Picture filters: brightness, saturation, gamma, contrast, hue, sharpness
- Optional Anime4K upscaling shaders
- Thermal guard: reduces picture processing when the device gets hot
- Precise seeking and a playback statistics page

### Library and browsing
- Folder and file browser with video list, search, and sorting
- Playlists, recently played, and resume playback
- Media Info page with format badges, quick info tiles (resolution, file size, duration, bitrate), track summary, and Video/Audio/Subtitles tabs
- Optional folder-path display in the browser

### Player controls
- Gestures: seek, volume, brightness, pinch zoom, pan-and-zoom, long-press speed
- A-B loop, chapters and bookmarks, frame-by-frame navigation
- Playback speed control, sleep timer, screenshots
- Picture-in-picture and background playback
- Volume boost

### Subtitles and audio
- Subtitles: ASS/SSA via libass, SRT, WebVTT, PGS, DVB, external subtitles, dual subtitles
- Subtitle styling, position, and delay controls
- Audio track selection, audio delay, pitch correction, and channel options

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
