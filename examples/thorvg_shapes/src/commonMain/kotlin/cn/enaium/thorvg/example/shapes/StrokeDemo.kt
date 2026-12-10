/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG example src/Stroke.cpp.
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

import cn.enaium.thorvg.example.common.ExampleTarget
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.TvgStrokeCap
import cn.enaium.thorvg.TvgStrokeJoin
import cn.enaium.thorvg.require

internal fun drawStroke(target: ExampleTarget) {
    val joins = listOf(TvgStrokeJoin.BEVEL, TvgStrokeJoin.ROUND, TvgStrokeJoin.MITER)
    joins.forEachIndexed { index, join ->
        TvgShape().apply {
            appendRect(50f + index * 250f, 50f, 200f, 200f).require()
            fillColor = TvgColor(50, 50, 50)
            strokeColor = TvgColor.WHITE
            strokeJoin = join
            strokeWidth = 10f
            target.add(this).require()
        }
    }

    listOf(1f, 2f, 4f).forEachIndexed { index, width ->
        TvgShape().apply {
            appendCircle(150f + index * 250f, 400f, 100f).require()
            fillColor = TvgColor(50, 50, 50)
            strokeColor = TvgColor.WHITE
            strokeWidth = width
            target.add(this).require()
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
            target.add(this).require()
        }
        TvgShape().apply {
            moveTo(500f + 25f * i, 550f).require()
            lineTo(500f + 25f * i, 780f).require()
            strokeColor = TvgColor.WHITE
            strokeWidth = (i + 1).toFloat()
            strokeCap = TvgStrokeCap.ROUND
            target.add(this).require()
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
            target.add(this).require()
        }
    }
}
