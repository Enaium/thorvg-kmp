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

/** ThorVG ARGB ints -> little-endian BGRA bytes used by SDL_PIXELFORMAT_ARGB8888. */
internal fun packBgra(pixels: IntArray, output: ByteArray) {
    var offset = 0
    for (pixel in pixels) {
        output[offset++] = pixel.toByte()
        output[offset++] = (pixel ushr 8).toByte()
        output[offset++] = (pixel ushr 16).toByte()
        output[offset++] = (pixel ushr 24).toByte()
    }
}

/** ThorVG ARGB ints -> RGBA bytes (GPU R8G8B8A8). */
internal fun packRgba(pixels: IntArray, output: ByteArray) {
    var offset = 0
    for (pixel in pixels) {
        output[offset++] = (pixel ushr 16).toByte()
        output[offset++] = (pixel ushr 8).toByte()
        output[offset++] = pixel.toByte()
        output[offset++] = (pixel ushr 24).toByte()
    }
}
