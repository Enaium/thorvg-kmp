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

import cn.enaium.thorvg.TvgAccessor
import cn.enaium.thorvg.TvgAnimation
import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgColorStop
import cn.enaium.thorvg.TvgGradient
import cn.enaium.thorvg.TvgPixelBuffer
import cn.enaium.thorvg.TvgSaver
import cn.enaium.thorvg.TvgScene
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.TvgText
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.require

/**
 * Kotlin/Wasm smoke example: renders the official Shapes content and an
 * SVG loaded from memory, then prints a checksum. Run through
 * `:examples:thorvg_wasm:runWasm`, which preloads the Emscripten module.
 */
fun main() {
    val width = 256
    val height = 256

    check(ThorVG.version() == "1.1.4") { "unexpected ThorVG version: ${ThorVG.version()}" }
    TvgPixelBuffer(2, 2).use { buffer ->
        buffer.writePixels(IntArray(4) { 0x11223344 })
        check(buffer.readPixels()[3] == 0x11223344) { "wasm pixel buffer roundtrip failed" }
    }
    println("[wasm] ThorVG version=${ThorVG.version()}")

    ThorVG.use(threads = 0) {
        TvgPixelBuffer(width, height).use { pixels ->
            TvgCanvas.sw().use { canvas ->
                canvas.setTarget(pixels).require()

                val background = TvgShape().apply {
                    appendRect(0f, 0f, width.toFloat(), height.toFloat()).require()
                    fillColor = TvgColor(20, 20, 30)
                }
                canvas.add(background).require()

                val shape = TvgShape().apply {
                    appendRect(24f, 24f, 208f, 96f, 20f, 20f).require()
                    gradient = TvgGradient.Linear(24f, 24f, 232f, 120f).apply {
                        colorStops = listOf(
                            TvgColorStop(0f, TvgColor(255, 92, 138)),
                            TvgColorStop(1f, TvgColor(64, 224, 208)),
                        )
                    }
                }
                canvas.add(shape).require()

                val svg = """
                    <svg xmlns="http://www.w3.org/2000/svg" width="256" height="256" viewBox="0 0 256 256">
                      <circle id="dot" cx="128" cy="180" r="54" fill="#ffd166"/>
                    </svg>
                """.trimIndent().encodeToByteArray()
                val picture = TvgPicture()
                picture.setAccessible(true).require()
                picture.loadData(svg, "svg").require()
                picture.size = TvgPoint(256f, 256f)
                val dotId = TvgAccessor.generateId("dot")
                TvgAccessor.create().use { accessor ->
                    accessor.visit(picture) { paint ->
                        if (paint.id == dotId) {
                            println("[wasm] accessible node: ${accessor.name(paint.id)}")
                            (paint as? TvgShape)?.fillColor = TvgColor(255, 92, 138)
                        }
                        true
                    }.require()
                }
                canvas.add(picture).require()

                val text = TvgText().apply {
                    setFont("PublicSans").require()
                    setSize(28f).require()
                    text = "ThorVG wasm"
                    setAlign(0.5f, 0f).require()
                    setColor(TvgColor(255, 255, 255)).require()
                    transform = cn.enaium.thorvg.TvgMatrix.translation(128f, 16f)
                }
                println("[wasm] text metrics=${text.metrics} lines=${text.lineCount} length=${text.length}")
                println("[wasm] glyph 'T'=${text.glyphMetrics("T")}")
                canvas.add(text).require()

                // Exercise shape introspection, clipping, masks, scenes and effects.
                val decorated = TvgShape().apply {
                    appendCircle(64f, 220f, 24f).require()
                    strokeWidth = 4f
                    strokeColor = TvgColor(255, 255, 255)
                    setStrokeDash(floatArrayOf(6f, 4f), 1f).require()
                    clip = TvgShape().apply { appendRect(36f, 196f, 56f, 48f).require() }
                }
                println("[wasm] decorated path=${decorated.path?.commands?.size} dash=${decorated.strokeDash?.size}")
                canvas.add(decorated).require()

                val masked = TvgShape().apply {
                    appendRect(180f, 196f, 48f, 48f).require()
                    fillColor = TvgColor(64, 224, 208)
                    setMask(
                        TvgShape().apply { appendCircle(204f, 220f, 20f).require() },
                        cn.enaium.thorvg.TvgMaskMethod.ALPHA,
                    ).require()
                }
                canvas.add(masked).require()

                val scene = TvgScene().apply {
                    add(TvgShape().apply {
                        appendRect(0f, 0f, 64f, 32f).require()
                        fillColor = TvgColor(255, 0, 0)
                    }).require()
                    addGaussianBlur(sigma = 2.0, quality = 50).require()
                    addFill(TvgColor(0, 0, 255, 80)).require()
                    addTint(TvgColor.BLACK, TvgColor(0, 255, 0), 50.0).require()
                    addTritone(TvgColor(0, 255, 0), TvgColor(199, 110, 36), TvgColor.WHITE, 0).require()
                }
                canvas.add(scene).require()

                val fromFile = TvgPicture()
                fromFile.load("/test.svg").require()
                fromFile.size = TvgPoint(64f, 64f)
                fromFile.translate(180f, 170f).require()
                canvas.add(fromFile).require()

                val raw = TvgPicture()
                raw.loadRaw(IntArray(4 * 4) { TvgColor(255, 128, 0).toArgb() }, 4, 4).require()
                raw.size = TvgPoint(32f, 32f)
                raw.translate(100f, 200f).require()
                raw.setFilter(cn.enaium.thorvg.TvgFilterMethod.NEAREST).require()
                canvas.add(raw).require()

                canvas.update().require()
                canvas.draw().require()
                val dirty = canvas.dirtyRegions()
                canvas.sync().require()
                println("[wasm] dirty regions=${dirty.size}")
            }

            // Lottie playback and the GIF saver, writing into Emscripten's
            // virtual filesystem (the Node runner reads /test.gif afterwards).
            TvgAnimation.lottie().use { animation ->
                (animation.picture as TvgPicture).loadData(LOTTIE.encodeToByteArray(), "lottie").require()
                animation.setQuality(60)
                animation.volume = 0.5f
                animation.segment = TvgPoint(0f, animation.totalFrame)
                animation.frame = animation.totalFrame / 2f
                TvgSaver.create().use { saver ->
                    saver.saveAnimation(animation, "/test.gif", quality = 100, fps = 30).require()
                    saver.sync().require()
                }
            }

            val colors = pixels.readPixels()
            var hash = 17L
            var index = 0
            while (index < colors.size) {
                hash = hash * 31 + colors[index]
                index += maxOf(1, colors.size / 97)
            }
            println("[wasm] size=${width}x$height pixel=${colors[0].toUInt().toString(16)} checksum=${hash.toULong().toString(16)}")
            check(colors.any { (it ushr 24) != 0 }) { "the rendered image is fully transparent" }
        }
    }
}

private val LOTTIE = """
    {
      "v": "5.7.4", "fr": 30, "ip": 0, "op": 60, "w": 100, "h": 100,
      "nm": "test", "ddd": 0, "assets": [],
      "layers": [
        {
          "ddd": 0, "ind": 1, "ty": 4, "nm": "box", "sr": 1,
          "ks": {
            "o": {"a": 0, "k": 100},
            "r": {"a": 0, "k": 0},
            "p": {"a": 0, "k": [50, 50, 0]},
            "a": {"a": 0, "k": [0, 0, 0]},
            "s": {"a": 0, "k": [100, 100, 100]}
          },
          "shapes": [
            {"ty": "rc", "d": 1, "s": {"a": 0, "k": [60, 60]}, "p": {"a": 0, "k": [0, 0]} },
            {"ty": "fl", "c": {"a": 0, "k": [1, 0.4, 0.2, 1]}, "o": {"a": 0, "k": 100}, "r": 1},
            {"ty": "tr", "p": {"a": 0, "k": [0, 0]}, "a": {"a": 0, "k": [0, 0]},
             "s": {"a": 0, "k": [100, 100]}, "r": {"a": 0, "k": 0}, "o": {"a": 0, "k": 100}}
          ],
          "ip": 0, "op": 60, "st": 0, "bm": 0
        }
      ]
    }
""".trimIndent()
