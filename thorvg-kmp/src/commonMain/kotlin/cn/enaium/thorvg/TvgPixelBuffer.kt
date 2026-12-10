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
 * A native ARGB buffer used as a software canvas target.
 *
 * The memory is native (off-heap) on every platform, because ThorVG retains
 * the pointer across `draw`/`sync` calls. Read it back with [readPixels]; the
 * instance must outlive the canvas using it. [close] frees the memory.
 */
class TvgPixelBuffer(val width: Int, val height: Int) : AutoCloseable {
    init {
        require(width > 0) { "width must be positive: $width" }
        require(height > 0) { "height must be positive: $height" }
    }

    val stride: Int get() = width

    /** Number of pixels (not bytes). */
    val pixelCount: Int get() = width * height

    private val pointer: Long = run {
        val bytes = width.toLong() * height.toLong() * 4L
        require(bytes <= Int.MAX_VALUE) { "pixel buffer too large: ${width}x$height" }
        val p = TvgBridge.bufferAlloc(bytes.toInt())
        if (p == 0L) throw TvgException(TvgResult.FAILED_ALLOCATION, "Unable to allocate ${width}x$height pixel buffer")
        p
    }

    private var closed = false

    /** Copies the buffer into a new array in 0xAARRGGBB order. */
    fun readPixels(): IntArray = IntArray(pixelCount).also { readPixels(it) }

    /**
     * Copies the buffer into [destination] starting at [destinationOffset].
     * The destination must have room for [pixelCount] pixels.
     */
    fun readPixels(destination: IntArray, destinationOffset: Int = 0) {
        check(!closed) { "pixel buffer is closed" }
        require(destinationOffset >= 0) { "negative destination offset" }
        require(destination.size - destinationOffset >= pixelCount) {
            "destination too small: ${destination.size} - $destinationOffset < $pixelCount"
        }
        if (destinationOffset == 0) {
            TvgBridge.bufferRead(pointer, destination, pixelCount)
        } else {
            val tmp = IntArray(pixelCount)
            TvgBridge.bufferRead(pointer, tmp, pixelCount)
            tmp.copyInto(destination, destinationOffset)
        }
    }

    /** Replaces the buffer contents from [source] (0xAARRGGBB). */
    fun writePixels(source: IntArray) {
        check(!closed) { "pixel buffer is closed" }
        require(source.size >= pixelCount) { "source too small: ${source.size} < $pixelCount" }
        TvgBridge.bufferWrite(pointer, source, pixelCount)
    }

    /** Clears the buffer to transparent black. */
    fun clear() {
        writePixels(IntArray(pixelCount))
    }

    internal fun address(): Long {
        check(!closed) { "pixel buffer is closed" }
        return pointer
    }

    override fun close() {
        if (closed) return
        closed = true
        TvgBridge.bufferFree(pointer)
    }
}
