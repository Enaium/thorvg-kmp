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

package cn.enaium.thorvg

/**
 * A text paint laid out from a registered font.
 *
 * Register a font with [ThorVG.loadFont]/[ThorVG.loadFontData], then set
 * [font] to the registered name (or to the path passed to [ThorVG.loadFont]).
 */
class TvgText internal constructor(handle: Long) : TvgPaint(handle) {

    constructor() : this(TvgBridge.textNew().requireHandle("TvgText.create"))

    /** Sets the font family name. */
    fun setFont(name: String): TvgResult {
        checkOpen()
        return TvgBridge.textSetFont(handle, name).toTvgResult()
    }

    /** Sets the font size in points. */
    fun setSize(size: Float): TvgResult {
        checkOpen()
        return TvgBridge.textSetSize(handle, size).toTvgResult()
    }

    /** The assigned UTF-8 text. */
    var text: String
        get() {
            checkOpen()
            return TvgBridge.textGetText(handle)
        }
        set(value) {
            checkOpen()
            TvgBridge.textSetText(handle, value).requireSuccess("text.text")
        }

    /** Sets horizontal/vertical anchoring in 0..1. */
    fun setAlign(x: Float, y: Float): TvgResult {
        checkOpen()
        return TvgBridge.textAlign(handle, x, y).toTvgResult()
    }

    /** Sets the virtual layout box; zero on an axis means unconstrained. */
    fun setLayout(width: Float, height: Float): TvgResult {
        checkOpen()
        return TvgBridge.textLayout(handle, width, height).toTvgResult()
    }

    /** Sets the wrapping mode. */
    fun setWrapMode(mode: TvgTextWrap): TvgResult {
        checkOpen()
        return TvgBridge.textWrapMode(handle, mode.code).toTvgResult()
    }

    /** Sets letter and line spacing. */
    fun setSpacing(letter: Float, line: Float): TvgResult {
        checkOpen()
        return TvgBridge.textSpacing(handle, letter, line).toTvgResult()
    }

    /** Sets the italic shear in 0..0.5. */
    fun setItalicShear(shear: Float): TvgResult {
        checkOpen()
        return TvgBridge.textSetItalic(handle, shear).toTvgResult()
    }

    /** Sets the solid fill color. */
    fun setColor(color: TvgColor): TvgResult {
        checkOpen()
        return TvgBridge.textSetColor(handle, color.r, color.g, color.b).toTvgResult()
    }

    /**
     * Sets the fill gradient. ThorVG takes ownership of a gradient assigned
     * to a text paint.
     */
    fun setGradient(gradient: TvgGradient): TvgResult {
        checkOpen()
        gradient.claimOwnership("text.gradient")
        val result = TvgBridge.textSetGradient(handle, gradient.handle).toTvgResult()
        if (result.isSuccess) gradient.markOwned()
        return result
    }

    /** Adds an outline of [width] in [color]. */
    fun setOutline(width: Float, color: TvgColor): TvgResult {
        checkOpen()
        return TvgBridge.textSetOutline(handle, width, color.r, color.g, color.b).toTvgResult()
    }

    /** The number of laid-out lines. */
    val lineCount: Int
        get() {
            checkOpen()
            return TvgBridge.textLineCount(handle)
        }

    /** The number of UTF-8 characters in the text. */
    val length: Int
        get() {
            checkOpen()
            return TvgBridge.textGetLength(handle)
        }

    /** The font metrics of the applied font and size. */
    val metrics: TvgTextMetrics
        get() {
            checkOpen()
            val values = FloatArray(4)
            TvgBridge.textGetMetrics(handle, values).requireSuccess("text.metrics")
            return TvgTextMetrics(values[0], values[1], values[2], values[3])
        }

    /**
     * The layout metrics of [ch] and the next character in the string.
     *
     * @throws TvgException when the text has no glyph for [ch].
     */
    fun glyphMetrics(ch: String): TvgGlyphMetrics {
        checkOpen()
        val values = FloatArray(6)
        val next = TvgBridge.textGetGlyphMetrics(handle, ch, values)
            ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "No glyph metrics for '$ch'")
        return TvgGlyphMetrics(
            advance = values[0],
            bearing = values[1],
            min = TvgPoint(values[2], values[3]),
            max = TvgPoint(values[4], values[5]),
            next = next.ifEmpty { null },
        )
    }
}
