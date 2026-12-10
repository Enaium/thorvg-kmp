/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/Scene.cpp, src/SceneBlending.cpp, src/SceneEffects.cpp,
 * src/Masking.cpp and src/Clipping.cpp.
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

package cn.enaium.thorvg.example.scene

import cn.enaium.thorvg.TvgBlendMethod
import cn.enaium.thorvg.example.common.ExampleTarget
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgColorStop
import cn.enaium.thorvg.TvgGradient
import cn.enaium.thorvg.TvgMaskMethod
import cn.enaium.thorvg.TvgMatrix
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgScene
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.DrawingScene
import cn.enaium.thorvg.example.common.ExampleScene
import cn.enaium.thorvg.example.common.runSdlExample

/**
 * Official ThorVG scene demos, shown in an SDL window:
 * - `Scene`: nested scenes and a hand-built star
 * - `SceneBlending`: scene blend modes, opacity, scaling
 * - `SceneEffects`: gaussian blur, fill, tint and tritone post effects
 * - `Masking`: alpha, inverse-alpha, luma and inverse-luma masks
 * - `Clipping`: shape, scene and picture clipping
 */
object SceneExample {

    private const val SIZE = 800

    fun scenes(): List<ExampleScene> = listOf(
        DrawingScene("Scene", SIZE, SIZE) { scene(it) },
        DrawingScene("SceneBlending", SIZE, SIZE) { sceneBlending(it) },
        DrawingScene("SceneEffects", 1200, 800, background = TvgColor.WHITE) { sceneEffects(it) },
        DrawingScene("Masking", 1200, 1100) { masking(it) },
        DrawingScene("Clipping", SIZE, SIZE, background = TvgColor.WHITE) { clipping(it) },
    )

    fun run() = runSdlExample("ThorVG Scene", scenes())

    /** Port of `src/Scene.cpp`. */
    private fun scene(target: ExampleTarget) {
        val root = TvgScene()

        TvgShape().apply {
            appendRect(0f, 0f, 400f, 400f, 50f, 50f).require()
            fillColor = TvgColor(0, 255, 0)
            root.add(this).require()
        }
        TvgShape().apply {
            appendCircle(400f, 400f, 200f).require()
            fillColor = TvgColor(255, 255, 0)
            root.add(this).require()
        }
        TvgShape().apply {
            appendCircle(600f, 600f, 150f, 100f).require()
            fillColor = TvgColor(0, 255, 255)
            root.add(this).require()
        }

        val inner = TvgScene()
        TvgShape().apply {
            starPath(this)
            fillColor = TvgColor(0, 0, 255)
            inner.add(this).require()
        }
        TvgShape().apply {
            val cx = 550f
            val cy = 550f
            val radius = 125f
            val half = radius * 0.552284f
            moveTo(cx, cy - radius).require()
            cubicTo(cx + half, cy - radius, cx + radius, cy - half, cx + radius, cy).require()
            cubicTo(cx + radius, cy + half, cx + half, cy + radius, cx, cy + radius).require()
            cubicTo(cx - half, cy + radius, cx - radius, cy + half, cx - radius, cy).require()
            cubicTo(cx - radius, cy - half, cx - half, cy - radius, cx, cy - radius).require()
            closePath().require()
            fillColor = TvgColor(255, 0, 0)
            inner.add(this).require()
        }
        root.add(inner).require()
        target.add(root).require()
    }

    /** Port of `src/SceneBlending.cpp`. */
    private fun sceneBlending(target: ExampleTarget) {
        // Background.
        TvgShape().apply {
            appendRect(0f, 0f, SIZE.toFloat(), SIZE.toFloat()).require()
            fillColor = TvgColor(100, 100, 100)
            target.add(this).require()
        }

        val first = TvgScene()
        first.setBlendMethod(TvgBlendMethod.ADD)
        TvgShape().apply {
            appendCircle(400f, 400f, 250f).require()
            fillColor = TvgColor(255, 255, 0)
            first.add(this).require()
        }
        TvgShape().apply {
            appendRect(450f, 100f, 200f, 200f, 50f, 50f).require()
            fillColor = TvgColor(0, 255, 0)
            strokeWidth = 10f
            strokeColor = TvgColor.WHITE
            first.add(this).require()
        }
        target.add(first).require()

        val second = TvgScene()
        second.opacity = 127
        second.setBlendMethod(TvgBlendMethod.OVERLAY)
        second.scale(1.2f).require()

        TvgShape().apply {
            starPath(this)
            fillColor = TvgColor(0, 0, 255)
            strokeWidth = 10f
            strokeColor = TvgColor.WHITE
            opacity = 127
            second.add(this).require()
        }
        TvgShape().apply {
            val cx = 150f
            val cy = 150f
            val radius = 50f
            val half = radius * 0.552284f
            moveTo(cx, cy - radius).require()
            cubicTo(cx + half, cy - radius, cx + radius, cy - half, cx + radius, cy).require()
            cubicTo(cx + radius, cy + half, cx + half, cy + radius, cx, cy + radius).require()
            cubicTo(cx - half, cy + radius, cx - radius, cy + half, cx - radius, cy).require()
            cubicTo(cx - radius, cy - half, cx - half, cy - radius, cx, cy - radius).require()
            closePath().require()
            fillColor = TvgColor(255, 0, 0)
            strokeWidth = 10f
            strokeColor = TvgColor(0, 0, 255)
            opacity = 200
            scale(3f).require()
            second.add(this).require()
        }
        target.add(second).require()
    }

    /** Port of `src/SceneEffects.cpp` using ThorVG's bundled test SVG. */
    private fun sceneEffects(target: ExampleTarget) {
        val cellSize = 400f
        val svgPath = "thorvg/test/resources/test0.svg"

        fun pictureAt(x: Float, y: Float): TvgPicture = TvgPicture().apply {
            load(svgPath).require()
            size = TvgPoint(cellSize, cellSize)
            translate(x, y).require()
        }

        for (i in 0 until 3) {
            val blur = TvgScene()
            blur.add(pictureAt(cellSize * i, 0f)).require()
            blur.addGaussianBlur(sigma = 10.0, direction = i, border = 0, quality = 100).require()
            target.add(blur).require()
        }

        val fill = TvgScene()
        fill.add(pictureAt(0f, cellSize)).require()
        fill.addFill(TvgColor(0, 255, 0, 255)).require()
        target.add(fill).require()

        val tint = TvgScene()
        tint.add(pictureAt(cellSize, cellSize)).require()
        tint.addTint(TvgColor.BLACK, TvgColor(0, 255, 0), 100.0).require()
        target.add(tint).require()

        val tritone = TvgScene()
        tritone.add(pictureAt(cellSize * 2f, cellSize)).require()
        tritone.addTritone(
            shadow = TvgColor(0, 255, 0),
            midtone = TvgColor(199, 110, 36),
            highlight = TvgColor.WHITE,
            blend = 0,
        ).require()
        target.add(tritone).require()
    }

    /** Port of the shape-only blocks of `src/Masking.cpp`. */
    private fun masking(target: ExampleTarget) {
        // Alpha mask with a nested alpha mask.
        TvgShape().apply {
            appendRect(0f, 0f, 300f, 300f).require()
            fillColor = TvgColor(0, 0, 255)
            val mask = TvgShape().apply {
                appendCircle(150f, 150f, 93.75f).require()
                fillColor = TvgColor.WHITE
            }
            val nested = TvgShape().apply {
                appendCircle(165f, 165f, 93.75f).require()
                fillColor = TvgColor.WHITE
            }
            mask.setMask(nested, TvgMaskMethod.ALPHA).require()
            setMask(mask, TvgMaskMethod.ALPHA).require()
            target.add(this).require()
        }

        // Inverse-alpha mask with a nested inverse-alpha mask.
        TvgShape().apply {
            appendRect(600f, 0f, 300f, 300f).require()
            fillColor = TvgColor(0, 0, 255)
            val mask = TvgShape().apply {
                appendCircle(750f, 150f, 93.75f).require()
                fillColor = TvgColor.WHITE
            }
            val nested = TvgShape().apply {
                appendCircle(765f, 165f, 93.75f).require()
                fillColor = TvgColor.WHITE
            }
            mask.setMask(nested, TvgMaskMethod.INVERSE_ALPHA).require()
            setMask(mask, TvgMaskMethod.INVERSE_ALPHA).require()
            target.add(this).require()
        }

        // Luma mask.
        TvgShape().apply {
            appendRect(0f, 525f, 300f, 300f).require()
            fillColor = TvgColor(255, 0, 0)
            val mask = TvgShape().apply {
                appendCircle(150f, 675f, 93.75f).require()
                fillColor = TvgColor(255, 100, 255)
            }
            val nested = TvgShape().apply {
                appendCircle(165f, 690f, 93.75f).require()
                fillColor = TvgColor(255, 200, 255)
            }
            mask.setMask(nested, TvgMaskMethod.LUMA).require()
            setMask(mask, TvgMaskMethod.LUMA).require()
            target.add(this).require()
        }

        // Inverse-luma mask.
        TvgShape().apply {
            appendRect(600f, 525f, 300f, 300f).require()
            fillColor = TvgColor(255, 0, 0)
            val mask = TvgShape().apply {
                appendCircle(750f, 675f, 93.75f).require()
                fillColor = TvgColor(255, 100, 255)
            }
            val nested = TvgShape().apply {
                appendCircle(765f, 690f, 93.75f).require()
                fillColor = TvgColor(255, 200, 255)
            }
            mask.setMask(nested, TvgMaskMethod.INVERSE_LUMA).require()
            setMask(mask, TvgMaskMethod.INVERSE_LUMA).require()
            target.add(this).require()
        }
    }

    /** Port of `src/Clipping.cpp` (the SVG block uses a bundled PNG instead). */
    private fun clipping(target: ExampleTarget) {
        val first = TvgScene()
        TvgShape().apply {
            starPath(this)
            fillColor = TvgColor(255, 255, 0)
            strokeColor = TvgColor(255, 0, 0)
            strokeWidth = 10f
            translate(-10f, -10f).require()
            clip = TvgShape().apply {
                appendCircle(200f, 230f, 110f).require()
                translate(10f, 10f).require()
            }
            first.add(this).require()
        }
        TvgShape().apply {
            starPath(this)
            fillColor = TvgColor(0, 255, 255)
            strokeColor = TvgColor(0, 255, 0)
            strokeWidth = 10f
            opacity = 100
            translate(10f, 40f).require()
            first.add(this).require()
        }
        first.clip = TvgShape().apply {
            appendCircle(200f, 230f, 130f).require()
            translate(10f, 10f).require()
        }
        target.add(first).require()

        TvgShape().apply {
            starPath(this)
            gradient = TvgGradient.Linear(100f, 100f, 300f, 300f).apply {
                colorStops = listOf(
                    TvgColorStop(0f, TvgColor.BLACK),
                    TvgColorStop(1f, TvgColor.WHITE),
                )
            }
            strokeColor = TvgColor(255, 0, 0)
            strokeWidth = 10f
            translate(400f, 0f).require()
            clip = TvgShape().apply {
                appendRect(500f, 120f, 200f, 200f).require()
                translate(20f, 20f).require()
            }
            target.add(this).require()
        }

        TvgPicture().apply {
            val path = "thorvg/test/resources/test.png"
            load(path).require()
            scale(3f).require()
            translate(50f, 400f).require()
            clip = TvgShape().apply {
                appendCircle(200f, 510f, 50f).require()
                appendCircle(200f, 650f, 50f).require()
                translate(20f, 20f).require()
            }
            target.add(this).require()
        }

        TvgShape().apply {
            appendRect(500f, 420f, 250f, 250f, 20f, 20f).require()
            fillColor = TvgColor(255, 0, 255, 160)
            clip = TvgShape().apply {
                appendCircle(600f, 550f, 150f).require()
                strokeWidth = 20f
            }
            target.add(this).require()
        }
    }

    private fun starPath(shape: TvgShape) {
        shape.moveTo(199f, 34f).require()
        shape.lineTo(253f, 143f).require()
        shape.lineTo(374f, 160f).require()
        shape.lineTo(287f, 244f).require()
        shape.lineTo(307f, 365f).require()
        shape.lineTo(199f, 309f).require()
        shape.lineTo(97f, 365f).require()
        shape.lineTo(112f, 245f).require()
        shape.lineTo(26f, 161f).require()
        shape.lineTo(146f, 143f).require()
        shape.closePath().require()
    }
}
