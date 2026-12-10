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
import cn.enaium.thorvg.TvgMatrix
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgResult
import cn.enaium.thorvg.require
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal class ImageWorkload(private val options: BenchmarkOptions) : BenchmarkWorkload {

    override val name: String = "image"

    private val pictures = ArrayList<TvgPicture>()
    private val positions = ArrayList<RectData>()
    private val scaledSizes = ArrayList<TvgPoint>()
    private val centers = ArrayList<TvgPoint>()
    private val imagePath: String by lazy { resolveImagePath(options.imageExt) }

    override val objectCount: Int get() = pictures.size

    override fun build(canvas: TvgCanvas, width: Int, height: Int) {
        val config = RectGenConfig(width, height, options.count)
        val generated = generateRects(options.seed, 0, config)

        val base = TvgPicture()
        val baseResult = base.load(imagePath)
        if (baseResult != TvgResult.SUCCESS) {
            throw IllegalStateException("unable to load benchmark image $imagePath: ${baseResult}")
        }
        val baseSize = base.size
        base.close()

        for (pos in generated) {
            val picture = TvgPicture()
            if (picture.load(imagePath) != TvgResult.SUCCESS) continue
            val scaleX = pos.w / baseSize.x
            val scaleY = pos.h / baseSize.y
            val baseScale = minOf(scaleX, scaleY)
            val scaledW = baseSize.x * baseScale
            val scaledH = baseSize.y * baseScale
            picture.size = TvgPoint(scaledW, scaledH)
            picture.transform = TvgMatrix.translation(pos.x, pos.y)
            canvas.add(picture).require()
            pictures += picture
            positions += pos
            scaledSizes += TvgPoint(scaledW, scaledH)
            centers += TvgPoint(pos.x + pos.w * 0.5f, pos.y + pos.h * 0.5f)
        }
    }

    override fun update(frameIndex: Int) {
        val maxRotation = if (options.sceneMode == SceneMode.ROTATION) 90f else 0f
        val transforms = generateTransforms(options.seed, frameIndex, pictures.size, maxRotation)
        for (index in pictures.indices) {
            val transform = transforms[index]
            val center = centers[index]
            val size = scaledSizes[index]
            val radians = transform.rotationDeg * (PI.toFloat() / 180f)
            val cosTheta = cos(radians)
            val sinTheta = sin(radians)
            val a = cosTheta * transform.scale
            val b = -sinTheta * transform.scale
            val c = sinTheta * transform.scale
            val d = cosTheta * transform.scale
            val tx = transform.dx + center.x - (a * size.x * 0.5f + b * size.y * 0.5f)
            val ty = transform.dy + center.y - (c * size.x * 0.5f + d * size.y * 0.5f)
            pictures[index].transform = TvgMatrix(a, b, tx, c, d, ty, 0f, 0f, 1f)
        }
    }

    private fun resolveImagePath(ext: String): String {
        val candidates = listOf(
            "benchmarks/resources/test.$ext",
            "resource/image/test.$ext",
            "thorvg/test/resources/test.$ext",
            "../benchmarks/resources/test.$ext",
        )
        for (path in candidates) {
            val probe = TvgPicture()
            val result = probe.load(path)
            probe.close()
            if (result == TvgResult.SUCCESS) return path
        }
        return candidates.first()
    }
}
