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

import cn.enaium.thorvg.TvgMatrix
import cn.enaium.thorvg.TvgPaint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class TransformData(
    val dx: Float,
    val dy: Float,
    val rotationDeg: Float,
    val scale: Float,
)

internal fun generateTransforms(
    seed: ULong,
    frameIndex: Int,
    count: Int,
    maxRotationDeg: Float,
): List<TransformData> {
    val combined = seed xor (frameIndex.toULong() * 1664525uL) xor 0xDEADBEEFuL
    val rng = Pcg32(combined)
    val transforms = ArrayList<TransformData>(count)
    repeat(count) {
        transforms += TransformData(
            dx = rng.nextFloat(-50f, 50f),
            dy = rng.nextFloat(-50f, 50f),
            rotationDeg = rng.nextFloat(-maxRotationDeg, maxRotationDeg),
            scale = rng.nextFloat(0.9f, 1.1f),
        )
    }
    return transforms
}

internal fun applyTransform(
    paint: TvgPaint,
    centerX: Float,
    centerY: Float,
    transform: TransformData,
) {
    val radians = transform.rotationDeg * (PI.toFloat() / 180f)
    val cosTheta = cos(radians)
    val sinTheta = sin(radians)
    val a = cosTheta * transform.scale
    val b = -sinTheta * transform.scale
    val c = sinTheta * transform.scale
    val d = cosTheta * transform.scale
    val tx = transform.dx + centerX - (a * centerX + b * centerY)
    val ty = transform.dy + centerY - (c * centerX + d * centerY)
    paint.transform = TvgMatrix(a, b, tx, c, d, ty, 0f, 0f, 1f)
}
