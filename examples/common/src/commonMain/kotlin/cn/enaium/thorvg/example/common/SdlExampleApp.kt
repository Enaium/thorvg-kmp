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

package cn.enaium.thorvg.example.common

import cn.enaium.sdl.SDL
import cn.enaium.sdl.SDLEvent
import cn.enaium.sdl.SDLFRect
import cn.enaium.sdl.SDLInitFlags
import cn.enaium.sdl.SDLKeycode
import cn.enaium.sdl.SDLPixelFormat
import cn.enaium.sdl.SDLRenderer
import cn.enaium.sdl.SDLTexture
import cn.enaium.sdl.SDLTextureAccess
import cn.enaium.sdl.SDLWindow
import cn.enaium.sdl.SDLWindowEventType
import cn.enaium.sdl.SDLWindowFlags
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgPixelBuffer
import cn.enaium.thorvg.TvgScene
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.require
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * SDL-backed example host shared by JVM, native and wasm.
 *
 * A scene is rendered with ThorVG into a software pixel buffer, uploaded to a
 * streaming SDL texture and letterboxed into the window. Static scenes render
 * once; animated scenes redraw every frame. In a dummy (headless) video
 * session every scene is rendered once and the app quits.
 */
class SdlExampleApp(
    private val title: String,
    private val scenes: List<ExampleScene>,
) : AutoCloseable {

    private var window: SDLWindow? = null
    private var renderer: SDLRenderer? = null
    private var texture: SDLTexture? = null
    private var buffer: TvgPixelBuffer? = null
    private var canvas: TvgCanvas? = null
    private var packed: ByteArray? = null
    private var renderWidth = 0
    private var renderHeight = 0
    private var renderDensity = 1f

    private var sceneIndex = 0
    private var sceneStartedAt = 0L
    private var lastFrameAt = 0L
    private var sceneBuilt = false
    private var sceneRendered = false
    private var lastPresentSize: cn.enaium.sdl.SDLPoint? = null
    private var headless = false
    private var paused = false
    private var finished = false
    private var closed = false
    private var thorvgInitialized = false
    private var sdlInitialized = false
    private val prepared = BooleanArray(scenes.size)

    init {
        require(scenes.isNotEmpty()) { "an example needs at least one scene" }
    }

    fun open() {
        check(!closed) { "app is closed" }
        SDL.setMainReady()
        check(SDL.init(SDLInitFlags.VIDEO or SDLInitFlags.EVENTS)) {
            "SDL init failed: ${SDL.error()}"
        }
        sdlInitialized = true
        headless = SDL.getCurrentVideoDriver() == "dummy"
        // HIGH_PIXEL_DENSITY makes macOS/iOS/browsers expose the native
        // backing-pixel size; the renderer then letterboxes the scene at the
        // physical resolution instead of the logical point size.
        window = SDL.createWindow(
            title,
            WINDOW_WIDTH,
            WINDOW_HEIGHT,
            SDLWindowFlags.RESIZABLE or SDLWindowFlags.HIGH_PIXEL_DENSITY,
        )
        renderer = SDL.createRenderer(window!!)
        ThorVG.init(threads = 0).require("ThorVG.init")
        thorvgInitialized = true
        activate(0)
    }

    /** Runs one frame; returns false when the example should stop. */
    fun frame(): Boolean {
        if (closed || finished) return false
        lastFrameAt = now()
        pollEvents()
        if (finished) return false

        if (headless) {
            renderScene()
            if (sceneIndex < scenes.lastIndex) {
                activate(sceneIndex + 1)
                return true
            }
            finished = true
            println("[$title] rendered ${scenes.size} ${if (scenes.size == 1) "scene" else "scenes"}")
            return false
        }

        if (scenes.size > 1 && !paused && lastFrameAt - sceneStartedAt >= SCENE_DURATION_MS) {
            activate((sceneIndex + 1) % scenes.size)
        }
        renderScene()
        return true
    }

    private fun pollEvents() {
        while (true) {
            val event = SDL.pollEvent() ?: break
            when (event) {
                is SDLEvent.Quit -> finished = true
                is SDLEvent.Window -> {
                    if (event.type == SDLWindowEventType.CLOSE_REQUESTED) finished = true
                }
                is SDLEvent.Key -> {
                    if (!event.down || event.repeat) continue
                    when (event.keycode) {
                        SDLKeycode.ESCAPE -> finished = true
                        SDLKeycode.LEFT -> activate((sceneIndex - 1 + scenes.size) % scenes.size)
                        SDLKeycode.RIGHT -> activate((sceneIndex + 1) % scenes.size)
                        SDLKeycode.SPACE -> {
                            paused = !paused
                            println(if (paused) "auto-advance paused" else "auto-advance resumed")
                        }
                    }
                }
                else -> Unit
            }
        }
    }

    private fun activate(index: Int) {
        sceneIndex = index
        sceneStartedAt = now()
        sceneBuilt = false
        sceneRendered = false
        releaseTarget()
        val scene = scenes[index]
        window?.title = "$title - ${scene.name}"
        if (!headless) println("[$title] ${scene.name} (${scene.width}x${scene.height})")
    }

    private fun renderScene() {
        val scene = scenes[sceneIndex]
        if (ensureTarget(scene)) {
            sceneBuilt = false
            sceneRendered = false
        }
        if (!prepared[sceneIndex]) {
            scene.prepare()
            prepared[sceneIndex] = true
        }
        if (!sceneBuilt) {
            val root = TvgScene()
            root.scale(renderDensity).require()
            scene.background?.let { color ->
                TvgShape().apply {
                    appendRect(0f, 0f, scene.width.toFloat(), scene.height.toFloat()).require()
                    fillColor = color
                    root.add(this).require()
                }
            }
            scene.build(ExampleTarget { paint -> root.add(paint) })
            canvas!!.add(root).require()
            sceneBuilt = true
        }

        if (scene.animated) {
            scene.update(now() - sceneStartedAt)
        }
        var updated = false
        if (!sceneRendered || scene.animated) {
            val canvas = canvas!!
            canvas.update().require()
            canvas.draw().require()
            canvas.sync().require()
            upload()
            sceneRendered = true
            updated = true
            if (headless) {
                val hash = checksum(buffer!!.readPixels())
                println("[$title] ${scene.name} ${scene.width}x${scene.height} checksum=$hash")
            }
        }
        // A static scene only needs a present when it was rendered (or the
        // window size changed); polling events alone stays cheap.
        if (updated || lastPresentSize != renderer!!.outputSize) {
            present()
            lastPresentSize = renderer!!.outputSize
        }
    }

    /**
     * Creates or resizes the ThorVG target to match the window's backing-pixel
     * density. Returns true when the target was recreated and the scene has to
     * be rebuilt.
     */
    private fun ensureTarget(scene: ExampleScene): Boolean {
        val density = pixelDensity()
        val width = (scene.width * density).roundToInt().coerceAtLeast(scene.width)
        val height = (scene.height * density).roundToInt().coerceAtLeast(scene.height)
        val current = buffer
        if (current != null && current.width == width && current.height == height && renderDensity == density) {
            return false
        }
        releaseTarget()
        val pixels = TvgPixelBuffer(width, height)
        buffer = pixels
        val newCanvas = TvgCanvas.sw()
        canvas = newCanvas
        newCanvas.setTarget(pixels).require()
        val newTexture = renderer!!.createTexture(
            SDLPixelFormat.ARGB8888,
            SDLTextureAccess.STREAMING,
            width,
            height,
        )
        newTexture.scaleMode = cn.enaium.sdl.SDLScaleMode.LINEAR
        texture = newTexture
        packed = ByteArray(width * height * 4)
        renderWidth = width
        renderHeight = height
        renderDensity = density
        return true
    }

    /** Physical pixels per logical window point (Retina/HiDPI aware). */
    private fun pixelDensity(): Float {
        val output = renderer?.outputSize ?: return 1f
        val logical = window?.size ?: return 1f
        if (logical.x <= 0 || logical.y <= 0 || output.x <= 0 || output.y <= 0) return 1f
        val density = min(output.x.toFloat() / logical.x, output.y.toFloat() / logical.y)
        return density.coerceIn(1f, 4f)
    }

    private fun releaseTarget() {
        texture?.close()
        texture = null
        canvas?.close()
        canvas = null
        buffer?.close()
        buffer = null
        packed = null
        renderWidth = 0
        renderHeight = 0
        renderDensity = 1f
    }

    private fun upload() {
        val pixels = buffer!!.readPixels()
        val bytes = packed!!
        var offset = 0
        for (pixel in pixels) {
            bytes[offset++] = pixel.toByte()
            bytes[offset++] = (pixel ushr 8).toByte()
            bytes[offset++] = (pixel ushr 16).toByte()
            bytes[offset++] = (pixel ushr 24).toByte()
        }
        check(texture!!.update(null, bytes, renderWidth * 4)) {
            "SDL texture upload failed: ${SDL.error()}"
        }
    }

    private fun present() {
        val renderer = renderer!!
        renderer.setDrawColor(0, 0, 0)
        renderer.clear()
        val output = renderer.outputSize
        val width = if (output.x > 0) output.x.toFloat() else renderWidth.toFloat()
        val height = if (output.y > 0) output.y.toFloat() else renderHeight.toFloat()
        val textureSize = texture!!.size
        val scale = min(width / textureSize.x, height / textureSize.y)
        val dstWidth = textureSize.x * scale
        val dstHeight = textureSize.y * scale
        check(
            renderer.renderTexture(
                texture!!,
                src = null,
                dst = SDLFRect(
                    (width - dstWidth) / 2f,
                    (height - dstHeight) / 2f,
                    dstWidth,
                    dstHeight,
                ),
            ),
        ) { "SDL render failed: ${SDL.error()}" }
        renderer.present()
    }

    private fun checksum(pixels: IntArray): String {
        var hash = 17L
        val step = maxOf(1, pixels.size / 257)
        var index = 0
        while (index < pixels.size) {
            hash = hash * 31 + pixels[index]
            index += step
        }
        return hash.toULong().toString(16)
    }

    private fun now(): Long = SDL.getTicks().toLong()

    override fun close() {
        if (closed) return
        closed = true
        releaseTarget()
        scenes.forEach { scene -> runCatching { scene.close() } }
        if (thorvgInitialized) {
            ThorVG.term()
            thorvgInitialized = false
        }
        renderer?.close()
        renderer = null
        window?.close()
        window = null
        if (sdlInitialized) {
            SDL.quit()
            sdlInitialized = false
        }
    }

    private companion object {
        const val WINDOW_WIDTH = 800
        const val WINDOW_HEIGHT = 800
        const val SCENE_DURATION_MS = 5_000L
    }
}
