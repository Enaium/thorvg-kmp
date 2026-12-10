/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG example src/Shapes.cpp.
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
import cn.enaium.thorvg.require

internal fun drawShapes(target: ExampleTarget) {
    // Composite shape: rounded rectangle + two circles.
    TvgShape().apply {
        appendRect(0f, 0f, 300f, 300f, 50f, 50f).require()
        appendCircle(400f, 150f, 150f, 150f).require()
        appendCircle(600f, 150f, 150f, 100f).require()
        fillColor = TvgColor(255, 255, 0)
        target.add(this).require()
    }

    // Round rectangle.
    TvgShape().apply {
        appendRect(0f, 450f, 300f, 300f, 50f, 50f).require()
        fillColor = TvgColor(0, 255, 0)
        target.add(this).require()
    }

    // Circle.
    TvgShape().apply {
        appendCircle(400f, 600f, 150f, 150f).require()
        fillColor = TvgColor(255, 255, 0)
        target.add(this).require()
    }

    // Ellipse.
    TvgShape().apply {
        appendCircle(600f, 600f, 150f, 100f).require()
        fillColor = TvgColor(0, 255, 255)
        target.add(this).require()
    }
}
