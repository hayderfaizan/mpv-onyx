# MPV Onyx v0.6.0

A local-first Android media player built on mpv/libmpv — fast playback, broad codec support, original quality. No streaming services.

## What's new

- Media Info redesigned with an overview card, small format badges, quick info tiles, track summary, and Video/Audio/Subtitle tabs
- HDR output toggle in Settings → Decoder (HDR passthrough or SDR tone-mapping)
- Thermal guard: reduces picture processing when the device gets hot
- Main/files screen is about 20% more compact; playback controls about 10% smaller
- Folder path is hidden by default (can be turned back on in settings)
- Removed the on-screen subtitle drag gesture; subtitle position is adjusted in subtitle settings
- Fixed the About screen (MPV Onyx branding, support and contact info)

## Highlights

- libmpv/FFmpeg engine: MKV, MP4, MOV, WebM, TS, FLV, AVI, WMV; H.264, HEVC, AV1, VP9, FLAC, Opus, AC-3, DTS, TrueHD where supported by the device
- HDR10/HLG/Dolby Vision handling with tone-mapping, plus an HDR output toggle
- Decoder modes: Auto (HW+ -> HW copy -> Software), HW+ direct, HW copy, Software; gpu-next and Vulkan options
- Debanding and picture filters (brightness, saturation, gamma, contrast, hue, sharpness), optional Anime4K, thermal guard
- Folder/file browser with search, playlists, recently played, and resume
- Media Info with format badges, quick info tiles, track summary, and Video/Audio/Subtitles tabs
- Gestures: seek, volume, brightness, pinch zoom, pan-and-zoom, long-press speed
- A-B loop, chapters/bookmarks, frame navigation, playback speed, sleep timer, screenshots, PiP, background playback, volume boost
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
