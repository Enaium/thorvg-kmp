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

import cn.enaium.sdl.SDL
import cn.enaium.sdl.SDLEvent
import cn.enaium.sdl.SDLKeycode
import cn.enaium.sdl.SDLPoint
import cn.enaium.sdl.SDLWindow
import cn.enaium.sdl.SDLWindowEventType
import cn.enaium.sdl.SDLWindowFlags
import kotlin.math.roundToInt

internal interface BenchmarkPresenter : AutoCloseable {
    val api: PresentApi
    val width: Int
    val height: Int
    fun present(pixels: IntArray)
    fun pumpEvents(): Boolean
}

internal fun createPresenter(
    api: PresentApi,
    title: String,
    requestedWidth: Int,
    requestedHeight: Int,
): BenchmarkPresenter? = when (api) {
    PresentApi.RENDERER -> RendererPresenter(title, requestedWidth, requestedHeight)
    PresentApi.GPU -> GpuPresenter.create(title, requestedWidth, requestedHeight)
}

internal fun createBenchmarkWindow(title: String, width: Int, height: Int): SDLWindow =
    SDL.createWindow(
        title,
        width,
        height,
        SDLWindowFlags.RESIZABLE or SDLWindowFlags.HIGH_PIXEL_DENSITY,
    )

/**
 * Adjusts the logical window size until its drawable size is the requested
 * benchmark resolution. HiDPI windows expose 2x/1.25x backing pixels, and the
 * workload must render at the resolution recorded in the result metadata.
 */
internal fun fitDrawable(
    window: SDLWindow,
    targetWidth: Int,
    targetHeight: Int,
    drawable: () -> SDLPoint,
): SDLPoint {
    repeat(8) {
        val current = drawable()
        if (current.x == targetWidth && current.y == targetHeight) return current
        val logical = window.size
        if (logical.x <= 0 || logical.y <= 0 || current.x <= 0 || current.y <= 0) return current
        val scaleX = current.x.toFloat() / logical.x
        val scaleY = current.y.toFloat() / logical.y
        if (scaleX <= 0f || scaleY <= 0f) return current
        val newWidth = (targetWidth / scaleX).roundToInt()
        val newHeight = (targetHeight / scaleY).roundToInt()
        if (newWidth <= 0 || newHeight <= 0 || (newWidth == logical.x && newHeight == logical.y)) {
            return current
        }
        window.size = SDLPoint(newWidth, newHeight)
        SDL.pumpEvents()
        SDL.delay(16)
    }
    return drawable()
}

internal fun pumpBenchmarkEvents(): Boolean {
    while (true) {
        val event = SDL.pollEvent() ?: break
        when (event) {
            is SDLEvent.Quit -> return false
            is SDLEvent.Window ->
                if (event.type == SDLWindowEventType.CLOSE_REQUESTED) return false
            is SDLEvent.Key ->
                if (event.down && event.keycode == SDLKeycode.ESCAPE) return false
            else -> Unit
        }
    }
    return true
}
