/*
 * Copyright (c) 2026 Enaium
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package cn.enaium.thorvg.benchmark

internal enum class PresentApi(val id: String, val title: String) {
    RENDERER("renderer", "SDL Renderer"),
    GPU("gpu", "SDL GPU"),
}

internal enum class SceneMode(val id: String) {
    DEFAULT("default"),
    ROTATION("rotation"),
}

internal data class BenchmarkOptions(
    val benchmarks: List<String>,
    val presentApis: List<PresentApi>,
    val sceneMode: SceneMode,
    val seed: ULong,
    val frames: Int,
    val warmup: Int,
    val width: Int,
    val height: Int,
    val threads: Int,
    val count: Int,
    val imageExt: String,
    val opacity: Float,
    val outputDir: String,
)

internal val benchmarkNames = listOf(
    "rect",
    "circle",
    "stroke",
    "strokerect",
    "image",
    "multiimage",
    "lineargradient",
    "radialgradient",
    "blend",
)

internal fun usage(): String = """
    Usage: benchmarks [options]

      --benchmark=rect|circle|stroke|strokerect|image|multiimage|lineargradient|radialgradient|blend|all
                                    Workload (default: rect)
      --present=renderer|gpu|both   Presentation API (default: both)
      --scene=default|rotation      Per-frame transforms (default: default)
      --seed=INT                    RNG seed (default: 12345)
      --frames=INT                  Measured frames (default: 1000)
      --warmup=INT                  Warmup frames (default: 120)
      --width=INT                   Window drawable width (default: 2560)
      --height=INT                  Window drawable height (default: 1440)
      --threads=INT                 ThorVG worker threads (default: 4)
      --count=INT                   Generated objects (default: 5000)
      --image=png|jpg               Image workload input (default: jpg)
      --opacity=FLOAT               Stroke opacity [0,1] (default: 1)
      --output=DIR                  Result directory (default: build/benchmarks)
      --help                        Show this help
""".trimIndent()

internal sealed interface CliResult {
    data class Run(val options: BenchmarkOptions) : CliResult
    data object Help : CliResult
    data class Error(val message: String) : CliResult
}

internal fun parseCli(args: Array<String>): CliResult {
    var benchmarks = listOf("rect")
    var present = listOf(PresentApi.RENDERER, PresentApi.GPU)
    var scene = SceneMode.DEFAULT
    var seed = 12345uL
    var frames = 1000
    var warmup = 120
    var width = 2560
    var height = 1440
    var threads = 4
    var count = 5000
    var imageExt = "jpg"
    var opacity = 1f
    var outputDir = "build/benchmarks"

    for (arg in args) {
        if (arg == "--help" || arg == "-h") return CliResult.Help
        if (!arg.startsWith("--") || '=' !in arg) {
            return CliResult.Error("Unknown option: $arg")
        }
        val key = arg.substring(2, arg.indexOf('='))
        val value = arg.substring(arg.indexOf('=') + 1)
        when (key) {
            "benchmark" -> {
                benchmarks = if (value == "all") benchmarkNames else value.split(',').map { it.trim() }
                val invalid = benchmarks.firstOrNull { it !in benchmarkNames }
                if (invalid != null) return CliResult.Error("Invalid benchmark: $invalid")
            }
            "present" -> {
                present = when (value) {
                    "both" -> listOf(PresentApi.RENDERER, PresentApi.GPU)
                    "renderer" -> listOf(PresentApi.RENDERER)
                    "gpu" -> listOf(PresentApi.GPU)
                    else -> return CliResult.Error("Invalid presentation API: $value")
                }
            }
            "scene" -> {
                scene = when (value) {
                    "default" -> SceneMode.DEFAULT
                    "rotation" -> SceneMode.ROTATION
                    else -> return CliResult.Error("Invalid scene mode: $value")
                }
            }
            "seed" -> seed = value.toULongOrNull() ?: return CliResult.Error("Invalid seed: $value")
            "frames" -> frames = value.toIntOrNull() ?: return CliResult.Error("Invalid frames: $value")
            "warmup" -> warmup = value.toIntOrNull() ?: return CliResult.Error("Invalid warmup: $value")
            "width" -> width = value.toIntOrNull() ?: return CliResult.Error("Invalid width: $value")
            "height" -> height = value.toIntOrNull() ?: return CliResult.Error("Invalid height: $value")
            "threads" -> threads = value.toIntOrNull() ?: return CliResult.Error("Invalid threads: $value")
            "count" -> count = value.toIntOrNull() ?: return CliResult.Error("Invalid count: $value")
            "image" -> {
                if (value != "png" && value != "jpg") return CliResult.Error("Invalid image type: $value")
                imageExt = value
            }
            "opacity" -> {
                opacity = value.toFloatOrNull() ?: return CliResult.Error("Invalid opacity: $value")
                if (opacity < 0f || opacity > 1f) return CliResult.Error("Opacity must be in [0,1]")
            }
            "output" -> outputDir = value
            else -> return CliResult.Error("Unknown option: --$key")
        }
    }

    if (frames <= 0) return CliResult.Error("frames must be positive")
    if (warmup < 0) return CliResult.Error("warmup must not be negative")
    if (width <= 0 || height <= 0) return CliResult.Error("width/height must be positive")
    if (threads < 0) return CliResult.Error("threads must not be negative")
    if (count <= 0) return CliResult.Error("count must be positive")

    return CliResult.Run(
        BenchmarkOptions(
            benchmarks = benchmarks,
            presentApis = present,
            sceneMode = scene,
            seed = seed,
            frames = frames,
            warmup = warmup,
            width = width,
            height = height,
            threads = threads,
            count = count,
            imageExt = imageExt,
            opacity = opacity,
            outputDir = outputDir,
        ),
    )
}
