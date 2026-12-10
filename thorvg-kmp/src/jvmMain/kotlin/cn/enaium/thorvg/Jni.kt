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

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * JNI entry points for the JVM/Android target.
 *
 * Every `external fun` maps 1:1 to a `Java_cn_enaium_thorvg_Jni_<name>`
 * function in the C++ bridge under `jni/`. Members are public so the Kotlin
 * compiler does not mangle their JVM names.
 */
internal object Jni {

    init {
        NativeLoader.load()
    }

    private val accessorCallbacks = ConcurrentHashMap<Long, (Long) -> Boolean>()
    private val nextCallbackId = AtomicLong(1L)

    @JvmStatic
    fun onAccessorVisit(id: Long, paint: Long): Boolean =
        accessorCallbacks[id]?.invoke(paint) ?: true

    fun accessorSet(accessor: Long, paint: Long, callback: (Long) -> Boolean): Int {
        val id = nextCallbackId.getAndIncrement()
        accessorCallbacks[id] = callback
        return try {
            accessorSetNative(accessor, paint, id)
        } finally {
            accessorCallbacks.remove(id)
        }
    }

    // ==================== Engine ====================
    external fun engineInit(threads: Int): Int
    external fun engineTerm(): Int
    external fun engineVersion(): String

    // ==================== Native pixel buffers ====================
    external fun bufferAlloc(bytes: Int): Long
    external fun bufferFree(pointer: Long)
    external fun bufferRead(pointer: Long, destination: IntArray, count: Int)
    external fun bufferWrite(pointer: Long, source: IntArray, count: Int)

    // ==================== Canvas ====================
    external fun swCanvasCreate(option: Int): Long
    external fun swCanvasSetTarget(canvas: Long, buffer: Long, stride: Int, width: Int, height: Int, colorspace: Int): Int
    external fun canvasDestroy(canvas: Long): Int
    external fun canvasAdd(canvas: Long, paint: Long): Int
    external fun canvasInsert(canvas: Long, target: Long, at: Long): Int
    external fun canvasRemove(canvas: Long, paint: Long): Int
    external fun canvasUpdate(canvas: Long): Int
    external fun canvasDraw(canvas: Long, clear: Boolean): Int
    external fun canvasSync(canvas: Long): Int
    external fun canvasDirtyRegionsCount(canvas: Long): Int
    external fun canvasDirtyRegions(canvas: Long, regions: IntArray): Int
    external fun canvasSetViewport(canvas: Long, x: Int, y: Int, w: Int, h: Int): Int

    // ==================== Paint ====================
    external fun paintRel(paint: Long): Int
    external fun paintRef(paint: Long): Int
    external fun paintUnref(paint: Long, free: Boolean): Int
    external fun paintGetRef(paint: Long): Int
    external fun paintSetVisible(paint: Long, visible: Boolean): Int
    external fun paintGetVisible(paint: Long): Boolean
    external fun paintSetId(paint: Long, id: Int): Int
    external fun paintGetId(paint: Long): Int
    external fun paintSetOpacity(paint: Long, opacity: Int): Int
    external fun paintGetOpacity(paint: Long): Int
    external fun paintScale(paint: Long, factor: Float): Int
    external fun paintRotate(paint: Long, degrees: Float): Int
    external fun paintTranslate(paint: Long, x: Float, y: Float): Int
    external fun paintSetTransform(paint: Long, matrix: FloatArray): Int
    external fun paintGetTransform(paint: Long, matrix: FloatArray): Int
    external fun paintDuplicate(paint: Long): Long
    external fun paintIntersects(paint: Long, x: Int, y: Int, w: Int, h: Int): Boolean
    external fun paintIntersectsRegion(paint: Long, x: Int, y: Int, w: Int, h: Int, visibleOnly: Boolean): Boolean
    external fun paintGetAabb(paint: Long, bounds: FloatArray): Int
    external fun paintGetObb(paint: Long, points: FloatArray): Int
    external fun paintSetMaskMethod(paint: Long, target: Long, method: Int): Int
    external fun paintGetMaskMethod(paint: Long, target: Long): Int
    external fun paintSetClip(paint: Long, clipper: Long): Int
    external fun paintGetClip(paint: Long): Long
    external fun paintGetParent(paint: Long): Long
    external fun paintGetType(paint: Long): Int
    external fun paintSetBlendMethod(paint: Long, method: Int): Int
    external fun paintSetData(paint: Long, data: Long): Int
    external fun paintGetData(paint: Long): Long

    // ==================== Shape ====================
    external fun shapeNew(): Long
    external fun shapeReset(paint: Long): Int
    external fun shapeMoveTo(paint: Long, x: Float, y: Float): Int
    external fun shapeLineTo(paint: Long, x: Float, y: Float): Int
    external fun shapeCubicTo(paint: Long, cx1: Float, cy1: Float, cx2: Float, cy2: Float, x: Float, y: Float): Int
    external fun shapeClose(paint: Long): Int
    external fun shapeAppendRect(paint: Long, x: Float, y: Float, w: Float, h: Float, rx: Float, ry: Float, clockwise: Boolean): Int
    external fun shapeAppendCircle(paint: Long, cx: Float, cy: Float, rx: Float, ry: Float, clockwise: Boolean): Int
    external fun shapeAppendPath(paint: Long, commands: ByteArray, points: FloatArray): Int
    external fun shapeGetPathCommands(paint: Long): ByteArray
    external fun shapeGetPathPoints(paint: Long): FloatArray
    external fun shapeSetStrokeWidth(paint: Long, width: Float): Int
    external fun shapeGetStrokeWidth(paint: Long): Float
    external fun shapeSetStrokeColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int
    external fun shapeGetStrokeColor(paint: Long): Long
    external fun shapeSetStrokeGradient(paint: Long, gradient: Long): Int
    external fun shapeGetStrokeGradient(paint: Long): Long
    external fun shapeSetStrokeDash(paint: Long, dashes: FloatArray, offset: Float): Int
    external fun shapeGetStrokeDash(paint: Long): FloatArray
    external fun shapeGetStrokeDashOffset(paint: Long): Float
    external fun shapeSetStrokeCap(paint: Long, cap: Int): Int
    external fun shapeGetStrokeCap(paint: Long): Int
    external fun shapeSetStrokeJoin(paint: Long, join: Int): Int
    external fun shapeGetStrokeJoin(paint: Long): Int
    external fun shapeSetStrokeMiterLimit(paint: Long, miterLimit: Float): Int
    external fun shapeGetStrokeMiterLimit(paint: Long): Float
    external fun shapeSetTrimPath(paint: Long, begin: Float, end: Float, simultaneous: Boolean): Int
    external fun shapeSetFillColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int
    external fun shapeGetFillColor(paint: Long): Long
    external fun shapeSetFillRule(paint: Long, rule: Int): Int
    external fun shapeGetFillRule(paint: Long): Int
    external fun shapeSetPaintOrder(paint: Long, strokeFirst: Boolean): Int
    external fun shapeSetGradient(paint: Long, gradient: Long): Int
    external fun shapeGetGradient(paint: Long): Long

    // ==================== Gradient ====================
    external fun linearGradientNew(): Long
    external fun radialGradientNew(): Long
    external fun conicGradientNew(): Long
    external fun linearGradientSet(gradient: Long, values: FloatArray): Int
    external fun linearGradientGet(gradient: Long, values: FloatArray): Int
    external fun radialGradientSet(gradient: Long, values: FloatArray): Int
    external fun radialGradientGet(gradient: Long, values: FloatArray): Int
    external fun conicGradientSet(gradient: Long, values: FloatArray): Int
    external fun conicGradientGet(gradient: Long, values: FloatArray): Int
    external fun gradientSetColorStops(gradient: Long, stops: FloatArray): Int
    external fun gradientGetColorStops(gradient: Long): FloatArray
    external fun gradientSetSpread(gradient: Long, spread: Int): Int
    external fun gradientGetSpread(gradient: Long): Int
    external fun gradientSetTransform(gradient: Long, matrix: FloatArray): Int
    external fun gradientGetTransform(gradient: Long, matrix: FloatArray): Int
    external fun gradientGetType(gradient: Long): Int
    external fun gradientDuplicate(gradient: Long): Long
    external fun gradientDel(gradient: Long): Int

    // ==================== Picture ====================
    external fun pictureNew(): Long
    external fun pictureLoad(picture: Long, path: String): Int
    external fun pictureLoadData(
        picture: Long,
        data: ByteArray,
        mimeType: String?,
        resourcePath: String?,
        copy: Boolean,
    ): Int

    external fun pictureLoadRaw(
        picture: Long,
        pixels: IntArray,
        width: Int,
        height: Int,
        colorspace: Int,
        copy: Boolean,
    ): Int

    external fun pictureSetSize(picture: Long, width: Float, height: Float): Int
    external fun pictureGetSize(picture: Long, size: FloatArray): Int
    external fun pictureSetOrigin(picture: Long, x: Float, y: Float): Int
    external fun pictureGetOrigin(picture: Long, origin: FloatArray): Int
    external fun pictureGetPaint(picture: Long, id: Int): Long
    external fun pictureSetFilter(picture: Long, method: Int): Int
    external fun pictureSetAccessible(picture: Long, accessible: Boolean): Int

    // ==================== Scene ====================
    external fun sceneNew(): Long
    external fun sceneAdd(scene: Long, paint: Long): Int
    external fun sceneInsert(scene: Long, target: Long, at: Long): Int
    external fun sceneRemove(scene: Long, paint: Long): Int
    external fun sceneClearEffects(scene: Long): Int
    external fun sceneAddGaussianBlur(scene: Long, sigma: Double, direction: Int, border: Int, quality: Int): Int
    external fun sceneAddMotionBlur(scene: Long, distance: Double, angle: Double, quality: Int): Int
    external fun sceneAddDropShadow(
        scene: Long,
        r: Int, g: Int, b: Int, a: Int,
        angle: Double,
        distance: Double,
        sigma: Double,
        quality: Int,
    ): Int

    external fun sceneAddFill(scene: Long, r: Int, g: Int, b: Int, a: Int): Int
    external fun sceneAddTint(
        scene: Long,
        blackR: Int, blackG: Int, blackB: Int,
        whiteR: Int, whiteG: Int, whiteB: Int,
        intensity: Double,
    ): Int

    external fun sceneAddTritone(
        scene: Long,
        shadowR: Int, shadowG: Int, shadowB: Int,
        midtoneR: Int, midtoneG: Int, midtoneB: Int,
        highlightR: Int, highlightG: Int, highlightB: Int,
        blend: Int,
    ): Int

    // ==================== Text & fonts ====================
    external fun textNew(): Long
    external fun textSetFont(text: Long, name: String): Int
    external fun textSetSize(text: Long, size: Float): Int
    external fun textSetText(text: Long, value: String): Int
    external fun textGetText(text: Long): String?
    external fun textAlign(text: Long, x: Float, y: Float): Int
    external fun textLayout(text: Long, width: Float, height: Float): Int
    external fun textWrapMode(text: Long, mode: Int): Int
    external fun textLineCount(text: Long): Int
    external fun textSpacing(text: Long, letter: Float, line: Float): Int
    external fun textSetItalic(text: Long, shear: Float): Int
    external fun textSetOutline(text: Long, width: Float, r: Int, g: Int, b: Int): Int
    external fun textSetColor(text: Long, r: Int, g: Int, b: Int): Int
    external fun textSetGradient(text: Long, gradient: Long): Int
    external fun textGetMetrics(text: Long, metrics: FloatArray): Int
    external fun textGetGlyphMetrics(text: Long, ch: String, metrics: FloatArray): String?
    external fun textGetLength(text: Long): Int
    external fun fontLoad(path: String): Int
    external fun fontLoadData(name: String, data: ByteArray, mimeType: String?, copy: Boolean): Int
    external fun fontUnload(path: String): Int

    // ==================== Saver ====================
    external fun saverNew(): Long
    external fun saverSavePaint(saver: Long, paint: Long, path: String, quality: Int): Int
    external fun saverSaveAnimation(saver: Long, animation: Long, path: String, quality: Int, fps: Int): Int
    external fun saverSync(saver: Long): Int
    external fun saverDel(saver: Long): Int

    // ==================== Animation ====================
    external fun animationNew(): Long
    external fun animationSetFrame(animation: Long, frame: Float): Int
    external fun animationGetPicture(animation: Long): Long
    external fun animationGetFrame(animation: Long): Float
    external fun animationGetTotalFrame(animation: Long): Float
    external fun animationGetDuration(animation: Long): Float
    external fun animationSetSegment(animation: Long, begin: Float, end: Float): Int
    external fun animationGetSegment(animation: Long, segment: FloatArray): Int
    external fun animationDel(animation: Long): Int

    // ==================== Lottie ====================
    external fun lottieAnimationNew(): Long
    external fun lottieGenSlot(animation: Long, slot: String): Int
    external fun lottieApplySlot(animation: Long, id: Int): Int
    external fun lottieDelSlot(animation: Long, id: Int): Int
    external fun lottieSetMarker(animation: Long, marker: String): Int
    external fun lottieGetMarkersCount(animation: Long): Int
    external fun lottieGetMarkerInfo(animation: Long, index: Int, info: FloatArray): String?
    external fun lottieTween(animation: Long, from: Float, to: Float, progress: Float): Int
    external fun lottieTweenTo(animation: Long, to: Float): Int
    external fun lottieTweenGo(animation: Long, progress: Float): Int
    external fun lottieSetQuality(animation: Long, quality: Int): Int
    external fun lottieExpressionsSupported(): Boolean
    external fun lottieSetVolume(animation: Long, volume: Float): Int
    external fun lottieGetVolume(animation: Long): Float

    // ==================== Accessor ====================
    external fun accessorNew(): Long
    external fun accessorDel(accessor: Long): Int
    external fun accessorSetNative(accessor: Long, paint: Long, callbackId: Long): Int
    external fun accessorGenerateId(name: String): Int
    external fun accessorGetName(accessor: Long, id: Int): String?
}
