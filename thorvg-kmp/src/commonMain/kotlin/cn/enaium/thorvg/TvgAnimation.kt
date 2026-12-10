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

/**
 * An animation controller over a loaded Lottie picture.
 *
 * The controller owns its picture: obtain it through [picture] and add that
 * paint to a canvas; do not release it separately.
 */
open class TvgAnimation internal constructor(handle: Long) : AutoCloseable {

    internal val handle: Long = handle
    private var closed = false

    internal fun checkOpen() {
        check(!closed) { "animation is closed" }
    }

    /** The picture controlled by this animation. */
    val picture: TvgPaint
        get() {
            checkOpen()
            return wrapPaint(TvgBridge.animationGetPicture(handle))
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "animation has no picture")
        }

    /** The current frame number. */
    var frame: Float
        get() {
            checkOpen()
            return TvgBridge.animationGetFrame(handle)
        }
        set(value) {
            checkOpen()
            TvgBridge.animationSetFrame(handle, value).requireSuccess("animation.frame")
        }

    /** The total number of frames. */
    val totalFrame: Float
        get() {
            checkOpen()
            return TvgBridge.animationGetTotalFrame(handle)
        }

    /** The animation duration in seconds. */
    val duration: Float
        get() {
            checkOpen()
            return TvgBridge.animationGetDuration(handle)
        }

    /** The playback segment as (begin, end) frames. */
    var segment: TvgPoint
        get() {
            checkOpen()
            val values = FloatArray(2)
            TvgBridge.animationGetSegment(handle, values).requireSuccess("animation.segment")
            return TvgPoint(values[0], values[1])
        }
        set(value) {
            checkOpen()
            TvgBridge.animationSetSegment(handle, value.x, value.y).requireSuccess("animation.segment")
        }

    override fun close() {
        if (closed) return
        closed = true
        TvgBridge.animationDel(handle)
    }

    companion object {
        /** Creates a generic animation controller. */
        fun create(): TvgAnimation =
            TvgAnimation(TvgBridge.animationNew().requireHandle("TvgAnimation.create"))

        /** Creates a Lottie animation controller. */
        fun lottie(): TvgLottieAnimation =
            TvgLottieAnimation(TvgBridge.lottieAnimationNew().requireHandle("TvgAnimation.lottie"))
    }
}

/** Lottie-specific animation controls. */
class TvgLottieAnimation internal constructor(handle: Long) : TvgAnimation(handle) {

    /** Whether the build was compiled with Lottie expression support. */
    val expressionsSupported: Boolean
        get() = TvgBridge.lottieExpressionsSupported()

    /** Audio volume in 0..1. */
    var volume: Float
        get() {
            checkOpen()
            return TvgBridge.lottieGetVolume(handle)
        }
        set(value) {
            checkOpen()
            TvgBridge.lottieSetVolume(handle, value).requireSuccess("lottie.volume")
        }

    /** Quality in 0..100; higher is slower and more precise. */
    fun setQuality(quality: Int): TvgResult {
        checkOpen()
        return TvgBridge.lottieSetQuality(handle, quality).toTvgResult()
    }

    /** The number of markers declared by the Lottie document. */
    val markerCount: Int
        get() {
            checkOpen()
            return TvgBridge.lottieGetMarkersCount(handle)
        }

    /** Marker `index` as (name, begin frame, end frame). */
    fun marker(index: Int): LottieMarker {
        checkOpen()
        val info = FloatArray(2)
        val name = TvgBridge.lottieGetMarkerInfo(handle, index, info)
            ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "No marker at index $index")
        return LottieMarker(name, info[0], info[1])
    }

    /** Selects a marker by name; an empty name clears it. */
    fun setMarker(name: String): TvgResult {
        checkOpen()
        return TvgBridge.lottieSetMarker(handle, name).toTvgResult()
    }

    /** Generates a slot id from a Lottie slot description. */
    fun genSlot(slot: String): Int {
        checkOpen()
        return TvgBridge.lottieGenSlot(handle, slot)
    }

    fun applySlot(id: Int): TvgResult {
        checkOpen()
        return TvgBridge.lottieApplySlot(handle, id).toTvgResult()
    }

    fun delSlot(id: Int): TvgResult {
        checkOpen()
        return TvgBridge.lottieDelSlot(handle, id).toTvgResult()
    }

    /** Tweens between [from] and [to] frames by [progress] in 0..1. */
    fun tween(from: Float, to: Float, progress: Float): TvgResult {
        checkOpen()
        return TvgBridge.lottieTween(handle, from, to, progress).toTvgResult()
    }

    fun tweenTo(to: Float): TvgResult {
        checkOpen()
        return TvgBridge.lottieTweenTo(handle, to).toTvgResult()
    }

    fun tweenGo(progress: Float): TvgResult {
        checkOpen()
        return TvgBridge.lottieTweenGo(handle, progress).toTvgResult()
    }
}

data class LottieMarker(val name: String, val begin: Float, val end: Float)
