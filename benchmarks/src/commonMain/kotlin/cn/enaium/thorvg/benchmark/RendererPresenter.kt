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
import cn.enaium.sdl.SDLPixelFormat
import cn.enaium.sdl.SDLRenderer
import cn.enaium.sdl.SDLTexture
import cn.enaium.sdl.SDLTextureAccess
import cn.enaium.sdl.SDLWindow

internal class RendererPresenter(
    title: String,
    requestedWidth: Int,
    requestedHeight: Int,
) : BenchmarkPresenter {

    override val api: PresentApi = PresentApi.RENDERER
    private val window: SDLWindow
    private val renderer: SDLRenderer
    private val texture: SDLTexture
    override val width: Int
    override val height: Int
    private val bytes: ByteArray

    init {
        window = createBenchmarkWindow("$title - ${api.title}", requestedWidth, requestedHeight)
        renderer = SDL.createRenderer(window)
        val drawable = fitDrawable(window, requestedWidth, requestedHeight) { renderer.outputSize }
        width = drawable.x
        height = drawable.y
        texture = renderer.createTexture(
            SDLPixelFormat.ARGB8888,
            SDLTextureAccess.STREAMING,
            width,
            height,
        )
        texture.scaleMode = cn.enaium.sdl.SDLScaleMode.LINEAR
        bytes = ByteArray(width * height * 4)
    }

    override fun present(pixels: IntArray) {
        packBgra(pixels, bytes)
        check(texture.update(null, bytes, width * 4)) { "SDL texture upload failed: ${SDL.error()}" }
        renderer.setDrawColor(0, 0, 0)
        renderer.clear()
        val output = renderer.outputSize
        check(renderer.renderTexture(texture, null, null)) {
            "SDL renderer present failed: ${SDL.error()} (output=${output.x}x${output.y})"
        }
        renderer.present()
    }

    override fun pumpEvents(): Boolean = pumpBenchmarkEvents()

    override fun close() {
        texture.close()
        renderer.close()
        window.close()
    }
}
