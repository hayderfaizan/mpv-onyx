# MPV Onyx v0.7.5

A local-first Android media player built on mpv/libmpv — fast playback, broad codec support, original quality. No streaming services.

## What's fixed

- Library badges now show codec and HDR too (for example MKV, 1080p, H.265, HDR10, 24 fps) next to the file name and file size, from the same cached file check as before — no extra slowdown
- Background playback service no longer starts for every video: it now runs only when automatic background playback is on, the headset button is armed, or audio-only is on. Less battery use, no notification you did not ask for
- Dynamic refresh rate now reads the real playback frame rate (correct for variable-frame-rate videos), never trades screen resolution for refresh rate, and restores the normal rate as soon as you turn it off
- Audio Sort & View dialog: the grid slider now says "Audio Grid" instead of "Folder Grid", and sort by Count is only offered on the Albums, Artists, and Folders tabs where it means something
- Equalizer no longer runs filters that do nothing: bands at 0 dB are skipped, and the Flat preset runs no filters at all
- Seeking no longer sometimes leaves the video paused: pause and resume on the seekbar are now immediate and in order
- Back button with background mode on, and always in music mode, now goes to the library and keeps playing with its notification, like a music player, instead of closing or minimizing the player
- Smart decoder choice: Auto mode no longer trusts Android's slow software decoders that pretend to be hardware (for example AV1 on phones without an AV1 chip); those formats go straight to mpv's fast software decode, same picture quality, smooth playback. Phones with real hardware decoding keep using it
- Fixed a crash when pressing Back on the main library screen: Back now leaves the library safely, returning to the player when music or background playback is running
- New app icon: mint play mark with an orbit ring on onyx black
- Small cleanups: dead code removed, README wording corrected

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
