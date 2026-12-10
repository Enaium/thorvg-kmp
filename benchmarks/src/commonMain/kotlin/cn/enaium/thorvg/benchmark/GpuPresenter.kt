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
import cn.enaium.sdl.SDLColor
import cn.enaium.sdl.SDLFlipMode
import cn.enaium.sdl.SDLGPU
import cn.enaium.sdl.SDLGPUBlitInfo
import cn.enaium.sdl.SDLGPUBlitRegion
import cn.enaium.sdl.SDLGPUDevice
import cn.enaium.sdl.SDLGPUFilter
import cn.enaium.sdl.SDLGPULoadOp
import cn.enaium.sdl.SDLGPUTexture
import cn.enaium.sdl.SDLGPUTextureCreateInfo
import cn.enaium.sdl.SDLGPUTextureFormat
import cn.enaium.sdl.SDLGPUTextureUsage
import cn.enaium.sdl.SDLWindow

/**
 * Presents the ThorVG software buffer through SDL_GPU: upload the pixels into a
 * sampled texture and blit it into the swapchain. This is the GPU-API
 * counterpart to [RendererPresenter]'s SDL_Renderer texture path.
 */
internal class GpuPresenter private constructor(
    private val window: SDLWindow,
    private val device: SDLGPUDevice,
    private val texture: SDLGPUTexture,
    private val bgra: Boolean,
    override val width: Int,
    override val height: Int,
) : BenchmarkPresenter {

    override val api: PresentApi = PresentApi.GPU
    private val bytes = ByteArray(width * height * 4)

    override fun present(pixels: IntArray) {
        if (bgra) packBgra(pixels, bytes) else packRgba(pixels, bytes)
        check(texture.upload(bytes, width * 4, 0, 0, width, height)) {
            "SDL GPU texture upload failed: ${SDL.error()}"
        }

        val command = device.beginCommandBuffer() ?: error("SDL GPU command buffer failed: ${SDL.error()}")
        try {
            val swapchain = device.acquireSwapchainTexture(command, window)
            val swapTexture = swapchain?.texture
            if (swapTexture != null) {
                check(
                    command.blit(
                        SDLGPUBlitInfo(
                            source = SDLGPUBlitRegion(
                                texture = texture,
                                width = width,
                                height = height,
                            ),
                            destination = SDLGPUBlitRegion(
                                texture = swapTexture,
                                width = swapchain.srcRect.width,
                                height = swapchain.srcRect.height,
                            ),
                            loadOp = SDLGPULoadOp.CLEAR,
                            clearColor = SDLColor(0, 0, 0, 255),
                            flipMode = SDLFlipMode.NONE,
                            filter = SDLGPUFilter.LINEAR,
                        ),
                    ),
                ) { "SDL GPU blit failed: ${SDL.error()}" }
            }
            command.end()
            check(device.submit(command)) { "SDL GPU submit failed: ${SDL.error()}" }
        } finally {
            command.close()
        }
        device.present(window)
    }

    override fun pumpEvents(): Boolean = pumpBenchmarkEvents()

    override fun close() {
        texture.close()
        device.releaseDrawable(window)
        device.close()
        window.close()
    }

    companion object {
        fun create(title: String, requestedWidth: Int, requestedHeight: Int): GpuPresenter? {
            val window = createBenchmarkWindow("$title - SDL GPU", requestedWidth, requestedHeight)
            var device: SDLGPUDevice? = null
            var claimed = false
            try {
                fitDrawable(window, requestedWidth, requestedHeight) { window.sizeInPixels }
                device = SDLGPU.createDevice()
                if (device == null) {
                    println("[gpu] SDL_GPU device unavailable: ${SDL.error()}")
                    window.close()
                    return null
                }
                if (!device.claimWindow(window)) {
                    println("[gpu] SDL_ClaimWindowForGPUDevice failed: ${SDL.error()}")
                    device.close()
                    window.close()
                    return null
                }
                claimed = true
                val format = device.getWindowFormat(window)
                if (format == null) {
                    println("[gpu] SDL_GetGPUSwapchainTextureFormat failed: ${SDL.error()}")
                    device.releaseDrawable(window)
                    device.close()
                    window.close()
                    return null
                }
                val bgra = when (format) {
                    SDLGPUTextureFormat.B8G8R8A8_UNORM -> true
                    SDLGPUTextureFormat.R8G8B8A8_UNORM -> false
                    else -> {
                        println("[gpu] unsupported swapchain format 0x${format.toString(16)}")
                        device.releaseDrawable(window)
                        device.close()
                        window.close()
                        return null
                    }
                }
                val width = window.sizeInPixels.x
                val height = window.sizeInPixels.y
                val texture = device.createTexture(
                    SDLGPUTextureCreateInfo(
                        format = format,
                        usage = SDLGPUTextureUsage.SAMPLE,
                        width = width,
                        height = height,
                    ),
                )
                if (texture == null) {
                    println("[gpu] texture creation failed: ${SDL.error()}")
                    device.releaseDrawable(window)
                    device.close()
                    window.close()
                    return null
                }
                return GpuPresenter(window, device, texture, bgra, width, height)
            } catch (t: Throwable) {
                if (device != null) {
                    if (claimed) runCatching { device.releaseDrawable(window) }
                    runCatching { device.close() }
                }
                window.close()
                throw t
            }
        }
    }
}
