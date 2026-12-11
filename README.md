<div align="center">
  <img src="assets/icon/icon.png" alt="ytm-rs app icon" width="88">
  <h1>ytm-rs</h1>
  <p><strong>A native YouTube Music player for Android.</strong></p>
  <p>Built with Rust, egui, and rodio. Lightweight and free of an embedded browser.</p>
  <p>
    <a href="https://github.com/grapedjuice/ytm-rs/releases/latest"><img src="https://img.shields.io/github/v/release/grapedjuice/ytm-rs?style=flat-square&color=ff4e45" alt="Latest release"></a>
    <a href="https://github.com/grapedjuice/ytm-rs/releases"><img src="https://img.shields.io/github/downloads/grapedjuice/ytm-rs/total?style=flat-square&color=ff4e45" alt="Downloads"></a>
    <img src="https://img.shields.io/badge/platform-Android%2010%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 10 and later">
    <a href="LICENSE"><img src="https://img.shields.io/github/license/grapedjuice/ytm-rs?style=flat-square&color=333" alt="GPL-3.0 license"></a>
  </p>
  <p>
    <a href="https://grapedjuice.github.io/ytm-rs/">Website</a> ·
    <a href="https://github.com/grapedjuice/ytm-rs/releases/latest">Downloads</a> ·
    <a href="PRIVACY.md">Privacy</a> ·
    <a href="https://github.com/grapedjuice/ytm-rs/discussions">Discussions</a> ·
    <a href="https://discord.gg/wj9ycNgHV6">Discord</a>
  </p>
</div>

<p align="center">
  <img src="docs/readme/UI.png" alt="Three dark-themed mobile music app screens showing the home feed, lyrics player, and search results" width="100%">
</p>

## About

ytm-rs is an open-source YouTube Music client with a native interface and audio player. Browse and search without signing in; sign in with Google to access your home feed, library, likes, and history.

## Features

- **Music discovery:** Home feed, Explore, search, charts, moods, albums, artists, playlists, podcasts, and your library.
- **Playback:** Queue, autoplay, gapless playback, crossfade, shuffle, Smart shuffle, song radio, repeat, sleep timer, A-B repeat, and skip silence.
- **Lyrics:** Synchronized karaoke lyrics, romanization, translations, and per-song timing adjustments.
- **Appearance:** Light and dark themes, customizable accent colors, bundled or installed fonts, and animated Now Playing backgrounds.
- **Audio:** 10-band equalizer, normalization, playback speed, pitch control, and Android media controls.
- **Downloads:** Save songs with tags, artwork, and available lyrics for offline playback. Organize downloads by album or playlist.
- **Listen together:** Share a jam with up to 16 listeners. The host can control playback and decide whether guests can add songs.
- **Connections:** Spotify playlist and Liked Songs transfer, Last.fm and ListenBrainz scrobbling, and Discord Rich Presence.
- **Android:** Native ARM64 app for Android 10 and later, with touch-friendly portrait and landscape layouts.

Android does not currently support changing the downloads folder, selecting files for uploads or playlist covers, or Chromecast.

## Install

Download the APK from [the latest release](https://github.com/grapedjuice/ytm-rs/releases/latest). It requires Android 10 or later on an ARM64 device.

## Get started

1. Open **Settings › Account** and sign in with Google to use your feed and library. You can browse and search while signed out.
2. Select a theme in **Settings › Themes**.
3. Use **Settings › Lyrics**, **Playback**, and **Sound** to adjust lyrics, playback, and audio preferences.

See [Privacy](PRIVACY.md) for what services the app connects to and why. Update checks use the GitHub API; if a shared network hits its unauthenticated request limit, set `YTM_GITHUB_TOKEN` to a token with no permissions.

## Build from source

See the [Android build guide](android/README.md) for SDK requirements and APK build instructions.

### Optional integrations

Last.fm support is disabled unless `YTM_LASTFM_API_KEY` and `YTM_LASTFM_API_SECRET` are set at build time. Create your own key at [last.fm/api](https://www.last.fm/api/account/create); never commit credentials.

The Listen Together relay in `server/` is a separate Cloudflare Worker. The app uses the hosted relay by default. To run it locally, start `npx wrangler dev --local` in `server/` and set `YTM_JAM_SERVER=ws://127.0.0.1:8787`.

## Notes

- Lyrics availability depends on the track and its providers. Machine translations and romanization may be inaccurate.
- The first song after launch can take a few seconds while YouTube's player initializes.
- Premium and age-restricted playback depend on account access. Some fallback paths require Node.js; the app can download it when needed.
- Listen Together relays playback state, not audio. Each listener streams music from YouTube Music.
- ytm-rs is an unofficial client. Changes to YouTube Music or third-party services can affect playback, sign-in, and lyrics.

## Contributing

Bug reports and ideas are welcome in [GitHub Issues](https://github.com/grapedjuice/ytm-rs/issues); questions belong in [Discussions](https://github.com/grapedjuice/ytm-rs/discussions) or [Discord](https://discord.gg/wj9ycNgHV6). Before opening a pull request, read [`CONTRIBUTING.md`](CONTRIBUTING.md). Translation instructions are in [`TRANSLATING.md`](TRANSLATING.md).

## Acknowledgements

- [egui](https://github.com/emilk/egui), [rodio](https://github.com/RustAudio/rodio), and Symphonia power the native interface and audio playback.
- YouTube Music provides the browsing and search APIs used by the app.
- [yt-dlp](https://github.com/yt-dlp/yt-dlp), [workers-rs](https://github.com/cloudflare/workers-rs), and [Cloudflare Durable Objects](https://developers.cloudflare.com/durable-objects/) support stream decoding and Listen Together.
- The animated background and theme presets are adapted from [Better Lyrics](https://github.com/better-lyrics), with credit to their creators.
- Song recognition includes code from [SongRec](https://github.com/marin-m/SongRec), licensed under GPL-3.0.
- Bundled fonts include Inter, DM Sans, Google Sans Flex, Figtree, and Instrument Sans (SIL OFL 1.1). Icons are from Lucide.

## License

ytm-rs is licensed under [GPL-3.0](LICENSE).
