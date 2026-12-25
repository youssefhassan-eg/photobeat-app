# PhotoBeat

I am Yousef Hassan, a law student at Cairo University. I am blind and I use TalkBack on Android. I built PhotoBeat because I wanted to turn a song and a set of my own photos into a video, and every editor I tried expected me to see the timeline.

PhotoBeat takes one song and a list of photos and produces a single MP4. It works entirely on the phone: no account, no internet, no upload, and no ffmpeg. The video is assembled with Media3 Transformer, which is part of AndroidX.

## What it does

- Pick a song and pick photos, in any order.
- The app reads the song length and gives every photo a share of it, so the photos always end exactly with the last second of the music.
- Two distribution modes: even timing, or snapping the cuts to the beat the app detects on its own. When the beat detection is not confident about a song, the app falls back to even timing and says so instead of guessing.
- A photo that stays on screen for a while gets a slow zoom, so a long hold does not look like a still frame.
- Every setting lives in the settings screen, never in a dialog during the run: video size, distribution mode, transition, and the starting duration for each photo.
- Photos can be reordered, removed, or given more or less time. The total always stays equal to the song length.

## Accessibility

The app is built for TalkBack first.

- Every control has a spoken name written in the design, not left to the developer.
- The screen title takes focus when a screen opens.
- The progress bar is deliberately not a focus stop and not a live region; the export announces itself at 25, 50, 75 and 100 percent only.
- Nothing depends on dragging, long pressing, or looking at an image.
- Text scales up to 200 percent without clipping, and every action stays reachable by scrolling.

## Moving around the app

The back gesture goes back one step everywhere: from the settings back to the distribution, from the distribution back to the photos, and from the result to a new video. Nothing you picked is lost on the way, and any setting that changes the timing redoes the distribution before you export.

## How the export is organised

The export does not live inside a screen. It runs in a foreground service with its own persisted state, so leaving the export screen, rotating the phone, or closing the app never stops it. The screens read that state and show it; they never talk to the encoder. Cancelling goes through the same path, and if the system kills the service mid-export the app notices on the next start and says the export was interrupted instead of showing a bar that never moves.

## Technical notes

- Kotlin and Jetpack Compose, MVVM with StateFlow.
- The distribution maths and the export plan are plain Kotlin classes with no Android types, covered by JVM unit tests: photo timings, the total matching the song, the number of cuts, and the fallback when the beat analysis is weak.
- The export engine sits behind its own component, so the screens never touch Media3 directly.
- One universal APK, `minSdk 24`, 32-bit included.
- Photos are decoded at the size the video needs, with EXIF rotation applied, so a 12 megapixel photo never becomes a 48 megabyte bitmap.
- On Android 9 and older the gallery save asks for the storage permission first.
- No tracking, no analytics, and no internet permission: the app has no way to upload anything.

## Building

```
./gradlew :app:assembleDebug
```

The unit tests run without a device:

```
./gradlew :app:testDebugUnitTest
```

The instrumented tests build a real MP4 on a device or emulator and check its duration, its tracks, its size, that the zoom actually moves inside one photo, that the export service finishes and that cancelling it stops it:

```
./gradlew :app:connectedDebugAndroidTest
```

## Known limits

- HEIC photos are not decoded on Android 7 and 8; they are skipped instead of breaking the export.
- A cross fade between two photos is not in this version; the transition is a cut or a fade through black.

## Licence

© 2026 Yousef Hassan. All rights reserved.
