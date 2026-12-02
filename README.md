# MPV Onyx

A local-first Android media player built on mpv/libmpv. MPV Onyx focuses on fast playback, broad codec support, original quality, and a clean modern interface — without streaming services.

## Features

- Broad format and codec support through libmpv/FFmpeg (MKV, MP4, WebM, HEVC, AV1, VP9, FLAC, Opus, DTS, TrueHD where supported by the device)
- Decoder modes: Auto (HW+ -> HW copy -> Software), HW+ direct, HW copy, Software
- Material 3 interface with dark/AMOLED defaults and mint accent
- Gestures: seek, volume, brightness, pinch zoom, pan-and-zoom, subtitle drag
- Subtitles: ASS/SSA via libass, SRT, WebVTT, PGS, external subtitles, dual subtitles
- Playlists, chapters/bookmarks, A-B loop, frame navigation, playback speed, PiP, background playback
- mpv configuration and scripting support

## Downloads

Release APKs are published on GitHub Releases:

- `arm64-v8a` — recommended for most modern phones
- `armeabi-v7a` — older 32-bit devices
- `universal` — all architectures in one APK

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
- LinkedIn: [@hayderfaizan](https://www.linkedin.com/in/hayderfaizan)
- WhatsApp: @hayderfaizan

## License

MPV Onyx is based on mpvEx. App code is licensed under Apache-2.0 (see `LICENSE`). Bundled libmpv/FFmpeg components carry their own licenses; see `NOTICE.md`.

## Credits

- [mpv](https://mpv.io/) and [mpv-android](https://github.com/mpv-android/mpv-android)
- [mpvEx](https://github.com/marlboro-advance/mpvex)
- [FFmpeg](https://ffmpeg.org/)
