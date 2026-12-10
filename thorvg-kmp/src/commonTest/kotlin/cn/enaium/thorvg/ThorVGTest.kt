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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ThorVGTest {

    @Test
    fun versionIsPinnedToTheBundledRelease() {
        assertEquals("1.1.4", ThorVG.version())
    }

    @Test
    fun initAndTermAreReferenceCounted() {
        assertEquals(TvgResult.SUCCESS, ThorVG.init())
        assertEquals(TvgResult.SUCCESS, ThorVG.init())
        assertEquals(TvgResult.SUCCESS, ThorVG.term())
        assertEquals(TvgResult.SUCCESS, ThorVG.term())
    }

    @Test
    fun drawsAnOpaqueRectangle() {
        ThorVG.use {
            TvgPixelBuffer(32, 32).use { buffer ->
                TvgCanvas.sw().use { canvas ->
                    canvas.setTarget(buffer).require()
                    val shape = TvgShape()
                    shape.appendRect(0f, 0f, 32f, 32f, 0f, 0f).require()
                    shape.fillColor = TvgColor(255, 0, 0)
                    canvas.add(shape).require()
                    canvas.update().require()
                    canvas.draw().require()
                    canvas.sync().require()
                }
                val pixels = buffer.readPixels()
                assertEquals(0xFFFF0000.toInt(), pixels[0])
                assertEquals(0xFFFF0000.toInt(), pixels[32 * 16 + 16])
            }
        }
    }

    @Test
    fun rendersSvgFromMemory() {
        val svg = """
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16">
              <rect width="16" height="16" fill="#00ff00"/>
            </svg>
        """.trimIndent().encodeToByteArray()

        ThorVG.use {
            TvgPixelBuffer(16, 16).use { buffer ->
                TvgCanvas.sw().use { canvas ->
                    canvas.setTarget(buffer, TvgColorspace.ARGB8888).require()
                    val picture = TvgPicture()
                    picture.loadData(svg, "svg").require()
                    canvas.add(picture).require()
                    canvas.update().require()
                    canvas.draw().require()
                    canvas.sync().require()
                }
                assertEquals(0xFF00FF00.toInt(), buffer.readPixels()[8 * 16 + 8])
            }
        }
    }

    @Test
    fun shapePathAndPropertiesRoundTrip() {
        TvgShape().use { shape ->
            shape.appendPath(
                TvgPath(
                    byteArrayOf(TvgPathCommand.MOVE_TO, TvgPathCommand.LINE_TO, TvgPathCommand.LINE_TO, TvgPathCommand.CLOSE),
                    floatArrayOf(0f, 0f, 10f, 0f, 5f, 8f),
                ),
            ).require()

            shape.strokeWidth = 3f
            shape.strokeColor = TvgColor(10, 20, 30, 40)
            shape.strokeCap = TvgStrokeCap.ROUND
            shape.strokeJoin = TvgStrokeJoin.BEVEL
            shape.fillRule = TvgFillRule.EVEN_ODD
            shape.opacity = 128

            assertEquals(3f, shape.strokeWidth)
            assertEquals(TvgColor(10, 20, 30, 40), shape.strokeColor)
            assertEquals(TvgStrokeCap.ROUND, shape.strokeCap)
            assertEquals(TvgStrokeJoin.BEVEL, shape.strokeJoin)
            assertEquals(TvgFillRule.EVEN_ODD, shape.fillRule)
            assertEquals(128, shape.opacity)

            val path = assertNotNull(shape.path)
            assertEquals(4, path.commands.size)
            assertEquals(6, path.points.size)
        }
    }

    @Test
    fun gradientTransfersOwnershipToShape() {
        ThorVG.use {
            val shape = TvgShape()
            val gradient = TvgGradient.Linear(0f, 0f, 16f, 0f)
            gradient.colorStops = listOf(
                TvgColorStop(0f, TvgColor(255, 0, 0)),
                TvgColorStop(1f, TvgColor(0, 0, 255)),
            )
            assertEquals(2, gradient.colorStops.size)
            shape.gradient = gradient

            TvgPixelBuffer(16, 16).use { buffer ->
                TvgCanvas.sw().use { canvas ->
                    canvas.setTarget(buffer).require()
                    shape.appendRect(0f, 0f, 16f, 16f).require()
                    canvas.add(shape).require()
                    canvas.update().require()
                    canvas.draw().require()
                    canvas.sync().require()
                }
                val left = buffer.readPixels()[8 * 16 + 1]
                val right = buffer.readPixels()[8 * 16 + 14]
                assertTrue(left != right, "gradient should vary across the shape: $left / $right")
            }
        }
    }

    @Test
    fun gradientsExposeGeometryAndDuplicate() {
        TvgGradient.Radial(TvgPoint(8f, 8f), 4f).use { radial ->
            assertEquals(TvgType.RADIAL_GRADIENT, radial.type)
            radial.center = TvgPoint(10f, 12f)
            radial.radius = 6f
            assertEquals(TvgPoint(10f, 12f), radial.center)
            assertEquals(6f, radial.radius)

            radial.duplicate().use { copy ->
                copy.spread = TvgSpread.REFLECT
                assertEquals(TvgSpread.REFLECT, copy.spread)
                assertEquals(TvgType.RADIAL_GRADIENT, copy.type)
            }
        }
    }

    @Test
    fun animationControlsLottiePlayback() {
        val json = """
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
        """.trimIndent().encodeToByteArray()

        ThorVG.use {
            TvgAnimation.lottie().use { animation ->
                (animation.picture as TvgPicture).loadData(json, "lottie").require()
                assertTrue(animation.totalFrame > 0f)
                assertEquals(60f, animation.totalFrame, 0.1f)

                animation.frame = 30f
                assertEquals(30f, animation.frame, 0.01f)

                animation.segment = TvgPoint(0f, 60f)
                assertEquals(0f, animation.segment.x, 0.01f)
                assertEquals(60f, animation.segment.y, 0.01f)

                animation.setQuality(60).require()
                animation.volume = 0.25f
                assertEquals(0.25f, animation.volume, 0.01f)
            }
        }
    }

    @Test
    fun paintAuxiliaryStateAndViewport() {
        ThorVG.use {
            TvgShape().use { shape ->
                shape.data = 0x1234L
                assertEquals(0x1234L, shape.data)
                shape.setTrimPath(0.1f, 0.9f, true).require()
                shape.setStrokeDash(floatArrayOf(4f, 2f), 1f).require()
                assertEquals(1f, shape.strokeDashOffset, 0.01f)
                assertNotNull(shape.strokeDash)
                shape.id = 42
                assertEquals(42, shape.id)
            }

            TvgPixelBuffer(16, 16).use { pixels ->
                TvgCanvas.sw().use { canvas ->
                    canvas.setTarget(pixels).require()
                    canvas.setViewport(0, 0, 8, 8).require()
                    val shape = TvgShape()
                    shape.appendRect(0f, 0f, 16f, 16f).require()
                    shape.fillColor = TvgColor(0, 0, 255)
                    canvas.add(shape).require()
                    canvas.update().require()
                    canvas.draw().require()
                    canvas.sync().require()
                }
                val colors = pixels.readPixels()
                assertEquals(0xFF0000FF.toInt(), colors[0])
                assertEquals(0, colors[15 * 16])
            }
        }
    }

}
