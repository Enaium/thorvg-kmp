/*
 * Copyright (c) 2026 Enaium
 *
 * Ported from the official ThorVG example src/Animation.cpp.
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

package cn.enaium.thorvg.example.lottie

import cn.enaium.thorvg.TvgAnimation
import cn.enaium.thorvg.example.common.ExampleTarget
import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPicture
import cn.enaium.thorvg.TvgPoint
import cn.enaium.thorvg.example.common.ExampleScene
import cn.enaium.thorvg.example.common.runSdlExample
import cn.enaium.thorvg.require

/** Official ThorVG Lottie animation demo, played in an SDL window. */
object LottieExample {

    fun scenes(): List<ExampleScene> = listOf(LottieScene())

    fun run() = runSdlExample("ThorVG Lottie", scenes())
}

private class LottieScene : ExampleScene {

    override val name: String = "Animation"
    override val width: Int = 800
    override val height: Int = 800
    override val background: TvgColor = TvgColor(50, 50, 50)
    override val animated: Boolean = true

    private var animation: TvgAnimation? = null
    private var picture: TvgPicture? = null

    override fun prepare() {
        if (animation != null) return
        val loaded = TvgAnimation.lottie()
        val drawing = loaded.picture as TvgPicture
        drawing.origin = TvgPoint(0.5f, 0.5f)
        drawing.load("thorvg/test/resources/test.lot").require()
        val intrinsic = drawing.size
        val scale = if (intrinsic.x > intrinsic.y) {
            width / intrinsic.x
        } else {
            height / intrinsic.y
        }
        drawing.scale(scale).require()
        drawing.translate(width / 2f, height / 2f).require()
        println("[Animation] total frames=${loaded.totalFrame}, duration=${loaded.duration}s")
        animation = loaded
        picture = drawing
    }

    override fun build(target: ExampleTarget) {
        target.add(picture!!).require()
    }

    override fun update(elapsedMs: Long) {
        val loaded = animation ?: return
        val total = loaded.totalFrame
        if (total <= 0f) return
        val duration = loaded.duration.takeIf { it > 0f } ?: (total / 30f)
        loaded.frame = (elapsedMs / 1000f / duration * total) % total
    }

    override fun close() {
        animation?.close()
        animation = null
        picture = null
    }
}
