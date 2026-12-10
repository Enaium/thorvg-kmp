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

import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgPaint
import cn.enaium.thorvg.TvgPoint

internal interface BenchmarkWorkload {
    val name: String
    val objectCount: Int
    fun build(canvas: TvgCanvas, width: Int, height: Int)
    fun update(frameIndex: Int)
}

internal abstract class ShapeWorkload(
    protected val options: BenchmarkOptions,
    override val name: String,
) : BenchmarkWorkload {

    protected val paints = ArrayList<TvgPaint>()
    protected val centers = ArrayList<TvgPoint>()

    override val objectCount: Int get() = paints.size

    protected open val maxRotationDeg: Float
        get() = if (options.sceneMode == SceneMode.ROTATION) 90f else 0f

    override fun update(frameIndex: Int) {
        val transforms = generateTransforms(options.seed, frameIndex, paints.size, maxRotationDeg)
        for (index in paints.indices) {
            applyTransform(paints[index], centers[index].x, centers[index].y, transforms[index])
        }
    }
}

internal fun createWorkload(name: String, options: BenchmarkOptions): BenchmarkWorkload = when (name) {
    "rect" -> RectWorkload(options)
    "circle" -> CircleWorkload(options)
    "stroke" -> StrokeWorkload(options)
    "strokerect" -> StrokeRectWorkload(options)
    "image" -> ImageWorkload(options)
    "multiimage" -> MultiImageWorkload(options)
    "lineargradient" -> LinearGradientWorkload(options)
    "radialgradient" -> RadialGradientWorkload(options)
    "blend" -> BlendWorkload(options)
    else -> error("unsupported benchmark $name")
}
