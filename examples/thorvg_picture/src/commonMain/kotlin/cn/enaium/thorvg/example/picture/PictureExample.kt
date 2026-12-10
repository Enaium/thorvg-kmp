/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/PicturePng.cpp, src/PictureJpg.cpp, src/PictureWebp.cpp,
 * src/PictureRaw.cpp and src/DataLoad.cpp.
 *
 * The official examples read from thorvg.example/res; this port uses the
 * equivalent assets in the ThorVG submodule's test/resources directory so the
 * repository stays self-contained.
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

package cn.enaium.thorvg.example.picture

import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.readBytes
import cn.enaium.thorvg.example.common.renderExample
import cn.enaium.thorvg.TvgColorspace

/**
 * Official ThorVG picture demos, rendered to PNG:
 * - `PicturePng`, `PictureJpg`, `PictureWebp`: path load + byte load
 * - `PictureRaw`: raw ARGB pixels, rotation, scaling and clipping
 * - `DataLoad`: decoding a document from memory
 */
object PictureExample {

    private const val SIZE = 800

    private const val PNG = "thorvg/test/resources/test.png"
    private const val JPG = "thorvg/test/resources/test.jpg"
    private const val WEBP = "thorvg/test/resources/test.webp"
    private const val RAW = "thorvg/test/resources/rawimage_200x300.raw"

    fun run(outputDirectory: String) {
        renderExample("PicturePng", SIZE, SIZE, outputDirectory, background = TvgColor.WHITE) { canvas ->
            pictureGrid(canvas, PNG, "png")
        }
        renderExample("PictureJpg", SIZE, SIZE, outputDirectory, background = TvgColor.WHITE) { canvas ->
            pictureGrid(canvas, JPG, "jpg")
        }
        renderExample("PictureWebp", SIZE, SIZE, outputDirectory, background = TvgColor.WHITE) { canvas ->
            pictureGrid(canvas, WEBP, "webp")
        }
        renderExample("PictureRaw", SIZE, SIZE, outputDirectory, background = TvgColor.WHITE) { canvas ->
            raw(canvas)
        }
        renderExample("DataLoad", SIZE, SIZE, outputDirectory, background = TvgColor.WHITE) { canvas ->
            dataLoad(canvas)
        }
    }

    /** Port of `src/PicturePng.cpp` / `PictureJpg.cpp` / `PictureWebp.cpp`. */
    private fun pictureGrid(canvas: TvgCanvas, path: String, mimeType: String) {
        val opacity = 31
        for (i in 0 until 7) {
            TvgPicture().apply {
                load(path).require()
                translate(i * 150f, i * 150f).require()
                rotate(30f * i).require()
                size = TvgPoint(200f, 200f)
                this.opacity = opacity + opacity * i
                canvas.add(this).require()
            }
        }

        val data = readBytes(path) ?: error("missing asset $path")
        TvgPicture().apply {
            loadData(data, mimeType, copy = true).require()
            translate(380f, 0f).require()
            scale(0.8f).require()
            canvas.add(this).require()
        }
    }

    /** Port of `src/PictureRaw.cpp`. */
    private fun raw(canvas: TvgCanvas) {
        val bytes = readBytes(RAW) ?: error("missing asset $RAW")
        val pixels = IntArray(bytes.size / 4) { i ->
            val base = i * 4
            (bytes[base].toInt() and 0xFF) or
                ((bytes[base + 1].toInt() and 0xFF) shl 8) or
                ((bytes[base + 2].toInt() and 0xFF) shl 16) or
                ((bytes[base + 3].toInt() and 0xFF) shl 24)
        }

        TvgPicture().apply {
            loadRaw(pixels, 200, 300, TvgColorspace.ARGB8888, copy = true).require()
            translate(400f, 250f).require()
            canvas.add(this).require()
        }

        TvgPicture().apply {
            loadRaw(pixels, 200, 300, TvgColorspace.ARGB8888, copy = true).require()
            translate(400f, 200f).require()
            rotate(47f).require()
            scale(1.5f).require()
            opacity = 128
            clip = TvgShape().apply {
                appendCircle(350f, 350f, 200f).require()
            }
            canvas.add(this).require()
        }
    }

    /** Port of `src/DataLoad.cpp` using an SVG from the ThorVG test assets. */
    private fun dataLoad(canvas: TvgCanvas) {
        val data = readBytes("thorvg/test/resources/test1.svg") ?: error("missing SVG test asset")
        TvgPicture().apply {
            loadData(data, "svg", copy = true).require()
            size = TvgPoint(SIZE.toFloat(), SIZE.toFloat())
            canvas.add(this).require()
        }
    }
}
