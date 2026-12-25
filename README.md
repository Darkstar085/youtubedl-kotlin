# youtubedl-kotlin

A Kotlin-first Android library for running [yt-dlp](https://github.com/yt-dlp/yt-dlp) on Android. It
bundles the Python runtime and provides optional FFmpeg and aria2 support.

## Overview

- **Language:** Kotlin
- **Minimum Android version:** Android 11 (API 30)
- **Supported ABI:** `arm64-v8a` only
- **Build requirements:** JDK 17 and Android SDK
- **License:** GPL-3.0; see [LICENSE](LICENSE)

## Modules

| Module | Purpose |
|--------|---------|
| `:library` | Core yt-dlp integration, Python runtime, request execution, and media information |
| `:ffmpeg` | Optional FFmpeg/ffprobe runtime for media processing, merging, and extraction |
| `:aria2c` | Optional aria2 runtime for external downloads |
| `:demo` | Jetpack Compose app for testing metadata extraction and downloads against the local modules |

The core `:library` module is the starting point. Include `:ffmpeg` or `:aria2c` only when your app
needs those features.

## Getting started

### 1. Add the project

Include this repository as a Gradle project or add its modules to your Android project. The module
names are `:library`, `:ffmpeg`, and `:aria2c`.

### 2. Initialize the core library

Call initialization with your application context before requesting media information or starting a
download. For example, from your `Application.onCreate()`:

```kotlin
import android.app.Application
import com.sipun.youtubedl_android.YoutubeDL

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        YoutubeDL.init(this)
    }
}
```

### 3. Read media information

```kotlin
import com.sipun.youtubedl_android.YoutubeDL

val info = YoutubeDL.getInfo(url)
val title = info.title
```

### 4. Run a download

```kotlin
import com.sipun.youtubedl_android.YoutubeDL
import com.sipun.youtubedl_android.YoutubeDLRequest

val request = YoutubeDLRequest(url)
    .addOption("-o", outputFile.absolutePath)

val response = YoutubeDL.execute(request)
```

Run initialization, metadata requests, and downloads off the main thread. Handle
`YoutubeDLException`, interruption, and cancellation in your app.

### Optional runtimes

Initialize the optional runtime from your application context when your app uses it:

```kotlin
import com.sipun.ffmpeg.FFmpeg

FFmpeg.init(this)
```

```kotlin
import com.sipun.aria2c.Aria2c

Aria2c.init(this)
```

For aria2 downloads, pass yt-dlp's external-downloader options in the request as required by your
use case.

The Python runtime also bundles Android-compatible `curl-cffi` and its native CFFI backend. yt-dlp
can use it for browser impersonation when a request includes the `--impersonate` option.

## Compose demo

The repository includes a small Jetpack Compose app to test the library without Maven publishing.
Open the repository root in Android Studio, sync Gradle, and run the `demo` configuration on a
physical device. Paste a video URL to test metadata extraction or download.
See [demo/README.md](demo/README.md) for notes.

## Build and test

Run these commands from the repository root:

```bash
# Run core library unit tests
./gradlew :library:testDebugUnitTest

# Build library modules and compile the Compose demo
./gradlew :library:assembleRelease :ffmpeg:assembleRelease :aria2c:assembleRelease :demo:assembleDebug
```

## Local Maven publishing

The library modules can be published to your local Maven repository for use by your own apps. This
does not upload anything to Maven Central and does not require Maven Central credentials or signing
keys.

### Publish locally

Build and publish all three modules:

```bash
./gradlew :library:publishToMavenLocal :ffmpeg:publishToMavenLocal :aria2c:publishToMavenLocal
```

Artifacts are installed under `~/.m2/repository`. The local Maven repository is machine-local by
default, so another computer or GitHub Actions runner must build and publish the modules before an
app can resolve them from that runner.

### Use from an Android app

Add Maven Local before Maven Central in the app's dependency repositories:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenLocal()
        mavenCentral()
    }
}
```

Then add the modules your app uses:

```kotlin
dependencies {
    implementation("io.github.darkstar085.youtubedl-kotlin:library:1.0.4")
    // Optional:
    implementation("io.github.darkstar085.youtubedl-kotlin:ffmpeg:1.0.4")
    implementation("io.github.darkstar085.youtubedl-kotlin:aria2c:1.0.4")
}
```

The project version used for local publications is set in the root `build.gradle.kts`. Publish
again after changing the code, and rebuild the consuming app so it picks up the updated artifacts.
Avoid relying on the same release version for different binary contents across different machines.

## Bundled runtime versions

The versions below describe the runtime tools and packages bundled with this repository. The
complete tab-separated inventory is maintained in [runtime-versions.tsv](runtime-versions.tsv).

<!-- RUNTIME-VERSIONS:START -->

| Scope | Component | Version |
| --- | --- | --- |
| all | yt-dlp | 2026.12.12 |
| arm64-v8a | aria2 | 1.37.0-4 |
| arm64-v8a | aria2-patches | f09f1dcd43bc |
| arm64-v8a | certifi | 2026.10.23 |
| arm64-v8a | cffi | 2.1.1 |
| arm64-v8a | curl-cffi | 0.17.0 |
| arm64-v8a | ffmpeg | 9.1-6 |
| arm64-v8a | libandroid-support | 29-1 |
| arm64-v8a | libffi | 3.8.3 |
| arm64-v8a | mutagen | 1.48.1 |
| arm64-v8a | openssl | 1:4.1.1 |
| arm64-v8a | pycparser | 3.12 |
| arm64-v8a | python | 3.14.11 |
| arm64-v8a | python-pycryptodomex | 3.24.2 |
| arm64-v8a | quickjs-ng | 0.19.0 |
| arm64-v8a | zlib | 1.4 |

<!-- RUNTIME-VERSIONS:END -->

## Bundled binary sizes

Sizes below are the current on-disk sizes of the bundled runtime files in this repository. They are
not the compressed download size of a Git clone. The full file-by-file byte counts are maintained in
[runtime-sizes.tsv](runtime-sizes.tsv).

<!-- RUNTIME-SIZES:START -->

| ABI | Component | File size |
| --- | --- | ---: |
| all | yt-dlp | 3.08 MB |
| arm64-v8a | FFmpeg | 424,600 bytes |
| arm64-v8a | FFmpeg archive | 44.59 MB |
| arm64-v8a | Python runtime archive | 53.27 MB |
| arm64-v8a | Python shared library | 4,632 bytes |
| arm64-v8a | QuickJS library | 129,536 bytes |
| arm64-v8a | aria2 | 2.55 MB |
| arm64-v8a | aria2 archive | 4.73 MB |
| arm64-v8a | ffprobe | 203,056 bytes |

<!-- RUNTIME-SIZES:END -->

## Project background and changes

This repository is based on [yausername/youtubedl-android](https://github.com/yausername/youtubedl-android), reorganized for Kotlin and `arm64-v8a`:

- Root project name is `youtubedl-kotlin`.
- Updated packages and namespaces use `com.sipun.*` instead of `com.yausername.*`.
- Modules are split into `:library`, optional `:ffmpeg` and `:aria2c`, and a local Compose `:demo`.
- Bundled native runtimes target `arm64-v8a` only.
- Version and dependency declarations live in [gradle/libs.versions.toml](gradle/libs.versions.toml).
