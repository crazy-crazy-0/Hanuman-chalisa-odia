<div align="center">

<img src="app/src/main/res/drawable-nodpi/home_hero.webp" alt="ଶ୍ରୀ ହନୁମାନ ଚାଳିଶା" width="420">

# ଶ୍ରୀ ହନୁମାନ ଚାଳିଶା

**A Hanuman Chalisa app in pure Odia — text, meanings, and the Hariharan recording, all offline.**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12.00-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![AGP](https://img.shields.io/badge/AGP-9.5.3-3DDC84?logo=android&logoColor=white)](https://developer.android.com/build)
[![minSdk](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Offline](https://img.shields.io/badge/offline-100%25-success)](#offline-by-design)
[![Permissions](https://img.shields.io/badge/permissions-none-success)](#offline-by-design)
[![Language](https://img.shields.io/badge/ଭାଷା-ଓଡ଼ିଆ-orange)](#the-odia-text)

[Features](#features) · [Install](#install) · [Build](#build) · [How the sync works](#audio-and-sync) · [Wiki](../../wiki) · [Releases](../../releases)

</div>

---

## What this is

Every screen of this app is in Odia: the dohas, the forty chaupais, the meanings, the
section headings, the buttons, the clock on the player — and every number is an Odia
numeral (୧ ୨ ୩). Nothing is in Hindi or English, and nothing needs a network.

The chalisa plays in Hariharan's voice while the reader highlights the exact line
being sung and scrolls to keep it on screen. Tap any verse to jump the recording there.

<div align="center">

| | |
|---|---|
| **ପାଠ** — all 43 verses | 2 dohas + 40 chaupais + closing doha, plus ଜୟଘୋଷ |
| **ଅର୍ଥ** — meaning | Odia meaning under every verse, toggleable |
| **ଶ୍ରବଣ** — listening | bundled 9:41 recording, per-line sync, seek bar |
| **ଗଣନା** — counting | how many times you have completed a paath |
| **ଅକ୍ଷର** — type size | five steps, remembered across launches |
| **ରାତ୍ରି** — night | full dark theme, follows the system |

</div>

## Features

- **Pure Odia UI.** One file, `OdiaStrings.kt`, holds every user-facing string. Odia
  numerals everywhere, including the player clock (୦୯:୪୧).
- **Line-by-line sync.** The current verse is outlined, the line being sung turns bold
  saffron, and the list follows the recording — animated, 140 ms ahead of the
  timestamp so it lands with the voice, not after it.
- **Tap to hear.** Tapping any verse seeks the recording to that verse.
- **Offline, always.** The text and the audio ship inside the APK. No INTERNET
  permission is declared, so the app *cannot* phone home even by accident.
- **Remembers you.** Font size, meaning visibility and your paath count persist in
  DataStore.
- **Compose only.** Single activity, MVVM, unidirectional data flow, no XML layouts.

## Install

Grab the APK from [Releases](../../releases) and open it on your phone
(Android 7.0 / API 24 or newer).

> The APK is signed with a **sideloading key** that is committed to this repo. That is
> fine for installing and for updates to install over each other — it is *not* a Play
> key. See [Build & Release](../../wiki/07-Build-and-Release) before you publish
> anything.

## Build

```bash
git clone https://github.com/crazy-crazy-0/Hanuman-chalisa-odia.git
cd Hanuman-chalisa-odia
./gradlew :app:assembleDebug
```

The recording is in the repository, so nothing is fetched before building.

The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

**Requirements:** JDK 17, Android SDK Platform **37.2** (`platforms;android-37.2`),
Build Tools 36+. `compileSdk = 37` with `compileSdkMinor = 2`, `targetSdk = 36`,
`minSdk = 24`.

Without the recording the app still builds and runs as a complete reader — the player
simply does not appear. That is deliberate: the audio is optional, the text is not.

## Dependencies — the app fetches nothing

At runtime this app has **no external dependencies at all**: no INTERNET permission, no
HTTP client, no WebView, no first-run download, no remote config. The text, the meanings
and the recording all live inside the APK, so the app behaves exactly as it does today
even if every URL in this README stops resolving.

Building is a different thing, and unavoidably so. Gradle downloads the Android Gradle
plugin, Kotlin and the Compose/AndroidX libraries from Google Maven and Maven Central on
the first build, and the wrapper downloads Gradle itself. Those are the tools that
*produce* the APK, not something the APK needs to run — every Android project works this
way. After one successful build the toolchain sits in your Gradle cache, and
`./gradlew --offline :app:assembleDebug` builds with no network at all.

The GitHub Actions workflow is only for publishing releases; it is not needed to build
or to use the app.

## Dependencies are vendored

`libs/m2/` is a complete Maven repository holding every artefact this build resolves —
807 files, 445 MB, in the standard layout (`<group as path>/<artifactId>/<version>/…`).
`settings.gradle.kts` puts it first, so the build never needs Google Maven or Maven
Central. Verified by building with `--offline` and an empty Gradle home:

```bash
gradle :app:assembleDebug --offline -g /tmp/empty-gradle-home
```

The two things that could not go in, and why:

| Piece | Size | Why it is not here |
|---|---|---|
| Gradle distribution | 129 MB | GitHub refuses any single file over 100 MB, so the wrapper cannot carry it |
| Android SDK: platform 37.2, build tools | ~1 GB | Google's SDK licence does not permit redistribution |

So a machine that has never built an Android app needs those two, once. Every library
the app compiles against comes from this repository, and once the SDK and Gradle are
present the build runs with the network unplugged.

## Stack

| Component | Version | Why |
|---|---|---|
| Android Gradle plugin | 9.5.3 | current stable; built-in Kotlin support |
| Gradle | 9.9.4 | AGP 9.5 requires 9.6+ |
| Kotlin | 2.5.0 | Compose 1.13 ships Kotlin 2.4 metadata; AGP's default 2.2 compiler cannot read it |
| Compose BOM | 2026.12.00 | Compose 1.13.1, Material3 1.5.0 |
| activity-compose | 1.13.0 | |
| lifecycle | 2.11.1 | viewmodel-compose + runtime-compose |
| DataStore | 1.3.0 | font size, meaning toggle, paath count |
| kotlinx-serialization | 1.13.0 | parsing the bundled dataset |

No Retrofit and no Room, on purpose: nothing is ever fetched, and the dataset is one
29 KB asset. A network stack and a database would be dead weight.

> **AGP 9 note:** Kotlin support is built in, so `org.jetbrains.kotlin.android` is
> deliberately not applied anywhere. The Kotlin plugins that *are* applied
> (`plugin.compose`, `plugin.serialization`) are pinned to 2.5.0.

## Project layout

```
app/src/main/
├── assets/
│   ├── chalisa_odia.json     43 verses + meanings + timings  (29 KB)
│   └── audio/                the recording goes here (git-ignored)
├── java/com/hanumanchalisa/odia/
│   ├── MainActivity.kt       single activity, edge-to-edge
│   ├── OdiaChalisaApp.kt     manual DI container
│   ├── data/                 models, repository, player, preferences
│   └── ui/                   view model, home, reader, theme, Odia strings
└── res/                      theme, launcher icon, hero artwork
```

## Audio and sync

The recording is the T-Series release sung by **Hariharan** (music Lalit Sen and
Chander, 1992), 9:41.75 long.

**Rights:** the words of the chalisa are public domain; this recording is not. It is
committed to this repository on purpose — the app is useless as a listen-along reader if
the audio disappears from the internet, and the archive.org copy is a user upload that
could go at any time. That makes the file public, so treat this repository as personal
archive rather than a distributable product: publishing an APK that contains the
recording needs permission from T-Series, or a recording you own.

There is nothing to download, at build time or at run time: the recording is a file in
this repository.

**Timings** are per sung line. Two independent sync sheets for this exact performance
were used and cross-checked against each other and against the official T-Series
chapter marks; the verse-to-verse gaps come out at the recitation's own rhythm
(~5.3 s between the two lines of a verse, ~10.4 s at a verse break).

Read the full method, the table of anchors, and how to re-time a different recording
in the wiki: **[Audio and Sync →](../../wiki/05-Audio-and-Sync)**

## The Odia text

The verse text follows the Gita Press (Gorakhpur) recension written in Odia script —
which is why it reads ଫଲ / ଚରନ / ବିମଲ rather than ଫଳ / ଚରଣ / ବିମଳ. Those are the Awadhi
forms transcribed, exactly as Odia chalisa books print them.

Every character in the dataset is inside the Odia Unicode block (U+0B00–U+0B7F) apart
from spaces and punctuation. The verse order, count and metre come from
[anonatul/hanuman-chalisa-api](https://github.com/anonatul/hanuman-chalisa-api), which
ships Devanagari and English only — the Odia text and meanings were sourced separately.

## Documentation

The **[wiki](../../wiki)** is the manual:

| Page | What it covers |
|---|---|
| [Getting Started](../../wiki/01-Getting-Started) | clone, build, run, requirements |
| [Project Structure](../../wiki/02-Project-Structure) | every file and what it is for |
| [Architecture](../../wiki/03-Architecture) | MVVM, the state flow, why the position is separate |
| [The Odia Text](../../wiki/04-The-Odia-Text) | sources, orthography, the dataset schema |
| [Audio and Sync](../../wiki/05-Audio-and-Sync) | how the timings were made and how to redo them |
| [Design System](../../wiki/06-Design-System) | palette, type scale, numerals, motion |
| [Build and Release](../../wiki/07-Build-and-Release) | signing, the release workflow, checksums |
| [Troubleshooting](../../wiki/08-Troubleshooting) | "app not installed" and friends |
| [Roadmap and Legal](../../wiki/09-Roadmap-and-Legal) | what is next, what the licence does and does not cover |

## Contributing

Issues and pull requests are welcome — especially corrections to the Odia text, which
matter more than any code change here. Please say which printed edition or source you
are comparing against.

## Credits

- **ଗୋସ୍ୱାମୀ ତୁଳସୀଦାସ** — the Hanuman Chalisa, written in Awadhi in the sixteenth century.
- **Hariharan**, Lalit Sen and Chander, **T-Series** — the recording.
- [anonatul/hanuman-chalisa-api](https://github.com/anonatul/hanuman-chalisa-api) — the canonical verse structure.
- The artwork in `res/drawable-nodpi/` is the app owner's own.

<div align="center">

**ଜୟ ଶ୍ରୀ ରାମ ॥ ଜୟ ହନୁମାନ ॥**

</div>
