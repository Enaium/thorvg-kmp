/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/LinearGradient.cpp, src/RadialGradient.cpp and src/ConicGradient.cpp.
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

package cn.enaium.thorvg.example.gradients

import cn.enaium.thorvg.example.common.ExampleTarget
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgColorStop
import cn.enaium.thorvg.TvgGradient
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.DrawingScene
import cn.enaium.thorvg.example.common.ExampleScene
import cn.enaium.thorvg.example.common.runSdlExample

/**
 * Official ThorVG gradient demos, shown in an SDL window:
 * - `LinearGradient`: two, three and four stop linear fills
 * - `RadialGradient`: focal points and radius
 * - `ConicGradient`: circular color sweeps
 */
object GradientsExample {

    private const val SIZE = 800

    fun scenes(): List<ExampleScene> = listOf(
        DrawingScene("LinearGradient", SIZE, SIZE) { linear(it) },
        DrawingScene("RadialGradient", SIZE, SIZE) { radial(it) },
        DrawingScene("ConicGradient", SIZE, SIZE) { conic(it) },
    )

    fun run() = runSdlExample("ThorVG Gradients", scenes())

    /** Port of `src/LinearGradient.cpp`. */
    private fun linear(target: ExampleTarget) {
        checkColorStopRoundtrip()
        TvgShape().apply {
            appendRect(0f, 0f, 400f, 400f).require()
            gradient = TvgGradient.Linear(0f, 0f, 400f, 400f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor.BLACK),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendCircle(400f, 400f, 200f).require()
            gradient = TvgGradient.Linear(400f, 200f, 400f, 600f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(255, 0, 0)),
                    TvgColorStop(0.5f, TvgColor(255, 255, 0)),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendCircle(600f, 600f, 150f, 100f).require()
            gradient = TvgGradient.Linear(450f, 600f, 750f, 600f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(0, 127, 0, 127)),
                    TvgColorStop(0.25f, TvgColor(0, 170, 170, 170)),
                    TvgColorStop(0.5f, TvgColor(200, 0, 200, 200)),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            target.add(this).require()
        }
    }

    /**
     * The C API stores stops as { float offset; uint8_t r,g,b,a; } structs.
     * Reading the values back after setting them catches ABI packing bugs in
     * each backend (notably the wasm bridge).
     */
    private fun checkColorStopRoundtrip() {
        val expected = listOf(
            TvgColorStop(0f, TvgColor(1, 2, 3, 4)),
            TvgColorStop(1f, TvgColor(250, 240, 230, 220)),
        )
        TvgGradient.Linear(0f, 0f, 1f, 1f).use { gradient ->
            gradient.colorStops = expected
            check(gradient.colorStops == expected) {
                "gradient color stops roundtrip failed: ${gradient.colorStops}"
            }
        }
    }

    /** Port of `src/RadialGradient.cpp`. */
    private fun radial(target: ExampleTarget) {
        TvgShape().apply {
            appendRect(0f, 0f, 400f, 400f).require()
            gradient = TvgGradient.Radial(TvgPoint(200f, 200f), 200f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor.WHITE),
                    TvgColorStop(1f, TvgColor.BLACK),
                )
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendCircle(400f, 400f, 200f).require()
            gradient = TvgGradient.Radial(TvgPoint(400f, 400f), 200f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(255, 0, 0)),
                    TvgColorStop(0.5f, TvgColor(255, 255, 0)),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendCircle(600f, 600f, 150f, 100f).require()
            gradient = TvgGradient.Radial(
                center = TvgPoint(600f, 600f),
                radius = 150f,
                focalCenter = TvgPoint(700f, 600f),
                focalRadius = 20f,
            ).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(0, 127, 0, 127)),
                    TvgColorStop(0.25f, TvgColor(0, 170, 170, 170)),
                    TvgColorStop(0.5f, TvgColor(200, 0, 200, 200)),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            target.add(this).require()
        }
    }

    /** Port of `src/ConicGradient.cpp`. */
    private fun conic(target: ExampleTarget) {
        TvgShape().apply {
            appendRect(0f, 0f, 400f, 400f).require()
            gradient = TvgGradient.Conic(TvgPoint(200f, 200f), 0f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor.WHITE),
                    TvgColorStop(1f, TvgColor.BLACK),
                )
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendCircle(400f, 400f, 200f).require()
            gradient = TvgGradient.Conic(TvgPoint(400f, 400f), 0f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(0, 255, 255)),
                    TvgColorStop(1f / 3f, TvgColor(255, 0, 255)),
                    TvgColorStop(2f / 3f, TvgColor(255, 255, 0)),
                    TvgColorStop(1f, TvgColor(0, 255, 255)),
                )
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendCircle(600f, 600f, 150f, 100f).require()
            gradient = TvgGradient.Conic(TvgPoint(600f, 600f), 0f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor(0, 127, 0, 127)),
                    TvgColorStop(0.25f, TvgColor(0, 170, 170, 170)),
                    TvgColorStop(0.5f, TvgColor(200, 0, 200, 200)),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            target.add(this).require()
        }
    }
}
