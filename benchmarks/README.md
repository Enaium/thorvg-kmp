# thorvg-kmp benchmarks

Kotlin ports of the official [thorvg.benchmark](https://github.com/thorvg/thorvg.benchmark)
workloads. The benchmark scene is always rendered by ThorVG's software engine
into an ARGB buffer; the result is then presented through one of two SDL APIs:

| `--present` | Presentation path |
| --- | --- |
| `renderer` | `SDL_Renderer`: streaming `SDL_Texture` upload, `RenderTexture`, `RenderPresent` |
| `gpu` | `SDL_GPU`: upload to a GPU texture, `SDL_BlitGPUTexture` into the swapchain, `SDL_GPUPresent` |
| `both` | Run both sequentially |

Both paths use `sdl-kmp` for the window, events and presentation. The timed
interval covers workload update, ThorVG `update/draw/sync`, the pixel readback
and presentation, so the two APIs are compared on the same work.

## Workloads

Ported from the official benchmark sources:

- `rect` — 5,000 random rectangles (`rectbench_thorvg_sdl.cpp`)
- `circle` — 5,000 random circles (`circlebench_thorvg_sdl.cpp`)
- `stroke` — 5,000 designer paths with round caps/joins (`strokebench_thorvg_sdl.cpp`)
- `strokerect` — 5,000 filled rectangles with a 3px white stroke (`strokerectbench_thorvg_sdl.cpp`)
- `image` — 5,000 instances of the benchmark image (`imagebench_thorvg_sdl.cpp`)
- `multiimage` — 5,000 instances selected from 25 Kenney animal assets (`multiimagebench_thorvg_sdl.cpp`)
- `lineargradient` — rectangles filled with two-stop linear gradients
- `radialgradient` — circles filled with two-stop radial gradients
- `blend` — 250 squares for each of the 17 blend modes (`blend_thorvg_sdl.cpp`)

Generators, PCG32 streams, transform ranges and object counts match the
official sources. `--count` overrides the generated count for quick runs
(`blend` keeps its fixed 17 × 250 layout). The raster images and Kenney assets
are copied from the official repository into `resources/`.

The Skia comparison and ThorVG GL/WebGPU engines are out of scope; this module
measures ThorVG's CPU renderer and the two SDL presentation APIs. The 25
multi-image assets are copied from the upstream repository under their CC0
license.

## Targets

- JVM and Kotlin/Native executables
- Android app (`benchmarks/android-app`, SDL_Renderer path)
- Kotlin/Wasm browser executable via the standard Kotlin browser tasks

The browser target runs a fixed short benchmark (`rect`, 200 objects, 10
frames) after initializing the SDL3/ThorVG Emscripten modules and prints the
statistics to the browser console. The Android app runs a short 120-frame,
500-object SDL_Renderer benchmark and logs the exit status under
`ThorVGBenchmark`. Both use `--output=none`.

## Usage

The default configuration mirrors the upstream suite: `rect`, both presentation
APIs, 1000 measured frames, 120 warmup frames, 2560×1440, 5000 objects, 4
ThorVG worker threads. The window is created with
`SDL_WINDOW_HIGH_PIXEL_DENSITY`; its logical size is adjusted so the drawable
surface is exactly the requested resolution.

```bash
# Quick JVM run through both SDL presentation APIs
./gradlew :benchmarks:jvmRun --args="--benchmark=rect --present=both \
  --frames=100 --warmup=10 --width=1280 --height=720 --count=2000"

# GPU only, rotation scene
./gradlew :benchmarks:jvmRun --args="--benchmark=circle --present=gpu \
  --scene=rotation --frames=200 --warmup=20 --width=1280 --height=720"

# Every workload on the SDL renderer
./gradlew :benchmarks:jvmRun --args="--benchmark=all --present=renderer \
  --frames=10 --warmup=1 --width=640 --height=360 --count=200"
```

Browser and Android targets use the Kotlin/Wasm browser tasks and an
`SDLActivity` app respectively:

```bash
./gradlew :benchmarks:wasmJsBrowserDevelopmentRun
./gradlew :benchmarks:wasmJsBrowserDistribution
./gradlew :benchmarks:android-app:assembleDebug
adb install -r benchmarks/android-app/build/outputs/apk/debug/android-app-debug.apk
adb shell am start -n cn.enaium.thorvg.benchmark.android/.MainActivity
adb logcat -s ThorVGBenchmark SDL/APP
```

Kotlin/Native does not receive argv through `main`; pass the same options in
`THORVG_BENCHMARK_ARGS`:

```bash
./gradlew :benchmarks:linkDebugExecutableMacosArm64
THORVG_BENCHMARK_ARGS="--benchmark=rect --present=both --frames=100 \
  --warmup=10 --width=1280 --height=720" \
  ./benchmarks/build/bin/macosArm64/debugExecutable/benchmarks.kexe
```

SDL's GPU API needs a real graphics device. With a dummy/headless video driver
only the `renderer` path is usable; the tool reports a skipped GPU run and exits
non-zero if the GPU path was explicitly requested.

## Result files

Each run prints the official-style statistics (average, median, p95, p99, min,
max, standard deviation, FPS) and writes a JSON file:

```
build/benchmarks/<benchmark>-<renderer|gpu>.json
```

Use `--output=DIR` to change the directory.
