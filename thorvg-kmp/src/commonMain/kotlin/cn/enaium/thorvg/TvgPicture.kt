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

/** An image or vector resource paint (SVG, Lottie, PNG, JPG, WebP, GIF). */
class TvgPicture internal constructor(handle: Long) : TvgPaint(handle) {

    constructor() : this(TvgBridge.pictureNew().requireHandle("TvgPicture.create"))

    /** Loads an image from [path]; the format is inferred from the file. */
    fun load(path: String): TvgResult {
        checkOpen()
        return TvgBridge.pictureLoad(handle, path).toTvgResult()
    }

    /**
     * Loads an image from memory.
     *
     * [mimeType] is one of `svg`, `lottie`, `png`, `jpg`, `webp`, `gif` and
     * may be null to infer it from the bytes. [resourcePath] is the base path
     * used to resolve relative resources referenced by the document.
     */
    fun loadData(
        data: ByteArray,
        mimeType: String? = null,
        resourcePath: String? = null,
        copy: Boolean = true,
    ): TvgResult {
        checkOpen()
        return TvgBridge.pictureLoadData(handle, data, mimeType, resourcePath, copy).toTvgResult()
    }

    /** Loads raw 0xAARRGGBB pixels as an image. */
    fun loadRaw(
        pixels: IntArray,
        width: Int,
        height: Int,
        colorspace: TvgColorspace = TvgColorspace.ARGB8888,
        copy: Boolean = true,
    ): TvgResult {
        checkOpen()
        require(pixels.size >= width * height) { "pixels too small: ${pixels.size} < ${width * height}" }
        return TvgBridge.pictureLoadRaw(handle, pixels, width, height, colorspace.code, copy).toTvgResult()
    }

    /** The requested picture size. */
    var size: TvgPoint
        get() {
            checkOpen()
            val values = FloatArray(2)
            TvgBridge.pictureGetSize(handle, values).requireSuccess("picture.size")
            return TvgPoint(values[0], values[1])
        }
        set(value) {
            checkOpen()
            TvgBridge.pictureSetSize(handle, value.x, value.y).requireSuccess("picture.size")
        }

    /** The origin used when the picture size differs from its intrinsic size. */
    var origin: TvgPoint
        get() {
            checkOpen()
            val values = FloatArray(2)
            TvgBridge.pictureGetOrigin(handle, values).requireSuccess("picture.origin")
            return TvgPoint(values[0], values[1])
        }
        set(value) {
            checkOpen()
            TvgBridge.pictureSetOrigin(handle, value.x, value.y).requireSuccess("picture.origin")
        }

    /** Looks up a named/accessible child paint by id. */
    fun paint(id: Int): TvgPaint? {
        checkOpen()
        return wrapPaint(TvgBridge.pictureGetPaint(handle, id))
    }

    /** The image filtering method used when scaling. */
    fun setFilter(method: TvgFilterMethod): TvgResult {
        checkOpen()
        return TvgBridge.pictureSetFilter(handle, method.code).toTvgResult()
    }

    /**
     * Enables accessible mode: the picture retains the names of its SVG nodes,
     * which can be resolved through [TvgAccessor].
     */
    fun setAccessible(accessible: Boolean): TvgResult {
        checkOpen()
        return TvgBridge.pictureSetAccessible(handle, accessible).toTvgResult()
    }
}
