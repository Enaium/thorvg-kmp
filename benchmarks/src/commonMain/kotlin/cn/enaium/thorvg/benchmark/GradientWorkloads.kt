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
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgColorStop
import cn.enaium.thorvg.TvgGradient
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require

internal class LinearGradientWorkload(options: BenchmarkOptions) :
    ShapeWorkload(options, "lineargradient") {

    override fun build(canvas: TvgCanvas, width: Int, height: Int) {
        val config = RectGenConfig(width, height, options.count)
        val rects = generateRects(options.seed, 0, config)
        for (rect in rects) {
            val shape = TvgShape()
            shape.appendRect(rect.x, rect.y, rect.w, rect.h).require()
            shape.gradient = TvgGradient.Linear(
                rect.x, rect.y, rect.x + rect.w, rect.y + rect.h,
            ).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(rect.r.toInt(), rect.g.toInt(), rect.b.toInt(), rect.a.toInt())),
                    TvgColorStop(
                        1f,
                        TvgColor(
                            255 - rect.r.toInt(),
                            255 - rect.g.toInt(),
                            255 - rect.b.toInt(),
                            rect.a.toInt(),
                        ),
                    ),
                )
            }
            canvas.add(shape).require()
            paints += shape
            centers += TvgPoint(rect.x + rect.w * 0.5f, rect.y + rect.h * 0.5f)
        }
    }
}

internal class RadialGradientWorkload(options: BenchmarkOptions) :
    ShapeWorkload(options, "radialgradient") {

    override val maxRotationDeg: Float = 0f

    override fun build(canvas: TvgCanvas, width: Int, height: Int) {
        val config = CircleGenConfig(width, height, options.count)
        val circles = generateCircles(options.seed, 0, config)
        for (circle in circles) {
            val shape = TvgShape()
            shape.appendCircle(circle.cx, circle.cy, circle.radius).require()
            shape.gradient = TvgGradient.Radial(
                center = TvgPoint(circle.cx, circle.cy),
                radius = circle.radius,
                focalCenter = TvgPoint(circle.cx, circle.cy),
                focalRadius = 0f,
            ).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(circle.r.toInt(), circle.g.toInt(), circle.b.toInt(), circle.a.toInt())),
                    TvgColorStop(
                        1f,
                        TvgColor(
                            255 - circle.r.toInt(),
                            255 - circle.g.toInt(),
                            255 - circle.b.toInt(),
                            circle.a.toInt(),
                        ),
                    ),
                )
            }
            canvas.add(shape).require()
            paints += shape
            centers += TvgPoint(circle.cx, circle.cy)
        }
    }
}
