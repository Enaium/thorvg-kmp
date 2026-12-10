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

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

internal data class BenchmarkStats(
    val avgMs: Double,
    val medianMs: Double,
    val p95Ms: Double,
    val p99Ms: Double,
    val minMs: Double,
    val maxMs: Double,
    val stddevMs: Double,
    val fps: Double,
)

internal fun computeStats(times: MutableList<Double>): BenchmarkStats {
    if (times.isEmpty()) return BenchmarkStats(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    times.sort()
    val avg = times.sum() / times.size
    var sqSum = 0.0
    for (t in times) {
        val diff = t - avg
        sqSum += diff * diff
    }
    return BenchmarkStats(
        avgMs = avg,
        medianMs = percentile(times, 50.0),
        p95Ms = percentile(times, 95.0),
        p99Ms = percentile(times, 99.0),
        minMs = times.first(),
        maxMs = times.last(),
        stddevMs = sqrt(sqSum / times.size),
        fps = if (avg > 0.0) 1000.0 / avg else 0.0,
    )
}

private fun percentile(sorted: List<Double>, p: Double): Double {
    if (sorted.isEmpty()) return 0.0
    if (sorted.size == 1) return sorted[0]
    val index = (p / 100.0) * (sorted.size - 1)
    val lower = floor(index).toInt()
    val upper = ceil(index).toInt()
    if (lower == upper || upper >= sorted.size) return sorted[lower]
    val fraction = index - lower
    return sorted[lower] * (1.0 - fraction) + sorted[upper] * fraction
}
