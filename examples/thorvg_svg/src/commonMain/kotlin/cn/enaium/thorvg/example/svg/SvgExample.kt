/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/PictureSvg.cpp, src/Svg.cpp and src/Accessor.cpp.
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

package cn.enaium.thorvg.example.svg

import cn.enaium.thorvg.TvgAccessor
import cn.enaium.thorvg.example.common.ExampleTarget
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.DrawingScene
import cn.enaium.thorvg.example.common.ExampleScene
import cn.enaium.thorvg.example.common.runSdlExample

/**
 * Official ThorVG SVG demos, shown in an SDL window:
 * - `PictureSvg`: centered, aspect-preserving SVG rendering
 * - `Svg`: a grid of bundled SVG documents
 * - `Accessor`: walking accessible SVG nodes and mutating them by id
 */
object SvgExample {

    private const val SIZE = 800

    private val ACCESSIBLE_SVG = """
        <svg xmlns="http://www.w3.org/2000/svg" width="800" height="800" viewBox="0 0 800 800">
          <rect id="bg" width="800" height="800" fill="#20242e"/>
          <circle id="ring" cx="400" cy="400" r="290" fill="none" stroke="#2f3a4a" stroke-width="8"/>
          <path id="star"
                d="M400 120 L458 302 L650 302 L494 414 L553 596 L400 484 L247 596 L306 414 L150 302 L342 302 Z"
                fill="#ff5c8a" stroke="#1b1e26" stroke-width="6"/>
          <circle id="dot" cx="400" cy="400" r="46" fill="#ffd166"/>
        </svg>
    """.trimIndent()

    fun scenes(): List<ExampleScene> = listOf(
        DrawingScene("PictureSvg", 1024, 1024, background = TvgColor(50, 50, 50)) { pictureSvg(it) },
        DrawingScene("Svg", 1200, 1200, background = TvgColor(150, 150, 150)) { svgGrid(it) },
        DrawingScene("Accessor", SIZE, SIZE) { accessor(it) },
    )

    fun run() = runSdlExample("ThorVG SVG", scenes())

    /** Port of `src/PictureSvg.cpp` / `src/Picture.cpp` centering logic. */
    private fun pictureSvg(target: ExampleTarget) {
        val picture = TvgPicture()
        picture.origin = TvgPoint(0.5f, 0.5f)
        picture.load("thorvg/test/resources/test0.svg").require()

        val intrinsic = picture.size
        val scale = if (intrinsic.x > intrinsic.y) 1024f / intrinsic.x else 1024f / intrinsic.y
        picture.scale(scale).require()
        picture.translate(512f, 512f).require()
        target.add(picture).require()
    }

    /** Port of `src/Svg.cpp`: a grid of SVG files scaled to fit their cells. */
    private fun svgGrid(target: ExampleTarget) {
        val files = listOf(
            "thorvg/test/resources/test0.svg",
            "thorvg/test/resources/test1.svg",
            "thorvg/test/resources/test2.svg",
            "thorvg/test/resources/test3.svg",
            "thorvg/test/resources/test4.svg",
        )
        val columns = 3
        val cell = 400f
        files.forEachIndexed { index, path ->
            val picture = TvgPicture()
            picture.origin = TvgPoint(0.5f, 0.5f)
            picture.load(path).require()
            val intrinsic = picture.size
            val scale = if (intrinsic.x > intrinsic.y) cell / intrinsic.x else cell / intrinsic.y
            picture.scale(scale).require()
            picture.translate(
                (index % columns) * cell + cell / 2f,
                (index / columns) * cell + cell / 2f,
            ).require()
            target.add(picture).require()
        }
    }

    /** Port of `src/Accessor.cpp`. */
    private fun accessor(target: ExampleTarget) {
        val picture = TvgPicture()
        picture.setAccessible(true).require()
        picture.loadData(ACCESSIBLE_SVG.encodeToByteArray(), "svg").require()

        val starId = TvgAccessor.generateId("star")
        TvgAccessor.create().use { accessor ->
            accessor.visit(picture) { paint ->
                if (paint.id == starId) {
                    println("[Accessor] visited node: ${accessor.name(paint.id)}")
                    (paint as? TvgShape)?.fillColor = TvgColor(64, 144, 255)
                }
                true
            }.require()
        }

        // Direct access to the same node.
        val star = picture.paint(starId) as? TvgShape
        star?.let {
            it.strokeColor = TvgColor(255, 220, 0)
            it.strokeWidth = 5f
            println("[Accessor] direct node lookup: ${star.type}")
        }

        target.add(picture).require()
    }
}
