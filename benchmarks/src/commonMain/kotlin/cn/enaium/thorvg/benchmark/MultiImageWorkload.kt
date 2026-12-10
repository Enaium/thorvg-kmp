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

/** Official multi-image workload: 5000 instances selected from 25 PNGs. */
internal class MultiImageWorkload(private val options: BenchmarkOptions) : BenchmarkWorkload {

    override val name: String = "multiimage"
    private val pictures = ArrayList<TvgPicture>()
    private val positions = ArrayList<RectData>()
    private val scaledSizes = ArrayList<TvgPoint>()
    private val centers = ArrayList<TvgPoint>()

    override val objectCount: Int get() = pictures.size

    override fun build(canvas: TvgCanvas, width: Int, height: Int) {
        val layout = generateRects(
            options.seed,
            0,
            RectGenConfig(
                canvasWidth = width,
                canvasHeight = height,
                rectCount = options.count,
                alphaMin = 253u,
                alphaMax = 255u,
            ),
        )
        val rng = Pcg32(options.seed, 7uL)
        val assetPaths = multiImageAssets.map { resolveAssetPath(it) }
        for (position in layout) {
            val assetIndex = (rng.nextU32() % multiImageAssets.size.toUInt()).toInt()
            val path = assetPaths[assetIndex]
            val picture = TvgPicture()
            if (picture.load(path) != TvgResult.SUCCESS) continue
            val imageSize = picture.size
            val scale = minOf(position.w / imageSize.x, position.h / imageSize.y)
            val scaledW = imageSize.x * scale
            val scaledH = imageSize.y * scale
            picture.size = TvgPoint(scaledW, scaledH)
            picture.opacity = position.a.toInt()
            picture.transform = TvgMatrix.translation(
                position.x + (position.w - scaledW) * 0.5f,
                position.y + (position.h - scaledH) * 0.5f,
            )
            canvas.add(picture).require()
            pictures += picture
            positions += position
            scaledSizes += TvgPoint(scaledW, scaledH)
            centers += TvgPoint(position.x + position.w * 0.5f, position.y + position.h * 0.5f)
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
            val cosine = cos(radians) * transform.scale
            val sine = sin(radians) * transform.scale
            val tx = transform.dx + center.x - (cosine * size.x - sine * size.y) * 0.5f
            val ty = transform.dy + center.y - (sine * size.x + cosine * size.y) * 0.5f
            pictures[index].transform = TvgMatrix(cosine, -sine, tx, sine, cosine, ty, 0f, 0f, 1f)
        }
    }

    private fun resolveAssetPath(asset: String): String {
        val candidates = listOf(
            "benchmarks/resources/$asset",
            "resource/image/$asset",
            "../benchmarks/resources/$asset",
        )
        for (path in candidates) {
            val probe = TvgPicture()
            val result = probe.load(path)
            probe.close()
            if (result == TvgResult.SUCCESS) return path
        }
        return candidates.first()
    }

    private companion object {
        // Keep this order stable; it is part of the upstream benchmark input.
        val multiImageAssets = listOf(
            "kenney-animal-pack/PNG/Round/elephant.png",
            "kenney-animal-pack/PNG/Round/giraffe.png",
            "kenney-animal-pack/PNG/Round/hippo.png",
            "kenney-animal-pack/PNG/Round/monkey.png",
            "kenney-animal-pack/PNG/Round/panda.png",
            "kenney-animal-pack/PNG/Round/parrot.png",
            "kenney-animal-pack/PNG/Round/penguin.png",
            "kenney-animal-pack/PNG/Round/pig.png",
            "kenney-animal-pack/PNG/Round/rabbit.png",
            "kenney-animal-pack/PNG/Round/snake.png",
            "kenney-animal-pack/PNG/Round (outline)/elephant.png",
            "kenney-animal-pack/PNG/Round (outline)/giraffe.png",
            "kenney-animal-pack/PNG/Round (outline)/hippo.png",
            "kenney-animal-pack/PNG/Round (outline)/monkey.png",
            "kenney-animal-pack/PNG/Round (outline)/panda.png",
            "kenney-animal-pack/PNG/Round (outline)/parrot.png",
            "kenney-animal-pack/PNG/Round (outline)/penguin.png",
            "kenney-animal-pack/PNG/Round (outline)/pig.png",
            "kenney-animal-pack/PNG/Round (outline)/rabbit.png",
            "kenney-animal-pack/PNG/Round (outline)/snake.png",
            "kenney-animal-pack/PNG/Round without details/elephant.png",
            "kenney-animal-pack/PNG/Round without details/giraffe.png",
            "kenney-animal-pack/PNG/Round without details/hippo.png",
            "kenney-animal-pack/PNG/Round without details/monkey.png",
            "kenney-animal-pack/PNG/Round without details/panda.png",
        )
    }
}
