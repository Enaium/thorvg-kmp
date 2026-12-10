/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/Animation.cpp, src/GifAnimation.cpp and src/SaverGif.cpp.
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

package cn.enaium.thorvg.example.lottie

import cn.enaium.thorvg.TvgAnimation
import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.TvgPixelBuffer
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgSaver
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.outputPath
import cn.enaium.thorvg.example.common.readBytes
import cn.enaium.thorvg.example.common.report
import cn.enaium.thorvg.example.common.writePng

/**
 * Official ThorVG animation demos:
 * - `Animation`: loads ThorVG's bundled Lottie test document, centers it and
 *   renders the middle frame
 * - `SaverGif`: exports the same animation as an animated GIF
 * - `GifAnimation`: reloads that GIF through a generic Animation controller
 */
object LottieExample {

    private const val SIZE = 800
    private const val LOTTIE = "thorvg/test/resources/test.lot"

    fun run(outputDirectory: String) {
        val framePath = outputPath(outputDirectory, "Animation.png")
        val gifPath = outputPath(outputDirectory, "animation.gif")
        val gifFramePath = outputPath(outputDirectory, "GifAnimation.png")

        ThorVG.use {
            val animation = TvgAnimation.lottie()
            try {
                val picture = animation.picture as TvgPicture
                picture.origin = TvgPoint(0.5f, 0.5f)
                picture.load(LOTTIE).require()
                centerAndScale(picture, SIZE.toFloat())

                println("[Animation] total frames=${animation.totalFrame}, duration=${animation.duration}s")
                animation.frame = animation.totalFrame / 2f
                println("[Animation] current frame=${animation.frame}")

                TvgPixelBuffer(SIZE, SIZE).use { pixels ->
                    TvgCanvas.sw().use { canvas ->
                        canvas.setTarget(pixels).require()
                        addBackground(canvas)
                        canvas.add(picture).require()
                        canvas.update().require()
                        canvas.draw().require()
                        canvas.sync().require()
                    }
                    writePng(framePath, pixels)
                    report("Animation", framePath, SIZE, SIZE, pixels.readPixels())
                }

                // Port of SaverGif: export the animation as a GIF.
                TvgSaver.create().use { saver ->
                    saver.saveAnimation(animation, gifPath, quality = 100, fps = 30).require()
                    saver.sync().require()
                }
                val gifSize = readBytes(gifPath)?.size ?: 0
                println("[SaverGif] wrote $gifPath (${gifSize} bytes)")
                check(gifSize > 0) { "GIF saver produced no output" }
            } finally {
                animation.close()
            }

            // Port of GifAnimation: load the produced GIF as an animation.
            val gifAnimation = TvgAnimation.create()
            try {
                val picture = gifAnimation.picture as TvgPicture
                picture.origin = TvgPoint(0.5f, 0.5f)
                picture.load(gifPath).require()
                centerAndScale(picture, SIZE.toFloat())
                gifAnimation.frame = gifAnimation.totalFrame / 2f
                println("[GifAnimation] total frames=${gifAnimation.totalFrame}, duration=${gifAnimation.duration}s")

                TvgPixelBuffer(SIZE, SIZE).use { pixels ->
                    TvgCanvas.sw().use { canvas ->
                        canvas.setTarget(pixels).require()
                        addBackground(canvas)
                        canvas.add(picture).require()
                        canvas.update().require()
                        canvas.draw().require()
                        canvas.sync().require()
                    }
                    writePng(gifFramePath, pixels)
                    report("GifAnimation", gifFramePath, SIZE, SIZE, pixels.readPixels())
                }
            } finally {
                gifAnimation.close()
            }
        }
    }

    private fun addBackground(canvas: TvgCanvas) {
        val background = cn.enaium.thorvg.TvgShape()
        background.appendRect(0f, 0f, SIZE.toFloat(), SIZE.toFloat()).require()
        background.fillColor = TvgColor(50, 50, 50)
        canvas.add(background).require()
    }

    private fun centerAndScale(picture: TvgPicture, size: Float) {
        val intrinsic = picture.size
        val scale = if (intrinsic.x > intrinsic.y) size / intrinsic.x else size / intrinsic.y
        picture.scale(scale).require()
        picture.translate(size / 2f, size / 2f).require()
    }
}
