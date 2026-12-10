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

package cn.enaium.thorvg.example.common

import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPixelBuffer
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.require

/**
 * Renders a single 800x800-style ThorVG example scene into a PNG.
 *
 * ThorVG's official examples draw into an application window; the KMP
 * examples render into a software canvas and save the result, which keeps
 * them runnable headlessly in CI and on mobile.
 */
fun renderExample(
    name: String,
    width: Int,
    height: Int,
    outputDirectory: String,
    background: TvgColor? = TvgColor.BLACK,
    block: (TvgCanvas) -> Unit,
) {
    ThorVG.use(threads = 0) {
        TvgPixelBuffer(width, height).use { pixels ->
            TvgCanvas.sw().use { canvas ->
                canvas.setTarget(pixels).require()
                if (background != null) {
                    val bg = TvgShape()
                    bg.appendRect(0f, 0f, width.toFloat(), height.toFloat()).require()
                    bg.fillColor = background
                    canvas.add(bg).require()
                }
                block(canvas)
                canvas.update().require()
                canvas.draw().require()
                canvas.sync().require()
            }
            val path = outputPath(outputDirectory, "$name.png")
            writePng(path, pixels)
            report(name, path, width, height, pixels.readPixels())
        }
    }
}
