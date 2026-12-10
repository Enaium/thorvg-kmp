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
 * The platform bridge: a 1:1 projection of the ThorVG C API onto Kotlin
 * primitives. Native targets call the cinterop bindings directly, the JVM
 * calls JNI (`libthorvg_jni`); no business logic lives here.
 *
 * Handles are raw addresses. A zero handle denotes `null`.
 */
internal expect object TvgBridge {
    // ==================== Engine ====================
    fun engineInit(threads: Int): Int
    fun engineTerm(): Int
    fun engineVersion(): String

    // ==================== Native pixel buffers ====================
    fun bufferAlloc(bytes: Int): Long
    fun bufferFree(pointer: Long)
    fun bufferRead(pointer: Long, destination: IntArray, count: Int)
    fun bufferWrite(pointer: Long, source: IntArray, count: Int)

    // ==================== Canvas ====================
    fun swCanvasCreate(option: Int): Long
    fun swCanvasSetTarget(
        canvas: Long,
        buffer: Long,
        stride: Int,
        width: Int,
        height: Int,
        colorspace: Int,
    ): Int

    fun canvasDestroy(canvas: Long): Int
    fun canvasAdd(canvas: Long, paint: Long): Int
    fun canvasInsert(canvas: Long, target: Long, at: Long): Int
    fun canvasRemove(canvas: Long, paint: Long): Int
    fun canvasUpdate(canvas: Long): Int
    fun canvasDraw(canvas: Long, clear: Boolean): Int
    fun canvasSync(canvas: Long): Int
    fun canvasDirtyRegionsCount(canvas: Long): Int
    fun canvasDirtyRegions(canvas: Long, regions: IntArray): Int
    fun canvasSetViewport(canvas: Long, x: Int, y: Int, w: Int, h: Int): Int

    // ==================== Paint ====================
    fun paintRel(paint: Long): Int
    fun paintRef(paint: Long): Int
    fun paintUnref(paint: Long, free: Boolean): Int
    fun paintGetRef(paint: Long): Int
    fun paintSetVisible(paint: Long, visible: Boolean): Int
    fun paintGetVisible(paint: Long): Boolean
    fun paintSetId(paint: Long, id: Int): Int
    fun paintGetId(paint: Long): Int
    fun paintSetOpacity(paint: Long, opacity: Int): Int
    fun paintGetOpacity(paint: Long): Int
    fun paintScale(paint: Long, factor: Float): Int
    fun paintRotate(paint: Long, degrees: Float): Int
    fun paintTranslate(paint: Long, x: Float, y: Float): Int
    fun paintSetTransform(paint: Long, matrix: FloatArray): Int
    fun paintGetTransform(paint: Long, matrix: FloatArray): Int
    fun paintDuplicate(paint: Long): Long
    fun paintIntersects(paint: Long, x: Int, y: Int, w: Int, h: Int): Boolean
    fun paintIntersectsRegion(paint: Long, x: Int, y: Int, w: Int, h: Int, visibleOnly: Boolean): Boolean
    fun paintGetAabb(paint: Long, bounds: FloatArray): Int
    fun paintGetObb(paint: Long, points: FloatArray): Int
    fun paintSetMaskMethod(paint: Long, target: Long, method: Int): Int
    fun paintGetMaskMethod(paint: Long, target: Long): Int
    fun paintSetClip(paint: Long, clipper: Long): Int
    fun paintGetClip(paint: Long): Long
    fun paintGetParent(paint: Long): Long
    fun paintGetType(paint: Long): Int
    fun paintSetBlendMethod(paint: Long, method: Int): Int
    fun paintSetData(paint: Long, data: Long): Int
    fun paintGetData(paint: Long): Long

    // ==================== Shape ====================
    fun shapeNew(): Long
    fun shapeReset(paint: Long): Int
    fun shapeMoveTo(paint: Long, x: Float, y: Float): Int
    fun shapeLineTo(paint: Long, x: Float, y: Float): Int
    fun shapeCubicTo(paint: Long, cx1: Float, cy1: Float, cx2: Float, cy2: Float, x: Float, y: Float): Int
    fun shapeClose(paint: Long): Int
    fun shapeAppendRect(paint: Long, x: Float, y: Float, w: Float, h: Float, rx: Float, ry: Float, clockwise: Boolean): Int
    fun shapeAppendCircle(paint: Long, cx: Float, cy: Float, rx: Float, ry: Float, clockwise: Boolean): Int
    fun shapeAppendPath(paint: Long, commands: ByteArray, points: FloatArray): Int
    fun shapeGetPathCommands(paint: Long): ByteArray
    fun shapeGetPathPoints(paint: Long): FloatArray
    fun shapeSetStrokeWidth(paint: Long, width: Float): Int
    fun shapeGetStrokeWidth(paint: Long): Float
    fun shapeSetStrokeColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int
    /** Packed as 0xRRGGBBAA, or -1 on failure. */
    fun shapeGetStrokeColor(paint: Long): Long
    fun shapeSetStrokeGradient(paint: Long, gradient: Long): Int
    fun shapeGetStrokeGradient(paint: Long): Long
    fun shapeSetStrokeDash(paint: Long, dashes: FloatArray, offset: Float): Int
    fun shapeGetStrokeDash(paint: Long): FloatArray
    fun shapeGetStrokeDashOffset(paint: Long): Float
    fun shapeSetStrokeCap(paint: Long, cap: Int): Int
    fun shapeGetStrokeCap(paint: Long): Int
    fun shapeSetStrokeJoin(paint: Long, join: Int): Int
    fun shapeGetStrokeJoin(paint: Long): Int
    fun shapeSetStrokeMiterLimit(paint: Long, miterLimit: Float): Int
    fun shapeGetStrokeMiterLimit(paint: Long): Float
    fun shapeSetTrimPath(paint: Long, begin: Float, end: Float, simultaneous: Boolean): Int
    fun shapeSetFillColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int
    /** Packed as 0xRRGGBBAA, or -1 on failure. */
    fun shapeGetFillColor(paint: Long): Long
    fun shapeSetFillRule(paint: Long, rule: Int): Int
    fun shapeGetFillRule(paint: Long): Int
    fun shapeSetPaintOrder(paint: Long, strokeFirst: Boolean): Int
    fun shapeSetGradient(paint: Long, gradient: Long): Int
    fun shapeGetGradient(paint: Long): Long

    // ==================== Gradient ====================
    fun linearGradientNew(): Long
    fun radialGradientNew(): Long
    fun conicGradientNew(): Long
    fun linearGradientSet(gradient: Long, values: FloatArray): Int
    fun linearGradientGet(gradient: Long, values: FloatArray): Int
    fun radialGradientSet(gradient: Long, values: FloatArray): Int
    fun radialGradientGet(gradient: Long, values: FloatArray): Int
    fun conicGradientSet(gradient: Long, values: FloatArray): Int
    fun conicGradientGet(gradient: Long, values: FloatArray): Int
    fun gradientSetColorStops(gradient: Long, stops: FloatArray): Int
    /** Interleaved offset, r, g, b, a floats for each stop. */
    fun gradientGetColorStops(gradient: Long): FloatArray
    fun gradientSetSpread(gradient: Long, spread: Int): Int
    fun gradientGetSpread(gradient: Long): Int
    fun gradientSetTransform(gradient: Long, matrix: FloatArray): Int
    fun gradientGetTransform(gradient: Long, matrix: FloatArray): Int
    fun gradientGetType(gradient: Long): Int
    fun gradientDuplicate(gradient: Long): Long
    fun gradientDel(gradient: Long): Int

    // ==================== Picture ====================
    fun pictureNew(): Long
    fun pictureLoad(picture: Long, path: String): Int
    fun pictureLoadData(
        picture: Long,
        data: ByteArray,
        mimeType: String?,
        resourcePath: String?,
        copy: Boolean,
    ): Int

    fun pictureLoadRaw(
        picture: Long,
        pixels: IntArray,
        width: Int,
        height: Int,
        colorspace: Int,
        copy: Boolean,
    ): Int

    fun pictureSetSize(picture: Long, width: Float, height: Float): Int
    fun pictureGetSize(picture: Long, size: FloatArray): Int
    fun pictureSetOrigin(picture: Long, x: Float, y: Float): Int
    fun pictureGetOrigin(picture: Long, origin: FloatArray): Int
    fun pictureGetPaint(picture: Long, id: Int): Long
    fun pictureSetFilter(picture: Long, method: Int): Int
    fun pictureSetAccessible(picture: Long, accessible: Boolean): Int

    // ==================== Scene ====================
    fun sceneNew(): Long
    fun sceneAdd(scene: Long, paint: Long): Int
    fun sceneInsert(scene: Long, target: Long, at: Long): Int
    fun sceneRemove(scene: Long, paint: Long): Int
    fun sceneClearEffects(scene: Long): Int
    fun sceneAddGaussianBlur(scene: Long, sigma: Double, direction: Int, border: Int, quality: Int): Int
    fun sceneAddMotionBlur(scene: Long, distance: Double, angle: Double, quality: Int): Int
    fun sceneAddDropShadow(
        scene: Long,
        r: Int, g: Int, b: Int, a: Int,
        angle: Double,
        distance: Double,
        sigma: Double,
        quality: Int,
    ): Int

    fun sceneAddFill(scene: Long, r: Int, g: Int, b: Int, a: Int): Int
    fun sceneAddTint(
        scene: Long,
        blackR: Int, blackG: Int, blackB: Int,
        whiteR: Int, whiteG: Int, whiteB: Int,
        intensity: Double,
    ): Int

    fun sceneAddTritone(
        scene: Long,
        shadowR: Int, shadowG: Int, shadowB: Int,
        midtoneR: Int, midtoneG: Int, midtoneB: Int,
        highlightR: Int, highlightG: Int, highlightB: Int,
        blend: Int,
    ): Int

    // ==================== Text & fonts ====================
    fun textNew(): Long
    fun textSetFont(text: Long, name: String): Int
    fun textSetSize(text: Long, size: Float): Int
    fun textSetText(text: Long, value: String): Int
    fun textGetText(text: Long): String
    fun textAlign(text: Long, x: Float, y: Float): Int
    fun textLayout(text: Long, width: Float, height: Float): Int
    fun textWrapMode(text: Long, mode: Int): Int
    fun textLineCount(text: Long): Int
    fun textSpacing(text: Long, letter: Float, line: Float): Int
    fun textSetItalic(text: Long, shear: Float): Int
    fun textSetOutline(text: Long, width: Float, r: Int, g: Int, b: Int): Int
    fun textSetColor(text: Long, r: Int, g: Int, b: Int): Int
    fun textSetGradient(text: Long, gradient: Long): Int
    fun textGetMetrics(text: Long, metrics: FloatArray): Int
    fun textGetGlyphMetrics(text: Long, ch: String, metrics: FloatArray): String?
    fun textGetLength(text: Long): Int
    fun fontLoad(path: String): Int
    fun fontLoadData(name: String, data: ByteArray, mimeType: String?, copy: Boolean): Int
    fun fontUnload(path: String): Int

    // ==================== Saver ====================
    fun saverNew(): Long
    fun saverSavePaint(saver: Long, paint: Long, path: String, quality: Int): Int
    fun saverSaveAnimation(saver: Long, animation: Long, path: String, quality: Int, fps: Int): Int
    fun saverSync(saver: Long): Int
    fun saverDel(saver: Long): Int

    // ==================== Animation ====================
    fun animationNew(): Long
    fun animationSetFrame(animation: Long, frame: Float): Int
    fun animationGetPicture(animation: Long): Long
    fun animationGetFrame(animation: Long): Float
    fun animationGetTotalFrame(animation: Long): Float
    fun animationGetDuration(animation: Long): Float
    fun animationSetSegment(animation: Long, begin: Float, end: Float): Int
    fun animationGetSegment(animation: Long, segment: FloatArray): Int
    fun animationDel(animation: Long): Int

    // ==================== Lottie ====================
    fun lottieAnimationNew(): Long
    fun lottieGenSlot(animation: Long, slot: String): Int
    fun lottieApplySlot(animation: Long, id: Int): Int
    fun lottieDelSlot(animation: Long, id: Int): Int
    fun lottieSetMarker(animation: Long, marker: String): Int
    fun lottieGetMarkersCount(animation: Long): Int
    fun lottieGetMarkerInfo(animation: Long, index: Int, info: FloatArray): String?
    fun lottieTween(animation: Long, from: Float, to: Float, progress: Float): Int
    fun lottieTweenTo(animation: Long, to: Float): Int
    fun lottieTweenGo(animation: Long, progress: Float): Int
    fun lottieSetQuality(animation: Long, quality: Int): Int
    fun lottieExpressionsSupported(): Boolean
    fun lottieSetVolume(animation: Long, volume: Float): Int
    fun lottieGetVolume(animation: Long): Float

    // ==================== Accessor ====================
    fun accessorNew(): Long
    fun accessorDel(accessor: Long): Int
    fun accessorSet(accessor: Long, paint: Long, callback: (Long) -> Boolean): Int
    fun accessorGenerateId(name: String): Int
    fun accessorGetName(accessor: Long, id: Int): String?
}
