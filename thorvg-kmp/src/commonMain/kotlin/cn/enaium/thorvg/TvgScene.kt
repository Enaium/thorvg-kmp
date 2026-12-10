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

/** An inline paint that owns a list of child paints. */
class TvgScene internal constructor(handle: Long) : TvgPaint(handle) {

    constructor() : this(TvgBridge.sceneNew().requireHandle("TvgScene.create"))

    /** Appends [paint]; ownership transfers to this scene. */
    fun add(paint: TvgPaint): TvgResult {
        checkOpen()
        return TvgBridge.sceneAdd(handle, paint.handle).toTvgResult()
    }

    /** Inserts [paint] before [at], or appends when [at] is null. */
    fun insert(paint: TvgPaint, at: TvgPaint? = null): TvgResult {
        checkOpen()
        return TvgBridge.sceneInsert(handle, paint.handle, at?.handle ?: 0L).toTvgResult()
    }

    /** Removes [paint], or clears all children when null. */
    fun remove(paint: TvgPaint? = null): TvgResult {
        checkOpen()
        return TvgBridge.sceneRemove(handle, paint?.handle ?: 0L).toTvgResult()
    }

    fun clearEffects(): TvgResult {
        checkOpen()
        return TvgBridge.sceneClearEffects(handle).toTvgResult()
    }

    fun addGaussianBlur(sigma: Double, direction: Int = 0, border: Int = 0, quality: Int = 100): TvgResult {
        checkOpen()
        return TvgBridge.sceneAddGaussianBlur(handle, sigma, direction, border, quality).toTvgResult()
    }

    fun addMotionBlur(distance: Double, angle: Double = 0.0, quality: Int = 100): TvgResult {
        checkOpen()
        return TvgBridge.sceneAddMotionBlur(handle, distance, angle, quality).toTvgResult()
    }

    fun addDropShadow(
        color: TvgColor,
        angle: Double = 0.0,
        distance: Double = 0.0,
        sigma: Double = 0.0,
        quality: Int = 100,
    ): TvgResult {
        checkOpen()
        return TvgBridge.sceneAddDropShadow(
            handle,
            color.r, color.g, color.b, color.a,
            angle, distance, sigma, quality,
        ).toTvgResult()
    }

    fun addFill(color: TvgColor): TvgResult {
        checkOpen()
        return TvgBridge.sceneAddFill(handle, color.r, color.g, color.b, color.a).toTvgResult()
    }

    fun addTint(black: TvgColor, white: TvgColor, intensity: Double): TvgResult {
        checkOpen()
        return TvgBridge.sceneAddTint(
            handle,
            black.r, black.g, black.b,
            white.r, white.g, white.b,
            intensity,
        ).toTvgResult()
    }

    fun addTritone(
        shadow: TvgColor,
        midtone: TvgColor,
        highlight: TvgColor,
        blend: Int = 0,
    ): TvgResult {
        checkOpen()
        return TvgBridge.sceneAddTritone(
            handle,
            shadow.r, shadow.g, shadow.b,
            midtone.r, midtone.g, midtone.b,
            highlight.r, highlight.g, highlight.b,
            blend,
        ).toTvgResult()
    }
}
