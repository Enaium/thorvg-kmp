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

import cn.enaium.sdl.SDL
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgPixelBuffer
import cn.enaium.thorvg.require

internal class BenchmarkInterrupted : RuntimeException("benchmark interrupted by user")

internal fun runSingleBenchmark(
    options: BenchmarkOptions,
    workloadName: String,
    api: PresentApi,
): Boolean {
    val workload = createWorkload(workloadName, options)
    val presenter = try {
        createPresenter(api, "ThorVG Bench - $workloadName", options.width, options.height)
    } catch (t: Throwable) {
        println("[${api.id}] unable to create presenter: ${t.message}")
        return false
    }
    if (presenter == null) {
        println("[${api.id}] presenter unavailable; skipping $workloadName")
        return false
    }

    try {
        val width = presenter.width
        val height = presenter.height

        ThorVG.init(options.threads).require("ThorVG.init")
        try {
            TvgPixelBuffer(width, height).use { pixels ->
                TvgCanvas.sw().use { canvas ->
                    canvas.setTarget(pixels).require()
                    workload.build(canvas, width, height)

                    println()
                    println("=== ThorVG ${workload.name} / ${api.title} ===")
                    println("Objects: ${workload.objectCount}")
                    println("Surface: ${width}x$height")
                    println("Warmup: ${options.warmup} frames, measured: ${options.frames} frames")

                    val frequency = SDL.performanceFrequency().toDouble()
                    val frameTimes = ArrayList<Double>(options.frames)
                    val total = options.warmup + options.frames
                    repeat(total) { frameIndex ->
                        if (!presenter.pumpEvents()) throw BenchmarkInterrupted()
                        val start = SDL.performanceCounter().toDouble()
                        workload.update(frameIndex)
                        canvas.update().require()
                        canvas.draw().require()
                        canvas.sync().require()
                        presenter.present(pixels.readPixels())
                        val end = SDL.performanceCounter().toDouble()
                        if (frameIndex >= options.warmup) {
                            frameTimes += (end - start) * 1000.0 / frequency
                        }
                    }

                    val stats = computeStats(frameTimes)
                    println("Avg:    ${format(stats.avgMs)} ms")
                    println("Median: ${format(stats.medianMs)} ms")
                    println("P95:    ${format(stats.p95Ms)} ms")
                    println("P99:    ${format(stats.p99Ms)} ms")
                    println("Min:    ${format(stats.minMs)} ms")
                    println("Max:    ${format(stats.maxMs)} ms")
                    println("StdDev: ${format(stats.stddevMs)} ms")
                    println("FPS:    ${format(stats.fps)}")

                    if (options.outputDir != "none") {
                        val path = "${options.outputDir}/${workload.name}-${api.id}.json"
                        writeBenchmarkText(
                            path,
                            resultsJson(options, workload, api, width, height, frameTimes, stats),
                        )
                        println("Results: $path")
                    }
                    return true
                }
            }
        } finally {
            ThorVG.term()
        }
    } catch (interrupted: BenchmarkInterrupted) {
        println("[${api.id}] interrupted before all frames completed")
        return false
    } finally {
        presenter.close()
    }
}

private fun format(value: Double): String {
    val rounded = kotlin.math.round(value * 100.0) / 100.0
    return rounded.toString()
}
