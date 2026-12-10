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

import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgFillRule
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.TvgStrokeCap
import cn.enaium.thorvg.TvgStrokeJoin
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.renderExample

/**
 * Official ThorVG shape demos, rendered to PNG:
 * - `Shapes`: composite path, rounded rectangles, circle and ellipse
 * - `Stroke`: joins, caps and widths
 * - `FillRule`: non-zero vs even-odd
 */
object ShapesExample {

    private const val SIZE = 800

    fun run(outputDirectory: String) {
        renderExample("Shapes", SIZE, SIZE, outputDirectory) { canvas ->
            shapes(canvas)
        }
        renderExample("Stroke", SIZE, SIZE, outputDirectory) { canvas ->
            stroke(canvas)
        }
        renderExample("FillRule", SIZE, SIZE, outputDirectory) { canvas ->
            fillRule(canvas)
        }
    }

    /** Port of `src/Shapes.cpp`. */
    private fun shapes(canvas: TvgCanvas) {
        // Composite shape: rounded rectangle + two circles.
        TvgShape().apply {
            appendRect(0f, 0f, 300f, 300f, 50f, 50f).require()
            appendCircle(400f, 150f, 150f, 150f).require()
            appendCircle(600f, 150f, 150f, 100f).require()
            fillColor = TvgColor(255, 255, 0)
            canvas.add(this).require()
        }

        // Round rectangle.
        TvgShape().apply {
            appendRect(0f, 450f, 300f, 300f, 50f, 50f).require()
            fillColor = TvgColor(0, 255, 0)
            canvas.add(this).require()
        }

        // Circle.
        TvgShape().apply {
            appendCircle(400f, 600f, 150f, 150f).require()
            fillColor = TvgColor(255, 255, 0)
            canvas.add(this).require()
        }

        // Ellipse.
        TvgShape().apply {
            appendCircle(600f, 600f, 150f, 100f).require()
            fillColor = TvgColor(0, 255, 255)
            canvas.add(this).require()
        }
    }

    /** Port of `src/Stroke.cpp`. */
    private fun stroke(canvas: TvgCanvas) {
        val joins = listOf(TvgStrokeJoin.BEVEL, TvgStrokeJoin.ROUND, TvgStrokeJoin.MITER)
        joins.forEachIndexed { index, join ->
            TvgShape().apply {
                appendRect(50f + index * 250f, 50f, 200f, 200f).require()
                fillColor = TvgColor(50, 50, 50)
                strokeColor = TvgColor.WHITE
                strokeJoin = join
                strokeWidth = 10f
                canvas.add(this).require()
            }
        }

        listOf(1f, 2f, 4f).forEachIndexed { index, width ->
            TvgShape().apply {
                appendCircle(150f + index * 250f, 400f, 100f).require()
                fillColor = TvgColor(50, 50, 50)
                strokeColor = TvgColor.WHITE
                strokeWidth = width
                canvas.add(this).require()
            }
        }

        // Stroke width ramp.
        for (i in 0 until 10) {
            TvgShape().apply {
                moveTo(50f, 550f + 25f * i).require()
                lineTo(300f, 550f + 25f * i).require()
                strokeColor = TvgColor.WHITE
                strokeWidth = (i + 1).toFloat()
                strokeCap = TvgStrokeCap.ROUND
                canvas.add(this).require()
            }
            TvgShape().apply {
                moveTo(500f + 25f * i, 550f).require()
                lineTo(500f + 25f * i, 780f).require()
                strokeColor = TvgColor.WHITE
                strokeWidth = (i + 1).toFloat()
                strokeCap = TvgStrokeCap.ROUND
                canvas.add(this).require()
            }
        }

        // Stroke cap comparison.
        val caps = listOf(TvgStrokeCap.ROUND, TvgStrokeCap.SQUARE, TvgStrokeCap.BUTT)
        caps.forEachIndexed { index, cap ->
            TvgShape().apply {
                moveTo(360f, 580f + index * 50f).require()
                lineTo(450f, 580f + index * 50f).require()
                strokeColor = TvgColor.WHITE
                strokeWidth = 15f
                strokeCap = cap
                canvas.add(this).require()
            }
        }
    }

    /** Port of `src/FillRule.cpp`. */
    private fun fillRule(canvas: TvgCanvas) {
        TvgShape().apply {
            moveTo(205f, 35f).require()
            lineTo(330f, 355f).require()
            lineTo(25f, 150f).require()
            lineTo(385f, 150f).require()
            lineTo(80f, 355f).require()
            closePath().require()
            fillColor = TvgColor.WHITE
            fillRule = TvgFillRule.NON_ZERO
            canvas.add(this).require()
        }

        TvgShape().apply {
            moveTo(535f, 335f).require()
            lineTo(660f, 655f).require()
            lineTo(355f, 450f).require()
            lineTo(715f, 450f).require()
            lineTo(410f, 655f).require()
            closePath().require()
            fillColor = TvgColor.WHITE
            fillRule = TvgFillRule.EVEN_ODD
            canvas.add(this).require()
        }
    }
}
