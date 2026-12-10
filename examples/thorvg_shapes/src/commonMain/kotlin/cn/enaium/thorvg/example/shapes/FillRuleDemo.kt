/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG example src/FillRule.cpp.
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
import cn.enaium.thorvg.TvgFillRule
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require

internal fun drawFillRule(target: ExampleTarget) {
    TvgShape().apply {
        moveTo(205f, 35f).require()
        lineTo(330f, 355f).require()
        lineTo(25f, 150f).require()
        lineTo(385f, 150f).require()
        lineTo(80f, 355f).require()
        closePath().require()
        fillColor = TvgColor.WHITE
        fillRule = TvgFillRule.NON_ZERO
        target.add(this).require()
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
        target.add(this).require()
    }
}
