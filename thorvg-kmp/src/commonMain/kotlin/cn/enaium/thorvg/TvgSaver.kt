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

/** Saves paints and animations (GIF output in this build). */
class TvgSaver private constructor(private val handle: Long) : AutoCloseable {

    private var closed = false

    // ThorVG 1.1.4's animation saver deletes the Animation when the picture's
    // reference count drops to 1 inside its worker thread. Hold an extra
    // reference for the duration of the save so the caller's TvgAnimation
    // stays valid until sync()/close(); this mirrors the C++ ownership dance
    // the GIF saver expects.
    private val pendingReferences = mutableListOf<Long>()

    private fun checkOpen() {
        check(!closed) { "saver is closed" }
    }

    /** Saves [paint] to [path]; the format is inferred from the extension. */
    fun save(paint: TvgPaint, path: String, quality: Int = 100): TvgResult {
        checkOpen()
        return TvgBridge.saverSavePaint(handle, paint.handle, path, quality).toTvgResult()
    }

    /**
     * Saves an animated [animation] to [path] at [fps].
     *
     * ThorVG writes asynchronously. Keep the animation alive and call [sync]
     * (or [close]) before releasing it; the saver takes a temporary reference
     * on the animation's picture so the worker cannot free it underneath you.
     */
    fun saveAnimation(animation: TvgAnimation, path: String, quality: Int = 100, fps: Int = 30): TvgResult {
        checkOpen()
        val picture = TvgBridge.animationGetPicture(animation.handle)
        if (picture != 0L) TvgBridge.paintRef(picture)
        val result = TvgBridge.saverSaveAnimation(handle, animation.handle, path, quality, fps).toTvgResult()
        if (result.isSuccess) {
            if (picture != 0L) pendingReferences += picture
        } else if (picture != 0L) {
            TvgBridge.paintUnref(picture, false)
        }
        return result
    }

    /** Waits for the asynchronous save to finish. */
    fun sync(): TvgResult {
        checkOpen()
        val result = TvgBridge.saverSync(handle).toTvgResult()
        releasePendingReferences()
        return result
    }

    private fun releasePendingReferences() {
        for (picture in pendingReferences) {
            TvgBridge.paintUnref(picture, false)
        }
        pendingReferences.clear()
    }

    override fun close() {
        if (closed) return
        closed = true
        TvgBridge.saverDel(handle)
        releasePendingReferences()
    }

    companion object {
        fun create(): TvgSaver = TvgSaver(TvgBridge.saverNew().requireHandle("TvgSaver.create"))
    }
}
