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
 * Process-wide ThorVG engine.
 *
 * ThorVG initialization is reference-counted; every successful [init] must be
 * paired with a [term]. A thread count of 0 disables the worker pool and
 * renders synchronously.
 */
object ThorVG {

    /** Initializes the engine with [threads] worker threads. */
    fun init(threads: Int = 0): TvgResult =
        TvgBridge.engineInit(threads.coerceAtLeast(0)).toTvgResult()

    /** Terminates the engine, releasing its worker threads. */
    fun term(): TvgResult = TvgBridge.engineTerm().toTvgResult()

    /**
     * Returns the ThorVG version string, e.g. `1.1.4`.
     */
    fun version(): String = TvgBridge.engineVersion()

    /** Runs [block] between an [init]/[term] pair. */
    fun <T> use(threads: Int = 0, block: () -> T): T {
        init(threads).require("ThorVG.init")
        try {
            return block()
        } finally {
            term()
        }
    }

    /**
     * Registers a font file for [TvgText.font].
     *
     * [path] is also the name the font is registered under.
     */
    fun loadFont(path: String): TvgResult = TvgBridge.fontLoad(path).toTvgResult()

    /** Registers font data under [name], for [TvgText.font]. */
    fun loadFontData(
        name: String,
        data: ByteArray,
        mimeType: String? = null,
        copy: Boolean = true,
    ): TvgResult = TvgBridge.fontLoadData(name, data, mimeType, copy).toTvgResult()

    /** Unregisters a font previously loaded from [path]. */
    fun unloadFont(path: String): TvgResult = TvgBridge.fontUnload(path).toTvgResult()
}
