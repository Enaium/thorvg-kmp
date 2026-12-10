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

// JNI bridge for thorvg-kmp.
//
// Every function maps 1:1 to an `external fun` on the Kotlin `Jni` object
// (thorvg-kmp/src/jvmMain/kotlin/cn/enaium/thorvg/Jni.kt). ThorVG itself is
// linked statically, so the produced libthorvg_jni is self-contained.

#include <jni.h>
#include <thorvg_capi.h>

#include <cmath>
#include <cstdint>
#include <cstdlib>
#include <cstring>
#include <string>
#include <vector>

#define JNI_FN(ret, name) \
    extern "C" JNIEXPORT ret JNICALL Java_cn_enaium_thorvg_Jni_##name

#define PAINT(h) reinterpret_cast<Tvg_Paint>(static_cast<intptr_t>(h))
#define CANVAS(h) reinterpret_cast<Tvg_Canvas>(static_cast<intptr_t>(h))
#define GRADIENT(h) reinterpret_cast<Tvg_Gradient>(static_cast<intptr_t>(h))
#define ANIMATION(h) reinterpret_cast<Tvg_Animation>(static_cast<intptr_t>(h))
#define SAVER(h) reinterpret_cast<Tvg_Saver>(static_cast<intptr_t>(h))
#define ACCESSOR(h) reinterpret_cast<Tvg_Accessor>(static_cast<intptr_t>(h))

static inline jlong handleOf(const void* pointer) {
    return static_cast<jlong>(reinterpret_cast<intptr_t>(pointer));
}

static inline std::string toUtf8(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string out(chars);
    env->ReleaseStringUTFChars(value, chars);
    return out;
}

static inline jstring fromUtf8(JNIEnv* env, const char* value) {
    return value != nullptr ? env->NewStringUTF(value) : nullptr;
}

static inline jlong packColor(uint8_t r, uint8_t g, uint8_t b, uint8_t a) {
    return (static_cast<jlong>(r) << 24) | (static_cast<jlong>(g) << 16) |
           (static_cast<jlong>(b) << 8) | static_cast<jlong>(a);
}

// ===========================================================================
// Engine
// ===========================================================================

JNI_FN(jint, engineInit)(JNIEnv*, jobject, jint threads) {
    return static_cast<jint>(tvg_engine_init(static_cast<unsigned>(threads)));
}

JNI_FN(jint, engineTerm)(JNIEnv*, jobject) {
    return static_cast<jint>(tvg_engine_term());
}

JNI_FN(jstring, engineVersion)(JNIEnv* env, jobject) {
    uint32_t major = 0, minor = 0, micro = 0;
    const char* version = nullptr;
    tvg_engine_version(&major, &minor, &micro, &version);
    return fromUtf8(env, version != nullptr ? version : "");
}

// ===========================================================================
// Native pixel buffers
// ===========================================================================

JNI_FN(jlong, bufferAlloc)(JNIEnv*, jobject, jint bytes) {
    if (bytes <= 0) return 0;
    return handleOf(std::calloc(static_cast<size_t>(bytes), 1));
}

JNI_FN(void, bufferFree)(JNIEnv*, jobject, jlong pointer) {
    std::free(reinterpret_cast<void*>(static_cast<intptr_t>(pointer)));
}

JNI_FN(void, bufferRead)(JNIEnv* env, jobject, jlong pointer, jintArray destination, jint count) {
    if (pointer == 0 || destination == nullptr || count <= 0) return;
    auto* source = reinterpret_cast<jint*>(static_cast<intptr_t>(pointer));
    env->SetIntArrayRegion(destination, 0, count, source);
}

JNI_FN(void, bufferWrite)(JNIEnv* env, jobject, jlong pointer, jintArray source, jint count) {
    if (pointer == 0 || source == nullptr || count <= 0) return;
    auto* destination = reinterpret_cast<jint*>(static_cast<intptr_t>(pointer));
    env->GetIntArrayRegion(source, 0, count, destination);
}

// ===========================================================================
// Canvas
// ===========================================================================

JNI_FN(jlong, swCanvasCreate)(JNIEnv*, jobject, jint option) {
    return handleOf(tvg_swcanvas_create(static_cast<Tvg_Engine_Option>(option)));
}

JNI_FN(jint, swCanvasSetTarget)(JNIEnv*, jobject, jlong canvas, jlong buffer, jint stride,
                                jint width, jint height, jint colorspace) {
    return static_cast<jint>(tvg_swcanvas_set_target(
        CANVAS(canvas), reinterpret_cast<uint32_t*>(static_cast<intptr_t>(buffer)),
        static_cast<uint32_t>(stride), static_cast<uint32_t>(width),
        static_cast<uint32_t>(height), static_cast<Tvg_Colorspace>(colorspace)));
}

JNI_FN(jint, canvasDestroy)(JNIEnv*, jobject, jlong canvas) {
    return static_cast<jint>(tvg_canvas_destroy(CANVAS(canvas)));
}

JNI_FN(jint, canvasAdd)(JNIEnv*, jobject, jlong canvas, jlong paint) {
    return static_cast<jint>(tvg_canvas_add(CANVAS(canvas), PAINT(paint)));
}

JNI_FN(jint, canvasInsert)(JNIEnv*, jobject, jlong canvas, jlong target, jlong at) {
    return static_cast<jint>(tvg_canvas_insert(CANVAS(canvas), PAINT(target), PAINT(at)));
}

JNI_FN(jint, canvasRemove)(JNIEnv*, jobject, jlong canvas, jlong paint) {
    return static_cast<jint>(tvg_canvas_remove(CANVAS(canvas), PAINT(paint)));
}

JNI_FN(jint, canvasUpdate)(JNIEnv*, jobject, jlong canvas) {
    return static_cast<jint>(tvg_canvas_update(CANVAS(canvas)));
}

JNI_FN(jint, canvasDraw)(JNIEnv*, jobject, jlong canvas, jboolean clear) {
    return static_cast<jint>(tvg_canvas_draw(CANVAS(canvas), clear == JNI_TRUE));
}

JNI_FN(jint, canvasSync)(JNIEnv*, jobject, jlong canvas) {
    return static_cast<jint>(tvg_canvas_sync(CANVAS(canvas)));
}

JNI_FN(jint, canvasDirtyRegionsCount)(JNIEnv*, jobject, jlong canvas) {
    return static_cast<jint>(tvg_canvas_get_dirty_regions_cnt(CANVAS(canvas)));
}

JNI_FN(jint, canvasDirtyRegions)(JNIEnv* env, jobject, jlong canvas, jintArray regions) {
    if (regions == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize length = env->GetArrayLength(regions);
    const uint32_t count = static_cast<uint32_t>(length / 4);
    if (count == 0) return TVG_RESULT_INVALID_ARGUMENT;
    std::vector<Tvg_Region> output(count);
    const auto result = tvg_canvas_get_dirty_regions(CANVAS(canvas), output.data(), count);
    if (result == TVG_RESULT_SUCCESS) {
        std::vector<jint> flat(count * 4);
        for (uint32_t i = 0; i < count; ++i) {
            flat[i * 4] = output[i].xMin;
            flat[i * 4 + 1] = output[i].yMin;
            flat[i * 4 + 2] = output[i].xMax;
            flat[i * 4 + 3] = output[i].yMax;
        }
        env->SetIntArrayRegion(regions, 0, static_cast<jsize>(flat.size()), flat.data());
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, canvasSetViewport)(JNIEnv*, jobject, jlong canvas, jint x, jint y, jint w, jint h) {
    return static_cast<jint>(tvg_canvas_set_viewport(CANVAS(canvas), x, y, w, h));
}

// ===========================================================================
// Paint
// ===========================================================================

JNI_FN(jint, paintRel)(JNIEnv*, jobject, jlong paint) {
    return static_cast<jint>(tvg_paint_rel(PAINT(paint)));
}

JNI_FN(jint, paintRef)(JNIEnv*, jobject, jlong paint) {
    return static_cast<jint>(tvg_paint_ref(PAINT(paint)));
}

JNI_FN(jint, paintUnref)(JNIEnv*, jobject, jlong paint, jboolean free) {
    return static_cast<jint>(tvg_paint_unref(PAINT(paint), free == JNI_TRUE));
}

JNI_FN(jint, paintGetRef)(JNIEnv*, jobject, jlong paint) {
    return static_cast<jint>(tvg_paint_get_ref(PAINT(paint)));
}

JNI_FN(jint, paintSetVisible)(JNIEnv*, jobject, jlong paint, jboolean visible) {
    return static_cast<jint>(tvg_paint_set_visible(PAINT(paint), visible == JNI_TRUE));
}

JNI_FN(jboolean, paintGetVisible)(JNIEnv*, jobject, jlong paint) {
    return tvg_paint_get_visible(PAINT(paint)) ? JNI_TRUE : JNI_FALSE;
}

JNI_FN(jint, paintSetId)(JNIEnv*, jobject, jlong paint, jint id) {
    return static_cast<jint>(tvg_paint_set_id(PAINT(paint), static_cast<uint32_t>(id)));
}

JNI_FN(jint, paintGetId)(JNIEnv*, jobject, jlong paint) {
    return static_cast<jint>(tvg_paint_get_id(PAINT(paint)));
}

JNI_FN(jint, paintSetOpacity)(JNIEnv*, jobject, jlong paint, jint opacity) {
    return static_cast<jint>(tvg_paint_set_opacity(PAINT(paint), static_cast<uint8_t>(opacity)));
}

JNI_FN(jint, paintGetOpacity)(JNIEnv*, jobject, jlong paint) {
    uint8_t value = 0;
    if (tvg_paint_get_opacity(PAINT(paint), &value) != TVG_RESULT_SUCCESS) return -1;
    return value;
}

JNI_FN(jint, paintScale)(JNIEnv*, jobject, jlong paint, jfloat factor) {
    return static_cast<jint>(tvg_paint_scale(PAINT(paint), factor));
}

JNI_FN(jint, paintRotate)(JNIEnv*, jobject, jlong paint, jfloat degrees) {
    return static_cast<jint>(tvg_paint_rotate(PAINT(paint), degrees));
}

JNI_FN(jint, paintTranslate)(JNIEnv*, jobject, jlong paint, jfloat x, jfloat y) {
    return static_cast<jint>(tvg_paint_translate(PAINT(paint), x, y));
}

JNI_FN(jint, paintSetTransform)(JNIEnv* env, jobject, jlong paint, jfloatArray matrix) {
    if (matrix == nullptr || env->GetArrayLength(matrix) < 9) return TVG_RESULT_INVALID_ARGUMENT;
    jfloat values[9];
    env->GetFloatArrayRegion(matrix, 0, 9, values);
    Tvg_Matrix m;
    m.e11 = values[0]; m.e12 = values[1]; m.e13 = values[2];
    m.e21 = values[3]; m.e22 = values[4]; m.e23 = values[5];
    m.e31 = values[6]; m.e32 = values[7]; m.e33 = values[8];
    return static_cast<jint>(tvg_paint_set_transform(PAINT(paint), &m));
}

JNI_FN(jint, paintGetTransform)(JNIEnv* env, jobject, jlong paint, jfloatArray matrix) {
    if (matrix == nullptr || env->GetArrayLength(matrix) < 9) return TVG_RESULT_INVALID_ARGUMENT;
    Tvg_Matrix m;
    const auto result = tvg_paint_get_transform(PAINT(paint), &m);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[9] = {m.e11, m.e12, m.e13, m.e21, m.e22, m.e23, m.e31, m.e32, m.e33};
        env->SetFloatArrayRegion(matrix, 0, 9, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jlong, paintDuplicate)(JNIEnv*, jobject, jlong paint) {
    return handleOf(tvg_paint_duplicate(PAINT(paint)));
}

JNI_FN(jboolean, paintIntersects)(JNIEnv*, jobject, jlong paint, jint x, jint y, jint w, jint h) {
    return tvg_paint_intersects(PAINT(paint), x, y, w, h) ? JNI_TRUE : JNI_FALSE;
}

JNI_FN(jboolean, paintIntersectsRegion)(JNIEnv*, jobject, jlong paint, jint x, jint y, jint w, jint h, jboolean visibleOnly) {
    return tvg_paint_intersects_region(PAINT(paint), x, y, w, h, visibleOnly == JNI_TRUE) ? JNI_TRUE : JNI_FALSE;
}

JNI_FN(jint, paintGetAabb)(JNIEnv* env, jobject, jlong paint, jfloatArray bounds) {
    if (bounds == nullptr || env->GetArrayLength(bounds) < 4) return TVG_RESULT_INVALID_ARGUMENT;
    float x = 0, y = 0, w = 0, h = 0;
    const auto result = tvg_paint_get_aabb(PAINT(paint), &x, &y, &w, &h);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[4] = {x, y, w, h};
        env->SetFloatArrayRegion(bounds, 0, 4, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, paintGetObb)(JNIEnv* env, jobject, jlong paint, jfloatArray points) {
    if (points == nullptr || env->GetArrayLength(points) < 8) return TVG_RESULT_INVALID_ARGUMENT;
    Tvg_Point pt4[4];
    const auto result = tvg_paint_get_obb(PAINT(paint), pt4);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[8] = {pt4[0].x, pt4[0].y, pt4[1].x, pt4[1].y,
                            pt4[2].x, pt4[2].y, pt4[3].x, pt4[3].y};
        env->SetFloatArrayRegion(points, 0, 8, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, paintSetMaskMethod)(JNIEnv*, jobject, jlong paint, jlong target, jint method) {
    return static_cast<jint>(tvg_paint_set_mask_method(PAINT(paint), PAINT(target), static_cast<Tvg_Mask_Method>(method)));
}

JNI_FN(jint, paintGetMaskMethod)(JNIEnv*, jobject, jlong paint, jlong target) {
    Tvg_Mask_Method method = TVG_MASK_METHOD_NONE;
    if (tvg_paint_get_mask_method(PAINT(paint), PAINT(target), &method) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(method);
}

JNI_FN(jint, paintSetClip)(JNIEnv*, jobject, jlong paint, jlong clipper) {
    return static_cast<jint>(tvg_paint_set_clip(PAINT(paint), PAINT(clipper)));
}

JNI_FN(jlong, paintGetClip)(JNIEnv*, jobject, jlong paint) {
    return handleOf(tvg_paint_get_clip(PAINT(paint)));
}

JNI_FN(jlong, paintGetParent)(JNIEnv*, jobject, jlong paint) {
    return handleOf(tvg_paint_get_parent(PAINT(paint)));
}

JNI_FN(jint, paintGetType)(JNIEnv*, jobject, jlong paint) {
    Tvg_Type type = TVG_TYPE_UNDEF;
    if (tvg_paint_get_type(PAINT(paint), &type) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(type);
}

JNI_FN(jint, paintSetBlendMethod)(JNIEnv*, jobject, jlong paint, jint method) {
    return static_cast<jint>(tvg_paint_set_blend_method(PAINT(paint), static_cast<Tvg_Blend_Method>(method)));
}

JNI_FN(jint, paintSetData)(JNIEnv*, jobject, jlong paint, jlong data) {
    return static_cast<jint>(tvg_paint_set_data(PAINT(paint), reinterpret_cast<void*>(static_cast<intptr_t>(data))));
}

JNI_FN(jlong, paintGetData)(JNIEnv*, jobject, jlong paint) {
    return handleOf(tvg_paint_get_data(PAINT(paint)));
}

// ===========================================================================
// Shape
// ===========================================================================

JNI_FN(jlong, shapeNew)(JNIEnv*, jobject) {
    return handleOf(tvg_shape_new());
}

JNI_FN(jint, shapeReset)(JNIEnv*, jobject, jlong paint) {
    return static_cast<jint>(tvg_shape_reset(PAINT(paint)));
}

JNI_FN(jint, shapeMoveTo)(JNIEnv*, jobject, jlong paint, jfloat x, jfloat y) {
    return static_cast<jint>(tvg_shape_move_to(PAINT(paint), x, y));
}

JNI_FN(jint, shapeLineTo)(JNIEnv*, jobject, jlong paint, jfloat x, jfloat y) {
    return static_cast<jint>(tvg_shape_line_to(PAINT(paint), x, y));
}

JNI_FN(jint, shapeCubicTo)(JNIEnv*, jobject, jlong paint, jfloat cx1, jfloat cy1, jfloat cx2, jfloat cy2, jfloat x, jfloat y) {
    return static_cast<jint>(tvg_shape_cubic_to(PAINT(paint), cx1, cy1, cx2, cy2, x, y));
}

JNI_FN(jint, shapeClose)(JNIEnv*, jobject, jlong paint) {
    return static_cast<jint>(tvg_shape_close(PAINT(paint)));
}

JNI_FN(jint, shapeAppendRect)(JNIEnv*, jobject, jlong paint, jfloat x, jfloat y, jfloat w, jfloat h, jfloat rx, jfloat ry, jboolean clockwise) {
    return static_cast<jint>(tvg_shape_append_rect(PAINT(paint), x, y, w, h, rx, ry, clockwise == JNI_TRUE));
}

JNI_FN(jint, shapeAppendCircle)(JNIEnv*, jobject, jlong paint, jfloat cx, jfloat cy, jfloat rx, jfloat ry, jboolean clockwise) {
    return static_cast<jint>(tvg_shape_append_circle(PAINT(paint), cx, cy, rx, ry, clockwise == JNI_TRUE));
}

JNI_FN(jint, shapeAppendPath)(JNIEnv* env, jobject, jlong paint, jbyteArray commands, jfloatArray points) {
    if (commands == nullptr || points == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize commandCount = env->GetArrayLength(commands);
    const jsize pointCount = env->GetArrayLength(points) / 2;
    if (commandCount == 0) return TVG_RESULT_INVALID_ARGUMENT;

    jbyte* commandBytes = env->GetByteArrayElements(commands, nullptr);
    jfloat* pointValues = env->GetFloatArrayElements(points, nullptr);
    if (commandBytes == nullptr || pointValues == nullptr) {
        if (commandBytes != nullptr) env->ReleaseByteArrayElements(commands, commandBytes, JNI_ABORT);
        if (pointValues != nullptr) env->ReleaseFloatArrayElements(points, pointValues, JNI_ABORT);
        return TVG_RESULT_FAILED_ALLOCATION;
    }

    std::vector<Tvg_Point> pts(static_cast<size_t>(pointCount));
    for (jsize i = 0; i < pointCount; ++i) {
        pts[static_cast<size_t>(i)].x = pointValues[i * 2];
        pts[static_cast<size_t>(i)].y = pointValues[i * 2 + 1];
    }
    const auto result = tvg_shape_append_path(
        PAINT(paint), reinterpret_cast<const Tvg_Path_Command*>(commandBytes),
        static_cast<uint32_t>(commandCount), pts.data(), static_cast<uint32_t>(pointCount));
    env->ReleaseByteArrayElements(commands, commandBytes, JNI_ABORT);
    env->ReleaseFloatArrayElements(points, pointValues, JNI_ABORT);
    return static_cast<jint>(result);
}

JNI_FN(jbyteArray, shapeGetPathCommands)(JNIEnv* env, jobject, jlong paint) {
    const Tvg_Path_Command* commands = nullptr;
    uint32_t commandCount = 0;
    const Tvg_Point* points = nullptr;
    uint32_t pointCount = 0;
    if (tvg_shape_get_path(PAINT(paint), &commands, &commandCount, &points, &pointCount) != TVG_RESULT_SUCCESS ||
        commands == nullptr || commandCount == 0) {
        return env->NewByteArray(0);
    }
    jbyteArray out = env->NewByteArray(static_cast<jsize>(commandCount));
    if (out != nullptr) {
        env->SetByteArrayRegion(out, 0, static_cast<jsize>(commandCount),
                                reinterpret_cast<const jbyte*>(commands));
    }
    return out;
}

JNI_FN(jfloatArray, shapeGetPathPoints)(JNIEnv* env, jobject, jlong paint) {
    const Tvg_Path_Command* commands = nullptr;
    uint32_t commandCount = 0;
    const Tvg_Point* points = nullptr;
    uint32_t pointCount = 0;
    if (tvg_shape_get_path(PAINT(paint), &commands, &commandCount, &points, &pointCount) != TVG_RESULT_SUCCESS ||
        points == nullptr || pointCount == 0) {
        return env->NewFloatArray(0);
    }
    std::vector<jfloat> flat(static_cast<size_t>(pointCount) * 2);
    for (uint32_t i = 0; i < pointCount; ++i) {
        flat[i * 2] = points[i].x;
        flat[i * 2 + 1] = points[i].y;
    }
    jfloatArray out = env->NewFloatArray(static_cast<jsize>(flat.size()));
    if (out != nullptr) {
        env->SetFloatArrayRegion(out, 0, static_cast<jsize>(flat.size()), flat.data());
    }
    return out;
}

JNI_FN(jint, shapeSetStrokeWidth)(JNIEnv*, jobject, jlong paint, jfloat width) {
    return static_cast<jint>(tvg_shape_set_stroke_width(PAINT(paint), width));
}

JNI_FN(jfloat, shapeGetStrokeWidth)(JNIEnv*, jobject, jlong paint) {
    float width = 0;
    if (tvg_shape_get_stroke_width(PAINT(paint), &width) != TVG_RESULT_SUCCESS) return NAN;
    return width;
}

JNI_FN(jint, shapeSetStrokeColor)(JNIEnv*, jobject, jlong paint, jint r, jint g, jint b, jint a) {
    return static_cast<jint>(tvg_shape_set_stroke_color(
        PAINT(paint), static_cast<uint8_t>(r), static_cast<uint8_t>(g),
        static_cast<uint8_t>(b), static_cast<uint8_t>(a)));
}

JNI_FN(jlong, shapeGetStrokeColor)(JNIEnv*, jobject, jlong paint) {
    uint8_t r = 0, g = 0, b = 0, a = 0;
    if (tvg_shape_get_stroke_color(PAINT(paint), &r, &g, &b, &a) != TVG_RESULT_SUCCESS) return -1;
    return packColor(r, g, b, a);
}

JNI_FN(jint, shapeSetStrokeGradient)(JNIEnv*, jobject, jlong paint, jlong gradient) {
    return static_cast<jint>(tvg_shape_set_stroke_gradient(PAINT(paint), GRADIENT(gradient)));
}

JNI_FN(jlong, shapeGetStrokeGradient)(JNIEnv*, jobject, jlong paint) {
    Tvg_Gradient gradient = nullptr;
    if (tvg_shape_get_stroke_gradient(PAINT(paint), &gradient) != TVG_RESULT_SUCCESS) return 0;
    return handleOf(gradient);
}

JNI_FN(jint, shapeSetStrokeDash)(JNIEnv* env, jobject, jlong paint, jfloatArray dashes, jfloat offset) {
    if (dashes == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize count = env->GetArrayLength(dashes);
    jfloat* values = env->GetFloatArrayElements(dashes, nullptr);
    if (values == nullptr) return TVG_RESULT_FAILED_ALLOCATION;
    const auto result = tvg_shape_set_stroke_dash(
        PAINT(paint), values, static_cast<uint32_t>(count), offset);
    env->ReleaseFloatArrayElements(dashes, values, JNI_ABORT);
    return static_cast<jint>(result);
}

JNI_FN(jfloatArray, shapeGetStrokeDash)(JNIEnv* env, jobject, jlong paint) {
    const float* pattern = nullptr;
    uint32_t count = 0;
    float offset = 0;
    if (tvg_shape_get_stroke_dash(PAINT(paint), &pattern, &count, &offset) != TVG_RESULT_SUCCESS ||
        pattern == nullptr || count == 0) {
        return env->NewFloatArray(0);
    }
    jfloatArray out = env->NewFloatArray(static_cast<jsize>(count));
    if (out != nullptr) {
        env->SetFloatArrayRegion(out, 0, static_cast<jsize>(count), pattern);
    }
    return out;
}

JNI_FN(jfloat, shapeGetStrokeDashOffset)(JNIEnv*, jobject, jlong paint) {
    const float* pattern = nullptr;
    uint32_t count = 0;
    float offset = 0;
    if (tvg_shape_get_stroke_dash(PAINT(paint), &pattern, &count, &offset) != TVG_RESULT_SUCCESS) return NAN;
    return offset;
}

JNI_FN(jint, shapeSetStrokeCap)(JNIEnv*, jobject, jlong paint, jint cap) {
    return static_cast<jint>(tvg_shape_set_stroke_cap(PAINT(paint), static_cast<Tvg_Stroke_Cap>(cap)));
}

JNI_FN(jint, shapeGetStrokeCap)(JNIEnv*, jobject, jlong paint) {
    Tvg_Stroke_Cap cap = TVG_STROKE_CAP_BUTT;
    if (tvg_shape_get_stroke_cap(PAINT(paint), &cap) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(cap);
}

JNI_FN(jint, shapeSetStrokeJoin)(JNIEnv*, jobject, jlong paint, jint join) {
    return static_cast<jint>(tvg_shape_set_stroke_join(PAINT(paint), static_cast<Tvg_Stroke_Join>(join)));
}

JNI_FN(jint, shapeGetStrokeJoin)(JNIEnv*, jobject, jlong paint) {
    Tvg_Stroke_Join join = TVG_STROKE_JOIN_MITER;
    if (tvg_shape_get_stroke_join(PAINT(paint), &join) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(join);
}

JNI_FN(jint, shapeSetStrokeMiterLimit)(JNIEnv*, jobject, jlong paint, jfloat miterLimit) {
    return static_cast<jint>(tvg_shape_set_stroke_miterlimit(PAINT(paint), miterLimit));
}

JNI_FN(jfloat, shapeGetStrokeMiterLimit)(JNIEnv*, jobject, jlong paint) {
    float miterLimit = 0;
    if (tvg_shape_get_stroke_miterlimit(PAINT(paint), &miterLimit) != TVG_RESULT_SUCCESS) return NAN;
    return miterLimit;
}

JNI_FN(jint, shapeSetTrimPath)(JNIEnv*, jobject, jlong paint, jfloat begin, jfloat end, jboolean simultaneous) {
    return static_cast<jint>(tvg_shape_set_trimpath(PAINT(paint), begin, end, simultaneous == JNI_TRUE));
}

JNI_FN(jint, shapeSetFillColor)(JNIEnv*, jobject, jlong paint, jint r, jint g, jint b, jint a) {
    return static_cast<jint>(tvg_shape_set_fill_color(
        PAINT(paint), static_cast<uint8_t>(r), static_cast<uint8_t>(g),
        static_cast<uint8_t>(b), static_cast<uint8_t>(a)));
}

JNI_FN(jlong, shapeGetFillColor)(JNIEnv*, jobject, jlong paint) {
    uint8_t r = 0, g = 0, b = 0, a = 0;
    if (tvg_shape_get_fill_color(PAINT(paint), &r, &g, &b, &a) != TVG_RESULT_SUCCESS) return -1;
    return packColor(r, g, b, a);
}

JNI_FN(jint, shapeSetFillRule)(JNIEnv*, jobject, jlong paint, jint rule) {
    return static_cast<jint>(tvg_shape_set_fill_rule(PAINT(paint), static_cast<Tvg_Fill_Rule>(rule)));
}

JNI_FN(jint, shapeGetFillRule)(JNIEnv*, jobject, jlong paint) {
    Tvg_Fill_Rule rule = TVG_FILL_RULE_NON_ZERO;
    if (tvg_shape_get_fill_rule(PAINT(paint), &rule) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(rule);
}

JNI_FN(jint, shapeSetPaintOrder)(JNIEnv*, jobject, jlong paint, jboolean strokeFirst) {
    return static_cast<jint>(tvg_shape_set_paint_order(PAINT(paint), strokeFirst == JNI_TRUE));
}

JNI_FN(jint, shapeSetGradient)(JNIEnv*, jobject, jlong paint, jlong gradient) {
    return static_cast<jint>(tvg_shape_set_gradient(PAINT(paint), GRADIENT(gradient)));
}

JNI_FN(jlong, shapeGetGradient)(JNIEnv*, jobject, jlong paint) {
    Tvg_Gradient gradient = nullptr;
    if (tvg_shape_get_gradient(PAINT(paint), &gradient) != TVG_RESULT_SUCCESS) return 0;
    return handleOf(gradient);
}

// ===========================================================================
// Gradient
// ===========================================================================

JNI_FN(jlong, linearGradientNew)(JNIEnv*, jobject) {
    return handleOf(tvg_linear_gradient_new());
}

JNI_FN(jlong, radialGradientNew)(JNIEnv*, jobject) {
    return handleOf(tvg_radial_gradient_new());
}

JNI_FN(jlong, conicGradientNew)(JNIEnv*, jobject) {
    return handleOf(tvg_conic_gradient_new());
}

JNI_FN(jint, linearGradientSet)(JNIEnv* env, jobject, jlong gradient, jfloatArray values) {
    if (values == nullptr || env->GetArrayLength(values) < 4) return TVG_RESULT_INVALID_ARGUMENT;
    jfloat v[4];
    env->GetFloatArrayRegion(values, 0, 4, v);
    return static_cast<jint>(tvg_linear_gradient_set(GRADIENT(gradient), v[0], v[1], v[2], v[3]));
}

JNI_FN(jint, linearGradientGet)(JNIEnv* env, jobject, jlong gradient, jfloatArray values) {
    if (values == nullptr || env->GetArrayLength(values) < 4) return TVG_RESULT_INVALID_ARGUMENT;
    float x1 = 0, y1 = 0, x2 = 0, y2 = 0;
    const auto result = tvg_linear_gradient_get(GRADIENT(gradient), &x1, &y1, &x2, &y2);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat v[4] = {x1, y1, x2, y2};
        env->SetFloatArrayRegion(values, 0, 4, v);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, radialGradientSet)(JNIEnv* env, jobject, jlong gradient, jfloatArray values) {
    if (values == nullptr || env->GetArrayLength(values) < 6) return TVG_RESULT_INVALID_ARGUMENT;
    jfloat v[6];
    env->GetFloatArrayRegion(values, 0, 6, v);
    return static_cast<jint>(tvg_radial_gradient_set(GRADIENT(gradient), v[0], v[1], v[2], v[3], v[4], v[5]));
}

JNI_FN(jint, radialGradientGet)(JNIEnv* env, jobject, jlong gradient, jfloatArray values) {
    if (values == nullptr || env->GetArrayLength(values) < 6) return TVG_RESULT_INVALID_ARGUMENT;
    float cx = 0, cy = 0, r = 0, fx = 0, fy = 0, fr = 0;
    const auto result = tvg_radial_gradient_get(GRADIENT(gradient), &cx, &cy, &r, &fx, &fy, &fr);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat v[6] = {cx, cy, r, fx, fy, fr};
        env->SetFloatArrayRegion(values, 0, 6, v);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, conicGradientSet)(JNIEnv* env, jobject, jlong gradient, jfloatArray values) {
    if (values == nullptr || env->GetArrayLength(values) < 3) return TVG_RESULT_INVALID_ARGUMENT;
    jfloat v[3];
    env->GetFloatArrayRegion(values, 0, 3, v);
    return static_cast<jint>(tvg_conic_gradient_set(GRADIENT(gradient), v[0], v[1], v[2]));
}

JNI_FN(jint, conicGradientGet)(JNIEnv* env, jobject, jlong gradient, jfloatArray values) {
    if (values == nullptr || env->GetArrayLength(values) < 3) return TVG_RESULT_INVALID_ARGUMENT;
    float cx = 0, cy = 0, angle = 0;
    const auto result = tvg_conic_gradient_get(GRADIENT(gradient), &cx, &cy, &angle);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat v[3] = {cx, cy, angle};
        env->SetFloatArrayRegion(values, 0, 3, v);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, gradientSetColorStops)(JNIEnv* env, jobject, jlong gradient, jfloatArray stops) {
    if (stops == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize length = env->GetArrayLength(stops);
    const uint32_t count = static_cast<uint32_t>(length / 5);
    if (count == 0) return TVG_RESULT_INVALID_ARGUMENT;
    jfloat* values = env->GetFloatArrayElements(stops, nullptr);
    if (values == nullptr) return TVG_RESULT_FAILED_ALLOCATION;
    std::vector<Tvg_Color_Stop> output(count);
    for (uint32_t i = 0; i < count; ++i) {
        output[i].offset = values[i * 5];
        output[i].r = static_cast<uint8_t>(values[i * 5 + 1]);
        output[i].g = static_cast<uint8_t>(values[i * 5 + 2]);
        output[i].b = static_cast<uint8_t>(values[i * 5 + 3]);
        output[i].a = static_cast<uint8_t>(values[i * 5 + 4]);
    }
    env->ReleaseFloatArrayElements(stops, values, JNI_ABORT);
    return static_cast<jint>(tvg_gradient_set_color_stops(GRADIENT(gradient), output.data(), count));
}

JNI_FN(jfloatArray, gradientGetColorStops)(JNIEnv* env, jobject, jlong gradient) {
    const Tvg_Color_Stop* stops = nullptr;
    uint32_t count = 0;
    if (tvg_gradient_get_color_stops(GRADIENT(gradient), &stops, &count) != TVG_RESULT_SUCCESS ||
        stops == nullptr || count == 0) {
        return env->NewFloatArray(0);
    }
    std::vector<jfloat> flat(static_cast<size_t>(count) * 5);
    for (uint32_t i = 0; i < count; ++i) {
        flat[i * 5] = stops[i].offset;
        flat[i * 5 + 1] = stops[i].r;
        flat[i * 5 + 2] = stops[i].g;
        flat[i * 5 + 3] = stops[i].b;
        flat[i * 5 + 4] = stops[i].a;
    }
    jfloatArray out = env->NewFloatArray(static_cast<jsize>(flat.size()));
    if (out != nullptr) {
        env->SetFloatArrayRegion(out, 0, static_cast<jsize>(flat.size()), flat.data());
    }
    return out;
}

JNI_FN(jint, gradientSetSpread)(JNIEnv*, jobject, jlong gradient, jint spread) {
    return static_cast<jint>(tvg_gradient_set_spread(GRADIENT(gradient), static_cast<Tvg_Stroke_Fill>(spread)));
}

JNI_FN(jint, gradientGetSpread)(JNIEnv*, jobject, jlong gradient) {
    Tvg_Stroke_Fill spread = TVG_STROKE_FILL_PAD;
    if (tvg_gradient_get_spread(GRADIENT(gradient), &spread) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(spread);
}

JNI_FN(jint, gradientSetTransform)(JNIEnv* env, jobject, jlong gradient, jfloatArray matrix) {
    if (matrix == nullptr || env->GetArrayLength(matrix) < 9) return TVG_RESULT_INVALID_ARGUMENT;
    jfloat values[9];
    env->GetFloatArrayRegion(matrix, 0, 9, values);
    Tvg_Matrix m;
    m.e11 = values[0]; m.e12 = values[1]; m.e13 = values[2];
    m.e21 = values[3]; m.e22 = values[4]; m.e23 = values[5];
    m.e31 = values[6]; m.e32 = values[7]; m.e33 = values[8];
    return static_cast<jint>(tvg_gradient_set_transform(GRADIENT(gradient), &m));
}

JNI_FN(jint, gradientGetTransform)(JNIEnv* env, jobject, jlong gradient, jfloatArray matrix) {
    if (matrix == nullptr || env->GetArrayLength(matrix) < 9) return TVG_RESULT_INVALID_ARGUMENT;
    Tvg_Matrix m;
    const auto result = tvg_gradient_get_transform(GRADIENT(gradient), &m);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[9] = {m.e11, m.e12, m.e13, m.e21, m.e22, m.e23, m.e31, m.e32, m.e33};
        env->SetFloatArrayRegion(matrix, 0, 9, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, gradientGetType)(JNIEnv*, jobject, jlong gradient) {
    Tvg_Type type = TVG_TYPE_UNDEF;
    if (tvg_gradient_get_type(GRADIENT(gradient), &type) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(type);
}

JNI_FN(jlong, gradientDuplicate)(JNIEnv*, jobject, jlong gradient) {
    return handleOf(tvg_gradient_duplicate(GRADIENT(gradient)));
}

JNI_FN(jint, gradientDel)(JNIEnv*, jobject, jlong gradient) {
    return static_cast<jint>(tvg_gradient_del(GRADIENT(gradient)));
}

// ===========================================================================
// Picture
// ===========================================================================

JNI_FN(jlong, pictureNew)(JNIEnv*, jobject) {
    return handleOf(tvg_picture_new());
}

JNI_FN(jint, pictureLoad)(JNIEnv* env, jobject, jlong picture, jstring path) {
    const std::string value = toUtf8(env, path);
    return static_cast<jint>(tvg_picture_load(PAINT(picture), value.c_str()));
}

JNI_FN(jint, pictureLoadData)(JNIEnv* env, jobject, jlong picture, jbyteArray data,
                              jstring mimeType, jstring resourcePath, jboolean copy) {
    if (data == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize length = env->GetArrayLength(data);
    if (length <= 0) return TVG_RESULT_INVALID_ARGUMENT;
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);
    if (bytes == nullptr) return TVG_RESULT_FAILED_ALLOCATION;
    const std::string mime = toUtf8(env, mimeType);
    const std::string resource = toUtf8(env, resourcePath);
    const auto result = tvg_picture_load_data(
        PAINT(picture), reinterpret_cast<const char*>(bytes), static_cast<uint32_t>(length),
        mime.empty() ? nullptr : mime.c_str(),
        resource.empty() ? nullptr : resource.c_str(),
        copy == JNI_TRUE);
    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return static_cast<jint>(result);
}

JNI_FN(jint, pictureLoadRaw)(JNIEnv* env, jobject, jlong picture, jintArray pixels,
                             jint width, jint height, jint colorspace, jboolean copy) {
    if (pixels == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize length = env->GetArrayLength(pixels);
    if (length < width * height) return TVG_RESULT_INVALID_ARGUMENT;
    jint* values = env->GetIntArrayElements(pixels, nullptr);
    if (values == nullptr) return TVG_RESULT_FAILED_ALLOCATION;
    const auto result = tvg_picture_load_raw(
        PAINT(picture), reinterpret_cast<const uint32_t*>(values),
        static_cast<uint32_t>(width), static_cast<uint32_t>(height),
        static_cast<Tvg_Colorspace>(colorspace), copy == JNI_TRUE);
    env->ReleaseIntArrayElements(pixels, values, JNI_ABORT);
    return static_cast<jint>(result);
}

JNI_FN(jint, pictureSetSize)(JNIEnv*, jobject, jlong picture, jfloat width, jfloat height) {
    return static_cast<jint>(tvg_picture_set_size(PAINT(picture), width, height));
}

JNI_FN(jint, pictureGetSize)(JNIEnv* env, jobject, jlong picture, jfloatArray size) {
    if (size == nullptr || env->GetArrayLength(size) < 2) return TVG_RESULT_INVALID_ARGUMENT;
    float w = 0, h = 0;
    const auto result = tvg_picture_get_size(PAINT(picture), &w, &h);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[2] = {w, h};
        env->SetFloatArrayRegion(size, 0, 2, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, pictureSetOrigin)(JNIEnv*, jobject, jlong picture, jfloat x, jfloat y) {
    return static_cast<jint>(tvg_picture_set_origin(PAINT(picture), x, y));
}

JNI_FN(jint, pictureGetOrigin)(JNIEnv* env, jobject, jlong picture, jfloatArray origin) {
    if (origin == nullptr || env->GetArrayLength(origin) < 2) return TVG_RESULT_INVALID_ARGUMENT;
    float x = 0, y = 0;
    const auto result = tvg_picture_get_origin(PAINT(picture), &x, &y);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[2] = {x, y};
        env->SetFloatArrayRegion(origin, 0, 2, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jlong, pictureGetPaint)(JNIEnv*, jobject, jlong picture, jint id) {
    return handleOf(tvg_picture_get_paint(PAINT(picture), static_cast<uint32_t>(id)));
}

JNI_FN(jint, pictureSetFilter)(JNIEnv*, jobject, jlong picture, jint method) {
    return static_cast<jint>(tvg_picture_set_filter(PAINT(picture), static_cast<Tvg_Filter_Method>(method)));
}

JNI_FN(jint, pictureSetAccessible)(JNIEnv*, jobject, jlong picture, jboolean accessible) {
    return static_cast<jint>(tvg_picture_set_accessible(PAINT(picture), accessible == JNI_TRUE));
}

// ===========================================================================
// Scene
// ===========================================================================

JNI_FN(jlong, sceneNew)(JNIEnv*, jobject) {
    return handleOf(tvg_scene_new());
}

JNI_FN(jint, sceneAdd)(JNIEnv*, jobject, jlong scene, jlong paint) {
    return static_cast<jint>(tvg_scene_add(PAINT(scene), PAINT(paint)));
}

JNI_FN(jint, sceneInsert)(JNIEnv*, jobject, jlong scene, jlong target, jlong at) {
    return static_cast<jint>(tvg_scene_insert(PAINT(scene), PAINT(target), PAINT(at)));
}

JNI_FN(jint, sceneRemove)(JNIEnv*, jobject, jlong scene, jlong paint) {
    return static_cast<jint>(tvg_scene_remove(PAINT(scene), PAINT(paint)));
}

JNI_FN(jint, sceneClearEffects)(JNIEnv*, jobject, jlong scene) {
    return static_cast<jint>(tvg_scene_clear_effects(PAINT(scene)));
}

JNI_FN(jint, sceneAddGaussianBlur)(JNIEnv*, jobject, jlong scene, jdouble sigma, jint direction, jint border, jint quality) {
    return static_cast<jint>(tvg_scene_add_effect_gaussian_blur(PAINT(scene), sigma, direction, border, quality));
}

JNI_FN(jint, sceneAddMotionBlur)(JNIEnv*, jobject, jlong scene, jdouble distance, jdouble angle, jint quality) {
    return static_cast<jint>(tvg_scene_add_effect_motion_blur(PAINT(scene), distance, angle, quality));
}

JNI_FN(jint, sceneAddDropShadow)(JNIEnv*, jobject, jlong scene, jint r, jint g, jint b, jint a,
                                 jdouble angle, jdouble distance, jdouble sigma, jint quality) {
    return static_cast<jint>(tvg_scene_add_effect_drop_shadow(PAINT(scene), r, g, b, a, angle, distance, sigma, quality));
}

JNI_FN(jint, sceneAddFill)(JNIEnv*, jobject, jlong scene, jint r, jint g, jint b, jint a) {
    return static_cast<jint>(tvg_scene_add_effect_fill(PAINT(scene), r, g, b, a));
}

JNI_FN(jint, sceneAddTint)(JNIEnv*, jobject, jlong scene, jint blackR, jint blackG, jint blackB,
                           jint whiteR, jint whiteG, jint whiteB, jdouble intensity) {
    return static_cast<jint>(tvg_scene_add_effect_tint(PAINT(scene), blackR, blackG, blackB, whiteR, whiteG, whiteB, intensity));
}

JNI_FN(jint, sceneAddTritone)(JNIEnv*, jobject, jlong scene,
                              jint shadowR, jint shadowG, jint shadowB,
                              jint midtoneR, jint midtoneG, jint midtoneB,
                              jint highlightR, jint highlightG, jint highlightB, jint blend) {
    return static_cast<jint>(tvg_scene_add_effect_tritone(
        PAINT(scene), shadowR, shadowG, shadowB, midtoneR, midtoneG, midtoneB,
        highlightR, highlightG, highlightB, blend));
}

// ===========================================================================
// Text & fonts
// ===========================================================================

JNI_FN(jlong, textNew)(JNIEnv*, jobject) {
    return handleOf(tvg_text_new());
}

JNI_FN(jint, textSetFont)(JNIEnv* env, jobject, jlong text, jstring name) {
    const std::string value = toUtf8(env, name);
    return static_cast<jint>(tvg_text_set_font(PAINT(text), value.empty() ? nullptr : value.c_str()));
}

JNI_FN(jint, textSetSize)(JNIEnv*, jobject, jlong text, jfloat size) {
    return static_cast<jint>(tvg_text_set_size(PAINT(text), size));
}

JNI_FN(jint, textSetText)(JNIEnv* env, jobject, jlong text, jstring value) {
    const std::string utf8 = toUtf8(env, value);
    return static_cast<jint>(tvg_text_set_text(PAINT(text), utf8.c_str()));
}

JNI_FN(jstring, textGetText)(JNIEnv* env, jobject, jlong text) {
    return fromUtf8(env, tvg_text_get_text(PAINT(text)));
}

JNI_FN(jint, textAlign)(JNIEnv*, jobject, jlong text, jfloat x, jfloat y) {
    return static_cast<jint>(tvg_text_align(PAINT(text), x, y));
}

JNI_FN(jint, textLayout)(JNIEnv*, jobject, jlong text, jfloat width, jfloat height) {
    return static_cast<jint>(tvg_text_layout(PAINT(text), width, height));
}

JNI_FN(jint, textWrapMode)(JNIEnv*, jobject, jlong text, jint mode) {
    return static_cast<jint>(tvg_text_wrap_mode(PAINT(text), static_cast<Tvg_Text_Wrap>(mode)));
}

JNI_FN(jint, textLineCount)(JNIEnv*, jobject, jlong text) {
    return static_cast<jint>(tvg_text_line_count(PAINT(text)));
}

JNI_FN(jint, textSpacing)(JNIEnv*, jobject, jlong text, jfloat letter, jfloat line) {
    return static_cast<jint>(tvg_text_spacing(PAINT(text), letter, line));
}

JNI_FN(jint, textSetItalic)(JNIEnv*, jobject, jlong text, jfloat shear) {
    return static_cast<jint>(tvg_text_set_italic(PAINT(text), shear));
}

JNI_FN(jint, textSetOutline)(JNIEnv*, jobject, jlong text, jfloat width, jint r, jint g, jint b) {
    return static_cast<jint>(tvg_text_set_outline(
        PAINT(text), width, static_cast<uint8_t>(r), static_cast<uint8_t>(g), static_cast<uint8_t>(b)));
}

JNI_FN(jint, textSetColor)(JNIEnv*, jobject, jlong text, jint r, jint g, jint b) {
    return static_cast<jint>(tvg_text_set_color(
        PAINT(text), static_cast<uint8_t>(r), static_cast<uint8_t>(g), static_cast<uint8_t>(b)));
}

JNI_FN(jint, textSetGradient)(JNIEnv*, jobject, jlong text, jlong gradient) {
    return static_cast<jint>(tvg_text_set_gradient(PAINT(text), GRADIENT(gradient)));
}

JNI_FN(jint, textGetMetrics)(JNIEnv* env, jobject, jlong text, jfloatArray metrics) {
    if (metrics == nullptr || env->GetArrayLength(metrics) < 4) return TVG_RESULT_INVALID_ARGUMENT;
    Tvg_Text_Metrics value{};
    const auto result = tvg_text_get_text_metrics(PAINT(text), &value);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[4] = {value.ascent, value.descent, value.linegap, value.advance};
        env->SetFloatArrayRegion(metrics, 0, 4, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jstring, textGetGlyphMetrics)(JNIEnv* env, jobject, jlong text, jstring ch, jfloatArray metrics) {
    if (metrics == nullptr || env->GetArrayLength(metrics) < 6) return nullptr;
    const std::string character = toUtf8(env, ch);
    Tvg_Glyph_Metrics value{};
    const char* next = nullptr;
    const auto result = tvg_text_get_glyph_metrics(PAINT(text), character.c_str(), &value, &next);
    if (result != TVG_RESULT_SUCCESS) return nullptr;
    jfloat values[6] = {value.advance, value.bearing, value.min.x, value.min.y, value.max.x, value.max.y};
    env->SetFloatArrayRegion(metrics, 0, 6, values);
    return fromUtf8(env, next != nullptr ? next : "");
}

JNI_FN(jint, textGetLength)(JNIEnv*, jobject, jlong text) {
    return static_cast<jint>(tvg_text_get_length(PAINT(text)));
}

JNI_FN(jint, fontLoad)(JNIEnv* env, jobject, jstring path) {
    const std::string value = toUtf8(env, path);
    return static_cast<jint>(tvg_font_load(value.c_str()));
}

JNI_FN(jint, fontLoadData)(JNIEnv* env, jobject, jstring name, jbyteArray data, jstring mimeType, jboolean copy) {
    if (data == nullptr) return TVG_RESULT_INVALID_ARGUMENT;
    const jsize length = env->GetArrayLength(data);
    if (length <= 0) return TVG_RESULT_INVALID_ARGUMENT;
    const std::string fontName = toUtf8(env, name);
    const std::string mime = toUtf8(env, mimeType);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);
    if (bytes == nullptr) return TVG_RESULT_FAILED_ALLOCATION;
    const auto result = tvg_font_load_data(
        fontName.c_str(), reinterpret_cast<const char*>(bytes), static_cast<uint32_t>(length),
        mime.empty() ? nullptr : mime.c_str(), copy == JNI_TRUE);
    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return static_cast<jint>(result);
}

JNI_FN(jint, fontUnload)(JNIEnv* env, jobject, jstring path) {
    const std::string value = toUtf8(env, path);
    return static_cast<jint>(tvg_font_unload(value.c_str()));
}

// ===========================================================================
// Saver
// ===========================================================================

JNI_FN(jlong, saverNew)(JNIEnv*, jobject) {
    return handleOf(tvg_saver_new());
}

JNI_FN(jint, saverSavePaint)(JNIEnv* env, jobject, jlong saver, jlong paint, jstring path, jint quality) {
    const std::string value = toUtf8(env, path);
    return static_cast<jint>(tvg_saver_save_paint(SAVER(saver), PAINT(paint), value.c_str(),
                                                  static_cast<uint32_t>(quality)));
}

JNI_FN(jint, saverSaveAnimation)(JNIEnv* env, jobject, jlong saver, jlong animation, jstring path,
                                 jint quality, jint fps) {
    const std::string value = toUtf8(env, path);
    return static_cast<jint>(tvg_saver_save_animation(
        SAVER(saver), ANIMATION(animation), value.c_str(),
        static_cast<uint32_t>(quality), static_cast<uint32_t>(fps)));
}

JNI_FN(jint, saverSync)(JNIEnv*, jobject, jlong saver) {
    return static_cast<jint>(tvg_saver_sync(SAVER(saver)));
}

JNI_FN(jint, saverDel)(JNIEnv*, jobject, jlong saver) {
    return static_cast<jint>(tvg_saver_del(SAVER(saver)));
}

// ===========================================================================
// Animation & Lottie
// ===========================================================================

JNI_FN(jlong, animationNew)(JNIEnv*, jobject) {
    return handleOf(tvg_animation_new());
}

JNI_FN(jint, animationSetFrame)(JNIEnv*, jobject, jlong animation, jfloat frame) {
    return static_cast<jint>(tvg_animation_set_frame(ANIMATION(animation), frame));
}

JNI_FN(jlong, animationGetPicture)(JNIEnv*, jobject, jlong animation) {
    return handleOf(tvg_animation_get_picture(ANIMATION(animation)));
}

JNI_FN(jfloat, animationGetFrame)(JNIEnv*, jobject, jlong animation) {
    float value = NAN;
    if (tvg_animation_get_frame(ANIMATION(animation), &value) != TVG_RESULT_SUCCESS) return NAN;
    return value;
}

JNI_FN(jfloat, animationGetTotalFrame)(JNIEnv*, jobject, jlong animation) {
    float value = NAN;
    if (tvg_animation_get_total_frame(ANIMATION(animation), &value) != TVG_RESULT_SUCCESS) return NAN;
    return value;
}

JNI_FN(jfloat, animationGetDuration)(JNIEnv*, jobject, jlong animation) {
    float value = NAN;
    if (tvg_animation_get_duration(ANIMATION(animation), &value) != TVG_RESULT_SUCCESS) return NAN;
    return value;
}

JNI_FN(jint, animationSetSegment)(JNIEnv*, jobject, jlong animation, jfloat begin, jfloat end) {
    return static_cast<jint>(tvg_animation_set_segment(ANIMATION(animation), begin, end));
}

JNI_FN(jint, animationGetSegment)(JNIEnv* env, jobject, jlong animation, jfloatArray segment) {
    if (segment == nullptr || env->GetArrayLength(segment) < 2) return TVG_RESULT_INVALID_ARGUMENT;
    float begin = 0, end = 0;
    const auto result = tvg_animation_get_segment(ANIMATION(animation), &begin, &end);
    if (result == TVG_RESULT_SUCCESS) {
        jfloat values[2] = {begin, end};
        env->SetFloatArrayRegion(segment, 0, 2, values);
    }
    return static_cast<jint>(result);
}

JNI_FN(jint, animationDel)(JNIEnv*, jobject, jlong animation) {
    return static_cast<jint>(tvg_animation_del(ANIMATION(animation)));
}

JNI_FN(jlong, lottieAnimationNew)(JNIEnv*, jobject) {
    return handleOf(tvg_lottie_animation_new());
}

JNI_FN(jint, lottieGenSlot)(JNIEnv* env, jobject, jlong animation, jstring slot) {
    const std::string value = toUtf8(env, slot);
    return static_cast<jint>(tvg_lottie_animation_gen_slot(ANIMATION(animation), value.c_str()));
}

JNI_FN(jint, lottieApplySlot)(JNIEnv*, jobject, jlong animation, jint id) {
    return static_cast<jint>(tvg_lottie_animation_apply_slot(ANIMATION(animation), static_cast<uint32_t>(id)));
}

JNI_FN(jint, lottieDelSlot)(JNIEnv*, jobject, jlong animation, jint id) {
    return static_cast<jint>(tvg_lottie_animation_del_slot(ANIMATION(animation), static_cast<uint32_t>(id)));
}

JNI_FN(jint, lottieSetMarker)(JNIEnv* env, jobject, jlong animation, jstring marker) {
    const std::string value = toUtf8(env, marker);
    return static_cast<jint>(tvg_lottie_animation_set_marker(ANIMATION(animation), value.c_str()));
}

JNI_FN(jint, lottieGetMarkersCount)(JNIEnv*, jobject, jlong animation) {
    uint32_t count = 0;
    if (tvg_lottie_animation_get_markers_cnt(ANIMATION(animation), &count) != TVG_RESULT_SUCCESS) return -1;
    return static_cast<jint>(count);
}

JNI_FN(jstring, lottieGetMarkerInfo)(JNIEnv* env, jobject, jlong animation, jint index, jfloatArray info) {
    if (info == nullptr || env->GetArrayLength(info) < 2) return nullptr;
    const char* name = nullptr;
    float begin = 0, end = 0;
    const auto result = tvg_lottie_animation_get_marker_info(
        ANIMATION(animation), static_cast<uint32_t>(index), &name, &begin, &end);
    if (result != TVG_RESULT_SUCCESS) return nullptr;
    jfloat values[2] = {begin, end};
    env->SetFloatArrayRegion(info, 0, 2, values);
    return fromUtf8(env, name != nullptr ? name : "");
}

JNI_FN(jint, lottieTween)(JNIEnv*, jobject, jlong animation, jfloat from, jfloat to, jfloat progress) {
    return static_cast<jint>(tvg_lottie_animation_tween(ANIMATION(animation), from, to, progress));
}

JNI_FN(jint, lottieTweenTo)(JNIEnv*, jobject, jlong animation, jfloat to) {
    return static_cast<jint>(tvg_lottie_animation_tween_to(ANIMATION(animation), to));
}

JNI_FN(jint, lottieTweenGo)(JNIEnv*, jobject, jlong animation, jfloat progress) {
    return static_cast<jint>(tvg_lottie_animation_tween_go(ANIMATION(animation), progress));
}

JNI_FN(jint, lottieSetQuality)(JNIEnv*, jobject, jlong animation, jint quality) {
    return static_cast<jint>(tvg_lottie_animation_set_quality(ANIMATION(animation), static_cast<uint8_t>(quality)));
}

JNI_FN(jboolean, lottieExpressionsSupported)(JNIEnv*, jobject) {
    return tvg_lottie_animation_expressions_supported() ? JNI_TRUE : JNI_FALSE;
}

JNI_FN(jint, lottieSetVolume)(JNIEnv*, jobject, jlong animation, jfloat volume) {
    return static_cast<jint>(tvg_lottie_animation_set_volume(ANIMATION(animation), volume));
}

JNI_FN(jfloat, lottieGetVolume)(JNIEnv*, jobject, jlong animation) {
    return tvg_lottie_animation_get_volume(ANIMATION(animation));
}

// ===========================================================================
// Accessor
// ===========================================================================

struct AccessorContext {
    JNIEnv* env;
    jclass cls;
    jmethodID method;
    jlong id;
};

static bool accessorCallback(Tvg_Paint paint, void* data) {
    auto* context = static_cast<AccessorContext*>(data);
    if (context == nullptr || context->env == nullptr || context->cls == nullptr) return false;
    const jboolean keep = context->env->CallStaticBooleanMethod(
        context->cls, context->method, context->id, handleOf(paint));
    if (context->env->ExceptionCheck()) {
        context->env->ExceptionClear();
        return false;
    }
    return keep == JNI_TRUE;
}

JNI_FN(jlong, accessorNew)(JNIEnv*, jobject) {
    return handleOf(tvg_accessor_new());
}

JNI_FN(jint, accessorDel)(JNIEnv*, jobject, jlong accessor) {
    return static_cast<jint>(tvg_accessor_del(ACCESSOR(accessor)));
}

JNI_FN(jint, accessorSetNative)(JNIEnv* env, jobject, jlong accessor, jlong paint, jlong callbackId) {
    jclass cls = env->FindClass("cn/enaium/thorvg/Jni");
    if (cls == nullptr) return TVG_RESULT_SYSTEM_ERROR;
    jmethodID method = env->GetStaticMethodID(cls, "onAccessorVisit", "(JJ)Z");
    if (method == nullptr) {
        env->DeleteLocalRef(cls);
        return TVG_RESULT_SYSTEM_ERROR;
    }
    AccessorContext context{env, cls, method, callbackId};
    const auto result = tvg_accessor_set(ACCESSOR(accessor), PAINT(paint), accessorCallback, &context);
    env->DeleteLocalRef(cls);
    return static_cast<jint>(result);
}

JNI_FN(jint, accessorGenerateId)(JNIEnv* env, jobject, jstring name) {
    const std::string value = toUtf8(env, name);
    return static_cast<jint>(tvg_accessor_generate_id(value.c_str()));
}

JNI_FN(jstring, accessorGetName)(JNIEnv* env, jobject, jlong accessor, jint id) {
    return fromUtf8(env, tvg_accessor_get_name(ACCESSOR(accessor), static_cast<uint32_t>(id)));
}
