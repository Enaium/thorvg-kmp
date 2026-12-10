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
 * A ThorVG canvas.
 *
 * This build ships the CPU (software) engine:
 * ```
 * ThorVG.use {
 *     TvgCanvas.sw().use { canvas ->
 *         TvgPixelBuffer(width, height).use { pixels ->
 *             canvas.setTarget(pixels).require()
 *             canvas.add(shape).require()
 *             canvas.update().require()
 *             canvas.draw().require()
 *             canvas.sync().require()
 *             val argb = pixels.readPixels()
 *         }
 *     }
 * }
 * ```
 * The canvas owns every paint added to it; destroying the canvas releases
 * them.
 */
class TvgCanvas private constructor(val handle: Long) : AutoCloseable {

    private var closed = false

    private fun checkOpen() {
        check(!closed) { "canvas is closed" }
    }

    /**
     * Points the software canvas at a native pixel buffer.
     *
     * The buffer must outlive the canvas target (until the canvas is closed or
     * a new target is set). [colorspace] controls channel order; the default
     * matches Android bitmaps and [TvgPixelBuffer.readPixels].
     */
    fun setTarget(
        buffer: TvgPixelBuffer,
        colorspace: TvgColorspace = TvgColorspace.ARGB8888,
    ): TvgResult {
        checkOpen()
        return TvgBridge.swCanvasSetTarget(
            handle,
            buffer.address(),
            buffer.stride,
            buffer.width,
            buffer.height,
            colorspace.code,
        ).toTvgResult()
    }

    /** Adds a paint on top of the existing root scene contents. */
    fun add(paint: TvgPaint): TvgResult {
        checkOpen()
        return TvgBridge.canvasAdd(handle, paint.handle).toTvgResult()
    }

    /** Inserts [paint] before [at], or appends when [at] is null. */
    fun insert(paint: TvgPaint, at: TvgPaint? = null): TvgResult {
        checkOpen()
        return TvgBridge.canvasInsert(handle, paint.handle, at?.handle ?: 0L).toTvgResult()
    }

    /** Removes [paint], or clears the root scene when null. */
    fun remove(paint: TvgPaint? = null): TvgResult {
        checkOpen()
        return TvgBridge.canvasRemove(handle, paint?.handle ?: 0L).toTvgResult()
    }

    fun update(): TvgResult {
        checkOpen()
        return TvgBridge.canvasUpdate(handle).toTvgResult()
    }

    /** Renders the scene. Call [sync] afterwards when worker threads are enabled. */
    fun draw(clear: Boolean = true): TvgResult {
        checkOpen()
        return TvgBridge.canvasDraw(handle, clear).toTvgResult()
    }

    /** Waits for all asynchronous rendering work to finish. */
    fun sync(): TvgResult {
        checkOpen()
        return TvgBridge.canvasSync(handle).toTvgResult()
    }

    /** The dirty regions produced by the last [draw], before [sync]. */
    fun dirtyRegions(): List<TvgRegion> {
        checkOpen()
        val count = TvgBridge.canvasDirtyRegionsCount(handle)
        if (count <= 0) return emptyList()
        val values = IntArray(count * 4)
        TvgBridge.canvasDirtyRegions(handle, values).requireSuccess("canvas.dirtyRegions")
        return List(count) {
            val base = it * 4
            TvgRegion(values[base], values[base + 1], values[base + 2], values[base + 3])
        }
    }

    /** Restricts rendering to a rectangle. Only allowed after [sync]. */
    fun setViewport(x: Int, y: Int, width: Int, height: Int): TvgResult {
        checkOpen()
        return TvgBridge.canvasSetViewport(handle, x, y, width, height).toTvgResult()
    }

    override fun close() {
        if (closed) return
        closed = true
        TvgBridge.canvasDestroy(handle)
    }

    companion object {
        /** Creates a CPU (software) canvas. */
        fun sw(option: TvgEngineOption = TvgEngineOption.DEFAULT): TvgCanvas =
            TvgCanvas(TvgBridge.swCanvasCreate(option.value).requireHandle("TvgCanvas.sw"))
    }
}
