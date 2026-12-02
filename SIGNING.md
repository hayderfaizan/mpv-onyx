# Release signing

Release builds are signed with the MPV Onyx release keystore. The keystore and its passwords are never committed to this repository.

GitHub Actions expects these repository secrets (Settings > Secrets and variables > Actions):

- `KEYSTORE_BASE64` — base64-encoded keystore file
- `KEYSTORE_PASSWORD` — keystore password
- `KEY_ALIAS` — key alias (`mpvonyx`)
- `KEY_PASSWORD` — key password

Local signed build:

```bash
KEYSTORE_PATH=/path/to/mpv-onyx-release.jks KEYSTORE_PASSWORD=... KEY_ALIAS=mpvonyx KEY_PASSWORD=... ./gradlew assembleStandardRelease
```

Keep a private backup of the keystore. Losing it means future updates cannot be signed with the same key.
