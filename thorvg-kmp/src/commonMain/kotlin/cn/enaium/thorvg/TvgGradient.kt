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
 * A gradient fill.
 *
 * ThorVG takes ownership of a gradient when it is assigned to a shape or
 * text; after assignment the gradient must not be assigned elsewhere and
 * [close] becomes a no-op. Use [duplicate] to obtain another independent
 * gradient.
 */
sealed class TvgGradient protected constructor(internal var handle: Long) : AutoCloseable {

    internal var owned = false
    internal var freed = false

    internal fun checkOpen() {
        check(!freed) { "gradient is already released" }
    }

    internal fun markOwned() {
        owned = true
    }

    internal fun claimOwnership(action: String) {
        checkOpen()
        if (owned) throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "$action: gradient is already owned by a paint")
    }

    internal fun markFreed() {
        freed = true
        handle = 0L
    }

    /** The gradient kind. */
    val type: TvgType
        get() {
            checkOpen()
            val code = TvgBridge.gradientGetType(handle)
            return TvgType.entries.firstOrNull { it.code == code }
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "Unknown gradient type $code")
        }

    /** The color stops, in increasing offset order. */
    var colorStops: List<TvgColorStop>
        get() {
            checkOpen()
            val values = TvgBridge.gradientGetColorStops(handle)
            return buildList(values.size / 5) {
                var i = 0
                while (i + 4 < values.size) {
                    add(
                        TvgColorStop(
                            offset = values[i],
                            color = TvgColor(
                                r = values[i + 1].toInt(),
                                g = values[i + 2].toInt(),
                                b = values[i + 3].toInt(),
                                a = values[i + 4].toInt(),
                            ),
                        ),
                    )
                    i += 5
                }
            }
        }
        set(value) {
            checkOpen()
            val values = FloatArray(value.size * 5)
            value.forEachIndexed { index, stop ->
                val base = index * 5
                values[base] = stop.offset.coerceIn(0f, 1f)
                values[base + 1] = stop.color.r.toFloat()
                values[base + 2] = stop.color.g.toFloat()
                values[base + 3] = stop.color.b.toFloat()
                values[base + 4] = stop.color.a.toFloat()
            }
            TvgBridge.gradientSetColorStops(handle, values).requireSuccess("gradient.colorStops")
        }

    /** How the gradient extends outside its geometry. */
    var spread: TvgSpread
        get() {
            checkOpen()
            val code = TvgBridge.gradientGetSpread(handle)
            return TvgSpread.entries.firstOrNull { it.code == code }
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "gradient.spread is not available")
        }
        set(value) {
            checkOpen()
            TvgBridge.gradientSetSpread(handle, value.code).requireSuccess("gradient.spread")
        }

    var transform: TvgMatrix
        get() {
            checkOpen()
            val values = FloatArray(9)
            TvgBridge.gradientGetTransform(handle, values).requireSuccess("gradient.transform")
            return TvgMatrix.from(values)
        }
        set(value) {
            checkOpen()
            TvgBridge.gradientSetTransform(handle, value.toFloatArray()).requireSuccess("gradient.transform")
        }

    /** Creates an independent copy of this gradient. */
    fun duplicate(): TvgGradient {
        checkOpen()
        return wrap(TvgBridge.gradientDuplicate(handle).requireHandle("gradient.duplicate"), owned = false)
    }

    /** Releases the gradient. No-op when a paint owns it. */
    override fun close() {
        if (freed || owned) return
        checkOpen()
        TvgBridge.gradientDel(handle)
        markFreed()
    }

    /** A linear gradient from ([x1], [y1]) to ([x2], [y2]). */
    class Linear internal constructor(handle: Long) : TvgGradient(handle) {
        constructor(x1: Float, y1: Float, x2: Float, y2: Float) : this(
            TvgBridge.linearGradientNew().requireHandle("TvgGradient.Linear"),
        ) {
            TvgBridge.linearGradientSet(handle, floatArrayOf(x1, y1, x2, y2)).requireSuccess("linearGradient")
        }

        private fun geometry(): FloatArray {
            checkOpen()
            val values = FloatArray(4)
            TvgBridge.linearGradientGet(handle, values).requireSuccess("linearGradient")
            return values
        }

        var start: TvgPoint
            get() = TvgPoint(geometry()[0], geometry()[1])
            set(value) {
                checkOpen()
                val current = geometry()
                TvgBridge.linearGradientSet(handle, floatArrayOf(value.x, value.y, current[2], current[3]))
                    .requireSuccess("linearGradient.start")
            }

        var end: TvgPoint
            get() = TvgPoint(geometry()[2], geometry()[3])
            set(value) {
                checkOpen()
                val current = geometry()
                TvgBridge.linearGradientSet(handle, floatArrayOf(current[0], current[1], value.x, value.y))
                    .requireSuccess("linearGradient.end")
            }
    }

    /** A radial gradient centered at [center]; [focalCenter] defaults to the center. */
    class Radial internal constructor(handle: Long) : TvgGradient(handle) {
        constructor(
            center: TvgPoint,
            radius: Float,
            focalCenter: TvgPoint = center,
            focalRadius: Float = 0f,
        ) : this(TvgBridge.radialGradientNew().requireHandle("TvgGradient.Radial")) {
            TvgBridge.radialGradientSet(
                handle,
                floatArrayOf(center.x, center.y, radius, focalCenter.x, focalCenter.y, focalRadius),
            ).requireSuccess("radialGradient")
        }

        private fun geometry(): FloatArray {
            checkOpen()
            val values = FloatArray(6)
            TvgBridge.radialGradientGet(handle, values).requireSuccess("radialGradient")
            return values
        }

        private fun update(cx: Float, cy: Float, r: Float, fx: Float, fy: Float, fr: Float) {
            checkOpen()
            TvgBridge.radialGradientSet(handle, floatArrayOf(cx, cy, r, fx, fy, fr))
                .requireSuccess("radialGradient")
        }

        var center: TvgPoint
            get() = TvgPoint(geometry()[0], geometry()[1])
            set(value) {
                val g = geometry()
                update(value.x, value.y, g[2], g[3], g[4], g[5])
            }

        var radius: Float
            get() = geometry()[2]
            set(value) {
                val g = geometry()
                update(g[0], g[1], value, g[3], g[4], g[5])
            }

        var focalCenter: TvgPoint
            get() = TvgPoint(geometry()[3], geometry()[4])
            set(value) {
                val g = geometry()
                update(g[0], g[1], g[2], value.x, value.y, g[5])
            }

        var focalRadius: Float
            get() = geometry()[5]
            set(value) {
                val g = geometry()
                update(g[0], g[1], g[2], g[3], g[4], value)
            }
    }

    /** A conic gradient centered at [center], starting at [angle] radians. */
    class Conic internal constructor(handle: Long) : TvgGradient(handle) {
        constructor(center: TvgPoint, angle: Float = 0f) : this(
            TvgBridge.conicGradientNew().requireHandle("TvgGradient.Conic"),
        ) {
            TvgBridge.conicGradientSet(handle, floatArrayOf(center.x, center.y, angle))
                .requireSuccess("conicGradient")
        }

        private fun geometry(): FloatArray {
            checkOpen()
            val values = FloatArray(3)
            TvgBridge.conicGradientGet(handle, values).requireSuccess("conicGradient")
            return values
        }

        var center: TvgPoint
            get() = TvgPoint(geometry()[0], geometry()[1])
            set(value) {
                val g = geometry()
                TvgBridge.conicGradientSet(handle, floatArrayOf(value.x, value.y, g[2]))
                    .requireSuccess("conicGradient.center")
            }

        var angle: Float
            get() = geometry()[2]
            set(value) {
                val g = geometry()
                TvgBridge.conicGradientSet(handle, floatArrayOf(g[0], g[1], value))
                    .requireSuccess("conicGradient.angle")
            }
    }

    internal companion object {
        internal fun wrap(handle: Long, owned: Boolean): TvgGradient {
            val type = TvgBridge.gradientGetType(handle)
            val gradient = when (type) {
                TvgType.LINEAR_GRADIENT.code -> Linear(handle)
                TvgType.RADIAL_GRADIENT.code -> Radial(handle)
                TvgType.CONIC_GRADIENT.code -> Conic(handle)
                else -> throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "Unknown gradient type $type")
            }
            gradient.owned = owned
            return gradient
        }
    }
}
