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
 * Iterates a paint's descendants and resolves accessible node names.
 *
 * ```kotlin
 * TvgAccessor.create().use { accessor ->
 *     accessor.visit(picture) { paint ->
 *         if (paint.id == TvgAccessor.generateId("rect1")) { ... }
 *         true
 *     }
 * }
 * ```
 */
class TvgAccessor private constructor(private val handle: Long) : AutoCloseable {

    private var closed = false

    private fun checkOpen() {
        check(!closed) { "accessor is closed" }
    }

    /**
     * Visits every descendant of [paint] depth-first. Returning false from
     * [callback] stops the traversal.
     */
    fun visit(paint: TvgPaint, callback: (TvgPaint) -> Boolean): TvgResult {
        checkOpen()
        val result = TvgBridge.accessorSet(handle, paint.handle) { childHandle ->
            callback(wrapPaint(childHandle) ?: return@accessorSet true)
        }
        return result.toTvgResult()
    }

    /**
     * Resolves the original SVG node name for [id]. Only valid from inside a
     * [visit] callback on a picture created with `setAccessible(true)`.
     */
    fun name(id: Int): String? {
        checkOpen()
        return TvgBridge.accessorGetName(handle, id)
    }

    override fun close() {
        if (closed) return
        closed = true
        TvgBridge.accessorDel(handle)
    }

    companion object {
        fun create(): TvgAccessor =
            TvgAccessor(TvgBridge.accessorNew().requireHandle("TvgAccessor.create"))

        /** Generates the stable id ThorVG associates with [name]. */
        fun generateId(name: String): Int = TvgBridge.accessorGenerateId(name)
    }
}
