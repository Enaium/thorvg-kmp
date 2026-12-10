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

import cn.enaium.thorvg.TvgColor
import cn.enaium.thorvg.TvgPaint
import cn.enaium.thorvg.TvgResult

/**
 * One demo scene shown in an SDL window.
 *
 * The host prepares the scene once, builds its paints on activation, and
 * redraws animated scenes every frame. Scenes own their animations and release
 * them through [close].
 */
interface ExampleScene : AutoCloseable {

    val name: String
    val width: Int
    val height: Int

    /** Background painted behind the scene; null leaves it transparent. */
    val background: TvgColor?
        get() = TvgColor.BLACK

    /** Whether the host should update and redraw the scene every frame. */
    val animated: Boolean
        get() = false

    /** Loads assets and prepares persistent state after ThorVG initialization. */
    fun prepare() {}

    /** Adds all paints to [target]; called once per activation. */
    fun build(target: ExampleTarget)

    /** Advances an animated scene to [elapsedMs]. */
    fun update(elapsedMs: Long) {}

    override fun close() {}
}

/**
 * Receives the paints of a scene. The host forwards them to a root scene that
 * is scaled for the window's backing-pixel density.
 */
fun interface ExampleTarget {
    fun add(paint: TvgPaint): TvgResult
}

/** A scene whose drawing code is a lambda. */
class DrawingScene(
    override val name: String,
    override val width: Int,
    override val height: Int,
    override val background: TvgColor? = TvgColor.BLACK,
    override val animated: Boolean = false,
    private val prepareBlock: () -> Unit = {},
    private val drawBlock: (ExampleTarget) -> Unit,
) : ExampleScene {

    override fun prepare() = prepareBlock()

    override fun build(target: ExampleTarget) = drawBlock(target)
}
