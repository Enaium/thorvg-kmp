/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG examples (thorvg/thorvg.example):
 * src/TextTtf.cpp, src/TextMetrics.cpp and src/TextLineWrap.cpp.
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

package cn.enaium.thorvg.example.text

import cn.enaium.thorvg.example.common.ExampleTarget
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.TvgText
import cn.enaium.thorvg.TvgTextWrap
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.require
import cn.enaium.thorvg.example.common.bundledFontPath
import cn.enaium.thorvg.example.common.readBytes
import cn.enaium.thorvg.example.common.DrawingScene
import cn.enaium.thorvg.example.common.ExampleScene
import cn.enaium.thorvg.example.common.runSdlExample

/**
 * Official ThorVG text demos, shown in an SDL window:
 * - `TextTtf`: font registration, sizes, italic and colors
 * - `TextMetrics`: font/glyph metrics and a caret
 * - `TextLineWrap`: character, word, smart and ellipsis wrapping
 */
object TextExample {

    private const val SIZE = 800
    private const val FONT = "PublicSans"

    private var fontLoaded = false

    fun scenes(): List<ExampleScene> = listOf(
        DrawingScene(
            "TextTtf", SIZE, SIZE,
            background = TvgColor(75, 75, 75),
            prepareBlock = { ensureFont() },
        ) { textTtf(it) },
        DrawingScene(
            "TextMetrics", SIZE, SIZE,
            background = TvgColor.BLACK,
            prepareBlock = { ensureFont() },
        ) { textMetrics(it) },
        DrawingScene(
            "TextLineWrap", SIZE, SIZE,
            background = TvgColor.BLACK,
            prepareBlock = { ensureFont() },
        ) { textLineWrap(it) },
    )

    fun run() = runSdlExample("ThorVG Text", scenes())

    private fun ensureFont() {
        if (fontLoaded) return
        val path = bundledFontPath("PublicSans-Regular.ttf")
        val fontBytes = readBytes(path) ?: error("missing font $path (run from the repository root)")
        ThorVG.loadFontData(FONT, fontBytes, mimeType = "ttf", copy = true).require()
        fontLoaded = true
    }

    /** Port of `src/TextTtf.cpp` using the bundled Public Sans font. */
    private fun textTtf(target: ExampleTarget) {
        TvgText().apply {
            setFont(FONT).require()
            setSize(60f).require()
            text = "THORVG TrueType Font"
            setColor(TvgColor.WHITE).require()
            target.add(this).require()
        }

        TvgText().apply {
            setFont(FONT).require()
            setSize(30f).require()
            setItalicShear(0.18f).require()
            text = "Font = \"$FONT\", Size = 30, Style = Italic"
            translate(0f, 120f).require()
            setColor(TvgColor.WHITE).require()
            target.add(this).require()
        }

        TvgText().apply {
            setFont(FONT).require()
            setSize(40f).require()
            text = "Kerning Test: VA, AV, TJ, JT"
            translate(0f, 195f).require()
            setColor(TvgColor.WHITE).require()
            target.add(this).require()
        }

        listOf(
            TvgColor(255, 0, 255) to "Purple Text",
            TvgColor(150, 150, 150) to "Gray Text",
            TvgColor(255, 255, 0) to "Yellow Text",
        ).forEachIndexed { index, (color, label) ->
            TvgText().apply {
                setFont(FONT).require()
                setSize(25f).require()
                text = label
                setColor(color).require()
                translate(index * 220f, 280f).require()
                target.add(this).require()
            }
        }

        TvgText().apply {
            setFont(FONT).require()
            setSize(30f).require()
            text = "Transformed Text - 30°"
            translate(500f, 380f).require()
            rotate(30f).require()
            setColor(TvgColor(200, 200, 200)).require()
            target.add(this).require()
        }
    }

    /** Port of the static parts of `src/TextMetrics.cpp`. */
    private fun textMetrics(target: ExampleTarget) {
        val border = 150f
        TvgShape().apply {
            strokeColor = TvgColor(100, 100, 100)
            strokeWidth = 1f
            setStrokeDash(floatArrayOf(10f, 10f)).require()
            moveTo(border, border).require()
            lineTo(SIZE - border, border).require()
            lineTo(SIZE - border, SIZE - border).require()
            lineTo(border, SIZE - border).require()
            closePath().require()
            target.add(this).require()
        }

        val content = "Type here: ThorVG"
        val text = TvgText()
        text.setFont(FONT).require()
        text.setSize(64f).require()
        text.text = content
        text.setAlign(0f, 0f).require()
        text.setColor(TvgColor.WHITE).require()
        text.transform = cn.enaium.thorvg.TvgMatrix.translation(border + 10f, border + 10f)
        target.add(text).require()

        val metrics = text.metrics
        var caretX = border + 10f
        var caretY = border + 10f
        for (ch in content) {
            val glyph = text.glyphMetrics(ch.toString())
            caretX += glyph.advance
            caretY = border + 10f + metrics.ascent
        }

        TvgShape().apply {
            appendRect(caretX + 2f, caretY - metrics.ascent, 3f, metrics.ascent + 8f).require()
            fillColor = TvgColor(255, 255, 0)
            target.add(this).require()
        }

        println("[TextMetrics] lines=${text.lineCount}, length=${text.length}")
        println("[TextMetrics] ascent=${metrics.ascent}, descent=${metrics.descent}, lineGap=${metrics.lineGap}, advance=${metrics.advance}")
        println("[TextMetrics] glyph 'T'=${text.glyphMetrics("T")}")
    }

    /** Port of `src/TextLineWrap.cpp`. */
    private fun textLineWrap(target: ExampleTarget) {
        val box = 230f to 120f
        val modes = listOf(
            "TextWrap::Character" to TvgTextWrap.CHARACTER,
            "TextWrap::Word" to TvgTextWrap.WORD,
            "TextWrap::Smart" to TvgTextWrap.SMART,
            "TextWrap::Ellipsis" to TvgTextWrap.ELLIPSIS,
        )

        fun guide(title: String, x: Float, y: Float) {
            TvgText().apply {
                setFont(FONT).require()
                setSize(14f).require()
                text = title
                setColor(TvgColor(200, 200, 200)).require()
                translate(x, y).require()
                target.add(this).require()
            }
            TvgShape().apply {
                strokeColor = TvgColor(100, 100, 100)
                strokeWidth = 1f
                appendRect(x, y + 30f, box.first, box.second).require()
                target.add(this).require()
            }
        }

        fun wrapText(content: String, x: Float, y: Float, align: cn.enaium.thorvg.TvgPoint, mode: TvgTextWrap) {
            TvgText().apply {
                setFont(FONT).require()
                setSize(20f).require()
                text = content
                setLayout(box.first, box.second).require()
                setAlign(align.x, align.y).require()
                setWrapMode(mode).require()
                setColor(TvgColor.WHITE).require()
                translate(x, y + 30f).require()
                target.add(this).require()
            }
        }

        val content = "This is a lengthy text used to test line wrapping and alignment."
        modes.forEachIndexed { row, (title, mode) ->
            val y = 40f + row * 180f
            listOf(
                Triple(25f, 0f, "top-left"),
                Triple(290f, 0.5f, "middle-center"),
                Triple(550f, 1f, "bottom-right"),
            ).forEach { (x, align, _) ->
                guide("$title", x, y)
                wrapText(content, x, y, cn.enaium.thorvg.TvgPoint(align, align), mode)
            }
        }
    }
}
