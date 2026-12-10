# thorvg-kmp

Kotlin Multiplatform bindings for [ThorVG](https://github.com/thorvg/thorvg), the vector graphics
engine behind Tizen. The wrapper pins ThorVG **1.1.4** (`47658a8`) and exposes its C API through
idiomatic Kotlin on the JVM, Android and Kotlin/Native.

```
cn.enaium.thorvg:thorvg-kmp:1.0.0-fixed.1.1.4
```

## Supported targets

| Family | Targets | Native library |
| --- | --- | --- |
| JVM | macOS arm64 / x86_64, Linux x86_64 / aarch64, Windows x86_64 | JNI (`libthorvg_jni`) packaged per OS/arch |
| Android | x86, x86_64, armeabi-v7a, arm64-v8a | JNI `libthorvg_jni.so` in `thorvg-kmp-android-jvm` |
| Kotlin/Native (Apple) | `macosArm64`, `macosX64`, `iosArm64`, `iosX64`, `iosSimulatorArm64`, `tvosArm64`, `tvosSimulatorArm64`, `watchosArm64`, `watchosDeviceArm64`, `watchosSimulatorArm64`, `watchosX64` | ThorVG static archive embedded in each klib |
| Kotlin/Native (other) | `linuxX64`, `linuxArm64`, `mingwX64`, `androidNativeArm64`, `androidNativeArm32`, `androidNativeX64`, `androidNativeX86` | ThorVG static archive embedded in each klib |
| Kotlin/Wasm | `wasmJs` (browser and Node) | Emscripten module (`@enaium/thorvg-kmp` npm package) + JS glue |

The build enables the CPU engine, the SVG/PNG/JPG/WebP/GIF/Lottie/TTF/OTF loaders and the GIF saver.
GL and WebGPU canvases are not compiled in.

### Apple targets

macOS, iOS, tvOS and watchOS klibs are built locally from the ThorVG submodule with Meson and
Xcode, which embeds the matching `libthorvg-1.a` in every klib. Minimum deployment targets are
macOS 12.0, iOS/tvOS 15.0 and watchOS 9.0. Apple targets are verified on a local Mac (macOS arm64
tests, iOS simulator tests, and compile/link checks for device, tvOS and watchOS targets). ThorVG's
worker scheduler is disabled for watchOS.
The examples and benchmark apps remain macOS/JVM/Android/Wasm applications; iOS/tvOS/watchOS
support is the published KMP library surface.

```bash
# Compile every Apple target
./gradlew :thorvg-kmp:compileKotlinMacosArm64 :thorvg-kmp:compileKotlinMacosX64 \
  :thorvg-kmp:compileKotlinIosArm64 :thorvg-kmp:compileKotlinIosX64 \
  :thorvg-kmp:compileKotlinIosSimulatorArm64 :thorvg-kmp:compileKotlinTvosArm64 \
  :thorvg-kmp:compileKotlinTvosSimulatorArm64 :thorvg-kmp:compileKotlinWatchosArm64 \
  :thorvg-kmp:compileKotlinWatchosDeviceArm64 :thorvg-kmp:compileKotlinWatchosSimulatorArm64 \
  :thorvg-kmp:compileKotlinWatchosX64

# Run locally available tests; tvOS/watchOS tests need the matching runtime
./gradlew :thorvg-kmp:macosArm64Test :thorvg-kmp:iosSimulatorArm64Test

# Test every Apple publication (metadata, JVM, macOS/iOS/tvOS/watchOS klibs
# and darwin JNI artifacts) against Maven Local with signing
./gradlew publishAppleToMavenLocal
```

## Architecture

- `thorvg-kmp/` — common typed API (`cn.enaium.thorvg`), with a thin `internal expect object TvgBridge`.
  - `src/nativeMain` calls the cinterop bindings directly.
  - `src/jvmMain` calls the JNI bridge; the same sources are compiled for Android.
  - `src/nativeInterop/cinterop/thorvg.def` embeds the per-target static archive into the klib.
  - `src/wasmJsMain` drives the Emscripten module through `@JsFun` and the
    `thorvg_kmp_glue.js` dispatcher. Kotlin/Wasm has no cinterop, so the ThorVG
    module ships as the `@enaium/thorvg-kmp` npm package.
- `jni/thorvg_jni.cpp` — 1:1 JNI projection of the ThorVG C API.
- `jni/jvm/<classifier>` — small Java projects that bundle the matching JNI shared library as a
  classpath resource; `NativeLoader` extracts it at runtime.
- `jni/android-jvm` — AAR with the four Android ABI JNI libraries.
- `thorvg/` — pinned ThorVG git submodule; every native artifact is built from it with Meson.
- `wasm/` — Emscripten JS glue, npm package README and the shared `wasm/browser` bootstrap/index resources.
- `benchmarks/` — ports of the official thorvg.benchmark workloads with `SDL_Renderer` and `SDL_GPU` presentation, plus Kotlin/Wasm and Android targets.
- `examples/common` — ThorVG scene interface, SDL window/texture host and platform loops.

## Usage

```kotlin
import cn.enaium.thorvg.*

fun render(): IntArray = ThorVG.use(threads = 2) {
    TvgPixelBuffer(256, 256).use { pixels ->
        TvgCanvas.sw().use { canvas ->
            canvas.setTarget(pixels).require()          // ARGB8888 by default

            val shape = TvgShape()
            shape.appendCircle(128f, 128f, 96f).require()
            shape.gradient = TvgGradient.Linear(32f, 32f, 224f, 224f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(255, 92, 138)),
                    TvgColorStop(1f, TvgColor(64, 224, 208)),
                )
            }
            canvas.add(shape).require()
            canvas.update().require()
            canvas.draw().require()
            canvas.sync().require()
        }
        pixels.readPixels()
    }
}
```

Every fallible C call is surfaced as `TvgResult`; `require(...)` turns a failure into `TvgException`.
Getters throw `TvgException` when the underlying value is not available.

### Kotlin/Wasm

`wasmJs` uses a separate, single-threaded Emscripten module shipped on npm:

```bash
npm install @enaium/thorvg-kmp
```

Initialize it once, before the Kotlin application starts (the Kotlin app must
not run on import before this promise resolves):

```kotlin
// Kotlin
import cn.enaium.thorvg.*

fun main() {
    ThorVG.use(threads = 0) {
        TvgPixelBuffer(256, 256).use { pixels ->
            TvgCanvas.sw().use { canvas -> /* ... */ }
            // wasmJs TvgPixelBuffer.readPixels() returns the pixels as IntArray
        }
    }
}
```

```javascript
// JavaScript entry point (browser or Node)
import { initThorVG } from "@enaium/thorvg-kmp";
await initThorVG();
await import("./your-kotlin-wasm-app.mjs"); // main() runs now
```

The glue also exposes `writeVirtualFile(path, base64)` / `readVirtualFile(path)`
for the Emscripten MEMFS, so `TvgPicture.load(path)` and `TvgSaver` can exchange
files with the host. Base64 marshaling is used for pixel buffers on wasm; this
is deliberately simple and portable rather than zero-copy.

### Lifetime rules (matching ThorVG)

- `ThorVG.init/term` are reference-counted. Fonts registered with `loadFont`/`loadFontData` are
  released when the last engine reference is terminated.
- `TvgCanvas` owns the paints added to it; `TvgScene` owns its children. `TvgPaint.close()` calls
  `tvg_paint_rel`, which is a no-op for attached paints.
- Assigning a `TvgGradient` to a shape/text transfers ownership; do not reuse or close it afterwards.
- `TvgSaver.saveAnimation` is asynchronous. Call `sync()`/`close()` before releasing the
  `TvgAnimation`. The wrapper holds an extra picture reference while the worker runs, working around
  ThorVG 1.1.4's GIF saver deleting the animation's picture when the save finishes.
- The `TvgAnimation` returned by `lottie()` owns its picture; add that picture to a canvas but do not
  close it independently.

## Examples

The `examples/` modules are Kotlin ports of the official
[thorvg.example](https://github.com/thorvg/thorvg.example) demos. Each demo renders with ThorVG into
an ARGB buffer and presents it through an **SDL3** window/renderer/texture provided by
[`cn.enaium.sdl:sdl-kmp`](https://github.com/Enaium/sdl-kmp). Left/right switches between the demos
of a module; Escape quits. The source comments name the upstream `src/*.cpp` file each port is based
on.

Windows are created with `SDL_WINDOW_HIGH_PIXEL_DENSITY`; the ThorVG scene renders
into a backing-pixel-density buffer (window pixels / logical points) and is uploaded 1:1, so
Retina/HiDPI displays get native-resolution vector output instead of an upscaled 800x800 buffer.

Every cross-platform example also builds as a standalone Kotlin/Wasm executable. The shared wasm
runtime stages the Emscripten SDL3/ThorVG modules, the ThorVG test assets and the browser host
under `build/wasm-browser`; there is no separate wasm example module. The examples use
`cn.enaium.sdl:sdl-kmp:1.0.16-fixed.3.4.22` from Maven Central on JVM/native and
`@enaium/sdl-kmp` from npm on wasm.

| Module | Official demos |
| --- | --- |
| `thorvg_shapes` | `Shapes`, `Stroke`, `FillRule` |
| `thorvg_gradients` | `LinearGradient`, `RadialGradient`, `ConicGradient` |
| `thorvg_scene` | `Scene`, `SceneBlending`, `SceneEffects`, `Masking`, `Clipping` |
| `thorvg_svg` | `PictureSvg`, `Svg`, `Accessor` |
| `thorvg_picture` | `PicturePng`, `PictureJpg`, `PictureWebp`, `PictureRaw`, `DataLoad` |
| `thorvg_text` | `TextTtf`, `TextMetrics`, `TextLineWrap` |
| `thorvg_lottie` | `Animation` (live playback) |
| `thorvg_android` | Android app rendering the `Shapes` demo into a Bitmap |

Examples use the assets bundled in the ThorVG submodule (`thorvg/test/resources/...`), so JVM/native
runs must start at the repository root (the Gradle run tasks do). Wasm preloads the same paths into
ThorVG's Emscripten filesystem.

```bash
# JVM: opens an SDL window
./gradlew :examples:thorvg_shapes:jvmRun
# Kotlin/Native (macOS ARM)
./gradlew :examples:thorvg_shapes:runDebugExecutableMacosArm64
# Linux
./gradlew :examples:thorvg_shapes:runDebugExecutableLinuxX64
# Android
./gradlew :examples:thorvg_android:assembleDebug

# Headless CI / no display: render every scene once and exit
SDL_VIDEO_DRIVER=dummy SDL_AUDIO_DRIVER=dummy \
  ./gradlew :examples:thorvg_shapes:jvmRun
```

### Kotlin/Wasm examples

Each example uses the standard Kotlin/Wasm browser tasks. `stageWasmBrowser` (a dependency of
`wasmJsProcessResources`) installs/stages the SDL3 and ThorVG Emscripten modules and the ThorVG test
assets into the shared browser resource directory; the Kotlin app initializes them from
`WasmBrowser.kt` before starting the SDL loop.

```bash
# Webpack dev server with Kotlin's standard browser task
./gradlew :examples:thorvg_shapes:wasmJsBrowserDevelopmentRun

# Static webpack distribution
./gradlew :examples:thorvg_shapes:wasmJsBrowserDistribution
# Serve the distribution if desired
python3 -m http.server 8080 -d examples/thorvg_shapes/build/dist/wasmJs/productionExecutable

# Build every example and benchmark distribution
./gradlew :stageWasmBrowser :buildWasmBrowserDistributions
```

The browser page is generated by `wasm/browser/index.html`; the bootstrap creates the SDL canvas,
loads `@enaium/sdl-kmp` and `@enaium/thorvg-kmp` from the staged `vendor/` directory, preloads the
ThorVG assets, and only then invokes the example. There is no project-specific Node/startup task.

## Benchmarks

`benchmarks/` ports the official
[thorvg.benchmark](https://github.com/thorvg/thorvg.benchmark) workloads
(rectangles, circles, stroked designer paths, stroked rectangles, images,
multi-image layouts, linear/radial gradients and blend modes). It renders with ThorVG's software canvas and presents the
result through two SDL APIs:

- `renderer`: `SDL_Renderer` texture upload + `RenderTexture`
- `gpu`: `SDL_GPU` texture upload + swapchain blit/present

```bash
# Quick JVM run, both presentation APIs
./gradlew :benchmarks:jvmRun --args="--benchmark=rect --present=both \
  --frames=100 --warmup=10 --width=1280 --height=720 --count=2000"
# All workloads through SDL_Renderer
./gradlew :benchmarks:jvmRun --args="--benchmark=all --present=renderer \
  --frames=10 --warmup=1 --width=640 --height=360 --count=200"
```

Kotlin/Wasm benchmark (fixed short rect run, results in the browser console):

```bash
./gradlew :benchmarks:wasmJsBrowserDevelopmentRun
# or
./gradlew :benchmarks:wasmJsBrowserDistribution
```

Android benchmark (SDL_Renderer path, logs to logcat):

```bash
./gradlew :benchmarks:android-app:assembleDebug
adb install -r benchmarks/android-app/build/outputs/apk/debug/android-app-debug.apk
adb shell am start -n cn.enaium.thorvg.benchmark.android/.MainActivity
adb logcat -s ThorVGBenchmark SDL/APP
```

Native binaries read the CLI from `THORVG_BENCHMARK_ARGS`. Results are written
to `build/benchmarks/*.json`. See `benchmarks/README.md` for the workload map
and the GPU/dummy-driver behavior.

## Building from source

Requirements:

- JDK 21+, Gradle is provided by the wrapper (9.9.3).
- `meson` and `ninja` (ThorVG 1.1.4 only ships a Meson build).
- `cmake` for the JNI shared libraries.
- Platform toolchains as needed: Xcode command line tools (macOS), `aarch64-linux-gnu-gcc/g++`
  (Linux arm64), `x86_64-w64-mingw32-gcc/g++` (MinGW), Android NDK 27 (Android ABI builds).
- A checked-out submodule: `git submodule update --init --recursive`.
- Emscripten SDK for the wasmJs/npm output (`$EMSDK`, `~/emsdk`, or
  `-Pwasm.emsdk=<path>`), plus Node 20+ and npm for the Kotlin browser tasks.
  The build uses the system Node (`kotlin.js.yarn=false`) and declares the
  Node/Binaryen distribution repositories for Kotlin/Wasm webpack optimization.

Kotlin/Native's Android targets link against its own bundled NDK toolchain rather than the SDK NDK.
`ensureKonanAndroidToolchain` downloads it on first use (~450 MB); the SDK NDK is only used for the
JNI `libthorvg_jni.so` packaged in the Android AAR.

Native artifacts are built lazily by Gradle tasks named `buildThorvg_<target>`; the matching cinterop
task embeds the archive. Targets that cannot be built on the current host still produce bindings-only
klibs, which is why releases publish each target from the runner that can build it.

```bash
./gradlew :thorvg-kmp:jvmTest
./gradlew :thorvg-kmp:macosArm64Test
./gradlew :thorvg-kmp:iosSimulatorArm64Test
./gradlew :thorvg-kmp:linuxX64Test
```

## Publishing

- `publishToMavenLocal` with `-Psigning.*` exercises signing and local publication (see
  `.github/workflows/test.yml`).
- `.github/workflows/publish.yml` publishes immutable Maven Central coordinates from the matching
  runners:
  - Apple: metadata, JVM, macOS/iOS/tvOS/watchOS klibs and the `darwin-*` JNI artifacts
  - Linux: `linuxX64` and `linuxArm64` klibs plus the `linux-*` JNI artifacts
  - Android: `androidNative*` klibs, the Android AAR and the `android-jvm` AAR
  - Windows: the `mingwX64` klib and the `windows-x86_64` JNI artifact
  - Linux: the `wasmJs` klib

GitHub Actions publishes Maven Central artifacts only. The `@enaium/thorvg-kmp` npm package is
published manually from a developer machine:

```bash
./gradlew :thorvg-kmp:publishWasmNpm -Pnpm.publish.key=<token>
# or put npm.publish.key=<token> in ~/.gradle/gradle.properties
```

Use `-Pnpm.publish.dry-run=true` to validate the package without uploading it.

Required GitHub secrets: `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY` (base64 PGP
secret key), `SIGNING_KEY_ID`, `SIGNING_PASSWORD`. The npm token is local-only and is never read by
the publish workflow.

## License

MIT. ThorVG is MIT; the pinned submodule retains its own license and copyright notices.
