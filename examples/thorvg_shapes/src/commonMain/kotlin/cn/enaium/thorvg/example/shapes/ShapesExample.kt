/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/Shapes.cpp, src/Stroke.cpp and src/FillRule.cpp.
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

package cn.enaium.thorvg.example.shapes

import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.example.common.DrawingScene
import cn.enaium.thorvg.example.common.ExampleScene
import cn.enaium.thorvg.example.common.runSdlExample

/**
 * Official ThorVG shape demos:
 * - `Shapes`: composite path, rounded rectangles, circle and ellipse
 * - `Stroke`: joins, caps and widths
 * - `FillRule`: non-zero vs even-odd
 */
object ShapesExample {

    private const val SIZE = 800

    fun scenes(): List<ExampleScene> = listOf(
        DrawingScene("Shapes", SIZE, SIZE, background = TvgColor.BLACK) { canvas -> drawShapes(canvas) },
        DrawingScene("Stroke", SIZE, SIZE, background = TvgColor.BLACK) { canvas -> drawStroke(canvas) },
        DrawingScene("FillRule", SIZE, SIZE, background = TvgColor.BLACK) { canvas -> drawFillRule(canvas) },
    )

    fun run() = runSdlExample("ThorVG Shapes", scenes())
}
