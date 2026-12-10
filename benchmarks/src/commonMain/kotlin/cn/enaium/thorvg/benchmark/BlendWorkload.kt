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

import cn.enaium.thorvg.TvgBlendMethod
import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require

/** Official blend workload: 250 squares for each of the 17 blend modes. */
internal class BlendWorkload(options: BenchmarkOptions) : ShapeWorkload(options, "blend") {

    private val modes = listOf(
        TvgBlendMethod.NORMAL, TvgBlendMethod.MULTIPLY, TvgBlendMethod.SCREEN,
        TvgBlendMethod.OVERLAY, TvgBlendMethod.DARKEN, TvgBlendMethod.LIGHTEN,
        TvgBlendMethod.COLOR_DODGE, TvgBlendMethod.COLOR_BURN, TvgBlendMethod.HARD_LIGHT,
        TvgBlendMethod.SOFT_LIGHT, TvgBlendMethod.DIFFERENCE, TvgBlendMethod.EXCLUSION,
        TvgBlendMethod.HUE, TvgBlendMethod.SATURATION, TvgBlendMethod.COLOR,
        TvgBlendMethod.LUMINOSITY, TvgBlendMethod.ADD,
    )

    override fun build(canvas: TvgCanvas, width: Int, height: Int) {
        val config = RectGenConfig(
            canvasWidth = width,
            canvasHeight = height,
            rectCount = modes.size * 250,
            alphaMin = 64u,
            alphaMax = 255u,
        )
        val rects = generateRects(options.seed, 0, config)
        for ((index, rect) in rects.withIndex()) {
            val square = TvgShape()
            square.appendRect(rect.x, rect.y, rect.w, rect.w).require()
            square.fillColor = TvgColor(rect.r.toInt(), rect.g.toInt(), rect.b.toInt(), rect.a.toInt())
            square.setBlendMethod(modes[index % modes.size]).require()
            canvas.add(square).require()
            paints += square
            centers += TvgPoint(rect.x + rect.w * 0.5f, rect.y + rect.w * 0.5f)
        }
    }
}
