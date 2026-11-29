> [!NOTE]
> **Personal build** (this fork, branch `glass`). Nuvio TV with:
> - a **quality filter** on the stream list: 4K / 1080p / 720p / SD chips under the addon chips, for every addon;
> - `stremio:///detail/{type}/{id}` links open the title, like `nuvio://detail/...`.
>
> There are no releases here: use the official Nuvio. The filter is proposed upstream in a general form
> (badge groups shown as filter chips, NuvioMedia/NuvioTV#4924), so it shouldn't need a fork for long.
> [Glass TV](https://github.com/ElectricCowBoy123/glass-tv-launcher) works with the official Nuvio.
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
