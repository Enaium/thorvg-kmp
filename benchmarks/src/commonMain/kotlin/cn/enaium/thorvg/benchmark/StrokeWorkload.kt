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
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.TvgStrokeCap
import cn.enaium.thorvg.TvgStrokeJoin
import cn.enaium.thorvg.require
import kotlin.math.roundToInt

internal class StrokeWorkload(options: BenchmarkOptions) : ShapeWorkload(options, "stroke") {

    private val alpha = (options.opacity * 255f).roundToInt().coerceIn(0, 255)

    override fun build(canvas: TvgCanvas, width: Int, height: Int) {
        val config = DesignerStrokeGenConfig(width, height, options.count)
        val strokes = generateDesignerStrokes(options.seed, config)
        for (stroke in strokes) {
            val shape = TvgShape()
            val commands = pathTemplate(stroke.kind)
            for (command in commands) {
                when (command.verb) {
                    PathVerb.MOVE -> shape.moveTo(
                        stroke.x + stroke.w * command.x1,
                        stroke.y + stroke.h * command.y1,
                    ).require()
                    PathVerb.LINE -> shape.lineTo(
                        stroke.x + stroke.w * command.x1,
                        stroke.y + stroke.h * command.y1,
                    ).require()
                    PathVerb.CUBIC -> shape.cubicTo(
                        stroke.x + stroke.w * command.x1,
                        stroke.y + stroke.h * command.y1,
                        stroke.x + stroke.w * command.x2,
                        stroke.y + stroke.h * command.y2,
                        stroke.x + stroke.w * command.x3,
                        stroke.y + stroke.h * command.y3,
                    ).require()
                    PathVerb.CLOSE -> shape.closePath().require()
                }
            }
            shape.fillColor = TvgColor(0, 0, 0, 0)
            shape.strokeColor = TvgColor(stroke.r.toInt(), stroke.g.toInt(), stroke.b.toInt(), alpha)
            shape.strokeWidth = stroke.strokeWidth
            shape.strokeCap = TvgStrokeCap.ROUND
            shape.strokeJoin = TvgStrokeJoin.ROUND
            canvas.add(shape).require()
            paints += shape
            centers += TvgPoint(stroke.x + stroke.w * 0.5f, stroke.y + stroke.h * 0.5f)
        }
    }
}
