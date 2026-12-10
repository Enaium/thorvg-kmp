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

@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package cn.enaium.thorvg

import cnames.structs.*
import kotlinx.cinterop.*
import thorvg.*

private fun Long.asCanvas(): CPointer<_Tvg_Canvas>? = if (this == 0L) null else toCPointer()
private fun Long.asPaint(): CPointer<_Tvg_Paint>? = if (this == 0L) null else toCPointer()
private fun Long.asGradient(): CPointer<_Tvg_Gradient>? = if (this == 0L) null else toCPointer()
private fun Long.asAnimation(): CPointer<_Tvg_Animation>? = if (this == 0L) null else toCPointer()
private fun Long.asSaver(): CPointer<_Tvg_Saver>? = if (this == 0L) null else toCPointer()
private fun Long.asAccessor(): CPointer<_Tvg_Accessor>? = if (this == 0L) null else toCPointer()

private fun CPointer<*>?.toHandle(): Long = this?.rawValue?.toLong() ?: 0L

private inline fun <T> onUInt(block: (CPointer<UIntVar>) -> T): T = memScoped {
    block(alloc<UIntVar>().ptr)
}

internal actual object TvgBridge {

    actual fun engineInit(threads: Int): Int = tvg_engine_init(threads.toUInt()).toInt()

    actual fun engineTerm(): Int = tvg_engine_term().toInt()

    actual fun engineVersion(): String = memScoped {
        val major = alloc<UIntVar>()
        val minor = alloc<UIntVar>()
        val micro = alloc<UIntVar>()
        val version = alloc<CPointerVar<ByteVar>>()
        val result = tvg_engine_version(major.ptr, minor.ptr, micro.ptr, version.ptr)
        if (result.toInt() != 0) "" else version.value?.toKString() ?: ""
    }

    actual fun bufferAlloc(bytes: Int): Long {
        if (bytes <= 0) return 0L
        val pointer = nativeHeap.allocArray<ByteVar>(bytes)
        for (i in 0 until bytes) pointer[i] = 0.toByte()
        return pointer.toHandle()
    }

    actual fun bufferFree(pointer: Long) {
        if (pointer == 0L) return
        nativeHeap.free(pointer.toCPointer<ByteVar>()!!)
    }

    actual fun bufferRead(pointer: Long, destination: IntArray, count: Int) {
        val source = pointer.toCPointer<IntVar>() ?: return
        for (i in 0 until count) destination[i] = source[i]
    }

    actual fun bufferWrite(pointer: Long, source: IntArray, count: Int) {
        val destination = pointer.toCPointer<IntVar>() ?: return
        for (i in 0 until count) destination[i] = source[i]
    }

    actual fun swCanvasCreate(option: Int): Long =
        tvg_swcanvas_create(option.toUInt()).toHandle()

    actual fun swCanvasSetTarget(canvas: Long, buffer: Long, stride: Int, width: Int, height: Int, colorspace: Int): Int =
        tvg_swcanvas_set_target(
            canvas.asCanvas(),
            buffer.toCPointer<UIntVar>(),
            stride.toUInt(),
            width.toUInt(),
            height.toUInt(),
            colorspace.toUInt(),
        ).toInt()

    actual fun canvasDestroy(canvas: Long): Int = tvg_canvas_destroy(canvas.asCanvas()).toInt()
    actual fun canvasAdd(canvas: Long, paint: Long): Int = tvg_canvas_add(canvas.asCanvas(), paint.asPaint()).toInt()
    actual fun canvasInsert(canvas: Long, target: Long, at: Long): Int =
        tvg_canvas_insert(canvas.asCanvas(), target.asPaint(), at.asPaint()).toInt()

    actual fun canvasRemove(canvas: Long, paint: Long): Int =
        tvg_canvas_remove(canvas.asCanvas(), paint.asPaint()).toInt()

    actual fun canvasUpdate(canvas: Long): Int = tvg_canvas_update(canvas.asCanvas()).toInt()
    actual fun canvasDraw(canvas: Long, clear: Boolean): Int = tvg_canvas_draw(canvas.asCanvas(), clear).toInt()
    actual fun canvasSync(canvas: Long): Int = tvg_canvas_sync(canvas.asCanvas()).toInt()
    actual fun canvasDirtyRegionsCount(canvas: Long): Int =
        tvg_canvas_get_dirty_regions_cnt(canvas.asCanvas()).toInt()

    actual fun canvasDirtyRegions(canvas: Long, regions: IntArray): Int = memScoped {
        val count = regions.size / 4
        if (count == 0) return 0
        val output = allocArray<Tvg_Region>(count)
        val result = tvg_canvas_get_dirty_regions(canvas.asCanvas(), output, count.toUInt())
        if (result.toInt() == 0) {
            for (i in 0 until count) {
                regions[i * 4] = output[i].xMin
                regions[i * 4 + 1] = output[i].yMin
                regions[i * 4 + 2] = output[i].xMax
                regions[i * 4 + 3] = output[i].yMax
            }
        }
        result.toInt()
    }

    actual fun canvasSetViewport(canvas: Long, x: Int, y: Int, w: Int, h: Int): Int =
        tvg_canvas_set_viewport(canvas.asCanvas(), x, y, w, h).toInt()

    actual fun paintRel(paint: Long): Int = tvg_paint_rel(paint.asPaint()).toInt()
    actual fun paintRef(paint: Long): Int = tvg_paint_ref(paint.asPaint()).toInt()
    actual fun paintUnref(paint: Long, free: Boolean): Int = tvg_paint_unref(paint.asPaint(), free).toInt()
    actual fun paintGetRef(paint: Long): Int = tvg_paint_get_ref(paint.asPaint()).toInt()
    actual fun paintSetVisible(paint: Long, visible: Boolean): Int = tvg_paint_set_visible(paint.asPaint(), visible).toInt()
    actual fun paintGetVisible(paint: Long): Boolean = tvg_paint_get_visible(paint.asPaint())
    actual fun paintSetId(paint: Long, id: Int): Int = tvg_paint_set_id(paint.asPaint(), id.toUInt()).toInt()
    actual fun paintGetId(paint: Long): Int = tvg_paint_get_id(paint.asPaint()).toInt()
    actual fun paintSetOpacity(paint: Long, opacity: Int): Int =
        tvg_paint_set_opacity(paint.asPaint(), opacity.toUByte()).toInt()

    actual fun paintGetOpacity(paint: Long): Int = memScoped {
        val value = alloc<UByteVar>()
        if (tvg_paint_get_opacity(paint.asPaint(), value.ptr).toInt() != 0) -1 else value.value.toInt()
    }

    actual fun paintScale(paint: Long, factor: Float): Int = tvg_paint_scale(paint.asPaint(), factor).toInt()
    actual fun paintRotate(paint: Long, degrees: Float): Int = tvg_paint_rotate(paint.asPaint(), degrees).toInt()
    actual fun paintTranslate(paint: Long, x: Float, y: Float): Int = tvg_paint_translate(paint.asPaint(), x, y).toInt()

    actual fun paintSetTransform(paint: Long, matrix: FloatArray): Int = memScoped {
        val m = alloc<Tvg_Matrix>()
        m.e11 = matrix[0]; m.e12 = matrix[1]; m.e13 = matrix[2]
        m.e21 = matrix[3]; m.e22 = matrix[4]; m.e23 = matrix[5]
        m.e31 = matrix[6]; m.e32 = matrix[7]; m.e33 = matrix[8]
        tvg_paint_set_transform(paint.asPaint(), m.ptr).toInt()
    }

    actual fun paintGetTransform(paint: Long, matrix: FloatArray): Int = memScoped {
        val m = alloc<Tvg_Matrix>()
        val result = tvg_paint_get_transform(paint.asPaint(), m.ptr)
        if (result.toInt() == 0) {
            matrix[0] = m.e11; matrix[1] = m.e12; matrix[2] = m.e13
            matrix[3] = m.e21; matrix[4] = m.e22; matrix[5] = m.e23
            matrix[6] = m.e31; matrix[7] = m.e32; matrix[8] = m.e33
        }
        result.toInt()
    }

    actual fun paintDuplicate(paint: Long): Long = tvg_paint_duplicate(paint.asPaint()).toHandle()
    actual fun paintIntersects(paint: Long, x: Int, y: Int, w: Int, h: Int): Boolean =
        tvg_paint_intersects(paint.asPaint(), x, y, w, h)

    actual fun paintIntersectsRegion(paint: Long, x: Int, y: Int, w: Int, h: Int, visibleOnly: Boolean): Boolean =
        tvg_paint_intersects_region(paint.asPaint(), x, y, w, h, visibleOnly)

    actual fun paintGetAabb(paint: Long, bounds: FloatArray): Int = memScoped {
        val x = alloc<FloatVar>()
        val y = alloc<FloatVar>()
        val w = alloc<FloatVar>()
        val h = alloc<FloatVar>()
        val result = tvg_paint_get_aabb(paint.asPaint(), x.ptr, y.ptr, w.ptr, h.ptr)
        if (result.toInt() == 0) {
            bounds[0] = x.value; bounds[1] = y.value; bounds[2] = w.value; bounds[3] = h.value
        }
        result.toInt()
    }

    actual fun paintGetObb(paint: Long, points: FloatArray): Int = memScoped {
        val output = allocArray<Tvg_Point>(4)
        val result = tvg_paint_get_obb(paint.asPaint(), output)
        if (result.toInt() == 0) {
            for (i in 0 until 4) {
                points[i * 2] = output[i].x
                points[i * 2 + 1] = output[i].y
            }
        }
        result.toInt()
    }

    actual fun paintSetMaskMethod(paint: Long, target: Long, method: Int): Int =
        tvg_paint_set_mask_method(paint.asPaint(), target.asPaint(), method.toUInt()).toInt()

    actual fun paintGetMaskMethod(paint: Long, target: Long): Int = onUInt { value ->
        val result = tvg_paint_get_mask_method(paint.asPaint(), target.asPaint(), value)
        if (result.toInt() != 0) -1 else value[0].toInt()
    }

    actual fun paintSetClip(paint: Long, clipper: Long): Int =
        tvg_paint_set_clip(paint.asPaint(), clipper.asPaint()).toInt()

    actual fun paintGetClip(paint: Long): Long = tvg_paint_get_clip(paint.asPaint()).toHandle()
    actual fun paintGetParent(paint: Long): Long = tvg_paint_get_parent(paint.asPaint()).toHandle()
    actual fun paintGetType(paint: Long): Int = onUInt { value ->
        val result = tvg_paint_get_type(paint.asPaint(), value)
        if (result.toInt() != 0) -1 else value[0].toInt()
    }

    actual fun paintSetBlendMethod(paint: Long, method: Int): Int =
        tvg_paint_set_blend_method(paint.asPaint(), method.toUInt()).toInt()

    actual fun paintSetData(paint: Long, data: Long): Int =
        tvg_paint_set_data(paint.asPaint(), if (data == 0L) null else data.toCPointer<ByteVar>()).toInt()

    actual fun paintGetData(paint: Long): Long = tvg_paint_get_data(paint.asPaint()).toHandle()

    actual fun shapeNew(): Long = tvg_shape_new().toHandle()
    actual fun shapeReset(paint: Long): Int = tvg_shape_reset(paint.asPaint()).toInt()
    actual fun shapeMoveTo(paint: Long, x: Float, y: Float): Int = tvg_shape_move_to(paint.asPaint(), x, y).toInt()
    actual fun shapeLineTo(paint: Long, x: Float, y: Float): Int = tvg_shape_line_to(paint.asPaint(), x, y).toInt()

    actual fun shapeCubicTo(paint: Long, cx1: Float, cy1: Float, cx2: Float, cy2: Float, x: Float, y: Float): Int =
        tvg_shape_cubic_to(paint.asPaint(), cx1, cy1, cx2, cy2, x, y).toInt()

    actual fun shapeClose(paint: Long): Int = tvg_shape_close(paint.asPaint()).toInt()

    actual fun shapeAppendRect(paint: Long, x: Float, y: Float, w: Float, h: Float, rx: Float, ry: Float, clockwise: Boolean): Int =
        tvg_shape_append_rect(paint.asPaint(), x, y, w, h, rx, ry, clockwise).toInt()

    actual fun shapeAppendCircle(paint: Long, cx: Float, cy: Float, rx: Float, ry: Float, clockwise: Boolean): Int =
        tvg_shape_append_circle(paint.asPaint(), cx, cy, rx, ry, clockwise).toInt()

    actual fun shapeAppendPath(paint: Long, commands: ByteArray, points: FloatArray): Int = memScoped {
        if (commands.isEmpty()) return 1
        val cmds = allocArray<UByteVar>(commands.size)
        for (i in commands.indices) cmds[i] = commands[i].toUByte()
        val pts = allocArray<Tvg_Point>(points.size / 2)
        for (i in 0 until points.size / 2) {
            pts[i].x = points[i * 2]
            pts[i].y = points[i * 2 + 1]
        }
        tvg_shape_append_path(
            paint.asPaint(),
            cmds,
            commands.size.toUInt(),
            pts,
            (points.size / 2).toUInt(),
        ).toInt()
    }

    actual fun shapeGetPathCommands(paint: Long): ByteArray = memScoped {
        val cmds = alloc<kotlinx.cinterop.CPointerVar<UByteVar>>()
        val cmdsCnt = alloc<UIntVar>()
        val pts = alloc<CPointerVar<Tvg_Point>>()
        val ptsCnt = alloc<UIntVar>()
        val result = tvg_shape_get_path(paint.asPaint(), cmds.ptr, cmdsCnt.ptr, pts.ptr, ptsCnt.ptr)
        if (result.toInt() != 0) return ByteArray(0)
        val output = cmds.value ?: return ByteArray(0)
        ByteArray(cmdsCnt.value.toInt()) { output[it].toByte() }
    }

    actual fun shapeGetPathPoints(paint: Long): FloatArray = memScoped {
        val cmds = alloc<kotlinx.cinterop.CPointerVar<UByteVar>>()
        val cmdsCnt = alloc<UIntVar>()
        val pts = alloc<CPointerVar<Tvg_Point>>()
        val ptsCnt = alloc<UIntVar>()
        val result = tvg_shape_get_path(paint.asPaint(), cmds.ptr, cmdsCnt.ptr, pts.ptr, ptsCnt.ptr)
        if (result.toInt() != 0) return FloatArray(0)
        val output = pts.value ?: return FloatArray(0)
        FloatArray(ptsCnt.value.toInt() * 2) {
            if (it % 2 == 0) output[it / 2].x else output[it / 2].y
        }
    }

    actual fun shapeSetStrokeWidth(paint: Long, width: Float): Int =
        tvg_shape_set_stroke_width(paint.asPaint(), width).toInt()

    actual fun shapeGetStrokeWidth(paint: Long): Float = memScoped {
        val value = alloc<FloatVar>()
        if (tvg_shape_get_stroke_width(paint.asPaint(), value.ptr).toInt() != 0) Float.NaN else value.value
    }

    actual fun shapeSetStrokeColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int =
        tvg_shape_set_stroke_color(paint.asPaint(), r.toUByte(), g.toUByte(), b.toUByte(), a.toUByte()).toInt()

    actual fun shapeGetStrokeColor(paint: Long): Long = memScoped {
        val r = alloc<UByteVar>(); val g = alloc<UByteVar>()
        val b = alloc<UByteVar>(); val a = alloc<UByteVar>()
        val result = tvg_shape_get_stroke_color(paint.asPaint(), r.ptr, g.ptr, b.ptr, a.ptr)
        if (result.toInt() != 0) -1L
        else (r.value.toLong() shl 24) or (g.value.toLong() shl 16) or (b.value.toLong() shl 8) or a.value.toLong()
    }

    actual fun shapeSetStrokeGradient(paint: Long, gradient: Long): Int =
        tvg_shape_set_stroke_gradient(paint.asPaint(), gradient.asGradient()).toInt()

    actual fun shapeGetStrokeGradient(paint: Long): Long = memScoped {
        val gradient = alloc<CPointerVar<_Tvg_Gradient>>()
        if (tvg_shape_get_stroke_gradient(paint.asPaint(), gradient.ptr).toInt() != 0) 0L
        else gradient.value.toHandle()
    }

    actual fun shapeSetStrokeDash(paint: Long, dashes: FloatArray, offset: Float): Int = memScoped {
        if (dashes.isEmpty()) return tvg_shape_set_stroke_dash(paint.asPaint(), null, 0u, offset).toInt()
        val pattern = allocArray<FloatVar>(dashes.size)
        for (i in dashes.indices) pattern[i] = dashes[i]
        tvg_shape_set_stroke_dash(paint.asPaint(), pattern, dashes.size.toUInt(), offset).toInt()
    }

    actual fun shapeGetStrokeDash(paint: Long): FloatArray = memScoped {
        val pattern = alloc<CPointerVar<FloatVar>>()
        val count = alloc<UIntVar>()
        val offset = alloc<FloatVar>()
        val result = tvg_shape_get_stroke_dash(paint.asPaint(), pattern.ptr, count.ptr, offset.ptr)
        if (result.toInt() != 0) return FloatArray(0)
        val output = pattern.value ?: return FloatArray(0)
        FloatArray(count.value.toInt()) { output[it] }
    }

    actual fun shapeGetStrokeDashOffset(paint: Long): Float = memScoped {
        val pattern = alloc<CPointerVar<FloatVar>>()
        val count = alloc<UIntVar>()
        val offset = alloc<FloatVar>()
        if (tvg_shape_get_stroke_dash(paint.asPaint(), pattern.ptr, count.ptr, offset.ptr).toInt() != 0) Float.NaN
        else offset.value
    }

    actual fun shapeSetStrokeCap(paint: Long, cap: Int): Int =
        tvg_shape_set_stroke_cap(paint.asPaint(), cap.toUInt()).toInt()

    actual fun shapeGetStrokeCap(paint: Long): Int = onUInt { value ->
        if (tvg_shape_get_stroke_cap(paint.asPaint(), value).toInt() != 0) -1 else value[0].toInt()
    }

    actual fun shapeSetStrokeJoin(paint: Long, join: Int): Int =
        tvg_shape_set_stroke_join(paint.asPaint(), join.toUInt()).toInt()

    actual fun shapeGetStrokeJoin(paint: Long): Int = onUInt { value ->
        if (tvg_shape_get_stroke_join(paint.asPaint(), value).toInt() != 0) -1 else value[0].toInt()
    }

    actual fun shapeSetStrokeMiterLimit(paint: Long, miterLimit: Float): Int =
        tvg_shape_set_stroke_miterlimit(paint.asPaint(), miterLimit).toInt()

    actual fun shapeGetStrokeMiterLimit(paint: Long): Float = memScoped {
        val value = alloc<FloatVar>()
        if (tvg_shape_get_stroke_miterlimit(paint.asPaint(), value.ptr).toInt() != 0) Float.NaN else value.value
    }

    actual fun shapeSetTrimPath(paint: Long, begin: Float, end: Float, simultaneous: Boolean): Int =
        tvg_shape_set_trimpath(paint.asPaint(), begin, end, simultaneous).toInt()

    actual fun shapeSetFillColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int =
        tvg_shape_set_fill_color(paint.asPaint(), r.toUByte(), g.toUByte(), b.toUByte(), a.toUByte()).toInt()

    actual fun shapeGetFillColor(paint: Long): Long = memScoped {
        val r = alloc<UByteVar>(); val g = alloc<UByteVar>()
        val b = alloc<UByteVar>(); val a = alloc<UByteVar>()
        val result = tvg_shape_get_fill_color(paint.asPaint(), r.ptr, g.ptr, b.ptr, a.ptr)
        if (result.toInt() != 0) -1L
        else (r.value.toLong() shl 24) or (g.value.toLong() shl 16) or (b.value.toLong() shl 8) or a.value.toLong()
    }

    actual fun shapeSetFillRule(paint: Long, rule: Int): Int =
        tvg_shape_set_fill_rule(paint.asPaint(), rule.toUInt()).toInt()

    actual fun shapeGetFillRule(paint: Long): Int = onUInt { value ->
        if (tvg_shape_get_fill_rule(paint.asPaint(), value).toInt() != 0) -1 else value[0].toInt()
    }

    actual fun shapeSetPaintOrder(paint: Long, strokeFirst: Boolean): Int =
        tvg_shape_set_paint_order(paint.asPaint(), strokeFirst).toInt()

    actual fun shapeSetGradient(paint: Long, gradient: Long): Int =
        tvg_shape_set_gradient(paint.asPaint(), gradient.asGradient()).toInt()

    actual fun shapeGetGradient(paint: Long): Long = memScoped {
        val gradient = alloc<CPointerVar<_Tvg_Gradient>>()
        if (tvg_shape_get_gradient(paint.asPaint(), gradient.ptr).toInt() != 0) 0L
        else gradient.value.toHandle()
    }

    actual fun linearGradientNew(): Long = tvg_linear_gradient_new().toHandle()
    actual fun radialGradientNew(): Long = tvg_radial_gradient_new().toHandle()
    actual fun conicGradientNew(): Long = tvg_conic_gradient_new().toHandle()

    actual fun linearGradientSet(gradient: Long, values: FloatArray): Int =
        tvg_linear_gradient_set(gradient.asGradient(), values[0], values[1], values[2], values[3]).toInt()

    actual fun linearGradientGet(gradient: Long, values: FloatArray): Int = memScoped {
        val x1 = alloc<FloatVar>(); val y1 = alloc<FloatVar>()
        val x2 = alloc<FloatVar>(); val y2 = alloc<FloatVar>()
        val result = tvg_linear_gradient_get(gradient.asGradient(), x1.ptr, y1.ptr, x2.ptr, y2.ptr)
        if (result.toInt() == 0) {
            values[0] = x1.value; values[1] = y1.value; values[2] = x2.value; values[3] = y2.value
        }
        result.toInt()
    }

    actual fun radialGradientSet(gradient: Long, values: FloatArray): Int =
        tvg_radial_gradient_set(
            gradient.asGradient(),
            values[0], values[1], values[2], values[3], values[4], values[5],
        ).toInt()

    actual fun radialGradientGet(gradient: Long, values: FloatArray): Int = memScoped {
        val cx = alloc<FloatVar>(); val cy = alloc<FloatVar>(); val r = alloc<FloatVar>()
        val fx = alloc<FloatVar>(); val fy = alloc<FloatVar>(); val fr = alloc<FloatVar>()
        val result = tvg_radial_gradient_get(gradient.asGradient(), cx.ptr, cy.ptr, r.ptr, fx.ptr, fy.ptr, fr.ptr)
        if (result.toInt() == 0) {
            values[0] = cx.value; values[1] = cy.value; values[2] = r.value
            values[3] = fx.value; values[4] = fy.value; values[5] = fr.value
        }
        result.toInt()
    }

    actual fun conicGradientSet(gradient: Long, values: FloatArray): Int =
        tvg_conic_gradient_set(gradient.asGradient(), values[0], values[1], values[2]).toInt()

    actual fun conicGradientGet(gradient: Long, values: FloatArray): Int = memScoped {
        val cx = alloc<FloatVar>(); val cy = alloc<FloatVar>(); val angle = alloc<FloatVar>()
        val result = tvg_conic_gradient_get(gradient.asGradient(), cx.ptr, cy.ptr, angle.ptr)
        if (result.toInt() == 0) {
            values[0] = cx.value; values[1] = cy.value; values[2] = angle.value
        }
        result.toInt()
    }

    actual fun gradientSetColorStops(gradient: Long, stops: FloatArray): Int = memScoped {
        val count = stops.size / 5
        if (count == 0) return 1
        val output = allocArray<Tvg_Color_Stop>(count)
        for (i in 0 until count) {
            output[i].offset = stops[i * 5]
            output[i].r = stops[i * 5 + 1].toInt().toUByte()
            output[i].g = stops[i * 5 + 2].toInt().toUByte()
            output[i].b = stops[i * 5 + 3].toInt().toUByte()
            output[i].a = stops[i * 5 + 4].toInt().toUByte()
        }
        tvg_gradient_set_color_stops(gradient.asGradient(), output, count.toUInt()).toInt()
    }

    actual fun gradientGetColorStops(gradient: Long): FloatArray = memScoped {
        val stops = alloc<CPointerVar<Tvg_Color_Stop>>()
        val count = alloc<UIntVar>()
        val result = tvg_gradient_get_color_stops(gradient.asGradient(), stops.ptr, count.ptr)
        if (result.toInt() != 0) return FloatArray(0)
        val output = stops.value ?: return FloatArray(0)
        FloatArray(count.value.toInt() * 5) { index ->
            val stop = output[index / 5]
            when (index % 5) {
                0 -> stop.offset
                1 -> stop.r.toFloat()
                2 -> stop.g.toFloat()
                3 -> stop.b.toFloat()
                else -> stop.a.toFloat()
            }
        }
    }

    actual fun gradientSetSpread(gradient: Long, spread: Int): Int =
        tvg_gradient_set_spread(gradient.asGradient(), spread.toUInt()).toInt()

    actual fun gradientGetSpread(gradient: Long): Int = onUInt { value ->
        if (tvg_gradient_get_spread(gradient.asGradient(), value).toInt() != 0) -1 else value[0].toInt()
    }

    actual fun gradientSetTransform(gradient: Long, matrix: FloatArray): Int = memScoped {
        val m = alloc<Tvg_Matrix>()
        m.e11 = matrix[0]; m.e12 = matrix[1]; m.e13 = matrix[2]
        m.e21 = matrix[3]; m.e22 = matrix[4]; m.e23 = matrix[5]
        m.e31 = matrix[6]; m.e32 = matrix[7]; m.e33 = matrix[8]
        tvg_gradient_set_transform(gradient.asGradient(), m.ptr).toInt()
    }

    actual fun gradientGetTransform(gradient: Long, matrix: FloatArray): Int = memScoped {
        val m = alloc<Tvg_Matrix>()
        val result = tvg_gradient_get_transform(gradient.asGradient(), m.ptr)
        if (result.toInt() == 0) {
            matrix[0] = m.e11; matrix[1] = m.e12; matrix[2] = m.e13
            matrix[3] = m.e21; matrix[4] = m.e22; matrix[5] = m.e23
            matrix[6] = m.e31; matrix[7] = m.e32; matrix[8] = m.e33
        }
        result.toInt()
    }

    actual fun gradientGetType(gradient: Long): Int = onUInt { value ->
        if (tvg_gradient_get_type(gradient.asGradient(), value).toInt() != 0) -1 else value[0].toInt()
    }

    actual fun gradientDuplicate(gradient: Long): Long = tvg_gradient_duplicate(gradient.asGradient()).toHandle()
    actual fun gradientDel(gradient: Long): Int = tvg_gradient_del(gradient.asGradient()).toInt()

    actual fun pictureNew(): Long = tvg_picture_new().toHandle()

    actual fun pictureLoad(picture: Long, path: String): Int = memScoped {
        tvg_picture_load(picture.asPaint(), path.cstr.ptr).toInt()
    }

    actual fun pictureLoadData(
        picture: Long,
        data: ByteArray,
        mimeType: String?,
        resourcePath: String?,
        copy: Boolean,
    ): Int = memScoped {
        if (data.isEmpty()) return 1
        val bytes = allocArray<ByteVar>(data.size)
        for (i in data.indices) bytes[i] = data[i]
        val mime = mimeType?.cstr?.ptr
        val rpath = resourcePath?.cstr?.ptr
        tvg_picture_load_data(picture.asPaint(), bytes, data.size.toUInt(), mime, rpath, copy).toInt()
    }

    actual fun pictureLoadRaw(
        picture: Long,
        pixels: IntArray,
        width: Int,
        height: Int,
        colorspace: Int,
        copy: Boolean,
    ): Int = memScoped {
        val data = allocArray<UIntVar>(pixels.size)
        for (i in pixels.indices) data[i] = pixels[i].toUInt()
        tvg_picture_load_raw(picture.asPaint(), data, width.toUInt(), height.toUInt(), colorspace.toUInt(), copy).toInt()
    }

    actual fun pictureSetSize(picture: Long, width: Float, height: Float): Int =
        tvg_picture_set_size(picture.asPaint(), width, height).toInt()

    actual fun pictureGetSize(picture: Long, size: FloatArray): Int = memScoped {
        val w = alloc<FloatVar>(); val h = alloc<FloatVar>()
        val result = tvg_picture_get_size(picture.asPaint(), w.ptr, h.ptr)
        if (result.toInt() == 0) { size[0] = w.value; size[1] = h.value }
        result.toInt()
    }

    actual fun pictureSetOrigin(picture: Long, x: Float, y: Float): Int =
        tvg_picture_set_origin(picture.asPaint(), x, y).toInt()

    actual fun pictureGetOrigin(picture: Long, origin: FloatArray): Int = memScoped {
        val x = alloc<FloatVar>(); val y = alloc<FloatVar>()
        val result = tvg_picture_get_origin(picture.asPaint(), x.ptr, y.ptr)
        if (result.toInt() == 0) { origin[0] = x.value; origin[1] = y.value }
        result.toInt()
    }

    actual fun pictureGetPaint(picture: Long, id: Int): Long =
        tvg_picture_get_paint(picture.asPaint(), id.toUInt()).toHandle()

    actual fun pictureSetFilter(picture: Long, method: Int): Int =
        tvg_picture_set_filter(picture.asPaint(), method.toUInt()).toInt()

    actual fun pictureSetAccessible(picture: Long, accessible: Boolean): Int =
        tvg_picture_set_accessible(picture.asPaint(), accessible).toInt()

    actual fun sceneNew(): Long = tvg_scene_new().toHandle()
    actual fun sceneAdd(scene: Long, paint: Long): Int = tvg_scene_add(scene.asPaint(), paint.asPaint()).toInt()
    actual fun sceneInsert(scene: Long, target: Long, at: Long): Int =
        tvg_scene_insert(scene.asPaint(), target.asPaint(), at.asPaint()).toInt()

    actual fun sceneRemove(scene: Long, paint: Long): Int =
        tvg_scene_remove(scene.asPaint(), paint.asPaint()).toInt()

    actual fun sceneClearEffects(scene: Long): Int = tvg_scene_clear_effects(scene.asPaint()).toInt()

    actual fun sceneAddGaussianBlur(scene: Long, sigma: Double, direction: Int, border: Int, quality: Int): Int =
        tvg_scene_add_effect_gaussian_blur(scene.asPaint(), sigma, direction, border, quality).toInt()

    actual fun sceneAddMotionBlur(scene: Long, distance: Double, angle: Double, quality: Int): Int =
        tvg_scene_add_effect_motion_blur(scene.asPaint(), distance, angle, quality).toInt()

    actual fun sceneAddDropShadow(
        scene: Long,
        r: Int, g: Int, b: Int, a: Int,
        angle: Double,
        distance: Double,
        sigma: Double,
        quality: Int,
    ): Int = tvg_scene_add_effect_drop_shadow(scene.asPaint(), r, g, b, a, angle, distance, sigma, quality).toInt()

    actual fun sceneAddFill(scene: Long, r: Int, g: Int, b: Int, a: Int): Int =
        tvg_scene_add_effect_fill(scene.asPaint(), r, g, b, a).toInt()

    actual fun sceneAddTint(
        scene: Long,
        blackR: Int, blackG: Int, blackB: Int,
        whiteR: Int, whiteG: Int, whiteB: Int,
        intensity: Double,
    ): Int = tvg_scene_add_effect_tint(
        scene.asPaint(), blackR, blackG, blackB, whiteR, whiteG, whiteB, intensity,
    ).toInt()

    actual fun sceneAddTritone(
        scene: Long,
        shadowR: Int, shadowG: Int, shadowB: Int,
        midtoneR: Int, midtoneG: Int, midtoneB: Int,
        highlightR: Int, highlightG: Int, highlightB: Int,
        blend: Int,
    ): Int = tvg_scene_add_effect_tritone(
        scene.asPaint(),
        shadowR, shadowG, shadowB,
        midtoneR, midtoneG, midtoneB,
        highlightR, highlightG, highlightB,
        blend,
    ).toInt()

    actual fun textNew(): Long = tvg_text_new().toHandle()

    actual fun textSetFont(text: Long, name: String): Int = memScoped {
        tvg_text_set_font(text.asPaint(), name.cstr.ptr).toInt()
    }

    actual fun textSetSize(text: Long, size: Float): Int = tvg_text_set_size(text.asPaint(), size).toInt()

    actual fun textSetText(text: Long, value: String): Int = memScoped {
        tvg_text_set_text(text.asPaint(), value.cstr.ptr).toInt()
    }

    actual fun textGetText(text: Long): String = tvg_text_get_text(text.asPaint())?.toKString() ?: ""

    actual fun textAlign(text: Long, x: Float, y: Float): Int = tvg_text_align(text.asPaint(), x, y).toInt()
    actual fun textLayout(text: Long, width: Float, height: Float): Int =
        tvg_text_layout(text.asPaint(), width, height).toInt()

    actual fun textWrapMode(text: Long, mode: Int): Int =
        tvg_text_wrap_mode(text.asPaint(), mode.toUInt()).toInt()

    actual fun textLineCount(text: Long): Int = tvg_text_line_count(text.asPaint()).toInt()
    actual fun textSpacing(text: Long, letter: Float, line: Float): Int =
        tvg_text_spacing(text.asPaint(), letter, line).toInt()

    actual fun textSetItalic(text: Long, shear: Float): Int = tvg_text_set_italic(text.asPaint(), shear).toInt()

    actual fun textSetOutline(text: Long, width: Float, r: Int, g: Int, b: Int): Int =
        tvg_text_set_outline(text.asPaint(), width, r.toUByte(), g.toUByte(), b.toUByte()).toInt()

    actual fun textSetColor(text: Long, r: Int, g: Int, b: Int): Int =
        tvg_text_set_color(text.asPaint(), r.toUByte(), g.toUByte(), b.toUByte()).toInt()

    actual fun textSetGradient(text: Long, gradient: Long): Int =
        tvg_text_set_gradient(text.asPaint(), gradient.asGradient()).toInt()

    actual fun textGetMetrics(text: Long, metrics: FloatArray): Int = memScoped {
        val output = alloc<Tvg_Text_Metrics>()
        val result = tvg_text_get_text_metrics(text.asPaint(), output.ptr)
        if (result.toInt() == 0) {
            metrics[0] = output.ascent
            metrics[1] = output.descent
            metrics[2] = output.linegap
            metrics[3] = output.advance
        }
        result.toInt()
    }

    actual fun textGetGlyphMetrics(text: Long, ch: String, metrics: FloatArray): String? = memScoped {
        val output = alloc<Tvg_Glyph_Metrics>()
        val next = alloc<CPointerVar<ByteVar>>()
        val result = tvg_text_get_glyph_metrics(text.asPaint(), ch.cstr.ptr, output.ptr, next.ptr)
        if (result.toInt() != 0) return null
        metrics[0] = output.advance
        metrics[1] = output.bearing
        metrics[2] = output.min.x
        metrics[3] = output.min.y
        metrics[4] = output.max.x
        metrics[5] = output.max.y
        next.value?.toKString() ?: ""
    }

    actual fun textGetLength(text: Long): Int = tvg_text_get_length(text.asPaint()).toInt()

    actual fun fontLoad(path: String): Int = memScoped {
        tvg_font_load(path.cstr.ptr).toInt()
    }

    actual fun fontLoadData(name: String, data: ByteArray, mimeType: String?, copy: Boolean): Int = memScoped {
        if (data.isEmpty()) return 1
        val bytes = allocArray<ByteVar>(data.size)
        for (i in data.indices) bytes[i] = data[i]
        val mime = mimeType?.cstr?.ptr
        tvg_font_load_data(name.cstr.ptr, bytes, data.size.toUInt(), mime, copy).toInt()
    }

    actual fun fontUnload(path: String): Int = memScoped {
        tvg_font_unload(path.cstr.ptr).toInt()
    }

    actual fun saverNew(): Long = tvg_saver_new().toHandle()

    actual fun saverSavePaint(saver: Long, paint: Long, path: String, quality: Int): Int = memScoped {
        tvg_saver_save_paint(saver.asSaver(), paint.asPaint(), path.cstr.ptr, quality.toUInt()).toInt()
    }

    actual fun saverSaveAnimation(saver: Long, animation: Long, path: String, quality: Int, fps: Int): Int = memScoped {
        tvg_saver_save_animation(
            saver.asSaver(),
            animation.asAnimation(),
            path.cstr.ptr,
            quality.toUInt(),
            fps.toUInt(),
        ).toInt()
    }

    actual fun saverSync(saver: Long): Int = tvg_saver_sync(saver.asSaver()).toInt()
    actual fun saverDel(saver: Long): Int = tvg_saver_del(saver.asSaver()).toInt()

    actual fun animationNew(): Long = tvg_animation_new().toHandle()
    actual fun animationSetFrame(animation: Long, frame: Float): Int =
        tvg_animation_set_frame(animation.asAnimation(), frame).toInt()

    actual fun animationGetPicture(animation: Long): Long =
        tvg_animation_get_picture(animation.asAnimation()).toHandle()

    actual fun animationGetFrame(animation: Long): Float = memScoped {
        val value = alloc<FloatVar>()
        if (tvg_animation_get_frame(animation.asAnimation(), value.ptr).toInt() != 0) Float.NaN else value.value
    }

    actual fun animationGetTotalFrame(animation: Long): Float = memScoped {
        val value = alloc<FloatVar>()
        if (tvg_animation_get_total_frame(animation.asAnimation(), value.ptr).toInt() != 0) Float.NaN else value.value
    }

    actual fun animationGetDuration(animation: Long): Float = memScoped {
        val value = alloc<FloatVar>()
        if (tvg_animation_get_duration(animation.asAnimation(), value.ptr).toInt() != 0) Float.NaN else value.value
    }

    actual fun animationSetSegment(animation: Long, begin: Float, end: Float): Int =
        tvg_animation_set_segment(animation.asAnimation(), begin, end).toInt()

    actual fun animationGetSegment(animation: Long, segment: FloatArray): Int = memScoped {
        val begin = alloc<FloatVar>(); val end = alloc<FloatVar>()
        val result = tvg_animation_get_segment(animation.asAnimation(), begin.ptr, end.ptr)
        if (result.toInt() == 0) { segment[0] = begin.value; segment[1] = end.value }
        result.toInt()
    }

    actual fun animationDel(animation: Long): Int = tvg_animation_del(animation.asAnimation()).toInt()

    actual fun lottieAnimationNew(): Long = tvg_lottie_animation_new().toHandle()

    actual fun lottieGenSlot(animation: Long, slot: String): Int = memScoped {
        tvg_lottie_animation_gen_slot(animation.asAnimation(), slot.cstr.ptr).toInt()
    }

    actual fun lottieApplySlot(animation: Long, id: Int): Int =
        tvg_lottie_animation_apply_slot(animation.asAnimation(), id.toUInt()).toInt()

    actual fun lottieDelSlot(animation: Long, id: Int): Int =
        tvg_lottie_animation_del_slot(animation.asAnimation(), id.toUInt()).toInt()

    actual fun lottieSetMarker(animation: Long, marker: String): Int = memScoped {
        tvg_lottie_animation_set_marker(animation.asAnimation(), marker.cstr.ptr).toInt()
    }

    actual fun lottieGetMarkersCount(animation: Long): Int = onUInt { value ->
        if (tvg_lottie_animation_get_markers_cnt(animation.asAnimation(), value).toInt() != 0) -1
        else value[0].toInt()
    }

    actual fun lottieGetMarkerInfo(animation: Long, index: Int, info: FloatArray): String? = memScoped {
        val name = alloc<CPointerVar<ByteVar>>()
        val begin = alloc<FloatVar>(); val end = alloc<FloatVar>()
        val result = tvg_lottie_animation_get_marker_info(
            animation.asAnimation(), index.toUInt(), name.ptr, begin.ptr, end.ptr,
        )
        if (result.toInt() != 0) return null
        info[0] = begin.value
        info[1] = end.value
        name.value?.toKString() ?: ""
    }

    actual fun lottieTween(animation: Long, from: Float, to: Float, progress: Float): Int =
        tvg_lottie_animation_tween(animation.asAnimation(), from, to, progress).toInt()

    actual fun lottieTweenTo(animation: Long, to: Float): Int =
        tvg_lottie_animation_tween_to(animation.asAnimation(), to).toInt()

    actual fun lottieTweenGo(animation: Long, progress: Float): Int =
        tvg_lottie_animation_tween_go(animation.asAnimation(), progress).toInt()

    actual fun lottieSetQuality(animation: Long, quality: Int): Int =
        tvg_lottie_animation_set_quality(animation.asAnimation(), quality.toUByte()).toInt()

    actual fun lottieExpressionsSupported(): Boolean = tvg_lottie_animation_expressions_supported()

    actual fun lottieSetVolume(animation: Long, volume: Float): Int =
        tvg_lottie_animation_set_volume(animation.asAnimation(), volume).toInt()

    actual fun lottieGetVolume(animation: Long): Float =
        tvg_lottie_animation_get_volume(animation.asAnimation())

    actual fun accessorNew(): Long = tvg_accessor_new().toHandle()
    actual fun accessorDel(accessor: Long): Int = tvg_accessor_del(accessor.asAccessor()).toInt()

    actual fun accessorSet(accessor: Long, paint: Long, callback: (Long) -> Boolean): Int {
        val reference = StableRef.create(callback)
        try {
            val result = tvg_accessor_set(
                accessor.asAccessor(),
                paint.asPaint(),
                staticCFunction { child: CPointer<_Tvg_Paint>?, data: COpaquePointer? ->
                    try {
                        val cb = data?.asStableRef<(Long) -> Boolean>()?.get()
                        cb?.invoke(child.toHandle()) ?: true
                    } catch (_: Throwable) {
                        false
                    }
                },
                reference.asCPointer(),
            )
            return result.toInt()
        } finally {
            reference.dispose()
        }
    }

    actual fun accessorGenerateId(name: String): Int = memScoped {
        tvg_accessor_generate_id(name.cstr.ptr).toInt()
    }

    actual fun accessorGetName(accessor: Long, id: Int): String? =
        tvg_accessor_get_name(accessor.asAccessor(), id.toUInt())?.toKString()
}
