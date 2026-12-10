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

internal actual object TvgBridge {

    actual fun engineInit(threads: Int): Int = Jni.engineInit(threads)
    actual fun engineTerm(): Int = Jni.engineTerm()
    actual fun engineVersion(): String = Jni.engineVersion()

    actual fun bufferAlloc(bytes: Int): Long = Jni.bufferAlloc(bytes)
    actual fun bufferFree(pointer: Long) = Jni.bufferFree(pointer)
    actual fun bufferRead(pointer: Long, destination: IntArray, count: Int) =
        Jni.bufferRead(pointer, destination, count)
    actual fun bufferWrite(pointer: Long, source: IntArray, count: Int) =
        Jni.bufferWrite(pointer, source, count)

    actual fun swCanvasCreate(option: Int): Long = Jni.swCanvasCreate(option)
    actual fun swCanvasSetTarget(canvas: Long, buffer: Long, stride: Int, width: Int, height: Int, colorspace: Int): Int =
        Jni.swCanvasSetTarget(canvas, buffer, stride, width, height, colorspace)

    actual fun canvasDestroy(canvas: Long): Int = Jni.canvasDestroy(canvas)
    actual fun canvasAdd(canvas: Long, paint: Long): Int = Jni.canvasAdd(canvas, paint)
    actual fun canvasInsert(canvas: Long, target: Long, at: Long): Int = Jni.canvasInsert(canvas, target, at)
    actual fun canvasRemove(canvas: Long, paint: Long): Int = Jni.canvasRemove(canvas, paint)
    actual fun canvasUpdate(canvas: Long): Int = Jni.canvasUpdate(canvas)
    actual fun canvasDraw(canvas: Long, clear: Boolean): Int = Jni.canvasDraw(canvas, clear)
    actual fun canvasSync(canvas: Long): Int = Jni.canvasSync(canvas)
    actual fun canvasDirtyRegionsCount(canvas: Long): Int = Jni.canvasDirtyRegionsCount(canvas)
    actual fun canvasDirtyRegions(canvas: Long, regions: IntArray): Int = Jni.canvasDirtyRegions(canvas, regions)
    actual fun canvasSetViewport(canvas: Long, x: Int, y: Int, w: Int, h: Int): Int = Jni.canvasSetViewport(canvas, x, y, w, h)

    actual fun paintRel(paint: Long): Int = Jni.paintRel(paint)
    actual fun paintRef(paint: Long): Int = Jni.paintRef(paint)
    actual fun paintUnref(paint: Long, free: Boolean): Int = Jni.paintUnref(paint, free)
    actual fun paintGetRef(paint: Long): Int = Jni.paintGetRef(paint)
    actual fun paintSetVisible(paint: Long, visible: Boolean): Int = Jni.paintSetVisible(paint, visible)
    actual fun paintGetVisible(paint: Long): Boolean = Jni.paintGetVisible(paint)
    actual fun paintSetId(paint: Long, id: Int): Int = Jni.paintSetId(paint, id)
    actual fun paintGetId(paint: Long): Int = Jni.paintGetId(paint)
    actual fun paintSetOpacity(paint: Long, opacity: Int): Int = Jni.paintSetOpacity(paint, opacity)
    actual fun paintGetOpacity(paint: Long): Int = Jni.paintGetOpacity(paint)
    actual fun paintScale(paint: Long, factor: Float): Int = Jni.paintScale(paint, factor)
    actual fun paintRotate(paint: Long, degrees: Float): Int = Jni.paintRotate(paint, degrees)
    actual fun paintTranslate(paint: Long, x: Float, y: Float): Int = Jni.paintTranslate(paint, x, y)
    actual fun paintSetTransform(paint: Long, matrix: FloatArray): Int = Jni.paintSetTransform(paint, matrix)
    actual fun paintGetTransform(paint: Long, matrix: FloatArray): Int = Jni.paintGetTransform(paint, matrix)
    actual fun paintDuplicate(paint: Long): Long = Jni.paintDuplicate(paint)
    actual fun paintIntersects(paint: Long, x: Int, y: Int, w: Int, h: Int): Boolean = Jni.paintIntersects(paint, x, y, w, h)
    actual fun paintIntersectsRegion(paint: Long, x: Int, y: Int, w: Int, h: Int, visibleOnly: Boolean): Boolean =
        Jni.paintIntersectsRegion(paint, x, y, w, h, visibleOnly)
    actual fun paintGetAabb(paint: Long, bounds: FloatArray): Int = Jni.paintGetAabb(paint, bounds)
    actual fun paintGetObb(paint: Long, points: FloatArray): Int = Jni.paintGetObb(paint, points)
    actual fun paintSetMaskMethod(paint: Long, target: Long, method: Int): Int = Jni.paintSetMaskMethod(paint, target, method)
    actual fun paintGetMaskMethod(paint: Long, target: Long): Int = Jni.paintGetMaskMethod(paint, target)
    actual fun paintSetClip(paint: Long, clipper: Long): Int = Jni.paintSetClip(paint, clipper)
    actual fun paintGetClip(paint: Long): Long = Jni.paintGetClip(paint)
    actual fun paintGetParent(paint: Long): Long = Jni.paintGetParent(paint)
    actual fun paintGetType(paint: Long): Int = Jni.paintGetType(paint)
    actual fun paintSetBlendMethod(paint: Long, method: Int): Int = Jni.paintSetBlendMethod(paint, method)
    actual fun paintSetData(paint: Long, data: Long): Int = Jni.paintSetData(paint, data)
    actual fun paintGetData(paint: Long): Long = Jni.paintGetData(paint)

    actual fun shapeNew(): Long = Jni.shapeNew()
    actual fun shapeReset(paint: Long): Int = Jni.shapeReset(paint)
    actual fun shapeMoveTo(paint: Long, x: Float, y: Float): Int = Jni.shapeMoveTo(paint, x, y)
    actual fun shapeLineTo(paint: Long, x: Float, y: Float): Int = Jni.shapeLineTo(paint, x, y)
    actual fun shapeCubicTo(paint: Long, cx1: Float, cy1: Float, cx2: Float, cy2: Float, x: Float, y: Float): Int =
        Jni.shapeCubicTo(paint, cx1, cy1, cx2, cy2, x, y)
    actual fun shapeClose(paint: Long): Int = Jni.shapeClose(paint)
    actual fun shapeAppendRect(paint: Long, x: Float, y: Float, w: Float, h: Float, rx: Float, ry: Float, clockwise: Boolean): Int =
        Jni.shapeAppendRect(paint, x, y, w, h, rx, ry, clockwise)
    actual fun shapeAppendCircle(paint: Long, cx: Float, cy: Float, rx: Float, ry: Float, clockwise: Boolean): Int =
        Jni.shapeAppendCircle(paint, cx, cy, rx, ry, clockwise)
    actual fun shapeAppendPath(paint: Long, commands: ByteArray, points: FloatArray): Int =
        Jni.shapeAppendPath(paint, commands, points)
    actual fun shapeGetPathCommands(paint: Long): ByteArray = Jni.shapeGetPathCommands(paint)
    actual fun shapeGetPathPoints(paint: Long): FloatArray = Jni.shapeGetPathPoints(paint)
    actual fun shapeSetStrokeWidth(paint: Long, width: Float): Int = Jni.shapeSetStrokeWidth(paint, width)
    actual fun shapeGetStrokeWidth(paint: Long): Float = Jni.shapeGetStrokeWidth(paint)
    actual fun shapeSetStrokeColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int = Jni.shapeSetStrokeColor(paint, r, g, b, a)
    actual fun shapeGetStrokeColor(paint: Long): Long = Jni.shapeGetStrokeColor(paint)
    actual fun shapeSetStrokeGradient(paint: Long, gradient: Long): Int = Jni.shapeSetStrokeGradient(paint, gradient)
    actual fun shapeGetStrokeGradient(paint: Long): Long = Jni.shapeGetStrokeGradient(paint)
    actual fun shapeSetStrokeDash(paint: Long, dashes: FloatArray, offset: Float): Int = Jni.shapeSetStrokeDash(paint, dashes, offset)
    actual fun shapeGetStrokeDash(paint: Long): FloatArray = Jni.shapeGetStrokeDash(paint)
    actual fun shapeGetStrokeDashOffset(paint: Long): Float = Jni.shapeGetStrokeDashOffset(paint)
    actual fun shapeSetStrokeCap(paint: Long, cap: Int): Int = Jni.shapeSetStrokeCap(paint, cap)
    actual fun shapeGetStrokeCap(paint: Long): Int = Jni.shapeGetStrokeCap(paint)
    actual fun shapeSetStrokeJoin(paint: Long, join: Int): Int = Jni.shapeSetStrokeJoin(paint, join)
    actual fun shapeGetStrokeJoin(paint: Long): Int = Jni.shapeGetStrokeJoin(paint)
    actual fun shapeSetStrokeMiterLimit(paint: Long, miterLimit: Float): Int = Jni.shapeSetStrokeMiterLimit(paint, miterLimit)
    actual fun shapeGetStrokeMiterLimit(paint: Long): Float = Jni.shapeGetStrokeMiterLimit(paint)
    actual fun shapeSetTrimPath(paint: Long, begin: Float, end: Float, simultaneous: Boolean): Int =
        Jni.shapeSetTrimPath(paint, begin, end, simultaneous)
    actual fun shapeSetFillColor(paint: Long, r: Int, g: Int, b: Int, a: Int): Int = Jni.shapeSetFillColor(paint, r, g, b, a)
    actual fun shapeGetFillColor(paint: Long): Long = Jni.shapeGetFillColor(paint)
    actual fun shapeSetFillRule(paint: Long, rule: Int): Int = Jni.shapeSetFillRule(paint, rule)
    actual fun shapeGetFillRule(paint: Long): Int = Jni.shapeGetFillRule(paint)
    actual fun shapeSetPaintOrder(paint: Long, strokeFirst: Boolean): Int = Jni.shapeSetPaintOrder(paint, strokeFirst)
    actual fun shapeSetGradient(paint: Long, gradient: Long): Int = Jni.shapeSetGradient(paint, gradient)
    actual fun shapeGetGradient(paint: Long): Long = Jni.shapeGetGradient(paint)

    actual fun linearGradientNew(): Long = Jni.linearGradientNew()
    actual fun radialGradientNew(): Long = Jni.radialGradientNew()
    actual fun conicGradientNew(): Long = Jni.conicGradientNew()
    actual fun linearGradientSet(gradient: Long, values: FloatArray): Int = Jni.linearGradientSet(gradient, values)
    actual fun linearGradientGet(gradient: Long, values: FloatArray): Int = Jni.linearGradientGet(gradient, values)
    actual fun radialGradientSet(gradient: Long, values: FloatArray): Int = Jni.radialGradientSet(gradient, values)
    actual fun radialGradientGet(gradient: Long, values: FloatArray): Int = Jni.radialGradientGet(gradient, values)
    actual fun conicGradientSet(gradient: Long, values: FloatArray): Int = Jni.conicGradientSet(gradient, values)
    actual fun conicGradientGet(gradient: Long, values: FloatArray): Int = Jni.conicGradientGet(gradient, values)
    actual fun gradientSetColorStops(gradient: Long, stops: FloatArray): Int = Jni.gradientSetColorStops(gradient, stops)
    actual fun gradientGetColorStops(gradient: Long): FloatArray = Jni.gradientGetColorStops(gradient)
    actual fun gradientSetSpread(gradient: Long, spread: Int): Int = Jni.gradientSetSpread(gradient, spread)
    actual fun gradientGetSpread(gradient: Long): Int = Jni.gradientGetSpread(gradient)
    actual fun gradientSetTransform(gradient: Long, matrix: FloatArray): Int = Jni.gradientSetTransform(gradient, matrix)
    actual fun gradientGetTransform(gradient: Long, matrix: FloatArray): Int = Jni.gradientGetTransform(gradient, matrix)
    actual fun gradientGetType(gradient: Long): Int = Jni.gradientGetType(gradient)
    actual fun gradientDuplicate(gradient: Long): Long = Jni.gradientDuplicate(gradient)
    actual fun gradientDel(gradient: Long): Int = Jni.gradientDel(gradient)

    actual fun pictureNew(): Long = Jni.pictureNew()
    actual fun pictureLoad(picture: Long, path: String): Int = Jni.pictureLoad(picture, path)
    actual fun pictureLoadData(picture: Long, data: ByteArray, mimeType: String?, resourcePath: String?, copy: Boolean): Int =
        Jni.pictureLoadData(picture, data, mimeType, resourcePath, copy)
    actual fun pictureLoadRaw(picture: Long, pixels: IntArray, width: Int, height: Int, colorspace: Int, copy: Boolean): Int =
        Jni.pictureLoadRaw(picture, pixels, width, height, colorspace, copy)
    actual fun pictureSetSize(picture: Long, width: Float, height: Float): Int = Jni.pictureSetSize(picture, width, height)
    actual fun pictureGetSize(picture: Long, size: FloatArray): Int = Jni.pictureGetSize(picture, size)
    actual fun pictureSetOrigin(picture: Long, x: Float, y: Float): Int = Jni.pictureSetOrigin(picture, x, y)
    actual fun pictureGetOrigin(picture: Long, origin: FloatArray): Int = Jni.pictureGetOrigin(picture, origin)
    actual fun pictureGetPaint(picture: Long, id: Int): Long = Jni.pictureGetPaint(picture, id)
    actual fun pictureSetFilter(picture: Long, method: Int): Int = Jni.pictureSetFilter(picture, method)
    actual fun pictureSetAccessible(picture: Long, accessible: Boolean): Int = Jni.pictureSetAccessible(picture, accessible)

    actual fun sceneNew(): Long = Jni.sceneNew()
    actual fun sceneAdd(scene: Long, paint: Long): Int = Jni.sceneAdd(scene, paint)
    actual fun sceneInsert(scene: Long, target: Long, at: Long): Int = Jni.sceneInsert(scene, target, at)
    actual fun sceneRemove(scene: Long, paint: Long): Int = Jni.sceneRemove(scene, paint)
    actual fun sceneClearEffects(scene: Long): Int = Jni.sceneClearEffects(scene)
    actual fun sceneAddGaussianBlur(scene: Long, sigma: Double, direction: Int, border: Int, quality: Int): Int =
        Jni.sceneAddGaussianBlur(scene, sigma, direction, border, quality)
    actual fun sceneAddMotionBlur(scene: Long, distance: Double, angle: Double, quality: Int): Int =
        Jni.sceneAddMotionBlur(scene, distance, angle, quality)
    actual fun sceneAddDropShadow(scene: Long, r: Int, g: Int, b: Int, a: Int, angle: Double, distance: Double, sigma: Double, quality: Int): Int =
        Jni.sceneAddDropShadow(scene, r, g, b, a, angle, distance, sigma, quality)
    actual fun sceneAddFill(scene: Long, r: Int, g: Int, b: Int, a: Int): Int = Jni.sceneAddFill(scene, r, g, b, a)
    actual fun sceneAddTint(scene: Long, blackR: Int, blackG: Int, blackB: Int, whiteR: Int, whiteG: Int, whiteB: Int, intensity: Double): Int =
        Jni.sceneAddTint(scene, blackR, blackG, blackB, whiteR, whiteG, whiteB, intensity)
    actual fun sceneAddTritone(scene: Long, shadowR: Int, shadowG: Int, shadowB: Int, midtoneR: Int, midtoneG: Int, midtoneB: Int, highlightR: Int, highlightG: Int, highlightB: Int, blend: Int): Int =
        Jni.sceneAddTritone(scene, shadowR, shadowG, shadowB, midtoneR, midtoneG, midtoneB, highlightR, highlightG, highlightB, blend)

    actual fun textNew(): Long = Jni.textNew()
    actual fun textSetFont(text: Long, name: String): Int = Jni.textSetFont(text, name)
    actual fun textSetSize(text: Long, size: Float): Int = Jni.textSetSize(text, size)
    actual fun textSetText(text: Long, value: String): Int = Jni.textSetText(text, value)
    actual fun textGetText(text: Long): String = Jni.textGetText(text) ?: ""
    actual fun textAlign(text: Long, x: Float, y: Float): Int = Jni.textAlign(text, x, y)
    actual fun textLayout(text: Long, width: Float, height: Float): Int = Jni.textLayout(text, width, height)
    actual fun textWrapMode(text: Long, mode: Int): Int = Jni.textWrapMode(text, mode)
    actual fun textLineCount(text: Long): Int = Jni.textLineCount(text)
    actual fun textSpacing(text: Long, letter: Float, line: Float): Int = Jni.textSpacing(text, letter, line)
    actual fun textSetItalic(text: Long, shear: Float): Int = Jni.textSetItalic(text, shear)
    actual fun textSetOutline(text: Long, width: Float, r: Int, g: Int, b: Int): Int = Jni.textSetOutline(text, width, r, g, b)
    actual fun textSetColor(text: Long, r: Int, g: Int, b: Int): Int = Jni.textSetColor(text, r, g, b)
    actual fun textSetGradient(text: Long, gradient: Long): Int = Jni.textSetGradient(text, gradient)
    actual fun textGetMetrics(text: Long, metrics: FloatArray): Int = Jni.textGetMetrics(text, metrics)
    actual fun textGetGlyphMetrics(text: Long, ch: String, metrics: FloatArray): String? =
        Jni.textGetGlyphMetrics(text, ch, metrics)
    actual fun textGetLength(text: Long): Int = Jni.textGetLength(text)
    actual fun fontLoad(path: String): Int = Jni.fontLoad(path)
    actual fun fontLoadData(name: String, data: ByteArray, mimeType: String?, copy: Boolean): Int =
        Jni.fontLoadData(name, data, mimeType, copy)
    actual fun fontUnload(path: String): Int = Jni.fontUnload(path)

    actual fun saverNew(): Long = Jni.saverNew()
    actual fun saverSavePaint(saver: Long, paint: Long, path: String, quality: Int): Int =
        Jni.saverSavePaint(saver, paint, path, quality)
    actual fun saverSaveAnimation(saver: Long, animation: Long, path: String, quality: Int, fps: Int): Int =
        Jni.saverSaveAnimation(saver, animation, path, quality, fps)
    actual fun saverSync(saver: Long): Int = Jni.saverSync(saver)
    actual fun saverDel(saver: Long): Int = Jni.saverDel(saver)

    actual fun animationNew(): Long = Jni.animationNew()
    actual fun animationSetFrame(animation: Long, frame: Float): Int = Jni.animationSetFrame(animation, frame)
    actual fun animationGetPicture(animation: Long): Long = Jni.animationGetPicture(animation)
    actual fun animationGetFrame(animation: Long): Float = Jni.animationGetFrame(animation)
    actual fun animationGetTotalFrame(animation: Long): Float = Jni.animationGetTotalFrame(animation)
    actual fun animationGetDuration(animation: Long): Float = Jni.animationGetDuration(animation)
    actual fun animationSetSegment(animation: Long, begin: Float, end: Float): Int = Jni.animationSetSegment(animation, begin, end)
    actual fun animationGetSegment(animation: Long, segment: FloatArray): Int = Jni.animationGetSegment(animation, segment)
    actual fun animationDel(animation: Long): Int = Jni.animationDel(animation)

    actual fun lottieAnimationNew(): Long = Jni.lottieAnimationNew()
    actual fun lottieGenSlot(animation: Long, slot: String): Int = Jni.lottieGenSlot(animation, slot)
    actual fun lottieApplySlot(animation: Long, id: Int): Int = Jni.lottieApplySlot(animation, id)
    actual fun lottieDelSlot(animation: Long, id: Int): Int = Jni.lottieDelSlot(animation, id)
    actual fun lottieSetMarker(animation: Long, marker: String): Int = Jni.lottieSetMarker(animation, marker)
    actual fun lottieGetMarkersCount(animation: Long): Int = Jni.lottieGetMarkersCount(animation)
    actual fun lottieGetMarkerInfo(animation: Long, index: Int, info: FloatArray): String? =
        Jni.lottieGetMarkerInfo(animation, index, info)
    actual fun lottieTween(animation: Long, from: Float, to: Float, progress: Float): Int = Jni.lottieTween(animation, from, to, progress)
    actual fun lottieTweenTo(animation: Long, to: Float): Int = Jni.lottieTweenTo(animation, to)
    actual fun lottieTweenGo(animation: Long, progress: Float): Int = Jni.lottieTweenGo(animation, progress)
    actual fun lottieSetQuality(animation: Long, quality: Int): Int = Jni.lottieSetQuality(animation, quality)
    actual fun lottieExpressionsSupported(): Boolean = Jni.lottieExpressionsSupported()
    actual fun lottieSetVolume(animation: Long, volume: Float): Int = Jni.lottieSetVolume(animation, volume)
    actual fun lottieGetVolume(animation: Long): Float = Jni.lottieGetVolume(animation)

    actual fun accessorNew(): Long = Jni.accessorNew()
    actual fun accessorDel(accessor: Long): Int = Jni.accessorDel(accessor)
    actual fun accessorSet(accessor: Long, paint: Long, callback: (Long) -> Boolean): Int =
        Jni.accessorSet(accessor, paint, callback)
    actual fun accessorGenerateId(name: String): Int = Jni.accessorGenerateId(name)
    actual fun accessorGetName(accessor: Long, id: Int): String? = Jni.accessorGetName(accessor, id)
}
