> [!NOTE]
> **Glass TV build** (this fork, branch `glass`). Nuvio TV with:
> - a **quality filter** on the stream list: 4K / 1080p / 720p / SD chips under the addon chips, for every addon;
> - `stremio:///detail/{type}/{id}` links open the title, like `nuvio://detail/...`;
> - a read-only **Continue watching** provider (`content://com.nuvio.tv.glass/continue_watching`) for the
>   [Glass TV](https://github.com/ElectricCowBoy123/glass-tv-launcher) home screen. Only apps signed with the
>   same key can read it (signature permission `com.nuvio.tv.permission.READ_CONTINUE_WATCHING`).
>
> The APK on this fork's [releases](https://github.com/ElectricCowBoy123/NuvioTV/releases/latest) is signed
> with Glass TV's key, so it can't update over the official Nuvio app: uninstall that first.
>
> Building it yourself: accounts, sync, QR login, TMDB and Trakt need the client settings the official
> CI injects (`NUVIO_SUPABASE_URL`, `NUVIO_SUPABASE_ANON_KEY`, `TMDB_API_KEY`, `TRAKT_CLIENT_ID`, ...)
> in `local.properties`. Without them the app builds and plays, but can't sign in.
> Not affiliated with NuvioMedia.

<div align="center">

  <img src="assets/brand/app_logo_wordmark.png" alt="Nuvio" width="300" />

  <p>
    A free, open-source media app for your phone, your desktop, and the TV you already own.
    <br />
    Bring your own sources. Nuvio turns them into a library with artwork, ratings, subtitles, and your place saved on every screen.
  </p>

  [Website](https://nuvio.tv) · [GitHub releases](https://github.com/NuvioMedia/NuvioTV/releases/latest) · [Support Nuvio](https://nuvio.tv/support)

</div>

## Get Nuvio TV

- [Android TV on Google Play](https://play.google.com/store/apps/details?id=com.nuvio.app)
- [Android TV APK](https://github.com/NuvioMedia/NuvioTV/releases/latest)

## Build from source

```bash
git clone https://github.com/NuvioMedia/NuvioTV.git
cd NuvioTV
./gradlew :app:assembleFullDebug
```

Nuvio TV is built with Kotlin, Jetpack Compose, TV Material 3, and Media3. Development requires Android Studio, a JDK, and the Android SDK.

## License

[GNU General Public License v3.0](./LICENSE)
