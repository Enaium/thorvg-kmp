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

internal fun Long.requireHandle(action: String): Long {
    if (this == 0L) {
        throw TvgException(TvgResult.FAILED_ALLOCATION, "$action returned a null handle")
    }
    return this
}

internal fun unpackColor(packed: Long, action: String): TvgColor {
    if (packed < 0) throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "$action is not available")
    return TvgColor(
        r = ((packed shr 24) and 0xFF).toInt(),
        g = ((packed shr 16) and 0xFF).toInt(),
        b = ((packed shr 8) and 0xFF).toInt(),
        a = (packed and 0xFF).toInt(),
    )
}

/**
 * Base class of all drawable ThorVG objects (shape, scene, picture, text).
 *
 * Paints added to a [TvgCanvas] or [TvgScene] are owned by their parent;
 * closing such a paint is a no-op (ThorVG keeps it alive), so a
 * `use { }` block on a paint that has been added is harmless.
 */
abstract class TvgPaint internal constructor(internal val handle: Long) : AutoCloseable {

    internal var closed = false

    internal fun checkOpen() {
        check(!closed) { "paint is closed" }
    }

    /** The concrete ThorVG object type. */
    val type: TvgType
        get() {
            checkOpen()
            val code = TvgBridge.paintGetType(handle)
            return TvgType.entries.firstOrNull { it.code == code }
                ?: throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "Unknown paint type $code")
        }

    /** A user-defined identifier; 0 by default. */
    var id: Int
        get() {
            checkOpen()
            return TvgBridge.paintGetId(handle)
        }
        set(value) {
            checkOpen()
            TvgBridge.paintSetId(handle, value).requireSuccess("paint.id")
        }

    /** Paint opacity in 0..255. */
    var opacity: Int
        get() {
            checkOpen()
            val value = TvgBridge.paintGetOpacity(handle)
            if (value < 0) throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "paint.opacity is not available")
            return value
        }
        set(value) {
            checkOpen()
            TvgBridge.paintSetOpacity(handle, value.coerceIn(0, 255)).requireSuccess("paint.opacity")
        }

    var visible: Boolean
        get() {
            checkOpen()
            return TvgBridge.paintGetVisible(handle)
        }
        set(value) {
            checkOpen()
            TvgBridge.paintSetVisible(handle, value).requireSuccess("paint.visible")
        }

    var transform: TvgMatrix
        get() {
            checkOpen()
            val values = FloatArray(9)
            TvgBridge.paintGetTransform(handle, values).requireSuccess("paint.transform")
            return TvgMatrix.from(values)
        }
        set(value) {
            checkOpen()
            TvgBridge.paintSetTransform(handle, value.toFloatArray()).requireSuccess("paint.transform")
        }

    /** The axis-aligned bounding box in canvas space. */
    val bounds: TvgRect
        get() {
            checkOpen()
            val values = FloatArray(4)
            TvgBridge.paintGetAabb(handle, values).requireSuccess("paint.bounds")
            return TvgRect(values[0], values[1], values[2], values[3])
        }

    /** The four corners of the oriented bounding box, clockwise. */
    val orientedBounds: List<TvgPoint>
        get() {
            checkOpen()
            val values = FloatArray(8)
            TvgBridge.paintGetObb(handle, values).requireSuccess("paint.orientedBounds")
            return listOf(
                TvgPoint(values[0], values[1]),
                TvgPoint(values[2], values[3]),
                TvgPoint(values[4], values[5]),
                TvgPoint(values[6], values[7]),
            )
        }

    /** Sets the blend method used when compositing this paint. */
    fun setBlendMethod(method: TvgBlendMethod): TvgResult {
        checkOpen()
        return TvgBridge.paintSetBlendMethod(handle, method.code).toTvgResult()
    }

    /**
     * An optional clipping paint. Assign null to remove the clip. The hosting
     * paint takes ownership of the clip; do not close the clip separately.
     */
    var clip: TvgPaint?
        get() {
            checkOpen()
            return wrapPaint(TvgBridge.paintGetClip(handle))
        }
        set(value) {
            checkOpen()
            TvgBridge.paintSetClip(handle, value?.handle ?: 0L).requireSuccess("paint.clip")
        }

    /** The parent paint, or null when the paint is unattached. */
    val parent: TvgPaint?
        get() {
            checkOpen()
            return wrapPaint(TvgBridge.paintGetParent(handle))
        }

    /** Current reference count. */
    val referenceCount: Int
        get() {
            checkOpen()
            return TvgBridge.paintGetRef(handle)
        }

    /** Attach a user-defined pointer to the paint; 0 clears it. */
    var data: Long
        get() {
            checkOpen()
            return TvgBridge.paintGetData(handle)
        }
        set(value) {
            checkOpen()
            TvgBridge.paintSetData(handle, value).requireSuccess("paint.data")
        }

    /** Increments the reference count. */
    fun ref(): TvgPaint {
        checkOpen()
        TvgBridge.paintRef(handle)
        return this
    }

    /** Decrements the reference count; with [free] the object is deleted at zero. */
    fun unref(free: Boolean = true): Int {
        checkOpen()
        val count = TvgBridge.paintUnref(handle, free)
        if (free && count == 0) closed = true
        return count
    }

    fun translate(x: Float, y: Float): TvgResult {
        checkOpen()
        return TvgBridge.paintTranslate(handle, x, y).toTvgResult()
    }

    fun rotate(degrees: Float): TvgResult {
        checkOpen()
        return TvgBridge.paintRotate(handle, degrees).toTvgResult()
    }

    fun scale(factor: Float): TvgResult {
        checkOpen()
        return TvgBridge.paintScale(handle, factor).toTvgResult()
    }

    /** Creates an independent copy of this paint. */
    fun duplicate(): TvgPaint {
        checkOpen()
        return wrapPaint(TvgBridge.paintDuplicate(handle).requireHandle("paint.duplicate"))!!
    }

    fun intersects(x: Int, y: Int, width: Int, height: Int): Boolean {
        checkOpen()
        return TvgBridge.paintIntersects(handle, x, y, width, height)
    }

    fun intersectsRegion(x: Int, y: Int, width: Int, height: Int, visibleOnly: Boolean = false): Boolean {
        checkOpen()
        return TvgBridge.paintIntersectsRegion(handle, x, y, width, height, visibleOnly)
    }

    /**
     * Uses [target] as a mask for this paint. The hosting paint takes
     * ownership of the mask; do not close it separately.
     */
    fun setMask(target: TvgPaint, method: TvgMaskMethod): TvgResult {
        checkOpen()
        return TvgBridge.paintSetMaskMethod(handle, target.handle, method.code).toTvgResult()
    }

    /** The mask method applied with [target], or null when not a pair. */
    fun maskMethod(target: TvgPaint): TvgMaskMethod? {
        checkOpen()
        val code = TvgBridge.paintGetMaskMethod(handle, target.handle)
        return TvgMaskMethod.entries.firstOrNull { it.code == code }
    }

    /**
     * Releases this paint. If it was added to a canvas or scene (which owns
     * it), ThorVG keeps it alive and this is a no-op.
     */
    override fun close() {
        if (closed) return
        closed = true
        TvgBridge.paintRel(handle)
    }

    internal companion object {
        internal fun wrap(handle: Long): TvgPaint? {
            if (handle == 0L) return null
            val type = TvgBridge.paintGetType(handle)
            return when (type) {
                TvgType.SHAPE.code -> TvgShape(handle)
                TvgType.SCENE.code -> TvgScene(handle)
                TvgType.PICTURE.code -> TvgPicture(handle)
                TvgType.TEXT.code -> TvgText(handle)
                else -> throw TvgException(TvgResult.INSUFFICIENT_CONDITION, "Unknown paint type $type")
            }
        }
    }
}

internal fun wrapPaint(handle: Long): TvgPaint? = TvgPaint.wrap(handle)
