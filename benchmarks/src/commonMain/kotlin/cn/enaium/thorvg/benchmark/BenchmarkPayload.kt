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

internal fun resultsJson(
    options: BenchmarkOptions,
    workload: BenchmarkWorkload,
    api: PresentApi,
    width: Int,
    height: Int,
    frameTimes: List<Double>,
    stats: BenchmarkStats,
): String {
    fun number(value: Double) = if (value.isFinite()) value.toString() else "null"
    return buildString {
        append("{\n")
        append("  \"engine\": \"thorvg\",\n")
        append("  \"benchmark\": \"${workload.name}\",\n")
        append("  \"present_api\": \"${api.id}\",\n")
        append("  \"scene_mode\": \"${options.sceneMode.id}\",\n")
        append("  \"seed\": ${options.seed},\n")
        append("  \"objects\": ${workload.objectCount},\n")
        append("  \"width\": $width,\n")
        append("  \"height\": $height,\n")
        append("  \"threads\": ${options.threads},\n")
        append("  \"warmup_frames\": ${options.warmup},\n")
        append("  \"measured_frames\": ${frameTimes.size},\n")
        append("  \"stats\": {\n")
        append("    \"avg_ms\": ${number(stats.avgMs)},\n")
        append("    \"median_ms\": ${number(stats.medianMs)},\n")
        append("    \"p95_ms\": ${number(stats.p95Ms)},\n")
        append("    \"p99_ms\": ${number(stats.p99Ms)},\n")
        append("    \"min_ms\": ${number(stats.minMs)},\n")
        append("    \"max_ms\": ${number(stats.maxMs)},\n")
        append("    \"stddev_ms\": ${number(stats.stddevMs)},\n")
        append("    \"fps\": ${number(stats.fps)}\n")
        append("  }\n")
        append("}\n")
    }
}

