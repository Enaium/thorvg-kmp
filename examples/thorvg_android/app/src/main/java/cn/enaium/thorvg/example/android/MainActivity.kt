/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG example src/Shapes.cpp.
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

package cn.enaium.thorvg.example.android

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import cn.enaium.thorvg.TvgCanvas
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPixelBuffer
import cn.enaium.thorvg.TvgShape
import cn.enaium.thorvg.ThorVG
import cn.enaium.thorvg.require
import java.util.concurrent.Executors

/**
 * Renders the official ThorVG Shapes demo on Android through the KMP
 * bindings: ThorVG draws into a native ARGB buffer and the result becomes a
 * Bitmap in an ImageView.
 */
class MainActivity : Activity() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val size = 800
        val image = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.BLACK)
        }
        val caption = TextView(this).apply {
            text = "thorvg-kmp · official Shapes example"
            setTextColor(Color.LTGRAY)
            textSize = 14f
            setPadding(24, 24, 24, 24)
        }
        setContentView(
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.BLACK)
                addView(image, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
                addView(caption)
            },
        )

        executor.execute {
            val pixels = render(size)
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
            runOnUiThread { image.setImageBitmap(bitmap) }
        }
    }

    private fun render(size: Int): IntArray {
        return ThorVG.use(threads = 2) {
            TvgPixelBuffer(size, size).use { buffer ->
                TvgCanvas.sw().use { canvas ->
                    canvas.setTarget(buffer).require()

                    TvgShape().apply {
                        appendRect(0f, 0f, size.toFloat(), size.toFloat()).require()
                        fillColor = TvgColor.BLACK
                        canvas.add(this).require()
                    }

                    // Composite shape: rounded rectangle + two circles.
                    TvgShape().apply {
                        appendRect(0f, 0f, 300f, 300f, 50f, 50f).require()
                        appendCircle(400f, 150f, 150f, 150f).require()
                        appendCircle(600f, 150f, 150f, 100f).require()
                        fillColor = TvgColor(255, 255, 0)
                        canvas.add(this).require()
                    }
                    TvgShape().apply {
                        appendRect(0f, 450f, 300f, 300f, 50f, 50f).require()
                        fillColor = TvgColor(0, 255, 0)
                        canvas.add(this).require()
                    }
                    TvgShape().apply {
                        appendCircle(400f, 600f, 150f, 150f).require()
                        fillColor = TvgColor(255, 255, 0)
                        canvas.add(this).require()
                    }
                    TvgShape().apply {
                        appendCircle(600f, 600f, 150f, 100f).require()
                        fillColor = TvgColor(0, 255, 255)
                        canvas.add(this).require()
                    }

                    canvas.update().require()
                    canvas.draw().require()
                    canvas.sync().require()
                }
                buffer.readPixels()
            }
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
