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
 * A path-based paint with fill and stroke capabilities.
 *
 * The shape starts empty; append figures with [moveTo]/[lineTo]/[cubicTo]/
 * [close], the built-in [appendRect]/[appendCircle] helpers, or
 * [appendPath]. Fill and stroke settings are independent and may both be
 * active; see [strokeFirst].
 */
class TvgShape internal constructor(handle: Long) : TvgPaint(handle) {

    constructor() : this(TvgBridge.shapeNew().requireHandle("TvgShape.create"))

    /** Clears the path and all fill/stroke state. */
    fun reset(): TvgResult {
        checkOpen()
        return TvgBridge.shapeReset(handle).toTvgResult()
    }

    fun moveTo(x: Float, y: Float): TvgResult {
        checkOpen()
        return TvgBridge.shapeMoveTo(handle, x, y).toTvgResult()
    }

    fun lineTo(x: Float, y: Float): TvgResult {
        checkOpen()
        return TvgBridge.shapeLineTo(handle, x, y).toTvgResult()
    }

    fun cubicTo(cx1: Float, cy1: Float, cx2: Float, cy2: Float, x: Float, y: Float): TvgResult {
        checkOpen()
        return TvgBridge.shapeCubicTo(handle, cx1, cy1, cx2, cy2, x, y).toTvgResult()
    }

    /** Closes the current sub-path. */
    fun closePath(): TvgResult {
        checkOpen()
        return TvgBridge.shapeClose(handle).toTvgResult()
    }

    fun appendRect(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        rx: Float = 0f,
        ry: Float = 0f,
        clockwise: Boolean = true,
    ): TvgResult {
        checkOpen()
        return TvgBridge.shapeAppendRect(handle, x, y, width, height, rx, ry, clockwise).toTvgResult()
    }

    fun appendCircle(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float = rx,
        clockwise: Boolean = true,
    ): TvgResult {
        checkOpen()
        return TvgBridge.shapeAppendCircle(handle, cx, cy, rx, ry, clockwise).toTvgResult()
    }

    /** Appends a pre-built path. */
    fun appendPath(path: TvgPath): TvgResult = appendPath(path.commands, path.points)

    /**
     * Appends a sequence of [TvgPathCommand] bytes and interleaved x/y points.
     */
    fun appendPath(commands: ByteArray, points: FloatArray): TvgResult {
        checkOpen()
        require(points.size % 2 == 0) { "points must contain x/y pairs" }
        return TvgBridge.shapeAppendPath(handle, commands, points).toTvgResult()
    }

    /** The current path, or null when the shape is empty. */
    val path: TvgPath?
        get() {
            checkOpen()
            val commands = TvgBridge.shapeGetPathCommands(handle)
            if (commands.isEmpty()) return null
            return TvgPath(commands, TvgBridge.shapeGetPathPoints(handle))
        }

    var fillColor: TvgColor
        get() {
            checkOpen()
            return unpackColor(TvgBridge.shapeGetFillColor(handle), "shape.fillColor")
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetFillColor(handle, value.r, value.g, value.b, value.a)
                .requireSuccess("shape.fillColor")
        }

    var strokeColor: TvgColor
        get() {
            checkOpen()
            return unpackColor(TvgBridge.shapeGetStrokeColor(handle), "shape.strokeColor")
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetStrokeColor(handle, value.r, value.g, value.b, value.a)
                .requireSuccess("shape.strokeColor")
        }

    var strokeWidth: Float
        get() {
            checkOpen()
            val value = TvgBridge.shapeGetStrokeWidth(handle)
            if (value.isNaN()) throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "shape.strokeWidth is not available")
            return value
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetStrokeWidth(handle, value).requireSuccess("shape.strokeWidth")
        }

    var strokeCap: TvgStrokeCap
        get() {
            checkOpen()
            val code = TvgBridge.shapeGetStrokeCap(handle)
            return TvgStrokeCap.entries.firstOrNull { it.code == code }
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "shape.strokeCap is not available")
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetStrokeCap(handle, value.code).requireSuccess("shape.strokeCap")
        }

    var strokeJoin: TvgStrokeJoin
        get() {
            checkOpen()
            val code = TvgBridge.shapeGetStrokeJoin(handle)
            return TvgStrokeJoin.entries.firstOrNull { it.code == code }
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "shape.strokeJoin is not available")
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetStrokeJoin(handle, value.code).requireSuccess("shape.strokeJoin")
        }

    var strokeMiterLimit: Float
        get() {
            checkOpen()
            val value = TvgBridge.shapeGetStrokeMiterLimit(handle)
            if (value.isNaN()) throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "shape.strokeMiterLimit is not available")
            return value
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetStrokeMiterLimit(handle, value).requireSuccess("shape.strokeMiterLimit")
        }

    var fillRule: TvgFillRule
        get() {
            checkOpen()
            val code = TvgBridge.shapeGetFillRule(handle)
            return TvgFillRule.entries.firstOrNull { it.code == code }
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "shape.fillRule is not available")
        }
        set(value) {
            checkOpen()
            TvgBridge.shapeSetFillRule(handle, value.code).requireSuccess("shape.fillRule")
        }

    /** Renders the stroke before the fill when true. */
    fun setStrokeFirst(strokeFirst: Boolean): TvgResult {
        checkOpen()
        return TvgBridge.shapeSetPaintOrder(handle, strokeFirst).toTvgResult()
    }

    /** The dash pattern, or null when no dash is set. */
    val strokeDash: FloatArray?
        get() {
            checkOpen()
            return TvgBridge.shapeGetStrokeDash(handle).takeIf { it.isNotEmpty() }
        }

    val strokeDashOffset: Float
        get() {
            checkOpen()
            val value = TvgBridge.shapeGetStrokeDashOffset(handle)
            if (value.isNaN()) throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "shape.strokeDashOffset is not available")
            return value
        }

    /** Sets the dash pattern; an empty array clears it. */
    fun setStrokeDash(dashes: FloatArray, offset: Float = 0f): TvgResult {
        checkOpen()
        return TvgBridge.shapeSetStrokeDash(handle, dashes, offset).toTvgResult()
    }

    /** A trimmed stroke segment in 0..1. */
    fun setTrimPath(begin: Float, end: Float, simultaneous: Boolean = false): TvgResult {
        checkOpen()
        return TvgBridge.shapeSetTrimPath(handle, begin, end, simultaneous).toTvgResult()
    }

    /**
     * The fill gradient. ThorVG takes ownership of a gradient assigned to a
     * shape; do not reuse it for another paint.
     */
    var gradient: TvgGradient?
        get() {
            checkOpen()
            val pointer = TvgBridge.shapeGetGradient(handle)
            return if (pointer == 0L) null else TvgGradient.wrap(pointer, owned = true)
        }
        set(value) {
            checkOpen()
            if (value == null) {
                // ThorVG has no "clear gradient" call; a transparent solid fill
                // replaces it.
                fillColor = TvgColor.TRANSPARENT
                return
            }
            value.claimOwnership("shape.gradient")
            TvgBridge.shapeSetGradient(handle, value.handle).requireSuccess("shape.gradient")
            value.markOwned()
        }

    var strokeGradient: TvgGradient?
        get() {
            checkOpen()
            val pointer = TvgBridge.shapeGetStrokeGradient(handle)
            return if (pointer == 0L) null else TvgGradient.wrap(pointer, owned = true)
        }
        set(value) {
            checkOpen()
            if (value == null) throw TvgException(TvgResult.INVALID_ARGUMENT, "strokeGradient cannot be null; set strokeWidth to 0 instead")
            value.claimOwnership("shape.strokeGradient")
            TvgBridge.shapeSetStrokeGradient(handle, value.handle).requireSuccess("shape.strokeGradient")
            value.markOwned()
        }
}
