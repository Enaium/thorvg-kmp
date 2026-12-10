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

@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package cn.enaium.thorvg

import kotlin.js.ExperimentalWasmJsInterop

// The Emscripten module is initialized by `initThorVG()` from
// @enaium/thorvg-kmp before the Kotlin application starts. Every call goes
// through the same generic dispatcher; pointers are 32-bit numbers.

@JsFun("(name) => globalThis.__thorvgKmp.call(name, [])")
private external fun c0(name: String): Double

@JsFun("(name, a) => globalThis.__thorvgKmp.call(name, [a])")
private external fun c1(name: String, a: Double): Double

@JsFun("(name, a, b) => globalThis.__thorvgKmp.call(name, [a, b])")
private external fun c2(name: String, a: Double, b: Double): Double

@JsFun("(name, a, b, c) => globalThis.__thorvgKmp.call(name, [a, b, c])")
private external fun c3(name: String, a: Double, b: Double, c: Double): Double

@JsFun("(name, a, b, c, d) => globalThis.__thorvgKmp.call(name, [a, b, c, d])")
private external fun c4(name: String, a: Double, b: Double, c: Double, d: Double): Double

@JsFun("(name, a, b, c, d, e) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e])")
private external fun c5(name: String, a: Double, b: Double, c: Double, d: Double, e: Double): Double

@JsFun("(name, a, b, c, d, e, f) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f])")
private external fun c6(name: String, a: Double, b: Double, c: Double, d: Double, e: Double, f: Double): Double

@JsFun("(name, a, b, c, d, e, f, g) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f, g])")
private external fun c7(name: String, a: Double, b: Double, c: Double, d: Double, e: Double, f: Double, g: Double): Double

@JsFun("(name, a, b, c, d, e, f, g, h) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f, g, h])")
private external fun c8(
    name: String,
    a: Double, b: Double, c: Double, d: Double,
    e: Double, f: Double, g: Double, h: Double,
): Double

@JsFun("(name, a, b, c, d, e, f, g, h, i) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f, g, h, i])")
private external fun c9(
    name: String,
    a: Double, b: Double, c: Double, d: Double, e: Double,
    f: Double, g: Double, h: Double, i: Double,
): Double

@JsFun("(name, a, b, c, d, e, f, g, h, i, j) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f, g, h, i, j])")
private external fun c10(
    name: String,
    a: Double, b: Double, c: Double, d: Double, e: Double,
    f: Double, g: Double, h: Double, i: Double, j: Double,
): Double

@JsFun("(name, a, b, c, d, e, f, g, h, i, j, k) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f, g, h, i, j, k])")
private external fun c11(
    name: String,
    a: Double, b: Double, c: Double, d: Double, e: Double, f: Double,
    g: Double, h: Double, i: Double, j: Double, k: Double,
): Double

@JsFun("(name, a, b, c, d, e, f, g, h, i, j, k, l) => globalThis.__thorvgKmp.call(name, [a, b, c, d, e, f, g, h, i, j, k, l])")
private external fun c12(
    name: String,
    a: Double, b: Double, c: Double, d: Double, e: Double, f: Double,
    g: Double, h: Double, i: Double, j: Double, k: Double, l: Double,
): Double

@JsFun("(size) => globalThis.__thorvgKmp.alloc(size)")
private external fun jsAlloc(size: Double): Double

@JsFun("(pointer) => globalThis.__thorvgKmp.free(pointer)")
private external fun jsFree(pointer: Double)

@JsFun("(pointer) => globalThis.__thorvgKmp.getI32(pointer)")
private external fun jsGetI32(pointer: Double): Int

@JsFun("(pointer, value) => globalThis.__thorvgKmp.setI32(pointer, value)")
private external fun jsSetI32(pointer: Double, value: Int)

@JsFun("(pointer) => globalThis.__thorvgKmp.getU8(pointer)")
private external fun jsGetU8(pointer: Double): Int

@JsFun("(pointer, value) => globalThis.__thorvgKmp.setU8(pointer, value)")
private external fun jsSetU8(pointer: Double, value: Int)

@JsFun("(pointer) => globalThis.__thorvgKmp.getF32(pointer)")
private external fun jsGetF32(pointer: Double): Float

@JsFun("(pointer, value) => globalThis.__thorvgKmp.setF32(pointer, value)")
private external fun jsSetF32(pointer: Double, value: Float)

@JsFun("(value) => globalThis.__thorvgKmp.writeUtf8(value)")
private external fun jsWriteUtf8(value: String): Double

@JsFun("(pointer) => globalThis.__thorvgKmp.readUtf8(pointer)")
private external fun jsReadUtf8(pointer: Double): String

@JsFun("(pointer, count) => globalThis.__thorvgKmp.readBytesBase64(pointer, count)")
private external fun jsReadBytesBase64(pointer: Double, count: Int): String

@JsFun("(pointer, value) => globalThis.__thorvgKmp.writeBytesBase64(pointer, value)")
private external fun jsWriteBytesBase64(pointer: Double, value: String)

@JsFun("(accessor, paint, callback) => globalThis.__thorvgKmp.accessorSet(accessor, paint, callback)")
private external fun jsAccessorSet(accessor: Double, paint: Double, callback: (Int) -> Boolean): Double

private fun Long.w(): Double = toDouble()
private fun Double.pointer(): Long = toInt().toLong()

private fun allocBytes(count: Int): Double = jsAlloc(count.toDouble())
private fun getFloat(pointer: Double, index: Int): Float = jsGetF32(pointer + index * 4.0)
private fun setFloat(pointer: Double, index: Int, value: Float) = jsSetF32(pointer + index * 4.0, value)
private fun getInt(pointer: Double, index: Int): Int = jsGetI32(pointer + index * 4.0)
private fun setInt(pointer: Double, index: Int, value: Int) = jsSetI32(pointer + index * 4.0, value)
private fun readPointer(pointer: Double): Long = jsGetI32(pointer).toLong()

private inline fun <T> withCString(value: String, block: (Double) -> T): T {
    val pointer = jsWriteUtf8(value)
    return try {
        block(pointer)
    } finally {
        jsFree(pointer)
    }
}

private inline fun <T> withCStrings(first: String?, second: String?, block: (Double, Double) -> T): T {
    val a = first?.let { jsWriteUtf8(it) } ?: 0.0
    val b = second?.let { jsWriteUtf8(it) } ?: 0.0
    return try {
        block(a, b)
    } finally {
        if (a != 0.0) jsFree(a)
        if (b != 0.0) jsFree(b)
    }
}

private inline fun <T> withBytes(bytes: ByteArray, block: (Double) -> T): T {
    val pointer = allocBytes(bytes.size)
    jsWriteBytesBase64(pointer, encodeBase64(bytes))
    return try {
        block(pointer)
    } finally {
        jsFree(pointer)
    }
}

private fun readFloats(pointer: Double, count: Int): FloatArray =
    FloatArray(count) { getFloat(pointer, it) }

private fun writeFloats(values: FloatArray): Double {
    val pointer = allocBytes(values.size * 4)
    values.forEachIndexed { index, value -> setFloat(pointer, index, value) }
    return pointer
}

private fun readInts(pointer: Double, count: Int): IntArray =
    IntArray(count) { getInt(pointer, it) }

private const val BASE64_ALPHABET =
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

private fun encodeBase64(bytes: ByteArray): String {
    if (bytes.isEmpty()) return ""
    val output = StringBuilder((bytes.size + 2) / 3 * 4)
    var index = 0
    while (index < bytes.size) {
        val b0 = bytes[index++].toInt() and 0xFF
        val b1 = if (index < bytes.size) bytes[index++].toInt() and 0xFF else -1
        val b2 = if (index < bytes.size) bytes[index++].toInt() and 0xFF else -1
        output.append(BASE64_ALPHABET[b0 shr 2])
        output.append(
            BASE64_ALPHABET[
                ((b0 and 0x03) shl 4) or (if (b1 >= 0) b1 shr 4 else 0)
            ],
        )
        if (b1 < 0) {
            output.append("==")
        } else {
            output.append(
                BASE64_ALPHABET[
                    ((b1 and 0x0F) shl 2) or (if (b2 >= 0) b2 shr 6 else 0)
                ],
            )
            if (b2 < 0) output.append('=') else output.append(BASE64_ALPHABET[b2 and 0x3F])
        }
    }
    return output.toString()
}

private fun decodeBase64(value: String): ByteArray {
    if (value.isEmpty()) return ByteArray(0)
    val output = ByteArray(value.length / 4 * 3)
    var out = 0
    var i = 0
    while (i < value.length) {
        val c0 = BASE64_ALPHABET.indexOf(value[i++])
        val c1 = BASE64_ALPHABET.indexOf(value[i++])
        val c2 = if (i < value.length) BASE64_ALPHABET.indexOf(value[i++]) else -1
        val c3 = if (i < value.length) BASE64_ALPHABET.indexOf(value[i++]) else -1
        output[out++] = (((c0 shl 2) or (c1 shr 4)) and 0xFF).toByte()
        if (c2 >= 0) output[out++] = (((c1 shl 4) or (c2 shr 2)) and 0xFF).toByte()
        if (c3 >= 0) output[out++] = (((c2 shl 6) or c3) and 0xFF).toByte()
    }
    return if (out == output.size) output else output.copyOf(out)
}

private fun IntArray.toBytes(): ByteArray {
    val bytes = ByteArray(size * 4)
    forEachIndexed { index, value ->
        bytes[index * 4] = value.toByte()
        bytes[index * 4 + 1] = (value ushr 8).toByte()
        bytes[index * 4 + 2] = (value ushr 16).toByte()
        bytes[index * 4 + 3] = (value ushr 24).toByte()
    }
    return bytes
}

private fun ByteArray.toInts(count: Int): IntArray = IntArray(count) { index ->
    (this[index * 4].toInt() and 0xFF) or
        ((this[index * 4 + 1].toInt() and 0xFF) shl 8) or
        ((this[index * 4 + 2].toInt() and 0xFF) shl 16) or
        ((this[index * 4 + 3].toInt() and 0xFF) shl 24)
}

internal actual object TvgBridge {

    actual fun engineInit(threads: Int): Int =
        c1("tvg_engine_init", threads.toDouble()).toInt()

    actual fun engineTerm(): Int = c0("tvg_engine_term").toInt()

    actual fun engineVersion(): String {
        val major = allocBytes(4)
        val minor = allocBytes(4)
        val micro = allocBytes(4)
        val version = allocBytes(4)
        try {
            val result = c4("tvg_engine_version", major, minor, micro, version)
            if (result.toInt() != 0) return ""
            return jsReadUtf8(readPointer(version).toDouble())
        } finally {
            jsFree(major); jsFree(minor); jsFree(micro); jsFree(version)
        }
    }

    actual fun bufferAlloc(bytes: Int): Long = jsAlloc(bytes.toDouble()).pointer()

    actual fun bufferFree(pointer: Long) {
        if (pointer != 0L) jsFree(pointer.w())
    }

    actual fun bufferRead(pointer: Long, destination: IntArray, count: Int) {
        decodeBase64(jsReadBytesBase64(pointer.w(), count * 4)).toInts(count)
            .copyInto(destination)
    }

    actual fun bufferWrite(pointer: Long, source: IntArray, count: Int) {
        jsWriteBytesBase64(pointer.w(), encodeBase64(IntArray(count) { source[it] }.toBytes()))
    }

    actual fun swCanvasCreate(option: Int): Long = c1("tvg_swcanvas_create", option.toDouble()).pointer()

    actual fun swCanvasSetTarget(canvas: Long, buffer: Long, stride: Int, width: Int, height: Int, colorspace: Int): Int =
        c6("tvg_swcanvas_set_target", canvas.w(), buffer.w(), stride.toDouble(), width.toDouble(), height.toDouble(), colorspace.toDouble()).toInt()

    actual fun canvasDestroy(canvas: Long): Int = c1("tvg_canvas_destroy", canvas.w()).toInt()
    actual fun canvasAdd(canvas: Long, paint: Long): Int = c2("tvg_canvas_add", canvas.w(), paint.w()).toInt()
    actual fun canvasInsert(canvas: Long, target: Long, at: Long): Int = c3("tvg_canvas_insert", canvas.w(), target.w(), at.w()).toInt()
    actual fun canvasRemove(canvas: Long, paint: Long): Int = c2("tvg_canvas_remove", canvas.w(), paint.w()).toInt()
    actual fun canvasUpdate(canvas: Long): Int = c1("tvg_canvas_update", canvas.w()).toInt()
    actual fun canvasDraw(canvas: Long, clear: Boolean): Int = c2("tvg_canvas_draw", canvas.w(), if (clear) 1.0 else 0.0).toInt()
    actual fun canvasSync(canvas: Long): Int = c1("tvg_canvas_sync", canvas.w()).toInt()
    actual fun canvasDirtyRegionsCount(canvas: Long): Int = c1("tvg_canvas_get_dirty_regions_cnt", canvas.w()).toInt()

    actual fun canvasDirtyRegions(canvas: Long, regions: IntArray): Int {
        val count = regions.size / 4
        if (count == 0) return 1
        val output = allocBytes(count * 16)
        try {
            val result = c3("tvg_canvas_get_dirty_regions", canvas.w(), output, count.toDouble()).toInt()
            if (result == 0) {
                for (i in 0 until count) {
                    regions[i * 4] = getInt(output, i * 4)
                    regions[i * 4 + 1] = getInt(output, i * 4 + 1)
                    regions[i * 4 + 2] = getInt(output, i * 4 + 2)
                    regions[i * 4 + 3] = getInt(output, i * 4 + 3)
                }
            }
            return result
        } finally {
            jsFree(output)
        }
    }

    actual fun canvasSetViewport(canvas: Long, x: Int, y: Int, w: Int, h: Int): Int =
        c5("tvg_canvas_set_viewport", canvas.w(), x.toDouble(), y.toDouble(), w.toDouble(), h.toDouble()).toInt()

    actual fun paintRel(paint: Long): Int = c1("tvg_paint_rel", paint.w()).toInt()
    actual fun paintRef(paint: Long): Int = c1("tvg_paint_ref", paint.w()).toInt()
    actual fun paintUnref(paint: Long, free: Boolean): Int = c2("tvg_paint_unref", paint.w(), if (free) 1.0 else 0.0).toInt()
    actual fun paintGetRef(paint: Long): Int = c1("tvg_paint_get_ref", paint.w()).toInt()
    actual fun paintSetVisible(paint: Long, visible: Boolean): Int = c2("tvg_paint_set_visible", paint.w(), if (visible) 1.0 else 0.0).toInt()
    actual fun paintGetVisible(paint: Long): Boolean = c1("tvg_paint_get_visible", paint.w()).toInt() != 0
    actual fun paintSetId(paint: Long, id: Int): Int = c2("tvg_paint_set_id", paint.w(), id.toDouble()).toInt()
    actual fun paintGetId(paint: Long): Int = c1("tvg_paint_get_id", paint.w()).toInt()

    actual fun paintSetOpacity(paint: Long, opacity: Int): Int =
        c2("tvg_paint_set_opacity", paint.w(), opacity.toDouble()).toInt()

    actual fun paintGetOpacity(paint: Long): Int {
        val value = allocBytes(1)
        try {
            return if (c2("tvg_paint_get_opacity", paint.w(), value).toInt() != 0) -1 else jsGetU8(value)
        } finally {
            jsFree(value)
        }
    }

    actual fun paintScale(paint: Long, factor: Float): Int = c2("tvg_paint_scale", paint.w(), factor.toDouble()).toInt()
    actual fun paintRotate(paint: Long, degrees: Float): Int = c2("tvg_paint_rotate", paint.w(), degrees.toDouble()).toInt()
    actual fun paintTranslate(paint: Long, x: Float, y: Float): Int = c3("tvg_paint_translate", paint.w(), x.toDouble(), y.toDouble()).toInt()

    actual fun paintSetTransform(paint: Long, matrix: FloatArray): Int {
        val pointer = writeFloats(matrix)
        try {
            return c2("tvg_paint_set_transform", paint.w(), pointer).toInt()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun paintGetTransform(paint: Long, matrix: FloatArray): Int {
        val pointer = allocBytes(36)
        try {
            val result = c2("tvg_paint_get_transform", paint.w(), pointer).toInt()
            if (result == 0) {
                for (i in matrix.indices) matrix[i] = getFloat(pointer, i)
            }
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun paintDuplicate(paint: Long): Long = c1("tvg_paint_duplicate", paint.w()).pointer()
    actual fun paintIntersects(paint: Long, x: Int, y: Int, w: Int, h: Int): Boolean =
        c5("tvg_paint_intersects", paint.w(), x.toDouble(), y.toDouble(), w.toDouble(), h.toDouble()).toInt() != 0

    actual fun paintIntersectsRegion(paint: Long, x: Int, y: Int, w: Int, h: Int, visibleOnly: Boolean): Boolean =
        c6("tvg_paint_intersects_region", paint.w(), x.toDouble(), y.toDouble(), w.toDouble(), h.toDouble(), if (visibleOnly) 1.0 else 0.0).toInt() != 0

    actual fun paintGetAabb(paint: Long, bounds: FloatArray): Int {
        val pointer = allocBytes(16)
        try {
            val result = c2("tvg_paint_get_aabb", paint.w(), pointer).toInt()
            if (result == 0) for (i in 0 until 4) bounds[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun paintGetObb(paint: Long, points: FloatArray): Int {
        val pointer = allocBytes(32)
        try {
            val result = c2("tvg_paint_get_obb", paint.w(), pointer).toInt()
            if (result == 0) for (i in 0 until 8) points[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun paintSetMaskMethod(paint: Long, target: Long, method: Int): Int =
        c3("tvg_paint_set_mask_method", paint.w(), target.w(), method.toDouble()).toInt()

    actual fun paintGetMaskMethod(paint: Long, target: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c3("tvg_paint_get_mask_method", paint.w(), target.w(), pointer).toInt() != 0) -1
            else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun paintSetClip(paint: Long, clipper: Long): Int = c2("tvg_paint_set_clip", paint.w(), clipper.w()).toInt()
    actual fun paintGetClip(paint: Long): Long = c1("tvg_paint_get_clip", paint.w()).pointer()
    actual fun paintGetParent(paint: Long): Long = c1("tvg_paint_get_parent", paint.w()).pointer()

    actual fun paintGetType(paint: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_paint_get_type", paint.w(), pointer).toInt() != 0) -1 else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun paintSetBlendMethod(paint: Long, method: Int): Int = c2("tvg_paint_set_blend_method", paint.w(), method.toDouble()).toInt()
    actual fun paintSetData(paint: Long, data: Long): Int = c2("tvg_paint_set_data", paint.w(), data.w()).toInt()
    actual fun paintGetData(paint: Long): Long = c1("tvg_paint_get_data", paint.w()).pointer()

    actual fun shapeNew(): Long = c0("tvg_shape_new").pointer()
    actual fun shapeReset(paint: Long): Int = c1("tvg_shape_reset", paint.w()).toInt()
    actual fun shapeMoveTo(paint: Long, x: Float, y: Float): Int = c3("tvg_shape_move_to", paint.w(), x.toDouble(), y.toDouble()).toInt()
    actual fun shapeLineTo(paint: Long, x: Float, y: Float): Int = c3("tvg_shape_line_to", paint.w(), x.toDouble(), y.toDouble()).toInt()
    actual fun shapeCubicTo(paint: Long, cx1: Float, cy1: Float, cx2: Float, cy2: Float, x: Float, y: Float): Int =
        c7("tvg_shape_cubic_to", paint.w(), cx1.toDouble(), cy1.toDouble(), cx2.toDouble(), cy2.toDouble(), x.toDouble(), y.toDouble()).toInt()

    actual fun shapeClose(paint: Long): Int = c1("tvg_shape_close", paint.w()).toInt()

    actual fun shapeAppendRect(paint: Long, x: Float, y: Float, w: Float, h: Float, rx: Float, ry: Float, clockwise: Boolean): Int =
        c8("tvg_shape_append_rect", paint.w(), x.toDouble(), y.toDouble(), w.toDouble(), h.toDouble(), rx.toDouble(), ry.toDouble(), if (clockwise) 1.0 else 0.0).toInt()

    actual fun shapeAppendCircle(paint: Long, cx: Float, cy: Float, rx: Float, ry: Float, clockwise: Boolean): Int =
        c6("tvg_shape_append_circle", paint.w(), cx.toDouble(), cy.toDouble(), rx.toDouble(), ry.toDouble(), if (clockwise) 1.0 else 0.0).toInt()

    actual fun shapeAppendPath(paint: Long, commands: ByteArray, points: FloatArray): Int {
        if (commands.isEmpty()) return 1
        val commandsPointer = allocBytes(commands.size)
        val pointsPointer = allocBytes(points.size * 4)
        try {
            commands.forEachIndexed { index, value -> jsSetU8(commandsPointer + index, value.toInt() and 0xFF) }
            points.forEachIndexed { index, value -> setFloat(pointsPointer, index, value) }
            return c5(
                "tvg_shape_append_path", paint.w(), commandsPointer, commands.size.toDouble(),
                pointsPointer, (points.size / 2).toDouble(),
            ).toInt()
        } finally {
            jsFree(commandsPointer)
            jsFree(pointsPointer)
        }
    }

    actual fun shapeGetPathCommands(paint: Long): ByteArray {
        val out = allocBytes(16)
        try {
            if (c5("tvg_shape_get_path", paint.w(), out, out + 4, out + 8, out + 12).toInt() != 0) return ByteArray(0)
            val commands = readPointer(out).toDouble()
            val count = getInt(out, 1)
            if (commands == 0.0 || count == 0) return ByteArray(0)
            return ByteArray(count) { index -> jsGetU8(commands + index).toByte() }
        } finally {
            jsFree(out)
        }
    }

    actual fun shapeGetPathPoints(paint: Long): FloatArray {
        val out = allocBytes(16)
        try {
            if (c5("tvg_shape_get_path", paint.w(), out, out + 4, out + 8, out + 12).toInt() != 0) return FloatArray(0)
            val points = readPointer(out + 8).toDouble()
            val count = getInt(out, 3)
            if (points == 0.0 || count == 0) return FloatArray(0)
            return FloatArray(count * 2) { index ->
                if (index % 2 == 0) getFloat(points, (index / 2) * 2) else getFloat(points, (index / 2) * 2 + 1)
            }
        } finally {
            jsFree(out)
        }
    }

    actual fun shapeSetStrokeWidth(paint: Long, width: Float): Int = c2("tvg_shape_set_stroke_width", paint.w(), width.toDouble()).toInt()

    actual fun shapeGetStrokeWidth(paint: Long): Float {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_stroke_width", paint.w(), pointer).toInt() != 0) Float.NaN else getFloat(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetStrokeColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int =
        c5("tvg_shape_set_stroke_color", paint.w(), r.toDouble(), g.toDouble(), b.toDouble(), a.toDouble()).toInt()

    actual fun shapeGetStrokeColor(paint: Long): Long {
        val pointer = allocBytes(4)
        try {
            if (c5("tvg_shape_get_stroke_color", paint.w(), pointer, pointer + 1, pointer + 2, pointer + 3).toInt() != 0) return -1L
            return (jsGetU8(pointer).toLong() shl 24) or
                (jsGetU8(pointer + 1).toLong() shl 16) or
                (jsGetU8(pointer + 2).toLong() shl 8) or
                jsGetU8(pointer + 3).toLong()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetStrokeGradient(paint: Long, gradient: Long): Int = c2("tvg_shape_set_stroke_gradient", paint.w(), gradient.w()).toInt()

    actual fun shapeGetStrokeGradient(paint: Long): Long {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_stroke_gradient", paint.w(), pointer).toInt() != 0) 0L else readPointer(pointer)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetStrokeDash(paint: Long, dashes: FloatArray, offset: Float): Int {
        if (dashes.isEmpty()) return c4("tvg_shape_set_stroke_dash", paint.w(), 0.0, 0.0, offset.toDouble()).toInt()
        val pointer = writeFloats(dashes)
        try {
            return c4("tvg_shape_set_stroke_dash", paint.w(), pointer, dashes.size.toDouble(), offset.toDouble()).toInt()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeGetStrokeDash(paint: Long): FloatArray {
        val out = allocBytes(12)
        try {
            if (c4("tvg_shape_get_stroke_dash", paint.w(), out, out + 4, out + 8).toInt() != 0) return FloatArray(0)
            val pattern = readPointer(out).toDouble()
            val count = getInt(out, 1)
            if (pattern == 0.0 || count == 0) return FloatArray(0)
            return readFloats(pattern, count)
        } finally {
            jsFree(out)
        }
    }

    actual fun shapeGetStrokeDashOffset(paint: Long): Float {
        val out = allocBytes(12)
        try {
            if (c4("tvg_shape_get_stroke_dash", paint.w(), out, out + 4, out + 8).toInt() != 0) return Float.NaN
            return getFloat(out, 2)
        } finally {
            jsFree(out)
        }
    }

    actual fun shapeSetStrokeCap(paint: Long, cap: Int): Int = c2("tvg_shape_set_stroke_cap", paint.w(), cap.toDouble()).toInt()

    actual fun shapeGetStrokeCap(paint: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_stroke_cap", paint.w(), pointer).toInt() != 0) -1 else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetStrokeJoin(paint: Long, join: Int): Int = c2("tvg_shape_set_stroke_join", paint.w(), join.toDouble()).toInt()

    actual fun shapeGetStrokeJoin(paint: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_stroke_join", paint.w(), pointer).toInt() != 0) -1 else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetStrokeMiterLimit(paint: Long, miterLimit: Float): Int =
        c2("tvg_shape_set_stroke_miterlimit", paint.w(), miterLimit.toDouble()).toInt()

    actual fun shapeGetStrokeMiterLimit(paint: Long): Float {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_stroke_miterlimit", paint.w(), pointer).toInt() != 0) Float.NaN else getFloat(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetTrimPath(paint: Long, begin: Float, end: Float, simultaneous: Boolean): Int =
        c4("tvg_shape_set_trimpath", paint.w(), begin.toDouble(), end.toDouble(), if (simultaneous) 1.0 else 0.0).toInt()

    actual fun shapeSetFillColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int =
        c5("tvg_shape_set_fill_color", paint.w(), r.toDouble(), g.toDouble(), b.toDouble(), a.toDouble()).toInt()

    actual fun shapeGetFillColor(paint: Long): Long {
        val pointer = allocBytes(4)
        try {
            if (c5("tvg_shape_get_fill_color", paint.w(), pointer, pointer + 1, pointer + 2, pointer + 3).toInt() != 0) return -1L
            return (jsGetU8(pointer).toLong() shl 24) or
                (jsGetU8(pointer + 1).toLong() shl 16) or
                (jsGetU8(pointer + 2).toLong() shl 8) or
                jsGetU8(pointer + 3).toLong()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetFillRule(paint: Long, rule: Int): Int = c2("tvg_shape_set_fill_rule", paint.w(), rule.toDouble()).toInt()

    actual fun shapeGetFillRule(paint: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_fill_rule", paint.w(), pointer).toInt() != 0) -1 else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun shapeSetPaintOrder(paint: Long, strokeFirst: Boolean): Int =
        c2("tvg_shape_set_paint_order", paint.w(), if (strokeFirst) 1.0 else 0.0).toInt()

    actual fun shapeSetGradient(paint: Long, gradient: Long): Int = c2("tvg_shape_set_gradient", paint.w(), gradient.w()).toInt()

    actual fun shapeGetGradient(paint: Long): Long {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_shape_get_gradient", paint.w(), pointer).toInt() != 0) 0L else readPointer(pointer)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun linearGradientNew(): Long = c0("tvg_linear_gradient_new").pointer()
    actual fun radialGradientNew(): Long = c0("tvg_radial_gradient_new").pointer()
    actual fun conicGradientNew(): Long = c0("tvg_conic_gradient_new").pointer()

    actual fun linearGradientSet(gradient: Long, values: FloatArray): Int =
        c5("tvg_linear_gradient_set", gradient.w(), values[0].toDouble(), values[1].toDouble(), values[2].toDouble(), values[3].toDouble()).toInt()

    actual fun linearGradientGet(gradient: Long, values: FloatArray): Int {
        val pointer = allocBytes(16)
        try {
            val result = c2("tvg_linear_gradient_get", gradient.w(), pointer).toInt()
            if (result == 0) for (i in 0 until 4) values[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun radialGradientSet(gradient: Long, values: FloatArray): Int =
        c7("tvg_radial_gradient_set", gradient.w(), values[0].toDouble(), values[1].toDouble(), values[2].toDouble(), values[3].toDouble(), values[4].toDouble(), values[5].toDouble()).toInt()

    actual fun radialGradientGet(gradient: Long, values: FloatArray): Int {
        val pointer = allocBytes(24)
        try {
            val result = c2("tvg_radial_gradient_get", gradient.w(), pointer).toInt()
            if (result == 0) for (i in 0 until 6) values[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun conicGradientSet(gradient: Long, values: FloatArray): Int =
        c4("tvg_conic_gradient_set", gradient.w(), values[0].toDouble(), values[1].toDouble(), values[2].toDouble()).toInt()

    actual fun conicGradientGet(gradient: Long, values: FloatArray): Int {
        val pointer = allocBytes(12)
        try {
            val result = c2("tvg_conic_gradient_get", gradient.w(), pointer).toInt()
            if (result == 0) for (i in 0 until 3) values[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun gradientSetColorStops(gradient: Long, stops: FloatArray): Int {
        val count = stops.size / 5
        if (count == 0) return 1
        // Tvg_Color_Stop is { float offset; uint8_t r, g, b, a; } (8 bytes),
        // not five floats. Build the packed struct array the C API expects.
        val pointer = allocBytes(count * 8)
        try {
            for (index in 0 until count) {
                val base = pointer + index * 8.0
                setFloat(base, 0, stops[index * 5])
                jsSetU8(base + 4, stops[index * 5 + 1].toInt() and 0xFF)
                jsSetU8(base + 5, stops[index * 5 + 2].toInt() and 0xFF)
                jsSetU8(base + 6, stops[index * 5 + 3].toInt() and 0xFF)
                jsSetU8(base + 7, stops[index * 5 + 4].toInt() and 0xFF)
            }
            return c3("tvg_gradient_set_color_stops", gradient.w(), pointer, count.toDouble()).toInt()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun gradientGetColorStops(gradient: Long): FloatArray {
        val out = allocBytes(8)
        try {
            if (c3("tvg_gradient_get_color_stops", gradient.w(), out, out + 4).toInt() != 0) return FloatArray(0)
            val stops = readPointer(out).toDouble()
            val count = getInt(out, 1)
            if (stops == 0.0 || count == 0) return FloatArray(0)
            return FloatArray(count * 5) { index ->
                val base = stops + (index / 5) * 8.0
                when (index % 5) {
                    0 -> getFloat(base, 0)
                    1 -> jsGetU8(base + 4).toFloat()
                    2 -> jsGetU8(base + 5).toFloat()
                    3 -> jsGetU8(base + 6).toFloat()
                    else -> jsGetU8(base + 7).toFloat()
                }
            }
        } finally {
            jsFree(out)
        }
    }

    actual fun gradientSetSpread(gradient: Long, spread: Int): Int = c2("tvg_gradient_set_spread", gradient.w(), spread.toDouble()).toInt()

    actual fun gradientGetSpread(gradient: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_gradient_get_spread", gradient.w(), pointer).toInt() != 0) -1 else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun gradientSetTransform(gradient: Long, matrix: FloatArray): Int {
        val pointer = writeFloats(matrix)
        try {
            return c2("tvg_gradient_set_transform", gradient.w(), pointer).toInt()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun gradientGetTransform(gradient: Long, matrix: FloatArray): Int {
        val pointer = allocBytes(36)
        try {
            val result = c2("tvg_gradient_get_transform", gradient.w(), pointer).toInt()
            if (result == 0) for (i in matrix.indices) matrix[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun gradientGetType(gradient: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_gradient_get_type", gradient.w(), pointer).toInt() != 0) -1 else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun gradientDuplicate(gradient: Long): Long = c1("tvg_gradient_duplicate", gradient.w()).pointer()
    actual fun gradientDel(gradient: Long): Int = c1("tvg_gradient_del", gradient.w()).toInt()

    actual fun pictureNew(): Long = c0("tvg_picture_new").pointer()

    actual fun pictureLoad(picture: Long, path: String): Int = withCString(path) { pointer ->
        c2("tvg_picture_load", picture.w(), pointer).toInt()
    }

    actual fun pictureLoadData(picture: Long, data: ByteArray, mimeType: String?, resourcePath: String?, copy: Boolean): Int {
        if (data.isEmpty()) return 1
        val dataPointer = allocBytes(data.size)
        jsWriteBytesBase64(dataPointer, encodeBase64(data))
        return try {
            withCStrings(mimeType, resourcePath) { mime, resource ->
                c6(
                    "tvg_picture_load_data", picture.w(), dataPointer, data.size.toDouble(),
                    mime, resource, if (copy) 1.0 else 0.0,
                ).toInt()
            }
        } finally {
            jsFree(dataPointer)
        }
    }

    actual fun pictureLoadRaw(picture: Long, pixels: IntArray, width: Int, height: Int, colorspace: Int, copy: Boolean): Int {
        val bytes = pixels.toBytes()
        val pointer = allocBytes(bytes.size)
        jsWriteBytesBase64(pointer, encodeBase64(bytes))
        return try {
            c6(
                "tvg_picture_load_raw", picture.w(), pointer, width.toDouble(),
                height.toDouble(), colorspace.toDouble(), if (copy) 1.0 else 0.0,
            ).toInt()
        } finally {
            jsFree(pointer)
        }
    }

    actual fun pictureSetSize(picture: Long, width: Float, height: Float): Int =
        c3("tvg_picture_set_size", picture.w(), width.toDouble(), height.toDouble()).toInt()

    actual fun pictureGetSize(picture: Long, size: FloatArray): Int {
        val pointer = allocBytes(8)
        try {
            val result = c2("tvg_picture_get_size", picture.w(), pointer).toInt()
            if (result == 0) {
                size[0] = getFloat(pointer, 0)
                size[1] = getFloat(pointer, 1)
            }
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun pictureSetOrigin(picture: Long, x: Float, y: Float): Int =
        c3("tvg_picture_set_origin", picture.w(), x.toDouble(), y.toDouble()).toInt()

    actual fun pictureGetOrigin(picture: Long, origin: FloatArray): Int {
        val pointer = allocBytes(8)
        try {
            val result = c2("tvg_picture_get_origin", picture.w(), pointer).toInt()
            if (result == 0) {
                origin[0] = getFloat(pointer, 0)
                origin[1] = getFloat(pointer, 1)
            }
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun pictureGetPaint(picture: Long, id: Int): Long =
        c2("tvg_picture_get_paint", picture.w(), id.toDouble()).pointer()

    actual fun pictureSetFilter(picture: Long, method: Int): Int =
        c2("tvg_picture_set_filter", picture.w(), method.toDouble()).toInt()

    actual fun pictureSetAccessible(picture: Long, accessible: Boolean): Int =
        c2("tvg_picture_set_accessible", picture.w(), if (accessible) 1.0 else 0.0).toInt()

    actual fun sceneNew(): Long = c0("tvg_scene_new").pointer()
    actual fun sceneAdd(scene: Long, paint: Long): Int = c2("tvg_scene_add", scene.w(), paint.w()).toInt()
    actual fun sceneInsert(scene: Long, target: Long, at: Long): Int = c3("tvg_scene_insert", scene.w(), target.w(), at.w()).toInt()
    actual fun sceneRemove(scene: Long, paint: Long): Int = c2("tvg_scene_remove", scene.w(), paint.w()).toInt()
    actual fun sceneClearEffects(scene: Long): Int = c1("tvg_scene_clear_effects", scene.w()).toInt()

    actual fun sceneAddGaussianBlur(scene: Long, sigma: Double, direction: Int, border: Int, quality: Int): Int =
        c5("tvg_scene_add_effect_gaussian_blur", scene.w(), sigma, direction.toDouble(), border.toDouble(), quality.toDouble()).toInt()

    actual fun sceneAddMotionBlur(scene: Long, distance: Double, angle: Double, quality: Int): Int =
        c4("tvg_scene_add_effect_motion_blur", scene.w(), distance, angle, quality.toDouble()).toInt()

    actual fun sceneAddDropShadow(
        scene: Long,
        r: Int, g: Int, b: Int, a: Int,
        angle: Double,
        distance: Double,
        sigma: Double,
        quality: Int,
    ): Int = c9(
        "tvg_scene_add_effect_drop_shadow", scene.w(), r.toDouble(), g.toDouble(), b.toDouble(), a.toDouble(),
        angle, distance, sigma, quality.toDouble(),
    ).toInt()

    actual fun sceneAddFill(scene: Long, r: Int, g: Int, b: Int, a: Int): Int =
        c5("tvg_scene_add_effect_fill", scene.w(), r.toDouble(), g.toDouble(), b.toDouble(), a.toDouble()).toInt()

    actual fun sceneAddTint(
        scene: Long,
        blackR: Int, blackG: Int, blackB: Int,
        whiteR: Int, whiteG: Int, whiteB: Int,
        intensity: Double,
    ): Int = c8(
        "tvg_scene_add_effect_tint", scene.w(),
        blackR.toDouble(), blackG.toDouble(), blackB.toDouble(),
        whiteR.toDouble(), whiteG.toDouble(), whiteB.toDouble(), intensity,
    ).toInt()

    actual fun sceneAddTritone(
        scene: Long,
        shadowR: Int, shadowG: Int, shadowB: Int,
        midtoneR: Int, midtoneG: Int, midtoneB: Int,
        highlightR: Int, highlightG: Int, highlightB: Int,
        blend: Int,
    ): Int = c11(
        "tvg_scene_add_effect_tritone", scene.w(),
        shadowR.toDouble(), shadowG.toDouble(), shadowB.toDouble(),
        midtoneR.toDouble(), midtoneG.toDouble(), midtoneB.toDouble(),
        highlightR.toDouble(), highlightG.toDouble(), highlightB.toDouble(),
        blend.toDouble(),
    ).toInt()

    actual fun textNew(): Long = c0("tvg_text_new").pointer()

    actual fun textSetFont(text: Long, name: String): Int = withCString(name) { pointer ->
        c2("tvg_text_set_font", text.w(), pointer).toInt()
    }

    actual fun textSetSize(text: Long, size: Float): Int = c2("tvg_text_set_size", text.w(), size.toDouble()).toInt()

    actual fun textSetText(text: Long, value: String): Int = withCString(value) { pointer ->
        c2("tvg_text_set_text", text.w(), pointer).toInt()
    }

    actual fun textGetText(text: Long): String =
        jsReadUtf8(c1("tvg_text_get_text", text.w()))

    actual fun textAlign(text: Long, x: Float, y: Float): Int =
        c3("tvg_text_align", text.w(), x.toDouble(), y.toDouble()).toInt()

    actual fun textLayout(text: Long, width: Float, height: Float): Int =
        c3("tvg_text_layout", text.w(), width.toDouble(), height.toDouble()).toInt()

    actual fun textWrapMode(text: Long, mode: Int): Int = c2("tvg_text_wrap_mode", text.w(), mode.toDouble()).toInt()
    actual fun textLineCount(text: Long): Int = c1("tvg_text_line_count", text.w()).toInt()
    actual fun textSpacing(text: Long, letter: Float, line: Float): Int =
        c3("tvg_text_spacing", text.w(), letter.toDouble(), line.toDouble()).toInt()

    actual fun textSetItalic(text: Long, shear: Float): Int = c2("tvg_text_set_italic", text.w(), shear.toDouble()).toInt()

    actual fun textSetOutline(text: Long, width: Float, r: Int, g: Int, b: Int): Int =
        c5("tvg_text_set_outline", text.w(), width.toDouble(), r.toDouble(), g.toDouble(), b.toDouble()).toInt()

    actual fun textSetColor(text: Long, r: Int, g: Int, b: Int): Int =
        c4("tvg_text_set_color", text.w(), r.toDouble(), g.toDouble(), b.toDouble()).toInt()

    actual fun textSetGradient(text: Long, gradient: Long): Int =
        c2("tvg_text_set_gradient", text.w(), gradient.w()).toInt()

    actual fun textGetMetrics(text: Long, metrics: FloatArray): Int {
        val pointer = allocBytes(16)
        try {
            val result = c2("tvg_text_get_text_metrics", text.w(), pointer).toInt()
            if (result == 0) for (i in 0 until 4) metrics[i] = getFloat(pointer, i)
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun textGetGlyphMetrics(text: Long, ch: String, metrics: FloatArray): String? {
        val pointer = allocBytes(24)
        val next = allocBytes(4)
        return try {
            val result = withCString(ch) { chPointer ->
                c4("tvg_text_get_glyph_metrics", text.w(), chPointer, pointer, next).toInt()
            }
            if (result != 0) return null
            for (i in 0 until 6) metrics[i] = getFloat(pointer, i)
            jsReadUtf8(readPointer(next).toDouble())
        } finally {
            jsFree(pointer)
            jsFree(next)
        }
    }

    actual fun textGetLength(text: Long): Int = c1("tvg_text_get_length", text.w()).toInt()

    actual fun fontLoad(path: String): Int = withCString(path) { pointer ->
        c1("tvg_font_load", pointer).toInt()
    }

    actual fun fontLoadData(name: String, data: ByteArray, mimeType: String?, copy: Boolean): Int {
        if (data.isEmpty()) return 1
        val dataPointer = allocBytes(data.size)
        jsWriteBytesBase64(dataPointer, encodeBase64(data))
        return try {
            withCString(name) { namePointer ->
                withCStrings(mimeType, null) { mime, _ ->
                    c5(
                        "tvg_font_load_data", namePointer, dataPointer, data.size.toDouble(),
                        mime, if (copy) 1.0 else 0.0,
                    ).toInt()
                }
            }
        } finally {
            jsFree(dataPointer)
        }
    }

    actual fun fontUnload(path: String): Int = withCString(path) { pointer ->
        c1("tvg_font_unload", pointer).toInt()
    }

    actual fun saverNew(): Long = c0("tvg_saver_new").pointer()

    actual fun saverSavePaint(saver: Long, paint: Long, path: String, quality: Int): Int = withCString(path) { pointer ->
        c4("tvg_saver_save_paint", saver.w(), paint.w(), pointer, quality.toDouble()).toInt()
    }

    actual fun saverSaveAnimation(saver: Long, animation: Long, path: String, quality: Int, fps: Int): Int = withCString(path) { pointer ->
        c5("tvg_saver_save_animation", saver.w(), animation.w(), pointer, quality.toDouble(), fps.toDouble()).toInt()
    }

    actual fun saverSync(saver: Long): Int = c1("tvg_saver_sync", saver.w()).toInt()
    actual fun saverDel(saver: Long): Int = c1("tvg_saver_del", saver.w()).toInt()

    actual fun animationNew(): Long = c0("tvg_animation_new").pointer()
    actual fun animationSetFrame(animation: Long, frame: Float): Int =
        c2("tvg_animation_set_frame", animation.w(), frame.toDouble()).toInt()

    actual fun animationGetPicture(animation: Long): Long = c1("tvg_animation_get_picture", animation.w()).pointer()

    actual fun animationGetFrame(animation: Long): Float {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_animation_get_frame", animation.w(), pointer).toInt() != 0) Float.NaN else getFloat(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun animationGetTotalFrame(animation: Long): Float {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_animation_get_total_frame", animation.w(), pointer).toInt() != 0) Float.NaN else getFloat(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun animationGetDuration(animation: Long): Float {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_animation_get_duration", animation.w(), pointer).toInt() != 0) Float.NaN else getFloat(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun animationSetSegment(animation: Long, begin: Float, end: Float): Int =
        c3("tvg_animation_set_segment", animation.w(), begin.toDouble(), end.toDouble()).toInt()

    actual fun animationGetSegment(animation: Long, segment: FloatArray): Int {
        val pointer = allocBytes(8)
        try {
            val result = c2("tvg_animation_get_segment", animation.w(), pointer).toInt()
            if (result == 0) {
                segment[0] = getFloat(pointer, 0)
                segment[1] = getFloat(pointer, 1)
            }
            return result
        } finally {
            jsFree(pointer)
        }
    }

    actual fun animationDel(animation: Long): Int = c1("tvg_animation_del", animation.w()).toInt()

    actual fun lottieAnimationNew(): Long = c0("tvg_lottie_animation_new").pointer()

    actual fun lottieGenSlot(animation: Long, slot: String): Int = withCString(slot) { pointer ->
        c2("tvg_lottie_animation_gen_slot", animation.w(), pointer).toInt()
    }

    actual fun lottieApplySlot(animation: Long, id: Int): Int =
        c2("tvg_lottie_animation_apply_slot", animation.w(), id.toDouble()).toInt()

    actual fun lottieDelSlot(animation: Long, id: Int): Int =
        c2("tvg_lottie_animation_del_slot", animation.w(), id.toDouble()).toInt()

    actual fun lottieSetMarker(animation: Long, marker: String): Int = withCString(marker) { pointer ->
        c2("tvg_lottie_animation_set_marker", animation.w(), pointer).toInt()
    }

    actual fun lottieGetMarkersCount(animation: Long): Int {
        val pointer = allocBytes(4)
        try {
            return if (c2("tvg_lottie_animation_get_markers_cnt", animation.w(), pointer).toInt() != 0) -1
            else getInt(pointer, 0)
        } finally {
            jsFree(pointer)
        }
    }

    actual fun lottieGetMarkerInfo(animation: Long, index: Int, info: FloatArray): String? {
        val pointer = allocBytes(12)
        return try {
            val result = c5(
                "tvg_lottie_animation_get_marker_info", animation.w(), index.toDouble(),
                pointer, pointer + 4, pointer + 8,
            ).toInt()
            if (result != 0) return null
            info[0] = getFloat(pointer, 1)
            info[1] = getFloat(pointer, 2)
            jsReadUtf8(readPointer(pointer).toDouble())
        } finally {
            jsFree(pointer)
        }
    }

    actual fun lottieTween(animation: Long, from: Float, to: Float, progress: Float): Int =
        c4("tvg_lottie_animation_tween", animation.w(), from.toDouble(), to.toDouble(), progress.toDouble()).toInt()

    actual fun lottieTweenTo(animation: Long, to: Float): Int =
        c2("tvg_lottie_animation_tween_to", animation.w(), to.toDouble()).toInt()

    actual fun lottieTweenGo(animation: Long, progress: Float): Int =
        c2("tvg_lottie_animation_tween_go", animation.w(), progress.toDouble()).toInt()

    actual fun lottieSetQuality(animation: Long, quality: Int): Int =
        c2("tvg_lottie_animation_set_quality", animation.w(), quality.toDouble()).toInt()

    actual fun lottieExpressionsSupported(): Boolean =
        c0("tvg_lottie_animation_expressions_supported").toInt() != 0

    actual fun lottieSetVolume(animation: Long, volume: Float): Int =
        c2("tvg_lottie_animation_set_volume", animation.w(), volume.toDouble()).toInt()

    actual fun lottieGetVolume(animation: Long): Float =
        c1("tvg_lottie_animation_get_volume", animation.w()).toFloat()

    actual fun accessorNew(): Long = c0("tvg_accessor_new").pointer()
    actual fun accessorDel(accessor: Long): Int = c1("tvg_accessor_del", accessor.w()).toInt()

    actual fun accessorSet(accessor: Long, paint: Long, callback: (Long) -> Boolean): Int =
        jsAccessorSet(accessor.w(), paint.w()) { callback(it.toLong()) }.toInt()

    actual fun accessorGenerateId(name: String): Int = withCString(name) { pointer ->
        c1("tvg_accessor_generate_id", pointer).toInt()
    }

    actual fun accessorGetName(accessor: Long, id: Int): String? {
        val pointer = c2("tvg_accessor_get_name", accessor.w(), id.toDouble())
        return if (pointer.toInt() == 0) null else jsReadUtf8(pointer)
    }
}
